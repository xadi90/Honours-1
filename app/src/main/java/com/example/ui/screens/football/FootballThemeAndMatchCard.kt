package com.example.ui.screens.football

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.data.model.FootballMatch
import com.example.data.model.FootballTeamInfo
import com.example.data.model.MatchState
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500

object FootballPalette {
    val PitchDeep = Color(0xFF062C22)
    val PitchEmerald = Color(0xFF0B5D43)
    val PitchMint = Color(0xFF10B981)
    val TurfLight = Color(0xFF116D47)
    val TurfDark = Color(0xFF0D5B3B)
    val LivePulseRed = Color(0xFFEF4444)
    val TrophyGold = Gold500
    val FloodlightNavy = Color(0xFF0A1D37)

    val heroBrush = Brush.linearGradient(
        colors = listOf(PitchDeep, PitchEmerald, FloodlightNavy)
    )
}

@Composable
fun TeamCrestBadge(
    teamName: String,
    logoUrl: String,
    sizeDp: Int = 34
) {
    val context = LocalContext.current
    val initials = teamName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "FC" }

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        modifier = Modifier.size(sizeDp.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = (sizeDp * 0.30f).coerceIn(9f, 14f).sp
                ),
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (logoUrl.isNotBlank()) {
                val request = remember(logoUrl) {
                    ImageRequest.Builder(context)
                        .data(logoUrl)
                        .setHeader(
                            "User-Agent",
                            "HonoursSolutionAndroid/1.0 (https://honourssolution.app; sports-data-client)"
                        )
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = "$teamName logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding((sizeDp * 0.12f).coerceAtLeast(3f).dp)
                )
            }
        }
    }
}

@Composable
fun LivePulsingBadge(label: String = "LIVE") {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val dotAlpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = CrimsonError.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.55f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(FootballPalette.LivePulseRed.copy(alpha = dotAlpha))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.ExtraBold,
                color = CrimsonError
            )
        }
    }
}

