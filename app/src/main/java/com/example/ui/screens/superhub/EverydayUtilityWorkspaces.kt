package com.example.ui.screens.superhub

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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.AppSecurityGuard
import com.example.core.PdfCompressionSummary
import com.example.core.PdfToolkitUtils
import com.example.core.PdfUtils
import com.example.core.QrCodeMatrixEncoder
import com.example.core.UnitCategory
import com.example.core.UniversalUtilityEngine
import com.example.data.model.CurrencyRatesData
import com.example.data.model.UiState
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import com.example.ui.screens.ai.rememberVoiceDictationController
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.File
import java.util.Locale

@Composable
fun EverydayUtilityWorkspace(
    targetKey: String,
    currencyState: UiState<CurrencyRatesData>,
    clipboardSavedJson: String,
    onSaveClipboardJson: (String) -> Unit,
    onSaveNote: (title: String, body: String, tag: String) -> Unit,
    onLaunchVoiceAiPrompt: (String) -> Unit
) {
    when (targetKey) {
        "voice_ai_studio" -> VoiceAiStudioWorkspace(onLaunchVoiceAiPrompt)
        "scientific_calc_pro" -> ScientificCalculatorProWorkspace()
        "universal_units" -> UniversalUnitConverterWorkspace()
        "live_currency" -> LiveCurrencyConverterWorkspace(currencyState)
        "qr_generator" -> QrCodeGeneratorWorkspace()
        "qr_scanner" -> QrScannerAndInspectWorkspace()
        "doc_scanner" -> DocumentScannerWorkspace()
        "tts_reader" -> TextToSpeechWorkspace()
        "stt_dictate" -> SpeechToTextWorkspace(onSaveNote = onSaveNote)
        "pdf_merger" -> PdfMergerWorkspace()
        "pdf_splitter" -> PdfSplitterWorkspace()
        "pdf_compressor" -> PdfCompressorWorkspace()
        "file_converter" -> FileConverterWorkspace()
        "smart_clipboard" -> SmartClipboardWorkspace(clipboardSavedJson, onSaveClipboardJson)
    }
}

