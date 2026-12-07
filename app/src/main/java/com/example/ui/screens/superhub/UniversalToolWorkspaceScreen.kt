package com.example.ui.screens.superhub

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.UniversalSuperBrainCatalog
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import com.example.ui.screens.tools.ClassAttendanceTabContent
import com.example.ui.screens.tools.FinanceLandAndHealthTabContent
import com.example.ui.screens.tools.NotesLettersAndVocabTabContent
import com.example.ui.screens.tools.PomodoroAndPlannerTabContent
import com.example.ui.viewmodel.SuperAppViewModel
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun UniversalToolWorkspaceScreen(
    featureId: String,
    viewModel: SuperAppViewModel,
    isFavorite: Boolean,
    onToggleFavorite: (String) -> Unit,
    onLaunchAiWithAgent: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val feature = remember(featureId) {
        UniversalSuperBrainCatalog.findByIdOrTarget(featureId)
            ?: UniversalSuperBrainCatalog.allFeatures.first()
    }
    val targetKey = feature.targetKey
    val aiMemoryEnabled by viewModel.aiMemoryEnabled.collectAsStateWithLifecycle()
    val aiMemoryNotes by viewModel.aiMemoryNotes.collectAsStateWithLifecycle()
    val customAgentsJson by viewModel.customAiAgentsJson.collectAsStateWithLifecycle()
    val studyTasks by viewModel.studyTasks.collectAsStateWithLifecycle()
    val attendanceCourses by viewModel.attendanceCourses.collectAsStateWithLifecycle()
    val totalFocusMinutes by viewModel.totalFocusMinutes.collectAsStateWithLifecycle()
    val expenseEntries by viewModel.expenseEntries.collectAsStateWithLifecycle()
    val quickNotes by viewModel.quickNotes.collectAsStateWithLifecycle()
    val currencyState by viewModel.currencyRates.collectAsStateWithLifecycle()
    val workspaceStore by viewModel.universalWorkspaceStore.collectAsStateWithLifecycle()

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
                        contentDescription = "Favorite tool",
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = feature.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when (targetKey) {
                "personal_ai_memory" -> PersonalAiMemoryWorkspace(
                    enabled = aiMemoryEnabled,
                    notes = aiMemoryNotes,
                    onToggleEnabled = { viewModel.setAiMemoryEnabled(it) },
                    onSaveNotes = { viewModel.setAiMemoryNotes(it) }
                )
                "custom_agent_builder" -> CustomAiAgentBuilderWorkspace(
                    savedJson = customAgentsJson,
                    onSaveJson = { viewModel.saveCustomAiAgentsJson(it) },
                    onLaunchAgent = onLaunchAiWithAgent
                )
                "study_task_planner", "pomodoro_timer" -> PomodoroAndPlannerTabContent(
                    tasks = studyTasks,
                    totalFocusMinutes = totalFocusMinutes,
                    onAddFocusMinutes = { viewModel.recordFocusMinutes(it) },
                    onAddTask = { title, subj -> viewModel.addStudyTask(title, subj) },
                    onToggleTask = { viewModel.toggleStudyTask(it) },
                    onDeleteTask = { viewModel.deleteStudyTask(it) }
                )
                "class_attendance" -> ClassAttendanceTabContent(
                    courses = attendanceCourses,
                    onAddCourse = { viewModel.addAttendanceCourse(it) },
                    onRecordAttendance = { id, present -> viewModel.recordAttendance(id, present) },
                    onDeleteCourse = { viewModel.deleteAttendanceCourse(it) }
                )
                "expense_ledger" -> FinanceLandAndHealthTabContent(
                    expenses = expenseEntries,
                    onAddExpense = { title, cat, amount, type ->
                        viewModel.addExpenseEntry(title, cat, amount, type)
                    },
                    onDeleteExpense = { viewModel.deleteExpenseEntry(it) }
                )
                "quick_notes_pad", "bd_letter_templates", "vocab_daily" ->
                    NotesLettersAndVocabTabContent(
                        notes = quickNotes,
                        onAddNote = { title, body, tag -> viewModel.addQuickNote(title, body, tag) },
                        onDeleteNote = { viewModel.deleteQuickNote(it) }
                    )
                "nu_cgpa", "citation_gen", "spaced_revision", "quick_flashcards", "periodic_table",
                "reading_speed_est", "study_hour_planner" ->
                    AcademicToolWorkspace(targetKey)
                "scientific_expr", "discount_calc", "percent_change", "stats_analyzer",
                "quadratic_solver", "fuel_trip_cost", "date_duration" ->
                    MathDailyToolWorkspace(targetKey)
                "roi_breakeven", "budget_50_30_20", "freelancer_bdt", "world_clock" ->
                    FinanceBdOrUnitBridge(targetKey)
                "age_calc" -> MathDailyToolWorkspace("age_difference")
                "voice_ai_studio", "scientific_calc_pro", "universal_units", "live_currency",
                "qr_generator", "qr_scanner", "doc_scanner", "tts_reader", "stt_dictate",
                "pdf_merger", "pdf_splitter", "pdf_compressor", "file_converter", "smart_clipboard" ->
                    EverydayUtilityWorkspace(
                        targetKey = targetKey,
                        currencyState = currencyState,
                        clipboardSavedJson = workspaceStore["clipboard"].orEmpty(),
                        onSaveClipboardJson = { viewModel.saveUniversalWorkspaceJson("clipboard", it) },
                        onSaveNote = { t, b, tag -> viewModel.addQuickNote(t, b, tag) },
                        onLaunchVoiceAiPrompt = onLaunchAiWithAgent
                    )
                "personal_calendar", "habit_tracker", "goal_tracker", "time_tracker",
                "productivity_analytics", "project_planner", "workflow_builder",
                "savings_goals", "shopping_list", "meal_planner", "personal_journal",
                "gratitude_journal", "decision_matrix", "home_planner" ->
                    ProductivityAndLifeWorkspace(
                        targetKey = targetKey,
                        workspaceStore = workspaceStore,
                        onSaveWorkspace = { key, json -> viewModel.saveUniversalWorkspaceJson(key, json) },
                        studyTasks = studyTasks,
                        totalFocusMinutes = totalFocusMinutes,
                        expenseEntries = expenseEntries
                    )
                "invoice_builder", "pro_doc_builder", "cv_resume_builder",
                "image_studio_editor", "poster_studio", "mind_map_canvas" ->
                    BusinessAndCreativeWorkspace(targetKey = targetKey)
                "health_wellness_hub" -> HealthToolWorkspace("bmi_calc")
                "dev_toolkit" -> TechIctToolWorkspace("json_formatter")
                else -> TechIctToolWorkspace("json_formatter")
            }
        }
    }
}

