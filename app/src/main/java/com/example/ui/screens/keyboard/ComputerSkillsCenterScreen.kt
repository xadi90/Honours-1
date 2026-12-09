package com.example.ui.screens.keyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.widget.Toast
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.core.PdfUtils
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.components.SoftGlassSurface
import com.example.ui.theme.Emerald600
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ComputerSkillModule(
    val id: String,
    val number: Int,
    val category: String,
    val title: String,
    val summary: String,
    val keySteps: List<String>,
    val essentialShortcutsOrCommands: List<String>,
    val checkQuestion: String,
    val checkOptions: List<String>,
    val correctOptionIndex: Int
)

object ComputerSkillsCatalog {
    val modules: List<ComputerSkillModule> = listOf(
        ComputerSkillModule(
            id = "cs_basics",
            number = 1,
            category = "Fundamentals",
            title = "Computer Basics",
            summary = "Understand CPU, RAM, SSD storage, input/output devices, and safe boot/shutdown workflows.",
            keySteps = listOf(
                "RAM holds active apps temporarily; SSD/HDD stores files permanently.",
                "Always shut down via Start -> Power -> Shut Down to protect open files.",
                "Use Sleep for short breaks instead of forcing power button off."
            ),
            essentialShortcutsOrCommands = listOf("Win + L (Lock screen)", "Ctrl + Shift + Esc (Task Manager)"),
            checkQuestion = "Which component keeps files saved permanently even after power is turned off?",
            checkOptions = listOf("RAM", "SSD / Hard Drive", "CPU Cache"),
            correctOptionIndex = 1
        ),
        ComputerSkillModule(
            id = "cs_windows_os",
            number = 2,
            category = "Operating System",
            title = "Windows OS Mastery",
            summary = "Navigate Desktop, Start Menu, Taskbar pinning, Snap Layouts, and Task Manager.",
            keySteps = listOf(
                "Snap windows cleanly side by side using Win + Left/Right Arrow.",
                "Pin daily tools to the Taskbar for 1-click access.",
                "Close frozen apps smoothly via Task Manager -> End Task."
            ),
            essentialShortcutsOrCommands = listOf("Win + D (Show Desktop)", "Alt + Tab (Switch Windows)", "Win + Left/Right (Snap)"),
            checkQuestion = "Which shortcut quickly switches between open desktop applications?",
            checkOptions = listOf("Alt + Tab", "Ctrl + B", "Win + R"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_file_management",
            number = 3,
            category = "Operating System",
            title = "File & Folder Management",
            summary = "Organize folders cleanly, rename in bulk, understand extensions (.pdf, .docx, .zip), and search fast.",
            keySteps = listOf(
                "Create clean project folders instead of saving everything on Desktop.",
                "Know common extensions: .docx (Word), .xlsx (Excel), .pdf (Document), .zip (Archive).",
                "Deleted files go to Recycle Bin first; Shift+Delete bypasses Recycle Bin."
            ),
            essentialShortcutsOrCommands = listOf("Win + E (File Explorer)", "Ctrl + Shift + N (New Folder)", "F2 (Rename file)"),
            checkQuestion = "Which key is used in Windows Explorer to quickly rename a selected file?",
            checkOptions = listOf("F5", "F2", "F12"),
            correctOptionIndex = 1
        ),
        ComputerSkillModule(
            id = "cs_software_install",
            number = 4,
            category = "System",
            title = "Software Installation & Updates",
            summary = "Install trusted software safely, verify official publishers, and uninstall unused programs cleanly.",
            keySteps = listOf(
                "Download installers only from official developer websites or Microsoft Store.",
                "Watch custom installer checkboxes so unwanted bundled bloatware isn't added.",
                "Remove unused apps via Settings -> Apps -> Installed Apps."
            ),
            essentialShortcutsOrCommands = listOf("Win + I (Windows Settings)", "winget list (CLI package list)"),
            checkQuestion = "Where is the safest place to uninstall unwanted Windows desktop programs?",
            checkOptions = listOf("Deleting Desktop shortcut", "Settings -> Apps -> Uninstall", "Renaming Program Files"),
            correctOptionIndex = 1
        ),
        ComputerSkillModule(
            id = "cs_internet_browsing",
            number = 5,
            category = "Web & Email",
            title = "Internet & Smart Browsing",
            summary = "Master browser tabs, bookmarks, private browsing, HTTPS verification, and download hygiene.",
            keySteps = listOf(
                "Use Ctrl+Shift+T to instantly reopen an accidentally closed tab.",
                "Verify HTTPS padlock and domain spelling before entering logins.",
                "Pin frequent tabs and organize work bookmarks in folders."
            ),
            essentialShortcutsOrCommands = listOf("Ctrl + T (New Tab)", "Ctrl + W (Close Tab)", "Ctrl + Shift + T (Reopen Tab)"),
            checkQuestion = "What shortcut reopens the browser tab you just accidentally closed?",
            checkOptions = listOf("Ctrl + Z", "Ctrl + Shift + T", "Ctrl + W"),
            correctOptionIndex = 1
        ),
        ComputerSkillModule(
            id = "cs_email_management",
            number = 6,
            category = "Web & Email",
            title = "Professional Email Workflow",
            summary = "Write clear subject lines, know To vs CC vs BCC, manage attachments, and spot spam.",
            keySteps = listOf(
                "Use BCC when emailing large groups so recipients' addresses stay private.",
                "Keep Subject lines specific and verify attachments before hitting Send.",
                "Never open unexpected .exe or .zip files from unknown senders."
            ),
            essentialShortcutsOrCommands = listOf("Ctrl + Enter (Send in Gmail/Outlook)", "CC (Visible copy)", "BCC (Hidden copy)"),
            checkQuestion = "Which email field keeps recipient addresses hidden from each other?",
            checkOptions = listOf("To", "CC", "BCC"),
            correctOptionIndex = 2
        ),
        ComputerSkillModule(
            id = "cs_ms_word",
            number = 7,
            category = "Office Suite",
            title = "Microsoft Word Essentials",
            summary = "Format headings with Styles, adjust margins, insert tables/page numbers, and export clean PDFs.",
            keySteps = listOf(
                "Use Heading 1 / Heading 2 Styles so automatic Table of Contents works.",
                "Set standard A4 page size, 1-inch margins, and clean line spacing (1.15–1.5).",
                "Save final copies via File -> Save As -> PDF before sharing."
            ),
            essentialShortcutsOrCommands = listOf("Ctrl + B/I/U (Format)", "Ctrl + S (Save)", "Ctrl + H (Find & Replace)"),
            checkQuestion = "Why should you apply Heading Styles instead of only making text bold?",
            checkOptions = listOf("Enables automatic Table of Contents", "Makes file size 10x larger", "Deletes margins"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_ms_excel",
            number = 8,
            category = "Office Suite",
            title = "Excel Formulas & Data",
            summary = "Use SUM, AVERAGE, IF, COUNTIF, VLOOKUP/XLOOKUP, Freeze Panes, and clean filters.",
            keySteps = listOf(
                "Every Excel formula starts with an equals sign `=` (e.g., =SUM(B2:B10)).",
                "Use `=IF(A2>=40, \"Pass\", \"Fail\")` for automatic decision columns.",
                "Freeze top header rows via View -> Freeze Panes -> Freeze Top Row."
            ),
            essentialShortcutsOrCommands = listOf("=SUM(A1:A10)", "=AVERAGE(A1:A10)", "Ctrl + Shift + L (Toggle Filters)"),
            checkQuestion = "Every Excel formula must begin with which character?",
            checkOptions = listOf("#", "=", "@"),
            correctOptionIndex = 1
        ),
        ComputerSkillModule(
            id = "cs_powerpoint",
            number = 9,
            category = "Office Suite",
            title = "PowerPoint Presentations",
            summary = "Design crisp, readable slides following the 6x6 rule, master layouts, and presenter view.",
            keySteps = listOf(
                "Keep slides clean: max 5–6 short bullets per slide, strong font contrast.",
                "Use Slide Master to keep logos, fonts, and footers uniform everywhere.",
                "Press F5 to start full-screen presentation from Slide 1."
            ),
            essentialShortcutsOrCommands = listOf("Ctrl + M (New Slide)", "F5 (Start Slideshow)", "Shift + F5 (From Current Slide)"),
            checkQuestion = "Which shortcut inserts a brand new slide in PowerPoint?",
            checkOptions = listOf("Ctrl + M", "Ctrl + N", "Ctrl + S"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_pdf_tools",
            number = 10,
            category = "Office Suite",
            title = "PDF Creation & Management",
            summary = "Print any page to PDF, compress oversized scans, merge PDFs, and verify text searchability.",
            keySteps = listOf(
                "In any app press Ctrl+P and choose 'Microsoft Print to PDF' / 'Save as PDF'.",
                "Export editable Word/Excel originals so you can update content later.",
                "Name PDFs clearly with date & version (e.g., CV_Xadi_2026.pdf)."
            ),
            essentialShortcutsOrCommands = listOf("Ctrl + P (Print to PDF)", "Ctrl + F (Search inside PDF)"),
            checkQuestion = "How can you turn almost any webpage or document into a PDF on Windows without extra software?",
            checkOptions = listOf("Press Ctrl + P -> Save as PDF", "Rename .txt to .pdf manually", "Press F1"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_shortcuts_mastery",
            number = 11,
            category = "Productivity",
            title = "Keyboard Shortcuts Mastery",
            summary = "Eliminate repetitive mouse travel with universal Clipboard, Navigation, and Window hotkeys.",
            keySteps = listOf(
                "Practice Ctrl+C, Ctrl+X, Ctrl+V, Ctrl+Z, and Ctrl+Y until automatic.",
                "Use Ctrl+Arrow to jump word-by-word and Home/End to jump line ends.",
                "Open the PC Keyboard Lab Shortcut Trainer to drill live!"
            ),
            essentialShortcutsOrCommands = listOf("Ctrl + C / X / V", "Win + V (Clipboard History)", "Ctrl + Backspace (Delete whole word)"),
            checkQuestion = "Which shortcut opens Windows Clipboard History to paste previous copied items?",
            checkOptions = listOf("Win + V", "Alt + V", "Ctrl + Shift + C"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_system_troubleshooting",
            number = 12,
            category = "System",
            title = "System Troubleshooting",
            summary = "Diagnose slow performance, high RAM usage, frozen apps, and disk space bottlenecks.",
            keySteps = listOf(
                "Open Task Manager (Ctrl+Shift+Esc) -> sort by CPU/Memory to spot heavy apps.",
                "Disable unnecessary Startup apps so your PC boots faster.",
                "Keep at least 15–20% free SSD space for smooth Windows updates."
            ),
            essentialShortcutsOrCommands = listOf("Ctrl + Shift + Esc (Task Manager)", "Win + R -> cleanmgr (Disk Cleanup)"),
            checkQuestion = "How do you open Task Manager directly with one shortcut?",
            checkOptions = listOf("Ctrl + Shift + Esc", "Ctrl + Alt + S", "Win + F4"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_security",
            number = 13,
            category = "Security",
            title = "Computer Security & Antivirus",
            summary = "Keep Windows Defender active, apply OS patches, and lock down USB & browser permissions.",
            keySteps = listOf(
                "Keep Windows Security / Defender real-time protection always enabled.",
                "Install security updates regularly instead of postponing indefinitely.",
                "Scan unknown USB flash drives before opening executable files."
            ),
            essentialShortcutsOrCommands = listOf("Windows Security -> Virus & threat protection", "Standard User vs Administrator account"),
            checkQuestion = "Why should daily work be done on a Standard or updated account with active antivirus?",
            checkOptions = listOf("Limits accidental malware system changes", "Slows down keyboard typing", "Disables internet"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_digital_safety",
            number = 14,
            category = "Security",
            title = "Digital Safety & Phishing Defense",
            summary = "Spot fake login pages, enable Two-Factor Authentication (2FA), and manage strong passwords.",
            keySteps = listOf(
                "Never share OTP codes or passwords over phone/chat.",
                "Use unique 12+ character passphrases with a reputable Password Manager.",
                "Enable app-based 2FA on email, banking, and cloud storage."
            ),
            essentialShortcutsOrCommands = listOf("Inspect exact domain URL before login", "Use Authenticator 2FA"),
            checkQuestion = "What is the strongest sign of a phishing email?",
            checkOptions = listOf("Urgent scare message + misspelled sender domain link", "Sent during business hours", "Includes plain text"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_cloud_storage",
            number = 15,
            category = "Cloud & Web",
            title = "Cloud Storage & 3-2-1 Backup",
            summary = "Sync important files safely using Google Drive / OneDrive and understand sharing permissions.",
            keySteps = listOf(
                "Follow 3-2-1 backup: 3 copies, 2 media types, 1 offsite cloud copy.",
                "Check Drive sharing links: 'Viewer' vs 'Commenter' vs 'Editor'.",
                "Revoke public link sharing once collaboration ends."
            ),
            essentialShortcutsOrCommands = listOf("Drive Viewer vs Editor", "Version History restore"),
            checkQuestion = "Which sharing permission lets someone read a cloud file without altering it?",
            checkOptions = listOf("Editor", "Viewer", "Owner"),
            correctOptionIndex = 1
        ),
        ComputerSkillModule(
            id = "cs_hardware",
            number = 16,
            category = "Fundamentals",
            title = "Hardware & Ports Overview",
            summary = "Identify USB-A, USB-C, HDMI, Ethernet RJ45, SSD NVMe, GPU, and monitor refresh specs.",
            keySteps = listOf(
                "USB-C supports fast data, charging, and display output on modern laptops.",
                "HDMI carries both high-definition video and audio to projectors/monitors.",
                "Clean dust vents gently so laptop fans don't overheat under load."
            ),
            essentialShortcutsOrCommands = listOf("Win + P (Project / Dual Display mode)"),
            checkQuestion = "Which Windows shortcut quickly switches between Laptop Screen, Duplicate, and Extend monitor modes?",
            checkOptions = listOf("Win + P", "Ctrl + P", "Alt + F4"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_networking",
            number = 17,
            category = "System",
            title = "Networking & Wi-Fi Basics",
            summary = "Understand Router, IP address, DNS, public Wi-Fi risks, and basic connection diagnostics.",
            keySteps = listOf(
                "2.4 GHz Wi-Fi travels farther; 5 GHz Wi-Fi delivers faster speed nearby.",
                "Run `ipconfig` and `ping` in Command Prompt to test local vs internet reach.",
                "Avoid entering sensitive banking details on unencrypted public Wi-Fi."
            ),
            essentialShortcutsOrCommands = listOf("Win + X -> Terminal", "ping 8.8.8.8", "ipconfig"),
            checkQuestion = "Which Wi-Fi band generally provides higher speed at closer distance to the router?",
            checkOptions = listOf("5 GHz", "1 GHz", "Bluetooth"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_digital_literacy",
            number = 18,
            category = "Cloud & Web",
            title = "Digital Literacy & Research",
            summary = "Use exact search operators, evaluate source credibility, and avoid misinformation.",
            keySteps = listOf(
                "Use quotes `\"exact phrase\"` or `site:edu.bd` to filter precise search results.",
                "Cross-check viral news against multiple credible official outlets.",
                "Cite primary sources accurately in academic and business writing."
            ),
            essentialShortcutsOrCommands = listOf("\"exact phrase\" search", "site:domain.com filter"),
            checkQuestion = "How do you search Google for an exact phrase word-for-word?",
            checkOptions = listOf("Wrap phrase in quotation marks \"...\"", "Write in ALL CAPS", "Add ??? at the end"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_tech_support",
            number = 19,
            category = "System",
            title = "Practical Tech Troubleshooting",
            summary = "Systematically fix printer queues, audio output switches, Bluetooth drops, and USB issues.",
            keySteps = listOf(
                "Verify physical cables and power before changing complex settings.",
                "Check Windows Sound output device when headphones or HDMI steal audio.",
                "Restart stuck Print Spooler or re-toggle Airplane mode cleanly."
            ),
            essentialShortcutsOrCommands = listOf("Win + K (Cast / Wireless Audio)", "Win + A (Quick Settings)"),
            checkQuestion = "If a laptop has no sound after plugging in a monitor via HDMI, what should you check first?",
            checkOptions = listOf("Windows Sound Output Device selection", "Reinstall Windows", "Replace keyboard"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_office_workflow",
            number = 20,
            category = "Productivity",
            title = "Modern Office Workflow",
            summary = "Combine clean folder structure, naming conventions, templates, calendar time-blocking, and AI assistance.",
            keySteps = listOf(
                "Use `YYYY-MM-DD_ProjectName_v1` naming so files always sort chronologically.",
                "Maintain reusable templates for invoices, reports, and meeting minutes.",
                "Combine Touch Typing + Keyboard Shortcuts + Solución AI to finish reports faster."
            ),
            essentialShortcutsOrCommands = listOf("YYYY-MM-DD naming standard", "Win + Shift + S (Snipping Tool screenshot)"),
            checkQuestion = "Which file naming format keeps reports sorted automatically in chronological order?",
            checkOptions = listOf("2026-12-08_Monthly_Report_v1", "final_final_NEW_report", "doc1"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_programming_basics",
            number = 21,
            category = "Programming & Web",
            title = "Basic Programming Concepts",
            summary = "Understand variables, data types, if/else conditions, loops, functions, and reading error tracebacks.",
            keySteps = listOf(
                "Variables store labeled values (numbers, text strings, booleans true/false).",
                "Conditionals (if/else) branch logic; loops (for/while) repeat steps cleanly.",
                "Break problems into small reusable functions instead of duplicating code."
            ),
            essentialShortcutsOrCommands = listOf("if / else", "for / while loop", "function(param) -> return"),
            checkQuestion = "Which programming construct repeats a block of code multiple times cleanly?",
            checkOptions = listOf("A Loop (for / while)", "A Comment", "A Margin"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_html_css",
            number = 22,
            category = "Programming & Web",
            title = "HTML & CSS Web Fundamentals",
            summary = "Build semantic web pages using HTML5 tags and style responsive layouts with CSS Flexbox.",
            keySteps = listOf(
                "Use semantic HTML elements (<header>, <main>, <article>, <a href>) for structure.",
                "Style typography, spacing, and colors with CSS classes and variables.",
                "Use display: flex; and gap: 16px; to align responsive cards across screens."
            ),
            essentialShortcutsOrCommands = listOf("<h1>, <p>, <a href>", "display: flex;", "@media (max-width: 768px)"),
            checkQuestion = "Which technology controls visual styling, colors, spacing, and Flexbox layout on a webpage?",
            checkOptions = listOf("CSS", "USB", "BIOS"),
            correctOptionIndex = 0
        ),
        ComputerSkillModule(
            id = "cs_python_basics",
            number = 23,
            category = "Programming & Web",
            title = "Python Programming Basics",
            summary = "Write readable Python scripts with indentation, lists, dictionaries, loops, and def functions.",
            keySteps = listOf(
                "Python uses clean 4-space indentation instead of curly braces to define code blocks.",
                "Use lists [1, 2, 3] for ordered data and dicts {'name': 'Xadi'} for key-value pairs.",
                "Define reusable functions with `def greet(name): return f'Hello {name}'`."
            ),
            essentialShortcutsOrCommands = listOf("print(value)", "for item in items:", "def solve(x):"),
            checkQuestion = "How does Python group statements inside an if-block or function?",
            checkOptions = listOf("Consistent indentation", "HTML closing tags", "Excel formulas"),
            correctOptionIndex = 0
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComputerSkillsCenterScreen(
    completedSkillIds: Set<String>,
    onToggleComplete: (String) -> Unit,
    onOpenKeyboardLab: () -> Unit,
    onAskAiTopic: (String) -> Unit,
    onBackClick: () -> Unit,
    learnerName: String = "Solución Learner",
    bestWpm: Int = 0
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedModuleId by remember { mutableStateOf<String?>(ComputerSkillsCatalog.modules.first().id) }
    val selectedQuizAnswers = remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var isExportingCertificate by remember { mutableStateOf(false) }

    val categories = remember {
        listOf(
            "All",
            "Fundamentals",
            "Operating System",
            "Office Suite",
            "Productivity",
            "Programming & Web",
            "System",
            "Security",
            "Cloud & Web",
            "Web & Email"
        )
    }

    val filtered = remember(searchQuery, selectedCategory) {
        ComputerSkillsCatalog.modules.filter { mod ->
            val catOk = selectedCategory == "All" || mod.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                mod.title.contains(searchQuery, ignoreCase = true) ||
                mod.summary.contains(searchQuery, ignoreCase = true) ||
                mod.category.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    val completionRatio = (completedSkillIds.size.toFloat() / ComputerSkillsCatalog.modules.size.toFloat()).coerceIn(0f, 1f)

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HonoursTopBar(
                title = "Computer Skills Center",
                subtitle = "${completedSkillIds.size}/${ComputerSkillsCatalog.modules.size} Modules Completed",
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = onOpenKeyboardLab) {
                        Icon(Icons.Default.Keyboard, contentDescription = "Open PC Keyboard Lab")
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("computer_skills_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SoftGlassSurface(tinted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Computer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("Complete Digital Literacy Track", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                MinimalBadgeChip(text = "${(completionRatio * 100).toInt()}%")
                            }
                            LinearProgressIndicator(
                                progress = { completionRatio },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "Master Windows, Word, Excel formulas, PowerPoint, PDF tools, security, and practical troubleshooting — with hands-on checks inside each module.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        placeholder = { Text("Search computer topics (e.g., Excel, Wi-Fi, PDF, Security)...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("computer_skills_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                items(filtered, key = { it.id }) { mod ->
                    val isDone = completedSkillIds.contains(mod.id)
                    val isExpanded = expandedModuleId == mod.id
                    val pickedOption = selectedQuizAnswers.value[mod.id]

                    SoftGlassSurface(
                        onClick = { expandedModuleId = if (isExpanded) null else mod.id },
                        tinted = isDone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("computer_skill_card_${mod.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                                    MinimalBadgeChip(text = "#${mod.number}")
                                    Column {
                                        Text(mod.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(mod.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                IconButton(
                                    onClick = { onToggleComplete(mod.id) },
                                    modifier = Modifier.testTag("computer_skill_complete_${mod.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = if (isDone) "Completed" else "Mark completed",
                                        tint = if (isDone) Emerald600 else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = mod.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (isExpanded) {
                                Text("Practical Steps:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                mod.keySteps.forEachIndexed { idx, step ->
                                    Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                                }

                                Text("Essential Shortcuts & Commands:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    mod.essentialShortcutsOrCommands.forEach { cmd ->
                                        MinimalBadgeChip(text = cmd)
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("Quick Skill Check:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Text(mod.checkQuestion, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        mod.checkOptions.forEachIndexed { optIdx, opt ->
                                            val selected = pickedOption == optIdx
                                            val isRight = optIdx == mod.correctOptionIndex
                                            Surface(
                                                color = when {
                                                    selected && isRight -> Emerald600.copy(alpha = 0.16f)
                                                    selected -> MaterialTheme.colorScheme.errorContainer
                                                    else -> MaterialTheme.colorScheme.surface
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        selectedQuizAnswers.value = selectedQuizAnswers.value + (mod.id to optIdx)
                                                        if (isRight && !isDone) {
                                                            onToggleComplete(mod.id)
                                                        }
                                                    }
                                            ) {
                                                Text(
                                                    text = opt,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onOpenKeyboardLab,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Practice Keys", maxLines = 1)
                                    }
                                    Button(
                                        onClick = {
                                            onAskAiTopic("Teach me practical hands-on tips and shortcuts for: ${mod.title}. Include step-by-step examples.")
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Ask AI", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    val allDone = completedSkillIds.size >= ComputerSkillsCatalog.modules.size
                    SoftGlassSurface(
                        tinted = allDone,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("computer_skills_certificate_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (allDone) Emerald600 else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Completion Certificate (PDF)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (allDone) {
                                    "Congratulations! All ${ComputerSkillsCatalog.modules.size} Computer Skills modules are completed. Generate your personalized Solución Completion Certificate PDF."
                                } else {
                                    "Complete all ${ComputerSkillsCatalog.modules.size} modules to unlock your PDF Certificate (${completedSkillIds.size}/${ComputerSkillsCatalog.modules.size} completed)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    isExportingCertificate = true
                                    scope.launch {
                                        runCatching {
                                            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
                                            val file = PdfUtils.exportSkillCertificatePdf(
                                                context = context,
                                                learnerName = learnerName,
                                                completedModules = completedSkillIds.size,
                                                totalModules = ComputerSkillsCatalog.modules.size,
                                                bestWpm = bestWpm,
                                                dateLabel = dateStr
                                            )
                                            val uri = PdfUtils.getShareUri(context, file)
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/pdf"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                putExtra(Intent.EXTRA_SUBJECT, "Solución Computer Skills Certificate")
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Save or Share Certificate PDF"))
                                        }.onFailure { err ->
                                            Toast.makeText(context, err.localizedMessage ?: "Could not generate certificate PDF", Toast.LENGTH_LONG).show()
                                        }
                                        isExportingCertificate = false
                                    }
                                },
                                enabled = allDone && !isExportingCertificate,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("computer_skills_certificate_button")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    when {
                                        isExportingCertificate -> "Generating Certificate..."
                                        allDone -> "Export Completion Certificate PDF"
                                        else -> "Locked (${completedSkillIds.size}/${ComputerSkillsCatalog.modules.size})"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
