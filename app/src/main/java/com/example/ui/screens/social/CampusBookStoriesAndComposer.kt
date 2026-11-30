package com.example.ui.screens.social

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.CollegeImage
import com.example.core.encodePickedImageToDataUri
import com.example.data.model.CampusStory
import com.example.data.model.CollegePost
import com.example.data.model.UserProfile
import com.example.data.model.campusBgStyleIds
import com.example.data.model.campusFeelingChoices
import com.example.data.model.campusQuickHashtags
import com.example.ui.screens.chat.ChatAvatar
import com.example.ui.screens.college.collegePostCategories
import com.example.ui.screens.college.formatPostRelativeTime
import kotlinx.coroutines.launch

@Composable
internal fun CampusStoriesStrip(
    currentUserId: String,
    currentUserProfile: UserProfile?,
    stories: List<CampusStory>,
    onCreateStoryClick: () -> Unit,
    onStoryClick: (Int) -> Unit
) {
    val myName = currentUserProfile?.displayName?.takeIf { it.isNotBlank() } ?: "আপনি"
    val myPhoto = currentUserProfile?.photoUrl.orEmpty()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("campus_stories_strip")
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = CampusClubGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "ক্যাম্পাস মোমেন্টস",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    color = CampusClubTeal.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (stories.isEmpty()) "২৪ ঘণ্টার স্টোরি" else "${stories.size}টি লাইভ",
                        style = MaterialTheme.typography.labelSmall,
                        color = CampusClubTeal,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Distinctive Circular Gradient Rings (NOT Facebook vertical grey cards!)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "create_story_orbit") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .width(74.dp)
                            .clickable(onClick = onCreateStoryClick)
                            .testTag("campus_create_story_tile")
                    ) {
                        Box(modifier = Modifier.size(68.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, CampusClubTeal.copy(alpha = 0.45f), CircleShape)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(CampusClubTeal.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (myPhoto.isNotBlank()) {
                                    CollegeImage(
                                        imageSource = myPhoto,
                                        contentDescription = myName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = myName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CampusClubTeal
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = CampusClubGold,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = "নতুন মোমেন্ট",
                                        tint = Color.Black,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "মোমেন্ট দিন",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                itemsIndexed(stories, key = { _, s -> s.id }) { index, story ->
                    val seen = currentUserId in story.viewedBy
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .width(74.dp)
                            .clickable { onStoryClick(index) }
                            .testTag("campus_story_card_${story.id}")
                    ) {
                        Box(modifier = Modifier.size(68.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (seen) {
                                            Modifier.border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                        } else {
                                            Modifier.border(3.dp, campusMomentRingGradient, CircleShape)
                                        }
                                    )
                                    .padding(4.dp)
                                    .clip(CircleShape)
                            ) {
                                if (story.imageUrl.isNotBlank()) {
                                    CollegeImage(
                                        imageSource = story.imageUrl,
                                        contentDescription = story.authorName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(campusBgBrush(story.bgStyle)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = story.text.take(10),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (story.imageUrl.isNotBlank()) "📷" else "✨",
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                        Text(
                            text = story.authorName.ifBlank { "শিক্ষার্থী" }.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (seen) FontWeight.Normal else FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CampusBookComposerCard(
    currentUserProfile: UserProfile?,
    onOpenComposer: (
        startWithPhoto: Boolean,
        startWithColors: Boolean,
        startWithFeelings: Boolean,
        startWithPoll: Boolean,
        startWithThread: Boolean,
        initialCategory: String
    ) -> Unit
) {
    val myName = currentUserProfile?.displayName?.takeIf { it.isNotBlank() } ?: "বন্ধু"
    val myPhoto = currentUserProfile?.photoUrl.orEmpty()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CampusClubTeal.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("campus_book_composer_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ChatAvatar(
                    name = myName,
                    photoUrl = myPhoto,
                    isOnline = true,
                    sizeDp = 42
                )
                Surface(
                    onClick = { onOpenComposer(false, false, false, false, false, "campus") },
                    shape = RoundedCornerShape(16.dp),
                    color = CampusClubTeal.copy(alpha = 0.07f),
                    border = BorderStroke(1.dp, CampusClubTeal.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("campus_composer_prompt_button")
                ) {
                    Text(
                        text = "${myName.substringBefore(" ")}, আজকের নোট সিরিজ, প্রশ্ন বা পোল লিখুন...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
                Surface(
                    onClick = { onOpenComposer(false, false, true, false, false, "campus") },
                    shape = CircleShape,
                    color = CampusClubGold.copy(alpha = 0.16f),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("campus_composer_feeling_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Mood,
                            contentDescription = "অনুভূতি",
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 4-Tile Studio Action Dock (Photo | Study Thread | Live Poll | Color Card)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioActionChip(
                    label = "ছবি",
                    icon = Icons.Default.PhotoLibrary,
                    container = CampusClubEmerald.copy(alpha = 0.12f),
                    tint = CampusClubEmerald,
                    onClick = { onOpenComposer(true, false, false, false, false, "campus") },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_composer_photo_btn"
                )
                StudioActionChip(
                    label = "নোট সিরিজ",
                    icon = Icons.AutoMirrored.Filled.LibraryBooks,
                    container = CampusClubTeal.copy(alpha = 0.13f),
                    tint = CampusClubTeal,
                    onClick = { onOpenComposer(false, false, false, false, true, "notes") },
                    modifier = Modifier.weight(1.1f),
                    testTag = "campus_composer_thread_btn"
                )
                StudioActionChip(
                    label = "লাইভ পোল",
                    icon = Icons.Default.BarChart,
                    container = CampusClubIndigo.copy(alpha = 0.12f),
                    tint = CampusClubIndigo,
                    onClick = { onOpenComposer(false, false, false, true, false, "campus") },
                    modifier = Modifier.weight(1.1f),
                    testTag = "campus_composer_poll_btn"
                )
                StudioActionChip(
                    label = "রঙিন কার্ড",
                    icon = Icons.Default.Palette,
                    container = CampusClubCoral.copy(alpha = 0.12f),
                    tint = CampusClubCoral,
                    onClick = { onOpenComposer(false, true, false, false, false, "campus") },
                    modifier = Modifier.weight(1.1f),
                    testTag = "campus_composer_color_btn"
                )
            }
        }
    }
}

@Composable
private fun StudioActionChip(
    label: String,
    icon: ImageVector,
    container: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = container,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun CampusSocialPostComposerDialog(
    currentUserProfile: UserProfile?,
    editingPost: CollegePost? = null,
    quotingPost: CollegePost? = null,
    initialStartWithPhoto: Boolean,
    initialStartWithColors: Boolean,
    initialStartWithFeelings: Boolean,
    initialStartWithPoll: Boolean,
    initialStartWithThread: Boolean = false,
    initialCategory: String = "campus",
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitPost: (
        category: String,
        text: String,
        imageUrl: String,
        bgStyle: String,
        feeling: String,
        pollOptions: List<String>,
        hashtags: List<String>,
        threadItems: List<String>
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEditMode = editingPost != null
    val isQuoteMode = quotingPost != null && !isEditMode

    var text by remember(editingPost?.id, quotingPost?.id) { mutableStateOf(editingPost?.text.orEmpty()) }
    var category by remember(editingPost?.id, quotingPost?.id) { mutableStateOf(editingPost?.category ?: initialCategory) }
    var selectedBgStyle by remember(editingPost?.id, quotingPost?.id) {
        mutableStateOf(
            if (isQuoteMode || initialStartWithThread) ""
            else editingPost?.bgStyle ?: if (initialStartWithColors && !initialStartWithPoll) "emerald" else ""
        )
    }
    var selectedFeeling by remember(editingPost?.id, quotingPost?.id) { mutableStateOf(editingPost?.feeling.orEmpty()) }
    var showFeelingPicker by remember { mutableStateOf(initialStartWithFeelings) }
    var imageDataUri by remember(editingPost?.id, quotingPost?.id) { mutableStateOf(editingPost?.imageUrl.orEmpty()) }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }

    var enablePoll by remember(editingPost?.id, quotingPost?.id) {
        mutableStateOf(initialStartWithPoll && !isEditMode && !isQuoteMode)
    }
    val pollInputs = remember(editingPost?.id, quotingPost?.id) {
        mutableStateListOf("", "")
    }
    var enableThread by remember(editingPost?.id, initialStartWithThread) {
        mutableStateOf(
            !isQuoteMode && (
                initialStartWithThread || !(editingPost?.threadItems.isNullOrEmpty())
                )
        )
    }
    val threadInputs = remember(editingPost?.id, initialStartWithThread) {
        mutableStateListOf<String>().apply {
            val existing = editingPost?.threadItems.orEmpty()
            if (existing.isNotEmpty()) {
                addAll(existing.take(4))
            } else if (initialStartWithThread) {
                add("")
            }
        }
    }
    val selectedHashtags = remember(editingPost?.id, quotingPost?.id) {
        mutableStateListOf<String>().apply {
            addAll(editingPost?.hashtags.orEmpty())
        }
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessingPhoto = true
                photoError = null
                encodePickedImageToDataUri(context, uri)
                    .onSuccess { encoded ->
                        imageDataUri = encoded
                        selectedBgStyle = ""
                        enablePoll = false
                    }
                    .onFailure { err ->
                        photoError = err.localizedMessage ?: "ছবি পড়া যায়নি।"
                    }
                isProcessingPhoto = false
            }
        }
    }

    LaunchedEffect(initialStartWithPhoto) {
        if (initialStartWithPhoto && !isEditMode) {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isEditMode -> "পোস্ট এডিট করুন"
                            isQuoteMode -> "মতামতসহ কোট-পোস্ট"
                            enableThread -> "নোট সিরিজ • সংযুক্ত পোস্ট"
                            else -> "ক্যাম্পাস স্টুডিও • নতুন পোস্ট"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CampusClubDeep
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                // Author header preview
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChatAvatar(
                        name = currentUserProfile?.displayName?.ifBlank { "শিক্ষার্থী" } ?: "শিক্ষার্থী",
                        photoUrl = currentUserProfile?.photoUrl.orEmpty(),
                        isOnline = true,
                        sizeDp = 40
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentUserProfile?.displayName?.ifBlank { "শিক্ষার্থী" } ?: "শিক্ষার্থী",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (selectedFeeling.isNotBlank()) {
                                Text(
                                    text = " • $selectedFeeling",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CampusClubTeal,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            text = currentUserProfile?.selectedDepartmentName?.ifBlank { "অনার্স শিক্ষার্থী" } ?: "অনার্স শিক্ষার্থী",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Attached Quote-Post Preview Card (if quoting)
                if (quotingPost != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CampusClubEmerald.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, CampusClubEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.FormatQuote, contentDescription = null, tint = CampusClubEmerald, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${quotingPost.authorName.ifBlank { "শিক্ষার্থী" }} (${quotingPost.authorDept})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CampusClubDeep
                                )
                            }
                            Text(
                                text = quotingPost.text.ifBlank { "📊 লাইভ পোল / 📷 ক্যাম্পাস ছবি" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Main text OR Gradient card preview
                val hasActiveThread = enableThread && threadInputs.any { it.isNotBlank() }
                if (selectedBgStyle.isNotBlank() && imageDataUri.isBlank() && !enablePoll && !isQuoteMode && !hasActiveThread) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(campusBgBrush(selectedBgStyle))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            placeholder = {
                                Text(
                                    "রঙিন কার্ডে আপনার উক্তি বা বার্তা লিখুন...",
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            },
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            ),
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("campus_composer_text_input")
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = {
                            Text(
                                when {
                                    isQuoteMode -> "আপনার মতামত লিখুন"
                                    enablePoll -> "পোলের প্রশ্ন লিখুন"
                                    enableThread -> "পর্ব ১ (মূল ভূমিকা বা নোট)"
                                    else -> "ক্যাম্পাসের জন্য কিছু লিখুন"
                                }
                            )
                        },
                        placeholder = {
                            Text(
                                when {
                                    isQuoteMode -> "এই পোস্টটি নিয়ে আপনার নিজের মন্তব্য বা অভিজ্ঞতা যোগ করুন..."
                                    enablePoll -> "যেমন: কালকের অনার্স ক্লাস টেস্ট কখন হলে ভালো হয়?"
                                    else -> "পড়াশোনার নোট, প্রশ্ন, সাজেশন বা ক্যাম্পাস অভিজ্ঞতা লিখুন..."
                                }
                            )
                        },
                        minLines = 3,
                        maxLines = 7,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("campus_composer_text_input")
                    )
                }

                // Connected Study Thread ("নোট সিরিজ") Builder
                if (enableThread && !isQuoteMode) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CampusClubTeal.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, CampusClubTeal.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📚 নোট সিরিজের পরবর্তী অংশ (${threadInputs.size}/৪)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CampusClubTeal
                                )
                                IconButton(
                                    onClick = { enableThread = false },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "নোট সিরিজ বন্ধ করুন", modifier = Modifier.size(16.dp))
                                }
                            }
                            threadInputs.forEachIndexed { idx, value ->
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { threadInputs[idx] = it.take(800) },
                                    label = { Text("পর্ব ${idx + 2}") },
                                    minLines = 2,
                                    maxLines = 4,
                                    trailingIcon = {
                                        IconButton(onClick = { threadInputs.removeAt(idx) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "পর্ব সরান", modifier = Modifier.size(18.dp))
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("campus_composer_thread_input_$idx")
                                )
                            }
                            if (threadInputs.size < 4) {
                                OutlinedButton(
                                    onClick = { threadInputs.add("") },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("আরও একটি পর্ব যোগ করুন")
                                }
                            }
                        }
                    }
                }

                // Interactive Poll Builder
                if (!isEditMode && !isQuoteMode && enablePoll) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CampusClubIndigo.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, CampusClubIndigo.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "📊 পোল অপশনসমূহ (২–৪টি)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CampusClubIndigo
                                )
                                IconButton(
                                    onClick = { enablePoll = false },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "পোল বন্ধ করুন", modifier = Modifier.size(16.dp))
                                }
                            }
                            pollInputs.forEachIndexed { idx, value ->
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { pollInputs[idx] = it.take(80) },
                                    label = { Text("অপশন ${idx + 1}") },
                                    singleLine = true,
                                    trailingIcon = if (pollInputs.size > 2) {
                                        {
                                            IconButton(onClick = { pollInputs.removeAt(idx) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "সরান", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    } else null,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (pollInputs.size < 4) {
                                OutlinedButton(
                                    onClick = { pollInputs.add("") },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("আরেকটি অপশন যোগ করুন")
                                }
                            }
                        }
                    }
                }

                // Background color swatches (when standard single post without photo/poll/quote/thread)
                if (imageDataUri.isBlank() && !enablePoll && !isQuoteMode && !hasActiveThread) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("কার্ড থিম রঙ:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(campusBgStyleIds) { _, bgId ->
                                val isSelected = selectedBgStyle == bgId
                                Surface(
                                    onClick = { selectedBgStyle = bgId },
                                    shape = RoundedCornerShape(12.dp),
                                    color = campusBgSwatchColor(bgId),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.Black else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    if (bgId.isBlank()) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Aa", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Category chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(collegePostCategories) { _, (key, label) ->
                        FilterChip(
                            selected = category == key,
                            onClick = { category = key },
                            label = { Text(label) }
                        )
                    }
                }

                // Quick Hashtag Topics
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Tag, contentDescription = null, tint = CampusClubTeal, modifier = Modifier.size(16.dp))
                        Text("টপিক হ্যাশট্যাগ যুক্ত করুন:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(campusQuickHashtags) { _, tag ->
                            val active = tag in selectedHashtags
                            FilterChip(
                                selected = active,
                                onClick = {
                                    if (active) selectedHashtags.remove(tag) else if (selectedHashtags.size < 6) selectedHashtags.add(tag)
                                },
                                label = { Text(tag, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                // Feeling, Thread Toggle, Poll Toggle & Photo Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { showFeelingPicker = !showFeelingPicker },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Mood, contentDescription = null, tint = CampusClubGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(if (selectedFeeling.isBlank()) "অনুভূতি" else selectedFeeling, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (!isQuoteMode) {
                        OutlinedButton(
                            onClick = {
                                enableThread = !enableThread
                                if (enableThread) {
                                    selectedBgStyle = ""
                                    if (threadInputs.isEmpty()) threadInputs.add("")
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1.05f)
                                .testTag("campus_composer_toggle_thread")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = null, tint = CampusClubTeal, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("সিরিজ", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    if (!isEditMode && !isQuoteMode) {
                        OutlinedButton(
                            onClick = {
                                enablePoll = !enablePoll
                                if (enablePoll) {
                                    imageDataUri = ""
                                    selectedBgStyle = ""
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Icon(Icons.Default.BarChart, contentDescription = null, tint = CampusClubIndigo, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("পোল", fontSize = 11.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            enabled = !isProcessingPhoto,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("campus_composer_attach_photo")
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = CampusClubEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(if (isProcessingPhoto) "..." else "ছবি", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }

                if (showFeelingPicker) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(campusFeelingChoices) { _, feeling ->
                            FilterChip(
                                selected = selectedFeeling == feeling,
                                onClick = { selectedFeeling = feeling },
                                label = { Text(if (feeling.isBlank()) "কিছুই না" else feeling) }
                            )
                        }
                    }
                }

                if (!photoError.isNullOrBlank()) {
                    Text(photoError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                if (imageDataUri.isNotBlank() && !isEditMode) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CollegeImage(
                            imageSource = imageDataUri,
                            contentDescription = "নির্বাচিত ছবি",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        IconButton(
                            onClick = { imageDataUri = "" },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "ছবি সরান", tint = Color.White)
                        }
                    }
                }

                val cleanPollOptions = if (enablePoll && !isEditMode && !isQuoteMode) {
                    pollInputs.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                } else emptyList()
                val cleanThreadItems = if (enableThread && !isQuoteMode) {
                    threadInputs.map { it.trim() }.filter { it.isNotEmpty() }.take(4)
                } else emptyList()
                val finalBgStyle = if (cleanThreadItems.isNotEmpty() || isQuoteMode) "" else selectedBgStyle
                val canSubmit = !isSubmitting && !isProcessingPhoto && (
                    if (isEditMode) (
                        text.isNotBlank() ||
                            !editingPost?.imageUrl.isNullOrBlank() ||
                            editingPost?.hasPoll() == true ||
                            editingPost?.isQuotePost() == true
                        )
                    else if (enablePoll) cleanPollOptions.size >= 2 && text.isNotBlank()
                    else if (isQuoteMode) true
                    else (text.isNotBlank() || imageDataUri.isNotBlank())
                )

                Button(
                    onClick = {
                        onSubmitPost(
                            category,
                            text,
                            imageDataUri,
                            finalBgStyle,
                            selectedFeeling,
                            cleanPollOptions,
                            selectedHashtags.toList(),
                            cleanThreadItems
                        )
                    },
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = CampusClubTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("campus_composer_submit_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        when {
                            isEditMode -> "পরিবর্তন সেভ করুন"
                            isQuoteMode -> "কোট-পোস্ট প্রকাশ করুন"
                            cleanThreadItems.isNotEmpty() -> "নোট সিরিজ (${cleanThreadItems.size + 1} পর্ব) প্রকাশ করুন"
                            enablePoll -> "লাইভ পোল প্রকাশ করুন"
                            else -> "ক্যাম্পাসবুকে প্রকাশ করুন"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
internal fun CampusStoryCreatorDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitStory: (text: String, imageUrl: String, bgStyle: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var bgStyle by remember { mutableStateOf("emerald") }
    var imageDataUri by remember { mutableStateOf("") }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessingPhoto = true
                encodePickedImageToDataUri(context, uri)
                    .onSuccess { imageDataUri = it }
                isProcessingPhoto = false
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("নতুন ক্যাম্পাস মোমেন্ট (২৪ ঘণ্টা)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(campusBgBrush(bgStyle)),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageDataUri.isNotBlank()) {
                        CollegeImage(
                            imageSource = imageDataUri,
                            contentDescription = "মোমেন্ট ছবি",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (text.isNotBlank()) {
                        Surface(
                            color = if (imageDataUri.isNotBlank()) Color.Black.copy(alpha = 0.55f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = text,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(campusBgStyleIds.filter { it.isNotBlank() }) { _, styleId ->
                        Surface(
                            onClick = { bgStyle = styleId },
                            shape = CircleShape,
                            color = campusBgSwatchColor(styleId),
                            border = BorderStroke(
                                width = if (bgStyle == styleId) 3.dp else 1.dp,
                                color = if (bgStyle == styleId) Color.Black else Color.White
                            ),
                            modifier = Modifier.size(34.dp)
                        ) {}
                    }
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(400) },
                    label = { Text("মোমেন্টে কিছু লিখুন (ছবি দিলে ঐচ্ছিক)") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campus_story_text_input")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !isProcessingPhoto,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (imageDataUri.isBlank()) "ছবি বাছাই" else "ছবি পাল্টান", maxLines = 1)
                    }
                    Button(
                        onClick = { onSubmitStory(text, imageDataUri, bgStyle) },
                        enabled = !isSubmitting && !isProcessingPhoto && (text.isNotBlank() || imageDataUri.isNotBlank()),
                        colors = ButtonDefaults.buttonColors(containerColor = CampusClubTeal),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("campus_story_publish_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("শেয়ার করুন", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
internal fun CampusStoryViewerDialog(
    stories: List<CampusStory>,
    initialIndex: Int,
    currentUserId: String,
    canModerate: Boolean,
    onMarkViewed: (String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (stories.isEmpty()) {
        onDismiss()
        return
    }
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, stories.lastIndex)) }
    val story = stories[currentIndex.coerceIn(0, stories.lastIndex)]

    LaunchedEffect(story.id) {
        if (story.id.isNotBlank() && currentUserId !in story.viewedBy) {
            onMarkViewed(story.id)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (story.imageUrl.isNotBlank()) {
                CollegeImage(
                    imageSource = story.imageUrl,
                    contentDescription = story.authorName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(campusBgBrush(story.bgStyle))
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = story.text,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (story.imageUrl.isNotBlank() && story.text.isNotBlank()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 72.dp)
                ) {
                    Text(
                        text = story.text,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            // Left / Right tap zones to advance stories
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable {
                            if (currentIndex > 0) currentIndex-- else onDismiss()
                        }
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable {
                            if (currentIndex < stories.lastIndex) currentIndex++ else onDismiss()
                        }
                )
            }

            // Top progress & author header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)))
                    .padding(top = 18.dp, start = 14.dp, end = 14.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        LinearProgressIndicator(
                            progress = { if (idx <= currentIndex) 1f else 0.25f },
                            color = CampusClubGold,
                            trackColor = Color.White.copy(alpha = 0.35f),
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ChatAvatar(
                            name = story.authorName.ifBlank { "শিক্ষার্থী" },
                            photoUrl = story.authorPhotoUrl,
                            isOnline = false,
                            sizeDp = 38
                        )
                        Column {
                            Text(
                                text = story.authorName.ifBlank { "শিক্ষার্থী" },
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${story.authorDept} • ${formatPostRelativeTime(story.createdAt)}",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Row {
                        if (story.authorId == currentUserId || canModerate) {
                            IconButton(
                                onClick = {
                                    onDeleteStory(story.id)
                                    if (stories.size <= 1) onDismiss() else if (currentIndex > 0) currentIndex--
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = Color.White)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                        }
                    }
                }
            }

            // Bottom Viewer Count Pill
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 22.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = CampusClubGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${story.viewedBy.size} জন দেখেছেন",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
