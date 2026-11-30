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

internal val CampusBookBlue = Color(0xFF1877F2)
internal val CampusBookBlueDark = Color(0xFF125BC4)
internal val CampusBookGreen = Color(0xFF42B72A)
internal val CampusBookReactionLove = Color(0xFFF33E58)
internal val CampusBookReactionWarm = Color(0xFFF7B125)

internal fun campusBgBrush(bgStyle: String): Brush = when (bgStyle) {
    "fb_blue" -> Brush.linearGradient(listOf(Color(0xFF1877F2), Color(0xFF0A47A9)))
    "sunset" -> Brush.linearGradient(listOf(Color(0xFFFF5F6D), Color(0xFFFFC371)))
    "emerald" -> Brush.linearGradient(listOf(Color(0xFF11998E), Color(0xFF38EF7D)))
    "purple" -> Brush.linearGradient(listOf(Color(0xFF6A11CB), Color(0xFF2575FC)))
    "crimson" -> Brush.linearGradient(listOf(Color(0xFFCB2D3E), Color(0xFFEF473A)))
    "gold" -> Brush.linearGradient(listOf(Color(0xFFD97706), Color(0xFFF59E0B)))
    else -> Brush.linearGradient(listOf(Color(0xFF1877F2), Color(0xFF125BC4)))
}

internal fun campusBgSwatchColor(bgStyle: String): Color = when (bgStyle) {
    "fb_blue" -> Color(0xFF1877F2)
    "sunset" -> Color(0xFFFF5F6D)
    "emerald" -> Color(0xFF11998E)
    "purple" -> Color(0xFF6A11CB)
    "crimson" -> Color(0xFFCB2D3E)
    "gold" -> Color(0xFFD97706)
    else -> Color(0xFFE5E7EB)
}

internal fun campusReactionLabel(emoji: String?): String =
    campusReactionChoices.firstOrNull { it.first == emoji }?.second ?: "লাইক"

internal fun campusReactionTint(emoji: String?): Color = when (emoji) {
    "❤️", "😡" -> CampusBookReactionLove
    "🤗", "😂", "😮", "😢" -> CampusBookReactionWarm
    "👍" -> CampusBookBlue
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
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            campusReactionChoices.forEach { (emoji, label) ->
                val isSelected = selectedEmoji == emoji
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) CampusBookBlue.copy(alpha = 0.16f) else Color.Transparent,
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onSelectEmoji(emoji) }
                        .testTag("campus_reaction_choice_$label")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = emoji, fontSize = 21.sp)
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
        append("CampusBook (Honours Solution)\n")
        append("${post.authorName.ifBlank { "শিক্ষার্থী" }} (${post.authorDept})\n\n")
        if (post.text.isNotBlank()) {
            append(post.text.trim())
            append("\n\n")
        }
        append("— সুজাত আলী অনার্স কলেজ ও জাতীয় বিশ্ববিদ্যালয় শিক্ষার্থী কমিউনিটি")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "পোস্ট শেয়ার করুন"))
    }
}
