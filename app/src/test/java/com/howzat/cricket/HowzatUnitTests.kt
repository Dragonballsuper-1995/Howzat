package com.howzat.cricket

import com.howzat.cricket.data.api.CricketDataApiClient
import com.howzat.cricket.data.model.FollowScope
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.repository.CricketRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HowzatUnitTests {

    private val client = CricketDataApiClient()

    @Test
    fun parsesCricScoreWithUpcomingFixturesLogosAndQuota() {
        val sample = """
            {
              "status": "success",
              "info": { "hitsToday": 28, "hitsLimit": 100 },
              "data": [
                {
                  "id": "fix-1",
                  "t1": "Brisbane Heat [BRH]",
                  "t2": "Hobart Hurricanes [HBH]",
                  "t1s": "",
                  "t2s": "",
                  "t1img": "https://g.cricapi.com/iapi/128.webp?w=48",
                  "t2img": "https://h.cricapi.com/img/icon512.png",
                  "status": "Match starts at Jan 01, 08:15 GMT",
                  "ms": "fixture",
                  "matchType": "t20",
                  "dateTimeGMT": "2027-01-01T08:15:00",
                  "series": "Big Bash League 2026-27"
                },
                {
                  "id": "res-1",
                  "t1": "India [IND]",
                  "t2": "Australia [AUS]",
                  "t1s": "182/6 (20)",
                  "t2s": "175/8 (20)",
                  "t1img": "https://g.cricapi.com/iapi/ind.webp?w=48",
                  "t2img": "https://g.cricapi.com/iapi/aus.webp?w=48",
                  "status": "India won by 7 runs",
                  "ms": "result",
                  "matchType": "t20",
                  "dateTimeGMT": "2026-12-25T13:30:00",
                  "series": "Australia tour of India, 2026"
                }
              ]
            }
        """.trimIndent()

        val resp = client.parseCricScore(sample)
        assertEquals(28, resp.quota.hitsToday)
        assertEquals(100, resp.quota.hitsLimit)
        assertEquals(2, resp.matches.size)

        val upcoming = resp.matches.first { it.id == "fix-1" }
        assertEquals(MatchStatus.UPCOMING, upcoming.status)
        assertEquals("BRH", upcoming.homeTeam.code)
        assertEquals("https://g.cricapi.com/iapi/128.webp?w=48", upcoming.homeTeam.logoUrl)
        // Generic placeholder icon512.png is filtered out so monogram fallback shows cleanly
        assertNull(upcoming.awayTeam.logoUrl)

        val completed = resp.matches.first { it.id == "res-1" }
        assertEquals(MatchStatus.COMPLETED, completed.status)
        assertEquals("182/6 (20)", completed.innings.first().rawScoreText)

        // Verify per-format team following
        val indOdiOnly = mapOf("ind" to setOf(FollowScope.ODI))
        assertFalse(CricketRepository.isMatchFollowed(completed, emptySet(), indOdiOnly))

        val indT20i = mapOf("ind" to setOf(FollowScope.T20I))
        assertTrue(CricketRepository.isMatchFollowed(completed, emptySet(), indT20i))

        val upcomingFilter = CricketRepository.filterMatches(resp.matches, MatchFilter.UPCOMING, emptySet(), emptyMap())
        assertEquals(1, upcomingFilter.size)
        assertEquals("fix-1", upcomingFilter.first().id)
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
    }
}
