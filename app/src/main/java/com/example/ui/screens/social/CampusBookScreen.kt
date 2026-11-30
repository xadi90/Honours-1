package com.example.ui.screens.social

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CampusFriendship
import com.example.data.model.CampusNotification
import com.example.data.model.CampusStory
import com.example.data.model.ChatUserProfile
import com.example.data.model.CollegePost
import com.example.data.model.CollegePostComment
import com.example.data.model.UserProfile
import com.example.ui.screens.college.CollegePostCommentsDialog
import com.example.ui.screens.college.ReportCollegePostDialog
import com.example.ui.screens.college.collegePostCategories

@Composable
fun CampusBookScreen(
    currentUserId: String,
    currentUserProfile: UserProfile?,
    canModerate: Boolean,
    posts: List<CollegePost>,
    stories: List<CampusStory>,
    friendships: List<CampusFriendship>,
    notifications: List<CampusNotification>,
    directoryUsers: List<ChatUserProfile>,
    activePostIdForComments: String?,
    activePostComments: List<CollegePostComment>,
    bookmarkedPostIds: Set<String>,
    unreadChatCount: Int,
    isSubmittingPost: Boolean,
    isSubmittingStory: Boolean,
    onBackClick: () -> Unit,
    onOpenMessenger: () -> Unit,
    onMessageUser: (ChatUserProfile) -> Unit,
    onEditProfile: () -> Unit,
    onCreatePost: (category: String, text: String, imageUrl: String, bgStyle: String, feeling: String, onSuccess: () -> Unit) -> Unit,
    onReactToPost: (CollegePost, String) -> Unit,
    onSharePost: (CollegePost) -> Unit,
    onToggleBookmarkPost: (CollegePost) -> Unit,
    onTogglePinPost: (CollegePost) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (CollegePost, String, String) -> Unit,
    onOpenComments: (String) -> Unit,
    onCloseComments: () -> Unit,
    onAddComment: (CollegePost, String, () -> Unit) -> Unit,
    onDeleteComment: (String, String) -> Unit,
    onCreateStory: (text: String, imageUrl: String, bgStyle: String, onSuccess: () -> Unit) -> Unit,
    onMarkStoryViewed: (String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onSendFriendRequest: (ChatUserProfile) -> Unit,
    onAcceptFriendRequest: (CampusFriendship) -> Unit,
    onRemoveFriendship: (String, String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onMarkAllNotificationsRead: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }

    var showComposer by remember { mutableStateOf(false) }
    var composerWithPhoto by remember { mutableStateOf(false) }
    var composerWithColors by remember { mutableStateOf(false) }
    var composerWithFeelings by remember { mutableStateOf(false) }

    var showStoryCreator by remember { mutableStateOf(false) }
    var activeStoryViewerIndex by remember { mutableStateOf<Int?>(null) }
    var reportingPost by remember { mutableStateOf<CollegePost?>(null) }
    var lightboxImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    val unreadNotificationsCount = remember(notifications) { notifications.count { !it.isRead } }
    val pendingRequestsCount = remember(friendships, currentUserId) {
        friendships.count { it.status == "pending" && it.receiverId == currentUserId }
    }
    val acceptedFriendsCount = remember(friendships) {
        friendships.count { it.status == "accepted" }
    }

    val filteredPosts = remember(posts, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        posts.filter { post ->
            val catMatch = selectedCategory == "all" || post.category == selectedCategory
            val queryMatch = q.isBlank() ||
                post.text.lowercase().contains(q) ||
                post.authorName.lowercase().contains(q) ||
                post.authorDept.lowercase().contains(q)
            catMatch && queryMatch
        }
    }

    val myPosts = remember(posts, currentUserId) {
        posts.filter { it.authorId == currentUserId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
    ) {
        // Authentic Facebook-style Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBackClick, modifier = Modifier.testTag("campus_book_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                        Column {
                            Text(
                                text = "campusbook",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CampusBookBlue
                            )
                            Text(
                                text = "ক্যাম্পাসবুক • কলেজ সোশ্যাল নেটওয়ার্ক",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(onClick = { showSearch = !showSearch; if (!showSearch) searchQuery = "" }) {
                                Icon(
                                    if (showSearch) Icons.Default.Close else Icons.Default.Search,
                                    contentDescription = "খুঁজুন"
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(
                                onClick = onOpenMessenger,
                                modifier = Modifier.testTag("campus_messenger_shortcut_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadChatCount > 0) {
                                            Badge { Text("$unreadChatCount") }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Forum, contentDescription = "মেসেঞ্জার", tint = CampusBookBlue)
                                }
                            }
                        }
                    }
                }

                if (showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("পোস্ট, বন্ধু বা বিভাগ খুঁজুন...") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // 4 Facebook-Style Sub-Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = CampusBookBlue,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                height = 3.dp,
                                color = CampusBookBlue
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "হোম ফিড") },
                        text = { Text("ফিড", maxLines = 1) },
                        modifier = Modifier.testTag("campus_tab_feed")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (pendingRequestsCount > 0) {
                                        Badge { Text("$pendingRequestsCount") }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Group, contentDescription = "বন্ধু")
                            }
                        },
                        text = { Text("বন্ধু", maxLines = 1) },
                        modifier = Modifier.testTag("campus_tab_friends")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Person, contentDescription = "প্রোফাইল") },
                        text = { Text("প্রোফাইল", maxLines = 1) },
                        modifier = Modifier.testTag("campus_tab_profile")
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        Badge { Text("$unreadNotificationsCount") }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "নোটিফিকেশন")
                            }
                        },
                        text = { Text("নোটিফিকেশন", maxLines = 1) },
                        modifier = Modifier.testTag("campus_tab_notifications")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("campus_feed_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "composer") {
                        CampusBookComposerCard(
                            currentUserProfile = currentUserProfile,
                            onOpenComposer = { photo, colors, feelings ->
                                composerWithPhoto = photo
                                composerWithColors = colors
                                composerWithFeelings = feelings
                                showComposer = true
                            }
                        )
                    }

                    item(key = "stories") {
                        CampusStoriesStrip(
                            currentUserId = currentUserId,
                            currentUserProfile = currentUserProfile,
                            stories = stories,
                            onCreateStoryClick = { showStoryCreator = true },
                            onStoryClick = { idx -> activeStoryViewerIndex = idx }
                        )
                    }

                    item(key = "category_filter") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == "all",
                                    onClick = { selectedCategory = "all" },
                                    label = { Text("সকল পোস্ট") }
                                )
                            }
                            items(collegePostCategories, key = { it.first }) { (key, label) ->
                                FilterChip(
                                    selected = selectedCategory == key,
                                    onClick = { selectedCategory = key },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    if (filteredPosts.isEmpty()) {
                        item(key = "empty_feed") {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.DynamicFeed, contentDescription = null, tint = CampusBookBlue, modifier = Modifier.size(40.dp))
                                    Text(
                                        text = "ক্যাম্পাসবুকে এখনো কোনো পোস্ট নেই। প্রথম পোস্টটি আপনি শেয়ার করুন!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredPosts, key = { it.id }) { post ->
                            CampusBookPostCard(
                                post = post,
                                currentUserId = currentUserId,
                                canModerate = canModerate,
                                isBookmarked = post.id in bookmarkedPostIds,
                                onSelectReaction = { emoji -> onReactToPost(post, emoji) },
                                onOpenComments = { onOpenComments(post.id) },
                                onSharePost = {
                                    onSharePost(post)
                                    shareCampusPostExternally(context, post)
                                },
                                onToggleBookmark = { onToggleBookmarkPost(post) },
                                onTogglePin = { onTogglePinPost(post) },
                                onDeletePost = { onDeletePost(post.id) },
                                onReportPost = { reportingPost = post },
                                onImageClick = { url, name -> lightboxImage = url to name }
                            )
                        }
                    }
                }
            }

            1 -> {
                CampusBookFriendsTab(
                    currentUserId = currentUserId,
                    friendships = friendships,
                    directoryUsers = directoryUsers,
                    searchQuery = searchQuery,
                    onAcceptRequest = onAcceptFriendRequest,
                    onDeclineOrUnfriend = onRemoveFriendship,
                    onSendFriendRequest = onSendFriendRequest,
                    onMessageUser = onMessageUser
                )
            }

            2 -> {
                CampusBookProfileWallTab(
                    currentUserId = currentUserId,
                    profile = currentUserProfile,
                    friendsCount = acceptedFriendsCount,
                    myPosts = myPosts,
                    canModerate = canModerate,
                    bookmarkedPostIds = bookmarkedPostIds,
                    onEditProfile = onEditProfile,
                    onOpenComposer = {
                        composerWithPhoto = false
                        composerWithColors = false
                        composerWithFeelings = false
                        showComposer = true
                    },
                    onSelectReaction = onReactToPost,
                    onOpenComments = { post -> onOpenComments(post.id) },
                    onSharePost = { post ->
                        onSharePost(post)
                        shareCampusPostExternally(context, post)
                    },
                    onToggleBookmark = onToggleBookmarkPost,
                    onTogglePin = onTogglePinPost,
                    onDeletePost = { post -> onDeletePost(post.id) },
                    onImageClick = { url, name -> lightboxImage = url to name }
                )
            }

            3 -> {
                CampusBookNotificationsTab(
                    notifications = notifications,
                    onMarkRead = onMarkNotificationRead,
                    onMarkAllRead = onMarkAllNotificationsRead,
                    onOpenFriendsTab = { selectedTab = 1 },
                    onOpenFeedTab = { selectedTab = 0 }
                )
            }
        }
    }

    if (showComposer) {
        CampusSocialPostComposerDialog(
            currentUserProfile = currentUserProfile,
            initialStartWithPhoto = composerWithPhoto,
            initialStartWithColors = composerWithColors,
            initialStartWithFeelings = composerWithFeelings,
            isSubmitting = isSubmittingPost,
            onDismiss = { showComposer = false },
            onSubmitPost = { cat, txt, img, bg, feeling ->
                onCreatePost(cat, txt, img, bg, feeling) {
                    showComposer = false
                }
            }
        )
    }

    if (showStoryCreator) {
        CampusStoryCreatorDialog(
            isSubmitting = isSubmittingStory,
            onDismiss = { showStoryCreator = false },
            onSubmitStory = { txt, img, bg ->
                onCreateStory(txt, img, bg) {
                    showStoryCreator = false
                }
            }
        )
    }

    val storyViewerIdx = activeStoryViewerIndex
    if (storyViewerIdx != null && stories.isNotEmpty()) {
        CampusStoryViewerDialog(
            stories = stories,
            initialIndex = storyViewerIdx,
            currentUserId = currentUserId,
            canModerate = canModerate,
            onMarkViewed = onMarkStoryViewed,
            onDeleteStory = onDeleteStory,
            onDismiss = { activeStoryViewerIndex = null }
        )
    }

    val activePost = remember(activePostIdForComments, posts) {
        activePostIdForComments?.let { id -> posts.firstOrNull { it.id == id } }
    }
    if (activePost != null) {
        CollegePostCommentsDialog(
            post = activePost,
            comments = activePostComments,
            currentUserId = currentUserId,
            canModerate = canModerate,
            onDismiss = onCloseComments,
            onAddComment = { commentText, clear ->
                onAddComment(activePost, commentText, clear)
            },
            onDeleteComment = { commentId ->
                onDeleteComment(activePost.id, commentId)
            }
        )
    }

    val reportTarget = reportingPost
    if (reportTarget != null) {
        ReportCollegePostDialog(
            post = reportTarget,
            onDismiss = { reportingPost = null },
            onSubmit = { reason, details ->
                onReportPost(reportTarget, reason, details)
                reportingPost = null
            }
        )
    }

    val imagePair = lightboxImage
    if (imagePair != null) {
        CampusFullscreenImageDialog(
            imageUrl = imagePair.first,
            caption = imagePair.second,
            onDismiss = { lightboxImage = null }
        )
    }
}
