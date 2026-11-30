package com.example.ui.screens.social

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CollegeImage
import com.example.data.model.CampusFriendship
import com.example.data.model.CampusNotification
import com.example.data.model.ChatUserProfile
import com.example.data.model.CollegePost
import com.example.data.model.UserProfile
import com.example.data.model.campusBgStyleIds
import com.example.data.model.campusFriendshipPairId
import com.example.ui.screens.chat.ChatAvatar
import com.example.ui.screens.college.formatPostRelativeTime
import com.example.ui.screens.college.postCategoryLabel

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun CampusBookPostCard(
    post: CollegePost,
    currentUserId: String,
    canModerate: Boolean,
    isBookmarked: Boolean,
    friendStatus: String? = null,
    onAuthorClick: () -> Unit = {},
    onQuickConnect: (() -> Unit)? = null,
    onSelectReaction: (String) -> Unit,
    onVotePoll: (Int) -> Unit,
    onHashtagClick: (String) -> Unit,
    onOpenComments: () -> Unit,
    onEchoRepost: () -> Unit = {},
    onQuotePost: () -> Unit = {},
    onSharePost: () -> Unit,
    onToggleBookmark: () -> Unit,
    onEditPost: () -> Unit,
    onTogglePin: () -> Unit,
    onDeletePost: () -> Unit,
    onReportPost: () -> Unit,
    onImageClick: (String, String) -> Unit
) {
    val myReaction = post.myReaction(currentUserId)
    val totalReactions = post.totalReactionCount()
    val topEmojis = post.topReactionEmojis()
    val isMine = currentUserId.isNotBlank() && post.authorId == currentUserId
    val isRepostedByMe = post.isRepostedBy(currentUserId)
    val accentColor = campusCategoryAccent(post.category)
    var menuExpanded by remember { mutableStateOf(false) }
    var echoMenuExpanded by remember { mutableStateOf(false) }
    var showReactionPicker by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (post.pinned) 1.5.dp else 1.dp,
            color = if (post.pinned) CampusClubGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("campus_post_card_${post.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top slim accent ribbon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(if (post.pinned) CampusClubGold else accentColor.copy(alpha = 0.78f))
            )

            // Post Header (Tappable Author Mini-Profile + Quick Friend Pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onAuthorClick)
                ) {
                    ChatAvatar(
                        name = post.authorName.ifBlank { "শিক্ষার্থী" },
                        photoUrl = post.authorPhotoUrl,
                        isOnline = false,
                        sizeDp = 42
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onAuthorClick)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = post.authorName.ifBlank { "শিক্ষার্থী" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (post.pinned) {
                            Surface(
                                color = CampusClubGold.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "📌 পিন্ড",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        if (post.hasPoll()) {
                            Surface(
                                color = CampusClubIndigo.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "📊 পোল",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CampusClubIndigo,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        if (post.isThread()) {
                            Surface(
                                color = CampusClubTeal.copy(alpha = 0.13f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "📚 ${post.threadItems.size + 1} পর্ব",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CampusClubTeal,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    if (post.feeling.isNotBlank()) {
                        Text(
                            text = "অনুভূতি: ${post.feeling}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CampusClubTeal,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${post.authorDept.ifBlank { "অনার্স শিক্ষার্থী" }} • ${formatPostRelativeTime(post.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = accentColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = postCategoryLabel(post.category),
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (!isMine && friendStatus == null && onQuickConnect != null) {
                    Surface(
                        onClick = onQuickConnect,
                        shape = RoundedCornerShape(14.dp),
                        color = CampusClubTeal.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CampusClubTeal.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("campus_quick_friend_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Default.PersonAdd,
                                contentDescription = "বন্ধু যোগ",
                                tint = CampusClubTeal,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "বন্ধু",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CampusClubTeal
                            )
                        }
                    }
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "পোস্ট অপশন")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text(if (isBookmarked) "সংরক্ষণ সরান" else "নোট/পোস্ট সেভ করুন") },
                            leadingIcon = {
                                Icon(
                                    if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            onClick = { menuExpanded = false; onToggleBookmark() }
                        )
                        if (isMine) {
                            DropdownMenuItem(
                                text = { Text("পোস্ট এডিট করুন") },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                onClick = { menuExpanded = false; onEditPost() }
                            )
                        }
                        if (canModerate) {
                            DropdownMenuItem(
                                text = { Text(if (post.pinned) "আনপিন করুন" else "পোস্ট পিন করুন") },
                                leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) },
                                onClick = { menuExpanded = false; onTogglePin() }
                            )
                        }
                        if (isMine || canModerate) {
                            DropdownMenuItem(
                                text = { Text("পোস্ট মুছুন", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                },
                                onClick = { menuExpanded = false; onDeletePost() }
                            )
                        }
                        if (!isMine) {
                            DropdownMenuItem(
                                text = { Text("পোস্ট রিপোর্ট করুন") },
                                leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
                                onClick = { menuExpanded = false; onReportPost() }
                            )
                        }
                    }
                }
            }

            // Post Body: Gradient Quote Box OR Standard Text + Connected Study Thread + Quoted Post Card + Photo
            if (post.bgStyle.isNotBlank() && post.imageUrl.isBlank() && !post.hasPoll() && !post.isThread() && !post.isQuotePost() && post.text.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .heightIn(min = 180.dp)
                        .background(campusBgBrush(post.bgStyle))
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.text,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                if (post.text.isNotBlank()) {
                    if (post.isThread()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .heightIn(min = 36.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CampusClubTeal)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(
                                    color = CampusClubTeal.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "পর্ব ১/${post.threadItems.size + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CampusClubTeal,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = post.text,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    } else {
                        Text(
                            text = post.text,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                }

                // Connected Study Thread Continuation Cards ("নোট সিরিজ")
                if (post.isThread()) {
                    val totalParts = post.threadItems.size + 1
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        post.threadItems.forEachIndexed { idx, partText ->
                            if (partText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = CampusClubEmerald.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, CampusClubTeal.copy(alpha = 0.22f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .heightIn(min = 32.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(CampusClubEmerald)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = "পর্ব ${idx + 2}/$totalParts",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CampusClubEmerald
                                            )
                                            Text(
                                                text = partText,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Embedded Quote-Post Preview Card (warm tonal club styling)
                if (post.isQuotePost()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, CampusClubEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .heightIn(min = 56.dp)
                                    .background(CampusClubEmerald)
                            )
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Default.FormatQuote,
                                        contentDescription = null,
                                        tint = CampusClubEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${post.quotedAuthorName.ifBlank { "শিক্ষার্থী" }} • ${post.quotedAuthorDept.ifBlank { "অনার্স" }}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CampusClubDeep,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = post.quotedText.ifBlank { "📊 লাইভ পোল / 📷 ক্যাম্পাস ছবি" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (post.imageUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    CollegeImage(
                        imageSource = post.imageUrl,
                        contentDescription = "${post.authorName}-এর পোস্টের ছবি",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .heightIn(min = 190.dp, max = 350.dp)
                            .clickable { onImageClick(post.imageUrl, post.authorName) }
                    )
                }
            }

            // Interactive Poll Widget
            if (post.hasPoll()) {
                val myVote = post.myPollVote(currentUserId)
                val totalVotes = post.totalPollVotes()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    post.pollOptions.forEachIndexed { idx, optionText ->
                        val count = post.pollVoteCount(idx)
                        val fraction = if (totalVotes > 0) count.toFloat() / totalVotes.toFloat() else 0f
                        val animatedFraction by animateFloatAsState(targetValue = fraction, label = "pollFill")
                        val isChosen = myVote == idx

                        Surface(
                            onClick = { onVotePoll(idx) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isChosen) 1.6.dp else 1.dp,
                                color = if (isChosen) CampusClubTeal else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            ),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("campus_poll_opt_${post.id}_$idx")
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                if (totalVotes > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                                            .fillMaxHeight()
                                            .background(
                                                if (isChosen) CampusClubTeal.copy(alpha = 0.22f)
                                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                            )
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (isChosen) {
                                            Icon(
                                                Icons.Default.CheckCircle,
                                                contentDescription = "আপনার ভোট",
                                                tint = CampusClubTeal,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (totalVotes > 0) {
                                        val pct = ((fraction * 100).toInt())
                                        Text(
                                            text = "$pct% ($count)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isChosen) CampusClubTeal else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = "📊 মোট $totalVotes জন ভোট দিয়েছেন • ভোট দিতে ট্যাপ করুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Clickable Hashtag Pills
            if (post.hashtags.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    post.hashtags.forEach { tag ->
                        Surface(
                            onClick = { onHashtagClick(tag) },
                            shape = RoundedCornerShape(12.dp),
                            color = CampusClubTeal.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = CampusClubTeal,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Reaction Picker Tray
            if (showReactionPicker) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    CampusReactionPickerRow(
                        selectedEmoji = myReaction,
                        onSelectEmoji = { emoji ->
                            showReactionPicker = false
                            onSelectReaction(emoji)
                        }
                    )
                }
            }

            // Reactions / Echoes / Comments / Shares Summary Strip
            if (totalReactions > 0 || post.repostCount > 0 || post.commentCount > 0 || post.shareCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (totalReactions > 0) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-3).dp)) {
                                topEmojis.forEach { emoji ->
                                    Text(text = emoji, fontSize = 15.sp)
                                }
                            }
                            Text(
                                text = "$totalReactions",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = buildList {
                            if (post.commentCount > 0) add("${post.commentCount}টি মন্তব্য")
                            if (post.repostCount > 0) add("${post.repostCount}টি ইকো")
                            if (post.shareCount > 0) add("${post.shareCount}টি শেয়ার")
                        }.joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable(onClick = onOpenComments)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

            // Action Bar: React | Emoji Picker | Comment | Echo & Share Menu | Quick Bookmark
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeTint = if (myReaction != null) {
                    val custom = campusReactionTint(myReaction)
                    if (custom == Color.Unspecified) CampusClubTeal else custom
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(
                            onClick = {
                                if (showReactionPicker) {
                                    showReactionPicker = false
                                } else {
                                    onSelectReaction(myReaction ?: "👍")
                                }
                            },
                            onLongClick = { showReactionPicker = !showReactionPicker }
                        )
                        .testTag("campus_post_react_${post.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (myReaction != null && myReaction != "👍") {
                            Text(text = myReaction, fontSize = 16.sp)
                        } else {
                            Icon(
                                imageVector = if (myReaction != null) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                                contentDescription = "লাইক",
                                tint = activeTint,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = if (myReaction != null) campusReactionLabel(myReaction) else "লাইক",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = activeTint,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = { showReactionPicker = !showReactionPicker },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("campus_post_emoji_tray_btn_${post.id}")
                ) {
                    Text(text = "😊", fontSize = 15.sp)
                }

                TextButton(
                    onClick = onOpenComments,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("campus_post_comment_${post.id}")
                ) {
                    Icon(
                        Icons.Default.ChatBubbleOutline,
                        contentDescription = "মন্তব্য",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "মন্তব্য",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Box(modifier = Modifier.weight(0.95f), contentAlignment = Alignment.Center) {
                    val echoTint = if (isRepostedByMe) CampusClubEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    TextButton(
                        onClick = { echoMenuExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("campus_post_share_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "ইকো ও শেয়ার",
                            tint = echoTint,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isRepostedByMe) "ইকোড" else "ইকো",
                            style = MaterialTheme.typography.labelMedium,
                            color = echoTint,
                            fontWeight = if (isRepostedByMe) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    DropdownMenu(
                        expanded = echoMenuExpanded,
                        onDismissRequest = { echoMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (isRepostedByMe) "সরাসরি ইকো সরান" else "সরাসরি ইকো (রিপোস্ট) করুন") },
                            leadingIcon = { Icon(Icons.Default.Repeat, contentDescription = null, tint = CampusClubEmerald) },
                            onClick = {
                                echoMenuExpanded = false
                                onEchoRepost()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("মতামত সহ কোট-পোস্ট") },
                            leadingIcon = { Icon(Icons.Default.FormatQuote, contentDescription = null, tint = CampusClubTeal) },
                            onClick = {
                                echoMenuExpanded = false
                                onQuotePost()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("বাইরের অ্যাপে শেয়ার করুন") },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                            onClick = {
                                echoMenuExpanded = false
                                onSharePost()
                            }
                        )
                    }
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("campus_post_bookmark_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "সংরক্ষণ",
                        tint = if (isBookmarked) CampusClubGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private data class CampusContributorStat(
    val uid: String,
    val name: String,
    val dept: String,
    val photoUrl: String,
    val postsCount: Int,
    val reactionsReceived: Int,
    val score: Int
)

@Composable
internal fun CampusBookDiscoverTab(
    currentUserId: String,
    posts: List<CollegePost>,
    directoryUsers: List<ChatUserProfile>,
    bookmarkedPostIds: Set<String>,
    canModerate: Boolean,
    onAuthorClick: (CollegePost) -> Unit = {},
    onVotePoll: (CollegePost, Int) -> Unit,
    onSelectDepartment: (String) -> Unit,
    onSelectHashtag: (String) -> Unit,
    onMessageUser: (ChatUserProfile) -> Unit,
    onSelectReaction: (CollegePost, String) -> Unit,
    onOpenComments: (CollegePost) -> Unit,
    onEchoRepost: (CollegePost) -> Unit = {},
    onQuotePost: (CollegePost) -> Unit = {},
    onSharePost: (CollegePost) -> Unit,
    onToggleBookmark: (CollegePost) -> Unit,
    onEditPost: (CollegePost) -> Unit,
    onTogglePin: (CollegePost) -> Unit,
    onDeletePost: (CollegePost) -> Unit,
    onImageClick: (String, String) -> Unit
) {
    val contributors = remember(posts) {
        posts.groupBy { it.authorId }
            .filterKeys { it.isNotBlank() }
            .map { (uid, list) ->
                val latest = list.first()
                val reacts = list.sumOf { it.totalReactionCount() }
                val comments = list.sumOf { it.commentCount.toInt() }
                CampusContributorStat(
                    uid = uid,
                    name = latest.authorName.ifBlank { "শিক্ষার্থী" },
                    dept = latest.authorDept.ifBlank { "অনার্স শিক্ষার্থী" },
                    photoUrl = latest.authorPhotoUrl,
                    postsCount = list.size,
                    reactionsReceived = reacts,
                    score = list.size * 5 + reacts * 2 + comments
                )
            }
            .sortedByDescending { it.score }
            .take(5)
    }

    val activePolls = remember(posts) { posts.filter { it.hasPoll() } }
    val savedPosts = remember(posts, bookmarkedPostIds) { posts.filter { it.id in bookmarkedPostIds } }
    val departments = remember(directoryUsers, posts) {
        (directoryUsers.map { it.departmentName } + posts.map { it.authorDept })
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(12)
    }
    val trendingTags = remember(posts) {
        posts.flatMap { it.hashtags }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(8)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("campus_discover_list"),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Campus Star Leaderboard Podium
        item(key = "discover_leaderboard") {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CampusClubGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CampusClubGold)
                        Column {
                            Text(
                                "ক্যাম্পাস স্টার লিডারবোর্ড",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "সেরা নোট ও সক্রিয় ক্যাম্পাস অবদানকারী",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (contributors.isEmpty()) {
                        Text(
                            "পোস্ট ও নোট শেয়ার করলে এখানে সেরা শিক্ষার্থীদের র‍্যাংকিং দেখাবে!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        contributors.forEachIndexed { idx, stat ->
                            val medal = when (idx) {
                                0 -> "🥇"
                                1 -> "🥈"
                                2 -> "🥉"
                                else -> "#${idx + 1}"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(medal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                ChatAvatar(name = stat.name, photoUrl = stat.photoUrl, isOnline = false, sizeDp = 38)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${stat.postsCount} পোস্ট • ${stat.reactionsReceived} রিঅ্যাকশন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = CampusClubTeal.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        "${stat.score} পয়েন্ট",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CampusClubTeal,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (stat.uid != currentUserId) {
                                    val chatTarget = directoryUsers.firstOrNull { it.userId == stat.uid } ?: ChatUserProfile(
                                        userId = stat.uid,
                                        displayName = stat.name,
                                        departmentName = stat.dept,
                                        photoUrl = stat.photoUrl
                                    )
                                    IconButton(onClick = { onMessageUser(chatTarget) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Default.Forum, contentDescription = "মেসেজ", tint = CampusClubTeal, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Department Clubs & Trending Hashtags
        if (departments.isNotEmpty() || trendingTags.isNotEmpty()) {
            item(key = "discover_hubs") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (departments.isNotEmpty()) {
                            Text("🏛️ বিভাগীয় ক্লাব (ট্যাপ করে ফিল্টার করুন)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(departments) { dept ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onSelectDepartment(dept) },
                                        label = { Text(dept) }
                                    )
                                }
                            }
                        }
                        if (trendingTags.isNotEmpty()) {
                            Text("🔥 ট্রেন্ডিং টপিক হ্যাশট্যাগ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(trendingTags, key = { it.key }) { entry ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onSelectHashtag(entry.key) },
                                        label = { Text("${entry.key} (${entry.value})") }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Active Live Polls Section
        item(key = "discover_polls_hdr") {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.BarChart, contentDescription = null, tint = CampusClubIndigo)
                Text(
                    "চলমান লাইভ পোল (${activePolls.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (activePolls.isEmpty()) {
            item(key = "no_polls_yet") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                ) {
                    Text(
                        "এখনো কোনো লাইভ পোল নেই। ফিডের 'লাইভ পোল' বাটনে ট্যাপ করে প্রথম ভোটগ্রহণ শুরু করুন!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(activePolls.take(5), key = { "poll_${it.id}" }) { pollPost ->
                CampusBookPostCard(
                    post = pollPost,
                    currentUserId = currentUserId,
                    canModerate = canModerate,
                    isBookmarked = pollPost.id in bookmarkedPostIds,
                    onAuthorClick = { onAuthorClick(pollPost) },
                    onSelectReaction = { emoji -> onSelectReaction(pollPost, emoji) },
                    onVotePoll = { idx -> onVotePoll(pollPost, idx) },
                    onHashtagClick = onSelectHashtag,
                    onOpenComments = { onOpenComments(pollPost) },
                    onEchoRepost = { onEchoRepost(pollPost) },
                    onQuotePost = { onQuotePost(pollPost) },
                    onSharePost = { onSharePost(pollPost) },
                    onToggleBookmark = { onToggleBookmark(pollPost) },
                    onEditPost = { onEditPost(pollPost) },
                    onTogglePin = { onTogglePin(pollPost) },
                    onDeletePost = { onDeletePost(pollPost) },
                    onReportPost = {},
                    onImageClick = onImageClick
                )
            }
        }

        // 4. Saved Vault
        item(key = "discover_saved_hdr") {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Bookmark, contentDescription = null, tint = CampusClubGold)
                Text(
                    "সংরক্ষিত নোটস ও পোস্ট (${savedPosts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (savedPosts.isEmpty()) {
            item(key = "no_saved_yet") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                ) {
                    Text(
                        "যেকোনো পোস্ট বা নোটসের নিচে 🔖 আইকনে চাপ দিয়ে এখানে সংরক্ষণ করতে পারবেন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(savedPosts, key = { "saved_${it.id}" }) { saved ->
                CampusBookPostCard(
                    post = saved,
                    currentUserId = currentUserId,
                    canModerate = canModerate,
                    isBookmarked = true,
                    onAuthorClick = { onAuthorClick(saved) },
                    onSelectReaction = { emoji -> onSelectReaction(saved, emoji) },
                    onVotePoll = { idx -> onVotePoll(saved, idx) },
                    onHashtagClick = onSelectHashtag,
                    onOpenComments = { onOpenComments(saved) },
                    onEchoRepost = { onEchoRepost(saved) },
                    onQuotePost = { onQuotePost(saved) },
                    onSharePost = { onSharePost(saved) },
                    onToggleBookmark = { onToggleBookmark(saved) },
                    onEditPost = { onEditPost(saved) },
                    onTogglePin = { onTogglePin(saved) },
                    onDeletePost = { onDeletePost(saved) },
                    onReportPost = {},
                    onImageClick = onImageClick
                )
            }
        }
    }
}

@Composable
internal fun CampusBookFriendsTab(
    currentUserId: String,
    friendships: List<CampusFriendship>,
    directoryUsers: List<ChatUserProfile>,
    searchQuery: String,
    onAcceptRequest: (CampusFriendship) -> Unit,
    onDeclineOrUnfriend: (pairId: String, msg: String) -> Unit,
    onSendFriendRequest: (ChatUserProfile) -> Unit,
    onMessageUser: (ChatUserProfile) -> Unit
) {
    var selectedDeptFilter by remember { mutableStateOf("সকল") }
    val allDepts = remember(directoryUsers) {
        listOf("সকল") + directoryUsers.mapNotNull { it.departmentName.trim().takeIf { d -> d.isNotEmpty() } }.distinct()
    }

    val q = searchQuery.trim().lowercase()
    val friendshipByPartner = remember(friendships, currentUserId) {
        friendships.associateBy { it.partnerUid(currentUserId) }
    }
    val incomingRequests = remember(friendships, currentUserId, q) {
        friendships.filter {
            it.status == "pending" && it.receiverId == currentUserId &&
                (q.isBlank() || it.partnerName(currentUserId).lowercase().contains(q))
        }
    }
    val acceptedFriends = remember(friendships, currentUserId, q, selectedDeptFilter) {
        friendships.filter {
            it.status == "accepted" &&
                (selectedDeptFilter == "সকল" || it.partnerDept(currentUserId) == selectedDeptFilter) &&
                (q.isBlank() || it.partnerName(currentUserId).lowercase().contains(q))
        }
    }
    val suggestions = remember(directoryUsers, friendshipByPartner, currentUserId, q, selectedDeptFilter) {
        directoryUsers.filter { user ->
            user.userId.isNotBlank() &&
                user.userId != currentUserId &&
                friendshipByPartner[user.userId]?.status != "accepted" &&
                (selectedDeptFilter == "সকল" || user.departmentName == selectedDeptFilter) &&
                (q.isBlank() || user.displayName.lowercase().contains(q) || user.departmentName.lowercase().contains(q))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("campus_friends_list"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (allDepts.size > 1) {
            item(key = "friends_dept_filter") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allDepts) { dept ->
                        FilterChip(
                            selected = selectedDeptFilter == dept,
                            onClick = { selectedDeptFilter = dept },
                            label = { Text(dept) }
                        )
                    }
                }
            }
        }

        if (incomingRequests.isNotEmpty()) {
            item(key = "header_requests") {
                Text(
                    text = "নতুন ফ্রেন্ড রিকোয়েস্ট (${incomingRequests.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            items(incomingRequests, key = { "req_${it.id}" }) { req ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CampusClubTeal.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChatAvatar(
                            name = req.partnerName(currentUserId),
                            photoUrl = req.partnerPhoto(currentUserId),
                            isOnline = false,
                            sizeDp = 52
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(req.partnerName(currentUserId), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(req.partnerDept(currentUserId), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onAcceptRequest(req) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CampusClubTeal),
                                    modifier = Modifier.weight(1f).testTag("campus_accept_friend_${req.id}")
                                ) {
                                    Text("নিশ্চিত করুন", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onDeclineOrUnfriend(req.id, "রিকোয়েস্ট মুছে ফেলা হয়েছে।") },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("বাতিল", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (acceptedFriends.isNotEmpty()) {
            item(key = "header_friends") {
                Text(
                    text = "ক্যাম্পাস বন্ধুরা (${acceptedFriends.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            items(acceptedFriends, key = { "fr_${it.id}" }) { friend ->
                val partnerId = friend.partnerUid(currentUserId)
                val chatTarget = directoryUsers.firstOrNull { it.userId == partnerId } ?: ChatUserProfile(
                    userId = partnerId,
                    displayName = friend.partnerName(currentUserId),
                    departmentName = friend.partnerDept(currentUserId),
                    photoUrl = friend.partnerPhoto(currentUserId)
                )
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChatAvatar(
                            name = friend.partnerName(currentUserId),
                            photoUrl = friend.partnerPhoto(currentUserId),
                            isOnline = chatTarget.isOnline,
                            sizeDp = 50
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(friend.partnerName(currentUserId), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(friend.partnerDept(currentUserId), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onMessageUser(chatTarget) }) {
                            Icon(Icons.Default.Forum, contentDescription = "মেসেজ", tint = CampusClubTeal)
                        }
                        OutlinedButton(onClick = { onDeclineOrUnfriend(friend.id, "বন্ধু তালিকা থেকে সরানো হয়েছে।") }) {
                            Text("সরান", maxLines = 1)
                        }
                    }
                }
            }
        }

        item(key = "header_suggestions") {
            Text(
                text = "নতুন সহপাঠী পরিচিতি (${suggestions.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (suggestions.isEmpty()) {
            item(key = "empty_suggestions") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Group, contentDescription = null, tint = CampusClubTeal, modifier = Modifier.size(36.dp))
                        Text("নতুন সহপাঠী যোগ দিলে এখানে দেখা যাবে।", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(suggestions, key = { "sug_${it.userId}" }) { user ->
                val pending = friendshipByPartner[user.userId]
                val pairId = campusFriendshipPairId(currentUserId, user.userId)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChatAvatar(
                            name = user.displayName,
                            photoUrl = user.photoUrl,
                            isOnline = user.isOnline,
                            sizeDp = 50
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(user.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${user.departmentName.ifBlank { "অনার্স শিক্ষার্থী" }} • বর্ষ ${user.yearNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (pending != null && pending.requesterId == currentUserId) {
                                    OutlinedButton(
                                        onClick = { onDeclineOrUnfriend(pairId, "রিকোয়েস্ট বাতিল করা হয়েছে।") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("রিকোয়েস্ট বাতিল", maxLines = 1)
                                    }
                                } else {
                                    Button(
                                        onClick = { onSendFriendRequest(user) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CampusClubTeal),
                                        modifier = Modifier.weight(1f).testTag("campus_add_friend_${user.userId}")
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("বন্ধু যোগ", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onMessageUser(user) },
                                    modifier = Modifier.weight(0.9f)
                                ) {
                                    Text("মেসেজ", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CampusBookProfileWallTab(
    currentUserId: String,
    profile: UserProfile?,
    friendsCount: Int,
    myPosts: List<CollegePost>,
    savedCount: Int,
    canModerate: Boolean,
    bookmarkedPostIds: Set<String>,
    onEditProfile: () -> Unit,
    onOpenComposer: () -> Unit,
    onSelectReaction: (CollegePost, String) -> Unit,
    onVotePoll: (CollegePost, Int) -> Unit,
    onHashtagClick: (String) -> Unit,
    onOpenComments: (CollegePost) -> Unit,
    onEchoRepost: (CollegePost) -> Unit = {},
    onQuotePost: (CollegePost) -> Unit = {},
    onSharePost: (CollegePost) -> Unit,
    onToggleBookmark: (CollegePost) -> Unit,
    onEditPost: (CollegePost) -> Unit,
    onTogglePin: (CollegePost) -> Unit,
    onDeletePost: (CollegePost) -> Unit,
    onImageClick: (String, String) -> Unit
) {
    val myName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "শিক্ষার্থী"
    val myDept = profile?.selectedDepartmentName?.takeIf { it.isNotBlank() } ?: "জাতীয় বিশ্ববিদ্যালয়"
    val myPhoto = profile?.photoUrl.orEmpty()
    val totalReactionsReceived = remember(myPosts) { myPosts.sumOf { it.totalReactionCount() } }
    var coverStyle by remember { mutableStateOf("emerald") }

    val earnedBadges = remember(myPosts, friendsCount, totalReactionsReceived, canModerate) {
        buildList {
            if (myPosts.isNotEmpty()) add("✨ প্রথম পোস্ট")
            if (myPosts.any { it.hasPoll() }) add("📊 পোল নির্মাতা")
            if (myPosts.any { it.category == "notes" }) add("📚 নোটস হিরো")
            if (friendsCount >= 1) add("🤝 ক্যাম্পাস বন্ধু")
            if (totalReactionsReceived >= 5) add("🔥 জনপ্রিয় লেখক")
            if (canModerate) add("🛡️ কলেজ মডারেটর")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("campus_profile_wall"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item(key = "profile_header") {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .background(campusBgBrush(coverStyle))
                        ) {
                            // Interactive Cover Theme Switcher pills top-right
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                campusBgStyleIds.filter { it.isNotBlank() }.forEach { styleId ->
                                    Surface(
                                        onClick = { coverStyle = styleId },
                                        shape = CircleShape,
                                        color = campusBgSwatchColor(styleId),
                                        border = BorderStroke(
                                            width = if (coverStyle == styleId) 2.dp else 1.dp,
                                            color = Color.White
                                        ),
                                        modifier = Modifier.size(20.dp)
                                    ) {}
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(4.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp)
                                .size(92.dp)
                        ) {
                            ChatAvatar(name = myName, photoUrl = myPhoto, isOnline = true, sizeDp = 92)
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(myName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "$myDept • অনার্স ${profile?.selectedYear ?: 1L}ম বর্ষ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // 4-Stat Dashboard Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProfileStatPill("পোস্ট", "${myPosts.size}", Modifier.weight(1f))
                            ProfileStatPill("রিঅ্যাকশন", "$totalReactionsReceived", Modifier.weight(1f))
                            ProfileStatPill("সহপাঠী", "$friendsCount", Modifier.weight(1f))
                            ProfileStatPill("সেভড", "$savedCount", Modifier.weight(1f))
                        }

                        // Earned Achievement Badges
                        if (earnedBadges.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                earnedBadges.forEach { badge ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CampusClubGold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onOpenComposer,
                                colors = ButtonDefaults.buttonColors(containerColor = CampusClubTeal),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("নতুন পোস্ট/পোল", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onEditProfile,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("প্রোফাইল এডিট", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        if (myPosts.isEmpty()) {
            item(key = "profile_empty_posts") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "আপনার প্রোফাইল ওয়ালে এখনো কোনো পোস্ট নেই। ওপরের 'নতুন পোস্ট/পোল' বাটনে চাপ দিয়ে প্রথম পোস্ট দিন!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(myPosts, key = { "wall_${it.id}" }) { post ->
                CampusBookPostCard(
                    post = post,
                    currentUserId = currentUserId,
                    canModerate = canModerate,
                    isBookmarked = post.id in bookmarkedPostIds,
                    onSelectReaction = { emoji -> onSelectReaction(post, emoji) },
                    onVotePoll = { idx -> onVotePoll(post, idx) },
                    onHashtagClick = onHashtagClick,
                    onOpenComments = { onOpenComments(post) },
                    onEchoRepost = { onEchoRepost(post) },
                    onQuotePost = { onQuotePost(post) },
                    onSharePost = { onSharePost(post) },
                    onToggleBookmark = { onToggleBookmark(post) },
                    onEditPost = { onEditPost(post) },
                    onTogglePin = { onTogglePin(post) },
                    onDeletePost = { onDeletePost(post) },
                    onReportPost = {},
                    onImageClick = onImageClick
                )
            }
        }
    }
}

@Composable
private fun ProfileStatPill(label: String, value: String, modifier: Modifier = Modifier) {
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
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
internal fun CampusBookNotificationsTab(
    notifications: List<CampusNotification>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenFriendsTab: () -> Unit,
    onOpenFeedTab: () -> Unit
) {
    var unreadOnly by remember { mutableStateOf(false) }
    val displayList = remember(notifications, unreadOnly) {
        if (unreadOnly) notifications.filter { !it.isRead } else notifications
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("campus_notifications_list"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "notif_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("অ্যালার্ট ও নোটিফিকেশন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (notifications.any { !it.isRead }) {
                        TextButton(onClick = onMarkAllRead) {
                            Text("সব পড়া হয়েছে", color = CampusClubTeal, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !unreadOnly,
                        onClick = { unreadOnly = false },
                        label = { Text("সকল (${notifications.size})") }
                    )
                    FilterChip(
                        selected = unreadOnly,
                        onClick = { unreadOnly = true },
                        label = { Text("অপঠিত (${notifications.count { !it.isRead }})") }
                    )
                }
            }
        }

        if (displayList.isEmpty()) {
            item(key = "notif_empty") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = CampusClubTeal, modifier = Modifier.size(38.dp))
                        Text(
                            if (unreadOnly) "অপঠিত কোনো অ্যালার্ট নেই।" else "এখনো কোনো অ্যালার্ট নেই।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            items(displayList, key = { it.id }) { notif ->
                val typeEmoji = when (notif.type) {
                    "friend_request", "friend_accept" -> "🤝"
                    "comment" -> "💬"
                    "repost" -> "🔁"
                    else -> "✨"
                }
                Card(
                    onClick = {
                        if (!notif.isRead && notif.id.isNotBlank()) onMarkRead(notif.id)
                        if (notif.type == "friend_request" || notif.type == "friend_accept") {
                            onOpenFriendsTab()
                        } else {
                            onOpenFeedTab()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.isRead) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            CampusClubTeal.copy(alpha = 0.09f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box {
                            ChatAvatar(
                                name = notif.actorName.ifBlank { "সহপাঠী" },
                                photoUrl = notif.actorPhotoUrl,
                                isOnline = false,
                                sizeDp = 44
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(typeEmoji, fontSize = 11.sp)
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notif.message,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (notif.isRead) FontWeight.Normal else FontWeight.SemiBold
                            )
                            Text(
                                text = formatPostRelativeTime(notif.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (notif.isRead) MaterialTheme.colorScheme.onSurfaceVariant else CampusClubTeal
                            )
                        }
                        if (!notif.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(CampusClubGold)
                            )
                        }
                    }
                }
            }
        }
    }
}