@Composable
private fun VoiceAiStudioWorkspace(onLaunchVoiceAiPrompt: (String) -> Unit) {
    val context = LocalContext.current
    var transcript by remember { mutableStateOf("") }
    val mic = rememberVoiceDictationController { spoken ->
        transcript = if (transcript.isBlank()) spoken else "$transcript $spoken"
    }
    MinimalSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MinimalBadgeChip(text = if (mic.isListening) "Listening..." else "Hands-Free AI Voice")
            Text("Tap the microphone, speak your question or task, and send directly to Solución AI Brain.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = transcript,
                onValueChange = { transcript = it },
                label = { Text("Voice prompt transcript") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("voice_ai_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { mic.startOrStop() }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Mic, contentDescription = "Toggle mic")
                    Spacer(Modifier.size(6.dp))
                    Text(if (mic.isListening) "Stop Mic" else "Speak")
                }
                Button(
                    onClick = {
                        if (transcript.isNotBlank()) onLaunchVoiceAiPrompt(transcript.trim())
                        else Toast.makeText(context, "Speak or enter text first", Toast.LENGTH_SHORT).show()
                    },
                    enabled = transcript.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ask Solución AI")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScientificCalculatorProWorkspace() {
    var expr by remember { mutableStateOf("sin(30) + sqrt(144) * 2") }
    val evalResult = remember(expr) { UniversalUtilityEngine.evaluateScientificMath(expr) }
    val history = remember { mutableStateListOf<Pair<String, String>>() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(expr.ifBlank { "0" }, style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
                val outText = evalResult.fold(
                    onSuccess = { v -> if (v % 1.0 == 0.0 && kotlin.math.abs(v) < 1e12) v.toLong().toString() else String.format(Locale.US, "%.8f", v).trimEnd('0').trimEnd('.') },
                    onFailure = { "Error: ${it.localizedMessage ?: "Invalid"}" }
                )
                Text(outText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("sci_calc_output"))
            }
        }
        OutlinedTextField(
            value = expr,
            onValueChange = { expr = it },
            label = { Text("Expression (sin, cos, tan, log, ln, sqrt, fact, pi, ^)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("sci_calc_input")
        )
        val keys = listOf("sin(", "cos(", "tan(", "sqrt(", "log(", "ln(", "fact(", "^", "(", ")", "pi", "e", "7", "8", "9", "/", "4", "5", "6", "*", "1", "2", "3", "-", "0", ".", "%", "+")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            keys.forEach { token ->
                FilterChip(selected = false, onClick = { expr += token }, label = { Text(token, fontFamily = FontFamily.Monospace) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    evalResult.onSuccess { v -> history.add(0, expr to String.format(Locale.US, "%.6f", v).trimEnd('0').trimEnd('.')) }
                },
                enabled = evalResult.isSuccess,
                modifier = Modifier.weight(1f)
            ) { Text("= Save History") }
            OutlinedButton(onClick = { if (expr.isNotEmpty()) expr = expr.dropLast(1) }) { Text("DEL") }
            OutlinedButton(onClick = { expr = "" }) { Text("CLR") }
        }
        history.take(5).forEach { (e, r) ->
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(e, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text("= $r", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun UniversalUnitConverterWorkspace() {
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    val units = remember(category) { UniversalUtilityEngine.getUnitsForCategory(category) }
    var fromUnit by remember(category) { mutableStateOf(units.first()) }
    var toUnit by remember(category) { mutableStateOf(units.getOrElse(1) { units.first() }) }
    var inputStr by remember { mutableStateOf("10") }
    val converted = remember(category, fromUnit, toUnit, inputStr) {
        UniversalUtilityEngine.convertUniversalUnit(category, fromUnit, toUnit, inputStr.toDoubleOrNull() ?: 0.0)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(UnitCategory.entries) { cat ->
                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
            }
        }
        MinimalSurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text("${inputStr.ifBlank { "0" }} $fromUnit =", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(String.format(Locale.US, "%.6f %s", converted, toUnit).trimEnd('0').trimEnd('.'), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
        OutlinedTextField(
            value = inputStr,
            onValueChange = { inputStr = it },
            label = { Text("Enter value") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("From Unit", style = MaterialTheme.typography.labelLarge)
            IconButton(onClick = { val tmp = fromUnit; fromUnit = toUnit; toUnit = tmp }) {
                Icon(Icons.Default.SwapHoriz, contentDescription = "Swap units")
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(units) { u -> FilterChip(selected = fromUnit == u, onClick = { fromUnit = u }, label = { Text(u) }) }
        }
        Text("To Unit", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(units) { u -> FilterChip(selected = toUnit == u, onClick = { toUnit = u }, label = { Text(u) }) }
        }
    }
}

@Composable
private fun LiveCurrencyConverterWorkspace(currencyState: UiState<CurrencyRatesData>) {
    val fallbackRates = remember {
        mapOf("USD" to 119.8, "EUR" to 129.4, "GBP" to 151.6, "SAR" to 31.9, "AED" to 32.6, "INR" to 1.42, "CAD" to 85.4, "AUD" to 77.9, "JPY" to 0.78, "MYR" to 26.8, "SGD" to 89.2, "BDT" to 1.0)
    }
    val ratesToBdt = remember(currencyState) {
        val live = (currencyState as? UiState.Success)?.data?.ratesToBdt.orEmpty()
        if (live.isNotEmpty()) fallbackRates + live + ("BDT" to 1.0) else fallbackRates
    }
    val codes = remember(ratesToBdt) { ratesToBdt.keys.sorted() }
    var fromCode by remember { mutableStateOf("USD") }
    var toCode by remember { mutableStateOf("BDT") }
    var amountStr by remember { mutableStateOf("100") }
    val amt = amountStr.toDoubleOrNull() ?: 0.0
    val converted = amt * (ratesToBdt[fromCode] ?: 1.0) / (ratesToBdt[toCode] ?: 1.0).coerceAtLeast(0.0001)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (currencyState is UiState.Success) "Live Market Reference (${currencyState.data.updatedUtc})" else "Offline Reference Rates",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(String.format(Locale.US, "%.2f %s = %.2f %s", amt, fromCode, converted, toCode), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
        OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Amount ($fromCode)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("From: $fromCode", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(onClick = { val t = fromCode; fromCode = toCode; toCode = t }) { Text("Swap") }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(codes) { c -> FilterChip(selected = fromCode == c, onClick = { fromCode = c }, label = { Text(c) }) }
        }
        Text("To: $toCode", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(codes) { c -> FilterChip(selected = toCode == c, onClick = { toCode = c }, label = { Text(c) }) }
        }
    }
}

@Composable
private fun QrCodeGeneratorWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var payload by remember { mutableStateOf("https://solucion.app") }
    val primaryColorInt = MaterialTheme.colorScheme.onSurface.toArgb()
    val qrBitmap = remember(payload, primaryColorInt) {
        QrCodeMatrixEncoder.renderBitmap(payload.ifBlank { "https://solucion.app" }, sizePx = 640, foregroundColor = primaryColorInt)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        MinimalSurfaceCard {
            Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "Generated QR code",
                    modifier = Modifier.size(220.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface),
                    contentScale = ContentScale.Fit
                )
            }
        }
        OutlinedTextField(value = payload, onValueChange = { payload = it.take(100) }, label = { Text("URL, Text, Contact, or Wi-Fi payload") }, minLines = 2, modifier = Modifier.fillMaxWidth().testTag("qr_payload_input"))
        Button(
            onClick = {
                scope.launch {
                    PdfToolkitUtils.saveBitmapAndGetShareUri(context, qrBitmap, "solucion_qr_${System.currentTimeMillis()}.png")
                        .onSuccess { (file, _) -> PdfToolkitUtils.shareFile(context, file, "image/png", "Share QR Code") }
                        .onFailure { Toast.makeText(context, it.localizedMessage ?: "Export failed", Toast.LENGTH_SHORT).show() }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Share High-Res QR PNG")
        }
    }
}

@Composable
private fun QrScannerAndInspectWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var previewBmp by remember { mutableStateOf<Bitmap?>(null) }
    var scannedInput by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) previewBmp = bmp
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) cameraLauncher.launch(null)
        else Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
    }
    val pickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { previewBmp = PdfUtils.decodeScaledBitmap(context, uri, 1200) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Capture a QR frame or import a QR screenshot via Photo Picker, then inspect or verify links safely.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) cameraLauncher.launch(null)
                        else camPermLauncher.launch(Manifest.permission.CAMERA)
                    }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Camera")
                        Spacer(Modifier.size(6.dp))
                        Text("Camera")
                    }
                    OutlinedButton(onClick = { pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery")
                        Spacer(Modifier.size(6.dp))
                        Text("Pick Image")
                    }
                }
                previewBmp?.let { bmp ->
                    Image(bitmap = bmp.asImageBitmap(), contentDescription = "QR capture preview", modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
                }
                OutlinedTextField(value = scannedInput, onValueChange = { scannedInput = it }, label = { Text("Paste decoded QR URL or payload to verify") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(scannedInput)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            if (safeUrl != null) context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                            else Toast.makeText(context, "Enter a valid HTTPS URL to open safely", Toast.LENGTH_SHORT).show()
                        },
                        enabled = safeUrl != null,
                        modifier = Modifier.weight(1f)
                    ) { Text("Open Safe Link") }
                    OutlinedButton(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("QR", scannedInput))
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    }, enabled = scannedInput.isNotBlank()) { Text("Copy") }
                }
            }
        }
    }
}

