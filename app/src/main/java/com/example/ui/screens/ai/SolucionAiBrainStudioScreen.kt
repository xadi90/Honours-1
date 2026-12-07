package com.example.ui.screens.ai

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.core.PdfUtils
import com.example.data.catalog.UniversalFeatureSpec
import com.example.data.catalog.UniversalSuperBrainCatalog
import com.example.data.model.AiQuotaState
import com.example.data.model.AiRemoteConfig
import com.example.data.model.UiState
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SolucionAiBrainStudioScreen(
    featureId: String,
    universalBrainState: UiState<String>,
    streamingText: String,
    attachedImages: List<Bitmap>,
    aiQuotaState: AiQuotaState,
    remoteConfig: AiRemoteConfig,
    isOnline: Boolean,
    aiMemoryEnabled: Boolean,
    aiMemoryNotes: String,
    isFavorite: Boolean,
    onToggleFavorite: (String) -> Unit,
    onToggleMemory: (Boolean) -> Unit,
    onAttachImages: (List<Bitmap>) -> Unit,
    onClearImages: () -> Unit,
    onRunPrompt: (
        prompt: String,
        modeTitle: String,
        modeDirective: String,
        personality: String,
        depth: String,
        memoryContext: String
    ) -> Unit,
    onClearOutput: () -> Unit,
    onOpenBuyLimit: () -> Unit,
    onBackClick: () -> Unit,
    aiImageGenState: UiState<Bitmap> = UiState.Idle,
    onGenerateImage: (prompt: String, inputBitmap: Bitmap?) -> Unit = { _, _ -> },
    onClearGeneratedImage: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val feature: UniversalFeatureSpec = remember(featureId) {
        UniversalSuperBrainCatalog.findByIdOrTarget(featureId)
            ?: UniversalSuperBrainCatalog.allFeatures.first()
    }
    val isImageGenMode = feature.id == "ai_image_gen"

    val personalities = remember {
        listOf(
            "Universal Strategist",
            "Engineer & Architect",
            "Business Executive",
            "Creative Director",
            "Research Analyst",
            "Educator & Mentor"
        )
    }
    val depths = remember {
        listOf("Simple", "Standard", "Expert", "Deep Thinking")
    }

    var selectedPersonality by remember(feature.id) {
        mutableStateOf(
            when (feature.category.key) {
                "business_pro" -> "Business Executive"
                "creative_studio", "writing_comm" -> "Creative Director"
                "research_knowledge" -> "Research Analyst"
                "career_growth", "learning_edu" -> "Educator & Mentor"
                else -> "Universal Strategist"
            }
        )
    }
    var selectedDepth by remember(feature.id) {
        mutableStateOf(
            when (feature.id) {
                "simple_explanation" -> "Simple"
                "expert_explanation" -> "Expert"
                "deep_thinking", "advanced_reasoning" -> "Deep Thinking"
                else -> "Standard"
            }
        )
    }
    var promptText by remember(feature.id) { mutableStateOf("") }
    var cameraFileUri by remember { mutableStateOf<Uri?>(null) }

    val voiceController = rememberVoiceDictationController { spoken ->
        promptText = if (promptText.isBlank()) spoken else "$promptText $spoken"
    }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.US
                ttsReady = true
            }
        }
        instance
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { tts.stop(); tts.shutdown() }
        }
    }

    LaunchedEffect(feature.id) {
        onClearOutput()
        onClearGeneratedImage()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = PdfUtils.decodeScaledBitmap(context, uri)
                if (bmp != null) onAttachImages(attachedImages + bmp)
            }
        }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val pages = PdfUtils.extractPdfPagesAsBitmaps(context, uri, maxPages = 2)
                if (pages.isNotEmpty()) {
                    onAttachImages(attachedImages + pages)
                } else {
                    Toast.makeText(context, "Unable to read pages from PDF.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = cameraFileUri
        if (ok && uri != null) {
            scope.launch {
                val bmp = PdfUtils.decodeScaledBitmap(context, uri)
                if (bmp != null) onAttachImages(attachedImages + bmp)
            }
        }
    }

    val launchCamera: () -> Unit = {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "brain_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        cameraFileUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else Toast.makeText(context, "Camera permission is required to capture photos.", Toast.LENGTH_SHORT).show()
    }

    val executePrompt = { textToRun: String ->
        val memCtx = if (aiMemoryEnabled) aiMemoryNotes else ""
        onRunPrompt(
            textToRun,
            feature.title,
            feature.aiPersonaHint,
            selectedPersonality,
            selectedDepth,
            memCtx
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = feature.title,
            subtitle = "#${feature.number} • ${feature.category.title}",
            onBackClick = onBackClick,
            actions = {
                IconButton(onClick = { onToggleFavorite(feature.id) }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Favorite capability",
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ai_brain_studio_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AiQuotaBannerCard(
                    quota = aiQuotaState,
                    onBuyLimitClick = onOpenBuyLimit
                )
            }

            if (!isOnline) {
                item {
                    ErrorStateCard("An active internet connection is required for cloud AI reasoning.")
                }
            }

            // Mode Overview Card
            item {
                MinimalSurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            MinimalBadgeChip(text = feature.category.title)
                            MinimalBadgeChip(text = selectedDepth)
                        }
                        Text(
                            text = feature.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Personal AI Memory",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (aiMemoryEnabled && aiMemoryNotes.isNotBlank()) {
                                        "Active (${aiMemoryNotes.length} chars context)"
                                    } else if (aiMemoryEnabled) {
                                        "Enabled (add preferences in Profile/Memory)"
                                    } else {
                                        "Off for this session"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = aiMemoryEnabled,
                                onCheckedChange = onToggleMemory
                            )
                        }
                    }
                }
            }

            // Expert Personality & Depth Controls
            item {
                MinimalSurfaceCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Expert Perspective", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(personalities) { persona ->
                                FilterChip(
                                    selected = selectedPersonality == persona,
                                    onClick = { selectedPersonality = persona },
                                    label = { Text(persona) }
                                )
                            }
                        }
                        Text("Response Depth", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(depths) { depth ->
                                FilterChip(
                                    selected = selectedDepth == depth,
                                    onClick = { selectedDepth = depth },
                                    label = { Text(depth) }
                                )
                            }
                        }
                    }
                }
            }

            // Prompt Composer + Attachments
            item {
                MinimalSurfaceCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            label = {
                                Text(
                                    if (isImageGenMode) "Describe the image to generate or edit"
                                    else "Enter request, goal, data, or topic"
                                )
                            },
                            placeholder = {
                                Text(
                                    if (isImageGenMode) "e.g., Minimalist blue editorial illustration of a modern research lab"
                                    else "Describe what you need for ${feature.title}..."
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { voiceController.startOrStop() },
                                    modifier = Modifier.testTag("ai_studio_voice_button")
                                ) {
                                    Icon(
                                        imageVector = if (voiceController.isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                        contentDescription = if (voiceController.isListening) "Stop voice input" else "Voice input",
                                        tint = if (voiceController.isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            minLines = 3,
                            maxLines = 8,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_studio_prompt_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Image", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) launchCamera()
                                    else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Camera", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("PDF", maxLines = 1)
                            }
                        }

                        if (attachedImages.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${attachedImages.size} attachment(s) ready", style = MaterialTheme.typography.labelMedium)
                                TextButton(onClick = onClearImages) { Text("Clear") }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(attachedImages) { bmp ->
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Attached preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (isImageGenMode) {
                                    onGenerateImage(promptText, attachedImages.firstOrNull())
                                } else {
                                    executePrompt(promptText)
                                }
                            },
                            enabled = (promptText.isNotBlank() || (!isImageGenMode && attachedImages.isNotEmpty())) &&
                                universalBrainState !is UiState.Loading &&
                                aiImageGenState !is UiState.Loading &&
                                isOnline && !remoteConfig.maintenanceMode,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("ai_studio_run_button")
                        ) {
                            if (universalBrainState is UiState.Loading || aiImageGenState is UiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (isImageGenMode) "Generating image (30–60s)..." else "Thinking...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (isImageGenMode) "Generate Image" else "Run ${feature.title}")
                            }
                        }
                    }
                }
            }

            if (isImageGenMode) {
                when (val imgState = aiImageGenState) {
                    is UiState.Error -> {
                        item { ErrorStateCard(imgState.message) }
                    }
                    is UiState.Success -> {
                        item {
                            MinimalSurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Generated Image (Gemini AI)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Image(
                                        bitmap = imgState.data.asImageBitmap(),
                                        contentDescription = "Generated AI Artwork",
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                val dir = File(context.cacheDir, "ai_images").apply { mkdirs() }
                                                val file = File(dir, "solucion_img_${System.currentTimeMillis()}.png")
                                                file.outputStream().use { out ->
                                                    imgState.data.compress(Bitmap.CompressFormat.PNG, 100, out)
                                                }
                                                val uri = FileProvider.getUriForFile(
                                                    context,
                                                    "${context.packageName}.fileprovider",
                                                    file
                                                )
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "image/png"
                                                    putExtra(Intent.EXTRA_STREAM, uri)
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Save or Share Image"))
                                            }.onFailure {
                                                Toast.makeText(context, "Unable to export PNG.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Save / Share PNG")
                                    }
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }

            // Streaming / Final Result Card
            val displayOutput = when (universalBrainState) {
                is UiState.Loading -> streamingText
                is UiState.Success -> universalBrainState.data
                else -> ""
            }

            if (universalBrainState is UiState.Error) {
                item { ErrorStateCard(universalBrainState.message) }
            }

            if (displayOutput.isNotBlank()) {
                item {
                    MinimalSurfaceCard(containerColor = MaterialTheme.colorScheme.surface) {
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
                                Text(
                                    text = "Solución Response",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row {
                                    if (ttsReady) {
                                        IconButton(onClick = {
                                            tts.speak(displayOutput.take(3500), TextToSpeech.QUEUE_FLUSH, null, "sol_tts")
                                        }) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Read aloud")
                                        }
                                    }
                                    IconButton(onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText(feature.title, displayOutput))
                                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy response")
                                    }
                                    IconButton(onClick = {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, feature.title)
                                            putExtra(Intent.EXTRA_TEXT, displayOutput)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share response"))
                                    }) {
                                        Icon(Icons.Default.Share, contentDescription = "Share response")
                                    }
                                }
                            }
                            Text(
                                text = displayOutput,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (universalBrainState is UiState.Success) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(onClick = { executePrompt(promptText) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Regenerate")
                                    }
                                    OutlinedButton(onClick = {
                                        executePrompt("Summarize the previous answer into 5 crisp action bullets:\n$displayOutput")
                                    }) {
                                        Text("Action Checklist")
                                    }
                                    OutlinedButton(onClick = {
                                        executePrompt("Simplify the explanation so anyone can understand it easily:\n$displayOutput")
                                    }) {
                                        Text("Simplify")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
