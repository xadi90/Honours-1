package com.example.ui.screens.social

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.example.data.model.campusFriendshipPairId
import com.example.ui.screens.chat.ChatAvatar
import com.example.ui.screens.college.formatPostRelativeTime
import com.example.ui.screens.college.postCategoryLabel

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun CampusBookPostCard(
    post: CollegePost,
    currentUserId: String,
    canModerate: Boolean,
    isBookmarked: Boolean,
    onSelectReaction: (String) -> Unit,
    onOpenComments: () -> Unit,
    onSharePost: () -> Unit,
    onToggleBookmark: () -> Unit,
    onTogglePin: () -> Unit,
    onDeletePost: () -> Unit,
    onReportPost: () -> Unit,
    onImageClick: (String, String) -> Unit
) {
    val myReaction = post.myReaction(currentUserId)
    val totalReactions = post.totalReactionCount()
    val topEmojis = post.topReactionEmojis()
    val isMine = currentUserId.isNotBlank() && post.authorId == currentUserId
    var menuExpanded by remember { mutableStateOf(false) }
    var showReactionPicker by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campus_post_card_${post.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Post Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChatAvatar(
                    name = post.authorName.ifBlank { "শিক্ষার্থী" },
                    photoUrl = post.authorPhotoUrl,
                    isOnline = false,
                    sizeDp = 42
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = buildString {
                                append(post.authorName.ifBlank { "শিক্ষার্থী" })
                                if (post.feeling.isNotBlank()) {
                                    append(" — ${post.feeling}")
                                }
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (post.pinned) {
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = "পিন করা",
                                tint = CampusBookBlue,
                                modifier = Modifier.size(14.dp)
                            )
                        }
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
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = CampusBookBlue.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = postCategoryLabel(post.category),
                                style = MaterialTheme.typography.labelSmall,
                                color = CampusBookBlue,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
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
                            text = { Text(if (isBookmarked) "বুকমার্ক সরান" else "বুকমার্ক করুন") },
                            leadingIcon = {
                                Icon(
                                    if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            onClick = { menuExpanded = false; onToggleBookmark() }
                        )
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

            // Body: Colored Facebook Status Box OR Standard Text + Photo
            if (post.bgStyle.isNotBlank() && post.imageUrl.isBlank() && post.text.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 190.dp)
                        .background(campusBgBrush(post.bgStyle))
                        .padding(horizontal = 24.dp, vertical = 30.dp),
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
                    Text(
                        text = post.text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                if (post.imageUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    CollegeImage(
                        imageSource = post.imageUrl,
                        contentDescription = "${post.authorName}-এর পোস্টের ছবি",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 190.dp, max = 360.dp)
                            .clickable { onImageClick(post.imageUrl, post.authorName) }
                    )
                }
            }

            // Reaction Picker Tray (toggled by long-press or reaction bar)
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

            // Reactions / Comments / Shares Summary Strip
            if (totalReactions > 0 || post.commentCount > 0 || post.shareCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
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
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = buildList {
                            if (post.commentCount > 0) add("${post.commentCount}টি মন্তব্য")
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
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )

            // Action Bar: React (tap = like/unlike, long-press = emoji picker) | Comment | Share
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeTint = if (myReaction != null) {
                    val custom = campusReactionTint(myReaction)
                    if (custom == Color.Unspecified) CampusBookBlue else custom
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
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (myReaction != null && myReaction != "👍") {
                            Text(text = myReaction, fontSize = 17.sp)
                        } else {
                            Icon(
                                imageVector = if (myReaction != null) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                                contentDescription = "লাইক",
                                tint = activeTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = if (myReaction != null) campusReactionLabel(myReaction) else "লাইক",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = activeTint
                        )
                    }
                }

                IconButton(
                    onClick = { showReactionPicker = !showReactionPicker },
                    modifier = Modifier
                        .size(34.dp)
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
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "মন্তব্য",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                TextButton(
                    onClick = onSharePost,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("campus_post_share_${post.id}")
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "শেয়ার",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "শেয়ার",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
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
    val acceptedFriends = remember(friendships, currentUserId, q) {
        friendships.filter {
            it.status == "accepted" &&
                (q.isBlank() || it.partnerName(currentUserId).lowercase().contains(q))
        }
    }
    val suggestions = remember(directoryUsers, friendshipByPartner, currentUserId, q) {
        directoryUsers.filter { user ->
            user.userId.isNotBlank() &&
                user.userId != currentUserId &&
                friendshipByPartner[user.userId]?.status != "accepted" &&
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
        if (incomingRequests.isNotEmpty()) {
            item(key = "header_requests") {
                Text(
                    text = "ফ্রেন্ড রিকোয়েস্ট (${incomingRequests.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            items(incomingRequests, key = { "req_${it.id}" }) { req ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                                    colors = ButtonDefaults.buttonColors(containerColor = CampusBookBlue),
                                    modifier = Modifier.weight(1f).testTag("campus_accept_friend_${req.id}")
                                ) {
                                    Text("নিশ্চিত করুন", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onDeclineOrUnfriend(req.id, "রিকোয়েস্ট মুছে ফেলা হয়েছে।") },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("মুছুন", maxLines = 1)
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
                    text = "আপনার বন্ধুরা (${acceptedFriends.size})",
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
                    shape = RoundedCornerShape(16.dp),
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
                            Icon(Icons.Default.Forum, contentDescription = "মেসেজ", tint = CampusBookBlue)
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
                text = "যাদেরকে আপনি চিনতে পারেন (${suggestions.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (suggestions.isEmpty()) {
            item(key = "empty_suggestions") {
                Card(
                    shape = RoundedCornerShape(16.dp),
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
                        Icon(Icons.Default.Group, contentDescription = null, tint = CampusBookBlue, modifier = Modifier.size(36.dp))
                        Text("নতুন সহপাঠী যোগ দিলে এখানে দেখা যাবে।", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(suggestions, key = { "sug_${it.userId}" }) { user ->
                val pending = friendshipByPartner[user.userId]
                val pairId = campusFriendshipPairId(currentUserId, user.userId)
                Card(
                    shape = RoundedCornerShape(16.dp),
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
                                        colors = ButtonDefaults.buttonColors(containerColor = CampusBookBlue),
                                        modifier = Modifier.weight(1f).testTag("campus_add_friend_${user.userId}")
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("অ্যাড ফ্রেন্ড", maxLines = 1)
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

@Composable
internal fun CampusBookProfileWallTab(
    currentUserId: String,
    profile: UserProfile?,
    friendsCount: Int,
    myPosts: List<CollegePost>,
    canModerate: Boolean,
    bookmarkedPostIds: Set<String>,
    onEditProfile: () -> Unit,
    onOpenComposer: () -> Unit,
    onSelectReaction: (CollegePost, String) -> Unit,
    onOpenComments: (CollegePost) -> Unit,
    onSharePost: (CollegePost) -> Unit,
    onToggleBookmark: (CollegePost) -> Unit,
    onTogglePin: (CollegePost) -> Unit,
    onDeletePost: (CollegePost) -> Unit,
    onImageClick: (String, String) -> Unit
) {
    val myName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "শিক্ষার্থী"
    val myDept = profile?.selectedDepartmentName?.takeIf { it.isNotBlank() } ?: "জাতীয় বিশ্ববিদ্যালয়"
    val myPhoto = profile?.photoUrl.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("campus_profile_wall"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item(key = "profile_header") {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth().height(175.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .background(campusBgBrush("fb_blue"))
                        )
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
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(myName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "$myDept • অনার্স ${profile?.selectedYear ?: 1L}ম বর্ষ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$friendsCount জন বন্ধু • ${myPosts.size}টি পোস্ট",
                            style = MaterialTheme.typography.labelLarge,
                            color = CampusBookBlue,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onOpenComposer,
                                colors = ButtonDefaults.buttonColors(containerColor = CampusBookBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+ নতুন পোস্ট দিন", maxLines = 1)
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
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "আপনার প্রোফাইল ওয়ালে এখনো কোনো পোস্ট নেই। ওপরের '+ নতুন পোস্ট দিন' বাটনে চাপ দিয়ে প্রথম পোস্ট দিন!",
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
                    onOpenComments = { onOpenComments(post) },
                    onSharePost = { onSharePost(post) },
                    onToggleBookmark = { onToggleBookmark(post) },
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
internal fun CampusBookNotificationsTab(
    notifications: List<CampusNotification>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenFriendsTab: () -> Unit,
    onOpenFeedTab: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("campus_notifications_list"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "notif_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("নোটিফিকেশন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (notifications.any { !it.isRead }) {
                    TextButton(onClick = onMarkAllRead) {
                        Text("সব পড়া হয়েছে", color = CampusBookBlue)
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            item(key = "notif_empty") {
                Card(
                    shape = RoundedCornerShape(16.dp),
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
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = CampusBookBlue, modifier = Modifier.size(38.dp))
                        Text("এখনো কোনো নোটিফিকেশন নেই।", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(notifications, key = { it.id }) { notif ->
                Card(
                    onClick = {
                        if (!notif.isRead && notif.id.isNotBlank()) onMarkRead(notif.id)
                        if (notif.type == "friend_request" || notif.type == "friend_accept") {
                            onOpenFriendsTab()
                        } else {
                            onOpenFeedTab()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.isRead) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            CampusBookBlue.copy(alpha = 0.08f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChatAvatar(
                            name = notif.actorName.ifBlank { "সহপাঠী" },
                            photoUrl = notif.actorPhotoUrl,
                            isOnline = false,
                            sizeDp = 44
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notif.message,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (notif.isRead) FontWeight.Normal else FontWeight.SemiBold
                            )
                            Text(
                                text = formatPostRelativeTime(notif.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (notif.isRead) MaterialTheme.colorScheme.onSurfaceVariant else CampusBookBlue
                            )
                        }
                        if (!notif.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(CampusBookBlue)
                            )
                        }
                    }
                }
            }
        }
    }
}
