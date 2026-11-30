package com.example.ui.screens.social

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.CollegeImage
import com.example.data.model.CollegePost
import com.example.data.model.campusReactionChoices

// Distinctive Emerald-Teal, Midnight-Slate & Warm-Gold Brand Palette (Non-Facebook Identity)
internal val CampusClubDeep = Color(0xFF0A3642)
internal val CampusClubTeal = Color(0xFF0E7490)
internal val CampusClubEmerald = Color(0xFF059669)
internal val CampusClubGold = Color(0xFFF59E0B)
internal val CampusClubCoral = Color(0xFFF43F5E)
internal val CampusClubIndigo = Color(0xFF4F46E5)

internal val CampusBookBlue = CampusClubTeal
internal val CampusBookGreen = CampusClubEmerald
internal val CampusBookReactionLove = CampusClubCoral
internal val CampusBookReactionWarm = CampusClubGold

internal val campusHeaderGradient = Brush.linearGradient(
    listOf(Color(0xFF082F3C), Color(0xFF0E7490), Color(0xFF0F766E))
)

internal val campusMomentRingGradient = Brush.sweepGradient(
    listOf(Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFF43F5E), Color(0xFF0E7490), Color(0xFF10B981))
)

internal fun campusBgBrush(bgStyle: String): Brush = when (bgStyle) {
    "emerald" -> Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF0E7490)))
    "fb_blue" -> Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF4F46E5)))
    "sunset" -> Brush.linearGradient(listOf(Color(0xFFEA580C), Color(0xFFF43F5E)))
    "purple" -> Brush.linearGradient(listOf(Color(0xFF6D28D9), Color(0xFF0E7490)))
    "crimson" -> Brush.linearGradient(listOf(Color(0xFFBE123C), Color(0xFF9F1239)))
    "gold" -> Brush.linearGradient(listOf(Color(0xFFB45309), Color(0xFFF59E0B)))
    else -> Brush.linearGradient(listOf(Color(0xFF0A3642), Color(0xFF0E7490)))
}

internal fun campusBgSwatchColor(bgStyle: String): Color = when (bgStyle) {
    "emerald" -> Color(0xFF059669)
    "fb_blue" -> Color(0xFF1D4ED8)
    "sunset" -> Color(0xFFEA580C)
    "purple" -> Color(0xFF6D28D9)
    "crimson" -> Color(0xFFBE123C)
    "gold" -> Color(0xFFD97706)
    else -> Color(0xFFE5E7EB)
}

internal fun campusCategoryAccent(category: String): Color = when (category) {
    "notice" -> CampusClubCoral
    "notes" -> CampusClubEmerald
    "question" -> CampusClubIndigo
    "campus" -> CampusClubTeal
    else -> CampusClubGold
}

internal fun campusReactionLabel(emoji: String?): String =
    campusReactionChoices.firstOrNull { it.first == emoji }?.second ?: "দারুণ"

internal fun campusReactionTint(emoji: String?): Color = when (emoji) {
    "❤️", "🔥" -> CampusClubCoral
    "😂", "😮", "😢", "👏" -> Color(0xFFD97706)
    "👍" -> CampusClubTeal
    else -> Color.Unspecified
}

@Composable
internal fun CampusReactionPickerRow(
    selectedEmoji: String?,
    onSelectEmoji: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            campusReactionChoices.forEach { (emoji, label) ->
                val isSelected = selectedEmoji == emoji
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) CampusClubTeal.copy(alpha = 0.16f) else Color.Transparent,
                    modifier = Modifier
                        .clickable { onSelectEmoji(emoji) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("campus_reaction_choice_$label")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
                    ) {
                        Text(text = emoji, fontSize = 20.sp)
                        Text(
                            text = label,
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) CampusClubTeal else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CampusFullscreenImageDialog(
    imageUrl: String,
    caption: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .clickable(onClick = onDismiss)
        ) {
            CollegeImage(
                imageSource = imageUrl,
                contentDescription = caption.ifBlank { "ছবি" },
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = caption,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                }
            }
        }
    }
}

internal fun shareCampusPostExternally(context: Context, post: CollegePost) {
    val body = buildString {
        append("CampusBook • Honours Solution\n")
        append("${post.authorName.ifBlank { "শিক্ষার্থী" }} (${post.authorDept})\n\n")
        if (post.text.isNotBlank()) {
            append(post.text.trim())
            append("\n\n")
        }
        if (post.hasPoll()) {
            append("লাইভ পোল:\n")
            post.pollOptions.forEachIndexed { idx, opt ->
                append("• $opt (${post.pollVoteCount(idx)} ভোট)\n")
            }
            append("\n")
        }
        if (post.hashtags.isNotEmpty()) {
            append(post.hashtags.joinToString(" "))
            append("\n\n")
        }
        append("— সুজাত আলী অনার্স কলেজ ও জাতীয় বিশ্ববিদ্যালয় স্টাডি ক্লাব")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "পোস্ট শেয়ার করুন"))
    }
}
