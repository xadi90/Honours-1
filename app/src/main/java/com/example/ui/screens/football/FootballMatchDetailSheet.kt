package com.example.ui.screens.football

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FootballMatch
import com.example.data.model.FootballMatchSummary
import com.example.data.model.MatchLineupPlayer
import com.example.data.model.MatchLineupTeam
import com.example.data.model.MatchStatItem
import com.example.data.model.MatchState
import com.example.data.model.MatchTimelineEvent
import com.example.data.model.UiState
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FootballMatchDetailSheet(
    match: FootballMatch,
    detailState: UiState<FootballMatchSummary>?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit,
    onTeamClick: (leagueSlug: String, teamId: String, teamName: String, teamLogoUrl: String) -> Unit,
    onPlayerFromLineupClick: (player: MatchLineupPlayer, teamName: String, teamLogoUrl: String, leagueSlug: String) -> Unit,
    onPlayerFromTimelineClick: (athleteId: String, playerName: String, photoUrl: String, teamName: String, leagueSlug: String) -> Unit,
    onWatchLiveClick: ((FootballMatch) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedSubTab by rememberSaveable(match.id) { mutableIntStateOf(0) }
    val subTabs = listOf("ঘটনা", "পরিসংখ্যান", "লাইনআপ ও পিচ", "H2H ও ফর্ম")

    val summary = (detailState as? UiState.Success)?.data
    val displayMatch = summary?.match ?: match

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .widthIn(max = 700.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            // Stadium Scoreboard Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FootballPalette.heroBrush)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = displayMatch.leagueName,
                            style = MaterialTheme.typography.labelMedium,
                            color = FootballPalette.TrophyGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.testTag("detail_favorite_btn")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "প্রিয়",
                                    tint = if (isFavorite) Gold500 else Color.White.copy(alpha = 0.85f)
                                )
                            }
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier.testTag("detail_refresh_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "রিফ্রেশ",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("detail_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "বন্ধ করুন",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = displayMatch.homeTeam.id.isNotBlank()) {
                                    onTeamClick(
                                        displayMatch.leagueSlug,
                                        displayMatch.homeTeam.id,
                                        displayMatch.homeTeam.name,
                                        displayMatch.homeTeam.logoUrl
                                    )
                                }
                                .padding(vertical = 4.dp)
                                .testTag("detail_home_team_btn")
                        ) {
                            TeamCrestBadge(
                                teamName = displayMatch.homeTeam.shortName.ifBlank { displayMatch.homeTeam.name },
                                logoUrl = displayMatch.homeTeam.logoUrl,
                                sizeDp = 52
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = displayMatch.homeTeam.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                            Text(
                                text = "স্কোয়াড দেখুন",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Gold500.copy(alpha = 0.9f)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            when (displayMatch.matchState) {
                                MatchState.LIVE -> LivePulsingBadge(
                                    label = displayMatch.displayClock.ifBlank { "LIVE" }
                                )
                                MatchState.UPCOMING -> Text(
                                    text = displayMatch.localKickoffLabel.ifBlank { "আসন্ন" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FootballPalette.TrophyGold,
                                    fontWeight = FontWeight.Bold
                                )
                                MatchState.FINISHED -> Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = displayMatch.statusDetail.ifBlank { "FULL TIME" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (displayMatch.matchState == MatchState.UPCOMING) {
                                    "VS"
                                } else {
                                    "${displayMatch.homeTeam.score.ifBlank { "0" }} : ${displayMatch.awayTeam.score.ifBlank { "0" }}"
                                },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 30.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            val heroSchedule = displayMatch.localKickoffLabel.ifBlank { displayMatch.localDateLabel }
                            if (heroSchedule.isNotBlank() && displayMatch.matchState != MatchState.UPCOMING) {
                                Text(
                                    text = heroSchedule,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = Color.White.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = displayMatch.awayTeam.id.isNotBlank()) {
                                    onTeamClick(
                                        displayMatch.leagueSlug,
                                        displayMatch.awayTeam.id,
                                        displayMatch.awayTeam.name,
                                        displayMatch.awayTeam.logoUrl
                                    )
                                }
                                .padding(vertical = 4.dp)
                                .testTag("detail_away_team_btn")
                        ) {
                            TeamCrestBadge(
                                teamName = displayMatch.awayTeam.shortName.ifBlank { displayMatch.awayTeam.name },
                                logoUrl = displayMatch.awayTeam.logoUrl,
                                sizeDp = 52
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = displayMatch.awayTeam.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                            Text(
                                text = "স্কোয়াড দেখুন",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Gold500.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            SecondaryTabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = Emerald600,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedSubTab),
                        color = Emerald600,
                        height = 3.dp
                    )
                }
            ) {
                subTabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedSubTab == idx,
                        onClick = { selectedSubTab = idx },
                        selectedContentColor = Emerald600,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selectedSubTab == idx) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            if (detailState is UiState.Loading) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Emerald600)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("ম্যাচ, খেলোয়াড়ের ছবি ও লাইনআপ লোড হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                val safeSummary = summary ?: FootballMatchSummary(match = displayMatch)
                when (selectedSubTab) {
                    0 -> MatchTimelineAndInfoTab(
                        summary = safeSummary,
                        onRefresh = onRefresh,
                        onWatchLiveClick = onWatchLiveClick,
                        onPlayerClick = { ev ->
                            if (ev.primaryPlayerId.isNotBlank() || ev.primaryPlayerName.isNotBlank()) {
                                onPlayerFromTimelineClick(
                                    ev.primaryPlayerId,
                                    ev.primaryPlayerName.ifBlank { ev.primaryText },
                                    ev.primaryPlayerPhotoUrl,
                                    ev.teamName,
                                    displayMatch.leagueSlug
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    1 -> MatchStatsTab(safeSummary, modifier = Modifier.weight(1f))
                    2 -> MatchLineupsAndPitchTab(
                        lineups = safeSummary.lineups,
                        leagueSlug = displayMatch.leagueSlug,
                        onPlayerClick = onPlayerFromLineupClick,
                        modifier = Modifier.weight(1f)
                    )
                    else -> MatchFormAndH2HTab(safeSummary, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MatchTimelineAndInfoTab(
    summary: FootballMatchSummary,
    onRefresh: () -> Unit,
    onWatchLiveClick: ((FootballMatch) -> Unit)? = null,
    onPlayerClick: (MatchTimelineEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val events = summary.timeline
    val m = summary.match
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("match_info_card")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "ম্যাচের তথ্য ও সময়সূচি",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Emerald600
                    )
                    if (m.leagueName.isNotBlank()) {
                        InfoMetaRow(Icons.Default.EmojiEvents, "প্রতিযোগিতা", m.leagueName)
                    }
                    val scheduleText = m.localKickoffLabel.ifBlank { m.localDateLabel }
                    if (scheduleText.isNotBlank()) {
                        InfoMetaRow(Icons.Default.CalendarMonth, "কবে খেলা / সময়", scheduleText)
                    }
                    val stateDisplay = when (m.matchState) {
                        MatchState.LIVE -> "লাইভ চলছে (${m.displayClock.ifBlank { m.statusDetail.ifBlank { "LIVE" } }})"
                        MatchState.UPCOMING -> "আসন্ন ম্যাচ (${m.statusDetail.ifBlank { "নির্ধারিত" }})"
                        MatchState.FINISHED -> "ম্যাচ সমাপ্ত (${m.statusDetail.ifBlank { "FT" }})"
                    }
                    InfoMetaRow(Icons.Default.Schedule, "অবস্থা", stateDisplay)
                    if (m.venueName.isNotBlank()) {
                        InfoMetaRow(
                            icon = Icons.Default.LocationOn,
                            label = "ভেন্যু",
                            value = listOf(m.venueName, m.venueCity).filter { it.isNotBlank() }.joinToString(", ")
                        )
                    }
                    if (summary.attendance.isNotBlank()) {
                        InfoMetaRow(Icons.Default.Groups, "দর্শক", summary.attendance)
                    }
                    if (summary.refereeName.isNotBlank()) {
                        InfoMetaRow(Icons.Default.Person, "রেফারি", summary.refereeName)
                    }
                    if (m.broadcastLabel.isNotBlank()) {
                        InfoMetaRow(Icons.Default.Tv, "সম্প্রচার", m.broadcastLabel)
                    }
                    if (onWatchLiveClick != null && (m.matchState == MatchState.LIVE || m.broadcastLabel.isNotBlank())) {
                        Spacer(modifier = Modifier.height(4.dp))
                        androidx.compose.material3.Button(
                            onClick = { onWatchLiveClick(m) },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Emerald600),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("detail_watch_live_btn")
                        ) {
                            Icon(Icons.Default.Tv, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("লাইভ খেলা ও ব্রডকাস্ট চ্যানেল দেখুন")
                        }
                    }
                    if (m.homeTeam.recentForm.isNotBlank() || m.awayTeam.recentForm.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            if (m.homeTeam.recentForm.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = m.homeTeam.shortName.ifBlank { "Home" },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    RecentFormDots(m.homeTeam.recentForm)
                                }
                            }
                            if (m.awayTeam.recentForm.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    RecentFormDots(m.awayTeam.recentForm)
                                    Text(
                                        text = m.awayTeam.shortName.ifBlank { "Away" },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (summary.isPartialFallback) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Gold500.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Gold500.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "বিস্তারিত পরিসংখ্যান ও লাইনআপ সার্ভার থেকে পাওয়া যায়নি।",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(onClick = onRefresh) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("রিফ্রেশ")
                        }
                    }
                }
            }
        }

        if (events.isEmpty()) {
            item {
                Text(
                    text = if (m.matchState == MatchState.UPCOMING) {
                        "ম্যাচ শুরু হলে গোল, কার্ড ও পরিবর্তনের লাইভ টাইমলাইন এবং খেলোয়াড়ের ছবি এখানে দেখা যাবে।"
                    } else {
                        "এই ম্যাচের বিস্তারিত মিনিট-বাই-মিনিট টাইমলাইন এখনো প্রকাশিত হয়নি।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                )
            }
        } else {
            items(events, key = { it.id }) { ev ->
                TimelineEventRow(
                    ev = ev,
                    isHome = ev.teamId == m.homeTeam.id,
                    onClick = { onPlayerClick(ev) }
                )
            }
        }
    }
}

@Composable
private fun InfoMetaRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Emerald600, modifier = Modifier.size(16.dp))
        Text(text = "$label:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TimelineEventRow(
    ev: MatchTimelineEvent,
    isHome: Boolean,
    onClick: () -> Unit
) {
    val iconEmoji = when (ev.eventType) {
        "goal" -> "⚽"
        "yellow_card" -> "🟨"
        "red_card" -> "🟥"
        "substitution" -> "🔄"
        else -> "•"
    }
    val hasPlayer = ev.primaryPlayerId.isNotBlank() || ev.primaryPlayerName.isNotBlank()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = hasPlayer, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (ev.eventType == "goal") Emerald600.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = ev.clock,
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = if (ev.eventType == "goal") Emerald600 else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            if (ev.primaryPlayerPhotoUrl.isNotBlank() || ev.primaryPlayerName.isNotBlank()) {
                PlayerPhotoAvatar(
                    name = ev.primaryPlayerName.ifBlank { ev.primaryText },
                    photoUrl = ev.primaryPlayerPhotoUrl,
                    fallbackPhotoUrl = ev.primaryPlayerFallbackPhotoUrl,
                    sizeDp = 34
                )
            }
            Text(text = iconEmoji, fontSize = 18.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ev.primaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (ev.secondaryText.isNotBlank() || ev.teamName.isNotBlank()) {
                    Text(
                        text = listOf(ev.teamName, ev.secondaryText).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (ev.teamName.isNotBlank()) {
                Surface(
                    shape = CircleShape,
                    color = if (isHome) Emerald600.copy(alpha = 0.12f) else Gold500.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (isHome) "H" else "A",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isHome) Emerald600 else Gold500,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchStatsTab(
    summary: FootballMatchSummary,
    modifier: Modifier = Modifier
) {
    val stats = summary.stats
    if (stats.isEmpty()) {
        Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxWidth().padding(24.dp)) {
            Text(
                text = "ম্যাচ পরিসংখ্যান (বল দখল, শট, কর্নার) ম্যাচ চলাকালীন বা শেষে পাওয়া যাবে।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(stats, key = { it.label }) { item ->
            StatComparisonBar(item)
        }
    }
}

@Composable
private fun StatComparisonBar(item: MatchStatItem) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = item.homeValue,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.ExtraBold,
                color = Emerald600
            )
            Text(
                text = item.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = item.awayValue,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.ExtraBold,
                color = Gold500
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(item.homeFraction.coerceIn(0.05f, 0.95f))
                    .background(Emerald600)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight((1f - item.homeFraction).coerceIn(0.05f, 0.95f))
                    .background(Gold500)
            )
        }
    }
}

@Composable
private fun MatchLineupsAndPitchTab(
    lineups: List<MatchLineupTeam>,
    leagueSlug: String,
    onPlayerClick: (MatchLineupPlayer, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (lineups.isEmpty()) {
        Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxWidth().padding(24.dp)) {
            Text(
                text = "ম্যাচের শুরুর আগে (সাধারণত ৪৫-৬০ মিনিট আগে) উভয় দলের একাদশ, ফর্মেশন ও খেলোয়াড়দের ছবি যুক্ত হয়।",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }
    var selectedTeamIdx by rememberSaveable(lineups.firstOrNull()?.teamId) { mutableIntStateOf(0) }
    val activeTeam = lineups.getOrElse(selectedTeamIdx) { lineups.first() }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            lineups.forEachIndexed { idx, team ->
                FilterChip(
                    selected = selectedTeamIdx == idx,
                    onClick = { selectedTeamIdx = idx },
                    label = {
                        Text(
                            text = "${team.teamName} (${team.formation})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (activeTeam.starters.isNotEmpty()) {
                item(key = "pitch_view_${activeTeam.teamId}") {
                    FootballPitchFormationView(
                        lineupTeam = activeTeam,
                        onPlayerClick = { player ->
                            onPlayerClick(player, activeTeam.teamName, activeTeam.teamLogoUrl, leagueSlug)
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "খেলোয়াড়ের ছবিতে ট্যাপ করে ব্যক্তিগত প্রোফাইল ও পরিসংখ্যান দেখুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald600,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
            item {
                Text(
                    text = "মূল একাদশ (Starting XI • ${activeTeam.formation})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Emerald600
                )
            }
            items(activeTeam.starters, key = { "st_${it.athleteId}_${it.name}" }) { player ->
                MatchPlayerLineupCard(
                    player = player,
                    onClick = { onPlayerClick(player, activeTeam.teamName, activeTeam.teamLogoUrl, leagueSlug) }
                )
            }
            if (activeTeam.substitutes.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "বদলি খেলোয়াড় (Substitutes)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Gold500
                    )
                }
                items(activeTeam.substitutes, key = { "sub_${it.athleteId}_${it.name}" }) { player ->
                    MatchPlayerLineupCard(
                        player = player,
                        onClick = { onPlayerClick(player, activeTeam.teamName, activeTeam.teamLogoUrl, leagueSlug) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchFormAndH2HTab(
    summary: FootballMatchSummary,
    modifier: Modifier = Modifier
) {
    val m = summary.match
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "সাম্প্রতিক ম্যাচ ফর্ম (শেষ ৫ ম্যাচ)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(m.homeTeam.shortName.ifBlank { m.homeTeam.name }, fontWeight = FontWeight.SemiBold)
                        if (m.homeTeam.recentForm.isNotBlank()) {
                            RecentFormDots(m.homeTeam.recentForm)
                        } else {
                            Text("তথ্য নেই", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(m.awayTeam.shortName.ifBlank { m.awayTeam.name }, fontWeight = FontWeight.SemiBold)
                        if (m.awayTeam.recentForm.isNotBlank()) {
                            RecentFormDots(m.awayTeam.recentForm)
                        } else {
                            Text("তথ্য নেই", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (summary.headToHead.isNotEmpty()) {
            item {
                Text(
                    text = "পূর্ববর্তী মুখোমুখি লড়াই (Head-to-Head)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(summary.headToHead) { h2h ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = listOf(h2h.homeName, h2h.awayName).filter { it.isNotBlank() }.joinToString(" vs "),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = listOf(h2h.dateLabel, h2h.competition).filter { it.isNotBlank() }.joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Emerald600.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = h2h.scoreLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.ExtraBold,
                                color = Emerald600,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