@Composable
private fun DocumentScannerWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pages = remember { mutableStateListOf<Bitmap>() }
    var highContrast by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) pages.add(bmp)
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) cameraLauncher.launch(null)
        else Toast.makeText(context, "Camera permission is required to scan", Toast.LENGTH_SHORT).show()
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                uris.forEach { uri -> PdfUtils.decodeScaledBitmap(context, uri, 1600)?.let { pages.add(it) } }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("High-Contrast B&W Scan Filter", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = highContrast, onCheckedChange = { highContrast = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) cameraLauncher.launch(null)
                        else camPermLauncher.launch(Manifest.permission.CAMERA)
                    }, modifier = Modifier.weight(1f)) { Text("Capture Page") }
                    OutlinedButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.weight(1f)) { Text("Add Photos") }
                }
                Text("${pages.size} page(s) ready", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                if (pages.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(pages.size) { idx ->
                            Box {
                                Image(bitmap = pages[idx].asImageBitmap(), contentDescription = "Scanned page ${idx + 1}", modifier = Modifier.size(96.dp, 128.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                                IconButton(onClick = { pages.removeAt(idx) }, modifier = Modifier.align(Alignment.TopEnd)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove page", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    Button(
                        onClick = {
                            busy = true
                            scope.launch {
                                val res = PdfToolkitUtils.bitmapsToPdf(context, pages.toList(), highContrast)
                                busy = false
                                res.onSuccess { PdfToolkitUtils.shareFile(context, it, "application/pdf", "Share Scanned PDF") }
                                    .onFailure { Toast.makeText(context, it.localizedMessage ?: "PDF export failed", Toast.LENGTH_SHORT).show() }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Text("Export & Share Multi-Page PDF")
                    }
                }
            }
        }
    }
}

@Composable
private fun TextToSpeechWorkspace() {
    val context = LocalContext.current
    var text by remember { mutableStateOf("Solución helps you think clearly, organize work faster, and communicate cleanly across languages.") }
    var rate by remember { mutableFloatStateOf(1.0f) }
    var pitch by remember { mutableFloatStateOf(1.0f) }
    var ready by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ready = true
            }
        }
        engine
    }
    DisposableEffect(tts) {
        onDispose { runCatching { tts.stop(); tts.shutdown() } }
    }

    MinimalSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Text to read aloud / check pronunciation") }, minLines = 4, modifier = Modifier.fillMaxWidth())
            Text("Speed: ${String.format(Locale.US, "%.2fx", rate)}", style = MaterialTheme.typography.labelMedium)
            Slider(value = rate, onValueChange = { rate = it }, valueRange = 0.5f..2.0f)
            Text("Pitch: ${String.format(Locale.US, "%.2fx", pitch)}", style = MaterialTheme.typography.labelMedium)
            Slider(value = pitch, onValueChange = { pitch = it }, valueRange = 0.6f..1.5f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (ready && text.isNotBlank()) {
                            tts.setSpeechRate(rate)
                            tts.setPitch(pitch)
                            tts.speak(text.take(3500), TextToSpeech.QUEUE_FLUSH, null, "tts_ws")
                        }
                    },
                    enabled = ready && text.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Speak Now")
                }
                OutlinedButton(onClick = { runCatching { tts.stop() } }) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop")
                    Spacer(Modifier.size(4.dp))
                    Text("Stop")
                }
            }
        }
    }
}

