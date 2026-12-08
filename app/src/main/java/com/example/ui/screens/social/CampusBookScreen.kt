package com.example.ui.screens.social

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Explore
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
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

private val feedModeOptions = listOf(
    "latest" to "✨ সবার ক্যাম্পাস",
    "circle" to "💚 আমার সার্কেল",
    "trending" to "🔥 জনপ্রিয়",
    "polls" to "📊 লাইভ পোল",
    "saved" to "🔖 সংরক্ষিত"
)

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
    showBackButton: Boolean = true,
    onOpenMessenger: () -> Unit,
    onMessageUser: (ChatUserProfile) -> Unit,
    onEditProfile: () -> Unit,
    onCreatePost: (
        category: String,
        text: String,
        imageUrl: String,
        bgStyle: String,
        feeling: String,
        pollOptions: List<String>,
        hashtags: List<String>,
        threadItems: List<String>,
        quotedPost: CollegePost?,
        onSuccess: () -> Unit
    ) -> Unit,
    onEditPost: (
        postId: String,
        category: String,
        text: String,
        bgStyle: String,
        feeling: String,
        hashtags: List<String>,
        threadItems: List<String>,
        onSuccess: () -> Unit
    ) -> Unit,
    onEchoRepost: (CollegePost) -> Unit = {},
    onVotePoll: (CollegePost, Int) -> Unit,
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
    var feedMode by remember { mutableStateOf("latest") }
    var activeHashtagFilter by remember { mutableStateOf<String?>(null) }
    var activeDeptFilter by remember { mutableStateOf<String?>(null) }
    var showWelcomeBanner by remember { mutableStateOf(true) }

    var showComposer by remember { mutableStateOf(false) }
    var editingPostTarget by remember { mutableStateOf<CollegePost?>(null) }
    var quotingPostTarget by remember { mutableStateOf<CollegePost?>(null) }
    var composerWithPhoto by remember { mutableStateOf(false) }
    var composerWithColors by remember { mutableStateOf(false) }
    var composerWithFeelings by remember { mutableStateOf(false) }
    var composerWithPoll by remember { mutableStateOf(false) }
    var composerWithThread by remember { mutableStateOf(false) }
    var composerInitialCategory by remember { mutableStateOf("campus") }

    var showStoryCreator by remember { mutableStateOf(false) }
    var activeStoryViewerIndex by remember { mutableStateOf<Int?>(null) }
    var reportingPost by remember { mutableStateOf<CollegePost?>(null) }
    var inspectingAuthorProfile by remember { mutableStateOf<ChatUserProfile?>(null) }
    var lightboxImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    val unreadNotificationsCount = remember(notifications) { notifications.count { !it.isRead } }
    val friendshipByPartner = remember(friendships, currentUserId) {
        friendships.associateBy { it.partnerUid(currentUserId) }
    }
    val acceptedFriendIds = remember(friendships, currentUserId) {
        friendships.filter { it.status == "accepted" }.map { it.partnerUid(currentUserId) }.toSet()
    }
    val pendingRequestsCount = remember(friendships, currentUserId) {
        friendships.count { it.status == "pending" && it.receiverId == currentUserId }
    }
    val acceptedFriendsCount = remember(friendships) {
        friendships.count { it.status == "accepted" }
    }
    val trendingTags = remember(posts) {
        posts.flatMap { it.hashtags }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(8)
            .map { it.key to it.value }
    }
    val openAuthorPreview: (CollegePost) -> Unit = { post ->
        if (post.authorId.isNotBlank()) {
            inspectingAuthorProfile = directoryUsers.firstOrNull { it.userId == post.authorId }
                ?: ChatUserProfile(
                    userId = post.authorId,
                    displayName = post.authorName.ifBlank { "শিক্ষার্থী" },
                    departmentName = post.authorDept.ifBlank { "অনার্স শিক্ষার্থী" },
                    yearNumber = post.authorYear,
                    photoUrl = post.authorPhotoUrl
                )
        }
    }

    val filteredPosts = remember(
        posts,
        selectedCategory,
        searchQuery,
        feedMode,
        activeHashtagFilter,
        activeDeptFilter,
        bookmarkedPostIds,
        acceptedFriendIds,
        currentUserId
    ) {
        val q = searchQuery.trim().lowercase()
        val base = posts.filter { post ->
            val catMatch = selectedCategory == "all" || post.category == selectedCategory
            val tagMatch = activeHashtagFilter == null || activeHashtagFilter in post.hashtags ||
                post.text.contains(activeHashtagFilter.orEmpty(), ignoreCase = true)
            val deptMatch = activeDeptFilter == null || post.authorDept.equals(activeDeptFilter, ignoreCase = true)
            val modeMatch = when (feedMode) {
                "circle" -> post.authorId == currentUserId || post.authorId in acceptedFriendIds
                "polls" -> post.hasPoll()
                "saved" -> post.id in bookmarkedPostIds
                else -> true
            }
            val queryMatch = q.isBlank() ||
                post.text.lowercase().contains(q) ||
                post.authorName.lowercase().contains(q) ||
                post.authorDept.lowercase().contains(q) ||
                post.quotedText.lowercase().contains(q) ||
                post.threadItems.any { it.lowercase().contains(q) } ||
                post.hashtags.any { it.lowercase().contains(q) }
            catMatch && tagMatch && deptMatch && modeMatch && queryMatch
        }
        if (feedMode == "trending") {
            base.sortedByDescending {
                it.totalReactionCount() * 2 + it.repostCount.toInt() * 2 + it.commentCount.toInt() + it.totalPollVotes()
            }
        } else {
            base
        }
    }

    val myPosts = remember(posts, currentUserId) {
        posts.filter { it.authorId == currentUserId }
    }

    com.example.ui.components.SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Distinctive Editorial Header Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(campusHeaderGradient)
                    .padding(horizontal = if (showBackButton) 8.dp else 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (showBackButton) {
                            IconButton(onClick = onBackClick, modifier = Modifier.testTag("campus_book_back_btn")) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান", tint = Color.White)
                            }
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Solución",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.testTag("solucion_social_header_title")
                                )
                                Surface(
                                    color = CampusClubGold,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "সোশ্যাল",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "কমিউনিটি ও সোশ্যাল ফিড • ${directoryUsers.size.coerceAtLeast(1)} সদস্য",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        IconButton(onClick = { showSearch = !showSearch; if (!showSearch) searchQuery = "" }) {
                            Icon(
                                if (showSearch) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "খুঁজুন",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        IconButton(
                            onClick = onOpenMessenger,
                            modifier = Modifier.testTag("campus_messenger_shortcut_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadChatCount > 0) {
                                        Badge(containerColor = CampusClubGold, contentColor = Color.Black) {
                                            Text("$unreadChatCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Forum, contentDescription = "মেসেঞ্জার", tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            editingPostTarget = null
                            quotingPostTarget = null
                            composerWithPhoto = false
                            composerWithColors = false
                            composerWithFeelings = false
                            composerWithPoll = false
                            composerWithThread = false
                            composerInitialCategory = "campus"
                            showComposer = true
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = CampusClubGold,
                        modifier = Modifier.testTag("campus_header_new_post_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Text(
                                text = "পোস্ট",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }

        if (showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("পোস্ট, #হ্যাশট্যাগ, বন্ধু বা বিভাগ খুঁজুন...") },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        // Soft Glass Sub-Tab Navigation Strip (keeps bottom main NavigationBar unobstructed)
        com.example.ui.components.SoftGlassSurface(
            shape = RoundedCornerShape(0.dp),
            tinted = true,
            elevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CampusDockTabItem(
                    label = "ফিড",
                    icon = Icons.Default.Home,
                    selected = selectedTab == 0,
                    badgeCount = 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_tab_feed"
                )
                CampusDockTabItem(
                    label = "ডিসকভার",
                    icon = Icons.Default.Explore,
                    selected = selectedTab == 1,
                    badgeCount = 0,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_tab_discover"
                )
                CampusDockTabItem(
                    label = "বন্ধু",
                    icon = Icons.Default.Group,
                    selected = selectedTab == 2,
                    badgeCount = pendingRequestsCount,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_tab_friends"
                )
                CampusDockTabItem(
                    label = "অ্যালার্ট",
                    icon = Icons.Default.Notifications,
                    selected = selectedTab == 3,
                    badgeCount = unreadNotificationsCount,
                    onClick = { selectedTab = 3 },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_tab_notifications"
                )
                CampusDockTabItem(
                    label = "প্রোফাইল",
                    icon = Icons.Default.Person,
                    selected = selectedTab == 4,
                    badgeCount = 0,
                    onClick = { selectedTab = 4 },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_tab_profile"
                )
            }
        }

        // Main Tab Content Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("campus_feed_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp)
                    ) {
                        if (showWelcomeBanner) {
                            item(key = "welcome_banner") {
                                CampusFriendlyWelcomeBanner(
                                    firstName = currentUserProfile?.displayName?.substringBefore(" ").orEmpty(),
                                    onQuickCompose = {
                                        editingPostTarget = null
                                        quotingPostTarget = null
                                        composerWithPhoto = false
                                        composerWithColors = false
                                        composerWithFeelings = false
                                        composerWithPoll = false
                                        composerWithThread = true
                                        composerInitialCategory = "notes"
                                        showComposer = true
                                    },
                                    onDismiss = { showWelcomeBanner = false }
                                )
                            }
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

                        item(key = "composer") {
                            CampusBookComposerCard(
                                currentUserProfile = currentUserProfile,
                                onOpenComposer = { photo, colors, feelings, poll, thread, cat ->
                                    editingPostTarget = null
                                    quotingPostTarget = null
                                    composerWithPhoto = photo
                                    composerWithColors = colors
                                    composerWithFeelings = feelings
                                    composerWithPoll = poll
                                    composerWithThread = thread
                                    composerInitialCategory = cat
                                    showComposer = true
                                }
                            )
                        }

                        if (trendingTags.isNotEmpty()) {
                            item(key = "trending_buzz_strip") {
                                CampusBuzzTrendingStrip(
                                    trendingTags = trendingTags,
                                    activeTag = activeHashtagFilter,
                                    onSelectTag = { tag ->
                                        activeHashtagFilter = if (activeHashtagFilter == tag) null else tag
                                    }
                                )
                            }
                        }

                        item(key = "mode_and_category_filters") {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(feedModeOptions, key = { it.first }) { (modeKey, modeLabel) ->
                                        FilterChip(
                                            selected = feedMode == modeKey,
                                            onClick = { feedMode = modeKey },
                                            label = { Text(modeLabel) }
                                        )
                                    }
                                    if (activeHashtagFilter != null) {
                                        item(key = "clear_tag") {
                                            FilterChip(
                                                selected = true,
                                                onClick = { activeHashtagFilter = null },
                                                label = { Text("${activeHashtagFilter} ×") }
                                            )
                                        }
                                    }
                                    if (activeDeptFilter != null) {
                                        item(key = "clear_dept") {
                                            FilterChip(
                                                selected = true,
                                                onClick = { activeDeptFilter = null },
                                                label = { Text("${activeDeptFilter} ×") }
                                            )
                                        }
                                    }
                                }

                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        FilterChip(
                                            selected = selectedCategory == "all",
                                            onClick = { selectedCategory = "all" },
                                            label = { Text("সকল ক্যাটাগরি") }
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
                        }

                        if (filteredPosts.isEmpty()) {
                            item(key = "empty_feed") {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.DynamicFeed, contentDescription = null, tint = CampusClubTeal, modifier = Modifier.size(40.dp))
                                        Text(
                                            text = "এই ফিল্টারে কোনো পোস্ট পাওয়া যায়নি। নতুন পোস্ট বা পোল শেয়ার করুন!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredPosts, key = { it.id }) { post ->
                                val friendRel = friendshipByPartner[post.authorId]
                                val quickTarget = directoryUsers.firstOrNull { it.userId == post.authorId }
                                    ?: ChatUserProfile(
                                        userId = post.authorId,
                                        displayName = post.authorName.ifBlank { "শিক্ষার্থী" },
                                        departmentName = post.authorDept.ifBlank { "অনার্স শিক্ষার্থী" },
                                        yearNumber = post.authorYear,
                                        photoUrl = post.authorPhotoUrl
                                    )
                                CampusBookPostCard(
                                    post = post,
                                    currentUserId = currentUserId,
                                    canModerate = canModerate,
                                    isBookmarked = post.id in bookmarkedPostIds,
                                    friendStatus = friendRel?.status,
                                    onAuthorClick = { openAuthorPreview(post) },
                                    onQuickConnect = if (post.authorId.isNotBlank() && post.authorId != currentUserId && friendRel == null) {
                                        { onSendFriendRequest(quickTarget) }
                                    } else null,
                                    onSelectReaction = { emoji -> onReactToPost(post, emoji) },
                                    onVotePoll = { idx -> onVotePoll(post, idx) },
                                    onHashtagClick = { tag ->
                                        activeHashtagFilter = if (activeHashtagFilter == tag) null else tag
                                    },
                                    onOpenComments = { onOpenComments(post.id) },
                                    onEchoRepost = { onEchoRepost(post) },
                                    onQuotePost = {
                                        editingPostTarget = null
                                        quotingPostTarget = post
                                        composerWithPhoto = false
                                        composerWithColors = false
                                        composerWithFeelings = false
                                        composerWithPoll = false
                                        composerWithThread = false
                                        composerInitialCategory = post.category.ifBlank { "campus" }
                                        showComposer = true
                                    },
                                    onSharePost = {
                                        onSharePost(post)
                                        shareCampusPostExternally(context, post)
                                    },
                                    onToggleBookmark = { onToggleBookmarkPost(post) },
                                    onEditPost = {
                                        quotingPostTarget = null
                                        editingPostTarget = post
                                        showComposer = true
                                    },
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
                    CampusBookDiscoverTab(
                        currentUserId = currentUserId,
                        posts = posts,
                        directoryUsers = directoryUsers,
                        bookmarkedPostIds = bookmarkedPostIds,
                        canModerate = canModerate,
                        onAuthorClick = openAuthorPreview,
                        onVotePoll = onVotePoll,
                        onSelectDepartment = { dept ->
                            activeDeptFilter = dept
                            feedMode = "latest"
                            selectedTab = 0
                        },
                        onSelectHashtag = { tag ->
                            activeHashtagFilter = tag
                            feedMode = "latest"
                            selectedTab = 0
                        },
                        onMessageUser = onMessageUser,
                        onSelectReaction = onReactToPost,
                        onOpenComments = { post -> onOpenComments(post.id) },
                        onEchoRepost = onEchoRepost,
                        onQuotePost = { post ->
                            editingPostTarget = null
                            quotingPostTarget = post
                            composerWithPhoto = false
                            composerWithColors = false
                            composerWithFeelings = false
                            composerWithPoll = false
                            composerWithThread = false
                            composerInitialCategory = post.category.ifBlank { "campus" }
                            showComposer = true
                        },
                        onSharePost = { post ->
                            onSharePost(post)
                            shareCampusPostExternally(context, post)
                        },
                        onToggleBookmark = onToggleBookmarkPost,
                        onEditPost = { post ->
                            quotingPostTarget = null
                            editingPostTarget = post
                            showComposer = true
                        },
                        onTogglePin = onTogglePinPost,
                        onDeletePost = { post -> onDeletePost(post.id) },
                        onImageClick = { url, name -> lightboxImage = url to name }
                    )
                }

                2 -> {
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

                3 -> {
                    CampusBookNotificationsTab(
                        notifications = notifications,
                        onMarkRead = onMarkNotificationRead,
                        onMarkAllRead = onMarkAllNotificationsRead,
                        onOpenFriendsTab = { selectedTab = 2 },
                        onOpenFeedTab = { selectedTab = 0 }
                    )
                }

                4 -> {
                    CampusBookProfileWallTab(
                        currentUserId = currentUserId,
                        profile = currentUserProfile,
                        friendsCount = acceptedFriendsCount,
                        myPosts = myPosts,
                        savedCount = bookmarkedPostIds.size,
                        canModerate = canModerate,
                        bookmarkedPostIds = bookmarkedPostIds,
                        onEditProfile = onEditProfile,
                        onOpenComposer = {
                            editingPostTarget = null
                            quotingPostTarget = null
                            composerWithPhoto = false
                            composerWithColors = false
                            composerWithFeelings = false
                            composerWithPoll = false
                            composerWithThread = false
                            composerInitialCategory = "campus"
                            showComposer = true
                        },
                        onSelectReaction = onReactToPost,
                        onVotePoll = onVotePoll,
                        onHashtagClick = { tag ->
                            activeHashtagFilter = tag
                            selectedTab = 0
                        },
                        onOpenComments = { post -> onOpenComments(post.id) },
                        onEchoRepost = onEchoRepost,
                        onQuotePost = { post ->
                            editingPostTarget = null
                            quotingPostTarget = post
                            composerWithPhoto = false
                            composerWithColors = false
                            composerWithFeelings = false
                            composerWithPoll = false
                            composerWithThread = false
                            composerInitialCategory = post.category.ifBlank { "campus" }
                            showComposer = true
                        },
                        onSharePost = { post ->
                            onSharePost(post)
                            shareCampusPostExternally(context, post)
                        },
                        onToggleBookmark = onToggleBookmarkPost,
                        onEditPost = { post ->
                            quotingPostTarget = null
                            editingPostTarget = post
                            showComposer = true
                        },
                        onTogglePin = onTogglePinPost,
                        onDeletePost = { post -> onDeletePost(post.id) },
                        onImageClick = { url, name -> lightboxImage = url to name }
                    )
                }
            }
        }
        }
    }

    if (showComposer) {
        val editTarget = editingPostTarget
        val quoteTarget = quotingPostTarget
        CampusSocialPostComposerDialog(
            currentUserProfile = currentUserProfile,
            editingPost = editTarget,
            quotingPost = quoteTarget,
            initialStartWithPhoto = composerWithPhoto,
            initialStartWithColors = composerWithColors,
            initialStartWithFeelings = composerWithFeelings,
            initialStartWithPoll = composerWithPoll,
            initialStartWithThread = composerWithThread,
            initialCategory = composerInitialCategory,
            isSubmitting = isSubmittingPost,
            onDismiss = {
                showComposer = false
                editingPostTarget = null
                quotingPostTarget = null
            },
            onSubmitPost = { cat, txt, img, bg, feeling, pollOpts, tags, threadParts ->
                if (editTarget != null) {
                    onEditPost(editTarget.id, cat, txt, bg, feeling, tags, threadParts) {
                        showComposer = false
                        editingPostTarget = null
                    }
                } else {
                    onCreatePost(cat, txt, img, bg, feeling, pollOpts, tags, threadParts, quoteTarget) {
                        showComposer = false
                        quotingPostTarget = null
                    }
                }
            }
        )
    }

    val authorPreviewTarget = inspectingAuthorProfile
    if (authorPreviewTarget != null) {
        CampusAuthorQuickProfileSheet(
            targetUser = authorPreviewTarget,
            currentUserId = currentUserId,
            authorPosts = posts.filter { it.authorId == authorPreviewTarget.userId },
            friendship = friendshipByPartner[authorPreviewTarget.userId],
            onDismiss = { inspectingAuthorProfile = null },
            onSendFriendRequest = onSendFriendRequest,
            onAcceptFriendRequest = onAcceptFriendRequest,
            onMessageUser = onMessageUser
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

@Composable
private fun CampusDockTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) CampusClubTeal.copy(alpha = 0.14f) else Color.Transparent,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            BadgedBox(
                badge = {
                    if (badgeCount > 0) {
                        Badge(containerColor = CampusClubCoral, contentColor = Color.White) {
                            Text("$badgeCount")
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) CampusClubTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp)
                )
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selected) CampusClubTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
