package com.howzat.cricket.data.local

import com.howzat.cricket.data.model.BallEvent
import com.howzat.cricket.data.model.BallOutcomeType
import com.howzat.cricket.data.model.BattingLine
import com.howzat.cricket.data.model.BowlingLine
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.Innings
import com.howzat.cricket.data.model.MatchFormat
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.Player
import com.howzat.cricket.data.model.PlayerRole
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.data.model.WormPoint

object SeedData {

    val teamInd = Team("ind", "IND", "India", "India", 0xFF1D4ED8, 0xFF38BDF8, true)
    val teamAus = Team("aus", "AUS", "Australia", "Australia", 0xFFF59E0B, 0xFF10B981, true)
    val teamEng = Team("eng", "ENG", "England", "England", 0xFF2563EB, 0xFFEF4444, true)
    val teamSa = Team("sa", "SA", "South Africa", "South Africa", 0xFF059669, 0xFFFBBF24, true)
    val teamNz = Team("nz", "NZ", "New Zealand", "New Zealand", 0xFF334155, 0xFF94A3B8, true)
    val teamPak = Team("pak", "PAK", "Pakistan", "Pakistan", 0xFF047857, 0xFF34D399, true)
    val teamSl = Team("sl", "SL", "Sri Lanka", "Sri Lanka", 0xFF1E40AF, 0xFFFACC15, true)
    val teamWi = Team("wi", "WI", "West Indies", "West Indies", 0xFF881337, 0xFFF43F5E, true)

    val teamMi = Team("mi", "MI", "Mumbai Indians", "Mumbai", 0xFF0284C7, 0xFFFACC15, false)
    val teamCsk = Team("csk", "CSK", "Chennai Super Kings", "Chennai", 0xFFEAB308, 0xFF0EA5E9, false)
    val teamRcb = Team("rcb", "RCB", "Royal Challengers Bengaluru", "Bengaluru", 0xFFDC2626, 0xFF111827, false)
    val teamKkr = Team("kkr", "KKR", "Kolkata Knight Riders", "Kolkata", 0xFF6D28D9, 0xFFF59E0B, false)
    val teamSyd = Team("syd", "SIX", "Sydney Sixers", "Sydney", 0xFFEC4899, 0xFFBE185D, false)
    val teamMel = Team("mel", "STA", "Melbourne Stars", "Melbourne", 0xFF16A34A, 0xFF052E16, false)
    val teamMiW = Team("miw", "MI-W", "Mumbai Indians Women", "Mumbai W", 0xFF0369A1, 0xFFFB923C, false)
    val teamDelW = Team("delw", "DC-W", "Delhi Capitals Women", "Delhi W", 0xFF2563EB, 0xFFEF4444, false)

    val allTeams: List<Team> = listOf(
        teamInd, teamAus, teamEng, teamSa, teamNz, teamPak, teamSl, teamWi,
        teamMi, teamCsk, teamRcb, teamKkr, teamSyd, teamMel, teamMiW, teamDelW
    )

