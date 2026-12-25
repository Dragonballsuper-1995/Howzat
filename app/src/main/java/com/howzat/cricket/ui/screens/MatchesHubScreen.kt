package com.howzat.cricket.ui.screens

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.data.repository.CricketRepository
import com.howzat.cricket.ui.animations.CricketBallIndicator
import com.howzat.cricket.ui.animations.LiveStatusBadge
import com.howzat.cricket.ui.animations.OdometerScoreText
import com.howzat.cricket.ui.animations.OverBallPills
import com.howzat.cricket.ui.animations.TeamBadgeOrb
import com.howzat.cricket.ui.glass.GlassButtonGroup
import com.howzat.cricket.ui.glass.GlassCard
import com.howzat.cricket.ui.glass.GlassIconButton
import com.howzat.cricket.ui.glass.GlassTiltCard
import com.howzat.cricket.ui.theme.HowzatMotion
import com.howzat.cricket.ui.theme.LocalHowzatColors
import com.howzat.cricket.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesHubScreen(
    matches: List<CricketMatch>,
    favoriteMatchIds: Set<String>,
    favoriteTeamIds: Set<String>,
    themeMode: ThemeMode,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onMatchClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    var selectedFilter by remember { mutableStateOf(MatchFilter.ALL) }
    val filtered = remember(matches, selectedFilter, favoriteMatchIds, favoriteTeamIds) {
        CricketRepository.filterMatches(matches, selectedFilter, favoriteMatchIds, favoriteTeamIds)
    }

    val liveCount = matches.count { it.status == MatchStatus.LIVE }
    val featuredMatch = filtered.firstOrNull { it.isFeatured && it.status == MatchStatus.LIVE }
        ?: filtered.firstOrNull { it.status == MatchStatus.LIVE }
    val listMatches = if (featuredMatch != null && selectedFilter == MatchFilter.ALL) {
        filtered.filter { it.id != featuredMatch.id }
    } else {
        filtered
    }

    val pullState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = pullState,
        indicator = {
            if (isRefreshing || pullState.distanceFraction > 0.08f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 12.dp)
                ) {
                    CricketBallIndicator(
                        isSpinning = isRefreshing,
                        pullFraction = pullState.distanceFraction.coerceIn(0f, 1f),
                        size = 34.dp
                    )
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top expressive header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Howzat",
                            style = MaterialTheme.typography.headlineLarge,
                            color = extras.inkPrimary
                        )
                        Text(
                            text = "$liveCount live matches • Liquid Scoreboard",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extras.liveAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    GlassIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Refresh scores",
                        onClick = onRefresh
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(
                        icon = if (extras.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Toggle theme",
                        onClick = onCycleTheme
                    )
                }
            }

            // Connected Liquid Glass segmented filter group
            item {
                GlassButtonGroup(
                    options = MatchFilter.entries.map { it.label },
                    selectedIndex = MatchFilter.entries.indexOf(selectedFilter),
                    onSelected = { selectedFilter = MatchFilter.entries[it] }
                )
            }

            // Featured Hero Live Tilt Card
            if (featuredMatch != null && (selectedFilter == MatchFilter.ALL || selectedFilter == MatchFilter.LIVE)) {
                item(key = "hero_${featuredMatch.id}") {
                    FeaturedMatchHeroCard(
                        match = featuredMatch,
                        isFavorite = featuredMatch.id in favoriteMatchIds,
                        onClick = { onMatchClick(featuredMatch.id) },
                        onToggleFavorite = { onToggleFavorite(featuredMatch.id) }
                    )
                }
            }

            // Section header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (selectedFilter) {
                            MatchFilter.ALL -> "All Fixtures & Scores"
                            MatchFilter.LIVE -> "Live Right Now"
                            MatchFilter.UPCOMING -> "Coming Up"
                            MatchFilter.RECENT -> "Recent Results"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = extras.inkSecondary
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${listMatches.size} matches",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.inkTertiary
                    )
                }
            }

            items(listMatches, key = { it.id }) { match ->
                MatchRowCard(
                    match = match,
                    isFavorite = match.id in favoriteMatchIds ||
                        match.homeTeam.id in favoriteTeamIds ||
                        match.awayTeam.id in favoriteTeamIds,
                    onClick = { onMatchClick(match.id) },
                    onToggleFavorite = { onToggleFavorite(match.id) },
                    modifier = Modifier.animateContentSize(HowzatMotion.snappy())
                )
            }
        }
    }
}

