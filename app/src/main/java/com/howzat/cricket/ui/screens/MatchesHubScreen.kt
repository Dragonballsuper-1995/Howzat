package com.howzat.cricket.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.data.repository.CricketRepository
import com.howzat.cricket.data.repository.LiveFeedState
import com.howzat.cricket.ui.animations.CricketBallIndicator
import com.howzat.cricket.ui.animations.LiveStatusBadge
import com.howzat.cricket.ui.animations.OdometerScoreText
import com.howzat.cricket.ui.animations.TeamBadgeOrb
import com.howzat.cricket.ui.glass.ExpressiveContentCard
import com.howzat.cricket.ui.glass.PressShape
import com.howzat.cricket.ui.theme.LocalHowzatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesHubScreen(
    matches: List<CricketMatch>,
    feedState: LiveFeedState,
    selectedFilter: MatchFilter,
    favoriteMatchIds: Set<String>,
    favoriteTeamIds: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onMatchClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSaveApiKey: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val colorScheme = MaterialTheme.colorScheme
    val filtered = remember(matches, selectedFilter, favoriteMatchIds, favoriteTeamIds) {
        CricketRepository.filterMatches(matches, selectedFilter, favoriteMatchIds, favoriteTeamIds)
    }

    val liveCount = matches.count { it.status == MatchStatus.LIVE }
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
                top = 132.dp, // Space below floating glass header & filter bar
                bottom = 112.dp // Space above floating 64dp MaterialGlass toolbar + FAB
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (feedState) {
                LiveFeedState.NeedsApiKey -> {
                    item {
                        ConnectLiveFeedCard(onConnect = onSaveApiKey)
                    }
                }

                is LiveFeedState.Error -> {
                    item {
                        ExpressiveContentCard(
                            accentBorder = extras.wicketAccent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = extras.wicketAccent)
                                    Spacer(Modifier.width(10.dp))
                                    Text("Live Feed Unavailable", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                                }
                                Text(
                                    text = feedState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extras.inkSecondary
                                )
                                Button(
                                    onClick = onRefresh,
                                    shape = RoundedCornerShape(99.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retry Live Fetch")
                                }
                            }
                        }
                    }
                }

                LiveFeedState.Loading -> {
                    if (filtered.isEmpty()) {
                        item {
                            ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CricketBallIndicator(isSpinning = true, size = 28.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Text("Fetching live cricket scores…", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                                }
                            }
                        }
                    }
                }

                is LiveFeedState.Live -> {
                    if (filtered.isEmpty()) {
                        item {
                            ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "No ${selectedFilter.label.lowercase()} matches right now",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extras.inkPrimary
                                    )
                                    Text(
                                        text = "Pull down to refresh or switch filters above to see live API fixtures.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extras.inkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filtered.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (liveCount > 0) "$liveCount Live • ${filtered.size} Shown" else "${filtered.size} Matches",
                            style = MaterialTheme.typography.labelLarge,
                            color = extras.inkSecondary
                        )
                    }
                }

                items(filtered, key = { it.id }) { match ->
                    MatchRowCard(
                        match = match,
                        isFavorite = match.id in favoriteMatchIds ||
                            match.homeTeam.id in favoriteTeamIds ||
                            match.awayTeam.id in favoriteTeamIds,
                        onClick = { onMatchClick(match.id) },
                        onToggleFavorite = { onToggleFavorite(match.id) },
                        modifier = Modifier.animateContentSize(PressShape.actorSpring())
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectLiveFeedCard(
    onConnect: (String) -> Unit
) {
    val context = LocalContext.current
    val extras = LocalHowzatColors.current
    val colorScheme = MaterialTheme.colorScheme
    var apiKeyDraft by remember { mutableStateOf("") }

    ExpressiveContentCard(
        accentBorder = colorScheme.primary,
        contentPadding = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Connect Live Cricket Data",
                        style = MaterialTheme.typography.titleLarge,
                        color = extras.inkPrimary
                    )
                    Text(
                        text = "100% real-time scores • Zero mock data",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary
                    )
                }
            }

            Text(
                text = "Howzat streams real matches, scorecards, and squads directly from CricketData.org. Grab a free API key and paste it below to go live.",
                style = MaterialTheme.typography.bodyMedium,
                color = extras.inkSecondary
            )

            OutlinedTextField(
                value = apiKeyDraft,
                onValueChange = { apiKeyDraft = it },
                placeholder = { Text("Paste your CricketData.org API key", color = extras.inkTertiary) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = extras.subtleDivider,
                    focusedTextColor = extras.inkPrimary,
                    unfocusedTextColor = extras.inkPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://cricketdata.org/"))
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Get Free Key")
                }

                Button(
                    onClick = { onConnect(apiKeyDraft) },
                    enabled = apiKeyDraft.isNotBlank(),
                    shape = RoundedCornerShape(99.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Go Live",
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.onPrimary
                    )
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

    ExpressiveContentCard(
        modifier = modifier.fillMaxWidth(),
        accentBorder = if (match.status == MatchStatus.LIVE) MaterialTheme.colorScheme.primary else null,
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
                        contentDescription = "Pin match",
                        tint = if (isFavorite) extras.sixAccent else extras.inkTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            TeamScoreRow(
                teamName = match.homeTeam.name,
                teamCode = match.homeTeam.code,
                teamPrimary = Color(match.homeTeam.primaryColorHex),
                scoreText = if (match.status == MatchStatus.UPCOMING) "" else homeInn?.let { ScoreFormatter.formatScore(it) }.orEmpty(),
                oversText = homeInn?.let { "(${it.oversText} ov)" }.orEmpty(),
                isBatting = homeInn?.isCurrent == true
            )

            Spacer(Modifier.height(8.dp))

            TeamScoreRow(
                teamName = match.awayTeam.name,
                teamCode = match.awayTeam.code,
                teamPrimary = Color(match.awayTeam.primaryColorHex),
                scoreText = if (match.status == MatchStatus.UPCOMING) "" else awayInn?.let { ScoreFormatter.formatScore(it) }.orEmpty(),
                oversText = awayInn?.let { "(${it.oversText} ov)" }.orEmpty(),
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
                    MatchStatus.LIVE -> MaterialTheme.colorScheme.primary
                    MatchStatus.UPCOMING -> extras.upcomingAccent
                    MatchStatus.COMPLETED -> extras.inkSecondary
                },
                maxLines = 2,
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
                .background(teamPrimary.copy(alpha = 0.92f)),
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
                color = if (isBatting) MaterialTheme.colorScheme.primary else extras.inkPrimary
            )
        }
    }
}
