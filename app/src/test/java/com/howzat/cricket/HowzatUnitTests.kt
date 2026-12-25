package com.howzat.cricket

import com.howzat.cricket.data.local.SeedData
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.data.repository.CricketRepository
import com.howzat.cricket.data.simulator.LiveMatchSimulator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class HowzatUnitTests {

    @Test
    fun scoreFormatterFormatsCorrectly() {
        val indAus = SeedData.initialMatches.first { it.id == "m_ind_aus" }
        val active = indAus.activeInnings!!
        assertEquals("184/3", ScoreFormatter.formatScore(active))
        assertEquals("16.4 ov", ScoreFormatter.formatOvers(100))
        assertEquals("11.04", ScoreFormatter.formatRate(active.runRate))
    }

    @Test
    fun simulatorTicksLiveMatchAndAddsCommentary() {
        val simulator = LiveMatchSimulator(Random(42))
        val match = SeedData.initialMatches.first { it.id == "m_ind_aus" }
        val initialCommentaryCount = match.commentary.size
        val ticked = simulator.tickMatch(match)
        assertTrue(ticked.commentary.size >= initialCommentaryCount)
        assertTrue(ticked.activeInnings!!.runs >= match.activeInnings!!.runs)
    }

    @Test
    fun simulatorLeavesUpcomingMatchUnchanged() {
        val simulator = LiveMatchSimulator(Random(7))
        val upcoming = SeedData.initialMatches.first { it.status == MatchStatus.UPCOMING }
        val result = simulator.tickMatch(upcoming)
        assertEquals(upcoming, result)
    }

    @Test
    fun repositoryFilterPinsFavoritesAndRespectsStatus() {
        val all = SeedData.initialMatches
        val liveOnly = CricketRepository.filterMatches(all, MatchFilter.LIVE, emptySet(), emptySet())
        assertTrue(liveOnly.isNotEmpty())
        assertTrue(liveOnly.all { it.status == MatchStatus.LIVE })

        val pinnedTop = CricketRepository.filterMatches(all, MatchFilter.ALL, setOf("m_syd_mel"), emptySet())
        assertEquals("m_syd_mel", pinnedTop.first().id)
    }
}