@Composable
private fun FinanceBdOrUnitBridge(targetKey: String) {
    when (targetKey) {
        "roi_breakeven", "budget_50_30_20", "freelancer_bdt" -> FinanceBdToolWorkspace(targetKey)
        "world_clock" -> LandAndUnitToolWorkspace("world_clock")
        else -> LandAndUnitToolWorkspace(targetKey)
    }
}

@Composable
private fun PersonalAiMemoryWorkspace(
    enabled: Boolean,
    notes: String,
    onToggleEnabled: (Boolean) -> Unit,
    onSaveNotes: (String) -> Unit
) {
    val context = LocalContext.current
    var draft by remember(notes) { mutableStateOf(notes) }

    MinimalSurfaceCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable Personal AI Memory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "When active, Solución AI uses your preferences across Brain Studio sessions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = enabled, onCheckedChange = onToggleEnabled)
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Your role, goals, preferred tone & key facts") },
                placeholder = { Text("e.g., I am a software engineer in Dhaka; prefer concise bullet replies and Python/Kotlin examples.") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onSaveNotes(draft.trim())
                        Toast.makeText(context, "AI Memory saved", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Memory")
                }
                OutlinedButton(
                    onClick = {
                        draft = ""
                        onSaveNotes("")
                    }
                ) {
                    Text("Clear")
                }
            }
        }
    }
}

@Composable
private fun CustomAiAgentBuilderWorkspace(
    savedJson: String,
    onSaveJson: (String) -> Unit,
    onLaunchAgent: (String) -> Unit
) {
    val agents = remember(savedJson) {
        val list = mutableStateListOf<Pair<String, String>>()
        if (savedJson.isNotBlank()) {
            runCatching {
                val arr = JSONArray(savedJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    list.add(obj.optString("name") to obj.optString("instructions"))
                }
            }
        }
        list
    }
    var name by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }

    MinimalSurfaceCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Create Custom AI Assistant", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Assistant Name (e.g., Startup CFO, UX Writer)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("System Role & Rules") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (name.isNotBlank() && instructions.isNotBlank()) {
                        agents.add(0, name.trim() to instructions.trim())
                        val arr = JSONArray()
                        agents.forEach { (n, inst) ->
                            arr.put(JSONObject().apply { put("name", n); put("instructions", inst) })
                        }
                        onSaveJson(arr.toString())
                        name = ""
                        instructions = ""
                    }
                },
                enabled = name.isNotBlank() && instructions.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Custom Assistant")
            }
        }
    }

    agents.forEachIndexed { idx, (agentName, agentRule) ->
        MinimalSurfaceCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(agentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(agentRule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onLaunchAgent("[Custom Agent: $agentName | $agentRule]\n\n") }) {
                        Text("Use Agent")
                    }
                    OutlinedButton(onClick = {
                        agents.removeAt(idx)
                        val arr = JSONArray()
                        agents.forEach { (n, inst) ->
                            arr.put(JSONObject().apply { put("name", n); put("instructions", inst) })
                        }
                        onSaveJson(arr.toString())
                    }) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}
