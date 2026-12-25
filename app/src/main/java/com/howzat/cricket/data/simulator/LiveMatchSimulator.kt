package com.howzat.cricket.data.simulator

import com.howzat.cricket.data.model.BallEvent
import com.howzat.cricket.data.model.BallOutcomeType
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.MatchFormat
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.data.model.WormPoint
import java.util.UUID
import kotlin.random.Random

/**
 * Realistic cricket ball-by-ball simulator ticking live matches with weighted outcomes,
 * over rollovers, striker/bowler updates, momentum worm points, and rich commentary.
 */
class LiveMatchSimulator(private val random: Random = Random.Default) {

    fun tickMatch(match: CricketMatch): CricketMatch {
        if (match.status != MatchStatus.LIVE) return match
        val currentIdx = match.innings.indexOfFirst { it.isCurrent }.takeIf { it >= 0 } ?: return match
        val innings = match.innings[currentIdx]
        val maxBalls = match.format.maxOvers * 6

        if (innings.wickets >= 10 || innings.legalBalls >= maxBalls) {
            return match.copy(
                status = MatchStatus.COMPLETED,
                statusNote = "Innings complete • Final score ${innings.runs}/${innings.wickets}"
            )
        }

        val outcome = pickWeightedOutcome(match.format)
        val isLegal = outcome != BallOutcomeType.WIDE && outcome != BallOutcomeType.NO_BALL
        val runsAdded = when (outcome) {
            BallOutcomeType.DOT, BallOutcomeType.WICKET -> 0
            BallOutcomeType.RUN -> listOf(1, 1, 1, 2, 2, 3).random(random)
            BallOutcomeType.FOUR -> 4
            BallOutcomeType.SIX -> 6
            BallOutcomeType.WIDE, BallOutcomeType.NO_BALL -> 1
        }
        val wicketAdded = if (outcome == BallOutcomeType.WICKET) 1 else 0

        val newLegalBalls = innings.legalBalls + if (isLegal) 1 else 0
        val newRuns = innings.runs + runsAdded
        val newWickets = (innings.wickets + wicketAdded).coerceAtMost(10)
        val overLabel = "${newLegalBalls / 6}.${newLegalBalls % 6}"

        val batterName = innings.batting.firstOrNull { it.isOnStrike && !it.isOut }?.name
            ?: innings.batting.firstOrNull { !it.isOut }?.name
            ?: "Batter"
        val bowlerName = innings.bowling.firstOrNull { it.isCurrent }?.name
            ?: innings.bowling.firstOrNull()?.name
            ?: "Bowler"

        val shortLabel = when (outcome) {
            BallOutcomeType.DOT -> "0"
            BallOutcomeType.RUN -> "$runsAdded"
            BallOutcomeType.FOUR -> "4"
            BallOutcomeType.SIX -> "6"
            BallOutcomeType.WICKET -> "W"
            BallOutcomeType.WIDE -> "WD"
            BallOutcomeType.NO_BALL -> "NB"
        }

        val commentaryText = buildCommentary(overLabel, bowlerName, batterName, outcome, runsAdded)
        val ballEvent = BallEvent(
            id = UUID.randomUUID().toString(),
            overLabel = overLabel,
            shortLabel = shortLabel,
            outcome = outcome,
            runsAdded = runsAdded,
            commentary = commentaryText
        )

        val updatedBatting = innings.batting.map { line ->
            if (line.name == batterName && !line.isOut) {
                if (outcome == BallOutcomeType.WICKET) {
                    line.copy(balls = line.balls + 1, isOut = true, isOnStrike = false, dismissal = "c caught b $bowlerName")
                } else {
                    line.copy(
                        runs = line.runs + if (outcome != BallOutcomeType.WIDE) runsAdded else 0,
                        balls = line.balls + if (isLegal) 1 else 0,
                        fours = line.fours + if (outcome == BallOutcomeType.FOUR) 1 else 0,
                        sixes = line.sixes + if (outcome == BallOutcomeType.SIX) 1 else 0
                    )
                }
            } else line
        }

        val updatedBowling = innings.bowling.map { line ->
            if (line.isCurrent) {
                val whole = line.overs.toInt()
                val balls = ((line.overs - whole) * 10).toInt() + if (isLegal) 1 else 0
                val nextOvers = (whole + balls / 6) + (balls % 6) / 10.0
                line.copy(
                    overs = nextOvers,
                    runs = line.runs + runsAdded,
                    wickets = line.wickets + wicketAdded
                )
            } else line
        }

        val newFow = if (outcome == BallOutcomeType.WICKET) {
            innings.fallOfWickets + "$newRuns/$newWickets ($overLabel)"
        } else {
            innings.fallOfWickets
        }

        val newWorm = if (isLegal && (newLegalBalls % 6 == 0 || outcome == BallOutcomeType.WICKET)) {
            innings.wormPoints + WormPoint(
                over = (newLegalBalls / 6) + (newLegalBalls % 6) / 6f,
                cumulativeRuns = newRuns,
                isWicket = outcome == BallOutcomeType.WICKET
            )
        } else {
            innings.wormPoints
        }

        val updatedInnings = innings.copy(
            runs = newRuns,
            wickets = newWickets,
            legalBalls = newLegalBalls,
            batting = updatedBatting,
            bowling = updatedBowling,
            fallOfWickets = newFow,
            wormPoints = newWorm
        )

        val newInningsList = match.innings.toMutableList().apply { set(currentIdx, updatedInnings) }

        val targetReached = updatedInnings.target != null && newRuns >= updatedInnings.target
        val isMatchFinished = targetReached || newWickets >= 10 || newLegalBalls >= maxBalls

        val newStatus = if (isMatchFinished) MatchStatus.COMPLETED else MatchStatus.LIVE
        val newStatusNote = when {
            targetReached -> "${updatedInnings.teamCode} won by ${10 - newWickets} wickets!"
            updatedInnings.target != null -> ScoreFormatter.formatRequiredEquation(
                target = updatedInnings.target,
                runs = newRuns,
                maxBalls = maxBalls,
                bowledBalls = newLegalBalls
            )
            else -> "${updatedInnings.teamCode} batting • CRR ${ScoreFormatter.formatRate(updatedInnings.runRate)}"
        }

        val newThisOver = if (isLegal && newLegalBalls % 6 == 1 && match.thisOver.size >= 6) {
            listOf(ballEvent)
        } else {
            (match.thisOver + ballEvent).takeLast(6)
        }

        val isBurst = outcome == BallOutcomeType.FOUR ||
            outcome == BallOutcomeType.SIX ||
            outcome == BallOutcomeType.WICKET

        return match.copy(
            status = newStatus,
            statusNote = newStatusNote,
            innings = newInningsList,
            thisOver = newThisOver,
            commentary = (listOf(ballEvent) + match.commentary).take(40),
            lastBurstEvent = if (isBurst) ballEvent else match.lastBurstEvent
        )
    }

