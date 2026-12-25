package com.howzat.cricket.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.Innings
import com.howzat.cricket.data.model.Player
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.ui.animations.LiveStatusBadge
import com.howzat.cricket.ui.animations.OdometerScoreText
import com.howzat.cricket.ui.animations.TeamBadgeOrb
import com.howzat.cricket.ui.glass.ExpressiveContentCard
import com.howzat.cricket.ui.theme.LocalHowzatColors

@Composable
fun MatchDetailScreen(
    match: CricketMatch,
    selectedTab: Int,
    liveScorecard: List<Innings>,
    liveSquad: List<Player>,
    onLoadDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val displayInnings = if (liveScorecard.isNotEmpty()) liveScorecard else match.innings

    LaunchedEffect(match.id) {
        onLoadDetails(match.id)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 132.dp, // Clear space beneath floating glass header & tabs
            bottom = 48.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Match summary card
        item {
            ExpressiveContentCard(
                accentBorder = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiveStatusBadge(status = match.status)
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = match.format.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.inkTertiary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = match.series,
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        val homeInn = match.inningsFor(match.homeTeam.id)
                        val awayInn = match.inningsFor(match.awayTeam.id)
                        Column {
                            TeamBadgeOrb(team = match.homeTeam, size = 44.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(match.homeTeam.code, style = MaterialTheme.typography.labelLarge, color = extras.inkSecondary)
                            OdometerScoreText(
                                text = ScoreFormatter.formatScore(homeInn),
                                style = MaterialTheme.typography.headlineMedium,
                                color = extras.inkPrimary
                            )
                            Text(
                                text = homeInn?.let { "${it.oversText} ov • CRR ${ScoreFormatter.formatRate(it.runRate)}" } ?: "Yet to bat",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.inkTertiary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TeamBadgeOrb(team = match.awayTeam, size = 44.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(match.awayTeam.code, style = MaterialTheme.typography.labelLarge, color = extras.inkSecondary)
                            OdometerScoreText(
                                text = ScoreFormatter.formatScore(awayInn),
                                style = MaterialTheme.typography.headlineMedium,
                                color = extras.inkPrimary
                            )
                            Text(
                                text = awayInn?.let { "${it.oversText} ov • CRR ${ScoreFormatter.formatRate(it.runRate)}" } ?: "Yet to bat",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.inkTertiary
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = extras.subtleDivider)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = match.statusNote,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = match.venue,
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.inkTertiary
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                // Summary / Live Info
                items(match.commentary, key = { it.id }) { event ->
                    ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = event.commentary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = extras.inkPrimary
                        )
                    }
                }
                if (match.commentary.isEmpty()) {
                    item {
                        ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = match.statusNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = extras.inkSecondary
                            )
                        }
                    }
                }
            }

            1 -> {
                // Real Scorecard fetched from /v1/match_scorecard
                if (displayInnings.isEmpty() || displayInnings.all { it.batting.isEmpty() }) {
                    item {
                        ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Live scorecard is loading or unavailable for this fixture from CricketData.org.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extras.inkSecondary
                            )
                        }
                    }
                } else {
                    items(displayInnings, key = { it.teamId }) { inn ->
                        ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(inn.teamCode, style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                                    if (inn.runs > 0 || inn.wickets > 0) {
                                        Text(
                                            text = "${inn.scoreText} (${inn.oversText} ov)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                HorizontalDivider(color = extras.subtleDivider)
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text("Batter", modifier = Modifier.weight(1.8f), style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                    Text("R", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                    Text("B", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                    Text("4s", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                    Text("6s", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                    Text("SR", modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                }
                                inn.batting.forEach { b ->
                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1.8f)) {
                                            Text(b.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = extras.inkPrimary)
                                            Text(b.dismissal, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text("${b.runs}", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = extras.inkPrimary)
                                        Text("${b.balls}", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall, color = extras.inkSecondary)
                                        Text("${b.fours}", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall, color = extras.inkSecondary)
                                        Text("${b.sixes}", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall, color = extras.inkSecondary)
                                        Text(ScoreFormatter.formatAverage(b.strikeRate), modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall, color = extras.inkSecondary)
                                    }
                                }
                                if (inn.bowling.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    HorizontalDivider(color = extras.subtleDivider)
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text("Bowler", modifier = Modifier.weight(2f), style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                        Text("O", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                        Text("R", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                        Text("W", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                        Text("ECON", modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                                    }
                                    inn.bowling.forEach { bw ->
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(bw.name, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodyMedium, color = extras.inkPrimary)
                                            Text("${bw.overs}", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall, color = extras.inkSecondary)
                                            Text("${bw.runs}", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall, color = extras.inkSecondary)
                                            Text("${bw.wickets}", modifier = Modifier.weight(0.5f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = extras.wicketAccent)
                                            Text(ScoreFormatter.formatRate(bw.economy), modifier = Modifier.weight(0.8f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall, color = extras.inkSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Real Squads fetched from /v1/match_squad
                if (liveSquad.isEmpty()) {
                    item {
                        ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Squad data is loading or not yet published for this match.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extras.inkSecondary
                            )
                        }
                    }
                } else {
                    items(liveSquad, key = { it.id }) { player ->
                        ExpressiveContentCard(contentPadding = 14.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(player.name, style = MaterialTheme.typography.titleSmall, color = extras.inkPrimary)
                                    Text(
                                        text = "${player.teamId.uppercase()} • ${player.role.fullLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extras.inkTertiary
                                    )
                                }
                                Text(
                                    text = player.battingStyle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