@Composable
private fun SpeechToTextWorkspace(onSaveNote: (title: String, body: String, tag: String) -> Unit) {
    val context = LocalContext.current
    var noteText by remember { mutableStateOf("") }
    val mic = rememberVoiceDictationController { spoken ->
        noteText = if (noteText.isBlank()) spoken else "$noteText\n$spoken"
    }
    MinimalSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MinimalBadgeChip(text = if (mic.isListening) "Recording Speech..." else "Ready to Dictate")
            OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("Live Dictated Text") }, minLines = 5, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { mic.startOrStop() }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Mic, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(if (mic.isListening) "Stop" else "Dictate")
                }
                OutlinedButton(onClick = {
                    if (noteText.isNotBlank()) {
                        onSaveNote("Voice Memo", noteText.trim(), "Voice")
                        Toast.makeText(context, "Saved to Smart Notes", Toast.LENGTH_SHORT).show()
                    }
                }, enabled = noteText.isNotBlank()) { Text("Save Note") }
                OutlinedButton(onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Speech", noteText))
                    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                }, enabled = noteText.isNotBlank()) { Text("Copy") }
            }
        }
    }
}

@Composable
private fun PdfMergerWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pickedUris = remember { mutableStateListOf<Uri>() }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            pickedUris.clear()
            pickedUris.addAll(uris)
            statusText = "${uris.size} PDF file(s) selected."
        }
    }

    MinimalSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { picker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Select 2+ PDF Files")
            }
            if (statusText.isNotBlank()) Text(statusText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            Button(
                onClick = {
                    busy = true
                    scope.launch {
                        val res = PdfToolkitUtils.mergePdfUris(context, pickedUris.toList())
                        busy = false
                        res.onSuccess { (file, pageCount) ->
                            statusText = "Merged $pageCount page(s): ${file.name}"
                            PdfToolkitUtils.shareFile(context, file, "application/pdf", "Share Merged PDF")
                        }.onFailure { statusText = it.localizedMessage ?: "Merge failed" }
                    }
                },
                enabled = pickedUris.size >= 2 && !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Merge & Share PDF")
            }
        }
    }
}