    val allPlayers: List<Player> = listOf(
        // IND
        Player("ind_1", "Suryakumar Yadav", "ind", PlayerRole.BAT, "Right-hand bat", "Right-arm med", true, isCaptain = true, matches = 78, runs = 2598, average = 40.6, strikeRate = 167.9, recentForm = listOf("68", "41*", "12", "83", "54")),
        Player("ind_2", "Shubman Gill", "ind", PlayerRole.BAT, "Right-hand bat", "Off-break", true, matches = 56, runs = 2110, average = 44.0, strikeRate = 141.2, recentForm = listOf("52", "104*", "29", "44", "67")),
        Player("ind_3", "Rishabh Pant", "ind", PlayerRole.WK, "Left-hand bat", "—", true, isKeeper = true, matches = 76, runs = 1984, average = 35.4, strikeRate = 146.5, recentForm = listOf("38", "62*", "19", "45", "31")),
        Player("ind_4", "Hardik Pandya", "ind", PlayerRole.AR, "Right-hand bat", "Right-arm fast-med", true, matches = 112, runs = 1785, average = 28.8, strikeRate = 149.1, wickets = 92, economy = 8.1, recentForm = listOf("34* & 2/28", "18 & 1/31", "49 & 0/22")),
        Player("ind_5", "Jasprit Bumrah", "ind", PlayerRole.BOWL, "Right-hand bat", "Right-arm fast", true, matches = 70, runs = 42, average = 6.0, strikeRate = 85.7, wickets = 89, economy = 6.27, recentForm = listOf("3/18", "2/14", "1/24", "4/21")),
        Player("ind_6", "Kuldeep Yadav", "ind", PlayerRole.BOWL, "Left-hand bat", "Left-arm wrist spin", true, matches = 40, runs = 76, average = 10.8, strikeRate = 92.4, wickets = 69, economy = 6.72, recentForm = listOf("2/26", "3/17", "1/30")),
        Player("ind_7", "Tilak Varma", "ind", PlayerRole.BAT, "Left-hand bat", "Off-break", false, matches = 24, runs = 720, average = 48.0, strikeRate = 152.3, recentForm = listOf("72*", "107*", "34")),
        // AUS
        Player("aus_1", "Travis Head", "aus", PlayerRole.BAT, "Left-hand bat", "Off-break", true, matches = 42, runs = 1490, average = 38.2, strikeRate = 158.5, recentForm = listOf("76", "34", "92", "18", "51")),
        Player("aus_2", "Mitchell Marsh", "aus", PlayerRole.AR, "Right-hand bat", "Right-arm fast-med", true, isCaptain = true, matches = 65, runs = 1620, average = 33.7, strikeRate = 142.1, wickets = 19, economy = 7.9, recentForm = listOf("48", "12", "61*", "29")),
        Player("aus_3", "Glenn Maxwell", "aus", PlayerRole.AR, "Right-hand bat", "Off-break", true, matches = 113, runs = 2640, average = 30.0, strikeRate = 155.8, wickets = 43, economy = 7.6, recentForm = listOf("44", "19", "104*", "27")),
        Player("aus_4", "Pat Cummins", "aus", PlayerRole.BOWL, "Right-hand bat", "Right-arm fast", true, matches = 57, runs = 210, average = 14.0, strikeRate = 118.0, wickets = 66, economy = 7.38, recentForm = listOf("2/29", "3/25", "1/34")),
        Player("aus_5", "Adam Zampa", "aus", PlayerRole.BOWL, "Right-hand bat", "Leg-break", true, matches = 92, runs = 98, average = 9.8, strikeRate = 94.0, wickets = 115, economy = 7.12, recentForm = listOf("3/21", "1/33", "2/24")),
        Player("aus_6", "Josh Inglis", "aus", PlayerRole.WK, "Right-hand bat", "—", false, isKeeper = true, matches = 28, runs = 685, average = 31.1, strikeRate = 149.7, recentForm = listOf("58", "24", "42*")),
        // ENG
        Player("eng_1", "Jos Buttler", "eng", PlayerRole.WK, "Right-hand bat", "—", true, isCaptain = true, isKeeper = true, matches = 128, runs = 3450, average = 36.7, strikeRate = 148.2, recentForm = listOf("84", "45", "19", "71*")),
        Player("eng_2", "Harry Brook", "eng", PlayerRole.BAT, "Right-hand bat", "Right-arm med", true, matches = 44, runs = 1320, average = 42.6, strikeRate = 147.8, recentForm = listOf("66", "48*", "91")),
        Player("eng_3", "Jofra Archer", "eng", PlayerRole.BOWL, "Right-hand bat", "Right-arm fast", true, matches = 34, runs = 140, average = 11.6, strikeRate = 122.0, wickets = 49, economy = 6.95, recentForm = listOf("3/22", "2/30", "1/28")),
        // SA
        Player("sa_1", "Aiden Markram", "sa", PlayerRole.AR, "Right-hand bat", "Off-break", true, isCaptain = true, matches = 52, runs = 1520, average = 36.2, strikeRate = 144.8, wickets = 14, economy = 7.4, recentForm = listOf("59", "31", "74*")),
        Player("sa_2", "Heinrich Klaasen", "sa", PlayerRole.WK, "Right-hand bat", "—", true, isKeeper = true, matches = 56, runs = 1340, average = 34.3, strikeRate = 156.9, recentForm = listOf("81", "22", "49*")),
        Player("sa_3", "Kagiso Rabada", "sa", PlayerRole.BOWL, "Left-hand bat", "Right-arm fast", true, matches = 64, runs = 188, average = 12.5, strikeRate = 114.2, wickets = 84, economy = 7.35, recentForm = listOf("2/31", "3/19", "1/27")),
        // MI
        Player("mi_1", "Rohit Sharma", "mi", PlayerRole.BAT, "Right-hand bat", "Off-break", true, matches = 257, runs = 6628, average = 29.7, strikeRate = 131.5, recentForm = listOf("68", "44", "105*", "23")),
        Player("mi_2", "Ishan Kishan", "mi", PlayerRole.WK, "Left-hand bat", "—", true, isKeeper = true, matches = 105, runs = 2644, average = 28.4, strikeRate = 136.2, recentForm = listOf("42", "69", "19")),
        Player("mi_3", "Jasprit Bumrah (MI)", "mi", PlayerRole.BOWL, "Right-hand bat", "Right-arm fast", true, matches = 133, runs = 68, average = 8.5, strikeRate = 92.0, wickets = 165, economy = 7.30, recentForm = listOf("3/14", "2/21", "4/18")),
        // CSK
        Player("csk_1", "Ruturaj Gaikwad", "csk", PlayerRole.BAT, "Right-hand bat", "Off-break", true, isCaptain = true, matches = 66, runs = 2380, average = 41.8, strikeRate = 136.9, recentForm = listOf("62*", "47", "108*", "15")),
        Player("csk_2", "Ravindra Jadeja", "csk", PlayerRole.AR, "Left-hand bat", "Slow left-arm", true, matches = 240, runs = 2959, average = 27.4, strikeRate = 129.7, wickets = 160, economy = 7.62, recentForm = listOf("34* & 2/22", "18 & 1/29")),
        Player("csk_3", "MS Dhoni", "csk", PlayerRole.WK, "Right-hand bat", "—", true, isKeeper = true, matches = 264, runs = 5243, average = 39.1, strikeRate = 137.5, recentForm = listOf("28*", "37*", "16*")),
        // RCB / KKR / Others
        Player("rcb_1", "Virat Kohli", "rcb", PlayerRole.BAT, "Right-hand bat", "Right-arm med", true, matches = 252, runs = 8004, average = 38.7, strikeRate = 132.0, recentForm = listOf("77", "113*", "51", "42")),
        Player("kkr_1", "Sunil Narine", "kkr", PlayerRole.AR, "Left-hand bat", "Off-break", true, matches = 177, runs = 1534, average = 17.6, strikeRate = 165.8, wickets = 180, economy = 6.73, recentForm = listOf("48 & 2/21", "85 & 1/26")),
        Player("miw_1", "Harmanpreet Kaur", "miw", PlayerRole.AR, "Right-hand bat", "Off-break", true, isCaptain = true, matches = 24, runs = 684, average = 38.0, strikeRate = 141.5, wickets = 9, economy = 7.2, recentForm = listOf("66*", "41", "54")),
        Player("delw_1", "Meg Lanning", "delw", PlayerRole.BAT, "Right-hand bat", "—", true, isCaptain = true, matches = 25, runs = 762, average = 42.3, strikeRate = 134.1, recentForm = listOf("51", "72", "38"))
    )

