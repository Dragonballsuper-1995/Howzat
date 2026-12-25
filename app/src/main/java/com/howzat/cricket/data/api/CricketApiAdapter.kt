package com.howzat.cricket.data.api

import com.howzat.cricket.data.model.ApiQuotaInfo
import com.howzat.cricket.data.model.BallEvent
import com.howzat.cricket.data.model.BallOutcomeType
import com.howzat.cricket.data.model.BattingLine
import com.howzat.cricket.data.model.BowlingLine
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.Innings
import com.howzat.cricket.data.model.LiveMatchesResponse
import com.howzat.cricket.data.model.MatchFormat
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.Player
import com.howzat.cricket.data.model.PlayerRole
import com.howzat.cricket.data.model.Team
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.abs

interface CricketApiAdapter {
    suspend fun fetchLiveAndUpcomingMatches(
        apiKey: String,
        baseUrl: String = DEFAULT_BASE_URL
    ): Result<LiveMatchesResponse>

    suspend fun fetchMatchScorecard(
        apiKey: String,
        matchId: String,
        baseUrl: String = DEFAULT_BASE_URL
    ): Result<List<Innings>>

    suspend fun fetchMatchSquads(
        apiKey: String,
        matchId: String,
        baseUrl: String = DEFAULT_BASE_URL
    ): Result<List<Player>>

    companion object {
        const val DEFAULT_BASE_URL = "https://api.cricapi.com/v1"
    }
}

/**
 * Connects directly to CricketData.org using `/v1/cricScore` as the primary feed:
 * ONE API hit returns ALL ±7 days of LIVE, UPCOMING (`fixture`), and COMPLETED (`result`)
 * matches WITH real team logo image URLs (`t1img`, `t2img`) and quota usage (`info`).
 */
