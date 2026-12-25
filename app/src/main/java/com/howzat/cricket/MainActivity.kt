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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.repository.CricketRepository
import com.howzat.cricket.ui.glass.FloatingNavItem
import com.howzat.cricket.ui.glass.GlassFloatingToolbar
import com.howzat.cricket.ui.screens.FavoritesScreen
import com.howzat.cricket.ui.screens.MatchDetailScreen
import com.howzat.cricket.ui.screens.MatchesHubScreen
import com.howzat.cricket.ui.screens.SquadsScreen
import com.howzat.cricket.ui.theme.HowzatMotion
import com.howzat.cricket.ui.theme.HowzatTheme
import com.howzat.cricket.ui.theme.StadiumAmbientBackground
import com.howzat.cricket.ui.theme.ThemeMode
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
            HowzatTheme(themeMode = themeMode) {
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    val matches by repository.matches.collectAsState()
    val favoriteMatchIds by repository.favoriteMatchIds.collectAsState()
    val favoriteTeamIds by repository.favoriteTeamIds.collectAsState()
    val themeMode by repository.themeMode.collectAsState()
    val simulatorEnabled by repository.simulatorEnabled.collectAsState()
    val apiKey by repository.apiKey.collectAsState()

    var currentTab by remember { mutableStateOf("matches") }
    var selectedMatchId by remember { mutableStateOf<String?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(initialMatchId) {
        if (!initialMatchId.isNullOrBlank()) {
            selectedMatchId = initialMatchId
            onConsumeDeepLink()
        }
    }

    // Keep Glance widgets synchronized whenever scores or favorites change
    LaunchedEffect(matches, favoriteMatchIds, favoriteTeamIds) {
        WidgetSync.updateAll(context)
    }

    val liveCount = matches.count { it.status == MatchStatus.LIVE }
    val navItems = remember(liveCount) {
        listOf(
            FloatingNavItem("matches", "Matches", Icons.Rounded.SportsCricket, badgeCount = liveCount),
            FloatingNavItem("squads", "Squads", Icons.Rounded.Groups),
            FloatingNavItem("favorites", "Studio", Icons.Rounded.Bookmark)
        )
    }

    StadiumAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            val activeMatch = selectedMatchId?.let { id -> matches.firstOrNull { it.id == id } }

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
                        isFavorite = matchDetail.id in favoriteMatchIds,
                        onBack = { selectedMatchId = null },
                        onToggleFavorite = { repository.toggleFavoriteMatch(matchDetail.id) }
                    )
                } else {
                    when (currentTab) {
                        "matches" -> MatchesHubScreen(
                            matches = matches,
                            favoriteMatchIds = favoriteMatchIds,
                            favoriteTeamIds = favoriteTeamIds,
                            themeMode = themeMode,
                            isRefreshing = isRefreshing,
                            onRefresh = {
                                scope.launch {
                                    isRefreshing = true
                                    repository.refreshNow()
                                    delay(550L)
                                    isRefreshing = false
                                }
                            },
                            onMatchClick = { selectedMatchId = it },
                            onToggleFavorite = { repository.toggleFavoriteMatch(it) },
                            onCycleTheme = {
                                val next = when (themeMode) {
                                    ThemeMode.SYSTEM -> ThemeMode.DARK
                                    ThemeMode.DARK -> ThemeMode.LIGHT
                                    ThemeMode.LIGHT -> ThemeMode.SYSTEM
                                }
                                repository.setThemeMode(next)
                            }
                        )

                        "squads" -> SquadsScreen(
                            teams = repository.teams,
                            players = repository.players
                        )

                        "favorites" -> FavoritesScreen(
                            teams = repository.teams,
                            favoriteTeamIds = favoriteTeamIds,
                            themeMode = themeMode,
                            simulatorEnabled = simulatorEnabled,
                            apiKey = apiKey,
                            onToggleTeam = { repository.toggleFavoriteTeam(it) },
                            onThemeModeChange = { repository.setThemeMode(it) },
                            onSimulatorToggle = { repository.setSimulatorEnabled(it) },
                            onApiKeySave = { repository.setApiKey(it) }
                        )
                    }
                }
            }

            if (activeMatch == null) {
                GlassFloatingToolbar(
                    items = navItems,
                    selectedRoute = currentTab,
                    onSelect = { currentTab = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                        .fillMaxWidth()
                )
            }
        }
    }
}
