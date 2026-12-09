package com.example.ui.screens.football

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.core.AppSecurityGuard
import com.example.data.model.ArenaBottomNavTab
import com.example.data.model.ArenaCategoryFilter
import com.example.data.model.ArenaStatusFilter
import com.example.data.model.LiveBroadcastChannel
import com.example.data.model.LiveHighlightItem
import com.example.data.model.LiveSportEventItem
import com.example.data.model.LiveSportsChannelsConfig
import com.example.data.model.MatchState
import com.example.data.model.UiState
import com.example.data.repository.FootballRepository
import com.example.ui.theme.Emerald600

object ArenaDarkColors {
    val Background = Color(0xFF0E131F)
    val CardSurface = Color(0xFF161D2F)
    val CardElevated = Color(0xFF1D263C)
    val CardBorder = Color(0xFF2B3856)
    val CyanGlow = Color(0xFF00D4FF)
    val LiveRed = Color(0xFFFF2E4D)
    val GoldAccent = Color(0xFFFFC845)
    val TextPrimary = Color(0xFFF3F6FC)
    val TextSecondary = Color(0xFF9AA7C2)
    val BottomBarBg = Color(0xFF121826)
}

@Composable
fun ArenaMarqueeAndNoticeBanner(
    noticeText: String,
    liveMatchCount: Int,
    tvChannelCount: Int,
    onOpenTvMode: () -> Unit
) {
    var showNoticeBox by rememberSaveable { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimatedVisibility(visible = showNoticeBox) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ArenaDarkColors.CardSurface,
                border = BorderStroke(1.dp, ArenaDarkColors.CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "🌐 Solución Live Sports • One App Streaming",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = ArenaDarkColors.CyanGlow
                        )
                        Text(
                            text = noticeText.ifBlank {
                                "লাইভ ক্রিকেট, ফুটবল, F1, UFC ও ফ্রি-টু-এয়ার স্পোর্টস টিভি চ্যানেল উপভোগ করুন।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ArenaDarkColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "▶ $tvChannelCount টি লাইভ টিভি ও পোর্টাল সক্রিয় • TV Mode খুলুন",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaDarkColors.CyanGlow,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(onClick = onOpenTvMode)
                        )
                    }
                    IconButton(
                        onClick = { showNoticeBox = false },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = ArenaDarkColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Sportzfy-style rounded pill marquee ticker
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = ArenaDarkColors.CardElevated,
            border = BorderStroke(1.dp, ArenaDarkColors.CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            Text(
                text = "🔴 LIVE NOW: $liveMatchCount টি ম্যাচ চলমান • 📺 TV Mode-এ $tvChannelCount টি স্পোর্টস চ্যানেল (HLS .m3u8 ও অফিসিয়াল ব্রডকাস্ট) দেখতে ট্যাপ করুন   •   ",
                style = MaterialTheme.typography.labelMedium,
                color = ArenaDarkColors.TextPrimary,
                maxLines = 1,
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .basicMarquee()
                    .clickable(onClick = onOpenTvMode)
            )
        }
    }
}

@Composable
fun ArenaCategoryCircleStrip(
    selectedCategory: ArenaCategoryFilter,
    counts: Map<ArenaCategoryFilter, Int>,
    onSelectCategory: (ArenaCategoryFilter) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(ArenaCategoryFilter.entries, key = { it.name }) { category ->
            val selected = selectedCategory == category
            val count = counts[category] ?: 0
            val icon = when (category) {
                ArenaCategoryFilter.ALL -> Icons.Default.AllInclusive
                ArenaCategoryFilter.CRICKET -> Icons.Default.SportsCricket
                ArenaCategoryFilter.FOOTBALL -> Icons.Default.SportsSoccer
                ArenaCategoryFilter.MOTORSPORT -> Icons.Default.DirectionsCar
                ArenaCategoryFilter.COMBAT -> Icons.Default.SportsMma
                ArenaCategoryFilter.OTHER -> Icons.Default.SportsTennis
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clickable { onSelectCategory(category) }
                    .testTag("sports_circle_${category.name}")
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Surface(
                        shape = CircleShape,
                        color = if (selected) ArenaDarkColors.CardElevated else ArenaDarkColors.CardSurface,
                        border = BorderStroke(
                            width = if (selected) 2.2.dp else 1.2.dp,
                            color = if (selected) ArenaDarkColors.CyanGlow else ArenaDarkColors.CardBorder
                        ),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = icon,
                                contentDescription = category.label,
                                tint = if (selected) ArenaDarkColors.CyanGlow else ArenaDarkColors.TextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    if (count > 0) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = 2.dp, y = (-2).dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(ArenaDarkColors.LiveRed)
                        ) {
                            Text(
                                text = if (count > 99) "99+" else "$count",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) ArenaDarkColors.CyanGlow else ArenaDarkColors.TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ArenaStatusPillRow(
    selectedStatus: ArenaStatusFilter,
    recentCount: Int,
    liveCount: Int,
    upcomingCount: Int,
    totalCount: Int,
    onSelectStatus: (ArenaStatusFilter) -> Unit
) {
    val entries = listOf(
        Triple(ArenaStatusFilter.RECENT, "Recent ($recentCount)", recentCount),
        Triple(ArenaStatusFilter.LIVE, "Live ($liveCount)", liveCount),
        Triple(ArenaStatusFilter.UPCOMING, "Upcoming ($upcomingCount)", upcomingCount),
        Triple(ArenaStatusFilter.ALL, "All ($totalCount)", totalCount)
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(entries, key = { it.first.name }) { (filter, label, _) ->
            val selected = selectedStatus == filter
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) ArenaDarkColors.CardElevated else ArenaDarkColors.CardSurface,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) ArenaDarkColors.TextPrimary else ArenaDarkColors.CardBorder
                ),
                modifier = Modifier
                    .clickable { onSelectStatus(filter) }
                    .testTag("arena_status_${filter.name}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = ArenaDarkColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) ArenaDarkColors.TextPrimary else ArenaDarkColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun ArenaSportEventCard(
    event: LiveSportEventItem,
    onCardClick: () -> Unit,
    onWatchClick: () -> Unit
) {
    val isLive = event.matchState == MatchState.LIVE
    val sportBadgeText = when (event.sportCode) {
        "cricket" -> "Cricket"
        "football" -> "Football"
        "racing" -> "Motorsport"
        "mma" -> "UFC / Combat"
        "basketball" -> "NBA"
        else -> "Tennis"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ArenaDarkColors.CardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isLive) ArenaDarkColors.CyanGlow.copy(alpha = 0.55f) else ArenaDarkColors.CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag("arena_event_card_${event.sportCode}_${event.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Top bar: Icon + "Sport || Series" + Timer + LIVE pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val catIcon = when (event.sportCode) {
                        "cricket" -> Icons.Default.SportsCricket
                        "football" -> Icons.Default.SportsSoccer
                        "racing" -> Icons.Default.DirectionsCar
                        "mma" -> Icons.Default.SportsMma
                        else -> Icons.Default.SportsTennis
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(ArenaDarkColors.CyanGlow.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = catIcon,
                            contentDescription = null,
                            tint = ArenaDarkColors.CyanGlow,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = "$sportBadgeText || ${event.seriesName}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ArenaDarkColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val clockText = when {
                        isLive && event.kickoffLabel.isNotBlank() -> event.kickoffLabel
                        event.statusDetail.isNotBlank() -> event.statusDetail
                        else -> event.kickoffLabel
                    }
                    if (clockText.isNotBlank()) {
                        Text(
                            text = clockText,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = ArenaDarkColors.CyanGlow,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    if (isLive) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ArenaDarkColors.LiveRed
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Center Arena Row: Home Crest | Home Name | VS / Score | Away Name | Away Crest
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    TeamCrestBadge(
                        teamName = event.homeShort.ifBlank { event.homeName },
                        logoUrl = event.homeLogoUrl,
                        sizeDp = 42
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.homeName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ArenaDarkColors.TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (event.homeScore.isNotBlank() && event.homeScore != "-") {
                            Text(
                                text = event.homeScore,
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaDarkColors.CyanGlow,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (event.matchState != MatchState.UPCOMING &&
                            event.sportCode == "football" &&
                            event.homeScore.isNotBlank() &&
                            event.awayScore.isNotBlank()
                        ) {
                            "${event.homeScore} : ${event.awayScore}"
                        } else {
                            "VS"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLive) ArenaDarkColors.CyanGlow else ArenaDarkColors.TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = event.awayName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ArenaDarkColors.TextPrimary,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (event.awayScore.isNotBlank() && event.awayScore != "-") {
                            Text(
                                text = event.awayScore,
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaDarkColors.CyanGlow,
                                maxLines = 1
                            )
                        }
                    }
                    TeamCrestBadge(
                        teamName = event.awayShort.ifBlank { event.awayName },
                        logoUrl = event.awayLogoUrl,
                        sizeDp = 42
                    )
                }
            }

            // Bottom info + 1-tap Watch Stream pill
            val summaryNote = event.situationNote.ifBlank { event.venue }
            if (summaryNote.isNotBlank() || event.broadcastLabel.isNotBlank() || isLive) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = listOf(summaryNote, event.broadcastLabel)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                            .ifBlank { "অফিসিয়াল ব্রডকাস্ট ও লাইভ স্ট্রিম" },
                        style = MaterialTheme.typography.labelSmall,
                        color = ArenaDarkColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ArenaDarkColors.CyanGlow.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ArenaDarkColors.CyanGlow.copy(alpha = 0.45f)),
                        modifier = Modifier.clickable(onClick = onWatchClick)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = null,
                                tint = ArenaDarkColors.CyanGlow,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Watch",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaDarkColors.CyanGlow
                            )
                        }
                    }
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchWatchPickerSheet(
    event: LiveSportEventItem,
    channels: List<LiveBroadcastChannel>,
    onPlayStream: (LiveBroadcastChannel) -> Unit,
    onOpenFootballDetail: ((com.example.data.model.FootballMatch) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val matchingStreams = remember(event, channels) {
        val sportKey = event.sportCode.lowercase()
        val playable = channels.filter { it.hlsStreamUrl.isNotBlank() }
        val portals = channels.filter { it.hlsStreamUrl.isBlank() && it.officialPortalUrl.isNotBlank() }
        val preferredPlayable = playable.sortedByDescending { ch ->
            when {
                sportKey == "cricket" && ch.sportType.contains("cricket", ignoreCase = true) -> 2
                sportKey == "football" && ch.sportType.contains("football", ignoreCase = true) -> 2
                ch.sourceKind == "hls" -> 3 // Admin curated links first
                else -> 1
            }
        }.take(10)
        preferredPlayable to portals
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ArenaDarkColors.CardSurface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp)
                .align(Alignment.CenterHorizontally)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("match_watch_picker_sheet")
        ) {
            Text(
                text = "${event.homeName} vs ${event.awayName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = ArenaDarkColors.TextPrimary
            )
            Text(
                text = listOf(event.seriesName, event.statusDetail, event.broadcastLabel)
                    .filter { it.isNotBlank() }
                    .joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = ArenaDarkColors.CyanGlow
            )

            event.rawFootballMatch?.let { fbMatch ->
                if (onOpenFootballDetail != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenFootballDetail(fbMatch)
                        },
                        border = BorderStroke(1.dp, ArenaDarkColors.CyanGlow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ArenaDarkColors.CyanGlow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ম্যাচ লাইনআপ, পরিসংখ্যান ও টাইমলাইন দেখুন", color = ArenaDarkColors.TextPrimary)
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                if (matchingStreams.first.isNotEmpty()) {
                    item {
                        Text(
                            text = "📺 ইন-অ্যাপ লাইভ টিভি স্ট্রিম (HLS .m3u8)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ArenaDarkColors.CyanGlow
                        )
                    }
                    items(matchingStreams.first, key = { "pick_hls_${it.id}_${it.title}" }) { ch ->
                        ArenaChannelRowCard(
                            channel = ch,
                            onClick = {
                                onDismiss()
                                onPlayStream(ch)
                            }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "🌐 অফিসিয়াল ব্রডকাস্ট পোর্টাল",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ArenaDarkColors.TextPrimary
                    )
                }
                items(matchingStreams.second, key = { "pick_portal_${it.id}" }) { ch ->
                    ArenaChannelRowCard(
                        channel = ch,
                        onClick = {
                            openOfficialSportPortalUrl(context, ch.officialPortalUrl)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ArenaTvModeSection(
    channelsConfig: LiveSportsChannelsConfig,
    publicTvState: UiState<List<LiveBroadcastChannel>>,
    onPlayStream: (LiveBroadcastChannel) -> Unit,
    onRefreshPublicTv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var channelSearch by rememberSaveable { mutableStateOf("") }
    var channelFilter by rememberSaveable { mutableStateOf("ALL") }
    var customStreamUrl by rememberSaveable { mutableStateOf("") }
    var customUrlError by remember { mutableStateOf<String?>(null) }

    val filteredChannels = remember(channelsConfig.channels, channelSearch, channelFilter) {
        val q = channelSearch.trim().lowercase()
        channelsConfig.channels.filter { ch ->
            val typeOk = when (channelFilter) {
                "IN_APP" -> ch.hlsStreamUrl.isNotBlank()
                "OFFICIAL" -> ch.hlsStreamUrl.isBlank() && ch.officialPortalUrl.isNotBlank()
                "CRICKET_FB" -> ch.sportType.contains("cricket", true) || ch.sportType.contains("football", true)
                else -> true
            }
            val qOk = q.isEmpty() ||
                q in ch.title.lowercase() ||
                q in ch.sportType.lowercase() ||
                q in ch.subtitle.lowercase()
            typeOk && qOk
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("live_channels_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ArenaDarkColors.CardSurface,
                border = BorderStroke(1.dp, ArenaDarkColors.CyanGlow.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.LiveTv, contentDescription = null, tint = ArenaDarkColors.CyanGlow)
                            Text(
                                text = "TV Mode • Live Stream Player",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaDarkColors.TextPrimary
                            )
                        }
                        IconButton(onClick = onRefreshPublicTv, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Refresh, contentDescription = "চ্যানেল রিফ্রেশ", tint = ArenaDarkColors.CyanGlow)
                        }
                    }

                    OutlinedTextField(
                        value = customStreamUrl,
                        onValueChange = {
                            customStreamUrl = it
                            customUrlError = null
                        },
                        label = { Text("নিজের বা এডমিন প্রদত্ত স্ট্রিম লিংক (https://...m3u8)") },
                        placeholder = { Text("https://example.com/live/stream.m3u8") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArenaDarkColors.CyanGlow,
                            unfocusedBorderColor = ArenaDarkColors.CardBorder,
                            focusedTextColor = ArenaDarkColors.TextPrimary,
                            unfocusedTextColor = ArenaDarkColors.TextPrimary,
                            focusedLabelColor = ArenaDarkColors.CyanGlow,
                            unfocusedLabelColor = ArenaDarkColors.TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_hls_url_input")
                    )

                    if (customUrlError != null) {
                        Text(
                            text = customUrlError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ArenaDarkColors.LiveRed
                        )
                    }

                    Button(
                        onClick = {
                            val safe = AppSecurityGuard.sanitizeHttpsUrl(customStreamUrl.trim())
                            if (safe == null) {
                                customUrlError = "সঠিক https:// স্ট্রিম URL দিন (.m3u8 বা .mp4)।"
                            } else {
                                onPlayStream(
                                    LiveBroadcastChannel(
                                        id = "custom_stream",
                                        title = "কাস্টম লাইভ টিভি স্ট্রিম",
                                        subtitle = safe,
                                        sportType = "TV Mode HD",
                                        hlsStreamUrl = safe,
                                        badge = "PLAYER",
                                        sourceKind = "hls"
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("custom_hls_play_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ইন-অ্যাপ লাইভ প্লেয়ারে চালান")
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = channelSearch,
                onValueChange = { channelSearch = it },
                placeholder = { Text("টিভি চ্যানেল খুঁজুন (যেমন: T Sports, FIFA, Red Bull)...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ArenaDarkColors.CyanGlow) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArenaDarkColors.CyanGlow,
                    unfocusedBorderColor = ArenaDarkColors.CardBorder,
                    focusedTextColor = ArenaDarkColors.TextPrimary,
                    unfocusedTextColor = ArenaDarkColors.TextPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filterItems = listOf(
                    "ALL" to "All (${channelsConfig.channels.size})",
                    "IN_APP" to "Play In-App",
                    "OFFICIAL" to "Official Portals",
                    "CRICKET_FB" to "Cricket & Football"
                )
                items(filterItems, key = { it.first }) { (key, title) ->
                    FilterChip(
                        selected = channelFilter == key,
                        onClick = { channelFilter = key },
                        label = { Text(title) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ArenaDarkColors.CardSurface,
                            labelColor = ArenaDarkColors.TextSecondary,
                            selectedContainerColor = ArenaDarkColors.CyanGlow.copy(alpha = 0.2f),
                            selectedLabelColor = ArenaDarkColors.CyanGlow
                        )
                    )
                }
            }
        }

        if (publicTvState is UiState.Loading && channelsConfig.channels.size <= 6) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(color = ArenaDarkColors.CyanGlow, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("ফ্রি পাবলিক স্পোর্টস টিভি চ্যানেল API থেকে লোড হচ্ছে...", color = ArenaDarkColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        items(filteredChannels, key = { "tv_${it.id}_${it.title}" }) { ch ->
            ArenaChannelRowCard(
                channel = ch,
                onClick = {
                    if (ch.hlsStreamUrl.isNotBlank()) {
                        onPlayStream(ch)
                    } else if (ch.officialPortalUrl.isNotBlank()) {
                        openOfficialSportPortalUrl(context, ch.officialPortalUrl)
                    }
                }
            )
        }
    }
}

@Composable
private fun ArenaChannelRowCard(
    channel: LiveBroadcastChannel,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val isInApp = channel.hlsStreamUrl.isNotBlank()
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = ArenaDarkColors.CardElevated,
        border = BorderStroke(
            1.dp,
            if (isInApp) ArenaDarkColors.CyanGlow.copy(alpha = 0.38f) else ArenaDarkColors.CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = ArenaDarkColors.CardSurface,
                border = BorderStroke(1.dp, ArenaDarkColors.CardBorder),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    if (channel.logoUrl.isNotBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(channel.logoUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = channel.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(6.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isInApp) Icons.Default.PlayArrow else Icons.Default.Tv,
                            contentDescription = null,
                            tint = if (isInApp) ArenaDarkColors.CyanGlow else ArenaDarkColors.GoldAccent
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = channel.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ArenaDarkColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isInApp) ArenaDarkColors.LiveRed.copy(alpha = 0.2f) else ArenaDarkColors.CyanGlow.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = channel.badge.ifBlank { "LIVE" },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isInApp) ArenaDarkColors.LiveRed else ArenaDarkColors.CyanGlow,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (channel.subtitle.isNotBlank()) {
                    Text(
                        text = channel.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = ArenaDarkColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = if (isInApp) Icons.Default.PlayArrow else Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = if (isInApp) "Play Live Stream" else "Open Portal",
                tint = ArenaDarkColors.CyanGlow
            )
        }
    }
}

@Composable
fun ArenaHighlightsSection(
    highlightsState: UiState<List<LiveHighlightItem>>,
    onPlayStream: (LiveBroadcastChannel) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    when (highlightsState) {
        is UiState.Idle, is UiState.Loading -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ArenaDarkColors.CyanGlow)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("ম্যাচ হাইলাইটস ও ভিডিও লোড হচ্ছে...", color = ArenaDarkColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        is UiState.Error -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(highlightsState.message, color = ArenaDarkColors.TextPrimary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Emerald600)) {
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }
        is UiState.Success -> {
            val list = highlightsState.data
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .testTag("arena_highlights_list"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list, key = { "hl_${it.id}_${it.headline.hashCode()}" }) { item ->
                    val hasVideo = item.videoStreamUrl.isNotBlank()
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ArenaDarkColors.CardSurface,
                        border = BorderStroke(1.dp, ArenaDarkColors.CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (hasVideo) {
                                    onPlayStream(
                                        LiveBroadcastChannel(
                                            id = item.id,
                                            title = item.headline,
                                            subtitle = item.summary,
                                            sportType = item.sportLabel,
                                            hlsStreamUrl = item.videoStreamUrl,
                                            officialPortalUrl = item.webArticleUrl,
                                            badge = "HIGHLIGHT",
                                            sourceKind = "hls"
                                        )
                                    )
                                } else if (item.webArticleUrl.isNotBlank()) {
                                    openOfficialSportPortalUrl(context, item.webArticleUrl)
                                }
                            }
                    ) {
                        Column {
                            if (item.thumbnailUrl.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(item.thumbnailUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = item.headline,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                                )
                                            )
                                    )
                                    if (hasVideo) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .size(52.dp)
                                                .clip(CircleShape)
                                                .background(ArenaDarkColors.LiveRed.copy(alpha = 0.9f))
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "Play Highlight", tint = Color.White, modifier = Modifier.size(30.dp))
                                        }
                                    }
                                    if (item.durationLabel.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.Black.copy(alpha = 0.78f),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = item.durationLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = item.sportLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ArenaDarkColors.CyanGlow
                                    )
                                    if (item.publishedLabel.isNotBlank()) {
                                        Text(
                                            text = item.publishedLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArenaDarkColors.TextSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = item.headline,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ArenaDarkColors.TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.summary.isNotBlank()) {
                                    Text(
                                        text = item.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArenaDarkColors.TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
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

@Composable
fun ArenaSportsBottomBar(
    selectedTab: ArenaBottomNavTab,
    onSelectTab: (ArenaBottomNavTab) -> Unit
) {
    HorizontalDivider(color = ArenaDarkColors.CardBorder)
    NavigationBar(
        containerColor = ArenaDarkColors.BottomBarBg,
        contentColor = ArenaDarkColors.CyanGlow,
        modifier = Modifier.navigationBarsPadding()
    ) {
        ArenaBottomNavTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val icon = when (tab) {
                ArenaBottomNavTab.HOME -> Icons.Default.Home
                ArenaBottomNavTab.TV_MODE -> Icons.Default.LiveTv
                ArenaBottomNavTab.CATEGORIES -> Icons.Default.GridView
                ArenaBottomNavTab.HIGHLIGHTS -> Icons.Default.PlayCircle
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(icon, contentDescription = tab.labelEn) },
                label = {
                    Text(
                        text = tab.labelEn,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ArenaDarkColors.CyanGlow,
                    selectedTextColor = ArenaDarkColors.CyanGlow,
                    unselectedIconColor = ArenaDarkColors.TextSecondary,
                    unselectedTextColor = ArenaDarkColors.TextSecondary,
                    indicatorColor = ArenaDarkColors.CyanGlow.copy(alpha = 0.16f)
                ),
                modifier = Modifier.testTag("sports_nav_${tab.name}")
            )
        }
    }
}
