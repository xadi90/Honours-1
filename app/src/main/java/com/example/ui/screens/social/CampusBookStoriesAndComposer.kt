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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.UserProfile
import com.example.data.model.campusBgStyleIds
import com.example.data.model.campusFeelingChoices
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

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campus_stories_strip")
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Facebook "Create story" tile
            item(key = "create_story_tile") {
                Card(
                    onClick = onCreateStoryClick,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .width(106.dp)
                        .height(176.dp)
                        .testTag("campus_create_story_tile")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(114.dp)
                                .background(CampusBookBlue.copy(alpha = 0.12f))
                        ) {
                            if (myPhoto.isNotBlank()) {
                                CollegeImage(
                                    imageSource = myPhoto,
                                    contentDescription = myName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = myName.take(1).uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CampusBookBlue
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(62.dp)
                                .padding(top = 18.dp, start = 6.dp, end = 6.dp, bottom = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "স্টোরি তৈরি করুন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = CampusBookBlue,
                            border = BorderStroke(3.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = 97.dp)
                                .size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "স্টোরি যোগ করুন",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            itemsIndexed(stories, key = { _, s -> s.id }) { index, story ->
                val seen = currentUserId in story.viewedBy
                Card(
                    onClick = { onStoryClick(index) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(106.dp)
                        .height(176.dp)
                        .testTag("campus_story_card_${story.id}")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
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
                                    .background(campusBgBrush(story.bgStyle))
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = story.text,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Dark gradient bottom scrim for legibility
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                    )
                                )
                        )

                        // Author avatar ring top-left
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 2.5.dp,
                                    color = if (seen) Color.White.copy(alpha = 0.65f) else CampusBookBlue,
                                    shape = CircleShape
                                )
                                .padding(2.dp)
                        ) {
                            ChatAvatar(
                                name = story.authorName.ifBlank { "শিক্ষার্থী" },
                                photoUrl = story.authorPhotoUrl,
                                isOnline = false,
                                sizeDp = 30
                            )
                        }

                        Text(
                            text = story.authorName.ifBlank { "শিক্ষার্থী" },
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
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
    onOpenComposer: (startWithPhoto: Boolean, startWithColors: Boolean, startWithFeelings: Boolean) -> Unit
) {
    val myName = currentUserProfile?.displayName?.takeIf { it.isNotBlank() } ?: "বন্ধু"
    val myPhoto = currentUserProfile?.photoUrl.orEmpty()

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campus_book_composer_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ChatAvatar(
                    name = myName,
                    photoUrl = myPhoto,
                    isOnline = true,
                    sizeDp = 42
                )
                Surface(
                    onClick = { onOpenComposer(false, false, false) },
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("campus_composer_prompt_button")
                ) {
                    Text(
                        text = "আপনার মনে কী আছে, ${myName.substringBefore(" ")}?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickComposerPill(
                    label = "ছবি",
                    icon = Icons.Default.PhotoLibrary,
                    tint = CampusBookGreen,
                    onClick = { onOpenComposer(true, false, false) },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_composer_photo_btn"
                )
                QuickComposerPill(
                    label = "অনুভূতি",
                    icon = Icons.Default.Mood,
                    tint = CampusBookReactionWarm,
                    onClick = { onOpenComposer(false, false, true) },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_composer_feeling_btn"
                )
                QuickComposerPill(
                    label = "কালার কার্ড",
                    icon = Icons.Default.Palette,
                    tint = CampusBookBlue,
                    onClick = { onOpenComposer(false, true, false) },
                    modifier = Modifier.weight(1f),
                    testTag = "campus_composer_color_btn"
                )
            }
        }
    }
}

@Composable
private fun QuickComposerPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun CampusSocialPostComposerDialog(
    currentUserProfile: UserProfile?,
    initialStartWithPhoto: Boolean,
    initialStartWithColors: Boolean,
    initialStartWithFeelings: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitPost: (
        category: String,
        text: String,
        imageUrl: String,
        bgStyle: String,
        feeling: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("campus") }
    var selectedBgStyle by remember { mutableStateOf(if (initialStartWithColors) "fb_blue" else "") }
    var selectedFeeling by remember { mutableStateOf("") }
    var showFeelingPicker by remember { mutableStateOf(initialStartWithFeelings) }
    var imageDataUri by remember { mutableStateOf("") }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }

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
                        selectedBgStyle = "" // Photo posts show photo cleanly instead of gradient text box
                    }
                    .onFailure { err ->
                        photoError = err.localizedMessage ?: "ছবি পড়া যায়নি।"
                    }
                isProcessingPhoto = false
            }
        }
    }

    LaunchedEffect(initialStartWithPhoto) {
        if (initialStartWithPhoto) {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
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
                        text = "পোস্ট তৈরি করুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                // Author header preview with feeling badge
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
                                    text = " — $selectedFeeling",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CampusBookBlue,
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

                // Colored Background Preview OR Standard Input
                if (selectedBgStyle.isNotBlank() && imageDataUri.isBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(campusBgBrush(selectedBgStyle))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            placeholder = {
                                Text(
                                    "রঙিন কার্ডে আপনার মনের কথা লিখুন...",
                                    color = Color.White.copy(alpha = 0.8f)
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
                        label = { Text("আপনার মনে কী আছে?") },
                        placeholder = { Text("পড়াশোনা, নোট, প্রশ্ন বা ক্যাম্পাসের কথা লিখুন...") },
                        minLines = 3,
                        maxLines = 7,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("campus_composer_text_input")
                    )
                }

                // Background color swatches (when no photo)
                if (imageDataUri.isBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("পোস্টের ব্যাকগ্রাউন্ড রঙ:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(campusBgStyleIds) { _, bgId ->
                                val isSelected = selectedBgStyle == bgId
                                Surface(
                                    onClick = { selectedBgStyle = bgId },
                                    shape = RoundedCornerShape(10.dp),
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

                // Feeling selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showFeelingPicker = !showFeelingPicker },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Mood, contentDescription = null, tint = CampusBookReactionWarm, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (selectedFeeling.isBlank()) "অনুভূতি যোগ করুন" else selectedFeeling, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !isProcessingPhoto,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("campus_composer_attach_photo")
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = CampusBookGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isProcessingPhoto) "প্রসেস হচ্ছে..." else "ছবি যুক্ত করুন", maxLines = 1)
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

                if (imageDataUri.isNotBlank()) {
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

                Button(
                    onClick = { onSubmitPost(category, text, imageDataUri, selectedBgStyle, selectedFeeling) },
                    enabled = !isSubmitting && !isProcessingPhoto && (text.isNotBlank() || imageDataUri.isNotBlank()),
                    colors = ButtonDefaults.buttonColors(containerColor = CampusBookBlue),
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
                    Text("পোস্ট প্রকাশ করুন", fontWeight = FontWeight.Bold)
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
    var bgStyle by remember { mutableStateOf("fb_blue") }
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
            shape = RoundedCornerShape(22.dp),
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
                    Text("স্টোরি তৈরি করুন (২৪ ঘণ্টা)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                            contentDescription = "স্টোরির ছবি",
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
                    label = { Text("স্টোরিতে কিছু লিখুন (ঐচ্ছিক যদি ছবি দেন)") },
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
                        colors = ButtonDefaults.buttonColors(containerColor = CampusBookBlue),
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
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 48.dp)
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
                    .padding(top = 18.dp, start = 14.dp, end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        LinearProgressIndicator(
                            progress = { if (idx <= currentIndex) 1f else 0.25f },
                            color = Color.White,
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
                                text = "${formatPostRelativeTime(story.createdAt)} • ${story.viewedBy.size} জন দেখেছেন",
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
                                    onDismiss()
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "স্টোরি মুছুন", tint = Color.White)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
