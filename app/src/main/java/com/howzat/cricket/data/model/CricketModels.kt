package com.howzat.cricket.data.model

import androidx.compose.runtime.Immutable

enum class MatchFormat(val label: String, val maxOvers: Int) {
    TEST("TEST", 90),
    ODI("ODI", 50),
    T20I("T20I", 20),
    IPL("IPL", 20),
    BBL("BBL", 20),
    PSL("PSL", 20),
    WPL("WPL", 20),
    DOMESTIC("DOM", 20);

    fun toFollowScope(): FollowScope = when (this) {
        TEST -> FollowScope.TEST
        ODI -> FollowScope.ODI
        T20I -> FollowScope.T20I
        IPL, BBL, PSL, WPL, DOMESTIC -> FollowScope.DOMESTIC
    }
}

enum class FollowScope(val label: String, val shortLabel: String) {
    ALL("All Formats", "ALL"),
    TEST("Tests", "TEST"),
    ODI("ODIs", "ODI"),
    T20I("T20Is", "T20I"),
    DOMESTIC("Leagues & Domestic", "LEAGUE")
}

enum class MatchStatus(val badge: String) {
    LIVE("LIVE"),
    UPCOMING("UPCOMING"),
    COMPLETED("FINAL")
}

enum class MatchFilter(val label: String) {
    ALL("All"),
    LIVE("Live"),
    UPCOMING("Upcoming"),
    RECENT("Results")
}

enum class WidgetFilter(val label: String) {
    ALL("All"),
    LIVE("Live"),
    FAVS("Favs")
}

enum class PlayerRole(val shortLabel: String, val fullLabel: String) {
    BAT("BAT", "Batter"),
    BOWL("BOWL", "Bowler"),
    AR("AR", "All-Rounder"),
    WK("WK", "Wicket-Keeper")
}

enum class BallOutcomeType {
    DOT, RUN, FOUR, SIX, WICKET, WIDE, NO_BALL
}

@Immutable
data class ApiQuotaInfo(
    val hitsToday: Int = 0,
    val hitsLimit: Int = 100
)

@Immutable
data class LiveMatchesResponse(
    val matches: List<CricketMatch>,
    val quota: ApiQuotaInfo = ApiQuotaInfo()
)

@Immutable
data class Team(
    val id: String,
    val code: String,
    val name: String,
    val shortName: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val isInternational: Boolean,
    val logoUrl: String? = null
)

@Immutable
data class Player(
    val id: String,
    val name: String,
    val teamId: String,
    val role: PlayerRole,
    val battingStyle: String,
    val bowlingStyle: String,
    val isPlayingXi: Boolean,
    val isCaptain: Boolean = false,
    val isKeeper: Boolean = false,
    val matches: Int,
    val runs: Int,
    val average: Double,
    val strikeRate: Double,
    val wickets: Int = 0,
    val economy: Double = 0.0,
    val recentForm: List<String> = emptyList()
)

@Immutable
data class BattingLine(
    val playerId: String,
    val name: String,
    val runs: Int,
    val balls: Int,
    val fours: Int,
    val sixes: Int,
    val dismissal: String = "not out",
    val isOnStrike: Boolean = false,
    val isOut: Boolean = false
) {
    val strikeRate: Double
        get() = if (balls == 0) 0.0 else (runs * 100.0) / balls
}

@Immutable
data class BowlingLine(
    val playerId: String,
    val name: String,
    val overs: Double,
    val maidens: Int,
    val runs: Int,
    val wickets: Int,
    val isCurrent: Boolean = false
) {
    val economy: Double
        get() {
            val whole = overs.toInt()
            val balls = ((overs - whole) * 10).toInt()
            val totalBalls = whole * 6 + balls
            return if (totalBalls == 0) 0.0 else (runs * 6.0) / totalBalls
        }
}

@Immutable
data class BallEvent(
    val id: String,
    val overLabel: String,
    val shortLabel: String,
    val outcome: BallOutcomeType,
    val runsAdded: Int,
    val commentary: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Immutable
data class WormPoint(
    val over: Float,
    val cumulativeRuns: Int,
    val isWicket: Boolean = false
)

@Immutable
data class Innings(
    val teamId: String,
    val teamCode: String,
    val runs: Int,
    val wickets: Int,
    val legalBalls: Int,
    val target: Int? = null,
    val batting: List<BattingLine>,
    val bowling: List<BowlingLine>,
    val fallOfWickets: List<String>,
    val wormPoints: List<WormPoint>,
    val isCurrent: Boolean = false,
    val rawScoreText: String? = null
) {
    val oversText: String
        get() = "${legalBalls / 6}.${legalBalls % 6}"

    val runRate: Double
        get() = if (legalBalls == 0) 0.0 else (runs * 6.0) / legalBalls

    val scoreText: String
        get() = rawScoreText?.takeIf { it.isNotBlank() } ?: "$runs/$wickets"
}

@Immutable
data class CricketMatch(
    val id: String,
    val series: String,
    val format: MatchFormat,
    val status: MatchStatus,
    val venue: String,
    val startTimeLabel: String,
    val tossNote: String,
    val statusNote: String,
    val homeTeam: Team,
    val awayTeam: Team,
    val innings: List<Innings>,
    val thisOver: List<BallEvent>,
    val commentary: List<BallEvent>,
    val lastBurstEvent: BallEvent? = null,
    val isFeatured: Boolean = false,
    val sortTimestampMs: Long = 0L
) {
    val activeInnings: Innings?
        get() = innings.firstOrNull { it.isCurrent } ?: innings.lastOrNull()

    fun inningsFor(teamId: String): Innings? =
        innings.lastOrNull { it.teamId == teamId }
}

object ScoreFormatter {
    fun formatScore(innings: Innings?): String {
        if (innings == null) return ""
        return innings.rawScoreText?.takeIf { it.isNotBlank() }
            ?: "${innings.runs}/${innings.wickets}"
    }

    fun formatOvers(legalBalls: Int): String = "${legalBalls / 6}.${legalBalls % 6} ov"

    fun formatRate(rate: Double): String = String.format(java.util.Locale.US, "%.2f", rate)

    fun formatAverage(avg: Double): String = String.format(java.util.Locale.US, "%.1f", avg)
}