    fun playersForTeam(teamId: String): List<Player> =
        allPlayers.filter { it.teamId == teamId }

    private fun buildIndAusWorm(): List<WormPoint> = listOf(
        WormPoint(1f, 8), WormPoint(2f, 19), WormPoint(3f, 27), WormPoint(4f, 41),
        WormPoint(5f, 48, isWicket = true), WormPoint(6f, 58), WormPoint(7f, 67),
        WormPoint(8f, 79), WormPoint(9f, 88), WormPoint(10f, 102), WormPoint(11f, 114, isWicket = true),
        WormPoint(12f, 126), WormPoint(13f, 139), WormPoint(14f, 151), WormPoint(15f, 162, isWicket = true),
        WormPoint(16f, 174), WormPoint(16.4f, 184)
    )

    private fun buildAusWorm(): List<WormPoint> = listOf(
        WormPoint(1f, 6), WormPoint(2f, 14), WormPoint(3f, 25), WormPoint(4f, 36, isWicket = true),
        WormPoint(5f, 45), WormPoint(6f, 52), WormPoint(7f, 61), WormPoint(8f, 70, isWicket = true),
        WormPoint(9f, 81), WormPoint(10f, 92), WormPoint(11f, 99, isWicket = true),
        WormPoint(12f, 109), WormPoint(13f, 118), WormPoint(14f, 129, isWicket = true),
        WormPoint(15f, 141), WormPoint(16f, 149), WormPoint(17f, 158, isWicket = true),
        WormPoint(18f, 166, isWicket = true), WormPoint(19f, 173), WormPoint(20f, 189, isWicket = true)
    )

