package com.howzat.cricket.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.local.SeedData
import com.howzat.cricket.data.model.BallEvent
import com.howzat.cricket.data.model.BallOutcomeType
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.ui.animations.EventBurstOverlay
import com.howzat.cricket.ui.animations.LiveStatusBadge
import com.howzat.cricket.ui.animations.MomentumWormChart
import com.howzat.cricket.ui.animations.OdometerScoreText
import com.howzat.cricket.ui.animations.OverBallPills
import com.howzat.cricket.ui.animations.TeamBadgeOrb
import com.howzat.cricket.ui.glass.GlassButtonGroup
import com.howzat.cricket.ui.glass.GlassCard
import com.howzat.cricket.ui.glass.GlassIconButton
import com.howzat.cricket.ui.theme.LocalHowzatColors

@Composable
fun MatchDetailScreen(
    match: CricketMatch,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Live", "Scorecard", "Chart", "Squads")

    val activeInn = match.activeInnings

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 10.dp,
                bottom = 48.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Navigation header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${match.homeTeam.code} vs ${match.awayTeam.code}",
                            style = MaterialTheme.typography.titleLarge,
                            color = extras.inkPrimary
                        )
                        Text(
                            text = match.venue,
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.inkTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    GlassIconButton(
                        icon = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Pin match",
                        tint = if (isFavorite) extras.sixAccent else extras.inkPrimary,
                        onClick = onToggleFavorite
                    )
                }
            }

            // Score hero panel
            item {
                GlassCard(
                    elevated = true,
                    accentGlow = extras.liveAccent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiveStatusBadge(status = match.status)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = match.series,
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val homeInn = match.inningsFor(match.homeTeam.id)
                            val awayInn = match.inningsFor(match.awayTeam.id)
                            Column {
                                TeamBadgeOrb(team = match.homeTeam, size = 44.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(match.homeTeam.code, style = MaterialTheme.typography.labelLarge, color = extras.inkSecondary)
                                OdometerScoreText(
                                    text = ScoreFormatter.formatScore(homeInn),
                                    style = MaterialTheme.typography.headlineLarge,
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
                                    style = MaterialTheme.typography.headlineLarge,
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
                            color = extras.liveAccent
                        )
                        Text(
                            text = match.tossNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.inkTertiary
                        )
                    }
                }
            }

            // Tab switcher
            item {
                GlassButtonGroup(
                    options = tabs,
                    selectedIndex = selectedTab,
                    onSelected = { selectedTab = it }
                )
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    // Live tab: This Over + Commentary
                    if (match.thisOver.isNotEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    Text(
                                        text = "This Over",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = extras.inkSecondary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    OverBallPills(balls = match.thisOver)
                                }
                            }
                        }
                    }

                    if (activeInn != null && activeInn.batting.isNotEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "At the Crease",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = extras.inkSecondary
                                    )
                                    activeInn.batting.filter { !it.isOut }.take(2).forEach { bat ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = bat.name + if (bat.isOnStrike) " *" else "",
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                color = extras.inkPrimary
                                            )
                                            Text(
                                                text = "${bat.runs} (${bat.balls})  •  SR ${ScoreFormatter.formatAverage(bat.strikeRate)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = extras.liveAccent
                                            )
                                        }
                                    }
                                    activeInn.bowling.firstOrNull { it.isCurrent }?.let { bowl ->
                                        HorizontalDivider(color = extras.subtleDivider)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${bowl.name} (bowling)",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = extras.inkSecondary
                                            )
                                            Text(
                                                text = "${bowl.wickets}/${bowl.runs} (${bowl.overs} ov)",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = extras.inkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Ball-by-Ball Commentary",
                            style = MaterialTheme.typography.titleMedium,
                            color = extras.inkSecondary,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }

                    items(match.commentary, key = { it.id }) { event ->
                        CommentaryItemCard(event)
                    }
                }

                1 -> {
                    // Scorecard tab
                    if (match.innings.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Scorecard will appear once the match begins.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extras.inkSecondary
                                )
                            }
                        }
                    } else {
                        items(match.innings, key = { it.teamId }) { inn ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${inn.teamCode} Innings",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extras.inkPrimary
                                        )
                                        Text(
                                            text = "${inn.scoreText} (${inn.oversText} ov)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = extras.liveAccent
                                        )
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
                                                Text(b.dismissal, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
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
                                    if (inn.fallOfWickets.isNotEmpty()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Fall of Wickets: ${inn.fallOfWickets.joinToString("  •  ")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extras.inkTertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Chart tab
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Text(
                                    text = "Momentum & Run Progression",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = extras.inkPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Cumulative runs by over with wicket markers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.inkTertiary
                                )
                                Spacer(Modifier.height(14.dp))
                                MomentumWormChart(innings = match.innings)
                            }
                        }
                    }
                }

                3 -> {
                    // Squads tab
                    val homeSquad = SeedData.playersForTeam(match.homeTeam.id)
                    val awaySquad = SeedData.playersForTeam(match.awayTeam.id)

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${match.homeTeam.name} Squad", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                                if (homeSquad.isEmpty()) {
                                    Text("Squad list announced shortly before toss.", style = MaterialTheme.typography.bodySmall, color = extras.inkTertiary)
                                } else {
                                    homeSquad.forEach { p ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(p.name + if (p.isCaptain) " (C)" else if (p.isKeeper) " (WK)" else "", style = MaterialTheme.typography.bodyMedium, color = extras.inkPrimary)
                                            Text(if (p.isPlayingXi) "XI • ${p.role.shortLabel}" else "Bench • ${p.role.shortLabel}", style = MaterialTheme.typography.labelSmall, color = if (p.isPlayingXi) extras.liveAccent else extras.inkTertiary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${match.awayTeam.name} Squad", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                                if (awaySquad.isEmpty()) {
                                    Text("Squad list announced shortly before toss.", style = MaterialTheme.typography.bodySmall, color = extras.inkTertiary)
                                } else {
                                    awaySquad.forEach { p ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(p.name + if (p.isCaptain) " (C)" else if (p.isKeeper) " (WK)" else "", style = MaterialTheme.typography.bodyMedium, color = extras.inkPrimary)
                                            Text(if (p.isPlayingXi) "XI • ${p.role.shortLabel}" else "Bench • ${p.role.shortLabel}", style = MaterialTheme.typography.labelSmall, color = if (p.isPlayingXi) extras.liveAccent else extras.inkTertiary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dynamic event burst overlay on FOUR / SIX / WICKET
        EventBurstOverlay(event = match.lastBurstEvent)
    }
}

@Composable
private fun CommentaryItemCard(event: BallEvent) {
    val extras = LocalHowzatColors.current
    val badgeColor = when (event.outcome) {
        BallOutcomeType.FOUR -> extras.fourAccent
        BallOutcomeType.SIX -> extras.sixAccent
        BallOutcomeType.WICKET -> extras.wicketAccent
        BallOutcomeType.RUN -> extras.liveAccent.copy(alpha = 0.7f)
        else -> extras.subtleDivider
    }
    GlassCard(
        cornerRadius = 18.dp,
        contentPadding = 12.dp,
        accentGlow = when (event.outcome) {
            BallOutcomeType.FOUR, BallOutcomeType.SIX, BallOutcomeType.WICKET -> badgeColor.copy(alpha = 0.5f)
            else -> null
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = event.shortLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = if (event.outcome == BallOutcomeType.DOT) extras.inkPrimary else Color.White
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = event.commentary,
                style = MaterialTheme.typography.bodyMedium,
                color = extras.inkPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