class CricketDataApiClient : CricketApiAdapter {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun fetchLiveAndUpcomingMatches(
        apiKey: String,
        baseUrl: String
    ): Result<LiveMatchesResponse> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Missing API key"))
        }
        val cleanBase = baseUrl.trimEnd('/')
        val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")

        // 1. Primary: /v1/cricScore — returns ~170+ Live + Upcoming + Recent matches + logos in 1 hit!
        val cricScoreUrl = "$cleanBase/cricScore?apikey=$encodedKey"
        val primary = runCatching {
            val body = httpGet(cricScoreUrl)
            parseCricScore(body)
        }
        if (primary.isSuccess && primary.getOrNull()?.matches?.isNotEmpty() == true) {
            return@withContext primary
        }

        // 2. Fallback: /v1/currentMatches for older CricAPI-compatible endpoints
        val currentUrl = "$cleanBase/currentMatches?apikey=$encodedKey&offset=0"
        runCatching {
            val body = httpGet(currentUrl)
            parseCurrentMatches(body)
        }
    }

    override suspend fun fetchMatchScorecard(
        apiKey: String,
        matchId: String,
        baseUrl: String
    ): Result<List<Innings>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Missing API key"))
        }
        val cleanBase = baseUrl.trimEnd('/')
        val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
        val encodedId = URLEncoder.encode(matchId, "UTF-8")
        runCatching {
            parseScorecard(httpGet("$cleanBase/match_scorecard?apikey=$encodedKey&id=$encodedId"))
        }
    }

    override suspend fun fetchMatchSquads(
        apiKey: String,
        matchId: String,
        baseUrl: String
    ): Result<List<Player>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Missing API key"))
        }
        val cleanBase = baseUrl.trimEnd('/')
        val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
        val encodedId = URLEncoder.encode(matchId, "UTF-8")
        runCatching {
            parseSquads(httpGet("$cleanBase/match_squad?apikey=$encodedKey&id=$encodedId"))
        }
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code from live cricket API")
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    internal fun parseCricScore(rawJson: String): LiveMatchesResponse {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val status = root["status"]?.jsonPrimitive?.contentOrNull
        if (status != null && status.lowercase() != "success") {
            val reason = root["reason"]?.jsonPrimitive?.contentOrNull ?: "API returned status: $status"
            throw IllegalStateException(reason)
        }
        val quota = parseQuota(root["info"]?.jsonObject)
        val data = root["data"]?.jsonArray ?: return LiveMatchesResponse(emptyList(), quota)

        val matches = data.mapNotNull { elem ->
            runCatching { parseCricScoreItem(elem.jsonObject) }.getOrNull()
        }.sortedWith(
            compareBy<CricketMatch> { statusRank(it.status) }
                .thenBy { if (it.status == MatchStatus.UPCOMING) it.sortTimestampMs else -it.sortTimestampMs }
        )

        return LiveMatchesResponse(matches = matches, quota = quota)
    }

    private fun parseCricScoreItem(obj: JsonObject): CricketMatch? {
        val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return null
        val t1Raw = obj["t1"]?.jsonPrimitive?.contentOrNull ?: "Team 1"
        val t2Raw = obj["t2"]?.jsonPrimitive?.contentOrNull ?: "Team 2"
        val t1s = obj["t1s"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
        val t2s = obj["t2s"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
        val t1img = cleanLogoUrl(obj["t1img"]?.jsonPrimitive?.contentOrNull)
        val t2img = cleanLogoUrl(obj["t2img"]?.jsonPrimitive?.contentOrNull)
        val statusText = obj["status"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val ms = obj["ms"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
        val matchTypeRaw = obj["matchType"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
        val dateTimeGmt = obj["dateTimeGMT"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val series = obj["series"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()

        val matchStatus = when (ms) {
            "live" -> MatchStatus.LIVE
            "result" -> MatchStatus.COMPLETED
            "fixture" -> MatchStatus.UPCOMING
            else -> when {
                statusText.contains("won", ignoreCase = true) || statusText.contains("draw", ignoreCase = true) || statusText.contains("tied", ignoreCase = true) -> MatchStatus.COMPLETED
                statusText.contains("starts at", ignoreCase = true) || statusText.contains("not started", ignoreCase = true) -> MatchStatus.UPCOMING
                t1s.isNotBlank() || t2s.isNotBlank() -> MatchStatus.LIVE
                else -> MatchStatus.UPCOMING
            }
        }

        val format = detectFormat(matchTypeRaw, series)
        val homeTeam = parseBracketedTeam(t1Raw, t1img, format)
        val awayTeam = parseBracketedTeam(t2Raw, t2img, format)

        val innings = buildList {
            if (t1s.isNotBlank()) add(parseRawScoreString(homeTeam, t1s, matchStatus == MatchStatus.LIVE && t2s.isBlank()))
            if (t2s.isNotBlank()) add(parseRawScoreString(awayTeam, t2s, matchStatus == MatchStatus.LIVE))
        }

        val ts = parseGmtEpochMillis(dateTimeGmt)
        val localTimeLabel = if (matchStatus == MatchStatus.LIVE) {
            "LIVE NOW"
        } else {
            formatLocalTime(dateTimeGmt).ifBlank { statusText.ifBlank { "Scheduled" } }
        }

        return CricketMatch(
            id = id,
            series = series.ifBlank { format.label },
            format = format,
            status = matchStatus,
            venue = series.ifBlank { "Live Fixture" },
            startTimeLabel = localTimeLabel,
            tossNote = statusText,
            statusNote = statusText.ifBlank {
                when (matchStatus) {
                    MatchStatus.LIVE -> "Match in progress"
                    MatchStatus.UPCOMING -> "Starts $localTimeLabel"
                    MatchStatus.COMPLETED -> "Final result"
                }
            },
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            innings = innings,
            thisOver = emptyList(),
            commentary = if (statusText.isNotBlank()) {
                listOf(
                    BallEvent(
                        id = "${id}_status",
                        overLabel = matchStatus.badge,
                        shortLabel = "•",
                        outcome = BallOutcomeType.DOT,
                        runsAdded = 0,
                        commentary = statusText
                    )
                )
            } else emptyList(),
            sortTimestampMs = ts
        )
    }

    internal fun parseCurrentMatches(rawJson: String): LiveMatchesResponse {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val status = root["status"]?.jsonPrimitive?.contentOrNull
        if (status != null && status.lowercase() != "success") {
            val reason = root["reason"]?.jsonPrimitive?.contentOrNull ?: "API returned status: $status"
            throw IllegalStateException(reason)
        }
        val quota = parseQuota(root["info"]?.jsonObject)
        val data = root["data"]?.jsonArray ?: return LiveMatchesResponse(emptyList(), quota)
        val matches = data.mapNotNull { elem ->
            runCatching { parseMatchObject(elem.jsonObject) }.getOrNull()
        }
        return LiveMatchesResponse(matches = matches, quota = quota)
    }

    internal fun parseScorecard(rawJson: String): List<Innings> {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val data = root["data"]?.jsonObject ?: return emptyList()
        val scorecard = data["scorecard"]?.jsonArray ?: return emptyList()
        return scorecard.mapIndexed { idx, elem ->
            val obj = elem.jsonObject
            val inningTitle = obj["inning"]?.jsonPrimitive?.contentOrNull ?: "Innings ${idx + 1}"
            val battingArr = obj["batting"]?.jsonArray ?: JsonArray(emptyList())
            val bowlingArr = obj["bowling"]?.jsonArray ?: JsonArray(emptyList())

            val batting = battingArr.mapNotNull { bElem ->
                val b = bElem.jsonObject
                val batsman = b["batsman"]?.jsonObject
                val name = batsman?.get("name")?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val playerId = batsman["id"]?.jsonPrimitive?.contentOrNull ?: name.lowercase().replace(" ", "_")
                val dismissal = b["dismissal-text"]?.jsonPrimitive?.contentOrNull ?: "not out"
                BattingLine(
                    playerId = playerId,
                    name = name,
                    runs = b["r"]?.jsonPrimitive?.intOrNull ?: 0,
                    balls = b["b"]?.jsonPrimitive?.intOrNull ?: 0,
                    fours = b["4s"]?.jsonPrimitive?.intOrNull ?: 0,
                    sixes = b["6s"]?.jsonPrimitive?.intOrNull ?: 0,
                    dismissal = dismissal,
                    isOut = dismissal.lowercase() != "not out" && dismissal.isNotBlank()
                )
            }

            val bowling = bowlingArr.mapNotNull { bwElem ->
                val bw = bwElem.jsonObject
                val bowler = bw["bowler"]?.jsonObject
                val name = bowler?.get("name")?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val playerId = bowler["id"]?.jsonPrimitive?.contentOrNull ?: name.lowercase().replace(" ", "_")
                BowlingLine(
                    playerId = playerId,
                    name = name,
                    overs = bw["o"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                    maidens = bw["m"]?.jsonPrimitive?.intOrNull ?: 0,
                    runs = bw["r"]?.jsonPrimitive?.intOrNull ?: 0,
                    wickets = bw["w"]?.jsonPrimitive?.intOrNull ?: 0
                )
            }

            Innings(
                teamId = inningTitle.lowercase().replace(" ", "_"),
                teamCode = inningTitle,
                runs = 0,
                wickets = 0,
                legalBalls = 0,
                batting = batting,
                bowling = bowling,
                fallOfWickets = emptyList(),
                wormPoints = emptyList(),
                isCurrent = idx == scorecard.lastIndex
            )
        }
    }

    internal fun parseSquads(rawJson: String): List<Player> {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val data = root["data"]?.jsonArray ?: return emptyList()
        val players = mutableListOf<Player>()
        data.forEach { teamObjElem ->
            val teamObj = teamObjElem.jsonObject
            val teamName = teamObj["teamName"]?.jsonPrimitive?.contentOrNull ?: "Team"
            val teamCode = teamObj["shortname"]?.jsonPrimitive?.contentOrNull ?: deriveShortCode(teamName)
            val teamId = teamCode.lowercase()
            val arr = teamObj["players"]?.jsonArray ?: JsonArray(emptyList())
            arr.forEach { pElem ->
                val p = pElem.jsonObject
                val name = p["name"]?.jsonPrimitive?.contentOrNull ?: return@forEach
                val id = p["id"]?.jsonPrimitive?.contentOrNull ?: "${teamId}_${name.hashCode()}"
                val roleRaw = p["role"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
                val role = when {
                    roleRaw.contains("wk") || roleRaw.contains("keep") -> PlayerRole.WK
                    roleRaw.contains("all") -> PlayerRole.AR
                    roleRaw.contains("bowl") -> PlayerRole.BOWL
                    else -> PlayerRole.BAT
                }
                players += Player(
                    id = id,
                    name = name,
                    teamId = teamId,
                    role = role,
                    battingStyle = p["battingStyle"]?.jsonPrimitive?.contentOrNull ?: "—",
                    bowlingStyle = p["bowlingStyle"]?.jsonPrimitive?.contentOrNull ?: "—",
                    isPlayingXi = true,
                    isKeeper = role == PlayerRole.WK,
                    matches = 0,
                    runs = 0,
                    average = 0.0,
                    strikeRate = 0.0
                )
            }
        }
        return players
    }

    private fun parseMatchObject(obj: JsonObject): CricketMatch? {
        val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return null
        val name = obj["name"]?.jsonPrimitive?.contentOrNull ?: "Match"
        val matchTypeRaw = obj["matchType"]?.jsonPrimitive?.contentOrNull.orEmpty().lowercase()
        val statusText = obj["status"]?.jsonPrimitive?.contentOrNull ?: ""
        val venue = obj["venue"]?.jsonPrimitive?.contentOrNull ?: "TBA"
        val dateTimeGmt = obj["dateTimeGMT"]?.jsonPrimitive?.contentOrNull ?: ""
        val matchStarted = obj["matchStarted"]?.jsonPrimitive?.booleanOrNull ?: false
        val matchEnded = obj["matchEnded"]?.jsonPrimitive?.booleanOrNull ?: false

        val matchStatus = when {
            matchEnded -> MatchStatus.COMPLETED
            matchStarted -> MatchStatus.LIVE
            else -> MatchStatus.UPCOMING
        }
        val format = detectFormat(matchTypeRaw, name)
        val teamInfo = obj["teamInfo"]?.jsonArray
        val teamNames = obj["teams"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty()

        val homeTeam = parseTeamObj(teamInfo?.getOrNull(0)?.jsonObject, teamNames.getOrNull(0) ?: "Home", format)
        val awayTeam = parseTeamObj(teamInfo?.getOrNull(1)?.jsonObject, teamNames.getOrNull(1) ?: "Away", format)

        val scoreArr = obj["score"]?.jsonArray ?: JsonArray(emptyList())
        val inningsList = scoreArr.mapIndexed { idx, sElem ->
            val s = sElem.jsonObject
            val innName = s["inning"]?.jsonPrimitive?.contentOrNull ?: "Innings ${idx + 1}"
            val matchedTeam = when {
                innName.contains(homeTeam.name, ignoreCase = true) || innName.contains(homeTeam.code, ignoreCase = true) -> homeTeam
                innName.contains(awayTeam.name, ignoreCase = true) || innName.contains(awayTeam.code, ignoreCase = true) -> awayTeam
                else -> if (idx % 2 == 0) homeTeam else awayTeam
            }
            val oversDouble = s["o"]?.jsonPrimitive?.doubleOrNull ?: 0.0
            val wholeOvers = oversDouble.toInt()
            val extraBalls = ((oversDouble - wholeOvers) * 10 + 0.01).toInt().coerceIn(0, 5)
            Innings(
                teamId = matchedTeam.id,
                teamCode = matchedTeam.code,
                runs = s["r"]?.jsonPrimitive?.intOrNull ?: 0,
                wickets = s["w"]?.jsonPrimitive?.intOrNull ?: 0,
                legalBalls = wholeOvers * 6 + extraBalls,
                batting = emptyList(),
                bowling = emptyList(),
                fallOfWickets = emptyList(),
                wormPoints = emptyList(),
                isCurrent = matchStatus == MatchStatus.LIVE && idx == scoreArr.lastIndex
            )
        }

        return CricketMatch(
            id = id,
            series = name.substringAfter(",", missingDelimiterValue = format.label).trim(),
            format = format,
            status = matchStatus,
            venue = venue,
            startTimeLabel = if (matchStatus == MatchStatus.LIVE) "LIVE NOW" else formatLocalTime(dateTimeGmt),
            tossNote = statusText,
            statusNote = statusText,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            innings = inningsList,
            thisOver = emptyList(),
            commentary = emptyList(),
            sortTimestampMs = parseGmtEpochMillis(dateTimeGmt)
        )
    }

    private fun parseBracketedTeam(raw: String, logoUrl: String?, format: MatchFormat): Team {
        val codeMatch = Regex("\\[([^\\]]+)\\]").find(raw)
        val cleanName = raw.replace(Regex("\\s*\\[[^\\]]+\\]\\s*"), "").trim().ifBlank { raw.trim() }
        val code = codeMatch?.groupValues?.getOrNull(1)?.uppercase()?.take(5) ?: deriveShortCode(cleanName)
        val (c1, c2) = paletteForTeam(code)
        return Team(
            id = code.lowercase(),
            code = code,
            name = cleanName,
            shortName = cleanName.substringBefore(" "),
            primaryColorHex = c1,
            secondaryColorHex = c2,
            isInternational = format == MatchFormat.TEST || format == MatchFormat.ODI || format == MatchFormat.T20I,
            logoUrl = logoUrl
        )
    }

    private fun parseTeamObj(infoObj: JsonObject?, fallbackName: String, format: MatchFormat): Team {
        val name = infoObj?.get("name")?.jsonPrimitive?.contentOrNull ?: fallbackName
        val code = infoObj?.get("shortname")?.jsonPrimitive?.contentOrNull?.uppercase()?.take(5) ?: deriveShortCode(name)
        val logo = cleanLogoUrl(infoObj?.get("img")?.jsonPrimitive?.contentOrNull)
        val (c1, c2) = paletteForTeam(code)
        return Team(
            id = code.lowercase(),
            code = code,
            name = name,
            shortName = name.substringBefore(" "),
            primaryColorHex = c1,
            secondaryColorHex = c2,
            isInternational = format == MatchFormat.TEST || format == MatchFormat.ODI || format == MatchFormat.T20I,
            logoUrl = logo
        )
    }

    private fun parseRawScoreString(team: Team, rawScore: String, isCurrent: Boolean): Innings {
        // Examples: "133/5 (14.2)", "289/8 (50)", "155/10"
        val scoreRegex = Regex("(\\d+)/(\\d+)")
        val overRegex = Regex("\\((\\d+)(?:\\.(\\d+))?\\)")
        val scoreMatch = scoreRegex.find(rawScore)
        val overMatch = overRegex.find(rawScore)

        val runs = scoreMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        val wkts = scoreMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
        val wholeOv = overMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        val balls = overMatch?.groupValues?.getOrNull(2)?.toIntOrNull()?.coerceIn(0, 5) ?: 0

        return Innings(
            teamId = team.id,
            teamCode = team.code,
            runs = runs,
            wickets = wkts,
            legalBalls = wholeOv * 6 + balls,
            batting = emptyList(),
            bowling = emptyList(),
            fallOfWickets = emptyList(),
            wormPoints = emptyList(),
            isCurrent = isCurrent,
            rawScoreText = rawScore
        )
    }

    private fun detectFormat(matchTypeRaw: String, seriesOrName: String): MatchFormat = when {
        seriesOrName.contains("IPL", ignoreCase = true) || seriesOrName.contains("Indian Premier", ignoreCase = true) -> MatchFormat.IPL
        seriesOrName.contains("WPL", ignoreCase = true) || seriesOrName.contains("Women's Premier", ignoreCase = true) -> MatchFormat.WPL
        seriesOrName.contains("Big Bash", ignoreCase = true) || seriesOrName.contains("BBL", ignoreCase = true) -> MatchFormat.BBL
        seriesOrName.contains("PSL", ignoreCase = true) || seriesOrName.contains("Pakistan Super", ignoreCase = true) -> MatchFormat.PSL
        matchTypeRaw.contains("test") -> MatchFormat.TEST
        matchTypeRaw.contains("odi") -> MatchFormat.ODI
        seriesOrName.contains("tour of", ignoreCase = true) || seriesOrName.contains("T20I", ignoreCase = true) -> MatchFormat.T20I
        matchTypeRaw.contains("t20") -> MatchFormat.DOMESTIC
        else -> MatchFormat.DOMESTIC
    }

    private fun cleanLogoUrl(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        if (raw.contains("icon512.png", ignoreCase = true)) return null
        return raw.trim()
    }

    private fun parseQuota(info: JsonObject?): ApiQuotaInfo {
        if (info == null) return ApiQuotaInfo()
        return ApiQuotaInfo(
            hitsToday = info["hitsToday"]?.jsonPrimitive?.intOrNull ?: 0,
            hitsLimit = info["hitsLimit"]?.jsonPrimitive?.intOrNull ?: 100
        )
    }

    private fun parseGmtEpochMillis(raw: String): Long {
        if (raw.isBlank()) return 0L
        return runCatching {
            LocalDateTime.parse(raw.take(19)).toInstant(ZoneOffset.UTC).toEpochMilli()
        }.getOrDefault(0L)
    }

    private fun formatLocalTime(raw: String): String {
        val ms = parseGmtEpochMillis(raw)
        if (ms <= 0L) return raw
        val zoned = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
        return zoned.format(DateTimeFormatter.ofPattern("MMM d, h:mm a"))
    }

    private fun statusRank(status: MatchStatus): Int = when (status) {
        MatchStatus.LIVE -> 0
        MatchStatus.UPCOMING -> 1
        MatchStatus.COMPLETED -> 2
    }

    private fun deriveShortCode(name: String): String {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (words.size >= 2) {
            words.take(3).joinToString("") { it.first().uppercase() }
        } else {
            name.take(3).uppercase().ifBlank { "TM" }
        }
    }

    private fun paletteForTeam(code: String): Pair<Long, Long> {
        val palette = listOf(
            0xFF2563EB to 0xFF60A5FA,
            0xFF0F766E to 0xFF2DD4BF,
            0xFFD97706 to 0xFFFBBF24,
            0xFFBE123C to 0xFFFB7185,
            0xFF4F46E5 to 0xFFA5B4FC,
            0xFF0284C7 to 0xFF38BDF8,
            0xFF334155 to 0xFF94A3B8,
            0xFF9333EA to 0xFFC084FC
        )
        return palette[abs(code.hashCode()) % palette.size]
    }
}
