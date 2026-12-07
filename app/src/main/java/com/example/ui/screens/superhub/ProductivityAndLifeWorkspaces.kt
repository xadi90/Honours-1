package com.example.ui.screens.superhub

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.UniversalUtilityEngine
import com.example.data.model.ExpenseEntry
import com.example.data.model.ExpenseType
import com.example.data.model.StudyPlannerTask
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProductivityAndLifeWorkspace(
    targetKey: String,
    workspaceStore: Map<String, String>,
    onSaveWorkspace: (key: String, json: String) -> Unit,
    studyTasks: List<StudyPlannerTask>,
    totalFocusMinutes: Int,
    expenseEntries: List<ExpenseEntry>
) {
    when (targetKey) {
        "personal_calendar" -> CalendarAgendaWorkspace(workspaceStore["calendar"].orEmpty()) { onSaveWorkspace("calendar", it) }
        "habit_tracker" -> HabitTrackerWorkspace(workspaceStore["habits"].orEmpty()) { onSaveWorkspace("habits", it) }
        "goal_tracker" -> GoalTrackerWorkspace(workspaceStore["goals"].orEmpty()) { onSaveWorkspace("goals", it) }
        "time_tracker" -> TimeTrackerWorkspace(workspaceStore["time_logs"].orEmpty()) { onSaveWorkspace("time_logs", it) }
        "productivity_analytics" -> ProductivityAnalyticsWorkspace(studyTasks, totalFocusMinutes, expenseEntries, workspaceStore)
        "project_planner" -> ProjectBoardWorkspace(workspaceStore["projects"].orEmpty()) { onSaveWorkspace("projects", it) }
        "workflow_builder" -> WorkflowBuilderWorkspace(workspaceStore["workflows"].orEmpty()) { onSaveWorkspace("workflows", it) }
        "savings_goals" -> SavingsGoalWorkspace(workspaceStore["savings"].orEmpty()) { onSaveWorkspace("savings", it) }
        "shopping_list" -> ShoppingListWorkspace(workspaceStore["shopping"].orEmpty()) { onSaveWorkspace("shopping", it) }
        "meal_planner" -> MealPlannerWorkspace(workspaceStore["meals"].orEmpty()) { onSaveWorkspace("meals", it) }
        "personal_journal" -> JournalWorkspace("journal", "Private Daily Journal", workspaceStore["journal"].orEmpty()) { onSaveWorkspace("journal", it) }
        "gratitude_journal" -> JournalWorkspace("gratitude", "3 Things I Am Grateful For", workspaceStore["gratitude"].orEmpty()) { onSaveWorkspace("gratitude", it) }
        "decision_matrix" -> DecisionMatrixWorkspace()
        "home_planner" -> HomePlannerWorkspace(workspaceStore["home_chores"].orEmpty()) { onSaveWorkspace("home_chores", it) }
    }
}

private fun parseJsonObjects(raw: String): MutableList<JSONObject> {
    if (raw.isBlank()) return mutableListOf()
    return runCatching {
        val arr = JSONArray(raw)
        MutableList(arr.length()) { arr.optJSONObject(it) ?: JSONObject() }
    }.getOrDefault(mutableListOf())
}

private fun toJsonString(list: List<JSONObject>): String {
    val arr = JSONArray()
    list.forEach { arr.put(it) }
    return arr.toString()
}