@Composable
private fun FeaturedMatchHeroCard(
    match: CricketMatch,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val extras = LocalHowzatColors.current
    val homeInn = match.inningsFor(match.homeTeam.id)
    val awayInn = match.inningsFor(match.awayTeam.id)

    GlassTiltCard(
        teamColorStart = Color(match.homeTeam.primaryColorHex),
        teamColorEnd = Color(match.awayTeam.primaryColorHex),
        accentGlow = extras.liveAccent,
        onClick = onClick,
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
                    text = match.format.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.inkSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(extras.subtleDivider)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Pin match",
                        tint = if (isFavorite) extras.sixAccent else extras.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = match.series,
                style = MaterialTheme.typography.labelMedium,
                color = extras.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(14.dp))

            // Home & Away big score rows with odometer digits
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TeamBadgeOrb(team = match.homeTeam, size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = match.homeTeam.code,
                                style = MaterialTheme.typography.titleLarge,
                                color = extras.inkPrimary
                            )
                            Text(
                                text = homeInn?.let { ScoreFormatter.formatOvers(it.legalBalls) } ?: "—",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.inkTertiary
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OdometerScoreText(
                        text = ScoreFormatter.formatScore(homeInn),
                        style = MaterialTheme.typography.displayMedium,
                        color = extras.inkPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = match.awayTeam.code,
                                style = MaterialTheme.typography.titleLarge,
                                color = extras.inkPrimary
                            )
                            Text(
                                text = awayInn?.let { ScoreFormatter.formatOvers(it.legalBalls) } ?: "—",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.inkTertiary
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        TeamBadgeOrb(team = match.awayTeam, size = 40.dp)
                    }
                    Spacer(Modifier.height(6.dp))
                    OdometerScoreText(
                        text = ScoreFormatter.formatScore(awayInn),
                        style = MaterialTheme.typography.headlineMedium,
                        color = extras.inkSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = extras.subtleDivider)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.statusNote,
                    style = MaterialTheme.typography.labelLarge,
                    color = extras.liveAccent,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (match.thisOver.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "THIS OVER",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.inkTertiary
                    )
                    Spacer(Modifier.width(10.dp))
                    OverBallPills(balls = match.thisOver)
                }
            }
        }
    }
}

@Composable
private fun MatchRowCard(
    match: CricketMatch,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val homeInn = match.inningsFor(match.homeTeam.id)
    val awayInn = match.inningsFor(match.awayTeam.id)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        accentGlow = if (match.status == MatchStatus.LIVE) extras.liveAccent.copy(alpha = 0.55f) else null,
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiveStatusBadge(status = match.status)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${match.format.label}  •  ${match.series}",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.inkTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) extras.sixAccent else extras.inkTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Home team row
            TeamScoreRow(
                teamName = match.homeTeam.name,
                teamCode = match.homeTeam.code,
                teamPrimary = Color(match.homeTeam.primaryColorHex),
                teamSecondary = Color(match.homeTeam.secondaryColorHex),
                scoreText = if (match.status == MatchStatus.UPCOMING) "" else ScoreFormatter.formatScore(homeInn),
                oversText = homeInn?.let { "(${it.oversText} ov)" } ?: "",
                isBatting = homeInn?.isCurrent == true
            )

            Spacer(Modifier.height(8.dp))

            // Away team row
            TeamScoreRow(
                teamName = match.awayTeam.name,
                teamCode = match.awayTeam.code,
                teamPrimary = Color(match.awayTeam.primaryColorHex),
                teamSecondary = Color(match.awayTeam.secondaryColorHex),
                scoreText = if (match.status == MatchStatus.UPCOMING) "" else ScoreFormatter.formatScore(awayInn),
                oversText = awayInn?.let { "(${it.oversText} ov)" } ?: "",
                isBatting = awayInn?.isCurrent == true
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = if (match.status == MatchStatus.UPCOMING) {
                    "${match.startTimeLabel}  •  ${match.venue}"
                } else {
                    match.statusNote
                },
                style = MaterialTheme.typography.labelMedium,
                color = when (match.status) {
                    MatchStatus.LIVE -> extras.liveAccent
                    MatchStatus.UPCOMING -> extras.upcomingAccent
                    MatchStatus.COMPLETED -> extras.inkSecondary
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TeamScoreRow(
    teamName: String,
    teamCode: String,
    teamPrimary: Color,
    teamSecondary: Color,
    scoreText: String,
    oversText: String,
    isBatting: Boolean
) {
    val extras = LocalHowzatColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(teamPrimary.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = teamCode.take(2),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = teamName,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (isBatting) FontWeight.ExtraBold else FontWeight.SemiBold
            ),
            color = extras.inkPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (oversText.isNotEmpty()) {
            Text(
                text = oversText,
                style = MaterialTheme.typography.bodySmall,
                color = extras.inkTertiary,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
        if (scoreText.isNotEmpty()) {
            OdometerScoreText(
                text = scoreText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (isBatting) extras.liveAccent else extras.inkPrimary
            )
        }
    }
}
