package com.example.ui.screens.football

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.model.MatchLineupPlayer
import com.example.data.model.MatchLineupTeam
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500

fun footballRatingColor(rating: String): Color {
    val value = rating.trim().toDoubleOrNull() ?: return Emerald600
    return when {
        value >= 8.0 -> Color(0xFF0A8754)
        value >= 7.0 -> Emerald600
        value >= 6.2 -> Color(0xFFD97706)
        else -> CrimsonError
    }
}

@Composable
fun PlayerPhotoAvatar(
    name: String,
    photoUrl: String,
    fallbackPhotoUrl: String = "",
    sizeDp: Int = 44,
    jersey: String = "",
    borderColor: Color = Emerald600
) {
    val context = LocalContext.current
    val initials = name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "P" }

    val candidates = remember(photoUrl, fallbackPhotoUrl) {
        listOf(photoUrl.trim(), fallbackPhotoUrl.trim())
            .filter { it.isNotBlank() }
            .distinct()
    }
    var attemptIndex by remember(candidates) { mutableIntStateOf(0) }
    val activeUrl = candidates.getOrNull(attemptIndex)

    Box(modifier = Modifier.size((sizeDp + 6).dp), contentAlignment = Alignment.Center) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF0E2A38),
            border = BorderStroke(1.5.dp, borderColor),
            modifier = Modifier.size(sizeDp.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.85f)
                )
                if (!activeUrl.isNullOrBlank()) {
                    val request = remember(activeUrl) {
                        ImageRequest.Builder(context)
                            .data(activeUrl)
                            .setHeader(
                                "User-Agent",
                                "HonoursSolutionAndroid/1.0 (https://honourssolution.app; sports-data-client)"
                            )
                            .crossfade(true)
                            .build()
                    }
                    AsyncImage(
                        model = request,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        onError = {
                            if (attemptIndex < candidates.lastIndex) {
                                attemptIndex += 1
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
        }
        if (jersey.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = FootballPalette.PitchDeep,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
            ) {
                Text(
                    text = jersey,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

/**
 * All Football-style visual turf pitch showing the starting XI positioned across
 * Goalkeeper, Defenders, Midfielders, and Forwards lines with real player photos.
 */
@Composable
fun FootballPitchFormationView(
    lineupTeam: MatchLineupTeam,
    onPlayerClick: (MatchLineupPlayer) -> Unit
) {
    val rows = groupStartersIntoFormationRows(lineupTeam.starters, lineupTeam.formation)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0D5C3B))
    ) {
        // Football turf stripes + chalk markings
        Canvas(modifier = Modifier.matchParentSize()) {
            val stripeCount = 8
            val stripeH = size.height / stripeCount
            for (i in 0 until stripeCount) {
                drawRect(
                    color = if (i % 2 == 0) Color(0xFF106843) else Color(0xFF0D5838),
                    topLeft = Offset(0f, i * stripeH),
                    size = Size(size.width, stripeH)
                )
            }
            val lineColor = Color.White.copy(alpha = 0.28f)
            val stroke = Stroke(width = 2.2f)
            // Outer pitch boundary
            drawRect(
                color = lineColor,
                topLeft = Offset(14f, 14f),
                size = Size(size.width - 28f, size.height - 28f),
                style = stroke
            )
            // Top penalty box (GK side)
            val boxW = size.width * 0.48f
            drawRect(
                color = lineColor,
                topLeft = Offset((size.width - boxW) / 2f, 14f),
                size = Size(boxW, size.height * 0.14f),
                style = stroke
            )
            // Halfway line & center circle
            drawLine(
                color = lineColor,
                start = Offset(14f, size.height * 0.56f),
                end = Offset(size.width - 14f, size.height * 0.56f),
                strokeWidth = 2f
            )
            drawCircle(
                color = lineColor,
                radius = size.width * 0.14f,
                center = Offset(size.width / 2f, size.height * 0.56f),
                style = stroke
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = lineupTeam.teamName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Gold500
                ) {
                    Text(
                        text = lineupTeam.formation,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            rows.forEach { rowPlayers ->
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowPlayers.forEach { player ->
                        PitchPlayerNode(
                            player = player,
                            onClick = { onPlayerClick(player) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PitchPlayerNode(
    player: MatchLineupPlayer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag("pitch_player_${player.athleteId.ifBlank { player.name }}")
    ) {
        Box(contentAlignment = Alignment.Center) {
            PlayerPhotoAvatar(
                name = player.name,
                photoUrl = player.headshotUrl,
                fallbackPhotoUrl = player.fallbackHeadshotUrl,
                sizeDp = 38,
                jersey = player.jersey,
                borderColor = if (player.position.equals("GK", ignoreCase = true) || player.position.equals("G", ignoreCase = true)) {
                    Gold500
                } else {
                    Color.White
                }
            )
            if (player.rating.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = footballRatingColor(player.rating),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-3).dp, y = (-2).dp)
                ) {
                    Text(
                        text = player.rating,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }
            // Goal / Card indicator badge
            val badgeText = buildString {
                if (player.goals > 0) append("⚽".repeat(player.goals.coerceAtMost(2)))
                if (player.yellowCards > 0) append("🟨")
                if (player.redCards > 0) append("🟥")
            }
            if (badgeText.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color.Black.copy(alpha = 0.45f)
        ) {
            Text(
                text = buildString {
                    if (player.isCaptain) append("© ")
                    append(player.shortName.ifBlank { player.name.substringAfterLast(' ') })
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}

private fun groupStartersIntoFormationRows(
    starters: List<MatchLineupPlayer>,
    formation: String
): List<List<MatchLineupPlayer>> {
    if (starters.isEmpty()) return emptyList()
    val counts = formation
        .split("-")
        .mapNotNull { it.trim().toIntOrNull() }
        .filter { it in 1..6 }

    if (counts.isNotEmpty() && starters.size >= 2) {
        val rows = mutableListOf<List<MatchLineupPlayer>>()
        rows.add(listOf(starters.first())) // Goalkeeper
        var idx = 1
        for (lineCount in counts) {
            if (idx >= starters.size) break
            val end = minOf(idx + lineCount, starters.size)
            rows.add(starters.subList(idx, end))
            idx = end
        }
        if (idx < starters.size) {
            rows.add(starters.subList(idx, starters.size))
        }
        return rows
    }

    // Position-based fallback grouping
    val gk = starters.filter { it.position.uppercase().startsWith("G") }
    val defs = starters.filter { it.position.uppercase().contains("D") || it.position.uppercase().endsWith("B") }
    val mids = starters.filter { it.position.uppercase().contains("M") }
    val fwds = starters.filter { it !in gk && it !in defs && it !in mids }
    return listOf(gk, defs, mids, fwds).filter { it.isNotEmpty() }
}

@Composable
fun MatchPlayerLineupCard(
    player: MatchLineupPlayer,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("lineup_player_card_${player.athleteId.ifBlank { player.name }}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            PlayerPhotoAvatar(
                name = player.name,
                photoUrl = player.headshotUrl,
                fallbackPhotoUrl = player.fallbackHeadshotUrl,
                sizeDp = 40,
                jersey = player.jersey,
                borderColor = if (player.isStarter) Emerald600 else Gold500
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = buildString {
                            append(player.name)
                            if (player.isCaptain) append(" (C)")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (player.isStarter) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (player.flagUrl.isNotBlank()) {
                        AsyncImage(
                            model = player.flagUrl,
                            contentDescription = player.nationality,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                val metaParts = buildList {
                    val posLabel = player.positionName.ifBlank { player.position }
                    if (posLabel.isNotBlank()) add(posLabel)
                    if (player.nationality.isNotBlank()) add(player.nationality)
                    if (player.goals > 0) add("⚽ ${player.goals}")
                    if (player.assists > 0) add("🅰️ ${player.assists}")
                    if (player.yellowCards > 0) add("🟨 ${player.yellowCards}")
                    if (player.redCards > 0) add("🟥 ${player.redCards}")
                    if (player.saves > 0) add("🧤 ${player.saves}")
                }
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (player.subbedInOut.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (player.subbedInOut == "ইন") Emerald600.copy(alpha = 0.14f) else CrimsonError.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = player.subbedInOut,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (player.subbedInOut == "ইন") Emerald600 else CrimsonError,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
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
                        style = MaterialTheme.typography.labelSmall,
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
