package com.example.ui.screens.football

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CompetitionGroup
import com.example.data.model.FootballMatch
import com.example.data.model.MatchState
import com.example.data.model.MatchStatusFilter
import com.example.data.model.UiState
import com.example.data.repository.FootballRepository
import com.example.ui.theme.Emerald600
import com.example.ui.viewmodel.FootballViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FootballCenterScreen(
    viewModel: FootballViewModel,
    onBackClick: () -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val competitionGroup by viewModel.competitionGroup.collectAsStateWithLifecycle()
    val selectedLeagueSlug by viewModel.selectedLeagueSlug.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val matchesState by viewModel.matchesState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val lastUpdatedLabel by viewModel.lastUpdatedLabel.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteMatchIds.collectAsStateWithLifecycle()

    val standingsLeagueSlug by viewModel.standingsLeagueSlug.collectAsStateWithLifecycle()
    val standingsTitle by viewModel.standingsTitle.collectAsStateWithLifecycle()
    val standingsState by viewModel.standingsState.collectAsStateWithLifecycle()
    val newsState by viewModel.newsState.collectAsStateWithLifecycle()

    val teamsNationalMode by viewModel.teamsNationalMode.collectAsStateWithLifecycle()
    val teamsClubSlug by viewModel.teamsClubLeagueSlug.collectAsStateWithLifecycle()
    val teamsDirectoryState by viewModel.teamsDirectoryState.collectAsStateWithLifecycle()

    val activeMatch by viewModel.activeMatch.collectAsStateWithLifecycle()
    val matchDetailState by viewModel.matchDetailState.collectAsStateWithLifecycle()
    val activeTeamRosterState by viewModel.activeTeamRosterState.collectAsStateWithLifecycle()
    val activePlayerDetailState by viewModel.activePlayerDetailState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab, selectedDate.apiDate, selectedLeagueSlug) {
        if ((selectedTab == 0 || selectedTab == 1) && selectedDate.isToday) {
            while (true) {
                delay(30_000L)
                viewModel.refreshMatches(silent = true)
            }
        }
    }

    val allMatches = (matchesState as? UiState.Success)?.data ?: emptyList()
    val liveMatches = remember(allMatches) {
        allMatches.filter { it.matchState == MatchState.LIVE }
    }

    val filteredMatches = remember(allMatches, competitionGroup, statusFilter, searchQuery, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        allMatches.filter { match ->
            val groupOk = competitionGroup == CompetitionGroup.ALL || match.competitionGroup == competitionGroup
            val statusOk = when (statusFilter) {
                MatchStatusFilter.ALL -> true
                MatchStatusFilter.LIVE -> match.matchState == MatchState.LIVE
                MatchStatusFilter.UPCOMING -> match.matchState == MatchState.UPCOMING
                MatchStatusFilter.FINISHED -> match.matchState == MatchState.FINISHED
                MatchStatusFilter.FAVORITES -> match.id in favoriteIds
            }
            val queryOk = if (q.isEmpty()) {
                true
            } else {
                q in match.homeTeam.name.lowercase() ||
                    q in match.homeTeam.shortName.lowercase() ||
                    q in match.awayTeam.name.lowercase() ||
                    q in match.awayTeam.shortName.lowercase() ||
                    q in match.leagueName.lowercase()
            }
            groupOk && statusOk && queryOk
        }
    }

    val tabs = listOf(
        "ম্যাচ",
        if (liveMatches.isNotEmpty()) "🔴 লাইভ (${liveMatches.size})" else "লাইভ",
        "পয়েন্ট টেবিল",
        "টিম ও ন্যাশনাল",
        "খবর"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Stadium Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(FootballPalette.heroBrush)
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("football_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = Color.White
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ফুটবল স্কোর সেন্টার",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (liveMatches.isNotEmpty()) {
                                LivePulsingBadge(label = "${liveMatches.size} LIVE")
                            }
                        }
                        Text(
                            text = if (lastUpdatedLabel.isNotBlank()) {
                                "ক্লাব ও ন্যাশনাল ম্যাচ, খেলোয়াড়ের ছবি ও প্রোফাইল • আপডেট $lastUpdatedLabel"
                            } else {
                                "সকল লিগ ও ন্যাশনাল ম্যাচ, খেলোয়াড় প্রোফাইল ও লাইনআপ"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            showSearch = !showSearch
                            if (!showSearch) viewModel.setSearchQuery("")
                        },
                        modifier = Modifier.testTag("football_search_toggle")
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "ম্যাচ খুঁজুন",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            when (selectedTab) {
                                0, 1 -> viewModel.refreshMatches(silent = false)
                                2 -> viewModel.loadStandings(standingsLeagueSlug)
                                3 -> viewModel.loadTeamsDirectory(teamsNationalMode, teamsClubSlug)
                                4 -> viewModel.loadNews(selectedLeagueSlug)
                            }
                        },
                        modifier = Modifier.testTag("football_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "রিফ্রেশ করুন",
                            tint = FootballPalette.TrophyGold
                        )
                    }
                }
            }
        }

        if (isRefreshing) {
            LinearProgressIndicator(
                color = Emerald600,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Primary All Football Navigation Tabs
        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("football_tab_$idx")
                )
            }
        }

        AnimatedVisibility(visible = showSearch && (selectedTab == 0 || selectedTab == 1)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("দল, দেশ বা লিগের নাম লিখুন (যেমন: Argentina, Arsenal)...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "মুছুন")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("football_search_input")
            )
        }

        when (selectedTab) {
            0 -> {
                MatchesFeedSection(
                    viewModel = viewModel,
                    matchesState = matchesState,
                    filteredMatches = filteredMatches,
                    favoriteIds = favoriteIds,
                    selectedDateApi = selectedDate.apiDate,
                    competitionGroup = competitionGroup,
                    selectedLeagueSlug = selectedLeagueSlug,
                    statusFilter = statusFilter,
                    onOpenStandings = { slug ->
                        viewModel.openStandingsForLeague(slug)
                        selectedTab = 2
                    },
                    onOpenMatch = { viewModel.openMatchDetail(it) },
                    modifier = Modifier.weight(1f)
                )
            }
            1 -> {
                val queryFilteredLive = remember(liveMatches, searchQuery) {
                    val q = searchQuery.trim().lowercase()
                    if (q.isEmpty()) liveMatches else liveMatches.filter {
                        q in it.homeTeam.name.lowercase() ||
                            q in it.awayTeam.name.lowercase() ||
                            q in it.leagueName.lowercase()
                    }
                }
                LiveMatchesOnlySection(
                    matchesState = matchesState,
                    liveMatches = queryFilteredLive,
                    favoriteIds = favoriteIds,
                    onToggleFavorite = { viewModel.toggleFavoriteMatch(it) },
                    onOpenMatch = { viewModel.openMatchDetail(it) },
                    onOpenStandings = { slug ->
                        viewModel.openStandingsForLeague(slug)
                        selectedTab = 2
                    },
                    onSeeAllMatches = { selectedTab = 0 },
                    onRetry = { viewModel.refreshMatches(silent = false) },
                    modifier = Modifier.weight(1f)
                )
            }
            2 -> {
                FootballStandingsTab(
                    leagues = viewModel.leagues,
                    selectedLeagueSlug = standingsLeagueSlug,
                    standingsTitle = standingsTitle,
                    standingsState = standingsState,
                    onSelectLeague = { viewModel.loadStandings(it) },
                    onTeamClick = { row ->
                        viewModel.openTeamDetail(
                            leagueSlug = standingsLeagueSlug,
                            teamId = row.teamId,
                            teamName = row.teamName,
                            teamLogoUrl = row.teamLogoUrl
                        )
                    },
                    onRetry = { viewModel.loadStandings(standingsLeagueSlug) },
                    modifier = Modifier.weight(1f)
                )
            }
            3 -> {
                FootballTeamsDirectoryTab(
                    nationalMode = teamsNationalMode,
                    clubLeagues = viewModel.clubDirectoryLeagues,
                    selectedClubSlug = teamsClubSlug,
                    teamsState = teamsDirectoryState,
                    onModeChange = { viewModel.setTeamsExplorerMode(it) },
                    onSelectClubLeague = { viewModel.selectTeamsClubLeague(it) },
                    onTeamClick = { item ->
                        viewModel.openTeamDetail(
                            leagueSlug = item.leagueSlug,
                            teamId = item.id,
                            teamName = item.name,
                            teamLogoUrl = item.logoUrl
                        )
                    },
                    onRetry = { viewModel.loadTeamsDirectory(teamsNationalMode, teamsClubSlug) },
                    modifier = Modifier.weight(1f)
                )
            }
            else -> {
                FootballNewsTab(
                    newsState = newsState,
                    onRetry = { viewModel.loadNews(selectedLeagueSlug) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    activeMatch?.let { match ->
        FootballMatchDetailSheet(
            match = match,
            detailState = matchDetailState,
            isFavorite = match.id in favoriteIds,
            onToggleFavorite = { viewModel.toggleFavoriteMatch(match.id) },
            onRefresh = { viewModel.refreshMatchDetail() },
            onTeamClick = { leagueSlug, teamId, teamName, teamLogoUrl ->
                viewModel.openTeamDetail(leagueSlug, teamId, teamName, teamLogoUrl)
            },
            onPlayerFromLineupClick = { player, teamName, teamLogoUrl, leagueSlug ->
                viewModel.openPlayerFromLineup(player, teamName, teamLogoUrl, leagueSlug)
            },
            onPlayerFromTimelineClick = { athleteId, playerName, photoUrl, teamName, leagueSlug ->
                viewModel.openPlayerById(
                    athleteId = athleteId,
                    leagueSlug = leagueSlug,
                    seedName = playerName,
                    seedPhoto = photoUrl,
                    seedTeamName = teamName
                )
            },
            onDismiss = { viewModel.closeMatchDetail() }
        )
    }

    activeTeamRosterState?.let { teamState ->
        FootballTeamSquadSheet(
            state = teamState,
            onPlayerClick = { squadPlayer, roster ->
                viewModel.openPlayerFromSquad(squadPlayer, roster)
            },
            onDismiss = { viewModel.closeTeamDetail() }
        )
    }

    activePlayerDetailState?.let { playerState ->
        FootballPlayerDetailSheet(
            state = playerState,
            onDismiss = { viewModel.closePlayerDetail() }
        )
    }
}

@Composable
private fun MatchesFeedSection(
    viewModel: FootballViewModel,
    matchesState: UiState<List<FootballMatch>>,
    filteredMatches: List<FootballMatch>,
    favoriteIds: Set<String>,
    selectedDateApi: String,
    competitionGroup: CompetitionGroup,
    selectedLeagueSlug: String,
    statusFilter: MatchStatusFilter,
    onOpenStandings: (String) -> Unit,
    onOpenMatch: (FootballMatch) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleLeagues = remember(viewModel.leagues, competitionGroup) {
        if (competitionGroup == CompetitionGroup.ALL) {
            viewModel.leagues
        } else {
            viewModel.leagues.filter {
                it.slug == FootballRepository.ALL_LEAGUES_SLUG || it.group == competitionGroup
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Date Selector Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.dateOptions, key = { it.apiDate }) { option ->
                val selected = option.apiDate == selectedDateApi
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) Emerald600 else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (selected) Emerald600 else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .clickable { viewModel.selectDate(option) }
                        .testTag("football_date_${option.apiDate}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = option.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = option.subLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Competition Type Filter Chips (All, National/International, Club Leagues, Cups)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CompetitionGroup.entries, key = { it.name }) { grp ->
                FilterChip(
                    selected = competitionGroup == grp,
                    onClick = { viewModel.selectCompetitionGroup(grp) },
                    label = { Text(grp.label) },
                    modifier = Modifier.testTag("football_group_${grp.name}")
                )
            }
        }

        // Competitions / Leagues Selector Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(visibleLeagues, key = { it.slug }) { league ->
                FilterChip(
                    selected = selectedLeagueSlug == league.slug,
                    onClick = { viewModel.selectLeague(league.slug) },
                    label = { Text("${league.badgeEmoji} ${league.shortName}") },
                    modifier = Modifier.testTag("football_league_${league.slug}")
                )
            }
        }

        // Status Filter Strip (All, Live, Upcoming, Finished, Favorites)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MatchStatusFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    selected = statusFilter == filter,
                    onClick = { viewModel.setStatusFilter(filter) },
                    label = { Text(filter.label) },
                    modifier = Modifier.testTag("football_status_${filter.name}")
                )
            }
        }

        when (matchesState) {
            is UiState.Idle, is UiState.Loading -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Emerald600)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "ক্লাব ও ন্যাশনাল ম্যাচের লাইভ স্কোর লোড হচ্ছে...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            is UiState.Error -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = Emerald600, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(matchesState.message, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.refreshMatches(silent = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার চেষ্টা করুন")
                        }
                    }
                }
            }
            is UiState.Success -> {
                if (filteredMatches.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = FootballPalette.TrophyGold, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "এই তারিখ বা ফিল্টারে কোনো ম্যাচ পাওয়া যায়নি। অন্য তারিখ, গ্রুপ বা 'সব ম্যাচ' নির্বাচন করে দেখুন।",
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(onClick = {
                                viewModel.selectCompetitionGroup(CompetitionGroup.ALL)
                                viewModel.setStatusFilter(MatchStatusFilter.ALL)
                                viewModel.selectLeague("all")
                                viewModel.setSearchQuery("")
                            }) {
                                Text("সব লিগ ও ম্যাচ দেখুন")
                            }
                        }
                    }
                } else {
                    val grouped = remember(filteredMatches) {
                        filteredMatches.groupBy { it.leagueSlug to it.leagueName }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        grouped.forEach { (leagueKey, leagueMatches) ->
                            val (slug, leagueName) = leagueKey
                            val first = leagueMatches.first()
                            val supportsStandings = viewModel.leagues.firstOrNull { it.slug == slug }?.supportsStandings == true
                            item(key = "header_$slug") {
                                LeagueSectionHeader(
                                    leagueName = leagueName,
                                    leagueLogoUrl = first.leagueLogoUrl,
                                    matchCount = leagueMatches.size,
                                    supportsStandings = supportsStandings,
                                    onOpenStandings = { onOpenStandings(slug) }
                                )
                            }
                            items(leagueMatches, key = { it.id }) { match ->
                                FootballMatchCard(
                                    match = match,
                                    isFavorite = match.id in favoriteIds,
                                    onToggleFavorite = { viewModel.toggleFavoriteMatch(match.id) },
                                    onClick = { onOpenMatch(match) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveMatchesOnlySection(
    matchesState: UiState<List<FootballMatch>>,
    liveMatches: List<FootballMatch>,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onOpenMatch: (FootballMatch) -> Unit,
    onOpenStandings: (String) -> Unit,
    onSeeAllMatches: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        matchesState is UiState.Loading -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
                CircularProgressIndicator(color = Emerald600)
            }
        }
        matchesState is UiState.Error && liveMatches.isEmpty() -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(matchesState.message, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(onClick = onRetry) { Text("আবার চেষ্টা করুন") }
                }
            }
        }
        liveMatches.isEmpty() -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = Emerald600, modifier = Modifier.size(52.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "এই মুহূর্তে কোনো লাইভ ম্যাচ চলছে না",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "আজকের আসন্ন ফিক্সচার ও সমাপ্ত ম্যাচের স্কোর দেখতে 'ম্যাচ' ট্যাবে যান।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onSeeAllMatches,
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                    ) {
                        Text("আজকের সব ম্যাচ দেখুন")
                    }
                }
            }
        }
        else -> {
            val grouped = remember(liveMatches) { liveMatches.groupBy { it.leagueSlug to it.leagueName } }
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                grouped.forEach { (leagueKey, list) ->
                    val (slug, name) = leagueKey
                    item(key = "live_hdr_$slug") {
                        LeagueSectionHeader(
                            leagueName = name,
                            leagueLogoUrl = list.first().leagueLogoUrl,
                            matchCount = list.size,
                            supportsStandings = true,
                            onOpenStandings = { onOpenStandings(slug) }
                        )
                    }
                    items(list, key = { "live_${it.id}" }) { match ->
                        FootballMatchCard(
                            match = match,
                            isFavorite = match.id in favoriteIds,
                            onToggleFavorite = { onToggleFavorite(match.id) },
                            onClick = { onOpenMatch(match) }
                        )
                    }
                }
            }
        }
    }
}