    val initialMatches: List<CricketMatch> = listOf(
        CricketMatch(
            id = "m_ind_aus",
            series = "Border-Gavaskar T20I Series • 3rd T20I",
            format = MatchFormat.T20I,
            status = MatchStatus.LIVE,
            venue = "Wankhede Stadium, Mumbai",
            startTimeLabel = "LIVE NOW",
            tossNote = "Australia won the toss and elected to bat first",
            statusNote = "India need 6 runs in 20 balls",
            homeTeam = teamInd,
            awayTeam = teamAus,
            isFeatured = true,
            innings = listOf(
                Innings(
                    teamId = "aus",
                    teamCode = "AUS",
                    runs = 189,
                    wickets = 7,
                    legalBalls = 120,
                    batting = listOf(
                        BattingLine("aus_1", "Travis Head", 76, 41, 9, 4, "c Pant b Bumrah", isOut = true),
                        BattingLine("aus_2", "Mitchell Marsh", 38, 26, 3, 2, "b Kuldeep", isOut = true),
                        BattingLine("aus_3", "Glenn Maxwell", 44, 24, 4, 3, "lbw b Pandya", isOut = true),
                        BattingLine("aus_4", "Pat Cummins", 14, 11, 1, 0, "not out")
                    ),
                    bowling = listOf(
                        BowlingLine("ind_5", "Jasprit Bumrah", 4.0, 0, 24, 3),
                        BowlingLine("ind_6", "Kuldeep Yadav", 4.0, 0, 31, 2),
                        BowlingLine("ind_4", "Hardik Pandya", 4.0, 0, 38, 2)
                    ),
                    fallOfWickets = listOf("36/1 (3.5)", "70/2 (7.4)", "99/3 (10.5)", "129/4 (13.3)", "158/5 (16.4)", "166/6 (17.5)", "189/7 (20.0)"),
                    wormPoints = buildAusWorm(),
                    isCurrent = false
                ),
                Innings(
                    teamId = "ind",
                    teamCode = "IND",
                    runs = 184,
                    wickets = 3,
                    legalBalls = 100,
                    target = 190,
                    batting = listOf(
                        BattingLine("ind_2", "Shubman Gill", 48, 30, 6, 1, "c Head b Cummins", isOut = true),
                        BattingLine("ind_1", "Suryakumar Yadav", 68, 32, 6, 4, "not out", isOnStrike = true),
                        BattingLine("ind_3", "Rishabh Pant", 29, 17, 3, 1, "b Zampa", isOut = true),
                        BattingLine("ind_4", "Hardik Pandya", 31, 15, 2, 2, "not out")
                    ),
                    bowling = listOf(
                        BowlingLine("aus_4", "Pat Cummins", 3.4, 0, 34, 1, isCurrent = true),
                        BowlingLine("aus_5", "Adam Zampa", 4.0, 0, 36, 1),
                        BowlingLine("aus_3", "Glenn Maxwell", 2.0, 0, 22, 0)
                    ),
                    fallOfWickets = listOf("48/1 (4.5)", "114/2 (10.6)", "162/3 (14.4)"),
                    wormPoints = buildIndAusWorm(),
                    isCurrent = true
                )
            ),
            thisOver = listOf(
                BallEvent("b1", "16.1", "1", BallOutcomeType.RUN, 1, "16.1 Cummins to Pandya, tapped to mid-on for a sharp single."),
                BallEvent("b2", "16.2", "4", BallOutcomeType.FOUR, 4, "16.2 Cummins to Suryakumar, wristy whip over square leg! Races to the fence."),
                BallEvent("b3", "16.3", "0", BallOutcomeType.DOT, 0, "16.3 Cummins to Suryakumar, sharp bouncer, ducked underneath nicely."),
                BallEvent("b4", "16.4", "6", BallOutcomeType.SIX, 6, "16.4 Cummins to Suryakumar, CLASSIC SUPA-SHOT! Launched high over fine leg for SIX!")
            ),
            commentary = listOf(
                BallEvent("b4", "16.4", "6", BallOutcomeType.SIX, 6, "16.4 Cummins to Suryakumar, CLASSIC SUPA-SHOT! Launched high over fine leg for SIX!"),
                BallEvent("b3", "16.3", "0", BallOutcomeType.DOT, 0, "16.3 Cummins to Suryakumar, sharp bouncer, ducked underneath nicely."),
                BallEvent("b2", "16.2", "4", BallOutcomeType.FOUR, 4, "16.2 Cummins to Suryakumar, wristy whip over square leg! Races to the fence."),
                BallEvent("b1", "16.1", "1", BallOutcomeType.RUN, 1, "16.1 Cummins to Pandya, tapped to mid-on for a sharp single.")
            )
        ),
        CricketMatch(
            id = "m_mi_csk",
            series = "IPL 2026 • Match 24 (El Clasico)",
            format = MatchFormat.IPL,
            status = MatchStatus.LIVE,
            venue = "MA Chidambaram Stadium, Chennai",
            startTimeLabel = "LIVE NOW",
            tossNote = "Chennai Super Kings won the toss and bowled first",
            statusNote = "Mumbai Indians batting • Run Rate 9.95",
            homeTeam = teamMi,
            awayTeam = teamCsk,
            innings = listOf(
                Innings(
                    teamId = "mi",
                    teamCode = "MI",
                    runs = 141,
                    wickets = 2,
                    legalBalls = 85,
                    batting = listOf(
                        BattingLine("mi_1", "Rohit Sharma", 68, 39, 7, 3, "not out", isOnStrike = true),
                        BattingLine("mi_2", "Ishan Kishan", 42, 28, 5, 1, "c Dhoni b Jadeja", isOut = true),
                        BattingLine("ind_1", "Suryakumar Yadav", 26, 15, 2, 2, "not out")
                    ),
                    bowling = listOf(
                        BowlingLine("csk_2", "Ravindra Jadeja", 3.1, 0, 27, 1, isCurrent = true)
                    ),
                    fallOfWickets = listOf("52/1 (5.4)", "99/2 (10.3)"),
                    wormPoints = listOf(
                        WormPoint(2f, 18), WormPoint(4f, 39), WormPoint(6f, 56, true),
                        WormPoint(8f, 78), WormPoint(10f, 96), WormPoint(12f, 118, true), WormPoint(14.1f, 141)
                    ),
                    isCurrent = true
                )
            ),
            thisOver = listOf(
                BallEvent("mc1", "14.1", "4", BallOutcomeType.FOUR, 4, "14.1 Jadeja to Rohit, glides past short third man with surgical precision.")
            ),
            commentary = listOf(
                BallEvent("mc1", "14.1", "4", BallOutcomeType.FOUR, 4, "14.1 Jadeja to Rohit, glides past short third man with surgical precision.")
            )
        ),
        CricketMatch(
            id = "m_eng_sa",
            series = "Champions ODI Series • 2nd ODI",
            format = MatchFormat.ODI,
            status = MatchStatus.LIVE,
            venue = "Lord's Cricket Ground, London",
            startTimeLabel = "LIVE NOW",
            tossNote = "England chose to bat first",
            statusNote = "England 238/4 • Powerplay 3 underway",
            homeTeam = teamEng,
            awayTeam = teamSa,
            innings = listOf(
                Innings(
                    teamId = "eng",
                    teamCode = "ENG",
                    runs = 238,
                    wickets = 4,
                    legalBalls = 254,
                    batting = listOf(
                        BattingLine("eng_1", "Jos Buttler", 84, 68, 9, 3, "not out", isOnStrike = true),
                        BattingLine("eng_2", "Harry Brook", 66, 59, 6, 2, "not out")
                    ),
                    bowling = listOf(
                        BowlingLine("sa_3", "Kagiso Rabada", 8.2, 1, 44, 2, isCurrent = true)
                    ),
                    fallOfWickets = listOf("41/1 (7.3)", "92/2 (17.1)", "138/3 (26.4)", "162/4 (31.2)"),
                    wormPoints = listOf(
                        WormPoint(5f, 29), WormPoint(10f, 58), WormPoint(15f, 84),
                        WormPoint(20f, 112), WormPoint(25f, 134), WormPoint(30f, 155),
                        WormPoint(35f, 189), WormPoint(40f, 218), WormPoint(42.2f, 238)
                    ),
                    isCurrent = true
                )
            ),
            thisOver = listOf(
                BallEvent("es1", "42.1", "1", BallOutcomeType.RUN, 1, "42.1 Rabada to Buttler, driven down to long-off."),
                BallEvent("es2", "42.2", "2", BallOutcomeType.RUN, 2, "42.2 Rabada to Brook, clipped neatly into the deep mid-wicket pocket.")
            ),
            commentary = listOf(
                BallEvent("es2", "42.2", "2", BallOutcomeType.RUN, 2, "42.2 Rabada to Brook, clipped neatly into the deep mid-wicket pocket."),
                BallEvent("es1", "42.1", "1", BallOutcomeType.RUN, 1, "42.1 Rabada to Buttler, driven down to long-off.")
            )
        ),
        CricketMatch(
            id = "m_miw_delw",
            series = "WPL 2026 • Qualifier 1",
            format = MatchFormat.WPL,
            status = MatchStatus.LIVE,
            venue = "Brabourne Stadium, Mumbai",
            startTimeLabel = "LIVE NOW",
            tossNote = "Delhi Capitals Women elected to field",
            statusNote = "MI-W building a strong total",
            homeTeam = teamMiW,
            awayTeam = teamDelW,
            innings = listOf(
                Innings(
                    teamId = "miw",
                    teamCode = "MI-W",
                    runs = 112,
                    wickets = 3,
                    legalBalls = 74,
                    batting = listOf(
                        BattingLine("miw_1", "Harmanpreet Kaur", 49, 29, 6, 2, "not out", isOnStrike = true)
                    ),
                    bowling = listOf(
                        BowlingLine("delw_1", "Shikha Pandey", 3.2, 0, 22, 1, isCurrent = true)
                    ),
                    fallOfWickets = listOf("28/1 (3.4)", "64/2 (7.5)", "89/3 (10.1)"),
                    wormPoints = listOf(
                        WormPoint(2f, 16), WormPoint(4f, 34), WormPoint(6f, 52),
                        WormPoint(8f, 68), WormPoint(10f, 89), WormPoint(12.2f, 112)
                    ),
                    isCurrent = true
                )
            ),
            thisOver = listOf(
                BallEvent("mw1", "12.1", "0", BallOutcomeType.DOT, 0, "12.1 Pandey to Harmanpreet, solidly defended back."),
                BallEvent("mw2", "12.2", "4", BallOutcomeType.FOUR, 4, "12.2 Pandey to Harmanpreet, lofted cleanly over extra cover!")
            ),
            commentary = listOf(
                BallEvent("mw2", "12.2", "4", BallOutcomeType.FOUR, 4, "12.2 Pandey to Harmanpreet, lofted cleanly over extra cover!"),
                BallEvent("mw1", "12.1", "0", BallOutcomeType.DOT, 0, "12.1 Pandey to Harmanpreet, solidly defended back.")
            )
        ),
        CricketMatch(
            id = "m_rcb_kkr",
            series = "IPL 2026 • Match 25",
            format = MatchFormat.IPL,
            status = MatchStatus.UPCOMING,
            venue = "M. Chinnaswamy Stadium, Bengaluru",
            startTimeLabel = "Today • 7:30 PM IST",
            tossNote = "Toss at 7:00 PM IST",
            statusNote = "Starts in 2h 15m",
            homeTeam = teamRcb,
            awayTeam = teamKkr,
            innings = emptyList(),
            thisOver = emptyList(),
            commentary = listOf(
                BallEvent("rk0", "Pre", "INFO", BallOutcomeType.DOT, 0, "Pitch report: True bounce, lightning-fast outfield. Expect 200+ totals.")
            )
        ),
        CricketMatch(
            id = "m_nz_pak",
            series = "Trans-Tasman T20I Cup • 1st T20I",
            format = MatchFormat.T20I,
            status = MatchStatus.UPCOMING,
            venue = "Eden Park, Auckland",
            startTimeLabel = "Tomorrow • 11:40 AM IST",
            tossNote = "Toss 30 mins before start",
            statusNote = "Starts tomorrow",
            homeTeam = teamNz,
            awayTeam = teamPak,
            innings = emptyList(),
            thisOver = emptyList(),
            commentary = listOf(
                BallEvent("np0", "Pre", "INFO", BallOutcomeType.DOT, 0, "Eden Park's short straight boundaries favor big hitters.")
            )
        ),
        CricketMatch(
            id = "m_sl_wi",
            series = "Island Trophy • 3rd ODI",
            format = MatchFormat.ODI,
            status = MatchStatus.COMPLETED,
            venue = "R. Premadasa Stadium, Colombo",
            startTimeLabel = "Completed",
            tossNote = "Sri Lanka won the toss and batted first",
            statusNote = "Sri Lanka won by 28 runs",
            homeTeam = teamSl,
            awayTeam = teamWi,
            innings = listOf(
                Innings(
                    teamId = "sl",
                    teamCode = "SL",
                    runs = 276,
                    wickets = 8,
                    legalBalls = 300,
                    batting = emptyList(),
                    bowling = emptyList(),
                    fallOfWickets = listOf("45/1", "112/2", "188/4", "242/6"),
                    wormPoints = listOf(WormPoint(10f, 52), WormPoint(20f, 108), WormPoint(30f, 166), WormPoint(40f, 224), WormPoint(50f, 276))
                ),
                Innings(
                    teamId = "wi",
                    teamCode = "WI",
                    runs = 248,
                    wickets = 10,
                    legalBalls = 286,
                    target = 277,
                    batting = emptyList(),
                    bowling = emptyList(),
                    fallOfWickets = listOf("38/1", "94/3", "158/5", "221/8", "248/10"),
                    wormPoints = listOf(WormPoint(10f, 48), WormPoint(20f, 96), WormPoint(30f, 154), WormPoint(40f, 206), WormPoint(47.4f, 248))
                )
            ),
            thisOver = emptyList(),
            commentary = listOf(
                BallEvent("sw_end", "47.4", "W", BallOutcomeType.WICKET, 0, "WICKET! Castled! Sri Lanka seal the series 2-1 in front of a roaring Colombo crowd.")
            )
        ),
        CricketMatch(
            id = "m_syd_mel",
            series = "BBL 2026 • Derby Classic",
            format = MatchFormat.BBL,
            status = MatchStatus.COMPLETED,
            venue = "Sydney Cricket Ground",
            startTimeLabel = "Completed",
            tossNote = "Melbourne Stars batted first",
            statusNote = "Sydney Sixers won by 5 wickets (4 balls left)",
            homeTeam = teamSyd,
            awayTeam = teamMel,
            innings = listOf(
                Innings(
                    teamId = "mel",
                    teamCode = "STA",
                    runs = 164,
                    wickets = 6,
                    legalBalls = 120,
                    batting = emptyList(),
                    bowling = emptyList(),
                    fallOfWickets = emptyList(),
                    wormPoints = listOf(WormPoint(5f, 38), WormPoint(10f, 82), WormPoint(15f, 121), WormPoint(20f, 164))
                ),
                Innings(
                    teamId = "syd",
                    teamCode = "SIX",
                    runs = 168,
                    wickets = 5,
                    legalBalls = 116,
                    target = 165,
                    batting = emptyList(),
                    bowling = emptyList(),
                    fallOfWickets = emptyList(),
                    wormPoints = listOf(WormPoint(5f, 44), WormPoint(10f, 89), WormPoint(15f, 134), WormPoint(19.2f, 168))
                )
            ),
            thisOver = emptyList(),
            commentary = listOf(
                BallEvent("sm_end", "19.2", "6", BallOutcomeType.SIX, 6, "MAXIMUM! Straight back over the sightscreen to win the Sydney Derby!")
            )
        )
    )
}
