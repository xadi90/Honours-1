package com.example.ui.screens.chat

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CollegeImage
import com.example.core.encodePickedImageToDataUri
import com.example.data.model.ChatUserProfile
import com.example.data.model.UserChatThread
import com.example.ui.components.EmptyStateView
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val WhatsAppHeaderTeal = Color(0xFF075E54)
private val WhatsAppAccentGreen = Color(0xFF25D366)
private val WhatsAppDarkHeader = Color(0xFF1F2C34)
internal val MessengerBlue = Color(0xFF0084FF)
internal val MessengerPurple = Color(0xFF7B2FF7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserChatListScreen(
    currentUserId: String,
    chats: List<UserChatThread>,
    directoryUsers: List<ChatUserProfile>,
    isOpeningChat: Boolean,
    onBackClick: () -> Unit,
    onOpenThread: (UserChatThread) -> Unit,
    onStartChatWithUser: (ChatUserProfile) -> Unit,
    publicGroups: List<UserChatThread> = emptyList(),
    onJoinPublicGroup: (UserChatThread) -> Unit = {},
    onCreateGroupChat: (
        groupName: String,
        groupDescription: String,
        groupPhoto: String,
        isPublic: Boolean,
        members: List<ChatUserProfile>
    ) -> Unit = { _, _, _, _, _ -> }
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateGroupDialog by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val headerColor = if (isDark) WhatsAppDarkHeader else WhatsAppHeaderTeal

    val onlineMap = remember(directoryUsers) {
        directoryUsers.associateBy { it.userId }
    }
    val onlineCount = remember(directoryUsers) { directoryUsers.count { it.isOnline } }
    val totalUnread = remember(chats, currentUserId) {
        chats.sumOf { it.myUnreadCount(currentUserId).toInt() }
    }

    val cleanQuery = searchQuery.trim().lowercase()
    val filteredChats = remember(chats, cleanQuery, currentUserId) {
        if (cleanQuery.isEmpty()) chats
        else chats.filter { thread ->
            thread.displayTitle(currentUserId).lowercase().contains(cleanQuery) ||
                thread.partnerDept(currentUserId).lowercase().contains(cleanQuery) ||
                thread.lastMessageText.lowercase().contains(cleanQuery)
        }
    }
    val myJoinedGroups = remember(filteredChats) {
        filteredChats.filter { it.isGroup }
    }
    val discoverablePublicGroups = remember(publicGroups, currentUserId, cleanQuery) {
        publicGroups.filter { group ->
            currentUserId !in group.participantIds && (
                cleanQuery.isEmpty() ||
                    group.groupName.lowercase().contains(cleanQuery) ||
                    group.groupDescription.lowercase().contains(cleanQuery)
                )
        }
    }
    val filteredUsers = remember(directoryUsers, cleanQuery) {
        if (cleanQuery.isEmpty()) directoryUsers
        else directoryUsers.filter { user ->
            user.displayName.lowercase().contains(cleanQuery) ||
                user.departmentName.lowercase().contains(cleanQuery) ||
                "year ${user.yearNumber}".contains(cleanQuery)
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(headerColor)) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "শিক্ষার্থী চ্যাট",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = if (onlineCount > 0) {
                                    "লাইভ মেসেজিং ও গ্রুপ • $onlineCount জন অনলাইন"
                                } else {
                                    "সহপাঠীদের সাথে সরাসরি ও গ্রুপ চ্যাট"
                                },
                                color = Color.White.copy(alpha = 0.84f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("chat_list_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "ফিরে যান",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showCreateGroupDialog = true },
                            enabled = !isOpeningChat,
                            modifier = Modifier.testTag("chat_create_group_button")
                        ) {
                            Icon(
                                Icons.Default.GroupAdd,
                                contentDescription = "নতুন গ্রুপ চ্যাট তৈরি",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = headerColor)
                )

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = headerColor,
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = if (selectedTab == 1) Color(0xFF60A5FA) else WhatsAppAccentGreen,
                                height = 3.dp
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.testTag("chat_tab_chats"),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text("চ্যাট", fontWeight = FontWeight.SemiBold, maxLines = 1)
                                if (totalUnread > 0) {
                                    Badge(
                                        containerColor = WhatsAppAccentGreen,
                                        contentColor = Color(0xFF062E18)
                                    ) {
                                        Text(
                                            text = if (totalUnread > 99) "99+" else "$totalUnread",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.testTag("chat_tab_groups"),
                        text = {
                            val groupTotal = myJoinedGroups.size + discoverablePublicGroups.size
                            Text(
                                text = if (groupTotal > 0) "গ্রুপ ($groupTotal)" else "গ্রুপসমূহ",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.testTag("chat_tab_directory"),
                        text = {
                            Text(
                                text = "শিক্ষার্থী (${directoryUsers.size})",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { selectedTab = 2 },
                    containerColor = WhatsAppAccentGreen,
                    contentColor = Color(0xFF062E18),
                    modifier = Modifier.testTag("chat_new_fab")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "নতুন চ্যাট শুরু করুন")
                }
            } else if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showCreateGroupDialog = true },
                    containerColor = MessengerBlue,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("chat_new_group_fab")
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = "নতুন গ্রুপ তৈরি করুন")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("নাম, গ্রুপ, বিভাগ বা মেসেজ খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_search_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = WhatsAppHeaderTeal,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "আপনার ইমেইল ও ব্যক্তিগত তথ্য গোপন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = { showCreateGroupDialog = true },
                        enabled = !isOpeningChat,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MessengerBlue.copy(alpha = 0.14f),
                            contentColor = MessengerBlue
                        ),
                        modifier = Modifier.testTag("chat_create_group_pill")
                    ) {
                        Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("নতুন গ্রুপ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    if (filteredChats.isEmpty() && directoryUsers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            EmptyStateView(
                                icon = Icons.AutoMirrored.Filled.Chat,
                                title = "এখনো কোনো কথোপকথন নেই",
                                message = "'গ্রুপসমূহ' ট্যাব থেকে মেসেঞ্জার স্টাইলের গ্রুপ তৈরি করুন অথবা 'শিক্ষার্থী' ট্যাব থেকে চ্যাট শুরু করুন।",
                                actionLabel = "নতুন গ্রুপ তৈরি করুন",
                                onActionClick = { showCreateGroupDialog = true },
                                modifier = Modifier.widthIn(max = 540.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                                .align(Alignment.CenterHorizontally)
                                .testTag("chat_threads_list"),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            // Messenger-style Active Now & Quick Group Story Strip
                            if (cleanQuery.isEmpty()) {
                                item {
                                    MessengerActiveStrip(
                                        directoryUsers = directoryUsers,
                                        enabled = !isOpeningChat,
                                        onCreateGroupClick = { showCreateGroupDialog = true },
                                        onUserClick = onStartChatWithUser
                                    )
                                }
                            }

                            if (filteredChats.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        icon = Icons.AutoMirrored.Filled.Chat,
                                        title = "এখনো কোনো কথোপকথন নেই",
                                        message = "'শিক্ষার্থী' ট্যাব থেকে সহপাঠীকে বেছে নিন অথবা 'গ্রুপসমূহ' থেকে নতুন গ্রুপ তৈরি/জয়েন করুন।",
                                        actionLabel = "গ্রুপসমূহ দেখুন",
                                        onActionClick = { selectedTab = 1 },
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            } else {
                                items(filteredChats, key = { it.id }) { thread ->
                                    val partnerProfile = if (thread.isGroup) null else onlineMap[thread.partnerUid(currentUserId)]
                                    ChatThreadListItem(
                                        currentUserId = currentUserId,
                                        thread = thread,
                                        isPartnerOnline = partnerProfile?.isOnline == true,
                                        onClick = { onOpenThread(thread) }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 78.dp, end = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .align(Alignment.CenterHorizontally)
                            .testTag("chat_groups_hub_list"),
                        contentPadding = PaddingValues(start = 14.dp, top = 6.dp, end = 14.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Messenger Group Creation Banner
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Brush.linearGradient(listOf(MessengerBlue, MessengerPurple)))
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier.size(46.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.Groups,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "মেসেঞ্জার স্টাডি গ্রুপ",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "নিজের গ্রুপ তৈরি করুন অথবা পাবলিক গ্রুপে ১-ট্যাপে জয়েন করে সবাই মিলে চ্যাট করুন।",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.9f)
                                            )
                                        }
                                        Button(
                                            onClick = { showCreateGroupDialog = true },
                                            enabled = !isOpeningChat,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.White,
                                                contentColor = MessengerBlue
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("chat_groups_banner_create_button")
                                        ) {
                                            Text("তৈরি", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (myJoinedGroups.isNotEmpty()) {
                            item {
                                Text(
                                    text = "আমার গ্রুপসমূহ (${myJoinedGroups.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MessengerBlue,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(myJoinedGroups, key = { "my_${it.id}" }) { group ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    ChatThreadListItem(
                                        currentUserId = currentUserId,
                                        thread = group,
                                        isPartnerOnline = false,
                                        onClick = { onOpenThread(group) }
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                text = "পাবলিক ও ওপেন গ্রুপ (${discoverablePublicGroups.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }

                        if (discoverablePublicGroups.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (myJoinedGroups.isEmpty()) {
                                                "এখনো কোনো পাবলিক গ্রুপ তৈরি হয়নি। প্রথম পাবলিক স্টাডি গ্রুপটি আপনি তৈরি করুন!"
                                            } else {
                                                "নতুন কোনো জয়েন-যোগ্য পাবলিক গ্রুপ নেই। চাইলে নতুন একটি গ্রুপ খুলতে পারেন।"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        FilledTonalButton(
                                            onClick = { showCreateGroupDialog = true },
                                            enabled = !isOpeningChat
                                        ) {
                                            Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("নতুন পাবলিক গ্রুপ খুলুন")
                                        }
                                    }
                                }
                            }
                        } else {
                            items(discoverablePublicGroups, key = { "pub_${it.id}" }) { group ->
                                PublicGroupDiscoverCard(
                                    group = group,
                                    enabled = !isOpeningChat,
                                    onJoinClick = { onJoinPublicGroup(group) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (filteredUsers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            EmptyStateView(
                                icon = Icons.Default.PersonSearch,
                                title = "কোনো শিক্ষার্থী পাওয়া যায়নি",
                                message = "অন্য শিক্ষার্থীরা অ্যাপে প্রবেশ করলে এখানে তাঁদের নাম দেখা যাবে।",
                                modifier = Modifier.widthIn(max = 540.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                                .align(Alignment.CenterHorizontally)
                                .testTag("chat_directory_list"),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filteredUsers, key = { it.userId }) { user ->
                                ChatDirectoryUserRow(
                                    user = user,
                                    enabled = !isOpeningChat,
                                    onClick = { onStartChatWithUser(user) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 78.dp, end = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateGroupDialog) {
        CreateGroupChatDialog(
            directoryUsers = directoryUsers,
            onDismiss = { showCreateGroupDialog = false },
            onCreateGroup = { groupName, groupDesc, groupPhoto, isPublic, members ->
                showCreateGroupDialog = false
                onCreateGroupChat(groupName, groupDesc, groupPhoto, isPublic, members)
            }
        )
    }
}

@Composable
private fun MessengerActiveStrip(
    directoryUsers: List<ChatUserProfile>,
    enabled: Boolean,
    onCreateGroupClick: () -> Unit,
    onUserClick: (ChatUserProfile) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .clickable(enabled = enabled, onClick = onCreateGroupClick)
                    .testTag("chat_quick_create_group_story")
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(MessengerBlue, MessengerPurple))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.GroupAdd,
                        contentDescription = "নতুন গ্রুপ",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "নতুন গ্রুপ",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MessengerBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        items(directoryUsers.take(15), key = { "story_${it.userId}" }) { user ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .clickable(enabled = enabled) { onUserClick(user) }
            ) {
                ChatAvatar(
                    name = user.displayName,
                    photoUrl = user.photoUrl,
                    isOnline = user.isOnline,
                    sizeDp = 54
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = user.displayName.substringBefore(" ").ifBlank { "Student" },
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PublicGroupDiscoverCard(
    group: UserChatThread,
    enabled: Boolean,
    onJoinClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MessengerBlue.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_public_group_${group.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GroupChatAvatar(photoUrl = group.groupPhoto, sizeDp = 52)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = group.groupName.ifBlank { "শিক্ষার্থী গ্রুপ" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (group.groupDescription.isNotBlank()) {
                    Text(
                        text = group.groupDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = MessengerBlue, modifier = Modifier.size(13.dp))
                    Text(
                        text = "পাবলিক গ্রুপ • ${group.participantIds.size} জন সদস্য",
                        style = MaterialTheme.typography.labelSmall,
                        color = MessengerBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Button(
                onClick = onJoinClick,
                enabled = enabled,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.testTag("chat_join_group_${group.id}")
            ) {
                Text("জয়েন", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CreateGroupChatDialog(
    directoryUsers: List<ChatUserProfile>,
    onDismiss: () -> Unit,
    onCreateGroup: (
        groupName: String,
        groupDescription: String,
        groupPhoto: String,
        isPublic: Boolean,
        members: List<ChatUserProfile>
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var groupName by remember { mutableStateOf("") }
    var groupDescription by remember { mutableStateOf("") }
    var groupPhoto by remember { mutableStateOf("") }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var isPublic by remember { mutableStateOf(true) }
    var memberQuery by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<String>() }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessingPhoto = true
                encodePickedImageToDataUri(context, uri)
                    .onSuccess { groupPhoto = it }
                isProcessingPhoto = false
            }
        }
    }

    val matchingUsers = remember(directoryUsers, memberQuery) {
        val q = memberQuery.trim().lowercase()
        if (q.isEmpty()) directoryUsers
        else directoryUsers.filter {
            it.displayName.lowercase().contains(q) || it.departmentName.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 520.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = MessengerBlue)
                Text("নতুন মেসেঞ্জার গ্রুপ", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MessengerBlue.copy(alpha = 0.14f))
                            .clickable(enabled = !isProcessingPhoto) {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .testTag("chat_group_photo_picker"),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isProcessingPhoto -> CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            groupPhoto.isNotBlank() -> CollegeImage(
                                imageSource = groupPhoto,
                                contentDescription = "গ্রুপ ছবি",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            else -> Icon(Icons.Default.AddAPhoto, contentDescription = "গ্রুপ ছবি দিন", tint = MessengerBlue)
                        }
                    }

                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("গ্রুপের নাম *") },
                        placeholder = { Text("যেমন: রাষ্ট্রবিজ্ঞান স্টাডি গ্রুপ") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_group_name_input")
                    )
                }

                OutlinedTextField(
                    value = groupDescription,
                    onValueChange = { groupDescription = it },
                    label = { Text("গ্রুপ সম্পর্কে (ঐচ্ছিক)") },
                    placeholder = { Text("নোটস, ক্লাস আলোচনা বা প্রশ্নোত্তর...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_group_desc_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isPublic,
                        onClick = { isPublic = true },
                        leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("পাবলিক গ্রুপ", maxLines = 1) }
                    )
                    FilterChip(
                        selected = !isPublic,
                        onClick = { isPublic = false },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("প্রাইভেট", maxLines = 1) }
                    )
                }

                if (directoryUsers.isNotEmpty()) {
                    if (directoryUsers.size > 4) {
                        OutlinedTextField(
                            value = memberQuery,
                            onValueChange = { memberQuery = it },
                            placeholder = { Text("সহপাঠী খুঁজুন...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = "সহপাঠী যোগ করুন (ঐচ্ছিক • ${selectedIds.size} জন)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MessengerBlue
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        matchingUsers.forEach { user ->
                            val isSelected = user.userId in selectedIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelected) selectedIds.remove(user.userId)
                                        else selectedIds.add(user.userId)
                                    }
                                    .padding(vertical = 4.dp)
                                    .testTag("chat_group_member_${user.userId}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            if (user.userId !in selectedIds) selectedIds.add(user.userId)
                                        } else {
                                            selectedIds.remove(user.userId)
                                        }
                                    }
                                )
                                ChatAvatar(
                                    name = user.displayName,
                                    photoUrl = user.photoUrl,
                                    isOnline = user.isOnline,
                                    sizeDp = 34
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = user.displayName.ifBlank { "NU Student" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${user.departmentName.ifBlank { "অনার্স" }} • Year ${user.yearNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "আপনি এখনই গ্রুপটি তৈরি করতে পারবেন — পরে সহপাঠীরা পাবলিক গ্রুপ থেকে জয়েন করতে পারবেন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosen = directoryUsers.filter { it.userId in selectedIds }
                    onCreateGroup(
                        groupName.trim(),
                        groupDescription.trim(),
                        groupPhoto,
                        isPublic,
                        chosen
                    )
                },
                enabled = groupName.trim().isNotEmpty() && !isProcessingPhoto,
                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue),
                modifier = Modifier.testTag("chat_group_create_confirm_button")
            ) {
                Text("গ্রুপ তৈরি করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
private fun ChatThreadListItem(
    currentUserId: String,
    thread: UserChatThread,
    isPartnerOnline: Boolean,
    onClick: () -> Unit
) {
    val displayTitle = thread.displayTitle(currentUserId)
    val partnerPhoto = thread.partnerPhoto(currentUserId)
    val unreadCount = thread.myUnreadCount(currentUserId)
    val typingLabel = thread.typingDisplayText(currentUserId)
    val isMineLast = thread.lastMessageSenderId == currentUserId

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("chat_thread_${thread.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (thread.isGroup) {
            GroupChatAvatar(photoUrl = thread.groupPhoto, sizeDp = 52)
        } else {
            ChatAvatar(
                name = displayTitle,
                photoUrl = partnerPhoto,
                isOnline = isPartnerOnline,
                sizeDp = 52
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (thread.isGroup) {
                        Surface(
                            color = MessengerBlue.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${if (thread.isPublic) "পাবলিক " else ""}গ্রুপ (${thread.participantIds.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MessengerBlue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatChatListTime(thread.lastMessageAt ?: thread.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unreadCount > 0) WhatsAppAccentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (typingLabel != null) {
                        Text(
                            text = typingLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = WhatsAppAccentGreen,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    } else {
                        if (!thread.isGroup && isMineLast && thread.lastMessageText.isNotBlank()) {
                            val partnerUnread = thread.unreadCounts[thread.partnerUid(currentUserId)] ?: 0L
                            Icon(
                                imageVector = if (partnerUnread == 0L) Icons.Default.DoneAll else Icons.Default.Done,
                                contentDescription = null,
                                tint = if (partnerUnread == 0L) Color(0xFF34B7F1) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        val previewLine = when {
                            thread.lastMessageText.isBlank() -> "কথোপকথন শুরু করতে ট্যাপ করুন"
                            thread.isGroup && thread.lastMessageSenderName.isNotBlank() && thread.lastMessageSenderId != currentUserId ->
                                "${thread.lastMessageSenderName.substringBefore(" ")}: ${thread.lastMessageText}"
                            else -> thread.lastMessageText
                        }
                        Text(
                            text = previewLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (unreadCount > 0) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (unreadCount > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(WhatsAppAccentGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (unreadCount > 99) "99+" else "$unreadCount",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF062E18)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatDirectoryUserRow(
    user: ChatUserProfile,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("chat_user_${user.userId}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ChatAvatar(
            name = user.displayName,
            photoUrl = user.photoUrl,
            isOnline = user.isOnline,
            sizeDp = 50
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = user.displayName.ifBlank { "NU Student" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append(user.departmentName.ifBlank { "অনার্স শিক্ষার্থী" })
                    append(" • Year ${user.yearNumber}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (user.isOnline) "● অনলাইন" else formatLastSeen(user.lastSeenAt),
                style = MaterialTheme.typography.labelSmall,
                color = if (user.isOnline) WhatsAppAccentGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WhatsAppHeaderTeal,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text("চ্যাট", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun GroupChatAvatar(
    photoUrl: String = "",
    sizeDp: Int = 46
) {
    if (photoUrl.isNotBlank()) {
        CollegeImage(
            imageSource = photoUrl,
            contentDescription = "গ্রুপ চ্যাট ছবি",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(MessengerBlue, MessengerPurple))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Groups,
                contentDescription = "গ্রুপ চ্যাট",
                tint = Color.White,
                modifier = Modifier.size((sizeDp * 0.56f).dp)
            )
        }
    }
}

@Composable
internal fun ChatAvatar(
    name: String,
    photoUrl: String,
    isOnline: Boolean,
    sizeDp: Int = 46
) {
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "NU" }
    }
    val palette = remember {
        listOf(
            Color(0xFF0F766E),
            Color(0xFF1D4ED8),
            Color(0xFF7C3AED),
            Color(0xFFB45309),
            Color(0xFF047857)
        )
    }
    val avatarBg = palette[(name.hashCode().let { if (it < 0) -it else it }) % palette.size]

    Box(modifier = Modifier.size(sizeDp.dp)) {
        if (photoUrl.isNotBlank()) {
            CollegeImage(
                imageSource = photoUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
        if (isOnline) {
            Box(
                modifier = Modifier
                    .size((sizeDp * 0.28f).dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(WhatsAppAccentGreen)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }
    }
}

internal fun formatChatListTime(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return ""
    val msgCal = Calendar.getInstance().apply { time = date }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        msgCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            msgCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) ->
            SimpleDateFormat("h:mm a", Locale.ENGLISH).format(date)
        msgCal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
            msgCal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) ->
            "গতকাল"
        else -> SimpleDateFormat("dd MMM", Locale.ENGLISH).format(date)
    }
}

internal fun formatLastSeen(timestamp: Timestamp?): String {
    timestamp?.toDate() ?: return "অফলাইন"
    return "সর্বশেষ সক্রিয়: ${formatChatListTime(timestamp)}"
}
