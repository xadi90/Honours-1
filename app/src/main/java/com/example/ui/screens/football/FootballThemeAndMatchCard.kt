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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
    val initials = teamName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "FC" }

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(sizeDp.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (logoUrl.isNotBlank()) {
                AsyncImage(
                    model = logoUrl,
                    contentDescription = "$teamName logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }
        }
    }
}

@Composable
fun LivePulsingBadge(label: String = "LIVE") {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val dotAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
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
                style = MaterialTheme.typography.labelSmall,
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
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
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
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        if (leagueLogoUrl.isNotBlank()) {
                            AsyncImage(
                                model = leagueLogoUrl,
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
                Column {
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
                TextButton(
                    onClick = onOpenStandings,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = "পয়েন্ট টেবিল",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Emerald600
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Emerald600,
                        modifier = Modifier.size(18.dp)
                    )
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
        BorderStroke(1.5.dp, FootballPalette.LivePulseRed.copy(alpha = 0.55f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = cardBorder,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isLive) 4.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("football_match_card_${match.id}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            // Top Status Row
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
                        }
                        MatchState.UPCOMING -> {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = match.localKickoffLabel.ifBlank { match.statusDetail.ifBlank { "আসন্ন" } },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        MatchState.FINISHED -> {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = match.statusDetail.ifBlank { "FT" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    if (match.broadcastLabel.isNotBlank()) {
                        Text(
                            text = "📺 ${match.broadcastLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(36.dp)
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

            Spacer(modifier = Modifier.height(8.dp))

            // Main Scoreboard Row: Home Team | Score/VS | Away Team
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                TeamColumn(
                    team = match.homeTeam,
                    isFinishedOrLive = match.matchState != MatchState.UPCOMING,
                    modifier = Modifier.weight(1f)
                )

                // Center Score Box
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    if (match.matchState == MatchState.UPCOMING) {
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Emerald600
                        )
                        if (match.localKickoffLabel.isNotBlank()) {
                            Text(
                                text = match.localKickoffLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isLive) {
                                FootballPalette.PitchDeep
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                            }
                        ) {
                            Text(
                                text = "${match.homeTeam.score.ifBlank { "0" }}  -  ${match.awayTeam.score.ifBlank { "0" }}",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isLive) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                TeamColumn(
                    team = match.awayTeam,
                    isFinishedOrLive = match.matchState != MatchState.UPCOMING,
                    modifier = Modifier.weight(1f)
                )
            }

            // Goal Scorers Preview (All Football Style)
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
private fun TeamColumn(
    team: FootballTeamInfo,
    isFinishedOrLive: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        TeamCrestBadge(teamName = team.shortName.ifBlank { team.name }, logoUrl = team.logoUrl, sizeDp = 40)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = team.shortName.ifBlank { team.name },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (team.winner && isFinishedOrLive) FontWeight.ExtraBold else FontWeight.SemiBold,
            textAlign = TextAlign.Center,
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
