package com.example.core

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.KeyFingerIndexLeft
import com.example.ui.theme.KeyFingerIndexRight
import com.example.ui.theme.KeyFingerMiddleLeft
import com.example.ui.theme.KeyFingerMiddleRight
import com.example.ui.theme.KeyFingerPinkyLeft
import com.example.ui.theme.KeyFingerPinkyRight
import com.example.ui.theme.KeyFingerRingLeft
import com.example.ui.theme.KeyFingerRingRight
import com.example.ui.theme.KeyFingerThumb
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

enum class FingerZone(val label: String, val color: Color) {
    LEFT_PINKY("Left Pinky", KeyFingerPinkyLeft),
    LEFT_RING("Left Ring", KeyFingerRingLeft),
    LEFT_MIDDLE("Left Middle", KeyFingerMiddleLeft),
    LEFT_INDEX("Left Index", KeyFingerIndexLeft),
    THUMB("Thumbs (Space)", KeyFingerThumb),
    RIGHT_INDEX("Right Index", KeyFingerIndexRight),
    RIGHT_MIDDLE("Right Middle", KeyFingerMiddleRight),
    RIGHT_RING("Right Ring", KeyFingerRingRight),
    RIGHT_PINKY("Right Pinky", KeyFingerPinkyRight)
}

enum class KeyKind {
    CHARACTER,
    MODIFIER_SHIFT,
    MODIFIER_CAPS,
    MODIFIER_CTRL,
    MODIFIER_ALT,
    MODIFIER_WIN,
    ENTER,
    BACKSPACE,
    TAB,
    SPACE,
    FUNCTION_OR_NAV
}

data class PcKeySpec(
    val code: String,
    val primaryLabel: String,
    val shiftLabel: String = primaryLabel.uppercase(),
    val widthWeight: Float = 1f,
    val fingerZone: FingerZone = FingerZone.LEFT_INDEX,
    val kind: KeyKind = KeyKind.CHARACTER,
    val outputChar: Char? = null,
    val shiftChar: Char? = outputChar?.uppercaseChar()
)

data class TypingLesson(
    val id: String,
    val level: String, // Beginner, Intermediate, Advanced
    val title: String,
    val description: String,
    val text: String,
    val targetWpm: Int
)

data class ShortcutChallenge(
    val id: String,
    val category: String, // Windows, Browser, Word, Excel
    val title: String,
    val description: String,
    val requiredModifier: String, // CTRL, ALT, WIN
    val targetKeyCode: String,
    val displayCombo: String
)

enum class TypingGameMode(val id: String, val title: String, val subtitle: String) {
    SPEED_CHALLENGE("speed", "Speed Challenge", "Beat 40+ WPM cleanly in 30 seconds"),
    ACCURACY_CHALLENGE("accuracy", "Accuracy Challenge", "Reach 98%+ accuracy without rush"),
    WORD_RACE("word_race", "Word Race", "Type 25 high-frequency English words fast"),
    DAILY_CHALLENGE("daily", "Daily Challenge", "Today's curated typing sprint"),
    RANDOM_KEYS("random_keys", "Random Key Drill", "Sharpen reflex finger placement"),
    NUMBER_CHALLENGE("numbers", "Number & Numpad Drill", "Master digits, math & symbols"),
    FALLING_WORDS("falling_words", "Falling Words Arcade", "Type falling words before they drop"),
    ERROR_FREE("error_free", "Error-Free Streak", "Zero mistakes allowed — 1 typo resets")
}

data class TypingTestRecord(
    val timestampMs: Long,
    val wpm: Int,
    val cpm: Int,
    val accuracyPercent: Int,
    val durationSec: Int,
    val modeLabel: String,
    val errorCount: Int = 0
)

data class KeyboardLabProgress(
    val bestWpm: Int = 0,
    val totalSessions: Int = 0,
    val totalWordsTyped: Int = 0,
    val avgWpm: Int = 0,
    val avgAccuracy: Int = 0,
    val streakDays: Int = 1,
    val lastPracticeDay: Long = 0L,
    val completedLessonIds: Set<String> = emptySet(),
    val completedShortcutIds: Set<String> = emptySet(),
    val weakKeys: Map<String, Int> = emptyMap(),
    val history: List<TypingTestRecord> = emptyList()
)

object KeyboardLabEngine {

