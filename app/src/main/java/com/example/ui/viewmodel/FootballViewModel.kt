package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.PreferencesManager
import com.example.data.model.ArenaBottomNavTab
import com.example.data.model.ArenaCategoryFilter
import com.example.data.model.ArenaStatusFilter
import com.example.data.model.CompetitionGroup
import com.example.data.model.FootballDateOption
import com.example.data.model.FootballMatch
import com.example.data.model.FootballMatchSummary
import com.example.data.model.FootballNewsItem
import com.example.data.model.FootballPlayerDetail
import com.example.data.model.FootballStandingRow
import com.example.data.model.FootballTeamDirectoryItem
import com.example.data.model.FootballTeamRoster
import com.example.data.model.LiveBroadcastChannel
import com.example.data.model.LiveHighlightItem
import com.example.data.model.LiveSportEventItem
import com.example.data.model.LiveSportsChannelsConfig
import com.example.data.model.MatchLineupPlayer
import com.example.data.model.MatchStatusFilter
import com.example.data.model.OfficialSportsBroadcastCatalog
import com.example.data.model.PlayerSearchResult
import com.example.data.model.PlayerStatBox
import com.example.data.model.SportsHubDiscipline
import com.example.data.model.SquadPlayerItem
import com.example.data.model.UiState
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.FootballRepository
import com.example.data.repository.LiveSportsRepository
import com.example.data.repository.observeLiveSportsChannels
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FootballViewModel(
    private val repository: FootballRepository,
    private val prefs: PreferencesManager,
    private val liveSportsRepo: LiveSportsRepository = LiveSportsRepository(),
    private val firestoreRepo: FirestoreRepository? = null
) : ViewModel() {

    val dateOptions: List<FootballDateOption> = FootballRepository.buildDateOptions()
    val leagues = FootballRepository.curatedLeagues
    val clubDirectoryLeagues = FootballRepository.clubDirectoryLeagues

    private val _selectedDate = MutableStateFlow(
        dateOptions.firstOrNull { it.isToday } ?: dateOptions.first()
    )
    val selectedDate: StateFlow<FootballDateOption> = _selectedDate.asStateFlow()

    private val _competitionGroup = MutableStateFlow(CompetitionGroup.ALL)
    val competitionGroup: StateFlow<CompetitionGroup> = _competitionGroup.asStateFlow()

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

    // Teams & National Teams Directory
    private val _teamsNationalMode = MutableStateFlow(true)
    val teamsNationalMode: StateFlow<Boolean> = _teamsNationalMode.asStateFlow()

    private val _teamsClubLeagueSlug = MutableStateFlow("eng.1")
    val teamsClubLeagueSlug: StateFlow<String> = _teamsClubLeagueSlug.asStateFlow()

    private val _teamsDirectoryState = MutableStateFlow<UiState<List<FootballTeamDirectoryItem>>>(UiState.Loading)
    val teamsDirectoryState: StateFlow<UiState<List<FootballTeamDirectoryItem>>> = _teamsDirectoryState.asStateFlow()

    // Match Detail Sheet
    private val _activeMatch = MutableStateFlow<FootballMatch?>(null)
    val activeMatch: StateFlow<FootballMatch?> = _activeMatch.asStateFlow()

    private val _matchDetailState = MutableStateFlow<UiState<FootballMatchSummary>?>(null)
    val matchDetailState: StateFlow<UiState<FootballMatchSummary>?> = _matchDetailState.asStateFlow()

    // Team Squad Detail Sheet
    private val _activeTeamRosterState = MutableStateFlow<UiState<FootballTeamRoster>?>(null)
    val activeTeamRosterState: StateFlow<UiState<FootballTeamRoster>?> = _activeTeamRosterState.asStateFlow()

    // Player Detail Sheet
    private val _activePlayerDetailState = MutableStateFlow<UiState<FootballPlayerDetail>?>(null)
    val activePlayerDetailState: StateFlow<UiState<FootballPlayerDetail>?> = _activePlayerDetailState.asStateFlow()

    // Global Player Search
    private val _playerSearchQuery = MutableStateFlow("")
    val playerSearchQuery: StateFlow<String> = _playerSearchQuery.asStateFlow()

    private val _playerSearchResultsState = MutableStateFlow<UiState<List<PlayerSearchResult>>>(UiState.Idle)
    val playerSearchResultsState: StateFlow<UiState<List<PlayerSearchResult>>> = _playerSearchResultsState.asStateFlow()

    val favoriteMatchIds: StateFlow<Set<String>> = prefs.favoriteFootballMatches.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    // Multi-Sport Discipline, Cricket, Other Sports, IPTV-Org Free TV & Video Highlights
    private val _selectedDiscipline = MutableStateFlow(SportsHubDiscipline.FOOTBALL)
    val selectedDiscipline: StateFlow<SportsHubDiscipline> = _selectedDiscipline.asStateFlow()

    private val _arenaBottomTab = MutableStateFlow(ArenaBottomNavTab.HOME)
    val arenaBottomTab: StateFlow<ArenaBottomNavTab> = _arenaBottomTab.asStateFlow()

    private val _arenaCategory = MutableStateFlow(ArenaCategoryFilter.ALL)
    val arenaCategory: StateFlow<ArenaCategoryFilter> = _arenaCategory.asStateFlow()

    private val _arenaStatusFilter = MutableStateFlow(ArenaStatusFilter.ALL)
    val arenaStatusFilter: StateFlow<ArenaStatusFilter> = _arenaStatusFilter.asStateFlow()

    private val _cricketMatchesState = MutableStateFlow<UiState<List<LiveSportEventItem>>>(UiState.Idle)
    val cricketMatchesState: StateFlow<UiState<List<LiveSportEventItem>>> = _cricketMatchesState.asStateFlow()

    private val _otherSportsState = MutableStateFlow<UiState<List<LiveSportEventItem>>>(UiState.Idle)
    val otherSportsState: StateFlow<UiState<List<LiveSportEventItem>>> = _otherSportsState.asStateFlow()

    private val _publicTvChannelsState = MutableStateFlow<UiState<List<LiveBroadcastChannel>>>(UiState.Idle)
    val publicTvChannelsState: StateFlow<UiState<List<LiveBroadcastChannel>>> = _publicTvChannelsState.asStateFlow()

    private val _highlightsState = MutableStateFlow<UiState<List<LiveHighlightItem>>>(UiState.Idle)
    val highlightsState: StateFlow<UiState<List<LiveHighlightItem>>> = _highlightsState.asStateFlow()

    val liveChannelsConfig: StateFlow<LiveSportsChannelsConfig> = combine(
        (firestoreRepo?.observeLiveSportsChannels() ?: flowOf(LiveSportsChannelsConfig()))
            .catch { emit(LiveSportsChannelsConfig()) },
        _publicTvChannelsState
    ) { cfg, publicState ->
        val publicChannels = (publicState as? UiState.Success)?.data.orEmpty()
        val merged = (cfg.channels + OfficialSportsBroadcastCatalog.defaultChannels + publicChannels)
            .distinctBy { ch -> ch.hlsStreamUrl.ifBlank { ch.id.ifBlank { ch.title } } }
        cfg.copy(channels = merged)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LiveSportsChannelsConfig(channels = OfficialSportsBroadcastCatalog.defaultChannels)
    )

    private val _activeStreamChannel = MutableStateFlow<LiveBroadcastChannel?>(null)
    val activeStreamChannel: StateFlow<LiveBroadcastChannel?> = _activeStreamChannel.asStateFlow()

    private var matchesJob: Job? = null
    private var standingsJob: Job? = null
    private var newsJob: Job? = null
    private var teamsJob: Job? = null
    private var detailJob: Job? = null
    private var teamRosterJob: Job? = null
    private var playerJob: Job? = null
    private var playerSearchJob: Job? = null
    private var cricketJob: Job? = null
    private var otherSportsJob: Job? = null
    private var publicTvJob: Job? = null
    private var highlightsJob: Job? = null

    init {
        loadMatches(showLoading = true)
        loadStandings("eng.1")
        loadNews(FootballRepository.ALL_LEAGUES_SLUG)
        loadTeamsDirectory(nationalOnly = true, clubLeagueSlug = "eng.1")
        loadCricketMatches(showLoading = true)
        loadOtherSportsMatches(showLoading = false)
        loadPublicTvChannels(showLoading = false)
    }

    fun selectArenaTab(tab: ArenaBottomNavTab) {
        _arenaBottomTab.value = tab
        when (tab) {
            ArenaBottomNavTab.HOME -> {
                if (_selectedDiscipline.value == SportsHubDiscipline.LIVE_TV) {
                    _selectedDiscipline.value = SportsHubDiscipline.FOOTBALL
                }
            }
            ArenaBottomNavTab.TV_MODE -> {
                _selectedDiscipline.value = SportsHubDiscipline.LIVE_TV
                if (_publicTvChannelsState.value !is UiState.Success) {
                    loadPublicTvChannels(showLoading = true)
                }
            }
            ArenaBottomNavTab.CATEGORIES -> {
                _selectedDiscipline.value = SportsHubDiscipline.FOOTBALL
            }
            ArenaBottomNavTab.HIGHLIGHTS -> {
                if (_highlightsState.value !is UiState.Success) {
                    loadHighlights(showLoading = true)
                }
            }
        }
    }

    fun selectArenaCategory(category: ArenaCategoryFilter) {
        _arenaCategory.value = category
        when (category) {
            ArenaCategoryFilter.FOOTBALL -> _selectedDiscipline.value = SportsHubDiscipline.FOOTBALL
            ArenaCategoryFilter.CRICKET -> {
                _selectedDiscipline.value = SportsHubDiscipline.CRICKET
                if (_cricketMatchesState.value !is UiState.Success) loadCricketMatches(showLoading = true)
            }
            ArenaCategoryFilter.MOTORSPORT, ArenaCategoryFilter.COMBAT, ArenaCategoryFilter.OTHER -> {
                _selectedDiscipline.value = SportsHubDiscipline.OTHER_SPORTS
                if (_otherSportsState.value !is UiState.Success) loadOtherSportsMatches(showLoading = true)
            }
            ArenaCategoryFilter.ALL -> {
                _selectedDiscipline.value = SportsHubDiscipline.FOOTBALL
                if (_cricketMatchesState.value !is UiState.Success) loadCricketMatches(showLoading = false)
                if (_otherSportsState.value !is UiState.Success) loadOtherSportsMatches(showLoading = false)
            }
        }
    }

    fun selectArenaStatusFilter(filter: ArenaStatusFilter) {
        _arenaStatusFilter.value = filter
    }

    fun selectDiscipline(discipline: SportsHubDiscipline) {
        _selectedDiscipline.value = discipline
        when (discipline) {
            SportsHubDiscipline.FOOTBALL -> {
                _arenaBottomTab.value = ArenaBottomNavTab.HOME
                _arenaCategory.value = ArenaCategoryFilter.FOOTBALL
            }
            SportsHubDiscipline.CRICKET -> {
                _arenaBottomTab.value = ArenaBottomNavTab.HOME
                _arenaCategory.value = ArenaCategoryFilter.CRICKET
                if (_cricketMatchesState.value !is UiState.Success) {
                    loadCricketMatches(showLoading = true)
                }
            }
            SportsHubDiscipline.OTHER_SPORTS -> {
                _arenaBottomTab.value = ArenaBottomNavTab.HOME
                _arenaCategory.value = ArenaCategoryFilter.OTHER
                if (_otherSportsState.value !is UiState.Success) {
                    loadOtherSportsMatches(showLoading = true)
                }
            }
            SportsHubDiscipline.LIVE_TV -> {
                _arenaBottomTab.value = ArenaBottomNavTab.TV_MODE
                if (_publicTvChannelsState.value !is UiState.Success) {
                    loadPublicTvChannels(showLoading = true)
                }
            }
        }
    }

    fun loadPublicTvChannels(showLoading: Boolean = false) {
        publicTvJob?.cancel()
        publicTvJob = viewModelScope.launch {
            if (showLoading || _publicTvChannelsState.value !is UiState.Success) {
                _publicTvChannelsState.value = UiState.Loading
            }
            liveSportsRepo.fetchFreePublicSportsTvChannels().fold(
                onSuccess = { list ->
                    _publicTvChannelsState.value = UiState.Success(list)
                },
                onFailure = { err ->
                    if (_publicTvChannelsState.value !is UiState.Success) {
                        _publicTvChannelsState.value = UiState.Error(
                            err.localizedMessage ?: "পাবলিক স্পোর্টস চ্যানেল লোড করা যায়নি।"
                        )
                    }
                }
            )
        }
    }

    fun loadHighlights(showLoading: Boolean = false) {
        highlightsJob?.cancel()
        highlightsJob = viewModelScope.launch {
            if (showLoading || _highlightsState.value !is UiState.Success) {
                _highlightsState.value = UiState.Loading
            }
            liveSportsRepo.fetchSportsHighlights().fold(
                onSuccess = { list ->
                    _highlightsState.value = UiState.Success(list)
                },
                onFailure = { err ->
                    if (_highlightsState.value !is UiState.Success) {
                        _highlightsState.value = UiState.Error(
                            err.localizedMessage ?: "ম্যাচ হাইলাইটস লোড করা যায়নি।"
                        )
                    }
                }
            )
        }
    }

    fun loadCricketMatches(showLoading: Boolean = false) {
        cricketJob?.cancel()
        cricketJob = viewModelScope.launch {
            if (showLoading || _cricketMatchesState.value !is UiState.Success) {
                _cricketMatchesState.value = UiState.Loading
            }
            liveSportsRepo.fetchCricketScoreboard().fold(
                onSuccess = { list ->
                    _cricketMatchesState.value = UiState.Success(list)
                    _lastUpdatedLabel.value = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                },
                onFailure = { err ->
                    if (_cricketMatchesState.value !is UiState.Success) {
                        _cricketMatchesState.value = UiState.Error(
                            err.localizedMessage ?: "লাইভ ক্রিকেট স্কোর লোড করা যায়নি।"
                        )
                    }
                }
            )
        }
    }

    fun loadOtherSportsMatches(showLoading: Boolean = false) {
        otherSportsJob?.cancel()
        otherSportsJob = viewModelScope.launch {
            if (showLoading || _otherSportsState.value !is UiState.Success) {
                _otherSportsState.value = UiState.Loading
            }
            liveSportsRepo.fetchOtherLiveSports(_selectedDate.value.apiDate).fold(
                onSuccess = { list ->
                    _otherSportsState.value = UiState.Success(list)
                },
                onFailure = { err ->
                    if (_otherSportsState.value !is UiState.Success) {
                        _otherSportsState.value = UiState.Error(
                            err.localizedMessage ?: "টেনিস ও বাস্কেটবল ম্যাচ লোড করা যায়নি।"
                        )
                    }
                }
            )
        }
    }

    fun openStreamPlayer(channel: LiveBroadcastChannel) {
        _activeStreamChannel.value = channel
    }

    fun closeStreamPlayer() {
        _activeStreamChannel.value = null
    }

    fun selectDate(option: FootballDateOption) {
        if (_selectedDate.value.apiDate == option.apiDate) return
        _selectedDate.value = option
        loadMatches(showLoading = true)
    }

    fun selectCompetitionGroup(group: CompetitionGroup) {
        _competitionGroup.value = group
        val currentSlug = _selectedLeagueSlug.value
        val currentLeagueGroup = leagues.firstOrNull { it.slug == currentSlug }?.group
        if (group != CompetitionGroup.ALL && currentSlug != FootballRepository.ALL_LEAGUES_SLUG && currentLeagueGroup != group) {
            _selectedLeagueSlug.value = FootballRepository.ALL_LEAGUES_SLUG
            loadMatches(showLoading = true)
        }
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

    fun setTeamsExplorerMode(nationalOnly: Boolean) {
        if (_teamsNationalMode.value == nationalOnly) return
        _teamsNationalMode.value = nationalOnly
        loadTeamsDirectory(nationalOnly, _teamsClubLeagueSlug.value)
    }

    fun selectTeamsClubLeague(slug: String) {
        _teamsNationalMode.value = false
        _teamsClubLeagueSlug.value = slug
        loadTeamsDirectory(nationalOnly = false, clubLeagueSlug = slug)
    }

    fun loadTeamsDirectory(
        nationalOnly: Boolean = _teamsNationalMode.value,
        clubLeagueSlug: String = _teamsClubLeagueSlug.value
    ) {
        teamsJob?.cancel()
        teamsJob = viewModelScope.launch {
            _teamsDirectoryState.value = UiState.Loading
            repository.fetchTeamsDirectory(nationalOnly, clubLeagueSlug).fold(
                onSuccess = { items ->
                    _teamsDirectoryState.value = UiState.Success(items)
                },
                onFailure = { err ->
                    _teamsDirectoryState.value = UiState.Error(
                        err.localizedMessage ?: "টিম তালিকা লোড করা যায়নি।"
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
                    _matchDetailState.value = UiState.Success(
                        FootballMatchSummary(
                            match = match,
                            isPartialFallback = true
                        )
                    )
                }
            )
        }
    }

    fun refreshMatchDetail(silent: Boolean = false) {
        val match = _activeMatch.value ?: return
        if (!silent) {
            openMatchDetail(match)
            return
        }
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            repository.fetchMatchSummary(match.leagueSlug, match.id, match).onSuccess { summary ->
                _matchDetailState.value = UiState.Success(summary)
                _lastUpdatedLabel.value = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            }
        }
    }

    fun closeMatchDetail() {
        detailJob?.cancel()
        _activeMatch.value = null
        _matchDetailState.value = null
    }

    fun openTeamDetail(leagueSlug: String, teamId: String, teamName: String, teamLogoUrl: String) {
        if (teamId.isBlank()) return
        teamRosterJob?.cancel()
        _activeTeamRosterState.value = UiState.Loading
        teamRosterJob = viewModelScope.launch {
            repository.fetchTeamRoster(leagueSlug, teamId, teamName, teamLogoUrl).fold(
                onSuccess = { roster ->
                    _activeTeamRosterState.value = UiState.Success(roster)
                },
                onFailure = { err ->
                    _activeTeamRosterState.value = UiState.Error(
                        err.localizedMessage ?: "টিম স্কোয়াড লোড করা যায়নি।"
                    )
                }
            )
        }
    }

    fun closeTeamDetail() {
        teamRosterJob?.cancel()
        _activeTeamRosterState.value = null
    }

    fun setPlayerSearchQuery(query: String) {
        _playerSearchQuery.value = query
        if (query.isBlank()) {
            playerSearchJob?.cancel()
            _playerSearchResultsState.value = UiState.Idle
        }
    }

    fun searchPlayers(query: String = _playerSearchQuery.value) {
        val clean = query.trim()
        _playerSearchQuery.value = query
        if (clean.length < 2) {
            _playerSearchResultsState.value = UiState.Idle
            return
        }
        playerSearchJob?.cancel()
        playerSearchJob = viewModelScope.launch {
            _playerSearchResultsState.value = UiState.Loading
            repository.searchPlayers(clean).fold(
                onSuccess = { list ->
                    _playerSearchResultsState.value = UiState.Success(list)
                },
                onFailure = { err ->
                    _playerSearchResultsState.value = UiState.Error(
                        err.localizedMessage ?: "খেলোয়াড় খুঁজে পাওয়া যায়নি।"
                    )
                }
            )
        }
    }

    fun openPlayerFromSearch(item: PlayerSearchResult) {
        openPlayerById(
            athleteId = item.athleteId,
            leagueSlug = item.leagueSlug,
            seedName = item.fullName,
            seedPhoto = item.headshotUrl,
            seedFallbackPhoto = item.fallbackHeadshotUrl,
            seedPosition = item.position,
            seedJersey = item.jersey,
            seedTeamName = item.teamName,
            seedRating = "",
            seedMatchStats = emptyList()
        )
    }

    fun openPlayerFromLineup(
        player: MatchLineupPlayer,
        teamName: String,
        teamLogoUrl: String,
        leagueSlug: String
    ) {
        val matchStats = buildList {
            if (player.rating.isNotBlank()) add(PlayerStatBox("ম্যাচ রেটিং", player.rating))
            if (player.goals > 0) add(PlayerStatBox("ম্যাচে গোল", "${player.goals}"))
            if (player.assists > 0) add(PlayerStatBox("অ্যাসিস্ট", "${player.assists}"))
            if (player.shots > 0) add(PlayerStatBox("মোট শট", "${player.shots}"))
            if (player.shotsOnTarget > 0) add(PlayerStatBox("অন টার্গেট", "${player.shotsOnTarget}"))
            if (player.saves > 0) add(PlayerStatBox("গোল সেভ", "${player.saves}"))
            if (player.yellowCards > 0) add(PlayerStatBox("হলুদ কার্ড", "${player.yellowCards}"))
            if (player.redCards > 0) add(PlayerStatBox("লাল কার্ড", "${player.redCards}"))
        }
        openPlayerById(
            athleteId = player.athleteId,
            leagueSlug = leagueSlug,
            seedName = player.name,
            seedPhoto = player.headshotUrl,
            seedFallbackPhoto = player.fallbackHeadshotUrl,
            seedPosition = player.positionName.ifBlank { player.position },
            seedJersey = player.jersey,
            seedTeamName = teamName,
            seedTeamLogo = teamLogoUrl,
            seedRating = player.rating,
            seedMatchStats = matchStats
        )
    }

    fun openPlayerFromSquad(player: SquadPlayerItem, team: FootballTeamRoster) {
        val quickStats = if (player.statsSummary.isNotBlank()) {
            listOf(PlayerStatBox("মৌসুম সারসংক্ষেপ", player.statsSummary))
        } else {
            emptyList()
        }
        openPlayerById(
            athleteId = player.athleteId,
            leagueSlug = team.leagueSlug,
            seedName = player.fullName,
            seedPhoto = player.headshotUrl,
            seedFallbackPhoto = player.fallbackHeadshotUrl,
            seedPosition = player.positionAbbr,
            seedJersey = player.jersey,
            seedTeamName = team.teamName,
            seedTeamLogo = team.logoUrl,
            seedRating = player.rating,
            seedMatchStats = quickStats
        )
    }

    fun openPlayerById(
        athleteId: String,
        leagueSlug: String,
        seedName: String,
        seedPhoto: String = "",
        seedFallbackPhoto: String = "",
        seedPosition: String = "",
        seedJersey: String = "",
        seedTeamName: String = "",
        seedTeamLogo: String = "",
        seedRating: String = "",
        seedMatchStats: List<PlayerStatBox> = emptyList()
    ) {
        if (athleteId.isBlank() && seedName.isBlank()) return
        playerJob?.cancel()
        _activePlayerDetailState.value = UiState.Loading
        playerJob = viewModelScope.launch {
            repository.fetchPlayerDetail(
                athleteId = athleteId,
                leagueSlug = leagueSlug,
                seedName = seedName,
                seedPhoto = seedPhoto,
                seedPosition = seedPosition,
                seedJersey = seedJersey,
                seedTeamName = seedTeamName,
                seedTeamLogo = seedTeamLogo,
                seedRating = seedRating,
                seedMatchStats = seedMatchStats
            ).fold(
                onSuccess = { detail ->
                    val mergedFallback = detail.fallbackHeadshotUrl.ifBlank { seedFallbackPhoto }
                    _activePlayerDetailState.value = UiState.Success(
                        detail.copy(fallbackHeadshotUrl = if (mergedFallback != detail.headshotUrl) mergedFallback else "")
                    )
                },
                onFailure = {
                    _activePlayerDetailState.value = UiState.Success(
                        FootballPlayerDetail(
                            athleteId = athleteId,
                            leagueSlug = leagueSlug,
                            fullName = seedName,
                            displayName = seedName,
                            jersey = seedJersey,
                            position = seedPosition,
                            headshotUrl = seedPhoto,
                            fallbackHeadshotUrl = seedFallbackPhoto,
                            rating = seedRating,
                            teamName = seedTeamName,
                            teamLogoUrl = seedTeamLogo,
                            matchStats = seedMatchStats
                        )
                    )
                }
            )
        }
    }

    fun closePlayerDetail() {
        playerJob?.cancel()
        _activePlayerDetailState.value = null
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