@Composable
private fun PdfSplitterWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var totalPages by remember { mutableIntStateOf(0) }
    var startStr by remember { mutableStateOf("1") }
    var endStr by remember { mutableStateOf("1") }
    var busy by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pickedUri = uri
            scope.launch {
                val (_, count) = PdfToolkitUtils.getUriSizeAndPageCount(context, uri)
                totalPages = count
                startStr = "1"
                endStr = count.coerceAtLeast(1).toString()
            }
        }
    }

    MinimalSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { picker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
                Text(if (pickedUri == null) "Select PDF to Split" else "PDF Loaded ($totalPages pages)")
            }
            if (totalPages > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = startStr, onValueChange = { startStr = it }, label = { Text("Start Page") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = endStr, onValueChange = { endStr = it }, label = { Text("End Page") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        val uri = pickedUri ?: return@Button
                        busy = true
                        scope.launch {
                            val s = startStr.toIntOrNull() ?: 1
                            val e = endStr.toIntOrNull() ?: totalPages
                            val res = PdfToolkitUtils.splitPdfUri(context, uri, s, e)
                            busy = false
                            res.onSuccess { (file, _) -> PdfToolkitUtils.shareFile(context, file, "application/pdf", "Share Extracted PDF") }
                                .onFailure { Toast.makeText(context, it.localizedMessage ?: "Split failed", Toast.LENGTH_SHORT).show() }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Extract Range & Share PDF")
                }
            }
        }
    }
}

@Composable
private fun PdfCompressorWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var preset by remember { mutableStateOf("Balanced (60%)") }
    var summary by remember { mutableStateOf<PdfCompressionSummary?>(null) }
    var busy by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { pickedUri = uri; summary = null }
    }

    MinimalSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { picker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
                Text(if (pickedUri == null) "Select PDF to Compress" else "Change PDF File")
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("Strong (35%)", "Balanced (60%)", "High Quality (80%)")) { p ->
                    FilterChip(selected = preset == p, onClick = { preset = p }, label = { Text(p) })
                }
            }
            Button(
                onClick = {
                    val uri = pickedUri ?: return@Button
                    busy = true
                    val (q, sc) = when {
                        preset.startsWith("Strong") -> 38 to 0.75f
                        preset.startsWith("Balanced") -> 58 to 1.0f
                        else -> 80 to 1.25f
                    }
                    scope.launch {
                        val res = PdfToolkitUtils.compressPdfUri(context, uri, q, sc)
                        busy = false
                        res.onSuccess { summary = it }
                            .onFailure { Toast.makeText(context, it.localizedMessage ?: "Compress failed", Toast.LENGTH_SHORT).show() }
                    }
                },
                enabled = pickedUri != null && !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Compress PDF")
            }
            summary?.let { s ->
                Text("Compressed ${s.pageCount} page(s): ${s.originalBytes / 1024} KB -> ${s.compressedBytes / 1024} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                OutlinedButton(onClick = { PdfToolkitUtils.shareFile(context, s.outputFile, "application/pdf", "Share Compressed PDF") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Share Compressed PDF")
                }
            }
        }
    }
}

