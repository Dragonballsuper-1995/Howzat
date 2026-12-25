package com.howzat.cricket.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.howzat.cricket.data.api.CricketApiAdapter
import com.howzat.cricket.data.api.PlaceholderCricketApiAdapter
import com.howzat.cricket.data.local.SeedData
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.MatchFilter
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.Player
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.data.model.WidgetFilter
import com.howzat.cricket.data.simulator.LiveMatchSimulator
import com.howzat.cricket.ui.theme.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "howzat_prefs")

class CricketRepository private constructor(
    private val appContext: Context,
    private val simulator: LiveMatchSimulator = LiveMatchSimulator(),
    private val apiAdapter: CricketApiAdapter = PlaceholderCricketApiAdapter()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private object Keys {
        val FAVORITE_MATCH_IDS = stringSetPreferencesKey("favorite_match_ids")
        val FAVORITE_TEAM_IDS = stringSetPreferencesKey("favorite_team_ids")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WIDGET_FILTER = stringPreferencesKey("widget_filter")
        val SIMULATOR_ENABLED = booleanPreferencesKey("simulator_enabled")
        val API_KEY = stringPreferencesKey("api_key")
    }

    private val _matches = MutableStateFlow(SeedData.initialMatches)
    val matches: StateFlow<List<CricketMatch>> = _matches.asStateFlow()

    private val _favoriteMatchIds = MutableStateFlow(setOf("m_ind_aus"))
    val favoriteMatchIds: StateFlow<Set<String>> = _favoriteMatchIds.asStateFlow()

    private val _favoriteTeamIds = MutableStateFlow(setOf("ind", "mi"))
    val favoriteTeamIds: StateFlow<Set<String>> = _favoriteTeamIds.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _widgetFilter = MutableStateFlow(WidgetFilter.ALL)
    val widgetFilter: StateFlow<WidgetFilter> = _widgetFilter.asStateFlow()

    private val _simulatorEnabled = MutableStateFlow(true)
    val simulatorEnabled: StateFlow<Boolean> = _simulatorEnabled.asStateFlow()

    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    val teams: List<Team> = SeedData.allTeams
    val players: List<Player> = SeedData.allPlayers

    init {
        scope.launch {
            loadPreferences()
            startSimulatorLoop()
        }
    }

    private suspend fun loadPreferences() {
        runCatching {
            val prefs = appContext.dataStore.data.first()
            prefs[Keys.FAVORITE_MATCH_IDS]?.let { _favoriteMatchIds.value = it }
            prefs[Keys.FAVORITE_TEAM_IDS]?.let { _favoriteTeamIds.value = it }
            prefs[Keys.THEME_MODE]?.let { mode ->
                _themeMode.value = runCatching { ThemeMode.valueOf(mode) }.getOrDefault(ThemeMode.SYSTEM)
            }
            prefs[Keys.WIDGET_FILTER]?.let { f ->
                _widgetFilter.value = runCatching { WidgetFilter.valueOf(f) }.getOrDefault(WidgetFilter.ALL)
            }
            prefs[Keys.SIMULATOR_ENABLED]?.let { _simulatorEnabled.value = it }
            prefs[Keys.API_KEY]?.let { _apiKey.value = it }
        }
    }

    private suspend fun startSimulatorLoop() {
        while (true) {
            delay(4000L)
            if (_simulatorEnabled.value) {
                tickAllLiveMatches()
            }
        }
    }

    fun tickAllLiveMatches() {
        val current = _matches.value
        val updated = current.map { match ->
            if (match.status == MatchStatus.LIVE) simulator.tickMatch(match) else match
        }
        _matches.value = updated
    }

    suspend fun refreshNow() {
        val key = _apiKey.value
        if (key.isNotBlank()) {
            val remote = apiAdapter.fetchLiveMatches(key)
            if (remote.isSuccess) {
                val list = remote.getOrNull()
                if (!list.isNullOrEmpty()) {
                    _matches.value = list
                    return
                }
            }
        }
        tickAllLiveMatches()
    }

    fun getMatchById(matchId: String): CricketMatch? =
        _matches.value.firstOrNull { it.id == matchId }

    fun filteredMatches(filter: MatchFilter): List<CricketMatch> =
        filterMatches(_matches.value, filter, _favoriteMatchIds.value, _favoriteTeamIds.value)

    fun filteredWidgetMatches(filter: WidgetFilter = _widgetFilter.value): List<CricketMatch> {
        val all = _matches.value
        val favMatches = _favoriteMatchIds.value
        val favTeams = _favoriteTeamIds.value
        return when (filter) {
            WidgetFilter.ALL -> all.sortedBy { statusOrder(it.status) }
            WidgetFilter.LIVE -> all.filter { it.status == MatchStatus.LIVE }
            WidgetFilter.FAVS -> all.filter {
                it.id in favMatches || it.homeTeam.id in favTeams || it.awayTeam.id in favTeams
            }.sortedBy { statusOrder(it.status) }
        }
    }

    fun toggleFavoriteMatch(matchId: String) {
        val next = _favoriteMatchIds.value.toMutableSet().apply {
            if (!add(matchId)) remove(matchId)
        }
        _favoriteMatchIds.value = next
        scope.launch {
            appContext.dataStore.edit { it[Keys.FAVORITE_MATCH_IDS] = next }
        }
    }

    fun toggleFavoriteTeam(teamId: String) {
        val next = _favoriteTeamIds.value.toMutableSet().apply {
            if (!add(teamId)) remove(teamId)
        }
        _favoriteTeamIds.value = next
        scope.launch {
            appContext.dataStore.edit { it[Keys.FAVORITE_TEAM_IDS] = next }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        scope.launch {
            appContext.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    fun setWidgetFilter(filter: WidgetFilter) {
        _widgetFilter.value = filter
        scope.launch {
            appContext.dataStore.edit { it[Keys.WIDGET_FILTER] = filter.name }
        }
    }

    fun setSimulatorEnabled(enabled: Boolean) {
        _simulatorEnabled.value = enabled
        scope.launch {
            appContext.dataStore.edit { it[Keys.SIMULATOR_ENABLED] = enabled }
        }
    }

    fun setApiKey(key: String) {
        _apiKey.value = key.trim()
        scope.launch {
            appContext.dataStore.edit { it[Keys.API_KEY] = key.trim() }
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

        fun filterMatches(
            matches: List<CricketMatch>,
            filter: MatchFilter,
            favoriteMatchIds: Set<String>,
            favoriteTeamIds: Set<String>
        ): List<CricketMatch> {
            val base = when (filter) {
                MatchFilter.ALL -> matches
                MatchFilter.LIVE -> matches.filter { it.status == MatchStatus.LIVE }
                MatchFilter.UPCOMING -> matches.filter { it.status == MatchStatus.UPCOMING }
                MatchFilter.RECENT -> matches.filter { it.status == MatchStatus.COMPLETED }
            }
            return base.sortedWith(
                compareByDescending<CricketMatch> {
                    it.id in favoriteMatchIds || it.homeTeam.id in favoriteTeamIds || it.awayTeam.id in favoriteTeamIds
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