    val mainCompactRows: List<List<PcKeySpec>> = listOf(
        listOf(
            charKey("`", "~", FingerZone.LEFT_PINKY),
            charKey("1", "!", FingerZone.LEFT_PINKY),
            charKey("2", "@", FingerZone.LEFT_RING),
            charKey("3", "#", FingerZone.LEFT_MIDDLE),
            charKey("4", "$", FingerZone.LEFT_INDEX),
            charKey("5", "%", FingerZone.LEFT_INDEX),
            charKey("6", "^", FingerZone.RIGHT_INDEX),
            charKey("7", "&", FingerZone.RIGHT_INDEX),
            charKey("8", "*", FingerZone.RIGHT_MIDDLE),
            charKey("9", "(", FingerZone.RIGHT_RING),
            charKey("0", ")", FingerZone.RIGHT_PINKY),
            charKey("-", "_", FingerZone.RIGHT_PINKY),
            charKey("=", "+", FingerZone.RIGHT_PINKY),
            PcKeySpec("BACKSPACE", "⌫", "⌫", 1.7f, FingerZone.RIGHT_PINKY, KeyKind.BACKSPACE)
        ),
        listOf(
            PcKeySpec("TAB", "Tab", "Tab", 1.35f, FingerZone.LEFT_PINKY, KeyKind.TAB, '\t', '\t'),
            alphaKey('q', FingerZone.LEFT_PINKY),
            alphaKey('w', FingerZone.LEFT_RING),
            alphaKey('e', FingerZone.LEFT_MIDDLE),
            alphaKey('r', FingerZone.LEFT_INDEX),
            alphaKey('t', FingerZone.LEFT_INDEX),
            alphaKey('y', FingerZone.RIGHT_INDEX),
            alphaKey('u', FingerZone.RIGHT_INDEX),
            alphaKey('i', FingerZone.RIGHT_MIDDLE),
            alphaKey('o', FingerZone.RIGHT_RING),
            alphaKey('p', FingerZone.RIGHT_PINKY),
            charKey("[", "{", FingerZone.RIGHT_PINKY),
            charKey("]", "}", FingerZone.RIGHT_PINKY),
            charKey("\\", "|", FingerZone.RIGHT_PINKY, 1.15f)
        ),
        listOf(
            PcKeySpec("CAPS", "Caps", "CAPS", 1.55f, FingerZone.LEFT_PINKY, KeyKind.MODIFIER_CAPS),
            alphaKey('a', FingerZone.LEFT_PINKY),
            alphaKey('s', FingerZone.LEFT_RING),
            alphaKey('d', FingerZone.LEFT_MIDDLE),
            alphaKey('f', FingerZone.LEFT_INDEX),
            alphaKey('g', FingerZone.LEFT_INDEX),
            alphaKey('h', FingerZone.RIGHT_INDEX),
            alphaKey('j', FingerZone.RIGHT_INDEX),
            alphaKey('k', FingerZone.RIGHT_MIDDLE),
            alphaKey('l', FingerZone.RIGHT_RING),
            charKey(";", ":", FingerZone.RIGHT_PINKY),
            charKey("'", "\"", FingerZone.RIGHT_PINKY),
            PcKeySpec("ENTER", "Enter ↵", "Enter ↵", 1.8f, FingerZone.RIGHT_PINKY, KeyKind.ENTER, '\n', '\n')
        ),
        listOf(
            PcKeySpec("LSHIFT", "Shift", "SHIFT", 1.85f, FingerZone.LEFT_PINKY, KeyKind.MODIFIER_SHIFT),
            alphaKey('z', FingerZone.LEFT_PINKY),
            alphaKey('x', FingerZone.LEFT_RING),
            alphaKey('c', FingerZone.LEFT_MIDDLE),
            alphaKey('v', FingerZone.LEFT_INDEX),
            alphaKey('b', FingerZone.LEFT_INDEX),
            alphaKey('n', FingerZone.RIGHT_INDEX),
            alphaKey('m', FingerZone.RIGHT_INDEX),
            charKey(",", "<", FingerZone.RIGHT_MIDDLE),
            charKey(".", ">", FingerZone.RIGHT_RING),
            charKey("/", "?", FingerZone.RIGHT_PINKY),
            PcKeySpec("RSHIFT", "Shift", "SHIFT", 1.85f, FingerZone.RIGHT_PINKY, KeyKind.MODIFIER_SHIFT)
        ),
        listOf(
            PcKeySpec("LCTRL", "Ctrl", "CTRL", 1.3f, FingerZone.LEFT_PINKY, KeyKind.MODIFIER_CTRL),
            PcKeySpec("WIN", "Win", "WIN", 1.15f, FingerZone.LEFT_PINKY, KeyKind.MODIFIER_WIN),
            PcKeySpec("LALT", "Alt", "ALT", 1.15f, FingerZone.THUMB, KeyKind.MODIFIER_ALT),
            PcKeySpec("SPACE", "Spacebar", "Spacebar", 4.6f, FingerZone.THUMB, KeyKind.SPACE, ' ', ' '),
            PcKeySpec("RALT", "Alt", "ALT", 1.15f, FingerZone.THUMB, KeyKind.MODIFIER_ALT),
            PcKeySpec("RCTRL", "Ctrl", "CTRL", 1.3f, FingerZone.RIGHT_PINKY, KeyKind.MODIFIER_CTRL)
        )
    )