@Composable
private fun FileConverterWorkspace() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf("Text -> PDF") }
    var textIn by remember { mutableStateOf("name,role,city\nXadi,Engineer,Dhaka\nAria,Designer,London") }
    var outputText by remember { mutableStateOf("") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { selectedBitmap = PdfUtils.decodeScaledBitmap(context, uri, 2000) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Text -> PDF", "CSV -> JSON", "JSON -> CSV", "Image PNG/JPG")) { m ->
                FilterChip(selected = mode == m, onClick = { mode = m; outputText = "" }, label = { Text(m) })
            }
        }
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (mode == "Image PNG/JPG") {
                    OutlinedButton(onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (selectedBitmap == null) "Pick Image to Convert" else "Pick Another Image")
                    }
                    selectedBitmap?.let { bmp ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = {
                                scope.launch {
                                    PdfToolkitUtils.saveBitmapAsGetOrShare(context, bmp, "converted_${System.currentTimeMillis()}.png", Bitmap.CompressFormat.PNG)
                                }
                            }, modifier = Modifier.weight(1f)) { Text("Save PNG") }
                            OutlinedButton(onClick = {
                                scope.launch {
                                    PdfToolkitUtils.saveBitmapAsGetOrShare(context, bmp, "converted_${System.currentTimeMillis()}.jpg", Bitmap.CompressFormat.JPEG)
                                }
                            }, modifier = Modifier.weight(1f)) { Text("Save JPG") }
                        }
                    }
                } else {
                    OutlinedTextField(value = textIn, onValueChange = { textIn = it }, label = { Text("Input Content ($mode)") }, minLines = 5, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            when (mode) {
                                "Text -> PDF" -> scope.launch {
                                    PdfToolkitUtils.exportCleanDocumentPdf(context, "solucion_text_${System.currentTimeMillis()}.pdf", "Converted Text Document", "Exported via Solución", textIn)
                                        .onSuccess { PdfToolkitUtils.shareFile(context, it, "application/pdf", "Share PDF") }
                                        .onFailure { Toast.makeText(context, it.localizedMessage ?: "Export failed", Toast.LENGTH_SHORT).show() }
                                }
                                "CSV -> JSON" -> outputText = UniversalUtilityEngine.csvToJson(textIn).getOrElse { "Error: ${it.localizedMessage}" }
                                "JSON -> CSV" -> outputText = UniversalUtilityEngine.jsonToCsv(textIn).getOrElse { "Error: ${it.localizedMessage}" }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Convert Now") }
                    if (outputText.isNotBlank()) {
                        OutlinedTextField(value = outputText, onValueChange = {}, readOnly = true, label = { Text("Converted Output") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

private suspend fun PdfToolkitUtils.saveBitmapAsGetOrShare(
    context: Context,
    bmp: Bitmap,
    fileName: String,
    format: Bitmap.CompressFormat
) {
    saveBitmapAndGetShareUri(context, bmp, fileName, format)
        .onSuccess { (file, _) ->
            val mime = if (format == Bitmap.CompressFormat.PNG) "image/png" else "image/jpeg"
            shareFile(context, file, mime, "Share Converted Image")
        }
        .onFailure { Toast.makeText(context, it.localizedMessage ?: "Save failed", Toast.LENGTH_SHORT).show() }
}

@Composable
private fun SmartClipboardWorkspace(
    savedJson: String,
    onSaveJson: (String) -> Unit
) {
    val context = LocalContext.current
    val cm = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }
    var draft by remember { mutableStateOf("") }
    val snippets = remember(savedJson) {
        val list = mutableStateListOf<String>()
        if (savedJson.isNotBlank()) {
            runCatching {
                val arr = JSONArray(savedJson)
                for (i in 0 until arr.length()) list.add(arr.optString(i))
            }
        }
        list
    }
    fun persist() {
        val arr = JSONArray()
        snippets.take(30).forEach { arr.put(it) }
        onSaveJson(arr.toString())
    }

    LaunchedEffect(Unit) {
        val clip = cm.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val txt = clip.getItemAt(0).coerceToText(context)?.toString().orEmpty()
            if (txt.isNotBlank() && draft.isBlank()) draft = txt
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = draft, onValueChange = { draft = it }, label = { Text("Active Snippet (${draft.length} chars)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { draft = draft.uppercase() }, modifier = Modifier.weight(1f)) { Text("UPPER") }
                    OutlinedButton(onClick = { draft = draft.lowercase() }, modifier = Modifier.weight(1f)) { Text("lower") }
                    OutlinedButton(onClick = { draft = draft.trim().replace(Regex("\\s+"), " ") }, modifier = Modifier.weight(1f)) { Text("Clean") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = {
                        if (draft.isNotBlank()) {
                            snippets.add(0, draft.trim())
                            persist()
                            Toast.makeText(context, "Snippet pinned", Toast.LENGTH_SHORT).show()
                        }
                    }, enabled = draft.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Pin Snippet") }
                    OutlinedButton(onClick = {
                        cm.setPrimaryClip(ClipData.newPlainText("Solución", draft))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    }, enabled = draft.isNotBlank()) { Text("Copy") }
                }
            }
        }
        snippets.forEachIndexed { idx, s ->
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(s, style = MaterialTheme.typography.bodySmall, maxLines = 3, modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        cm.setPrimaryClip(ClipData.newPlainText("Snippet", s))
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    }) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy") }
                    IconButton(onClick = { snippets.removeAt(idx); persist() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