@Composable
fun LeagueSectionHeader(
    leagueName: String,
    leagueLogoUrl: String,
    matchCount: Int,
    supportsStandings: Boolean,
    onOpenStandings: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .let { if (supportsStandings) it.clickable(onClick = onOpenStandings) else it }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(26.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Emerald600)
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        if (leagueLogoUrl.isNotBlank()) {
                            val req = remember(leagueLogoUrl) {
                                ImageRequest.Builder(context)
                                    .data(leagueLogoUrl)
                                    .setHeader(
                                        "User-Agent",
                                        "HonoursSolutionAndroid/1.0 (https://honourssolution.app; sports-data-client)"
                                    )
                                    .crossfade(true)
                                    .build()
                            }
                            AsyncImage(
                                model = req,
                                contentDescription = leagueName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = leagueName,
                                tint = FootballPalette.PitchEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = leagueName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$matchCount টি ম্যাচ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (supportsStandings) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Emerald600.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenStandings)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                    ) {
                        Text(
                            text = "টেবিল",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Emerald600
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "পয়েন্ট টেবিল দেখুন",
                            tint = Emerald600,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FootballMatchCard(
    match: FootballMatch,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val isLive = match.matchState == MatchState.LIVE
    val cardBorder = if (isLive) {
        BorderStroke(1.4.dp, FootballPalette.LivePulseRed.copy(alpha = 0.55f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = cardBorder,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isLive) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("football_match_card_${match.id}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            // Top Meta Row: Match Status + Broadcast + Favorite Star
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
                    when (match.matchState) {
                        MatchState.LIVE -> {
                            val clockText = match.displayClock.ifBlank { match.statusDetail.ifBlank { "LIVE" } }
                            LivePulsingBadge(label = clockText)
                            if (match.localDateLabel.isNotBlank()) {
                                Text(
                                    text = match.localDateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        MatchState.UPCOMING -> {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                            ) {
                                Text(
                                    text = match.localKickoffLabel.ifBlank {
                                        match.localDateLabel.ifBlank { match.statusDetail.ifBlank { "আসন্ন" } }
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        MatchState.FINISHED -> {
                            val finishedDateText = listOfNotNull(
                                match.statusDetail.ifBlank { "FT" },
                                match.localDateLabel.takeIf { it.isNotBlank() }
                                    ?: match.localKickoffLabel.takeIf { it.isNotBlank() }
                            ).joinToString(" • ")
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = finishedDateText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    if (match.broadcastLabel.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tv,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = match.broadcastLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .testTag("football_fav_btn_${match.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (isFavorite) "প্রিয় থেকে সরান" else "প্রিয় তালিকায় রাখুন",
                        tint = if (isFavorite) FootballPalette.TrophyGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Horizontal FotMob / All Football Scoreboard Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalTeamSide(
                    team = match.homeTeam,
                    isFinishedOrLive = match.matchState != MatchState.UPCOMING,
                    alignEnd = true,
                    modifier = Modifier.weight(1f)
                )

                // Center Score / VS Pill
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .widthIn(min = 66.dp)
                ) {
                    if (match.matchState == MatchState.UPCOMING) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.25f))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "VS",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Emerald600
                                )
                                val shortTime = match.localKickoffLabel.substringAfter(", ", match.localKickoffLabel)
                                if (shortTime.isNotBlank()) {
                                    Text(
                                        text = shortTime,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isLive) {
                                FootballPalette.PitchDeep
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                            }
                        ) {
                            Text(
                                text = "${match.homeTeam.score.ifBlank { "0" }} - ${match.awayTeam.score.ifBlank { "0" }}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 19.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isLive) Color.White else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                HorizontalTeamSide(
                    team = match.awayTeam,
                    isFinishedOrLive = match.matchState != MatchState.UPCOMING,
                    alignEnd = false,
                    modifier = Modifier.weight(1f)
                )
            }

            // Goal Scorers or Venue Strip
            if (match.scorers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(6.dp))
                val homeScorers = match.scorers.filter { it.teamId == match.homeTeam.id }
                val awayScorers = match.scorers.filter { it.teamId == match.awayTeam.id }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = homeScorers.joinToString(", ") { sc ->
                            val icon = if (sc.isRedCard) "🟥" else "⚽"
                            "$icon ${sc.playerName} ${sc.clock}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = awayScorers.joinToString(", ") { sc ->
                            val icon = if (sc.isRedCard) "🟥" else "⚽"
                            "$icon ${sc.playerName} ${sc.clock}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else if (match.venueName.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsSoccer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildString {
                            append(match.venueName)
                            if (match.venueCity.isNotBlank()) append(", ${match.venueCity}")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HorizontalTeamSide(
    team: FootballTeamInfo,
    isFinishedOrLive: Boolean,
    alignEnd: Boolean,
    modifier: Modifier = Modifier
) {
    val teamLabel = team.shortName.ifBlank { team.name }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start,
        modifier = modifier
    ) {
        if (!alignEnd) {
            TeamCrestBadge(teamName = teamLabel, logoUrl = team.logoUrl, sizeDp = 34)
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(
            horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = teamLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                fontWeight = if (team.winner && isFinishedOrLive) FontWeight.ExtraBold else FontWeight.SemiBold,
                textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = if (team.winner && isFinishedOrLive) {
                    Emerald600
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            if (team.recentForm.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                RecentFormDots(form = team.recentForm)
            }
        }
        if (alignEnd) {
            Spacer(modifier = Modifier.width(8.dp))
            TeamCrestBadge(teamName = teamLabel, logoUrl = team.logoUrl, sizeDp = 34)
        }
    }
}

@Composable
fun RecentFormDots(form: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        form.takeLast(5).forEach { ch ->
            val bg = when (ch.uppercaseChar()) {
                'W' -> Emerald600
                'D' -> FootballPalette.TrophyGold
                'L' -> CrimsonError
                else -> Color.Gray
            }
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(bg)
            )
        }
    }
}