    private fun pickWeightedOutcome(format: MatchFormat): BallOutcomeType {
        val roll = random.nextInt(100)
        return when (format) {
            MatchFormat.T20I, MatchFormat.IPL, MatchFormat.BBL, MatchFormat.PSL, MatchFormat.WPL -> when {
                roll < 24 -> BallOutcomeType.DOT
                roll < 62 -> BallOutcomeType.RUN
                roll < 77 -> BallOutcomeType.FOUR
                roll < 86 -> BallOutcomeType.SIX
                roll < 92 -> BallOutcomeType.WICKET
                roll < 97 -> BallOutcomeType.WIDE
                else -> BallOutcomeType.NO_BALL
            }
            MatchFormat.ODI -> when {
                roll < 36 -> BallOutcomeType.DOT
                roll < 76 -> BallOutcomeType.RUN
                roll < 88 -> BallOutcomeType.FOUR
                roll < 92 -> BallOutcomeType.SIX
                roll < 96 -> BallOutcomeType.WICKET
                else -> BallOutcomeType.WIDE
            }
            MatchFormat.TEST -> when {
                roll < 58 -> BallOutcomeType.DOT
                roll < 84 -> BallOutcomeType.RUN
                roll < 93 -> BallOutcomeType.FOUR
                roll < 95 -> BallOutcomeType.SIX
                else -> BallOutcomeType.WICKET
            }
        }
    }

    private fun buildCommentary(
        over: String,
        bowler: String,
        batter: String,
        outcome: BallOutcomeType,
        runs: Int
    ): String = when (outcome) {
        BallOutcomeType.DOT -> "$over $bowler to $batter, good length on off stump, defended solidly with soft hands."
        BallOutcomeType.RUN -> "$over $bowler to $batter, worked into the gap for $runs run${if (runs > 1) "s" else ""}."
        BallOutcomeType.FOUR -> "$over $bowler to $batter, FOUR! Cracked through extra cover — pure timing!"
        BallOutcomeType.SIX -> "$over $bowler to $batter, SIX! Launched miles into the upper deck! Crowd erupts!"
        BallOutcomeType.WICKET -> "$over $bowler to $batter, OUT! Big breakthrough! Edged and taken cleanly!"
        BallOutcomeType.WIDE -> "$over $bowler to $batter, drifted down leg, called wide by the umpire."
        BallOutcomeType.NO_BALL -> "$over $bowler to $batter, overstepped! No ball — Free Hit coming up!"
    }
}