@Composable
private fun CalendarAgendaWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val events = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var title by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var timeStr by remember { mutableStateOf("10:00 AM") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Calendar Event", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateStr, onValueChange = { dateStr = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = timeStr, onValueChange = { timeStr = it }, label = { Text("Time") }, singleLine = true, modifier = Modifier.weight(0.8f))
                }
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            events.add(0, JSONObject().put("title", title.trim()).put("date", dateStr.trim()).put("time", timeStr.trim()))
                            onSave(toJsonString(events))
                            title = ""
                        }
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Schedule Event") }
            }
        }
        events.forEachIndexed { idx, obj ->
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(obj.optString("title"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${obj.optString("date")} • ${obj.optString("time")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { events.removeAt(idx); onSave(toJsonString(events)) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete event", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitTrackerWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val habits = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var name by remember { mutableStateOf("") }
    var freq by remember { mutableStateOf("Daily") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Habit or Recurring Routine") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Daily", "Weekdays", "Weekly").forEach { f ->
                        FilterChip(selected = freq == f, onClick = { freq = f }, label = { Text(f) })
                    }
                }
                Button(onClick = {
                    if (name.isNotBlank()) {
                        habits.add(0, JSONObject().put("name", name.trim()).put("freq", freq).put("streak", 0).put("doneToday", false))
                        onSave(toJsonString(habits))
                        name = ""
                    }
                }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Add Habit") }
            }
        }
        habits.forEachIndexed { idx, h ->
            val done = h.optBoolean("doneToday", false)
            val streak = h.optInt("streak", 0)
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        val nextDone = !done
                        val updated = JSONObject(h.toString()).put("doneToday", nextDone).put("streak", if (nextDone) streak + 1 else (streak - 1).coerceAtLeast(0))
                        habits[idx] = updated
                        onSave(toJsonString(habits))
                    }) {
                        Icon(if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, contentDescription = "Complete habit", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(h.optString("name"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${h.optString("freq")} • Streak: $streak", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { habits.removeAt(idx); onSave(toJsonString(habits)) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete habit", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalTrackerWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val goals = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var goalName by remember { mutableStateOf("") }
    var targetLabel by remember { mutableStateOf("Q2 Milestone") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = goalName, onValueChange = { goalName = it }, label = { Text("Goal / Skill Objective") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetLabel, onValueChange = { targetLabel = it }, label = { Text("Target / Deadline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (goalName.isNotBlank()) {
                        goals.add(0, JSONObject().put("name", goalName.trim()).put("target", targetLabel.trim()).put("progress", 20))
                        onSave(toJsonString(goals))
                        goalName = ""
                    }
                }, enabled = goalName.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Create Goal") }
            }
        }
        goals.forEachIndexed { idx, g ->
            val pct = g.optInt("progress", 0).coerceIn(0, 100)
            MinimalSurfaceCard {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(g.optString("name"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${g.optString("target")} • $pct%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { goals.removeAt(idx); onSave(toJsonString(goals)) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete goal", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    Slider(value = pct.toFloat(), onValueChange = { v ->
                        goals[idx] = JSONObject(g.toString()).put("progress", v.toInt())
                        onSave(toJsonString(goals))
                    }, valueRange = 0f..100f)
                }
            }
        }
    }
}

@Composable
private fun TimeTrackerWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val logs = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var label by remember { mutableStateOf("Deep Work Sprint") }
    var running by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableLongStateOf(0L) }

    LaunchedEffect(running) {
        while (running) {
            delay(1000L)
            elapsedSec += 1L
        }
    }
    val fmt = String.format(Locale.US, "%02d:%02d:%02d", elapsedSec / 3600, (elapsedSec % 3600) / 60, elapsedSec % 60)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(fmt, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Project / Activity Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) {
                        Icon(if (running) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text(if (running) "Pause" else "Start")
                    }
                    OutlinedButton(onClick = {
                        if (elapsedSec > 0) {
                            running = false
                            logs.add(0, JSONObject().put("label", label.ifBlank { "Session" }).put("duration", fmt).put("sec", elapsedSec))
                            onSave(toJsonString(logs))
                            elapsedSec = 0L
                        }
                    }, enabled = elapsedSec > 0) { Text("Log Time") }
                }
            }
        }
        logs.take(15).forEachIndexed { idx, l ->
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(l.optString("label"), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(l.optString("duration"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { logs.removeAt(idx); onSave(toJsonString(logs)) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete log", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductivityAnalyticsWorkspace(
    tasks: List<StudyPlannerTask>,
    focusMinutes: Int,
    expenses: List<ExpenseEntry>,
    workspaceStore: Map<String, String>
) {
    val context = LocalContext.current
    val completedTasks = tasks.count { it.isCompleted }
    val taskPct = if (tasks.isEmpty()) 0 else (completedTasks * 100) / tasks.size
    val habitCount = parseJsonObjects(workspaceStore["habits"].orEmpty()).size
    val habitsDone = parseJsonObjects(workspaceStore["habits"].orEmpty()).count { it.optBoolean("doneToday", false) }
    val timeLogSec = parseJsonObjects(workspaceStore["time_logs"].orEmpty()).sumOf { it.optLong("sec", 0L) }
    val income = expenses.filter { it.type == ExpenseType.INCOME }.sumOf { it.amount }
    val spent = expenses.filter { it.type == ExpenseType.EXPENSE }.sumOf { it.amount }

    val report = buildString {
        appendLine("Solución Productivity Report")
        appendLine("• Focus Minutes Logged: $focusMinutes mins")
        appendLine("• Tasks Completed: $completedTasks / ${tasks.size} ($taskPct%)")
        appendLine("• Habits Checked Today: $habitsDone / $habitCount")
        appendLine("• Tracked Work Time: ${timeLogSec / 60} mins")
        appendLine("• Cashflow Summary: Income ${income.toInt()} | Expense ${spent.toInt()}")
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MinimalBadgeChip(text = "Live Analytics")
                Text("Focus Logged: $focusMinutes mins • Tracked Time: ${timeLogSec / 60} mins", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Tasks Done: $completedTasks / ${tasks.size} ($taskPct%)", style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(progress = { taskPct / 100f }, modifier = Modifier.fillMaxWidth())
                Text("Habits Done Today: $habitsDone / $habitCount", style = MaterialTheme.typography.bodySmall)
                Text(String.format(Locale.US, "Ledger Net: %.0f (In %.0f - Out %.0f)", income - spent, income, spent), style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Analytics", report))
                    Toast.makeText(context, "Report copied", Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Copy Summary Report")
                }
            }
        }
    }
}

@Composable
private fun ProjectBoardWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val items = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var title by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("Me") }
    var filterStatus by remember { mutableStateOf("All") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Deliverable / Milestone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Owner") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (title.isNotBlank()) {
                        items.add(0, JSONObject().put("title", title.trim()).put("owner", owner.trim()).put("status", "Todo"))
                        onSave(toJsonString(items))
                        title = ""
                    }
                }, enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Add Project Item") }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("All", "Todo", "In Progress", "Done")) { s ->
                FilterChip(selected = filterStatus == s, onClick = { filterStatus = s }, label = { Text(s) })
            }
        }
        items.forEachIndexed { idx, obj ->
            val st = obj.optString("status", "Todo")
            if (filterStatus == "All" || filterStatus == st) {
                MinimalSurfaceCard {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(obj.optString("title"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Owner: ${obj.optString("owner")} • $st", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        OutlinedButton(onClick = {
                            val next = when (st) { "Todo" -> "In Progress"; "In Progress" -> "Done"; else -> "Todo" }
                            items[idx] = JSONObject(obj.toString()).put("status", next)
                            onSave(toJsonString(items))
                        }) { Text("Advance") }
                        IconButton(onClick = { items.removeAt(idx); onSave(toJsonString(items)) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkflowBuilderWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val steps = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var stepText by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = stepText, onValueChange = { stepText = it }, label = { Text("Add Workflow Step / SOP Action") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (stepText.isNotBlank()) {
                            steps.add(JSONObject().put("step", stepText.trim()).put("done", false))
                            onSave(toJsonString(steps))
                            stepText = ""
                        }
                    }, enabled = stepText.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Add Step") }
                    OutlinedButton(onClick = {
                        steps.indices.forEach { i -> steps[i] = JSONObject(steps[i].toString()).put("done", false) }
                        onSave(toJsonString(steps))
                    }) { Text("Reset Run") }
                }
            }
        }
        steps.forEachIndexed { idx, s ->
            val checked = s.optBoolean("done", false)
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked, onCheckedChange = {
                        steps[idx] = JSONObject(s.toString()).put("done", it)
                        onSave(toJsonString(steps))
                    })
                    Text("${idx + 1}. ${s.optString("step")}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = { steps.removeAt(idx); onSave(toJsonString(steps)) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete step", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun SavingsGoalWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val jars = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var title by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("50000") }
    var savedStr by remember { mutableStateOf("10000") }
    var monthlyStr by remember { mutableStateOf("5000") }

    val t = targetStr.toDoubleOrNull() ?: 0.0
    val s = savedStr.toDoubleOrNull() ?: 0.0
    val m = monthlyStr.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 1.0
    val monthsLeft = kotlin.math.ceil(((t - s).coerceAtLeast(0.0)) / m).toInt()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Estimated time to reach target: $monthsLeft month(s)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal Name (e.g., Emergency Fund)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = targetStr, onValueChange = { targetStr = it }, label = { Text("Target") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = savedStr, onValueChange = { savedStr = it }, label = { Text("Saved") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = monthlyStr, onValueChange = { monthlyStr = it }, label = { Text("/Month") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Button(onClick = {
                    if (title.isNotBlank() && t > 0) {
                        jars.add(0, JSONObject().put("name", title.trim()).put("target", t).put("saved", s))
                        onSave(toJsonString(jars))
                        title = ""
                    }
                }, enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Save Jar") }
            }
        }
        jars.forEachIndexed { idx, j ->
            val targetVal = j.optDouble("target", 1.0).coerceAtLeast(1.0)
            val savedVal = j.optDouble("saved", 0.0)
            MinimalSurfaceCard {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${j.optString("name")} (${savedVal.toInt()} / ${targetVal.toInt()})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { jars.removeAt(idx); onSave(toJsonString(jars)) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    LinearProgressIndicator(progress = { (savedVal / targetVal).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ShoppingListWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val items = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var name by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("0") }
    val total = items.filter { !it.optBoolean("bought", false) }.sumOf { it.optDouble("price", 0.0) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(String.format(Locale.US, "Remaining Estimated Total: %.2f", total), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name") }, singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.8f))
                }
                Button(onClick = {
                    if (name.isNotBlank()) {
                        items.add(0, JSONObject().put("name", name.trim()).put("price", priceStr.toDoubleOrNull() ?: 0.0).put("bought", false))
                        onSave(toJsonString(items))
                        name = ""; priceStr = "0"
                    }
                }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Add to List") }
            }
        }
        items.forEachIndexed { idx, obj ->
            val bought = obj.optBoolean("bought", false)
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = bought, onCheckedChange = {
                        items[idx] = JSONObject(obj.toString()).put("bought", it)
                        onSave(toJsonString(items))
                    })
                    Column(Modifier.weight(1f)) {
                        Text(obj.optString("name"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(String.format(Locale.US, "Est: %.2f", obj.optDouble("price", 0.0)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { items.removeAt(idx); onSave(toJsonString(items)) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun MealPlannerWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val meals = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var day by remember { mutableStateOf("Monday") }
    var mealName by remember { mutableStateOf("") }
    var calStr by remember { mutableStateOf("550") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday")) { d ->
                FilterChip(selected = day == d, onClick = { day = d }, label = { Text(d) })
            }
        }
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mealName, onValueChange = { mealName = it }, label = { Text("Meal ($day)") }, singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = calStr, onValueChange = { calStr = it }, label = { Text("kcal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.7f))
                }
                Button(onClick = {
                    if (mealName.isNotBlank()) {
                        meals.add(0, JSONObject().put("day", day).put("meal", mealName.trim()).put("kcal", calStr.toIntOrNull() ?: 500))
                        onSave(toJsonString(meals))
                        mealName = ""
                    }
                }, enabled = mealName.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Add Meal") }
            }
        }
        meals.filter { it.optString("day") == day }.forEach { m ->
            val realIdx = meals.indexOf(m)
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(m.optString("meal"), style = MaterialTheme.typography.titleSmall)
                        Text("${m.optInt("kcal")} kcal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { if (realIdx >= 0) { meals.removeAt(realIdx); onSave(toJsonString(meals)) } }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalWorkspace(key: String, promptLabel: String, rawJson: String, onSave: (String) -> Unit) {
    val entries = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var text by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("Focused") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Focused", "Grateful", "Calm", "Energized", "Reflective")) { m ->
                        FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m) })
                    }
                }
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(promptLabel) }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (text.isNotBlank()) {
                        val dt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date())
                        entries.add(0, JSONObject().put("text", text.trim()).put("mood", mood).put("date", dt))
                        onSave(toJsonString(entries))
                        text = ""
                    }
                }, enabled = text.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Save Entry") }
            }
        }
        entries.forEachIndexed { idx, e ->
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${e.optString("date")} • ${e.optString("mood")}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(e.optString("text"), style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { entries.removeAt(idx); onSave(toJsonString(entries)) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun DecisionMatrixWorkspace() {
    var optionA by remember { mutableStateOf("Option A") }
    var optionB by remember { mutableStateOf("Option B") }
    var costA by remember { mutableFloatStateOf(7f) }
    var impactA by remember { mutableFloatStateOf(8f) }
    var costB by remember { mutableFloatStateOf(6f) }
    var impactB by remember { mutableFloatStateOf(6f) }

    val ranked = remember(optionA, optionB, costA, impactA, costB, impactB) {
        UniversalUtilityEngine.calculateDecisionRanking(
            criteria = listOf("Value / Cost" to 0.4, "Long-Term Impact" to 0.6),
            options = listOf(
                optionA.ifBlank { "Option A" } to listOf(costA.toDouble(), impactA.toDouble()),
                optionB.ifBlank { "Option B" } to listOf(costB.toDouble(), impactB.toDouble())
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinimalSurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Recommended Winner: ${ranked.first().first}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                ranked.forEach { (n, sc) -> Text("$n: ${String.format(Locale.US, "%.2f", sc)} / 10", style = MaterialTheme.typography.bodySmall) }
            }
        }
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = optionA, onValueChange = { optionA = it }, label = { Text("First Option") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Cost Value (${costA.toInt()}/10)", style = MaterialTheme.typography.labelSmall)
                Slider(value = costA, onValueChange = { costA = it }, valueRange = 1f..10f)
                Text("Impact (${impactA.toInt()}/10)", style = MaterialTheme.typography.labelSmall)
                Slider(value = impactA, onValueChange = { impactA = it }, valueRange = 1f..10f)
                OutlinedTextField(value = optionB, onValueChange = { optionB = it }, label = { Text("Second Option") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Cost Value (${costB.toInt()}/10)", style = MaterialTheme.typography.labelSmall)
                Slider(value = costB, onValueChange = { costB = it }, valueRange = 1f..10f)
                Text("Impact (${impactB.toInt()}/10)", style = MaterialTheme.typography.labelSmall)
                Slider(value = impactB, onValueChange = { impactB = it }, valueRange = 1f..10f)
            }
        }
    }
}

@Composable
private fun HomePlannerWorkspace(rawJson: String, onSave: (String) -> Unit) {
    val chores = remember(rawJson) { mutableStateListOf<JSONObject>().apply { addAll(parseJsonObjects(rawJson)) } }
    var room by remember { mutableStateOf("Kitchen") }
    var task by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Living Room", "Kitchen", "Bedroom", "Workspace")) { r ->
                FilterChip(selected = room == r, onClick = { room = r }, label = { Text(r) })
            }
        }
        MinimalSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = task, onValueChange = { task = it }, label = { Text("Chore / Maintenance for $room") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (task.isNotBlank()) {
                        chores.add(0, JSONObject().put("room", room).put("task", task.trim()).put("done", false))
                        onSave(toJsonString(chores))
                        task = ""
                    }
                }, enabled = task.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Add Chore")
                }
            }
        }
        chores.forEachIndexed { idx, c ->
            MinimalSurfaceCard {
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = c.optBoolean("done", false), onCheckedChange = {
                        chores[idx] = JSONObject(c.toString()).put("done", it)
                        onSave(toJsonString(chores))
                    })
                    Column(Modifier.weight(1f)) {
                        Text(c.optString("task"), style = MaterialTheme.typography.bodyMedium)
                        Text(c.optString("room"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { chores.removeAt(idx); onSave(toJsonString(chores)) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
