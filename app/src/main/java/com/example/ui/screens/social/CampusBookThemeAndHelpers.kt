package com.example.ui.screens.social

import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.CampusFriendship
import com.example.data.model.ChatUserProfile
import com.example.data.model.CollegePost
import com.example.data.model.campusReactionChoices
import com.example.ui.screens.chat.ChatAvatar

// Distinctive Emerald-Teal, Midnight-Slate & Warm-Gold Brand Palette (Non-Facebook, Non-Twitter Identity)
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
internal fun CampusFriendlyWelcomeBanner(
    firstName: String,
    onQuickCompose: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CampusClubEmerald.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, CampusClubEmerald.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("campus_welcome_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CampusClubEmerald.copy(alpha = 0.18f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("👋", fontSize = 18.sp)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "হ্যালো ${firstName.ifBlank { "বন্ধু" }}! ক্যাম্পাস আড্ডায় স্বাগতম",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = CampusClubDeep
                )
                Text(
                    text = "নোট সিরিজ, পোল বা সহপাঠীর পোস্টে ইকো ও মন্তব্য করে আড্ডা জমান।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                onClick = onQuickCompose,
                shape = RoundedCornerShape(12.dp),
                color = CampusClubEmerald
            ) {
                Text(
                    text = "লিখুন",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "লুকান",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
internal fun CampusBuzzTrendingStrip(
    trendingTags: List<Pair<String, Int>>,
    activeTag: String?,
    onSelectTag: (String) -> Unit
) {
    if (trendingTags.isEmpty()) return
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = CampusClubCoral,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "আজকের ক্যাম্পাস বাজ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = CampusClubDeep
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(trendingTags, key = { it.first }) { (tag, count) ->
                val selected = activeTag == tag
                Surface(
                    onClick = { onSelectTag(tag) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) CampusClubTeal else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) CampusClubTeal else CampusClubGold.copy(alpha = 0.55f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else CampusClubDeep
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) Color.White.copy(alpha = 0.2f) else CampusClubGold.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "$count",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) Color.White else Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun CampusAuthorQuickProfileSheet(
    targetUser: ChatUserProfile,
    currentUserId: String,
    authorPosts: List<CollegePost>,
    friendship: CampusFriendship?,
    onDismiss: () -> Unit,
    onSendFriendRequest: (ChatUserProfile) -> Unit,
    onAcceptFriendRequest: (CampusFriendship) -> Unit,
    onMessageUser: (ChatUserProfile) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val totalReacts = remember(authorPosts) { authorPosts.sumOf { it.totalReactionCount() } }
    val totalEchoes = remember(authorPosts) { authorPosts.sumOf { it.repostCount.toInt() } }
    val badges = remember(authorPosts) {
        buildList {
            if (authorPosts.isNotEmpty()) add("✨ সক্রিয় লেখক")
            if (authorPosts.any { it.category == "notes" || it.isThread() }) add("📚 নোটস হিরো")
            if (authorPosts.any { it.hasPoll() }) add("📊 পোল নির্মাতা")
            if (totalReacts >= 5) add("🔥 জনপ্রিয়")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChatAvatar(
                    name = targetUser.displayName.ifBlank { "শিক্ষার্থী" },
                    photoUrl = targetUser.photoUrl,
                    isOnline = targetUser.isOnline,
                    sizeDp = 58
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = targetUser.displayName.ifBlank { "কলেজ শিক্ষার্থী" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${targetUser.departmentName.ifBlank { "অনার্স শিক্ষার্থী" }} • ${targetUser.yearNumber}ম বর্ষ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (badges.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    badges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CampusClubGold.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatChip("পোস্ট", "${authorPosts.size}", Modifier.weight(1f))
                MiniStatChip("রিঅ্যাকশন", "$totalReacts", Modifier.weight(1f))
                MiniStatChip("ইকো", "$totalEchoes", Modifier.weight(1f))
            }

            if (targetUser.userId.isNotBlank() && targetUser.userId != currentUserId) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when {
                        friendship?.status == "accepted" -> {
                            OutlinedButton(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("আপনার বন্ধু", maxLines = 1)
                            }
                        }
                        friendship?.status == "pending" && friendship.receiverId == currentUserId -> {
                            Button(
                                onClick = {
                                    onAcceptFriendRequest(friendship)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CampusClubEmerald),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("রিকোয়েস্ট নিন", maxLines = 1)
                            }
                        }
                        friendship?.status == "pending" -> {
                            OutlinedButton(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("অনুরোধ পাঠানো", maxLines = 1)
                            }
                        }
                        else -> {
                            Button(
                                onClick = { onSendFriendRequest(targetUser) },
                                colors = ButtonDefaults.buttonColors(containerColor = CampusClubTeal),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("বন্ধু যোগ", maxLines = 1)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onMessageUser(targetUser)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CampusClubGold, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("মেসেজ দিন", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }

            if (authorPosts.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                Text(
                    text = "সাম্প্রতিক পোস্টসমূহ",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CampusClubDeep
                )
                authorPosts.take(2).forEach { post ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = post.text.ifBlank { "📊 লাইভ পোল / 📷 ছবি পোস্ট" },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "❤️ ${post.totalReactionCount()} • 💬 ${post.commentCount} • 🔁 ${post.repostCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CampusClubTeal.copy(alpha = 0.08f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = CampusClubTeal)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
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
        if (post.threadItems.isNotEmpty()) {
            post.threadItems.forEachIndexed { idx, seg ->
                if (seg.isNotBlank()) append("(${idx + 2}) $seg\n")
            }
            append("\n")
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
