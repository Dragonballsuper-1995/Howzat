package com.howzat.cricket.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.howzat.cricket.BuildConfig
import com.howzat.cricket.data.api.CricketApiAdapter
import com.howzat.cricket.data.api.CricketDataApiClient
import com.howzat.cricket.data.model.ApiQuotaInfo
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.FollowScope
import com.howzat.cricket.data.model.Innings
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.Player
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.data.model.WidgetFilter
import com.howzat.cricket.ui.theme.AccentPalette
import com.howzat.cricket.ui.theme.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "howzat_prefs")

sealed interface LiveFeedState {
    data object NeedsApiKey : LiveFeedState
    data object Loading : LiveFeedState
    data class Live(val updatedAtMs: Long, val matchCount: Int) : LiveFeedState
    data class Error(val message: String) : LiveFeedState
}

/**
 * 100% live data repository with:
 * - `/v1/cricScore` primary feed (Live + Upcoming + Results + real team logos + quota info)
 * - Per-format team following (`ALL`, `TEST`, `ODI`, `T20I`, `DOMESTIC`)
 * - ThemeMode + AccentPalette persistence
 */
class CricketRepository private constructor(
    private val appContext: Context,
    private val apiAdapter: CricketApiAdapter = CricketDataApiClient()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val FAVORITE_MATCH_IDS = stringSetPreferencesKey("favorite_match_ids")
        val FOLLOWED_TEAMS_JSON = stringPreferencesKey("followed_teams_json")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val WIDGET_FILTER = stringPreferencesKey("widget_filter")
        val API_KEY = stringPreferencesKey("api_key")
        val BASE_URL = stringPreferencesKey("api_base_url")
    }

    private val _matches = MutableStateFlow<List<CricketMatch>>(emptyList())
    val matches: StateFlow<List<CricketMatch>> = _matches.asStateFlow()

    private val _feedState = MutableStateFlow<LiveFeedState>(LiveFeedState.NeedsApiKey)
    val feedState: StateFlow<LiveFeedState> = _feedState.asStateFlow()

    private val _quotaInfo = MutableStateFlow(ApiQuotaInfo())
    val quotaInfo: StateFlow<ApiQuotaInfo> = _quotaInfo.asStateFlow()

    private val _teams = MutableStateFlow<List<Team>>(emptyList())
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()

    private val _squadCache = MutableStateFlow<Map<String, List<Player>>>(emptyMap())
    val squadCache: StateFlow<Map<String, List<Player>>> = _squadCache.asStateFlow()

    private val _scorecardCache = MutableStateFlow<Map<String, List<Innings>>>(emptyMap())
    val scorecardCache: StateFlow<Map<String, List<Innings>>> = _scorecardCache.asStateFlow()

    private val _favoriteMatchIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteMatchIds: StateFlow<Set<String>> = _favoriteMatchIds.asStateFlow()

    // teamId -> Set of FollowScope (ALL, TEST, ODI, T20I, DOMESTIC)
    private val _followedTeams = MutableStateFlow<Map<String, Set<FollowScope>>>(emptyMap())
    val followedTeams: StateFlow<Map<String, Set<FollowScope>>> = _followedTeams.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _accentPalette = MutableStateFlow(AccentPalette.COBALT)
    val accentPalette: StateFlow<AccentPalette> = _accentPalette.asStateFlow()

    private val _widgetFilter = MutableStateFlow(WidgetFilter.ALL)
    val widgetFilter: StateFlow<WidgetFilter> = _widgetFilter.asStateFlow()

    private val _apiKey = MutableStateFlow(BuildConfig.DEFAULT_CRICAPI_KEY)
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _baseUrl = MutableStateFlow(CricketApiAdapter.DEFAULT_BASE_URL)
    val baseUrl: StateFlow<String> = _baseUrl.asStateFlow()

    init {
        scope.launch {
            loadPreferences()
            if (_apiKey.value.isNotBlank()) {
                refreshNow()
            }
            startPollingLoop()
        }
    }

    private suspend fun loadPreferences() {
        runCatching {
            val prefs = appContext.dataStore.data.first()
            prefs[Keys.FAVORITE_MATCH_IDS]?.let { _favoriteMatchIds.value = it }
            prefs[Keys.FOLLOWED_TEAMS_JSON]?.let { raw ->
                val decoded = json.decodeFromString<Map<String, List<String>>>(raw)
                _followedTeams.value = decoded.mapValues { (_, list) ->
                    list.mapNotNull { runCatching { FollowScope.valueOf(it) }.getOrNull() }.toSet()
                }.filterValues { it.isNotEmpty() }
            }
            prefs[Keys.THEME_MODE]?.let { mode ->
                _themeMode.value = runCatching { ThemeMode.valueOf(mode) }.getOrDefault(ThemeMode.SYSTEM)
            }
            prefs[Keys.ACCENT_PALETTE]?.let { pal ->
                _accentPalette.value = runCatching { AccentPalette.valueOf(pal) }.getOrDefault(AccentPalette.COBALT)
            }
            prefs[Keys.WIDGET_FILTER]?.let { f ->
                _widgetFilter.value = runCatching { WidgetFilter.valueOf(f) }.getOrDefault(WidgetFilter.ALL)
            }
            prefs[Keys.API_KEY]?.takeIf { it.isNotBlank() }?.let { _apiKey.value = it }
            prefs[Keys.BASE_URL]?.takeIf { it.isNotBlank() }?.let { _baseUrl.value = it }
        }
    }

    private suspend fun startPollingLoop() {
        while (true) {
            delay(120_000L) // Every 2 minutes to conserve free-tier 100 hits/day quota
            if (_apiKey.value.isNotBlank()) {
                refreshNow()
            }
        }
    }

    suspend fun refreshNow() {
        val key = _apiKey.value.trim()
        if (key.isBlank()) {
            _matches.value = emptyList()
            _teams.value = emptyList()
            _feedState.value = LiveFeedState.NeedsApiKey
            return
        }

        _feedState.value = LiveFeedState.Loading
        val result = apiAdapter.fetchLiveAndUpcomingMatches(key, _baseUrl.value)
        result.fold(
            onSuccess = { response ->
                _matches.value = response.matches
                if (response.quota.hitsLimit > 0) {
                    _quotaInfo.value = response.quota
                }
                _teams.value = response.matches
                    .flatMap { listOf(it.homeTeam, it.awayTeam) }
                    .distinctBy { it.id }
                    .sortedBy { it.name }
                _feedState.value = LiveFeedState.Live(
                    updatedAtMs = System.currentTimeMillis(),
                    matchCount = response.matches.size
                )
            },
            onFailure = { err ->
                _feedState.value = LiveFeedState.Error(
                    err.message ?: "Unable to fetch live cricket scores"
                )
            }
        )
    }

    suspend fun loadMatchDetails(matchId: String) {
        val key = _apiKey.value.trim()
        if (key.isBlank()) return

        if (!_scorecardCache.value.containsKey(matchId)) {
            apiAdapter.fetchMatchScorecard(key, matchId, _baseUrl.value).onSuccess { innings ->
                if (innings.isNotEmpty()) {
                    _scorecardCache.value = _scorecardCache.value + (matchId to innings)
                }
            }
        }
        if (!_squadCache.value.containsKey(matchId)) {
            apiAdapter.fetchMatchSquads(key, matchId, _baseUrl.value).onSuccess { squad ->
                if (squad.isNotEmpty()) {
                    _squadCache.value = _squadCache.value + (matchId to squad)
                }
            }
        }
    }

    fun filteredWidgetMatches(filter: WidgetFilter = _widgetFilter.value): List<CricketMatch> {
        val all = _matches.value
        val favMatches = _favoriteMatchIds.value
        val follows = _followedTeams.value
        return when (filter) {
            WidgetFilter.ALL -> all
            WidgetFilter.LIVE -> all.filter { it.status == MatchStatus.LIVE }
            WidgetFilter.FAVS -> all.filter { isMatchFollowed(it, favMatches, follows) }
        }
    }

    fun toggleFavoriteMatch(matchId: String) {
        val next = _favoriteMatchIds.value.toMutableSet().apply {
            if (!add(matchId)) remove(matchId)
        }
        _favoriteMatchIds.value = next
        scope.launch { appContext.dataStore.edit { it[Keys.FAVORITE_MATCH_IDS] = next } }
    }

    fun toggleTeamFollowScope(teamId: String, followScope: FollowScope) {
        val currentMap = _followedTeams.value.toMutableMap()
        val currentScopes = currentMap[teamId]?.toMutableSet() ?: mutableSetOf()

        if (followScope == FollowScope.ALL) {
            if (FollowScope.ALL in currentScopes) {
                currentMap.remove(teamId)
            } else {
                currentMap[teamId] = setOf(FollowScope.ALL)
            }
        } else {
            // Turning on/off an individual format (TEST, ODI, T20I, DOMESTIC)
            if (FollowScope.ALL in currentScopes) {
                currentScopes.remove(FollowScope.ALL)
                currentScopes.addAll(
                    setOf(FollowScope.TEST, FollowScope.ODI, FollowScope.T20I, FollowScope.DOMESTIC)
                        .minus(followScope)
                )
            } else if (!currentScopes.add(followScope)) {
                currentScopes.remove(followScope)
            }
            if (currentScopes.isEmpty()) currentMap.remove(teamId) else currentMap[teamId] = currentScopes
        }

        _followedTeams.value = currentMap
        val serializable = currentMap.mapValues { (_, set) -> set.map { it.name } }
        scope.launch {
            appContext.dataStore.edit { it[Keys.FOLLOWED_TEAMS_JSON] = json.encodeToString(serializable) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        scope.launch { appContext.dataStore.edit { it[Keys.THEME_MODE] = mode.name } }
    }

    fun setAccentPalette(palette: AccentPalette) {
        _accentPalette.value = palette
        scope.launch { appContext.dataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name } }
    }

    fun setWidgetFilter(filter: WidgetFilter) {
        _widgetFilter.value = filter
        scope.launch { appContext.dataStore.edit { it[Keys.WIDGET_FILTER] = filter.name } }
    }

    fun saveApiConfig(apiKey: String, baseUrl: String = CricketApiAdapter.DEFAULT_BASE_URL) {
        val cleanKey = apiKey.trim()
        val cleanBase = baseUrl.trim().ifBlank { CricketApiAdapter.DEFAULT_BASE_URL }
        _apiKey.value = cleanKey
        _baseUrl.value = cleanBase
        scope.launch {
            appContext.dataStore.edit {
                it[Keys.API_KEY] = cleanKey
                it[Keys.BASE_URL] = cleanBase
            }
            refreshNow()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: CricketRepository? = null

        fun getInstance(context: Context): CricketRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CricketRepository(context.applicationContext).also { INSTANCE = it }
            }
        }

        fun isMatchFollowed(
            match: CricketMatch,
            favoriteMatchIds: Set<String>,
            followedTeams: Map<String, Set<FollowScope>>
        ): Boolean {
            if (match.id in favoriteMatchIds) return true
            val scope = match.format.toFollowScope()
            val homeScopes = followedTeams[match.homeTeam.id].orEmpty()
            val awayScopes = followedTeams[match.awayTeam.id].orEmpty()
            return FollowScope.ALL in homeScopes || scope in homeScopes ||
                FollowScope.ALL in awayScopes || scope in awayScopes
        }

        fun filterMatches(
            matches: List<CricketMatch>,
            filter: MatchFilter,
            favoriteMatchIds: Set<String>,
            followedTeams: Map<String, Set<FollowScope>>
        ): List<CricketMatch> {
            val base = when (filter) {
                MatchFilter.ALL -> matches
                MatchFilter.LIVE -> matches.filter { it.status == MatchStatus.LIVE }
                MatchFilter.UPCOMING -> matches.filter { it.status == MatchStatus.UPCOMING }
                MatchFilter.RECENT -> matches.filter { it.status == MatchStatus.COMPLETED }
            }
            return base.sortedWith(
                compareByDescending<CricketMatch> {
                    isMatchFollowed(it, favoriteMatchIds, followedTeams)
                }.thenBy { statusOrder(it.status) }
            )
        }

        private fun statusOrder(status: MatchStatus): Int = when (status) {
            MatchStatus.LIVE -> 0
            MatchStatus.UPCOMING -> 1
            MatchStatus.COMPLETED -> 2
        }
    }
}
