package com.example.ui.screens.football

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.FootballPlayerDetail
import com.example.data.model.FootballTeamRoster
import com.example.data.model.PlayerAchievementItem
import com.example.data.model.PlayerStatBox
import com.example.data.model.SquadPlayerItem
import com.example.data.model.TeamScheduleItem
import com.example.data.model.UiState
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FootballPlayerDetailSheet(
    state: UiState<FootballPlayerDetail>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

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
            when (state) {
                is UiState.Idle, is UiState.Loading -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Emerald600)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("খেলোয়াড়ের ছবি ও সম্পূর্ণ পরিসংখ্যান লোড হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FootballPalette.heroBrush)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "খেলোয়াড়ের প্রোফাইল",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                            }
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.SportsSoccer,
                                contentDescription = null,
                                tint = Emerald600,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(state.message, textAlign = TextAlign.Center)
                        }
                    }
                }
                is UiState.Success -> {
                    val player = state.data
                    // Player Hero Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FootballPalette.heroBrush)
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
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
                                    if (player.teamLogoUrl.isNotBlank()) {
                                        TeamCrestBadge(player.teamName, player.teamLogoUrl, sizeDp = 28)
                                    }
                                    Text(
                                        text = player.teamName.ifBlank { "প্রোফাইল" },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Gold500,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("player_detail_close")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                PlayerPhotoAvatar(
                                    name = player.fullName,
                                    photoUrl = player.headshotUrl,
                                    fallbackPhotoUrl = player.fallbackHeadshotUrl,
                                    sizeDp = 78,
                                    jersey = player.jersey,
                                    borderColor = Gold500
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player.fullName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    FlowRow(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (player.rating.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = footballRatingColor(player.rating),
                                                modifier = Modifier.testTag("player_detail_rating_pill")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "${player.ratingLabel.ifBlank { "রেটিং" }} ${player.rating}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color.White.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = "রেটিং তথ্য পর্যাপ্ত নয়",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.85f),
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        if (player.position.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = Emerald600
                                            ) {
                                                Text(
                                                    text = player.position,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        if (player.citizenship.isNotBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                if (player.flagUrl.isNotBlank()) {
                                                    val flagReq = remember(player.flagUrl) {
                                                        ImageRequest.Builder(context)
                                                            .data(player.flagUrl)
                                                            .setHeader(
                                                                "User-Agent",
                                                                com.example.data.repository.FootballRepository.userAgentForUrl(player.flagUrl)
                                                            )
                                                            .crossfade(true)
                                                            .build()
                                                    }
                                                    AsyncImage(
                                                        model = flagReq,
                                                        contentDescription = player.citizenship,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Text(
                                                    text = player.citizenship,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.92f),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (player.careerSummary.isNotBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(
                                            text = "ক্যারিয়ার পরিচিতি",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Emerald600
                                        )
                                        Text(
                                            text = player.careerSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (player.matchStats.isNotEmpty()) {
                            item {
                                Text(
                                    text = "এই ম্যাচের পারফরম্যান্স",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald600
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                StatBoxTwoColumnGrid(items = player.matchStats, accentColor = Emerald600)
                            }
                        }

                        if (player.seasonStats.isNotEmpty()) {
                            item {
                                Text(
                                    text = "${player.seasonLabel.ifBlank { "মৌসুম" }} পরিসংখ্যান",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Gold500
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                StatBoxTwoColumnGrid(items = player.seasonStats, accentColor = Gold500)
                            }
                        } else if (player.matchStats.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "এই খেলোয়াড়ের বিস্তারিত ম্যাচ ও মৌসুম পরিসংখ্যান সার্ভার থেকে হালনাগাদ হচ্ছে।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (player.achievements.isNotEmpty()) {
                            item {
                                Text(
                                    text = "অর্জন, শিরোপা ও অ্যাওয়ার্ড (${player.achievements.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Gold500,
                                    modifier = Modifier.testTag("player_achievements_header")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    player.achievements.forEach { ach ->
                                        PlayerAchievementRowCard(ach)
                                    }
                                }
                            }
                        }

                        if (player.bioItems.isNotEmpty()) {
                            item {
                                Text(
                                    text = "ব্যক্তিগত তথ্য ও বায়ো",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                StatBoxTwoColumnGrid(
                                    items = player.bioItems,
                                    accentColor = MaterialTheme.colorScheme.primary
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
private fun StatBoxTwoColumnGrid(
    items: List<PlayerStatBox>,
    accentColor: Color
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items.chunked(2).forEach { pair ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                pair.forEach { box ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = box.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = box.value,
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PlayerAchievementRowCard(item: PlayerAchievementItem) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Gold500.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = Gold500.copy(alpha = 0.16f)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Gold500,
                    modifier = Modifier.padding(7.dp).size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold500,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                if (item.detail.isNotBlank()) {
                    Text(
                        text = item.detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FootballTeamSquadSheet(
    state: UiState<FootballTeamRoster>,
    onPlayerClick: (SquadPlayerItem, FootballTeamRoster) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            when (state) {
                is UiState.Idle, is UiState.Loading -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().weight(1f)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Emerald600)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("টিমের সম্পূর্ণ স্কোয়াড ও খেলোয়াড়দের ছবি লোড হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FootballPalette.heroBrush)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "টিম ও স্কোয়াড",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("team_squad_error_close")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                            }
                        }
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().weight(1f).padding(24.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = Emerald600,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(state.message, textAlign = TextAlign.Center)
                        }
                    }
                }
                is UiState.Success -> {
                    val roster = state.data
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FootballPalette.heroBrush)
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    TeamCrestBadge(roster.teamName, roster.logoUrl, sizeDp = 50)
                                    Column {
                                        Text(
                                            text = roster.teamName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = buildString {
                                                append(if (roster.isNationalTeam) "ন্যাশনাল টিম • " else "")
                                                append(roster.leagueName)
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Gold500,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("team_squad_close")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                                }
                            }

                            val metaBits = listOf(roster.standingSummary, roster.recordSummary, roster.venueName)
                                .filter { it.isNotBlank() }
                            if (metaBits.isNotEmpty() || roster.nextMatchLabel.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                if (metaBits.isNotEmpty()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Gold500, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = metaBits.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                                if (roster.nextMatchLabel.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = Emerald600, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "পরবর্তী ম্যাচ: ${roster.nextMatchLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (roster.players.isEmpty() && roster.scheduleMatches.isEmpty()) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().weight(1f).padding(24.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Public, contentDescription = null, tint = Emerald600, modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "এই টিমের স্কোয়াড তালিকা এখনো প্রকাশিত হয়নি। ম্যাচ চলাকালীন লাইনআপে খেলোয়াড়দের তালিকা পাওয়া যাবে।",
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        val grouped = roster.players.groupBy { it.positionGroup }
                        val order = listOf("গোলকিপার (GK)", "ডিফেন্ডার (DEF)", "মিডফিল্ডার (MID)", "ফরোয়ার্ড (FWD)", "অন্যান্য")
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .navigationBarsPadding(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (roster.scheduleMatches.isNotEmpty()) {
                                item(key = "team_schedule_header") {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            tint = Emerald600,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "আসন্ন ও সাম্প্রতিক ম্যাচ সূচি (কবে খেলা)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Emerald600
                                        )
                                    }
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("team_schedule_row")
                                    ) {
                                        items(roster.scheduleMatches, key = { it.matchId }) { sched ->
                                            TeamScheduleMiniCard(sched)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                            order.forEach { groupName ->
                                val list = grouped[groupName].orEmpty()
                                if (list.isNotEmpty()) {
                                    item(key = "grp_$groupName") {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Emerald600.copy(alpha = 0.1f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp)
                                        ) {
                                            Text(
                                                text = "$groupName (${list.size})",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Emerald600,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    items(list, key = { "${groupName}_${it.athleteId}_${it.fullName}" }) { sqPlayer ->
                                        SquadPlayerCardRow(
                                            player = sqPlayer,
                                            onClick = { onPlayerClick(sqPlayer, roster) }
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
}

@Composable
private fun SquadPlayerCardRow(
    player: SquadPlayerItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("squad_player_${player.athleteId.ifBlank { player.fullName }}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            PlayerPhotoAvatar(
                name = player.fullName,
                photoUrl = player.headshotUrl,
                fallbackPhotoUrl = player.fallbackHeadshotUrl,
                sizeDp = 44,
                jersey = player.jersey
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = player.fullName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (player.flagUrl.isNotBlank()) {
                        val flagReq = remember(player.flagUrl) {
                            ImageRequest.Builder(context)
                                .data(player.flagUrl)
                                .setHeader(
                                    "User-Agent",
                                    com.example.data.repository.FootballRepository.userAgentForUrl(player.flagUrl)
                                )
                                .crossfade(true)
                                .build()
                        }
                        AsyncImage(
                            model = flagReq,
                            contentDescription = player.nationality,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                val bioLine = listOfNotNull(
                    player.positionAbbr.takeIf { it.isNotBlank() },
                    player.age.takeIf { it.isNotBlank() }?.let { "বয়স $it" },
                    player.height.takeIf { it.isNotBlank() },
                    player.nationality.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                if (bioLine.isNotBlank()) {
                    Text(
                        text = bioLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (player.statsSummary.isNotBlank()) {
                    Text(
                        text = player.statsSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald600,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (player.rating.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = footballRatingColor(player.rating)
                ) {
                    Text(
                        text = player.rating,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "খেলোয়াড়ের বিস্তারিত",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun TeamScheduleMiniCard(item: TeamScheduleItem) {
    val isUpcoming = !item.isCompleted
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUpcoming) Emerald600.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        ),
        modifier = Modifier.width(196.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isUpcoming) Emerald600.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (isUpcoming) "আসন্ন" else "সমাপ্ত",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isUpcoming) Emerald600 else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                val badgeRight = item.scoreLabel.ifBlank { item.statusDetail }
                if (badgeRight.isNotBlank() && item.isCompleted) {
                    Text(
                        text = badgeRight,
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Text(
                text = item.shortName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val dateDisplay = item.dateTimeLabel.ifBlank { item.statusDetail }
            if (dateDisplay.isNotBlank()) {
                Text(
                    text = dateDisplay,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = Emerald600,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (item.leagueName.isNotBlank()) {
                Text(
                    text = item.leagueName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

