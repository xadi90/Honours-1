package com.example.ui.screens.chat

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.core.CollegeImage
import com.example.core.VoicePlayerController
import com.example.core.VoiceRecorderManager
import com.example.core.formatAudioDuration
import com.example.core.formatBlockRemainingTime
import com.example.data.model.ChatBlockStatus
import com.example.data.model.ChatUserProfile
import com.example.data.model.UserChatMessage
import com.example.data.model.UserChatThread
import com.google.firebase.Timestamp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

private val RoomHeaderLight = Color(0xFF075E54)
private val RoomHeaderDark = Color(0xFF1F2C34)
private val RoomBgLight = Color(0xFFEFEAE2)
private val RoomBgDark = Color(0xFF0B141A)
private val MessengerHeaderLight = Color(0xFF0084FF)
private val MessengerHeaderDark = Color(0xFF182234)
private val MessengerBgLight = Color(0xFFF3F6FB)
private val MessengerBgDark = Color(0xFF0D1420)
private val MessengerBubbleOut = Color(0xFF0084FF)
private val BubbleOutLight = Color(0xFFD9FDD3)
private val BubbleOutDark = Color(0xFF005C4B)
private val BubbleInLight = Color(0xFFFFFFFF)
private val BubbleInDark = Color(0xFF1F2C34)
private val TickBlue = Color(0xFF34B7F1)
private val SendGreen = Color(0xFF00A884)
private val RecordRed = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserChatRoomScreen(
    currentUserId: String,
    thread: UserChatThread?,
    partnerProfile: ChatUserProfile?,
    messages: List<UserChatMessage>,
    replyingTo: UserChatMessage?,
    pendingImageDataUri: String?,
    isProcessingImage: Boolean,
    isSending: Boolean,
    onBackClick: () -> Unit,
    onComposerTextChanged: (String) -> Unit,
    onAttachPhotoUri: (Uri) -> Unit,
    onClearPendingPhoto: () -> Unit,
    onSelectReply: (UserChatMessage?) -> Unit,
    onSendMessage: (String) -> Unit,
    onMarkRead: () -> Unit,
    onDeleteMessageForAll: (String) -> Unit,
    onToggleBlock: () -> Unit,
    onReportUser: (reason: String, details: String) -> Unit,
    directoryUsers: List<ChatUserProfile> = emptyList(),
    myChatBlock: ChatBlockStatus? = null,
    onSendVoiceMessage: (audioDataUri: String, durationSec: Long) -> Unit = { _, _ -> },
    onAddGroupMembers: (List<ChatUserProfile>) -> Unit = {},
    onLeaveGroup: () -> Unit = {},
    onReportSpecificUser: ((targetUid: String, targetName: String, reason: String, details: String) -> Unit)? = null,
    onToggleReaction: (UserChatMessage, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isGroup = thread?.isGroup == true
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val headerColor = when {
        isGroup && isDark -> MessengerHeaderDark
        isGroup -> MessengerHeaderLight
        isDark -> RoomHeaderDark
        else -> RoomHeaderLight
    }
    val chatBgColor = when {
        isGroup && isDark -> MessengerBgDark
        isGroup -> MessengerBgLight
        isDark -> RoomBgDark
        else -> RoomBgLight
    }
    val accentColor = if (isGroup) MessengerHeaderLight else SendGreen

    val roomTitle = thread?.displayTitle(currentUserId).orEmpty().ifBlank { "NU Student" }
    val partnerUid = if (isGroup) "" else thread?.partnerUid(currentUserId).orEmpty()
    val partnerName = if (isGroup) {
        roomTitle
    } else {
        partnerProfile?.displayName?.takeIf { it.isNotBlank() }
            ?: thread?.partnerName(currentUserId).orEmpty().ifBlank { "NU Student" }
    }
    val partnerPhoto = partnerProfile?.photoUrl?.takeIf { it.isNotBlank() }
        ?: thread?.partnerPhoto(currentUserId).orEmpty()
    val isPartnerOnline = !isGroup && partnerProfile?.isOnline == true
    val typingStatusText = thread?.typingDisplayText(currentUserId)
    val isPartnerTyping = typingStatusText != null

    val blockedBy = thread?.blockedBy.orEmpty()
    val isBlockedByMe = !isGroup && currentUserId in blockedBy
    val isAnyThreadBlocked = !isGroup && blockedBy.isNotEmpty()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(myChatBlock) {
        while (myChatBlock?.isCurrentlyBlocked() == true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
        nowMs = System.currentTimeMillis()
    }
    val isGloballyBlocked = myChatBlock?.isCurrentlyBlocked(nowMs) == true
    val globalBlockRemainingMs = myChatBlock?.remainingMillis(nowMs) ?: 0L
    val isComposerDisabled = isAnyThreadBlocked || isGloballyBlocked

    var messageText by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    var selectedMessageForMenu by remember { mutableStateOf<UserChatMessage?>(null) }
    var zoomedImageSource by remember { mutableStateOf<String?>(null) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportTargetOverride by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showGroupInfoDialog by remember { mutableStateOf(false) }
    var showAddMembersDialog by remember { mutableStateOf(false) }
    var showLeaveGroupConfirm by remember { mutableStateOf(false) }

    // Voice Recording & Playback state
    val recorderManager = remember(context) { VoiceRecorderManager(context.applicationContext) }
    val playerController = remember(context) { VoicePlayerController(context.applicationContext) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableLongStateOf(0L) }
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }
    var playingMessageId by remember { mutableStateOf<String?>(null) }
    var isAudioPlaying by remember { mutableStateOf(false) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        onDispose {
            recorderManager.cancelRecording()
            playerController.stop()
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0L
            while (isRecording && recordingSeconds < 58L) {
                delay(1000L)
                recordingSeconds += 1L
            }
            if (isRecording && recordingSeconds >= 58L) {
                isRecording = false
                recorderManager.stopAndEncode()
                    .onSuccess { (dataUri, dur) -> onSendVoiceMessage(dataUri, dur) }
                    .onFailure { voiceStatusMessage = it.localizedMessage ?: "ভয়েস রেকর্ড পাঠানো যায়নি।" }
            }
        } else {
            recordingSeconds = 0L
        }
    }

    LaunchedEffect(playingMessageId, isAudioPlaying) {
        while (playingMessageId != null && isAudioPlaying) {
            playbackProgress = playerController.currentProgressFraction()
            delay(180L)
        }
        if (playingMessageId == null) {
            playbackProgress = 0f
        }
    }

    val startVoiceRecording: () -> Unit = {
        playerController.stop()
        playingMessageId = null
        isAudioPlaying = false
        voiceStatusMessage = null
        recorderManager.startRecording()
            .onSuccess { isRecording = true }
            .onFailure { err ->
                isRecording = false
                voiceStatusMessage = err.localizedMessage ?: "মাইক্রোফোন চালু করা যায়নি।"
            }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecording()
        } else {
            voiceStatusMessage = "ভয়েস মেসেজ পাঠাতে মাইক্রোফোন (RECORD_AUDIO) অনুমতি প্রয়োজন।"
        }
    }

    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onAttachPhotoUri(uri)
        }
    }

    LaunchedEffect(messages.size, thread?.id) {
        onMarkRead()
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = 76.dp,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = if (isGroup) {
                                Modifier.clickable { showGroupInfoDialog = true }
                            } else {
                                Modifier
                            }
                        ) {
                            if (isGroup) {
                                GroupChatAvatar(photoUrl = thread?.groupPhoto.orEmpty(), sizeDp = 38)
                            } else {
                                ChatAvatar(
                                    name = partnerName,
                                    photoUrl = partnerPhoto,
                                    isOnline = isPartnerOnline,
                                    sizeDp = 38
                                )
                            }
                        }
                        Column {
                            Text(
                                text = partnerName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("chat_room_partner_name")
                            )
                            Text(
                                text = when {
                                    isPartnerTyping -> typingStatusText ?: "টাইপ করছে..."
                                    isGroup -> {
                                        val scopeLabel = if (thread?.isPublic == true) "পাবলিক গ্রুপ" else "প্রাইভেট গ্রুপ"
                                        "$scopeLabel • ${thread?.participantIds?.size ?: 0} জন সদস্য"
                                    }
                                    isPartnerOnline -> "অনলাইন"
                                    else -> formatLastSeen(partnerProfile?.lastSeenAt)
                                },
                                color = if (isPartnerTyping) Color(0xFF69F0AE) else Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isPartnerTyping) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .then(
                                        if (isGroup) Modifier.clickable { showGroupInfoDialog = true }
                                        else Modifier
                                    )
                                    .testTag("chat_room_status_text")
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("chat_room_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("chat_room_menu_button")
                        ) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "চ্যাট মেনু",
                                tint = Color.White
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            if (isGroup) {
                                DropdownMenuItem(
                                    text = { Text("গ্রুপের সদস্য ও তথ্য") },
                                    leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        showGroupInfoDialog = true
                                    }
                                )
                                if (thread?.createdBy == currentUserId || thread?.isPublic == true) {
                                    DropdownMenuItem(
                                        text = { Text("নতুন সদস্য যোগ করুন") },
                                        leadingIcon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            showAddMembersDialog = true
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("গ্রুপ ছেড়ে যান", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ExitToApp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showLeaveGroupConfirm = true
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text(if (isBlockedByMe) "আনব্লক করুন" else "ব্লক করুন") },
                                    leadingIcon = { Icon(Icons.Default.Block, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onToggleBlock()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("রিপোর্ট করুন") },
                                    leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        reportTargetOverride = null
                                        showReportDialog = true
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = headerColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(chatBgColor)
                .imePadding()
        ) {
            if (isGloballyBlocked) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_admin_block_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "⛔ অ্যাডমিন আপনাকে সাময়িকভাবে চ্যাট থেকে ব্লক করেছেন।",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "বাকি সময়: ${formatBlockRemainingTime(globalBlockRemainingMs)}" +
                                myChatBlock?.reason?.takeIf { it.isNotBlank() }?.let { " • কারণ: $it" }.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else if (isAnyThreadBlocked) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_blocked_banner")
                ) {
                    Text(
                        text = if (isBlockedByMe) {
                            "আপনি এই ব্যবহারকারীকে ব্লক করেছেন। বার্তা পাঠাতে আনব্লক করুন।"
                        } else {
                            "এই কথোপকথনে বার্তা পাঠানো আপাতত বন্ধ রয়েছে।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            if (!voiceStatusMessage.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = voiceStatusMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { voiceStatusMessage = null },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 1.dp
                        ) {
                            Text(
                                text = if (isGroup) {
                                    "👥 '$partnerName' গ্রুপে সবাইকে স্বাগতম! টেক্সট, ছবি বা ভয়েস মেসেজে আলোচনা শুরু করুন।"
                                } else {
                                    "👋 $partnerName-কে হাই বলুন এবং পড়াশোনা, নোটস বা ভয়েস মেসেজে আলোচনা শুরু করুন!"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 820.dp)
                            .align(Alignment.Center)
                            .testTag("chat_messages_list"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(messages, key = { idx, msg -> msg.id.ifBlank { "msg_$idx" } }) { index, msg ->
                            val currentDay = dayKey(msg.createdAt)
                            val prevDay = if (index > 0) dayKey(messages[index - 1].createdAt) else ""
                            if (currentDay.isNotEmpty() && currentDay != prevDay) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        color = if (isDark) Color(0xFF182229) else Color(0xFFE1F3FB),
                                        shape = RoundedCornerShape(10.dp),
                                        shadowElevation = 0.5.dp
                                    ) {
                                        Text(
                                            text = currentDay,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            val isMine = msg.senderId == currentUserId
                            val isReadByPartner = if (isGroup) {
                                msg.readBy.any { it != currentUserId }
                            } else {
                                partnerUid.isNotBlank() && partnerUid in msg.readBy
                            }
                            val isThisVoicePlaying = playingMessageId == msg.id && isAudioPlaying
                            ChatBubbleRow(
                                message = msg,
                                currentUserId = currentUserId,
                                isGroup = isGroup,
                                isMine = isMine,
                                isReadByPartner = isReadByPartner,
                                isDark = isDark,
                                accentColor = accentColor,
                                isVoicePlaying = isThisVoicePlaying,
                                voiceProgress = if (playingMessageId == msg.id) playbackProgress else 0f,
                                onToggleVoicePlay = {
                                    playerController.togglePlay(
                                        messageId = msg.id,
                                        audioDataUri = msg.audioUrl,
                                        onStateChanged = { id, playing ->
                                            playingMessageId = id
                                            isAudioPlaying = playing
                                            if (id == null) playbackProgress = 0f
                                        },
                                        onError = { errMsg -> voiceStatusMessage = errMsg }
                                    )
                                },
                                onBubbleLongOrTap = {
                                    if (!msg.deletedForAll) selectedMessageForMenu = msg
                                },
                                onToggleReaction = { emoji -> onToggleReaction(msg, emoji) },
                                onImageClick = { src -> zoomedImageSource = src }
                            )
                        }
                    }
                }
            }

            // Reply Quote Preview
            if (replyingTo != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_reply_preview")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(36.dp)
                                .background(accentColor, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = replyingTo.senderName.ifBlank { "উত্তর" },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Text(
                                text = when {
                                    replyingTo.text.isNotBlank() -> replyingTo.text
                                    replyingTo.audioUrl.isNotBlank() ->
                                        "🎤 ভয়েস মেসেজ (${formatAudioDuration(replyingTo.audioDurationSec)})"
                                    else -> "📷 ছবি"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onSelectReply(null) }) {
                            Icon(Icons.Default.Close, contentDescription = "বাতিল করুন")
                        }
                    }
                }
            }

            // Pending Photo Preview
            if (!pendingImageDataUri.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_pending_image_preview")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CollegeImage(
                            imageSource = pendingImageDataUri,
                            contentDescription = "পাঠানোর জন্য নির্বাচিত ছবি",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Text(
                            text = "ছবি পাঠানো হবে (সাথে বার্তা লিখতে পারেন)",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onClearPendingPhoto) {
                            Icon(Icons.Default.Close, contentDescription = "ছবি সরান")
                        }
                    }
                }
            }

            // WhatsApp-style Bottom Composer (Text/Photo OR Active Voice Recording Bar)
            if (isRecording) {
                val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
                val pulseColor by pulseTransition.animateColor(
                    initialValue = RecordRed,
                    targetValue = RecordRed.copy(alpha = 0.35f),
                    animationSpec = infiniteRepeatable(
                        animation = tween(650),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse_dot"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("chat_voice_recording_bar"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = if (isDark) Color(0xFF1F2C34) else Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(pulseColor)
                            )
                            Text(
                                text = "ভয়েস রেকর্ড হচ্ছে • ${formatAudioDuration(recordingSeconds)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = RecordRed,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    isRecording = false
                                    recorderManager.cancelRecording()
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("chat_voice_cancel_button")
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "রেকর্ডিং বাতিল করুন",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            isRecording = false
                            scope.launch {
                                recorderManager.stopAndEncode()
                                    .onSuccess { (dataUri, dur) -> onSendVoiceMessage(dataUri, dur) }
                                    .onFailure { err ->
                                        voiceStatusMessage = err.localizedMessage ?: "ভয়েস রেকর্ড সংরক্ষণ করা যায়নি।"
                                    }
                            }
                        },
                        shape = CircleShape,
                        color = accentColor,
                        contentColor = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_voice_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = "ভয়েস পাঠান",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = if (isDark) Color(0xFF1F2C34) else Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !isProcessingImage && !isComposerDisabled,
                                modifier = Modifier.testTag("chat_attach_image_button")
                            ) {
                                if (isProcessingImage) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        Icons.Default.AddPhotoAlternate,
                                        contentDescription = "ছবি যোগ করুন",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                if (messageText.isEmpty()) {
                                    Text(
                                        text = when {
                                            isGloballyBlocked -> "অ্যাডমিন সাময়িক ব্লক করেছেন"
                                            isAnyThreadBlocked -> "বার্তা পাঠানো বন্ধ"
                                            else -> "বার্তা লিখুন..."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BasicTextField(
                                    value = messageText,
                                    onValueChange = { updated ->
                                        messageText = updated
                                        onComposerTextChanged(updated)
                                    },
                                    enabled = !isComposerDisabled,
                                    maxLines = 5,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (isDark) Color.White else Color(0xFF111B21)
                                    ),
                                    cursorBrush = SolidColor(accentColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("chat_message_input")
                                )
                            }
                        }
                    }

                    val hasTextOrImage = messageText.isNotBlank() || !pendingImageDataUri.isNullOrBlank()
                    val canSend = !isComposerDisabled && !isSending && !isProcessingImage && hasTextOrImage

                    if (hasTextOrImage) {
                        Surface(
                            onClick = {
                                if (canSend) {
                                    val toSend = messageText
                                    messageText = ""
                                    onSendMessage(toSend)
                                }
                            },
                            enabled = canSend,
                            shape = CircleShape,
                            color = if (canSend) accentColor else accentColor.copy(alpha = 0.45f),
                            contentColor = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isSending) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "পাঠান",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        val canRecordVoice = !isComposerDisabled && !isSending && !isProcessingImage
                        Surface(
                            onClick = {
                                if (canRecordVoice) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        startVoiceRecording()
                                    } else {
                                        recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            enabled = canRecordVoice,
                            shape = CircleShape,
                            color = if (canRecordVoice) accentColor else accentColor.copy(alpha = 0.45f),
                            contentColor = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_record_voice_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isSending) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Mic,
                                        contentDescription = "ভয়েস রেকর্ড করুন",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedMessageForMenu?.let { target ->
        val isMine = target.senderId == currentUserId
        val reactionChoices = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")
        val myCurrentReaction = target.reactions[currentUserId]
        AlertDialog(
            onDismissRequest = { selectedMessageForMenu = null },
            title = { Text("বার্তা অপশন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            reactionChoices.forEach { emoji ->
                                val isSelected = myCurrentReaction == emoji
                                Surface(
                                    onClick = {
                                        selectedMessageForMenu = null
                                        onToggleReaction(target, emoji)
                                    },
                                    shape = CircleShape,
                                    color = if (isSelected) accentColor.copy(alpha = 0.22f) else Color.Transparent,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("chat_reaction_picker_$emoji")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = emoji, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            selectedMessageForMenu = null
                            onSelectReply(target)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null)
                            Text("উত্তর দিন (Reply)")
                        }
                    }
                    if (target.text.isNotBlank()) {
                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(target.text))
                                selectedMessageForMenu = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null)
                                Text("কপি করুন (Copy)")
                            }
                        }
                    }
                    if (!isMine && target.senderId.isNotBlank() && onReportSpecificUser != null) {
                        TextButton(
                            onClick = {
                                selectedMessageForMenu = null
                                reportTargetOverride = target.senderId to target.senderName.ifBlank { "শিক্ষার্থী" }
                                showReportDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_report_sender_option")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    "এই ব্যবহারকারীকে রিপোর্ট করুন",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    if (isMine && target.id.isNotBlank()) {
                        TextButton(
                            onClick = {
                                selectedMessageForMenu = null
                                onDeleteMessageForAll(target.id)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    "সবার জন্য মুছে ফেলুন",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedMessageForMenu = null }) {
                    Text("বন্ধ করুন")
                }
            }
        )
    }

    zoomedImageSource?.let { imgSrc ->
        Dialog(
            onDismissRequest = { zoomedImageSource = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .clickable { zoomedImageSource = null },
                contentAlignment = Alignment.Center
            ) {
                CollegeImage(
                    imageSource = imgSrc,
                    contentDescription = "পূর্ণ ছবি",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                IconButton(
                    onClick = { zoomedImageSource = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                }
            }
        }
    }

    if (showReportDialog) {
        var reportReason by remember { mutableStateOf("অশোভন বা অপ্রাসঙ্গিক আচরণ") }
        var reportDetails by remember { mutableStateOf("") }
        val targetLabel = reportTargetOverride?.second ?: partnerName
        AlertDialog(
            onDismissRequest = {
                showReportDialog = false
                reportTargetOverride = null
            },
            title = { Text("রিপোর্ট করুন ($targetLabel)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("কারণ") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it },
                        label = { Text("বিস্তারিত বিবরণ (ঐচ্ছিক)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val specific = reportTargetOverride
                        if (specific != null && onReportSpecificUser != null) {
                            onReportSpecificUser(specific.first, specific.second, reportReason, reportDetails)
                        } else {
                            onReportUser(reportReason, reportDetails)
                        }
                        showReportDialog = false
                        reportTargetOverride = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("রিপোর্ট জমা দিন")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showReportDialog = false
                    reportTargetOverride = null
                }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (showGroupInfoDialog && thread != null) {
        val participants = thread.participantIds
        val canInviteMembers = thread.createdBy == currentUserId || thread.isPublic
        AlertDialog(
            onDismissRequest = { showGroupInfoDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GroupChatAvatar(photoUrl = thread.groupPhoto, sizeDp = 42)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = thread.displayTitle(currentUserId),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (thread.isPublic) Icons.Default.Public else Icons.Default.Lock,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (thread.isPublic) "পাবলিক মেসেঞ্জার গ্রুপ" else "প্রাইভেট মেসেঞ্জার গ্রুপ",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (thread.groupDescription.isNotBlank()) {
                        Surface(
                            color = accentColor.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = thread.groupDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Text(
                        text = "গ্রুপ সদস্য (${participants.size} জন)",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 240.dp)) {
                        items(participants, key = { it }) { uid ->
                            val memberName = thread.participantNames[uid]?.takeIf { it.isNotBlank() } ?: "NU Student"
                            val memberDept = thread.participantDepts[uid].orEmpty()
                            val memberPhoto = thread.participantPhotos[uid].orEmpty()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ChatAvatar(
                                    name = memberName,
                                    photoUrl = memberPhoto,
                                    isOnline = uid == currentUserId,
                                    sizeDp = 36
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (uid == currentUserId) "$memberName (আপনি)" else memberName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (memberDept.isNotBlank()) {
                                        Text(
                                            text = memberDept,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (uid == thread.createdBy) {
                                    Surface(
                                        color = accentColor.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "তৈরিকারক",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accentColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (canInviteMembers) {
                    Button(
                        onClick = {
                            showGroupInfoDialog = false
                            showAddMembersDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                    ) {
                        Text("সদস্য যোগ করুন")
                    }
                } else {
                    TextButton(onClick = { showGroupInfoDialog = false }) {
                        Text("বন্ধ করুন")
                    }
                }
            },
            dismissButton = {
                if (canInviteMembers) {
                    TextButton(onClick = { showGroupInfoDialog = false }) {
                        Text("বন্ধ করুন")
                    }
                }
            }
        )
    }

    if (showAddMembersDialog && thread != null) {
        val candidates = remember(directoryUsers, thread.participantIds) {
            directoryUsers.filter { it.userId !in thread.participantIds }
        }
        val selectedNewIds = remember { mutableStateListOf<String>() }
        AlertDialog(
            onDismissRequest = { showAddMembersDialog = false },
            title = { Text("গ্রুপে সদস্য যোগ করুন", fontWeight = FontWeight.Bold) },
            text = {
                if (candidates.isEmpty()) {
                    Text("যোগ করার মতো নতুন কোনো শিক্ষার্থী পাওয়া যায়নি।")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(candidates, key = { it.userId }) { user ->
                            val isSelected = user.userId in selectedNewIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelected) selectedNewIds.remove(user.userId)
                                        else selectedNewIds.add(user.userId)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            if (user.userId !in selectedNewIds) selectedNewIds.add(user.userId)
                                        } else {
                                            selectedNewIds.remove(user.userId)
                                        }
                                    }
                                )
                                Text(user.displayName.ifBlank { "NU Student" }, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toAdd = candidates.filter { it.userId in selectedNewIds }
                        if (toAdd.isNotEmpty()) onAddGroupMembers(toAdd)
                        showAddMembersDialog = false
                    },
                    enabled = selectedNewIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text("যোগ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMembersDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (showLeaveGroupConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveGroupConfirm = false },
            title = { Text("গ্রুপ ছাড়তে চান?", fontWeight = FontWeight.Bold) },
            text = { Text("আপনি '$partnerName' গ্রুপ থেকে বের হয়ে গেলে নতুন মেসেজ দেখতে পাবেন না।") },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveGroupConfirm = false
                        onLeaveGroup()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("হ্যাঁ, বের হোন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveGroupConfirm = false }) {
                    Text("থাকুন")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ChatBubbleRow(
    message: UserChatMessage,
    currentUserId: String,
    isGroup: Boolean,
    isMine: Boolean,
    isReadByPartner: Boolean,
    isDark: Boolean,
    accentColor: Color,
    isVoicePlaying: Boolean,
    voiceProgress: Float,
    onToggleVoicePlay: () -> Unit,
    onBubbleLongOrTap: () -> Unit,
    onToggleReaction: (String) -> Unit,
    onImageClick: (String) -> Unit
) {
    val isMessengerBlueBubble = isGroup && isMine
    val bubbleColor = when {
        isMessengerBlueBubble -> MessengerBubbleOut
        isMine && isDark -> BubbleOutDark
        isMine -> BubbleOutLight
        isDark -> BubbleInDark
        else -> BubbleInLight
    }
    val textColor = when {
        isMessengerBlueBubble -> Color.White
        isDark -> Color(0xFFE9EDEF)
        else -> Color(0xFF111B21)
    }
    val metaColor = when {
        isMessengerBlueBubble -> Color.White.copy(alpha = 0.82f)
        isDark -> Color(0xFF9FB0B9)
        else -> Color(0xFF667781)
    }
    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
    }

    val senderPalette = remember {
        listOf(
            Color(0xFF0F766E),
            Color(0xFF1D4ED8),
            Color(0xFF7C3AED),
            Color(0xFFB45309),
            Color(0xFFBE185D)
        )
    }
    val senderColor = senderPalette[abs(message.senderId.hashCode()) % senderPalette.size]
    val groupedReactions = remember(message.reactions) {
        message.reactions.values
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = bubbleColor,
            shape = bubbleShape,
            shadowElevation = 1.dp,
            modifier = Modifier
                .widthIn(min = 110.dp, max = 300.dp)
                .clip(bubbleShape)
                .combinedClickable(
                    onClick = onBubbleLongOrTap,
                    onLongClick = onBubbleLongOrTap
                )
        ) {
            Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
                if (isGroup && !isMine && message.senderName.isNotBlank() && !message.deletedForAll) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = senderColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                if (message.replyToPreview.isNotBlank() && !message.deletedForAll) {
                    val replyStripeColor = if (isMessengerBlueBubble) Color.White else accentColor
                    Surface(
                        color = if (isMessengerBlueBubble) {
                            Color.White.copy(alpha = 0.16f)
                        } else {
                            Color.Black.copy(alpha = if (isDark) 0.25f else 0.06f)
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 5.dp)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(28.dp)
                                    .background(replyStripeColor, RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                if (message.replyToSenderName.isNotBlank()) {
                                    Text(
                                        text = message.replyToSenderName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = replyStripeColor,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = message.replyToPreview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = metaColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (message.deletedForAll) {
                    Text(
                        text = "🚫 এই বার্তাটি মুছে ফেলা হয়েছে",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = metaColor
                    )
                } else {
                    if (message.imageUrl.isNotBlank()) {
                        CollegeImage(
                            imageSource = message.imageUrl,
                            contentDescription = "চ্যাট ছবি",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onImageClick(message.imageUrl) }
                        )
                        if (message.text.isNotBlank() || message.audioUrl.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    if (message.audioUrl.isNotBlank()) {
                        val voiceAccent = if (isMessengerBlueBubble) Color.White else accentColor
                        val voiceIconBg = if (isMessengerBlueBubble) Color.White.copy(alpha = 0.24f) else accentColor
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = onToggleVoicePlay,
                                shape = CircleShape,
                                color = voiceIconBg,
                                contentColor = Color.White,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("chat_voice_play_${message.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isVoicePlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isVoicePlaying) "থামান" else "ভয়েস চালান",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { if (isVoicePlaying) voiceProgress.coerceIn(0.05f, 1f) else 0f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = voiceAccent,
                                    trackColor = metaColor.copy(alpha = 0.25f)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.GraphicEq,
                                        contentDescription = null,
                                        tint = voiceAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "ভয়েস • ${formatAudioDuration(message.audioDurationSec)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = metaColor
                                    )
                                }
                            }
                        }
                    }

                    if (message.text.isNotBlank()) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formatBubbleTime(message.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = metaColor
                    )
                    if (isMine && !message.deletedForAll) {
                        Icon(
                            imageVector = if (isReadByPartner) Icons.Default.DoneAll else Icons.Default.Done,
                            contentDescription = if (isReadByPartner) "পড়া হয়েছে" else "পাঠানো হয়েছে",
                            tint = when {
                                isReadByPartner && isMessengerBlueBubble -> Color.White
                                isReadByPartner -> TickBlue
                                else -> metaColor
                            },
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        if (groupedReactions.isNotEmpty() && !message.deletedForAll) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .padding(top = 2.dp, start = 6.dp, end = 6.dp)
                    .testTag("chat_message_reactions_${message.id}")
            ) {
                groupedReactions.forEach { (emoji, count) ->
                    val reactedByMe = message.reactions[currentUserId] == emoji
                    Surface(
                        onClick = { onToggleReaction(emoji) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (reactedByMe) accentColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (reactedByMe) accentColor else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(text = emoji, style = MaterialTheme.typography.labelSmall)
                            if (count > 1) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (reactedByMe) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatBubbleTime(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "এখনই"
    return SimpleDateFormat("h:mm a", Locale.ENGLISH).format(date)
}

private fun dayKey(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return ""
    val msgCal = Calendar.getInstance().apply { time = date }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        msgCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            msgCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "আজ"
        msgCal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
            msgCal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "গতকাল"
        else -> SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(date)
    }
}
