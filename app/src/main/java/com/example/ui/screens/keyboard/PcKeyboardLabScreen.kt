package com.example.ui.screens.keyboard

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shortcut
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.FingerZone
import com.example.core.KeyKind
import com.example.core.KeyboardLabEngine
import com.example.core.KeyboardLabProgress
import com.example.core.PcKeySpec
import com.example.core.ShortcutChallenge
import com.example.core.TypingGameMode
import com.example.core.TypingLesson
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.components.SoftGlassSurface
import com.example.ui.theme.Emerald600
import kotlinx.coroutines.delay

enum class KeyboardLabTab(val id: String, val label: String, val icon: ImageVector) {
    PRACTICE("practice", "Practice", Icons.Default.Keyboard),
    COURSES("courses", "Courses", Icons.Default.School),
    SPEED_TEST("speed", "Speed Test", Icons.Default.Speed),
    SHORTCUTS("shortcuts", "Shortcuts", Icons.Default.Shortcut),
    GAMES("games", "8 Games", Icons.Default.Games),
    ANALYTICS("analytics", "Analytics", Icons.Default.Leaderboard),
    BANGLA("bangla", "Bangla & PC", Icons.Default.Language)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PcKeyboardLabScreen(
    progress: KeyboardLabProgress,
    onSaveProgress: (KeyboardLabProgress) -> Unit,
    onBackClick: () -> Unit,
    onOpenComputerSkills: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_SYSTEM, 35) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { toneGenerator?.release() } }
    }

    var activeTab by remember { mutableStateOf(KeyboardLabTab.PRACTICE) }
    var fullDesktopLayout by remember { mutableStateOf(false) }
    var showFingerGuide by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(true) }
    var hapticEnabled by remember { mutableStateOf(true) }

    // Modifier states
    var shiftActive by remember { mutableStateOf(false) }
    var capsLockActive by remember { mutableStateOf(false) }
    var ctrlActive by remember { mutableStateOf(false) }
    var altActive by remember { mutableStateOf(false) }
    var winActive by remember { mutableStateOf(false) }

    // Typing drill session state
    var activeLesson by remember { mutableStateOf<TypingLesson?>(null) }
    var activeGame by remember { mutableStateOf<TypingGameMode?>(null) }
    var targetPrompt by remember { mutableStateOf(KeyboardLabEngine.courses.first().text) }
    var typedInput by remember { mutableStateOf("") }
    var totalKeystrokes by remember { mutableIntStateOf(0) }
    var errorKeystrokes by remember { mutableIntStateOf(0) }
    var missedKeyMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var sessionStartMs by remember { mutableLongStateOf(0L) }
    var sessionCompletedBanner by remember { mutableStateOf<String?>(null) }
    var lastPressedKeyCode by remember { mutableStateOf("") }
    var lastKeyWasError by remember { mutableStateOf(false) }

    // Timed Speed Test state (1m default + 3m, 5m, 10m & Custom presets)
    var speedTestDurationSec by remember { mutableIntStateOf(60) }
    var speedTestRemainingSec by remember { mutableIntStateOf(60) }
    var speedTestRunning by remember { mutableStateOf(false) }
    var showCustomDurationDialog by remember { mutableStateOf(false) }
    var customDurationInput by remember { mutableStateOf("90") }

    // Interactive Bangla Avro Phonetic Practice Lab state
    var selectedBanglaDrillIdx by remember { mutableIntStateOf(0) }
    var banglaRomanInput by remember { mutableStateOf("") }

    // Falling words game state
    var fallingWords by remember { mutableStateOf(listOf("code", "kotlin", "focus")) }
    var fallingProgress by remember { mutableIntStateOf(0) }
    var fallingScore by remember { mutableIntStateOf(0) }

    // Shortcut trainer state
    var selectedShortcutCategory by remember { mutableStateOf("All") }
    val filteredShortcuts = remember(selectedShortcutCategory) {
        if (selectedShortcutCategory == "All") {
            KeyboardLabEngine.shortcutChallenges
        } else {
            KeyboardLabEngine.shortcutChallenges.filter { it.category == selectedShortcutCategory }
        }.ifEmpty { KeyboardLabEngine.shortcutChallenges }
    }
    var shortcutIndex by remember { mutableIntStateOf(0) }
    val currentShortcut: ShortcutChallenge = filteredShortcuts[shortcutIndex % filteredShortcuts.size]
    var shortcutFeedback by remember { mutableStateOf<String?>(null) }

    // Speed test countdown loop
    LaunchedEffect(speedTestRunning, activeTab) {
        if (speedTestRunning && activeTab == KeyboardLabTab.SPEED_TEST) {
            while (speedTestRunning && speedTestRemainingSec > 0) {
                delay(1000L)
                speedTestRemainingSec -= 1
            }
            if (speedTestRemainingSec == 0 && speedTestRunning) {
                speedTestRunning = false
                val correct = typedInput.indices.count { i ->
                    i < targetPrompt.length && typedInput[i] == targetPrompt[i]
                }
                val wpm = KeyboardLabEngine.computeWpm(correct, speedTestDurationSec * 1000L)
                val cpm = KeyboardLabEngine.computeCpm(totalKeystrokes, speedTestDurationSec * 1000L)
                val acc = KeyboardLabEngine.computeAccuracyPercent(correct, totalKeystrokes.coerceAtLeast(1))
                val updated = KeyboardLabEngine.recordSession(
                    current = progress,
                    wpm = wpm,
                    cpm = cpm,
                    accuracyPercent = acc,
                    durationSec = speedTestDurationSec,
                    wordsTyped = typedInput.split(" ").count { it.isNotBlank() },
                    modeLabel = "${speedTestDurationSec}s Speed Test",
                    missedChars = missedKeyMap,
                    errorCount = errorKeystrokes
                )
                onSaveProgress(updated)
                sessionCompletedBanner = "Speed Test Finished: $wpm WPM • $acc% Accuracy • $errorKeystrokes errors"
            }
        }
    }

    // Falling words loop
    LaunchedEffect(activeTab, activeGame) {
        if (activeTab == KeyboardLabTab.GAMES && activeGame == TypingGameMode.FALLING_WORDS) {
            while (activeTab == KeyboardLabTab.GAMES && activeGame == TypingGameMode.FALLING_WORDS) {
                delay(450L)
                fallingProgress = (fallingProgress + 8)
                if (fallingProgress >= 100) {
                    fallingProgress = 0
                    val pool = KeyboardLabEngine.gamePromptForMode(TypingGameMode.FALLING_WORDS).split(" ")
                    fallingWords = listOf(pool.random(), pool.random())
                }
            }
        }
    }

    fun resetDrill(newTarget: String, lesson: TypingLesson? = activeLesson, game: TypingGameMode? = activeGame) {
        activeLesson = lesson
        activeGame = game
        targetPrompt = newTarget
        typedInput = ""
        totalKeystrokes = 0
        errorKeystrokes = 0
        missedKeyMap = emptyMap()
        sessionStartMs = 0L
        sessionCompletedBanner = null
        lastKeyWasError = false
    }

    fun finishDrillSession(modeLabel: String, lessonId: String? = null) {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
        val correct = typedInput.indices.count { i -> i < targetPrompt.length && typedInput[i] == targetPrompt[i] }
        val wpm = KeyboardLabEngine.computeWpm(correct, elapsed)
        val cpm = KeyboardLabEngine.computeCpm(totalKeystrokes.coerceAtLeast(correct), elapsed)
        val acc = KeyboardLabEngine.computeAccuracyPercent(correct, totalKeystrokes.coerceAtLeast(1))
        val updated = KeyboardLabEngine.recordSession(
            current = progress,
            wpm = wpm,
            cpm = cpm,
            accuracyPercent = acc,
            durationSec = (elapsed / 1000L).toInt().coerceAtLeast(1),
            wordsTyped = targetPrompt.split(" ").count { it.isNotBlank() },
            modeLabel = modeLabel,
            missedChars = missedKeyMap,
            completedLessonId = lessonId,
            errorCount = errorKeystrokes
        )
        onSaveProgress(updated)
        sessionCompletedBanner = "Completed! $wpm WPM • $cpm CPM • $acc% Accuracy • $errorKeystrokes errors"
    }

    fun onVirtualKeyPressed(key: PcKeySpec) {
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 22) }
        }
        if (hapticEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        lastPressedKeyCode = key.code

        // Handle modifiers
        when (key.kind) {
            KeyKind.MODIFIER_SHIFT -> {
                shiftActive = !shiftActive
                return
            }
            KeyKind.MODIFIER_CAPS -> {
                capsLockActive = !capsLockActive
                return
            }
            KeyKind.MODIFIER_CTRL -> {
                ctrlActive = !ctrlActive
                return
            }
            KeyKind.MODIFIER_ALT -> {
                altActive = !altActive
                return
            }
            KeyKind.MODIFIER_WIN -> {
                winActive = !winActive
                return
            }
            else -> Unit
        }

        // Shortcut trainer handling
        if (activeTab == KeyboardLabTab.SHORTCUTS) {
            val requiredModMatches = when (currentShortcut.requiredModifier) {
                "CTRL" -> ctrlActive
                "ALT" -> altActive
                "WIN" -> winActive
                else -> false
            }
            val keyMatches = key.code.equals(currentShortcut.targetKeyCode, ignoreCase = true)
            if (requiredModMatches && keyMatches) {
                lastKeyWasError = false
                shortcutFeedback = "Correct! Executed ${currentShortcut.displayCombo} (${currentShortcut.title})"
                val updated = KeyboardLabEngine.recordSession(
                    current = progress,
                    wpm = progress.avgWpm.coerceAtLeast(25),
                    cpm = progress.avgWpm * 5,
                    accuracyPercent = 100,
                    durationSec = 5,
                    wordsTyped = 1,
                    modeLabel = "Shortcut: ${currentShortcut.displayCombo}",
                    missedChars = emptyMap(),
                    completedShortcutId = currentShortcut.id
                )
                onSaveProgress(updated)
                ctrlActive = false
                altActive = false
                winActive = false
                shiftActive = false
                shortcutIndex = (shortcutIndex + 1) % filteredShortcuts.size
            } else {
                lastKeyWasError = true
                shortcutFeedback = "Press ${currentShortcut.displayCombo} — tap ${currentShortcut.requiredModifier} first, then ${currentShortcut.targetKeyCode}"
            }
            return
        }

        if (key.kind == KeyKind.BACKSPACE) {
            if (typedInput.isNotEmpty()) {
                typedInput = typedInput.dropLast(1)
            }
            lastKeyWasError = false
            return
        }

        if (key.kind == KeyKind.FUNCTION_OR_NAV && key.outputChar == null) {
            return
        }

        val ch = when {
            key.kind == KeyKind.SPACE -> ' '
            key.kind == KeyKind.ENTER -> '\n'
            key.kind == KeyKind.TAB -> ' '
            else -> {
                val base = key.outputChar ?: return
                val isLetter = base.isLetter()
                val useUpper = if (isLetter) (shiftActive xor capsLockActive) else shiftActive
                val out = if (useUpper) (key.shiftChar ?: base.uppercaseChar()) else base
                if (shiftActive) shiftActive = false
                out
            }
        }

        if (sessionStartMs == 0L) {
            sessionStartMs = System.currentTimeMillis()
        }
        if (activeTab == KeyboardLabTab.SPEED_TEST && !speedTestRunning) {
            speedTestRunning = true
        }

        // Falling words arcade mode check
        if (activeTab == KeyboardLabTab.GAMES && activeGame == TypingGameMode.FALLING_WORDS) {
            val next = typedInput + ch
            val hitWord = fallingWords.firstOrNull { w -> next.endsWith(w, ignoreCase = false) }
            if (hitWord != null) {
                fallingScore += 15
                val pool = KeyboardLabEngine.gamePromptForMode(TypingGameMode.FALLING_WORDS).split(" ")
                fallingWords = fallingWords.filterNot { it == hitWord } + pool.random()
                typedInput = ""
                lastKeyWasError = false
            } else {
                typedInput = next.takeLast(24)
            }
            return
        }

        totalKeystrokes += 1
        val expectedChar = targetPrompt.getOrNull(typedInput.length)
        if (expectedChar != null && ch != expectedChar) {
            errorKeystrokes += 1
            lastKeyWasError = true
            val keyLabel = expectedChar.uppercaseChar().toString()
            missedKeyMap = missedKeyMap + (keyLabel to ((missedKeyMap[keyLabel] ?: 0) + 1))

            if (activeTab == KeyboardLabTab.GAMES && activeGame == TypingGameMode.ERROR_FREE) {
                resetDrill(targetPrompt, null, TypingGameMode.ERROR_FREE)
                sessionCompletedBanner = "Error detected! Streak reset — try cleanly!"
                return
            }
        } else {
            lastKeyWasError = false
        }

        if (typedInput.length < targetPrompt.length) {
            typedInput += ch
        }

        if (typedInput.length >= targetPrompt.length && activeTab != KeyboardLabTab.SPEED_TEST) {
            finishDrillSession(
                modeLabel = activeLesson?.title ?: activeGame?.title ?: "Practice Drill",
                lessonId = activeLesson?.id
            )
        }
    }

    val liveElapsedMs = if (sessionStartMs > 0L) (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(400L) else 0L
    val correctCount = remember(typedInput, targetPrompt) {
        typedInput.indices.count { i -> i < targetPrompt.length && typedInput[i] == targetPrompt[i] }
    }
    val liveWpm = KeyboardLabEngine.computeWpm(correctCount, liveElapsedMs)
    val liveAcc = KeyboardLabEngine.computeAccuracyPercent(correctCount, totalKeystrokes.coerceAtLeast(1))
    val nextExpectedChar = targetPrompt.getOrNull(typedInput.length)

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HonoursTopBar(
                title = "PC Keyboard Learning Lab",
                subtitle = "Learn Computer Typing Without a PC",
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = { showFingerGuide = !showFingerGuide }) {
                        Icon(
                            Icons.Default.Palette,
                            contentDescription = "Toggle finger color guide",
                            tint = if (showFingerGuide) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { soundEnabled = !soundEnabled }) {
                        Icon(
                            if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Toggle key sound"
                        )
                    }
                    IconButton(onClick = { hapticEnabled = !hapticEnabled }) {
                        Icon(
                            Icons.Default.TouchApp,
                            contentDescription = "Toggle vibration feedback",
                            tint = if (hapticEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )

            // 7 Lab Mode Tabs
            LazyRow(
                modifier = Modifier.testTag("keyboard_tabs_row"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(KeyboardLabTab.entries) { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = {
                            activeTab = tab
                            sessionCompletedBanner = null
                            when (tab) {
                                KeyboardLabTab.COURSES -> {
                                    val first = KeyboardLabEngine.courses.first()
                                    resetDrill(first.text, first, null)
                                }
                                KeyboardLabTab.SPEED_TEST -> {
                                    speedTestRunning = false
                                    speedTestRemainingSec = speedTestDurationSec
                                    resetDrill(KeyboardLabEngine.speedTestPromptForDuration(speedTestDurationSec), null, null)
                                }
                                KeyboardLabTab.GAMES -> {
                                    val g = activeGame ?: TypingGameMode.SPEED_CHALLENGE
                                    resetDrill(KeyboardLabEngine.gamePromptForMode(g), null, g)
                                }
                                else -> Unit
                            }
                        },
                        leadingIcon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag("keyboard_tab_${tab.id}")
                    )
                }
            }

            // Middle Workspace Area (Scrollable Controls + Prompt Display)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    KeyboardLabTab.ANALYTICS -> {
                        item {
                            SoftGlassSurface(tinted = true, modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Typing Performance & Heatmap", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        StatPillCard("Best WPM", "${progress.bestWpm}", Modifier.weight(1f))
                                        StatPillCard("Avg Acc", "${progress.avgAccuracy}%", Modifier.weight(1f))
                                        StatPillCard("Streak", "${progress.streakDays}d", Modifier.weight(1f))
                                        StatPillCard("Sessions", "${progress.totalSessions}", Modifier.weight(1f))
                                    }
                                    Text("Words Typed: ${progress.totalWordsTyped} • Lessons: ${progress.completedLessonIds.size}/${KeyboardLabEngine.courses.size}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        if (progress.weakKeys.isNotEmpty()) {
                            item {
                                SoftGlassSurface(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("Weak Keys Heatmap (Most Missed)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        val topWeak = progress.weakKeys.entries.sortedByDescending { it.value }.take(8)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            topWeak.forEach { (keyName, misses) ->
                                                MinimalBadgeChip(
                                                    text = "'$keyName' • $misses miss",
                                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            SoftGlassSurface(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Recent Typing Tests", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (progress.history.isEmpty()) {
                                        Text("Complete any Speed Test, Course, or Game to see session logs here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        progress.history.take(8).forEach { rec ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(rec.modeLabel, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                Text("${rec.wpm} WPM • ${rec.accuracyPercent}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Button(onClick = onOpenComputerSkills, modifier = Modifier.fillMaxWidth()) {
                                Text("Explore ${ComputerSkillsCatalog.modules.size} Computer Skills Modules →")
                            }
                        }
                    }

                    KeyboardLabTab.BANGLA -> {
                        val activeBanglaDrill = KeyboardLabEngine.banglaPracticeDrills[
                            selectedBanglaDrillIdx % KeyboardLabEngine.banglaPracticeDrills.size
                        ]
                        val transliteratedPreview = KeyboardLabEngine.transliterateAvroPhonetic(banglaRomanInput)
                        val isExactDrillMatch = transliteratedPreview.trim() == activeBanglaDrill.second.trim()

                        item {
                            SoftGlassSurface(tinted = true, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Interactive Avro Phonetic Practice Lab",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Select a Bangla target phrase and type its Roman phonetic spelling below to see live Bangla Unicode conversion:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(KeyboardLabEngine.banglaPracticeDrills.size) { idx ->
                                            val drill = KeyboardLabEngine.banglaPracticeDrills[idx]
                                            FilterChip(
                                                selected = selectedBanglaDrillIdx == idx,
                                                onClick = {
                                                    selectedBanglaDrillIdx = idx
                                                    banglaRomanInput = ""
                                                },
                                                label = { Text(drill.second, maxLines = 1) },
                                                modifier = Modifier.testTag("bangla_drill_chip_$idx")
                                            )
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Target Bangla: ${activeBanglaDrill.second}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text("Phonetic Hint: ${activeBanglaDrill.first}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    OutlinedTextField(
                                        value = banglaRomanInput,
                                        onValueChange = { banglaRomanInput = it },
                                        label = { Text("Type phonetic Roman text (e.g. ami bangla)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("bangla_avro_input")
                                    )
                                    Surface(
                                        color = if (isExactDrillMatch) Emerald600.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (isExactDrillMatch) Emerald600 else MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = if (transliteratedPreview.isBlank()) "Live Bangla Preview: ..." else "Live Bangla Preview: $transliteratedPreview",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isExactDrillMatch) Emerald600 else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.testTag("bangla_avro_preview")
                                            )
                                            if (isExactDrillMatch) {
                                                Text("Perfect phonetic match!", style = MaterialTheme.typography.labelMedium, color = Emerald600, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            SoftGlassSurface(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Avro Phonetic Bengali Reference", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    KeyboardLabEngine.avroPhoneticExamples.forEach { (roman, bangla, note) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("`$roman` → $bangla", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f).padding(start = 10.dp))
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            SoftGlassSurface(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Mobile Keyboard → Physical PC Transition", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    KeyboardLabEngine.mobileVsPcDifferences.forEach { (title, desc) ->
                                        Column {
                                            Text("• $title", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Interactive Typing Prompt / Speed / Shortcuts / Courses / Games HUD
                        item {
                            SoftGlassSurface(tinted = true, modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Live WPM / Acc / Errors HUD Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.horizontalScroll(rememberScrollState()).weight(1f)
                                        ) {
                                            MinimalBadgeChip(text = "$liveWpm WPM")
                                            MinimalBadgeChip(text = "$liveAcc% Acc")
                                            MinimalBadgeChip(
                                                text = "$errorKeystrokes Err",
                                                containerColor = if (errorKeystrokes > 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = if (errorKeystrokes > 0) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (activeTab == KeyboardLabTab.SPEED_TEST) {
                                                val mm = speedTestRemainingSec / 60
                                                val ss = speedTestRemainingSec % 60
                                                MinimalBadgeChip(text = "%d:%02d".format(mm, ss))
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            FilterChip(
                                                selected = fullDesktopLayout,
                                                onClick = { fullDesktopLayout = !fullDesktopLayout },
                                                label = { Text(if (fullDesktopLayout) "104-Key Full" else "Compact PC", maxLines = 1) },
                                                modifier = Modifier.testTag("keyboard_layout_toggle")
                                            )
                                            IconButton(
                                                onClick = {
                                                    speedTestRunning = false
                                                    speedTestRemainingSec = speedTestDurationSec
                                                    resetDrill(targetPrompt)
                                                }
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = "Reset drill")
                                            }
                                        }
                                    }

                                    // Context Selector per sub-tab
                                    when (activeTab) {
                                        KeyboardLabTab.COURSES -> {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(KeyboardLabEngine.courses) { lesson ->
                                                    val done = progress.completedLessonIds.contains(lesson.id)
                                                    FilterChip(
                                                        selected = activeLesson?.id == lesson.id,
                                                        onClick = { resetDrill(lesson.text, lesson, null) },
                                                        leadingIcon = if (done) {
                                                            { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp)) }
                                                        } else null,
                                                        label = { Text("${lesson.level}: ${lesson.title.substringBefore(" (")}", maxLines = 1) }
                                                    )
                                                }
                                            }
                                        }
                                        KeyboardLabTab.SPEED_TEST -> {
                                            LazyRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val presets = listOf(60, 180, 300, 600)
                                                items(presets) { sec ->
                                                    FilterChip(
                                                        selected = speedTestDurationSec == sec,
                                                        onClick = {
                                                            speedTestDurationSec = sec
                                                            speedTestRemainingSec = sec
                                                            speedTestRunning = false
                                                            resetDrill(KeyboardLabEngine.speedTestPromptForDuration(sec), null, null)
                                                        },
                                                        label = { Text("${sec / 60}m") },
                                                        modifier = Modifier.testTag("speed_test_duration_$sec")
                                                    )
                                                }
                                                item {
                                                    val isCustom = !presets.contains(speedTestDurationSec)
                                                    FilterChip(
                                                        selected = isCustom,
                                                        onClick = { showCustomDurationDialog = true },
                                                        label = {
                                                            Text(if (isCustom) "Custom (${speedTestDurationSec}s)" else "Custom")
                                                        },
                                                        modifier = Modifier.testTag("speed_test_duration_custom")
                                                    )
                                                }
                                            }
                                        }
                                        KeyboardLabTab.SHORTCUTS -> {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(listOf("All", "Windows", "Browser", "Word", "Excel")) { cat ->
                                                    FilterChip(
                                                        selected = selectedShortcutCategory == cat,
                                                        onClick = {
                                                            selectedShortcutCategory = cat
                                                            shortcutIndex = 0
                                                            shortcutFeedback = null
                                                        },
                                                        label = { Text(cat) }
                                                    )
                                                }
                                            }
                                        }
                                        KeyboardLabTab.GAMES -> {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(TypingGameMode.entries) { game ->
                                                    FilterChip(
                                                        selected = activeGame == game,
                                                        onClick = {
                                                            fallingScore = 0
                                                            resetDrill(KeyboardLabEngine.gamePromptForMode(game), null, game)
                                                        },
                                                        label = { Text(game.title, maxLines = 1) }
                                                    )
                                                }
                                            }
                                        }
                                        else -> Unit
                                    }

                                    // Display Zone
                                    if (activeTab == KeyboardLabTab.SHORTCUTS) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "${currentShortcut.category} Shortcut (${(shortcutIndex % filteredShortcuts.size) + 1}/${filteredShortcuts.size}) • Mastered: ${progress.completedShortcutIds.size}/${KeyboardLabEngine.shortcutChallenges.size}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = currentShortcut.displayCombo,
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(currentShortcut.description, style = MaterialTheme.typography.bodySmall)
                                                if (!shortcutFeedback.isNullOrBlank()) {
                                                    Text(
                                                        text = shortcutFeedback.orEmpty(),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (lastKeyWasError) MaterialTheme.colorScheme.error else Emerald600,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    } else if (activeTab == KeyboardLabTab.GAMES && activeGame == TypingGameMode.FALLING_WORDS) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Falling Words Score: $fallingScore", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                    Text("Typed: $typedInput", fontFamily = FontFamily.Monospace)
                                                }
                                                LinearProgressIndicator(
                                                    progress = { (fallingProgress / 100f).coerceIn(0f, 1f) },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    fallingWords.forEach { w ->
                                                        MinimalBadgeChip(text = w)
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        // Character-by-character colorized prompt display
                                        val primaryColor = MaterialTheme.colorScheme.primary
                                        val errorColor = MaterialTheme.colorScheme.error
                                        val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        val annotated = remember(targetPrompt, typedInput) {
                                            buildAnnotatedString {
                                                for (i in targetPrompt.indices) {
                                                    val targetCh = targetPrompt[i]
                                                    when {
                                                        i < typedInput.length && typedInput[i] == targetCh -> {
                                                            withStyle(SpanStyle(color = Emerald600, fontWeight = FontWeight.SemiBold)) {
                                                                append(targetCh)
                                                            }
                                                        }
                                                        i < typedInput.length -> {
                                                            withStyle(SpanStyle(color = errorColor, background = errorColor.copy(alpha = 0.16f), fontWeight = FontWeight.Bold)) {
                                                                append(targetCh)
                                                            }
                                                        }
                                                        i == typedInput.length -> {
                                                            withStyle(SpanStyle(color = primaryColor, background = primaryColor.copy(alpha = 0.22f), fontWeight = FontWeight.Bold)) {
                                                                append(if (targetCh == ' ') '␣' else targetCh)
                                                            }
                                                        }
                                                        else -> {
                                                            withStyle(SpanStyle(color = mutedColor)) {
                                                                append(targetCh)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = annotated,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = FontFamily.Monospace,
                                                    lineHeight = 24.sp
                                                ),
                                                modifier = Modifier
                                                    .padding(14.dp)
                                                    .testTag("keyboard_prompt_display")
                                            )
                                        }
                                    }

                                    sessionCompletedBanner?.let { banner ->
                                        Surface(
                                            color = Emerald600.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Emerald600)
                                                Text(banner, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Emerald600)
                                            }
                                        }
                                    }

                                    if (showFingerGuide) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(FingerZone.entries) { zone ->
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(10.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(zone.color)
                                                    )
                                                    Text(zone.label, style = MaterialTheme.typography.labelSmall)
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

            // Bottom Interactive PC Keyboard Hardware Simulator (Always pinned & responsive on Drill tabs!)
            if (activeTab != KeyboardLabTab.ANALYTICS && activeTab != KeyboardLabTab.BANGLA) {
                PcHardwareKeyboardPanel(
                    fullDesktopLayout = fullDesktopLayout,
                    showFingerGuide = showFingerGuide,
                    shiftActive = shiftActive,
                    capsLockActive = capsLockActive,
                    ctrlActive = ctrlActive,
                    altActive = altActive,
                    winActive = winActive,
                    nextExpectedChar = if (activeTab == KeyboardLabTab.SHORTCUTS) null else nextExpectedChar,
                    shortcutHighlightMod = if (activeTab == KeyboardLabTab.SHORTCUTS) currentShortcut.requiredModifier else null,
                    shortcutHighlightKey = if (activeTab == KeyboardLabTab.SHORTCUTS) currentShortcut.targetKeyCode else null,
                    lastPressedKeyCode = lastPressedKeyCode,
                    lastKeyWasError = lastKeyWasError,
                    onKeyPress = ::onVirtualKeyPressed
                )
            }
        }
    }

    if (showCustomDurationDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDurationDialog = false },
            title = { Text("Custom Speed Test Duration") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter duration in seconds (15 to 1800 seconds):", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = customDurationInput,
                        onValueChange = { raw -> customDurationInput = raw.filter { it.isDigit() }.take(4) },
                        label = { Text("Seconds") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("custom_speed_duration_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = (customDurationInput.toIntOrNull() ?: 90).coerceIn(15, 1800)
                        speedTestDurationSec = parsed
                        speedTestRemainingSec = parsed
                        speedTestRunning = false
                        resetDrill(KeyboardLabEngine.speedTestPromptForDuration(parsed), null, null)
                        showCustomDurationDialog = false
                    },
                    modifier = Modifier.testTag("custom_speed_duration_apply")
                ) {
                    Text("Start Custom")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDurationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatPillCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PcHardwareKeyboardPanel(
    fullDesktopLayout: Boolean,
    showFingerGuide: Boolean,
    shiftActive: Boolean,
    capsLockActive: Boolean,
    ctrlActive: Boolean,
    altActive: Boolean,
    winActive: Boolean,
    nextExpectedChar: Char?,
    shortcutHighlightMod: String?,
    shortcutHighlightKey: String?,
    lastPressedKeyCode: String,
    lastKeyWasError: Boolean,
    onKeyPress: (PcKeySpec) -> Unit
) {
    SoftGlassSurface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        elevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (!fullDesktopLayout) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                KeyboardLabEngine.mainCompactRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        row.forEach { key ->
                            PcKeyButton(
                                key = key,
                                showFingerGuide = showFingerGuide,
                                shiftActive = shiftActive,
                                capsLockActive = capsLockActive,
                                ctrlActive = ctrlActive,
                                altActive = altActive,
                                winActive = winActive,
                                isTargetCue = isKeyTargetCue(key, nextExpectedChar, shortcutHighlightMod, shortcutHighlightKey),
                                isLastError = lastKeyWasError && lastPressedKeyCode == key.code,
                                onClick = { onKeyPress(key) },
                                modifier = Modifier
                                    .weight(key.widthWeight)
                                    .height(42.dp)
                            )
                        }
                    }
                }
            }
        } else {
            // Full 104-Key Horizontally Scrollable Desktop Layout (F1-F12 + Main + Nav + Numpad)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Row 0: Function Keys F1-F12 + PrtSc/Del
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    KeyboardLabEngine.functionRow.forEach { key ->
                        PcKeyButton(
                            key = key,
                            showFingerGuide = showFingerGuide,
                            shiftActive = shiftActive,
                            capsLockActive = capsLockActive,
                            ctrlActive = ctrlActive,
                            altActive = altActive,
                            winActive = winActive,
                            isTargetCue = false,
                            isLastError = lastKeyWasError && lastPressedKeyCode == key.code,
                            onClick = { onKeyPress(key) },
                            modifier = Modifier
                                .width((key.widthWeight * 40).dp)
                                .height(34.dp)
                        )
                    }
                }

                // Main Section + Nav Cluster + Numpad side by side
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        KeyboardLabEngine.mainCompactRows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                row.forEach { key ->
                                    PcKeyButton(
                                        key = key,
                                        showFingerGuide = showFingerGuide,
                                        shiftActive = shiftActive,
                                        capsLockActive = capsLockActive,
                                        ctrlActive = ctrlActive,
                                        altActive = altActive,
                                        winActive = winActive,
                                        isTargetCue = isKeyTargetCue(key, nextExpectedChar, shortcutHighlightMod, shortcutHighlightKey),
                                        isLastError = lastKeyWasError && lastPressedKeyCode == key.code,
                                        onClick = { onKeyPress(key) },
                                        modifier = Modifier
                                            .width((key.widthWeight * 38).dp)
                                            .height(40.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Navigation & Arrow Cluster
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        KeyboardLabEngine.navigationCluster.forEach { navRow ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                navRow.forEach { key ->
                                    PcKeyButton(
                                        key = key,
                                        showFingerGuide = showFingerGuide,
                                        shiftActive = shiftActive,
                                        capsLockActive = capsLockActive,
                                        ctrlActive = ctrlActive,
                                        altActive = altActive,
                                        winActive = winActive,
                                        isTargetCue = false,
                                        isLastError = lastKeyWasError && lastPressedKeyCode == key.code,
                                        onClick = { onKeyPress(key) },
                                        modifier = Modifier.width(42.dp).height(40.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Full Numpad
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        KeyboardLabEngine.numpadRows.forEach { numRow ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                numRow.forEach { key ->
                                    PcKeyButton(
                                        key = key,
                                        showFingerGuide = showFingerGuide,
                                        shiftActive = shiftActive,
                                        capsLockActive = capsLockActive,
                                        ctrlActive = ctrlActive,
                                        altActive = altActive,
                                        winActive = winActive,
                                        isTargetCue = isKeyTargetCue(key, nextExpectedChar, shortcutHighlightMod, shortcutHighlightKey),
                                        isLastError = lastKeyWasError && lastPressedKeyCode == key.code,
                                        onClick = { onKeyPress(key) },
                                        modifier = Modifier
                                            .width((key.widthWeight * 40).dp)
                                            .height(40.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun isKeyTargetCue(
    key: PcKeySpec,
    nextExpectedChar: Char?,
    shortcutHighlightMod: String?,
    shortcutHighlightKey: String?
): Boolean {
    if (shortcutHighlightMod != null && shortcutHighlightKey != null) {
        if (key.code == shortcutHighlightKey) return true
        return when (shortcutHighlightMod) {
            "CTRL" -> key.kind == KeyKind.MODIFIER_CTRL
            "ALT" -> key.kind == KeyKind.MODIFIER_ALT
            "WIN" -> key.kind == KeyKind.MODIFIER_WIN
            else -> false
        }
    }
    if (nextExpectedChar == null) return false
    return key.outputChar == nextExpectedChar || key.shiftChar == nextExpectedChar
}

@Composable
private fun PcKeyButton(
    key: PcKeySpec,
    showFingerGuide: Boolean,
    shiftActive: Boolean,
    capsLockActive: Boolean,
    ctrlActive: Boolean,
    altActive: Boolean,
    winActive: Boolean,
    isTargetCue: Boolean,
    isLastError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isModLatched = when (key.kind) {
        KeyKind.MODIFIER_SHIFT -> shiftActive
        KeyKind.MODIFIER_CAPS -> capsLockActive
        KeyKind.MODIFIER_CTRL -> ctrlActive
        KeyKind.MODIFIER_ALT -> altActive
        KeyKind.MODIFIER_WIN -> winActive
        else -> false
    }

    val targetColor = when {
        isLastError -> MaterialTheme.colorScheme.errorContainer
        isModLatched -> MaterialTheme.colorScheme.primary
        isTargetCue -> MaterialTheme.colorScheme.primaryContainer
        showFingerGuide -> key.fingerZone.color.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surface
    }
    val bgColor by animateColorAsState(targetValue = targetColor, label = "key_bg")
    val borderColor = when {
        isTargetCue -> MaterialTheme.colorScheme.primary
        showFingerGuide -> key.fingerZone.color.copy(alpha = 0.48f)
        else -> MaterialTheme.colorScheme.outline
    }

    val displayText = if (key.kind == KeyKind.CHARACTER && key.outputChar?.isLetter() == true) {
        if (shiftActive xor capsLockActive) key.shiftLabel else key.primaryLabel
    } else if (shiftActive && key.kind == KeyKind.CHARACTER) {
        key.shiftLabel
    } else {
        key.primaryLabel
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(if (isTargetCue) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.testTag("pc_key_${key.code}")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(
                text = displayText,
                fontSize = if (displayText.length > 3) 9.sp else 12.sp,
                fontWeight = if (isModLatched || isTargetCue) FontWeight.Bold else FontWeight.Medium,
                color = if (isModLatched) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
