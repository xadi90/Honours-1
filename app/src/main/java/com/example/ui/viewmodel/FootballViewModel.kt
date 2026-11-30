package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.PreferencesManager
import com.example.data.model.FootballDateOption
import com.example.data.model.FootballMatch
import com.example.data.model.FootballMatchSummary
import com.example.data.model.FootballNewsItem
import com.example.data.model.FootballStandingRow
import com.example.data.model.MatchStatusFilter
import com.example.data.model.UiState
import com.example.data.repository.FootballRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FootballViewModel(
    private val repository: FootballRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    val dateOptions: List<FootballDateOption> = FootballRepository.buildDateOptions()
    val leagues = FootballRepository.curatedLeagues

    private val _selectedDate = MutableStateFlow(
        dateOptions.firstOrNull { it.isToday } ?: dateOptions.first()
    )
    val selectedDate: StateFlow<FootballDateOption> = _selectedDate.asStateFlow()

    private val _selectedLeagueSlug = MutableStateFlow(FootballRepository.ALL_LEAGUES_SLUG)
    val selectedLeagueSlug: StateFlow<String> = _selectedLeagueSlug.asStateFlow()

    private val _statusFilter = MutableStateFlow(MatchStatusFilter.ALL)
    val statusFilter: StateFlow<MatchStatusFilter> = _statusFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _matchesState = MutableStateFlow<UiState<List<FootballMatch>>>(UiState.Loading)
    val matchesState: StateFlow<UiState<List<FootballMatch>>> = _matchesState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _lastUpdatedLabel = MutableStateFlow("")
    val lastUpdatedLabel: StateFlow<String> = _lastUpdatedLabel.asStateFlow()

    private val _standingsLeagueSlug = MutableStateFlow("eng.1")
    val standingsLeagueSlug: StateFlow<String> = _standingsLeagueSlug.asStateFlow()

    private val _standingsTitle = MutableStateFlow("English Premier League")
    val standingsTitle: StateFlow<String> = _standingsTitle.asStateFlow()

    private val _standingsState = MutableStateFlow<UiState<List<FootballStandingRow>>>(UiState.Loading)
    val standingsState: StateFlow<UiState<List<FootballStandingRow>>> = _standingsState.asStateFlow()

    private val _newsState = MutableStateFlow<UiState<List<FootballNewsItem>>>(UiState.Loading)
    val newsState: StateFlow<UiState<List<FootballNewsItem>>> = _newsState.asStateFlow()

    private val _activeMatch = MutableStateFlow<FootballMatch?>(null)
    val activeMatch: StateFlow<FootballMatch?> = _activeMatch.asStateFlow()

    private val _matchDetailState = MutableStateFlow<UiState<FootballMatchSummary>?>(null)
    val matchDetailState: StateFlow<UiState<FootballMatchSummary>?> = _matchDetailState.asStateFlow()

    val favoriteMatchIds: StateFlow<Set<String>> = prefs.favoriteFootballMatches.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    private var matchesJob: Job? = null
    private var standingsJob: Job? = null
    private var newsJob: Job? = null
    private var detailJob: Job? = null

    init {
        loadMatches(showLoading = true)
        loadStandings("eng.1")
        loadNews(FootballRepository.ALL_LEAGUES_SLUG)
    }

    fun selectDate(option: FootballDateOption) {
        if (_selectedDate.value.apiDate == option.apiDate) return
        _selectedDate.value = option
        loadMatches(showLoading = true)
    }

    fun selectLeague(slug: String) {
        _selectedLeagueSlug.value = slug
        loadMatches(showLoading = true)
        if (leagues.firstOrNull { it.slug == slug }?.supportsStandings == true) {
            loadStandings(slug)
        }
        loadNews(slug)
    }

    fun setStatusFilter(filter: MatchStatusFilter) {
        _statusFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun refreshMatches(silent: Boolean = false) {
        loadMatches(showLoading = !silent && _matchesState.value !is UiState.Success)
    }

    fun toggleFavoriteMatch(matchId: String) {
        viewModelScope.launch {
            prefs.toggleFavoriteFootballMatch(matchId)
        }
    }

    fun openStandingsForLeague(slug: String) {
        val target = if (leagues.firstOrNull { it.slug == slug }?.supportsStandings == true) slug else "eng.1"
        loadStandings(target)
    }

    fun loadStandings(slug: String = _standingsLeagueSlug.value) {
        _standingsLeagueSlug.value = slug
        standingsJob?.cancel()
        standingsJob = viewModelScope.launch {
            _standingsState.value = UiState.Loading
            repository.fetchStandings(slug).fold(
                onSuccess = { (title, rows) ->
                    _standingsTitle.value = title
                    _standingsState.value = UiState.Success(rows)
                },
                onFailure = { err ->
                    _standingsState.value = UiState.Error(
                        err.localizedMessage ?: "পয়েন্ট টেবিল লোড করা যায়নি।"
                    )
                }
            )
        }
    }

    fun loadNews(slug: String = _selectedLeagueSlug.value) {
        newsJob?.cancel()
        newsJob = viewModelScope.launch {
            _newsState.value = UiState.Loading
            repository.fetchNews(slug).fold(
                onSuccess = { items ->
                    _newsState.value = UiState.Success(items)
                },
                onFailure = { err ->
                    _newsState.value = UiState.Error(
                        err.localizedMessage ?: "ফুটবল খবর লোড করা যায়নি।"
                    )
                }
            )
        }
    }

    fun openMatchDetail(match: FootballMatch) {
        _activeMatch.value = match
        _matchDetailState.value = UiState.Loading
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            repository.fetchMatchSummary(match.leagueSlug, match.id, match).fold(
                onSuccess = { summary ->
                    _matchDetailState.value = UiState.Success(summary)
                },
                onFailure = {
                    // Graceful fallback to scoreboard summary data if detailed feed unavailable
                    _matchDetailState.value = UiState.Success(FootballMatchSummary(match = match))
                }
            )
        }
    }

    fun refreshMatchDetail() {
        _activeMatch.value?.let { openMatchDetail(it) }
    }

    fun closeMatchDetail() {
        detailJob?.cancel()
        _activeMatch.value = null
        _matchDetailState.value = null
    }

    private fun loadMatches(showLoading: Boolean) {
        matchesJob?.cancel()
        matchesJob = viewModelScope.launch {
            if (showLoading) {
                _matchesState.value = UiState.Loading
            }
            _isRefreshing.value = true
            val date = _selectedDate.value.apiDate
            val slug = _selectedLeagueSlug.value
            repository.fetchScoreboard(slug, date).fold(
                onSuccess = { items ->
                    _matchesState.value = UiState.Success(items)
                    _lastUpdatedLabel.value = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                },
                onFailure = { err ->
                    if (_matchesState.value !is UiState.Success) {
                        _matchesState.value = UiState.Error(
                            err.localizedMessage ?: "লাইভ ম্যাচ লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।"
                        )
                    }
                }
            )
            _isRefreshing.value = false
        }
    }
}
