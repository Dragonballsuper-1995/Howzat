package com.howzat.cricket.data.api

import com.howzat.cricket.data.model.BallEvent
import com.howzat.cricket.data.model.BattingLine
import com.howzat.cricket.data.model.BowlingLine
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.Innings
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
import kotlin.math.abs

/**
 * Pure live cricket data client — ZERO mock data, ZERO simulation.
 * Connects directly to CricketData.org (`https://api.cricapi.com/v1/`) using a user-supplied
 * (or build-time `-PCRICAPI_KEY=...`) free API key.
 */
interface CricketApiAdapter {
    suspend fun fetchCurrentMatches(apiKey: String, baseUrl: String = DEFAULT_BASE_URL): Result<List<CricketMatch>>
    suspend fun fetchMatchScorecard(apiKey: String, matchId: String, baseUrl: String = DEFAULT_BASE_URL): Result<List<Innings>>
    suspend fun fetchMatchSquads(apiKey: String, matchId: String, baseUrl: String = DEFAULT_BASE_URL): Result<List<Player>>

    companion object {
        const val DEFAULT_BASE_URL = "https://api.cricapi.com/v1"
    }
}

class CricketDataApiClient : CricketApiAdapter {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun fetchCurrentMatches(
        apiKey: String,
        baseUrl: String
    ): Result<List<CricketMatch>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Missing API key"))
        }
        val cleanBase = baseUrl.trimEnd('/')
        val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
        val url = "$cleanBase/currentMatches?apikey=$encodedKey&offset=0"

        runCatching {
            val body = httpGet(url)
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
        val url = "$cleanBase/match_scorecard?apikey=$encodedKey&id=$encodedId"

        runCatching {
            val body = httpGet(url)
            parseScorecard(body)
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
        val url = "$cleanBase/match_squad?apikey=$encodedKey&id=$encodedId"

        runCatching {
            val body = httpGet(url)
            parseSquads(body)
        }
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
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

    /** Exposed for unit tests to verify real CricketData.org JSON parsing without network. */
    internal fun parseCurrentMatches(rawJson: String): List<CricketMatch> {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val status = root["status"]?.jsonPrimitive?.contentOrNull
        if (status != null && status.lowercase() != "success") {
            val reason = root["reason"]?.jsonPrimitive?.contentOrNull ?: "API returned status: $status"
            throw IllegalStateException(reason)
        }
        val data = root["data"]?.jsonArray ?: return emptyList()
        return data.mapNotNull { elem ->
            runCatching { parseMatchObject(elem.jsonObject) }.getOrNull()
        }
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
                teamCode = deriveShortCode(inningTitle),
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
        val dateTimeGmt = obj["dateTimeGMT"]?.jsonPrimitive?.contentOrNull
            ?: obj["date"]?.jsonPrimitive?.contentOrNull
            ?: "Scheduled"
        val matchStarted = obj["matchStarted"]?.jsonPrimitive?.booleanOrNull ?: false
        val matchEnded = obj["matchEnded"]?.jsonPrimitive?.booleanOrNull ?: false

        val matchStatus = when {
            matchEnded -> MatchStatus.COMPLETED
            matchStarted -> MatchStatus.LIVE
            else -> MatchStatus.UPCOMING
        }

        val format = when {
            matchTypeRaw.contains("test") -> MatchFormat.TEST
            matchTypeRaw.contains("odi") -> MatchFormat.ODI
            name.contains("IPL", ignoreCase = true) -> MatchFormat.IPL
            name.contains("WPL", ignoreCase = true) -> MatchFormat.WPL
            name.contains("BBL", ignoreCase = true) -> MatchFormat.BBL
            name.contains("PSL", ignoreCase = true) -> MatchFormat.PSL
            else -> MatchFormat.T20I
        }

        val teamInfo = obj["teamInfo"]?.jsonArray
        val teamNames = obj["teams"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty()

        val homeTeam = parseTeam(teamInfo?.getOrNull(0)?.jsonObject, teamNames.getOrNull(0) ?: "Home")
        val awayTeam = parseTeam(teamInfo?.getOrNull(1)?.jsonObject, teamNames.getOrNull(1) ?: "Away")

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

        val seriesPart = name.substringAfter(",", missingDelimiterValue = format.label).trim()

        return CricketMatch(
            id = id,
            series = seriesPart.ifBlank { name },
            format = format,
            status = matchStatus,
            venue = venue,
            startTimeLabel = if (matchStatus == MatchStatus.LIVE) "LIVE NOW" else dateTimeGmt,
            tossNote = statusText.ifBlank { "Live match details" },
            statusNote = statusText.ifBlank {
                when (matchStatus) {
                    MatchStatus.LIVE -> "Match in progress"
                    MatchStatus.UPCOMING -> "Starts $dateTimeGmt"
                    MatchStatus.COMPLETED -> "Match completed"
                }
            },
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            innings = inningsList,
            thisOver = emptyList(),
            commentary = if (statusText.isNotBlank()) {
                listOf(
                    BallEvent(
                        id = "${id}_status",
                        overLabel = if (matchStatus == MatchStatus.LIVE) "LIVE" else matchStatus.badge,
                        shortLabel = "•",
                        outcome = com.howzat.cricket.data.model.BallOutcomeType.DOT,
                        runsAdded = 0,
                        commentary = statusText
                    )
                )
            } else emptyList(),
            isFeatured = matchStatus == MatchStatus.LIVE
        )
    }

    private fun parseTeam(infoObj: JsonObject?, fallbackName: String): Team {
        val name = infoObj?.get("name")?.jsonPrimitive?.contentOrNull ?: fallbackName
        val code = infoObj?.get("shortname")?.jsonPrimitive?.contentOrNull
            ?.uppercase()
            ?.take(4)
            ?: deriveShortCode(name)
        val id = code.lowercase()
        val (c1, c2) = paletteForTeam(code)
        return Team(
            id = id,
            code = code,
            name = name,
            shortName = name.substringBefore(" "),
            primaryColorHex = c1,
            secondaryColorHex = c2,
            isInternational = true
        )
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
            0xFF1D4ED8 to 0xFF38BDF8,
            0xFF059669 to 0xFF34D399,
            0xFFF59E0B to 0xFF10B981,
            0xFFDC2626 to 0xFFFB7185,
            0xFF6D28D9 to 0xFFA78BFA,
            0xFF0284C7 to 0xFFFACC15,
            0xFF0F766E to 0xFF2DD4BF,
            0xFF881337 to 0xFFF43F5E
        )
        return palette[abs(code.hashCode()) % palette.size]
    }
}
