package com.example.ui.screens.football

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.core.AppSecurityGuard
import com.example.data.model.FootballLeague
import com.example.data.model.FootballNewsItem
import com.example.data.model.FootballStandingRow
import com.example.data.model.FootballTeamDirectoryItem
import com.example.data.model.UiState
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500

@Composable
fun FootballStandingsTab(
    leagues: List<FootballLeague>,
    selectedLeagueSlug: String,
    standingsTitle: String,
    standingsState: UiState<List<FootballStandingRow>>,
    onSelectLeague: (String) -> Unit,
    onTeamClick: (FootballStandingRow) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val standingLeagues = leagues.filter { it.supportsStandings }

    Column(modifier = modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(standingLeagues, key = { it.slug }) { league ->
                FilterChip(
                    selected = selectedLeagueSlug == league.slug,
                    onClick = { onSelectLeague(league.slug) },
                    label = { Text("${league.badgeEmoji} ${league.shortName}") },
                    modifier = Modifier.testTag("standings_league_chip_${league.slug}")
                )
            }
        }

        when (standingsState) {
            is UiState.Idle, is UiState.Loading -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(color = Emerald600)
                }
            }
            is UiState.Error -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(standingsState.message, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = onRetry) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার চেষ্টা করুন")
                        }
                    }
                }
            }
            is UiState.Success -> {
                val rows = standingsState.data
                if (rows.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(24.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Gold500, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "এই লিগের পয়েন্ট টেবিল বর্তমানে পাওয়া যায়নি।",
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isCompactWidth = maxWidth < 370.dp
                        val cellWidth: Dp = if (isCompactWidth) 24.dp else 28.dp
                        val ptsWidth: Dp = if (isCompactWidth) 30.dp else 34.dp
                        val showFullWdl = maxWidth >= 340.dp

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            item {
                                Text(
                                    text = "$standingsTitle • টিমে ট্যাপ করে স্কোয়াড দেখুন",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = FootballPalette.PitchDeep,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text("#", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
                                        Text("দল / ক্লাব", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        TableHeaderCell("MP", cellWidth)
                                        if (showFullWdl) {
                                            TableHeaderCell("W", cellWidth)
                                            TableHeaderCell("D", cellWidth)
                                            TableHeaderCell("L", cellWidth)
                                        }
                                        TableHeaderCell("GD", cellWidth)
                                        TableHeaderCell("PTS", ptsWidth, highlight = true)
                                    }
                                }
                            }

                            items(rows, key = { "${it.rank}_${it.teamId}_${it.teamName}" }) { row ->
                                val zoneColor = when {
                                    row.rank <= 4 -> Emerald600
                                    row.rank in 5..6 -> Gold500
                                    row.rank >= rows.size - 2 && rows.size >= 10 -> CrimsonError
                                    else -> Color.Transparent
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = row.teamId.isNotBlank()) { onTeamClick(row) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height(22.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(zoneColor)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${row.rank}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.width(20.dp)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            TeamCrestBadge(
                                                teamName = row.teamShortName.ifBlank { row.teamName },
                                                logoUrl = row.teamLogoUrl,
                                                sizeDp = 24
                                            )
                                            Text(
                                                text = row.teamShortName.ifBlank { row.teamName },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        TableNumCell("${row.played}", cellWidth)
                                        if (showFullWdl) {
                                            TableNumCell("${row.won}", cellWidth)
                                            TableNumCell("${row.drawn}", cellWidth)
                                            TableNumCell("${row.lost}", cellWidth)
                                        }
                                        TableNumCell(if (row.goalDifference > 0) "+${row.goalDifference}" else "${row.goalDifference}", cellWidth)
                                        Text(
                                            text = "${row.points}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Emerald600,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.width(ptsWidth)
                                        )
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    ZoneLegendDot("শীর্ষ ৪ / কোয়ালিফাইড", Emerald600)
                                    ZoneLegendDot("পরবর্তী রাউন্ড", Gold500)
                                    ZoneLegendDot("রেলিগেশন জোন", CrimsonError)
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
private fun TableHeaderCell(label: String, width: Dp, highlight: Boolean = false) {
    Text(
        text = label,
        color = if (highlight) Gold500 else Color.White.copy(alpha = 0.9f),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(width)
    )
}

@Composable
private fun TableNumCell(value: String, width: Dp) {
    Text(
        text = value,
        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(width)
    )
}

@Composable
private fun ZoneLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun FootballTeamsDirectoryTab(
    nationalMode: Boolean,
    clubLeagues: List<FootballLeague>,
    selectedClubSlug: String,
    teamsState: UiState<List<FootballTeamDirectoryItem>>,
    onModeChange: (Boolean) -> Unit,
    onSelectClubLeague: (String) -> Unit,
    onTeamClick: (FootballTeamDirectoryItem) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var teamSearch by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            FilterChip(
                selected = nationalMode,
                onClick = { onModeChange(true) },
                leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text("ন্যাশনাল টিম (দেশ)") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Emerald600.copy(alpha = 0.16f),
                    selectedLabelColor = Emerald600,
                    selectedLeadingIconColor = Emerald600
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("teams_mode_national")
            )
            FilterChip(
                selected = !nationalMode,
                onClick = { onModeChange(false) },
                leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text("ক্লাব টিম") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Emerald600.copy(alpha = 0.16f),
                    selectedLabelColor = Emerald600,
                    selectedLeadingIconColor = Emerald600
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("teams_mode_clubs")
            )
        }

        if (!nationalMode) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(clubLeagues, key = { it.slug }) { league ->
                    FilterChip(
                        selected = selectedClubSlug == league.slug,
                        onClick = { onSelectClubLeague(league.slug) },
                        label = { Text("${league.badgeEmoji} ${league.shortName}") }
                    )
                }
            }
        }

        OutlinedTextField(
            value = teamSearch,
            onValueChange = { teamSearch = it },
            placeholder = {
                Text(
                    if (nationalMode) "দেশের নাম লিখুন (যেমন: Argentina, Brazil, Bangladesh)..."
                    else "ক্লাবের নাম লিখুন (যেমন: Barcelona, Arsenal)..."
                )
            },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (teamSearch.isNotBlank()) {
                    IconButton(onClick = { teamSearch = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "মুছুন")
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("teams_search_input")
        )

        when (teamsState) {
            is UiState.Idle, is UiState.Loading -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Emerald600)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (nationalMode) "বিশ্বের সব ন্যাশনাল টিম লোড হচ্ছে..." else "ক্লাব তালিকা লোড হচ্ছে...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            is UiState.Error -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(teamsState.message, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Emerald600)) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার চেষ্টা করুন")
                        }
                    }
                }
            }
            is UiState.Success -> {
                val filtered = remember(teamsState.data, teamSearch) {
                    val q = teamSearch.trim().lowercase()
                    if (q.isEmpty()) teamsState.data else teamsState.data.filter {
                        q in it.name.lowercase() || q in it.shortName.lowercase() || q in it.leagueName.lowercase()
                    }
                }
                if (filtered.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Public, contentDescription = null, tint = Emerald600, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("কোনো টিম খুঁজে পাওয়া যায়নি।", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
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
                        items(filtered, key = { "${it.leagueSlug}_${it.id}" }) { team ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onTeamClick(team) }
                                    .testTag("team_dir_card_${team.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    TeamCrestBadge(team.shortName, team.logoUrl, sizeDp = 40)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = team.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append(if (team.isNationalTeam) "ন্যাশনাল স্কোয়াড" else team.leagueName)
                                                if (team.abbreviation.isNotBlank()) append(" • ${team.abbreviation}")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Emerald600
                                        )
                                    }
                                    Text(
                                        text = "স্কোয়াড",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "স্কোয়াড দেখুন",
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

@Composable
fun FootballNewsTab(
    newsState: UiState<List<FootballNewsItem>>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    when (newsState) {
        is UiState.Idle, is UiState.Loading -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
                CircularProgressIndicator(color = Emerald600)
            }
        }
        is UiState.Error -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(newsState.message, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(onClick = onRetry) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }
        is UiState.Success -> {
            val articles = newsState.data
            if (articles.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Newspaper, contentDescription = null, tint = Emerald600, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("এই মুহূর্তে কোনো নতুন খবর পাওয়া যায়নি।", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(articles, key = { "${it.id}_${it.headline.hashCode()}" }) { item ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = item.articleUrl.isNotBlank()) {
                                    val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(item.articleUrl) ?: return@clickable
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                                    }
                                }
                        ) {
                            Column {
                                if (item.imageUrl.isNotBlank()) {
                                    val imageReq = remember(item.imageUrl) {
                                        ImageRequest.Builder(context)
                                            .data(item.imageUrl)
                                            .setHeader(
                                                "User-Agent",
                                                "HonoursSolutionAndroid/1.0 (https://honourssolution.app; sports-data-client)"
                                            )
                                            .crossfade(true)
                                            .build()
                                    }
                                    AsyncImage(
                                        model = imageReq,
                                        contentDescription = item.headline,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(175.dp)
                                    )
                                }
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Text(text = item.headline, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (item.description.isNotBlank()) {
                                        Text(
                                            text = item.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = listOf(item.sourceLabel, item.publishedLabel).filter { it.isNotBlank() }.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Emerald600,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (item.articleUrl.isNotBlank()) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = "খবর পড়ুন",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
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
}
