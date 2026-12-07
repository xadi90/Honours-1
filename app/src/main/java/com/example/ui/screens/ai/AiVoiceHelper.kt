package com.example.ui.screens.ai

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Locale

@Stable
class VoiceDictationController(
    private val context: Context,
    private val onResultText: (String) -> Unit,
    private val requestMicPermission: () -> Unit
) {
    var isListening by mutableStateOf(false)
        private set

    private var recognizer: SpeechRecognizer? = null

    fun startOrStop(languageTag: String = Locale.getDefault().toLanguageTag()) {
        if (isListening) {
            stop()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            requestMicPermission()
            return
        }
        startDirect(languageTag)
    }

    fun startDirect(languageTag: String = Locale.getDefault().toLanguageTag()) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Toast.makeText(context, "Speech recognition service is unavailable on this device.", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            recognizer?.destroy()
            val sr = SpeechRecognizer.createSpeechRecognizer(context)
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { isListening = true }
                override fun onBeginningOfSpeech() { isListening = true }
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() { isListening = false }
                override fun onError(error: Int) {
                    isListening = false
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (spoken.isNotBlank()) onResultText(spoken)
                }
                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer = sr
            isListening = true
            sr.startListening(intent)
        }.onFailure {
            isListening = false
            Toast.makeText(context, "Unable to start voice input.", Toast.LENGTH_SHORT).show()
        }
    }

    fun stop() {
        isListening = false
        runCatching { recognizer?.stopListening() }
    }

    fun release() {
        isListening = false
        runCatching { recognizer?.destroy() }
        recognizer = null
    }
}

@Composable
fun rememberVoiceDictationController(
    onResultText: (String) -> Unit
): VoiceDictationController {
    val context = LocalContext.current
    var controllerRef by remember { mutableStateOf<VoiceDictationController?>(null) }
    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            controllerRef?.startDirect()
        } else {
            Toast.makeText(context, "Microphone permission is required for voice input.", Toast.LENGTH_SHORT).show()
        }
    }
    val controller = remember(context) {
        VoiceDictationController(
            context = context,
            onResultText = onResultText,
            requestMicPermission = { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) }
        ).also { controllerRef = it }
    }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}

@Composable
fun rememberTtsSpeaker(): Pair<Boolean, (String) -> Unit> {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.US
                ready = true
            }
        }
        instance
    }
    DisposableEffect(tts) {
        onDispose {
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }
    val speak: (String) -> Unit = remember(tts, ready) {
        { text ->
            if (ready && text.isNotBlank()) {
                tts.speak(text.take(3500), TextToSpeech.QUEUE_FLUSH, null, "sol_tts_${System.currentTimeMillis()}")
            }
        }
    }
    return ready to speak
}