    val functionRow: List<PcKeySpec> = listOf(
        PcKeySpec("ESC", "Esc", "Esc", 1.1f, FingerZone.LEFT_PINKY, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F1", "F1", "F1", 1f, FingerZone.LEFT_PINKY, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F2", "F2", "F2", 1f, FingerZone.LEFT_RING, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F3", "F3", "F3", 1f, FingerZone.LEFT_MIDDLE, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F4", "F4", "F4", 1f, FingerZone.LEFT_INDEX, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F5", "F5", "F5", 1f, FingerZone.LEFT_INDEX, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F6", "F6", "F6", 1f, FingerZone.RIGHT_INDEX, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F7", "F7", "F7", 1f, FingerZone.RIGHT_INDEX, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F8", "F8", "F8", 1f, FingerZone.RIGHT_MIDDLE, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F9", "F9", "F9", 1f, FingerZone.RIGHT_RING, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F10", "F10", "F10", 1f, FingerZone.RIGHT_PINKY, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F11", "F11", "F11", 1f, FingerZone.RIGHT_PINKY, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("F12", "F12", "F12", 1f, FingerZone.RIGHT_PINKY, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("PRTSC", "PrtSc", "PrtSc", 1f, FingerZone.RIGHT_PINKY, KeyKind.FUNCTION_OR_NAV),
        PcKeySpec("DEL", "Del", "Del", 1f, FingerZone.RIGHT_PINKY, KeyKind.FUNCTION_OR_NAV)
    )

    val navigationCluster: List<List<PcKeySpec>> = listOf(
        listOf(
            PcKeySpec("INS", "Ins", "Ins", 1f, FingerZone.RIGHT_INDEX, KeyKind.FUNCTION_OR_NAV),
            PcKeySpec("HOME", "Home", "Home", 1f, FingerZone.RIGHT_MIDDLE, KeyKind.FUNCTION_OR_NAV),
            PcKeySpec("PGUP", "PgUp", "PgUp", 1f, FingerZone.RIGHT_RING, KeyKind.FUNCTION_OR_NAV)
        ),
        listOf(
            PcKeySpec("DEL", "Del", "Del", 1f, FingerZone.RIGHT_INDEX, KeyKind.FUNCTION_OR_NAV),
            PcKeySpec("END", "End", "End", 1f, FingerZone.RIGHT_MIDDLE, KeyKind.FUNCTION_OR_NAV),
            PcKeySpec("PGDN", "PgDn", "PgDn", 1f, FingerZone.RIGHT_RING, KeyKind.FUNCTION_OR_NAV)
        ),
        listOf(
            PcKeySpec("UP", "↑", "↑", 1f, FingerZone.RIGHT_MIDDLE, KeyKind.FUNCTION_OR_NAV)
        ),
        listOf(
            PcKeySpec("LEFT", "←", "←", 1f, FingerZone.RIGHT_INDEX, KeyKind.FUNCTION_OR_NAV),
            PcKeySpec("DOWN", "↓", "↓", 1f, FingerZone.RIGHT_MIDDLE, KeyKind.FUNCTION_OR_NAV),
            PcKeySpec("RIGHT", "→", "→", 1f, FingerZone.RIGHT_RING, KeyKind.FUNCTION_OR_NAV)
        )
    )

    val numpadRows: List<List<PcKeySpec>> = listOf(
        listOf(
            PcKeySpec("NUMLK", "Num", "Num", 1f, FingerZone.RIGHT_INDEX, KeyKind.FUNCTION_OR_NAV),
            charKey("/", "/", FingerZone.RIGHT_MIDDLE),
            charKey("*", "*", FingerZone.RIGHT_RING),
            charKey("-", "-", FingerZone.RIGHT_PINKY)
        ),
        listOf(
            charKey("7", "7", FingerZone.RIGHT_INDEX),
            charKey("8", "8", FingerZone.RIGHT_MIDDLE),
            charKey("9", "9", FingerZone.RIGHT_RING),
            charKey("+", "+", FingerZone.RIGHT_PINKY)
        ),
        listOf(
            charKey("4", "4", FingerZone.RIGHT_INDEX),
            charKey("5", "5", FingerZone.RIGHT_MIDDLE),
            charKey("6", "6", FingerZone.RIGHT_RING),
            charKey("=", "=", FingerZone.RIGHT_PINKY)
        ),
        listOf(
            charKey("1", "1", FingerZone.RIGHT_INDEX),
            charKey("2", "2", FingerZone.RIGHT_MIDDLE),
            charKey("3", "3", FingerZone.RIGHT_RING),
            PcKeySpec("NUM_ENTER", "Ent", "Ent", 1f, FingerZone.RIGHT_PINKY, KeyKind.ENTER, '\n', '\n')
        ),
        listOf(
            charKey("0", "0", FingerZone.THUMB, 2f),
            charKey(".", ".", FingerZone.RIGHT_RING),
            PcKeySpec("NUM_BACK", "⌫", "⌫", 1f, FingerZone.RIGHT_PINKY, KeyKind.BACKSPACE)
        )
    )

    val courses: List<TypingLesson> = listOf(
        TypingLesson(
            id = "beg_home_row",
            level = "Beginner",
            title = "Home Row Foundation (ASDF JKL;)",
            description = "Anchor left fingers on A S D F and right fingers on J K L ;",
            text = "asdf jkl; fjdk slaj ask lad fall sad dad all fall flask salad;",
            targetWpm = 18
        ),
        TypingLesson(
            id = "beg_top_row",
            level = "Beginner",
            title = "Top Row Reach (QWERTY UIOP)",
            description = "Practice upward reaches while returning to the home row",
            text = "qwerty uiop quit power type writer your trip quite work root up",
            targetWpm = 22
        ),
        TypingLesson(
            id = "beg_bottom_row",
            level = "Beginner",
            title = "Bottom Row Mastery (ZXCV BNM)",
            description = "Coordinate lower row reaches without looking down",
            text = "zxcv bnm zen box van cave man move calm zoom combine next back",
            targetWpm = 24
        ),
        TypingLesson(
            id = "int_capitals",
            level = "Intermediate",
            title = "Shift & Capital Letters",
            description = "Use opposite-hand Shift cleanly for uppercase initials",
            text = "Dhaka London Tokyo Solucion Android Kotlin Python Excel PowerPoint",
            targetWpm = 28
        ),
        TypingLesson(
            id = "int_sentences",
            level = "Intermediate",
            title = "Fluent Practical Sentences",
            description = "Build rhythm across common English phrases and spaces",
            text = "Practice builds accuracy first, and speed naturally follows every clean session.",
            targetWpm = 35
        ),
        TypingLesson(
            id = "int_punctuation",
            level = "Intermediate",
            title = "Punctuation & Business Email",
            description = "Type commas, periods, quotes, colons, and question marks accurately",
            text = "Dear Team: Please review our quarterly report, update two slides, and reply soon!",
            targetWpm = 36
        ),
        TypingLesson(
            id = "adv_numbers_symbols",
            level = "Advanced",
            title = "Numbers & Special Symbols",
            description = "Master top number row digits with Shift symbol pairs",
            text = "Order #4092: 15% discount ($249.50) -> confirmed @ 10:45 AM & 100% paid!",
            targetWpm = 34
        ),
        TypingLesson(
            id = "adv_code_syntax",
            level = "Advanced",
            title = "Programming & Brackets",
            description = "Fluency for developers using (), {}, [], _, and =",
            text = "fun calculateWpm(chars: Int, sec: Int): Int { return (chars * 12) / sec }",
            targetWpm = 38
        ),
        TypingLesson(
            id = "adv_paragraph",
            level = "Advanced",
            title = "Real-World Paragraph Sprint",
            description = "Sustained flow across capitalization, numbers, and flow",
            text = "Learning touch typing on a desktop keyboard boosts productivity at university, office desks, and software engineering roles worldwide.",
            targetWpm = 45
        )
    )

    val shortcutChallenges: List<ShortcutChallenge> = listOf(
        ShortcutChallenge("sc_copy", "Windows", "Copy Selection", "Hold Ctrl and press C to copy text or files", "CTRL", "C", "Ctrl + C"),
        ShortcutChallenge("sc_paste", "Windows", "Paste Item", "Hold Ctrl and press V to paste copied items", "CTRL", "V", "Ctrl + V"),
        ShortcutChallenge("sc_cut", "Windows", "Cut Selection", "Hold Ctrl and press X to move selected text or files", "CTRL", "X", "Ctrl + X"),
        ShortcutChallenge("sc_undo", "Windows", "Undo Last Action", "Hold Ctrl and press Z to undo your last mistake", "CTRL", "Z", "Ctrl + Z"),
        ShortcutChallenge("sc_redo", "Windows", "Redo Action", "Hold Ctrl and press Y to redo what you undid", "CTRL", "Y", "Ctrl + Y"),
        ShortcutChallenge("sc_select_all", "Windows", "Select Everything", "Hold Ctrl and press A to highlight all content", "CTRL", "A", "Ctrl + A"),
        ShortcutChallenge("sc_save", "Windows", "Save Document", "Hold Ctrl and press S to save your active file", "CTRL", "S", "Ctrl + S"),
        ShortcutChallenge("sc_find", "Windows", "Find on Page", "Hold Ctrl and press F to search words immediately", "CTRL", "F", "Ctrl + F"),
        ShortcutChallenge("sc_print", "Windows", "Print File / PDF", "Hold Ctrl and press P to open the print dialog", "CTRL", "P", "Ctrl + P"),
        ShortcutChallenge("sc_switch_app", "Windows", "Switch Open Apps", "Hold Alt and press Tab to jump between open windows", "ALT", "TAB", "Alt + Tab"),
        ShortcutChallenge("sc_desktop", "Windows", "Show Desktop", "Hold Win and press D to minimize all windows", "WIN", "D", "Win + D"),
        ShortcutChallenge("sc_explorer", "Windows", "Open File Explorer", "Hold Win and press E to launch Windows Explorer", "WIN", "E", "Win + E"),
        ShortcutChallenge("sc_new_tab", "Browser", "Open New Browser Tab", "Hold Ctrl and press T in Chrome/Edge", "CTRL", "T", "Ctrl + T"),
        ShortcutChallenge("sc_close_tab", "Browser", "Close Current Tab", "Hold Ctrl and press W to close the active tab", "CTRL", "W", "Ctrl + W"),
        ShortcutChallenge("sc_bold", "Word", "Bold Selected Text", "Hold Ctrl and press B inside Word or Docs", "CTRL", "B", "Ctrl + B"),
        ShortcutChallenge("sc_italic", "Word", "Italicize Text", "Hold Ctrl and press I in documents", "CTRL", "I", "Ctrl + I"),
        ShortcutChallenge("sc_underline", "Word", "Underline Text", "Hold Ctrl and press U in Word", "CTRL", "U", "Ctrl + U"),
        ShortcutChallenge("sc_excel_date", "Excel", "Insert Today's Date", "Hold Ctrl and press ; in Excel to stamp today's date", "CTRL", ";", "Ctrl + ;"),
        ShortcutChallenge("sc_excel_fill_down", "Excel", "Fill Formula Down", "Hold Ctrl and press D in Excel to copy top cell down", "CTRL", "D", "Ctrl + D"),
        ShortcutChallenge("sc_excel_format", "Excel", "Open Format Cells", "Hold Ctrl and press 1 in Excel for number/currency formats", "CTRL", "1", "Ctrl + 1")
    )

    val avroPhoneticExamples: List<Triple<String, String, String>> = listOf(
        Triple("ami", "আমি", "Phonetic vowels & consonants map naturally"),
        Triple("bangla", "বাংলা", "Type 'ng' for ং / ঙ and 'a' for কার"),
        Triple("shikkha", "শিক্ষা", "Double consonant triggers jukto-borno cleanly"),
        Triple("proyojon", "প্রয়োজন", "'pr' blends প + র-ফলা seamlessly"),
        Triple("dhonnobad", "ধন্যবাদ", "'dh' maps to ধ, 'nn' maps to ন্ন")
    )

    val banglaPracticeDrills: List<Pair<String, String>> = listOf(
        "ami bangla bhalobashi" to "আমি বাংলা ভালোবাসি",
        "amar shonar bangla" to "আমার সোনার বাংলা",
        "shikkha jatiyo unnoyon" to "শিক্ষা জাতীয় উন্নয়ন",
        "dhonnobad bondhu" to "ধন্যবাদ বন্ধু",
        "solucion ai super app" to "সলিউশন এআই সুপার অ্যাপ"
    )

    fun transliterateAvroPhonetic(roman: String): String {
        if (roman.isBlank()) return ""
        val knownWords = mapOf(
            "ami" to "আমি",
            "amar" to "আমার",
            "tumi" to "তুমি",
            "tomar" to "তোমার",
            "bangla" to "বাংলা",
            "bangladesh" to "বাংলাদেশ",
            "bhalobashi" to "ভালোবাসি",
            "valobashi" to "ভালোবাসি",
            "shonar" to "সোনার",
            "sonar" to "সোনার",
            "shikkha" to "শিক্ষা",
            "jatiyo" to "জাতীয়",
            "unnoyon" to "উন্নয়ন",
            "proyojon" to "প্রয়োজন",
            "dhonnobad" to "ধন্যবাদ",
            "bondhu" to "বন্ধু",
            "kemon" to "কেমন",
            "acho" to "আছো",
            "aso" to "আছো",
            "bhalo" to "ভালো",
            "valo" to "ভালো",
            "boi" to "বই",
            "computer" to "কম্পিউটার",
            "keyboard" to "কীবোর্ড",
            "solucion" to "সলিউশন",
            "ai" to "এআই",
            "super" to "সুপার",
            "app" to "অ্যাপ"
        )
        val exactTokens = roman.split(" ")
        return exactTokens.joinToString(" ") { rawToken ->
            val lower = rawToken.lowercase()
            knownWords[lower] ?: fallbackPhoneticWord(lower)
        }
    }

    private fun fallbackPhoneticWord(word: String): String {
        if (word.isEmpty()) return ""
        val sb = StringBuilder()
        var i = 0
        val multiConsonants = listOf(
            "sh" to "শ", "ch" to "চ", "kh" to "খ", "gh" to "ঘ",
            "th" to "থ", "dh" to "ধ", "ph" to "ফ", "bh" to "ভ",
            "ng" to "ং", "jh" to "ঝ"
        )
        val singleConsonants = mapOf(
            'k' to "ক", 'g' to "গ", 'c' to "চ", 'j' to "জ", 't' to "ত",
            'd' to "দ", 'n' to "ন", 'p' to "প", 'f' to "ফ", 'b' to "ব",
            'v' to "ভ", 'm' to "ম", 'y' to "য", 'r' to "র", 'l' to "ল",
            's' to "স", 'h' to "হ", 'w' to "ও"
        )
        val independentVowels = mapOf(
            'a' to "আ", 'i' to "ই", 'u' to "উ", 'e' to "এ", 'o' to "ও"
        )
        val vowelSigns = mapOf(
            'a' to "া", 'i' to "ি", 'u' to "ু", 'e' to "ে", 'o' to "ো"
        )
        var afterConsonant = false
        while (i < word.length) {
            val matchedMulti = multiConsonants.firstOrNull { (k, _) ->
                word.startsWith(k, startIndex = i)
            }
            if (matchedMulti != null) {
                sb.append(matchedMulti.second)
                i += matchedMulti.first.length
                afterConsonant = true
                continue
            }
            if (word.startsWith("oo", i)) {
                sb.append(if (afterConsonant) "ূ" else "ঊ")
                i += 2
                afterConsonant = false
                continue
            }
            val ch = word[i]
            val cons = singleConsonants[ch]
            if (cons != null) {
                sb.append(cons)
                afterConsonant = true
                i++
                continue
            }
            val vSign = if (afterConsonant) vowelSigns[ch] else independentVowels[ch]
            if (vSign != null) {
                sb.append(vSign)
                afterConsonant = false
                i++
                continue
            }
            sb.append(ch)
            afterConsonant = false
            i++
        }
        return sb.toString()
    }

    val mobileVsPcDifferences: List<Pair<String, String>> = listOf(
        "Thumb typing vs 10-finger Home Row" to "On PC, your thumbs only tap Spacebar while index, middle, ring, and pinky fingers stay anchored on ASDF and JKL;.",
        "Shift + Key vs Long Press" to "Desktop keyboards don't long-press for symbols or capitals. Hold opposite-hand Shift + key simultaneously.",
        "Ctrl / Alt / Win Productivity Shortcuts" to "Navigating without touching a mouse uses Ctrl+C/V/Z/F/S and Alt+Tab — twice as fast for office work.",
        "Separate Numpad & Navigation Keys" to "Desktops include dedicated Arrow keys, Home/End/Del/PgUp/PgDn, F1–F12 function keys, and a right-hand numeric keypad."
    )

    fun speedTestPromptForDuration(durationSec: Int): String = when {
        durationSec <= 30 -> "Productivity grows rapidly when you keep your eyes on the screen and let muscle memory guide each finger back to the home row keys."
        durationSec <= 90 -> "Modern digital work relies on confident computer typing. Whether writing emails, building software, analyzing Excel formulas, or drafting proposals, accurate touch typing saves hours every single week."
        durationSec <= 240 -> "Mastering a desktop computer starts with understanding both hardware layout and rhythmic finger placement. Keep your wrists neutral, anchor your index fingers on F and J, and prioritize ninety-eight percent accuracy before chasing raw speed. Consistent practice transforms beginners into calm, fluent digital creators."
        else -> "Consistent desktop typing skill multiplies your output across every profession: programming, academic writing, office administration, and research. Anchor both hands gently over the home row keys ASDF and JKL;, maintain steady breathing, avoid looking down at the physical keys, and strike each character with even rhythm. Even five to ten minutes of daily structured practice builds lifelong muscle memory, eliminates repetitive backspace corrections, and raises both accuracy and speed sustainably."
    }

    fun gamePromptForMode(mode: TypingGameMode): String = when (mode) {
        TypingGameMode.SPEED_CHALLENGE -> "fast clean focus code build ship solve create design write learn grow scale launch"
        TypingGameMode.ACCURACY_CHALLENGE -> "Accuracy beats raw velocity: keep calm, verify every capital letter, comma, and period!"
        TypingGameMode.WORD_RACE -> "time person year way day thing man world life hand part child eye woman place work week case point"
        TypingGameMode.DAILY_CHALLENGE -> {
            val dayPrompts = listOf(
                "Consistency outperforms intensity whenever you practice new digital skills daily.",
                "Clean thinking produces clear writing, stronger engineering, and calm execution.",
                "Every expert started by pressing their first keys slowly with patience and curiosity."
            )
            val dayIdx = ((System.currentTimeMillis() / 86_400_000L) % dayPrompts.size).toInt().coerceIn(0, dayPrompts.lastIndex)
            dayPrompts[dayIdx]
        }
        TypingGameMode.RANDOM_KEYS -> "fj dk sl a; gh ty ru ei wo qp vm c, x. z/ 47 38 29 10"
        TypingGameMode.NUMBER_CHALLENGE -> "1024 4096 2026 98.5% $450.00 +19 -32 *8 /4 = 5120 7890"
        TypingGameMode.FALLING_WORDS -> "code focus kotlin cloud matrix sprint fast arrow shift enter space logic"
        TypingGameMode.ERROR_FREE -> "Zero mistakes allowed: stay steady and strike every single key cleanly."
    }

    fun computeWpm(correctChars: Int, elapsedMs: Long): Int {
        if (correctChars <= 0 || elapsedMs <= 200L) return 0
        val minutes = elapsedMs / 60_000.0
        return ((correctChars / 5.0) / minutes).roundToInt().coerceIn(0, 260)
    }

    fun computeCpm(totalTypedChars: Int, elapsedMs: Long): Int {
        if (totalTypedChars <= 0 || elapsedMs <= 200L) return 0
        val minutes = elapsedMs / 60_000.0
        return (totalTypedChars / minutes).roundToInt().coerceIn(0, 1300)
    }

    fun computeAccuracyPercent(correctChars: Int, totalTypedChars: Int): Int {
        if (totalTypedChars <= 0) return 100
        return ((correctChars.toDouble() / totalTypedChars.toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
    }

    fun recordSession(
        current: KeyboardLabProgress,
        wpm: Int,
        cpm: Int,
        accuracyPercent: Int,
        durationSec: Int,
        wordsTyped: Int,
        modeLabel: String,
        missedChars: Map<String, Int>,
        completedLessonId: String? = null,
        completedShortcutId: String? = null,
        errorCount: Int = missedChars.values.sum()
    ): KeyboardLabProgress {
        val newTotalSessions = current.totalSessions + 1
        val newAvgWpm = if (newTotalSessions == 1) wpm else ((current.avgWpm * current.totalSessions) + wpm) / newTotalSessions
        val newAvgAcc = if (newTotalSessions == 1) accuracyPercent else ((current.avgAccuracy * current.totalSessions) + accuracyPercent) / newTotalSessions
        val mergedWeak = current.weakKeys.toMutableMap()
        missedChars.forEach { (k, count) ->
            mergedWeak[k] = (mergedWeak[k] ?: 0) + count
        }
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        val nextStreak = when {
            current.lastPracticeDay == 0L -> 1
            current.lastPracticeDay == todayEpochDay -> current.streakDays
            current.lastPracticeDay == todayEpochDay - 1L -> current.streakDays + 1
            else -> 1
        }
        val nextHistory = (listOf(
            TypingTestRecord(
                timestampMs = System.currentTimeMillis(),
                wpm = wpm,
                cpm = cpm,
                accuracyPercent = accuracyPercent,
                durationSec = durationSec,
                modeLabel = modeLabel,
                errorCount = errorCount
            )
        ) + current.history).take(30)

        return current.copy(
            bestWpm = maxOf(current.bestWpm, wpm),
            totalSessions = newTotalSessions,
            totalWordsTyped = current.totalWordsTyped + wordsTyped,
            avgWpm = newAvgWpm,
            avgAccuracy = newAvgAcc,
            streakDays = nextStreak,
            lastPracticeDay = todayEpochDay,
            completedLessonIds = if (completedLessonId != null) current.completedLessonIds + completedLessonId else current.completedLessonIds,
            completedShortcutIds = if (completedShortcutId != null) current.completedShortcutIds + completedShortcutId else current.completedShortcutIds,
            weakKeys = mergedWeak,
            history = nextHistory
        )
    }

    fun serializeProgress(progress: KeyboardLabProgress): String {
        val obj = JSONObject().apply {
            put("bestWpm", progress.bestWpm)
            put("totalSessions", progress.totalSessions)
            put("totalWordsTyped", progress.totalWordsTyped)
            put("avgWpm", progress.avgWpm)
            put("avgAccuracy", progress.avgAccuracy)
            put("streakDays", progress.streakDays)
            put("lastPracticeDay", progress.lastPracticeDay)
            put("completedLessonIds", JSONArray(progress.completedLessonIds.toList()))
            put("completedShortcutIds", JSONArray(progress.completedShortcutIds.toList()))
            put("weakKeys", JSONObject(progress.weakKeys))
            val histArr = JSONArray()
            progress.history.forEach { rec ->
                histArr.put(
                    JSONObject().apply {
                        put("timestampMs", rec.timestampMs)
                        put("wpm", rec.wpm)
                        put("cpm", rec.cpm)
                        put("accuracyPercent", rec.accuracyPercent)
                        put("durationSec", rec.durationSec)
                        put("modeLabel", rec.modeLabel)
                        put("errorCount", rec.errorCount)
                    }
                )
            }
            put("history", histArr)
        }
        return obj.toString()
    }

    fun parseProgress(raw: String?): KeyboardLabProgress {
        if (raw.isNullOrBlank()) return KeyboardLabProgress()
        return runCatching {
            val obj = JSONObject(raw)
            val lessons = mutableSetOf<String>()
            obj.optJSONArray("completedLessonIds")?.let { arr ->
                for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { lessons.add(it) }
            }
            val shortcuts = mutableSetOf<String>()
            obj.optJSONArray("completedShortcutIds")?.let { arr ->
                for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { shortcuts.add(it) }
            }
            val weak = mutableMapOf<String, Int>()
            obj.optJSONObject("weakKeys")?.let { wObj ->
                val it = wObj.keys()
                while (it.hasNext()) {
                    val k = it.next()
                    weak[k] = wObj.optInt(k, 0)
                }
            }
            val history = mutableListOf<TypingTestRecord>()
            obj.optJSONArray("history")?.let { hArr ->
                for (i in 0 until hArr.length()) {
                    val item = hArr.optJSONObject(i) ?: continue
                    history.add(
                        TypingTestRecord(
                            timestampMs = item.optLong("timestampMs", 0L),
                            wpm = item.optInt("wpm", 0),
                            cpm = item.optInt("cpm", 0),
                            accuracyPercent = item.optInt("accuracyPercent", 0),
                            durationSec = item.optInt("durationSec", 0),
                            modeLabel = item.optString("modeLabel", ""),
                            errorCount = item.optInt("errorCount", 0)
                        )
                    )
                }
            }
            KeyboardLabProgress(
                bestWpm = obj.optInt("bestWpm", 0),
                totalSessions = obj.optInt("totalSessions", 0),
                totalWordsTyped = obj.optInt("totalWordsTyped", 0),
                avgWpm = obj.optInt("avgWpm", 0),
                avgAccuracy = obj.optInt("avgAccuracy", 0),
                streakDays = obj.optInt("streakDays", 1),
                lastPracticeDay = obj.optLong("lastPracticeDay", 0L),
                completedLessonIds = lessons,
                completedShortcutIds = shortcuts,
                weakKeys = weak,
                history = history
            )
        }.getOrDefault(KeyboardLabProgress())
    }

    private fun alphaKey(ch: Char, finger: FingerZone): PcKeySpec = PcKeySpec(
        code = ch.uppercaseChar().toString(),
        primaryLabel = ch.lowercaseChar().toString(),
        shiftLabel = ch.uppercaseChar().toString(),
        widthWeight = 1f,
        fingerZone = finger,
        kind = KeyKind.CHARACTER,
        outputChar = ch,
        shiftChar = ch.uppercaseChar()
    )

    private fun charKey(base: String, shift: String, finger: FingerZone, weight: Float = 1f): PcKeySpec = PcKeySpec(
        code = base,
        primaryLabel = base,
        shiftLabel = shift,
        widthWeight = weight,
        fingerZone = finger,
        kind = KeyKind.CHARACTER,
        outputChar = base.firstOrNull(),
        shiftChar = shift.firstOrNull()
    )
}
