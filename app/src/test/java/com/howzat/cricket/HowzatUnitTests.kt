package com.howzat.cricket

import com.howzat.cricket.data.api.CricketDataApiClient
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.data.repository.CricketRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HowzatUnitTests {

    private val client = CricketDataApiClient()

    @Test
    fun parsesRealCurrentMatchesJsonCorrectly() {
        val sampleResponse = """
            {
              "status": "success",
              "data": [
                {
                  "id": "match-101",
                  "name": "India vs Australia, 3rd T20I",
                  "matchType": "t20",
                  "status": "India need 12 runs in 8 balls",
                  "venue": "Wankhede Stadium, Mumbai",
                  "dateTimeGMT": "2026-12-25T14:00:00",
                  "teams": ["India", "Australia"],
                  "teamInfo": [
                    { "name": "India", "shortname": "IND" },
                    { "name": "Australia", "shortname": "AUS" }
                  ],
                  "score": [
                    { "r": 182, "w": 6, "o": 20.0, "inning": "Australia Inning 1" },
                    { "r": 171, "w": 4, "o": 18.4, "inning": "India Inning 1" }
                  ],
                  "matchStarted": true,
                  "matchEnded": false
                },
                {
                  "id": "match-102",
                  "name": "England vs South Africa, 1st ODI",
                  "matchType": "odi",
                  "status": "Match not started",
                  "venue": "Lord's, London",
                  "dateTimeGMT": "2026-12-26T10:30:00",
                  "teams": ["England", "South Africa"],
                  "matchStarted": false,
                  "matchEnded": false
                }
              ]
            }
        """.trimIndent()

        val matches = client.parseCurrentMatches(sampleResponse)
        assertEquals(2, matches.size)

        val live = matches.first()
        assertEquals(MatchStatus.LIVE, live.status)
        assertEquals("IND", live.homeTeam.code)
        assertEquals("AUS", live.awayTeam.code)
        assertEquals("171/4", ScoreFormatter.formatScore(live.activeInnings))
        assertEquals("18.4 ov", ScoreFormatter.formatOvers(live.activeInnings!!.legalBalls))

        val upcoming = matches.last()
        assertEquals(MatchStatus.UPCOMING, upcoming.status)

        val liveOnly = CricketRepository.filterMatches(matches, MatchFilter.LIVE, emptySet(), emptySet())
        assertEquals(1, liveOnly.size)
        assertEquals("match-101", liveOnly.first().id)
    }

    @Test
    fun parsesRealScorecardJsonCorrectly() {
        val sampleScorecard = """
            {
              "status": "success",
              "data": {
                "scorecard": [
                  {
                    "inning": "India Inning 1",
                    "batting": [
                      {
                        "batsman": { "id": "p1", "name": "Suryakumar Yadav" },
                        "dismissal-text": "not out",
                        "r": 64,
                        "b": 32,
                        "4s": 6,
                        "6s": 4
                      }
                    ],
                    "bowling": [
                      {
                        "bowler": { "id": "b1", "name": "Pat Cummins" },
                        "o": 3.4,
                        "m": 0,
                        "r": 34,
                        "w": 1
                      }
                    ]
                  }
                ]
              }
            }
        """.trimIndent()

        val innings = client.parseScorecard(sampleScorecard)
        assertEquals(1, innings.size)
        assertEquals("Suryakumar Yadav", innings.first().batting.first().name)
        assertEquals(64, innings.first().batting.first().runs)
        assertEquals(200.0, innings.first().batting.first().strikeRate, 0.1)
        assertEquals("Pat Cummins", innings.first().bowling.first().name)
        assertTrue(innings.first().bowling.first().wickets == 1)
    }

    @Test
    fun parsesRealSquadsJsonCorrectly() {
        val sampleSquad = """
            {
              "status": "success",
              "data": [
                {
                  "teamName": "India",
                  "shortname": "IND",
                  "players": [
                    {
                      "id": "p_ind_1",
                      "name": "Jasprit Bumrah",
                      "role": "Bowler",
                      "battingStyle": "Right Handed Bat",
                      "bowlingStyle": "Right-arm fast"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val squad = client.parseSquads(sampleSquad)
        assertEquals(1, squad.size)
        assertEquals("Jasprit Bumrah", squad.first().name)
        assertEquals("ind", squad.first().teamId)
    }
}
