package com.howzat.cricket

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.repository.CricketRepository
import com.howzat.cricket.ui.glass.FloatingNavItem
import com.howzat.cricket.ui.glass.GlassIconButton
import com.howzat.cricket.ui.glass.GlassScope
import com.howzat.cricket.ui.glass.MaterialGlassButtonGroup
import com.howzat.cricket.ui.glass.MaterialGlassFloatingToolbarWithFab
import com.howzat.cricket.ui.screens.FollowingScreen
import com.howzat.cricket.ui.screens.MatchDetailScreen
import com.howzat.cricket.ui.screens.MatchesHubScreen
import com.howzat.cricket.ui.screens.SettingsScreen
import com.howzat.cricket.ui.screens.SquadsScreen
import com.howzat.cricket.ui.theme.BroadcastCanvasBackground
import com.howzat.cricket.ui.theme.HowzatMotion
import com.howzat.cricket.ui.theme.HowzatTheme
import com.howzat.cricket.ui.theme.LocalHowzatColors
import com.howzat.cricket.widget.WidgetSync
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var deepLinkMatchId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkMatchId = extractMatchId(intent)

        val repository = CricketRepository.getInstance(this)

        setContent {
            val themeMode by repository.themeMode.collectAsState()
            val accentPalette by repository.accentPalette.collectAsState()
            HowzatTheme(themeMode = themeMode, accentPalette = accentPalette) {
                HowzatApp(
                    repository = repository,
                    initialMatchId = deepLinkMatchId,
                    onConsumeDeepLink = { deepLinkMatchId = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLinkMatchId = extractMatchId(intent)
    }

    private fun extractMatchId(intent: Intent?): String? {
        val fromExtra = intent?.getStringExtra(EXTRA_MATCH_ID)
        if (!fromExtra.isNullOrBlank()) return fromExtra
        return intent?.data?.lastPathSegment
    }

    companion object {
        const val EXTRA_MATCH_ID = "extra_match_id"
    }
}

@Composable
private fun HowzatApp(
    repository: CricketRepository,
    initialMatchId: String?,
    onConsumeDeepLink: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extras = LocalHowzatColors.current

    val matches by repository.matches.collectAsState()
    val feedState by repository.feedState.collectAsState()
    val quotaInfo by repository.quotaInfo.collectAsState()
    val teams by repository.teams.collectAsState()
    val squadCache by repository.squadCache.collectAsState()
    val scorecardCache by repository.scorecardCache.collectAsState()
    val favoriteMatchIds by repository.favoriteMatchIds.collectAsState()
    val followedTeams by repository.followedTeams.collectAsState()
    val themeMode by repository.themeMode.collectAsState()
    val accentPalette by repository.accentPalette.collectAsState()
    val apiKey by repository.apiKey.collectAsState()
    val baseUrl by repository.baseUrl.collectAsState()

    var currentTab by remember { mutableStateOf("matches") }
    var matchFilter by remember { mutableStateOf(MatchFilter.ALL) }
    var selectedMatchId by remember { mutableStateOf<String?>(null) }
    var detailTab by remember { mutableIntStateOf(0) }
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(initialMatchId) {
        if (!initialMatchId.isNullOrBlank()) {
            selectedMatchId = initialMatchId
            onConsumeDeepLink()
        }
    }

    LaunchedEffect(matches, favoriteMatchIds, followedTeams) {
        WidgetSync.updateAll(context)
    }

    val liveCount = matches.count { it.status == MatchStatus.LIVE }
    val activeMatch = selectedMatchId?.let { id -> matches.firstOrNull { it.id == id } }
    val navItems = remember(liveCount) {
        listOf(
            FloatingNavItem("matches", "Matches", Icons.Rounded.SportsCricket, badgeCount = liveCount),
            FloatingNavItem("following", "Following", Icons.Rounded.Star),
            FloatingNavItem("squads", "Squads", Icons.Rounded.Groups),
            FloatingNavItem("settings", "Settings", Icons.Rounded.Settings)
        )
    }

    val triggerRefresh: () -> Unit = {
        scope.launch {
            isRefreshing = true
            repository.refreshNow()
            delay(450L)
            isRefreshing = false
        }
    }

    GlassScope(
        modifier = Modifier.fillMaxSize(),
        backdrop = {
            BroadcastCanvasBackground {
                AnimatedContent(
                    targetState = activeMatch,
                    transitionSpec = {
                        if (targetState != null && initialState == null) {
                            (slideInHorizontally(animationSpec = HowzatMotion.snappy()) { it / 2 } + fadeIn())
                                .togetherWith(slideOutHorizontally(animationSpec = HowzatMotion.snappy()) { -it / 4 } + fadeOut())
                        } else if (targetState == null && initialState != null) {
                            (slideInHorizontally(animationSpec = HowzatMotion.snappy()) { -it / 4 } + fadeIn())
                                .togetherWith(slideOutHorizontally(animationSpec = HowzatMotion.snappy()) { it / 2 } + fadeOut())
                        } else {
                            fadeIn().togetherWith(fadeOut())
                        }
                    },
                    label = "rootNav"
                ) { matchDetail ->
                    if (matchDetail != null) {
                        MatchDetailScreen(
                            match = matchDetail,
                            selectedTab = detailTab,
                            liveScorecard = scorecardCache[matchDetail.id].orEmpty(),
                            liveSquad = squadCache[matchDetail.id].orEmpty(),
                            onLoadDetails = { id -> scope.launch { repository.loadMatchDetails(id) } }
                        )
                    } else {
                        when (currentTab) {
                            "matches" -> MatchesHubScreen(
                                matches = matches,
                                feedState = feedState,
                                selectedFilter = matchFilter,
                                favoriteMatchIds = favoriteMatchIds,
                                followedTeams = followedTeams,
                                isRefreshing = isRefreshing,
                                onRefresh = triggerRefresh,
                                onMatchClick = {
                                    detailTab = 0
                                    selectedMatchId = it
                                },
                                onToggleFavorite = { repository.toggleFavoriteMatch(it) },
                                onSaveApiKey = { key -> repository.saveApiConfig(key, baseUrl) }
                            )

                            "following" -> FollowingScreen(
                                teams = teams,
                                followedTeams = followedTeams,
                                onToggleTeamScope = { teamId, scope ->
                                    repository.toggleTeamFollowScope(teamId, scope)
                                }
                            )

                            "squads" -> SquadsScreen(
                                teams = teams,
                                cachedPlayers = squadCache.values.flatten().distinctBy { it.id }
                            )

                            "settings" -> SettingsScreen(
                                themeMode = themeMode,
                                accentPalette = accentPalette,
                                apiKey = apiKey,
                                baseUrl = baseUrl,
                                quotaInfo = quotaInfo,
                                onThemeModeChange = { repository.setThemeMode(it) },
                                onAccentPaletteChange = { repository.setAccentPalette(it) },
                                onSaveApiConfig = { k, u -> repository.saveApiConfig(k, u) }
                            )
                        }
                    }
                }
            }
        },
        floatingOverlay = {
            if (activeMatch != null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassIconButton(
                            id = "detail_back",
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            onClick = { selectedMatchId = null }
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "${activeMatch.homeTeam.code} vs ${activeMatch.awayTeam.code}",
                            style = MaterialTheme.typography.titleLarge,
                            color = extras.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        GlassIconButton(
                            id = "detail_fav",
                            icon = if (activeMatch.id in favoriteMatchIds) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Pin match",
                            emphasized = activeMatch.id in favoriteMatchIds,
                            onClick = { repository.toggleFavoriteMatch(activeMatch.id) }
                        )
                    }
                    MaterialGlassButtonGroup(
                        groupId = "detail_tabs",
                        options = listOf("Summary", "Scorecard", "Squads"),
                        selectedIndex = detailTab,
                        onSelected = { detailTab = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (currentTab) {
                                "matches" -> "Howzat"
                                "following" -> "Following"
                                "squads" -> "Squads"
                                else -> "Settings"
                            },
                            style = MaterialTheme.typography.headlineLarge,
                            color = extras.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (currentTab == "matches") {
                        MaterialGlassButtonGroup(
                            groupId = "match_filters",
                            options = MatchFilter.entries.map { it.label },
                            selectedIndex = MatchFilter.entries.indexOf(matchFilter),
                            onSelected = { matchFilter = MatchFilter.entries[it] },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                MaterialGlassFloatingToolbarWithFab(
                    items = navItems,
                    selectedRoute = currentTab,
                    onSelect = { currentTab = it },
                    fabIcon = Icons.Rounded.Refresh,
                    fabContentDescription = "Refresh live scores",
                    onFabClick = triggerRefresh,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }
    )
}
