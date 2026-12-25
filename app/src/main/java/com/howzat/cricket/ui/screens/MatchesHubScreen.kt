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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.FollowScope
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.data.repository.CricketRepository
import com.howzat.cricket.data.repository.LiveFeedState
import com.howzat.cricket.ui.animations.CricketBallIndicator
import com.howzat.cricket.ui.animations.LiveStatusBadge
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
    followedTeams: Map<String, Set<FollowScope>>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onMatchClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSaveApiKey: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val colorScheme = MaterialTheme.colorScheme
    val filtered = remember(matches, selectedFilter, favoriteMatchIds, followedTeams) {
        CricketRepository.filterMatches(matches, selectedFilter, favoriteMatchIds, followedTeams)
    }

    val liveCount = matches.count { it.status == MatchStatus.LIVE }
    val upcomingCount = matches.count { it.status == MatchStatus.UPCOMING }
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
                        size = 32.dp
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
                top = 128.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (feedState) {
                LiveFeedState.NeedsApiKey -> {
                    item { ConnectLiveFeedCard(onConnect = onSaveApiKey) }
                }

                is LiveFeedState.Error -> {
                    item {
                        ExpressiveContentCard(
                            cornerRadius = 18.dp,
                            accentBorder = extras.wicketAccent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = extras.wicketAccent)
                                    Spacer(Modifier.width(10.dp))
                                    Text("Couldn't reach live feed", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                                }
                                Text(feedState.message, style = MaterialTheme.typography.bodyMedium, color = extras.inkSecondary)
                                Button(
                                    onClick = onRefresh,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Try Again")
                                }
                            }
                        }
                    }
                }

                LiveFeedState.Loading -> {
                    if (filtered.isEmpty()) {
                        item {
                            ExpressiveContentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CricketBallIndicator(isSpinning = true, size = 26.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Text("Loading live fixtures & results…", style = MaterialTheme.typography.titleSmall, color = extras.inkPrimary)
                                }
                            }
                        }
                    }
                }

                is LiveFeedState.Live -> {
                    if (filtered.isEmpty()) {
                        item {
                            ExpressiveContentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "No ${selectedFilter.label.lowercase()} matches",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = extras.inkPrimary
                                    )
                                    Text(
                                        text = "Pull down to refresh or pick another tab above.",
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (selectedFilter) {
                                MatchFilter.ALL -> "$liveCount Live  •  $upcomingCount Upcoming"
                                MatchFilter.LIVE -> "$liveCount Live Now"
                                MatchFilter.UPCOMING -> "$upcomingCount Upcoming Fixtures"
                                MatchFilter.RECENT -> "${filtered.size} Recent Results"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.inkSecondary
                        )
                        Text(
                            text = "${filtered.size} total",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.inkTertiary
                        )
                    }
                }

                items(filtered, key = { it.id }) { match ->
                    BroadcastMatchCard(
                        match = match,
                        isFollowed = CricketRepository.isMatchFollowed(match, favoriteMatchIds, followedTeams),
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
private fun BroadcastMatchCard(
    match: CricketMatch,
    isFollowed: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val colorScheme = MaterialTheme.colorScheme
    val homeInn = match.inningsFor(match.homeTeam.id)
    val awayInn = match.inningsFor(match.awayTeam.id)

    ExpressiveContentCard(
        cornerRadius = 18.dp,
        contentPadding = 14.dp,
        accentBorder = when {
            match.status == MatchStatus.LIVE -> extras.liveAccent
            isFollowed -> colorScheme.primary
            else -> null
        },
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Compact broadcast header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiveStatusBadge(status = match.status)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = match.format.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorScheme.primaryContainer.copy(alpha = 0.65f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = match.series,
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.inkTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(26.dp)) {
                    Icon(
                        imageVector = if (isFollowed) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Pin match",
                        tint = if (isFollowed) colorScheme.primary else extras.inkTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Home team with REAL LOGO
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamBadgeOrb(team = match.homeTeam, size = 32.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = match.homeTeam.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (homeInn?.isCurrent == true) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = extras.inkPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (match.status == MatchStatus.UPCOMING) "" else ScoreFormatter.formatScore(homeInn),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (homeInn?.isCurrent == true) extras.liveAccent else extras.inkPrimary
                )
            }

            Spacer(Modifier.height(8.dp))

            // Away team with REAL LOGO
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamBadgeOrb(team = match.awayTeam, size = 32.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = match.awayTeam.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (awayInn?.isCurrent == true) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = extras.inkPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (match.status == MatchStatus.UPCOMING) "" else ScoreFormatter.formatScore(awayInn),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (awayInn?.isCurrent == true) extras.liveAccent else extras.inkPrimary
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = extras.subtleDivider)
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.statusNote,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = when (match.status) {
                        MatchStatus.LIVE -> extras.liveAccent
                        MatchStatus.UPCOMING -> colorScheme.primary
                        MatchStatus.COMPLETED -> extras.inkSecondary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (match.status == MatchStatus.UPCOMING && match.startTimeLabel.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = match.startTimeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.inkTertiary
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
        cornerRadius = 20.dp,
        accentBorder = colorScheme.primary,
        contentPadding = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = colorScheme.onPrimaryContainer)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Connect Live Cricket Feed", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    Text("Live scores • Upcoming fixtures • Team logos", style = MaterialTheme.typography.labelSmall, color = colorScheme.primary)
                }
            }

            OutlinedTextField(
                value = apiKeyDraft,
                onValueChange = { apiKeyDraft = it },
                placeholder = { Text("Paste your CricketData.org API key", color = extras.inkTertiary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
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
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://cricketdata.org/")))
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Get Key")
                }

                Button(
                    onClick = { onConnect(apiKeyDraft) },
                    enabled = apiKeyDraft.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Connect", fontWeight = FontWeight.Bold, color = colorScheme.onPrimary)
                }
            }
        }
    }
}
