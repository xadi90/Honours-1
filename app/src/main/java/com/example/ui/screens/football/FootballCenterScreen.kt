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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ArenaBottomNavTab
import com.example.data.model.ArenaCategoryFilter
import com.example.data.model.ArenaStatusFilter
import com.example.data.model.CompetitionGroup
import com.example.data.model.FootballMatch
import com.example.data.model.LiveSportEventItem
import com.example.data.model.MatchState
import com.example.data.model.MatchStatusFilter
import com.example.data.model.PlayerSearchResult
import com.example.data.model.SportsHubDiscipline
import com.example.data.model.UiState
import com.example.data.repository.FootballRepository
import com.example.ui.theme.CrimsonError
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
    val playerSearchQuery by viewModel.playerSearchQuery.collectAsStateWithLifecycle()
    val playerSearchResultsState by viewModel.playerSearchResultsState.collectAsStateWithLifecycle()

    val arenaBottomTab by viewModel.arenaBottomTab.collectAsStateWithLifecycle()
    val arenaCategory by viewModel.arenaCategory.collectAsStateWithLifecycle()
    val arenaStatusFilter by viewModel.arenaStatusFilter.collectAsStateWithLifecycle()
    val cricketMatchesState by viewModel.cricketMatchesState.collectAsStateWithLifecycle()
    val otherSportsState by viewModel.otherSportsState.collectAsStateWithLifecycle()
    val publicTvChannelsState by viewModel.publicTvChannelsState.collectAsStateWithLifecycle()
    val highlightsState by viewModel.highlightsState.collectAsStateWithLifecycle()
    val liveChannelsConfig by viewModel.liveChannelsConfig.collectAsStateWithLifecycle()
    val activeStreamChannel by viewModel.activeStreamChannel.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var favoritesOnlyMode by rememberSaveable { mutableStateOf(false) }
    var activeWatchEvent by remember { mutableStateOf<LiveSportEventItem?>(null) }

    LaunchedEffect(arenaBottomTab, arenaCategory, selectedTab, selectedDate.apiDate, selectedLeagueSlug) {
        if ((arenaBottomTab == ArenaBottomNavTab.HOME || arenaBottomTab == ArenaBottomNavTab.CATEGORIES) && selectedDate.isToday) {
            while (true) {
                delay(15_000L)
                viewModel.refreshMatches(silent = true)
                viewModel.loadCricketMatches(showLoading = false)
            }
        }
    }

    LaunchedEffect(activeMatch?.id, activeMatch?.matchState) {
        if (activeMatch?.matchState == MatchState.LIVE) {
            while (true) {
                delay(15_000L)
                viewModel.refreshMatchDetail(silent = true)
            }
        }
    }

    val allMatches = (matchesState as? UiState.Success)?.data ?: emptyList()
    val liveMatches = remember(allMatches) {
        allMatches.filter { it.matchState == MatchState.LIVE }
    }
    val cricketEvents = (cricketMatchesState as? UiState.Success)?.data ?: emptyList()
    val otherEvents = (otherSportsState as? UiState.Success)?.data ?: emptyList()

    val unifiedEvents = remember(allMatches, cricketEvents, otherEvents) {
        val footballAsEvents = allMatches.map { m ->
            LiveSportEventItem(
                id = m.id,
                sportCode = "football",
                seriesName = m.leagueName,
                formatLabel = if (m.competitionGroup == CompetitionGroup.NATIONAL) "INTL" else "CLUB",
                statusDetail = m.statusDetail,
                matchState = m.matchState,
                homeName = m.homeTeam.name,
                homeShort = m.homeTeam.shortName.ifBlank { m.homeTeam.name.take(3).uppercase() },
                homeLogoUrl = m.homeTeam.logoUrl,
                homeScore = m.homeTeam.score,
                awayName = m.awayTeam.name,
                awayShort = m.awayTeam.shortName.ifBlank { m.awayTeam.name.take(3).uppercase() },
                awayLogoUrl = m.awayTeam.logoUrl,
                awayScore = m.awayTeam.score,
                venue = listOf(m.venueName, m.venueCity).filter { it.isNotBlank() }.joinToString(", "),
                kickoffLabel = if (m.matchState == MatchState.LIVE) {
                    m.displayClock.ifBlank { "LIVE" }
                } else {
                    m.localKickoffLabel
                },
                broadcastLabel = m.broadcastLabel,
                situationNote = m.statusDetail,
                sortEpochMs = m.sortEpochMs,
                rawFootballMatch = m
            )
        }
        (cricketEvents + footballAsEvents + otherEvents)
            .sortedWith(
                compareBy<LiveSportEventItem>(
                    {
                        when (it.matchState) {
                            MatchState.LIVE -> 0
                            MatchState.UPCOMING -> 1
                            MatchState.FINISHED -> 2
                        }
                    },
                    { it.sortEpochMs }
                )
            )
    }

    val categoryCounts = remember(unifiedEvents) {
        ArenaCategoryFilter.entries.associateWith { cat ->
            unifiedEvents.count { it.sportCode in cat.sportCodes }
        }
    }

    val categoryFilteredEvents = remember(unifiedEvents, arenaCategory, searchQuery, favoritesOnlyMode, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        unifiedEvents.filter { ev ->
            val catOk = ev.sportCode in arenaCategory.sportCodes
            val favOk = !favoritesOnlyMode || ev.id in favoriteIds
            val queryOk = q.isEmpty() ||
                q in ev.homeName.lowercase() ||
                q in ev.awayName.lowercase() ||
                q in ev.seriesName.lowercase() ||
                q in ev.sportCode.lowercase()
            catOk && favOk && queryOk
        }
    }

    val recentCount = remember(categoryFilteredEvents) {
        categoryFilteredEvents.count { it.matchState == MatchState.FINISHED }
    }
    val liveCount = remember(categoryFilteredEvents) {
        categoryFilteredEvents.count { it.matchState == MatchState.LIVE }
    }
    val upcomingCount = remember(categoryFilteredEvents) {
        categoryFilteredEvents.count { it.matchState == MatchState.UPCOMING }
    }

    val visibleHomeEvents = remember(categoryFilteredEvents, arenaStatusFilter) {
        when (arenaStatusFilter) {
            ArenaStatusFilter.RECENT -> categoryFilteredEvents.filter { it.matchState == MatchState.FINISHED }
            ArenaStatusFilter.LIVE -> categoryFilteredEvents.filter { it.matchState == MatchState.LIVE }
            ArenaStatusFilter.UPCOMING -> categoryFilteredEvents.filter { it.matchState == MatchState.UPCOMING }
            ArenaStatusFilter.ALL -> categoryFilteredEvents
        }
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
        if (liveMatches.isNotEmpty()) "লাইভ (${liveMatches.size})" else "লাইভ",
        "পয়েন্ট টেবিল",
        "টিম ও ন্যাশনাল",
        "খেলোয়াড়",
        "খবর"
    )

    val useDarkArenaCanvas = arenaBottomTab != ArenaBottomNavTab.CATEGORIES
    val totalLiveCount = unifiedEvents.count { it.matchState == MatchState.LIVE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (useDarkArenaCanvas) ArenaDarkColors.Background else MaterialTheme.colorScheme.background)
    ) {
        // Sportzfy-Inspired Top Arena Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (useDarkArenaCanvas) ArenaDarkColors.BottomBarBg else FootballPalette.heroBrush.let { ArenaDarkColors.BottomBarBg })
                .statusBarsPadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Solución Live TV",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaDarkColors.CyanGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (totalLiveCount > 0) {
                                LivePulsingBadge(label = "$totalLiveCount LIVE")
                            }
                        }
                        Text(
                            text = if (lastUpdatedLabel.isNotBlank()) {
                                "লাইভ খেলা, TV Mode ও হাইলাইটস • $lastUpdatedLabel"
                            } else {
                                "Cricket, Football, Motor, Combat & Live Channels"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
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
                        onClick = { favoritesOnlyMode = !favoritesOnlyMode },
                        modifier = Modifier.testTag("sports_favorites_toggle")
                    ) {
                        Icon(
                            imageVector = if (favoritesOnlyMode) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = "প্রিয় ম্যাচ",
                            tint = if (favoritesOnlyMode) FootballPalette.TrophyGold else Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            when (arenaBottomTab) {
                                ArenaBottomNavTab.HOME -> {
                                    viewModel.refreshMatches(silent = false)
                                    viewModel.loadCricketMatches(showLoading = true)
                                    viewModel.loadOtherSportsMatches(showLoading = true)
                                }
                                ArenaBottomNavTab.TV_MODE -> viewModel.loadPublicTvChannels(showLoading = true)
                                ArenaBottomNavTab.HIGHLIGHTS -> viewModel.loadHighlights(showLoading = true)
                                ArenaBottomNavTab.CATEGORIES -> when (selectedTab) {
                                    0, 1 -> viewModel.refreshMatches(silent = false)
                                    2 -> viewModel.loadStandings(standingsLeagueSlug)
                                    3 -> viewModel.loadTeamsDirectory(teamsNationalMode, teamsClubSlug)
                                    4 -> if (playerSearchQuery.trim().length >= 2) viewModel.searchPlayers(playerSearchQuery)
                                    5 -> viewModel.loadNews(selectedLeagueSlug)
                                }
                            }
                        },
                        modifier = Modifier.testTag("football_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "রিফ্রেশ করুন",
                            tint = ArenaDarkColors.CyanGlow
                        )
                    }
                }
            }

            if (arenaBottomTab == ArenaBottomNavTab.CATEGORIES) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    indicator = {
                        TabRowDefaults.PrimaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTab, matchContentSize = true),
                            color = FootballPalette.TrophyGold,
                            height = 3.dp
                        )
                    },
                    divider = {}
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            selectedContentColor = Color.White,
                            unselectedContentColor = Color.White.copy(alpha = 0.68f),
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (idx == 1 && liveMatches.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(CrimsonError)
                                        )
                                    }
                                    Text(
                                        text = title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selectedTab == idx) FontWeight.ExtraBold else FontWeight.Medium
                                    )
                                }
                            },
                            modifier = Modifier.testTag("football_tab_$idx")
                        )
                    }
                }
            }
        }

        if (isRefreshing) {
            LinearProgressIndicator(
                color = ArenaDarkColors.CyanGlow,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            AnimatedVisibility(visible = showSearch && (arenaBottomTab == ArenaBottomNavTab.HOME || arenaBottomTab == ArenaBottomNavTab.CATEGORIES)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("দল, দেশ বা টুর্নামেন্ট খুঁজুন (যেমন: Bangladesh, Australia, Real Madrid)...") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    colors = if (useDarkArenaCanvas) {
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaDarkColors.CyanGlow,
                            unfocusedBorderColor = ArenaDarkColors.CardBorder,
                            focusedTextColor = ArenaDarkColors.TextPrimary,
                            unfocusedTextColor = ArenaDarkColors.TextPrimary
                        )
                    } else {
                        OutlinedTextFieldDefaults.colors()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("football_search_input")
                )
            }

            when (arenaBottomTab) {
                ArenaBottomNavTab.HOME -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("arena_home_events_list"),
                        contentPadding = PaddingValues(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            ArenaMarqueeAndNoticeBanner(
                                noticeText = liveChannelsConfig.noticeText,
                                liveMatchCount = totalLiveCount,
                                tvChannelCount = liveChannelsConfig.channels.size,
                                onOpenTvMode = { viewModel.selectArenaTab(ArenaBottomNavTab.TV_MODE) }
                            )
                        }

                        item {
                            ArenaCategoryCircleStrip(
                                selectedCategory = arenaCategory,
                                counts = categoryCounts,
                                onSelectCategory = { viewModel.selectArenaCategory(it) }
                            )
                        }

                        item {
                            ArenaStatusPillRow(
                                selectedStatus = arenaStatusFilter,
                                recentCount = recentCount,
                                liveCount = liveCount,
                                upcomingCount = upcomingCount,
                                totalCount = categoryFilteredEvents.size,
                                onSelectStatus = { viewModel.selectArenaStatusFilter(it) }
                            )
                        }

                        if ((matchesState is UiState.Loading && cricketMatchesState is UiState.Loading) && visibleHomeEvents.isEmpty()) {
                            item {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = ArenaDarkColors.CyanGlow)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "সব খেলার লাইভ স্কোর ও ব্রডকাস্ট লোড হচ্ছে...",
                                            color = ArenaDarkColors.TextSecondary,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        } else if (visibleHomeEvents.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ArenaDarkColors.CardSurface,
                                    border = BorderStroke(1.dp, ArenaDarkColors.CardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(20.dp)
                                    ) {
                                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ArenaDarkColors.GoldAccent, modifier = Modifier.size(40.dp))
                                        Text(
                                            text = "এই ফিল্টারে কোনো ম্যাচ পাওয়া যায়নি। 'All' বা 'TV Mode' দেখে নিন।",
                                            color = ArenaDarkColors.TextSecondary,
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.selectArenaCategory(ArenaCategoryFilter.ALL)
                                                viewModel.selectArenaStatusFilter(ArenaStatusFilter.ALL)
                                            },
                                            border = BorderStroke(1.dp, ArenaDarkColors.CyanGlow)
                                        ) {
                                            Text("সব খেলা দেখুন", color = ArenaDarkColors.CyanGlow)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(visibleHomeEvents, key = { "arena_${it.sportCode}_${it.id}" }) { event ->
                                Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                    ArenaSportEventCard(
                                        event = event,
                                        onCardClick = {
                                            if (event.rawFootballMatch != null) {
                                                viewModel.openMatchDetail(event.rawFootballMatch)
                                            } else {
                                                activeWatchEvent = event
                                            }
                                        },
                                        onWatchClick = { activeWatchEvent = event }
                                    )
                                }
                            }
                        }
                    }
                }

                ArenaBottomNavTab.TV_MODE -> {
                    ArenaTvModeSection(
                        channelsConfig = liveChannelsConfig,
                        publicTvState = publicTvChannelsState,
                        onPlayStream = { channel -> viewModel.openStreamPlayer(channel) },
                        onRefreshPublicTv = { viewModel.loadPublicTvChannels(showLoading = true) },
                        modifier = Modifier.weight(1f)
                    )
                }

                ArenaBottomNavTab.HIGHLIGHTS -> {
                    ArenaHighlightsSection(
                        highlightsState = highlightsState,
                        onPlayStream = { channel -> viewModel.openStreamPlayer(channel) },
                        onRetry = { viewModel.loadHighlights(showLoading = true) },
                        modifier = Modifier.weight(1f)
                    )
                }

                ArenaBottomNavTab.CATEGORIES -> {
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
                            val upcomingMatches = remember(allMatches, searchQuery) {
                                val q = searchQuery.trim().lowercase()
                                val list = allMatches.filter { it.matchState == MatchState.UPCOMING }
                                if (q.isEmpty()) list else list.filter {
                                    q in it.homeTeam.name.lowercase() ||
                                        q in it.awayTeam.name.lowercase() ||
                                        q in it.leagueName.lowercase()
                                }
                            }
                            LiveMatchesOnlySection(
                                matchesState = matchesState,
                                liveMatches = queryFilteredLive,
                                upcomingFallback = upcomingMatches.take(15),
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
                        4 -> {
                            FootballPlayersSearchTab(
                                query = playerSearchQuery,
                                resultsState = playerSearchResultsState,
                                onQueryChange = { viewModel.setPlayerSearchQuery(it) },
                                onSearchSubmit = { q -> viewModel.searchPlayers(q) },
                                onPlayerClick = { item -> viewModel.openPlayerFromSearch(item) },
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
            }
        }

        ArenaSportsBottomBar(
            selectedTab = arenaBottomTab,
            onSelectTab = { viewModel.selectArenaTab(it) }
        )
    }

    activeWatchEvent?.let { watchEvent ->
        MatchWatchPickerSheet(
            event = watchEvent,
            channels = liveChannelsConfig.channels,
            onPlayStream = { channel -> viewModel.openStreamPlayer(channel) },
            onOpenFootballDetail = { fb -> viewModel.openMatchDetail(fb) },
            onDismiss = { activeWatchEvent = null }
        )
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
            onWatchLiveClick = {
                viewModel.closeMatchDetail()
                viewModel.selectArenaTab(ArenaBottomNavTab.TV_MODE)
            },
            onDismiss = { viewModel.closeMatchDetail() }
        )
    }

    activeStreamChannel?.let { channel ->
        LiveHlsVideoPlayerSheet(
            channel = channel,
            onDismiss = { viewModel.closeStreamPlayer() }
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
    var showLeagueDrawer by rememberSaveable { mutableStateOf(false) }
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
        // Compact Date Bar + League Filter Toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(viewModel.dateOptions, key = { it.apiDate }) { option ->
                    val selected = option.apiDate == selectedDateApi
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Emerald600 else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) Emerald600 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .clickable { viewModel.selectDate(option) }
                            .testTag("football_date_${option.apiDate}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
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
                                color = if (selected) Color.White.copy(alpha = 0.86f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (showLeagueDrawer) Emerald600.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (showLeagueDrawer) Emerald600 else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .padding(end = 16.dp)
                    .minimumInteractiveComponentSize()
                    .clickable { showLeagueDrawer = !showLeagueDrawer }
                    .testTag("football_filter_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "ফিল্টার",
                        tint = if (showLeagueDrawer) Emerald600 else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "লিগ",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (showLeagueDrawer) Emerald600 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Status Filter Bar (Always 1-tap reachable)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(MatchStatusFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    selected = statusFilter == filter,
                    onClick = { viewModel.setStatusFilter(filter) },
                    label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Emerald600.copy(alpha = 0.16f),
                        selectedLabelColor = Emerald600
                    ),
                    modifier = Modifier.testTag("football_status_${filter.name}")
                )
            }
        }

        // Collapsible Competition Group & League Strips
        AnimatedVisibility(visible = showLeagueDrawer) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(CompetitionGroup.entries, key = { it.name }) { grp ->
                        FilterChip(
                            selected = competitionGroup == grp,
                            onClick = { viewModel.selectCompetitionGroup(grp) },
                            label = { Text(grp.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("football_group_${grp.name}")
                        )
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(visibleLeagues, key = { it.slug }) { league ->
                        FilterChip(
                            selected = selectedLeagueSlug == league.slug,
                            onClick = { viewModel.selectLeague(league.slug) },
                            label = { Text("${league.badgeEmoji} ${league.shortName}", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("football_league_${league.slug}")
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            modifier = Modifier.padding(top = 4.dp)
        )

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
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
    upcomingFallback: List<FootballMatch>,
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
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = Emerald600, modifier = Modifier.size(38.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "এই মুহূর্তে কোনো লাইভ ম্যাচ চলছে না",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "আজকের আসন্ন ফিক্সচার ও সমাপ্ত ম্যাচের স্কোর দেখতে নিচে বা 'ম্যাচ' ট্যাবে দেখুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(onClick = onSeeAllMatches) {
                                Text("সব ম্যাচ ও ফিক্সচার দেখুন")
                            }
                        }
                    }
                }
                if (upcomingFallback.isNotEmpty()) {
                    item {
                        Text(
                            text = "শীঘ্রই শুরু হচ্ছে (আসন্ন ম্যাচসমূহ)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Emerald600,
                            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                        )
                    }
                    items(upcomingFallback, key = { "live_up_${it.id}" }) { match ->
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
        else -> {
            val grouped = remember(liveMatches) { liveMatches.groupBy { it.leagueSlug to it.leagueName } }
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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

@Composable
private fun FootballPlayersSearchTab(
    query: String,
    resultsState: UiState<List<PlayerSearchResult>>,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onPlayerClick: (PlayerSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickPlayers = remember {
        listOf(
            "Lionel Messi",
            "Cristiano Ronaldo",
            "Lamine Yamal",
            "Kylian Mbappe",
            "Jamal Bhuyan",
            "Erling Haaland",
            "Neymar",
            "Mohamed Salah",
            "Vinicius Junior"
        )
    }

    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            delay(450L)
            onSearchSubmit(trimmed)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("খেলোয়াড় খুঁজুন (যেমন: Messi, Jamal Bhuyan, Ronaldo)...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "মুছুন")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(query) }),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("player_global_search_input")
            )
            Button(
                onClick = { onSearchSubmit(query) },
                enabled = query.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("player_global_search_btn")
            ) {
                Icon(Icons.Default.Search, contentDescription = "খুঁজুন")
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPlayers, key = { it }) { star ->
                FilterChip(
                    selected = query.equals(star, ignoreCase = true),
                    onClick = { onSearchSubmit(star) },
                    label = { Text(star) },
                    modifier = Modifier.testTag("player_quick_chip_$star")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when (resultsState) {
            is UiState.Idle -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PersonSearch,
                            contentDescription = null,
                            tint = Emerald600,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "বিশ্বের যেকোনো ফুটবলারের নাম লিখে সার্চ করুন",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "খেলোয়াড়ের ছবি, রেটিং, বায়ো, পরিসংখ্যান ও ক্যারিয়ারের সব অর্জন ও শিরোপা দেখতে পারবেন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            is UiState.Loading -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Emerald600)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("খেলোয়াড়ের তথ্য ও ছবি খোঁজা হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is UiState.Error -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(resultsState.message, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onSearchSubmit(query) },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                        ) {
                            Text("আবার খুঁজুন")
                        }
                    }
                }
            }
            is UiState.Success -> {
                val list = resultsState.data
                if (list.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp)) {
                        Text(
                            text = "'$query' নামে কোনো ফুটবলার পাওয়া যায়নি। ইংরেজি বানান দিয়ে চেষ্টা করুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(list, key = { "${it.source}_${it.athleteId}_${it.fullName}" }) { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPlayerClick(item) }
                                    .testTag("player_search_result_${item.athleteId}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    PlayerPhotoAvatar(
                                        name = item.fullName,
                                        photoUrl = item.headshotUrl,
                                        fallbackPhotoUrl = item.fallbackHeadshotUrl,
                                        sizeDp = 46,
                                        jersey = item.jersey
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.fullName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val sub = listOfNotNull(
                                            item.teamName.takeIf { it.isNotBlank() },
                                            item.position.takeIf { it.isNotBlank() },
                                            item.leagueName.takeIf { it.isNotBlank() },
                                            item.nationality.takeIf { it.isNotBlank() }
                                        ).joinToString(" • ")
                                        if (sub.isNotBlank()) {
                                            Text(
                                                text = sub,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        text = "প্রোফাইল",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Emerald600
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "বিস্তারিত দেখুন",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
