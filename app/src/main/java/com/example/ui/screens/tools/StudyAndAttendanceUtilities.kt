package com.example.ui.screens.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceCourse
import com.example.data.model.StudyPlannerTask
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun PomodoroAndPlannerTabContent(
    tasks: List<StudyPlannerTask>,
    totalFocusMinutes: Int,
    onAddFocusMinutes: (Int) -> Unit,
    onAddTask: (String, String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    var selectedDurationMin by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }

    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskSubject by remember { mutableStateOf("") }

    LaunchedEffect(isRunning, selectedDurationMin) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                if (selectedDurationMin >= 15) {
                    onAddFocusMinutes(selectedDurationMin)
                }
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedClock = String.format(Locale.US, "%02d:%02d", mins, secs)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Pomodoro Focus Timer
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("পোমোডোরো ফোকাস টাইমার", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        color = Emerald600.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "মোট ফোকাস: $totalFocusMinutes মি.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Emerald600,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = formattedClock,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("pomodoro_clock_text")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25 to "২৫ মি.", 45 to "৪৫ মি.", 5 to "৫ মি. বিরতি").forEach { (m, label) ->
                        FilterChip(
                            selected = selectedDurationMin == m,
                            onClick = {
                                isRunning = false
                                selectedDurationMin = m
                                remainingSeconds = m * 60
                            },
                            label = { Text(label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        modifier = Modifier.weight(1f).testTag("pomodoro_start_pause_btn")
                    ) {
                        Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRunning) "বিরতি" else "শুরু করুন")
                    }
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            remainingSeconds = selectedDurationMin * 60
                        },
                        modifier = Modifier.testTag("pomodoro_reset_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("রিসেট")
                    }
                }
            }
        }

        // Daily Study Planner
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("দৈনিক পড়াশোনার লক্ষ্য ও রুটিন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    label = { Text("আজকের পড়াশোনার টাস্ক লিখুন") },
                    placeholder = { Text("যেমন: রাষ্ট্রবিজ্ঞান অধ্যায় ৩ রিভিশন") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("study_task_title_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newTaskSubject,
                        onValueChange = { newTaskSubject = it },
                        label = { Text("বিষয় (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newTaskTitle.isNotBlank()) {
                                onAddTask(newTaskTitle, newTaskSubject)
                                newTaskTitle = ""
                                newTaskSubject = ""
                            }
                        },
                        modifier = Modifier.testTag("add_study_task_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("যোগ করুন")
                    }
                }

                if (tasks.isEmpty()) {
                    Text(
                        text = "এখনো কোনো স্টাডি টাস্ক যোগ করা হয়নি। উপরে আপনার আজকের পড়ার টার্গেট লিখে যোগ করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    tasks.forEach { task ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { onToggleTask(task.id) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    if (task.subject.isNotBlank()) {
                                        Text(
                                            text = task.subject,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassAttendanceTabContent(
    courses: List<AttendanceCourse>,
    onAddCourse: (String) -> Unit,
    onRecordAttendance: (String, Boolean) -> Unit,
    onDeleteCourse: (String) -> Unit
) {
    var courseName by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("NU ৭৫% ক্লাস হাজিরা ট্র্যাকার", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "জাতীয় বিশ্ববিদ্যালয়ের পরীক্ষায় ফর্ম ফিলাপের জন্য ন্যূনতম ৭৫% উপস্থিতি প্রয়োজন। প্রতিটি কোর্সের ক্লাস হিসাব রাখুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = courseName,
                        onValueChange = { courseName = it },
                        label = { Text("বিষয়/কোর্সের নাম") },
                        placeholder = { Text("যেমন: পাশ্চাত্য রাষ্ট্রচিন্তা") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("attendance_course_input")
                    )
                    Button(
                        onClick = {
                            if (courseName.isNotBlank()) {
                                onAddCourse(courseName)
                                courseName = ""
                            }
                        },
                        modifier = Modifier.testTag("add_attendance_course_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("যোগ")
                    }
                }
            }
        }

        if (courses.isEmpty()) {
            Text(
                text = "এখনো কোনো কোর্স যোগ করা হয়নি। আপনার অনার্সের বিষয়গুলো যোগ করে প্রতিদিন উপস্থিতি মার্ক করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            courses.forEach { course ->
                val pct = course.percentage
                val isSafe = course.totalClasses == 0 || pct >= 75f
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("attendance_card_${course.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(course.courseName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "উপস্থিত: ${course.attended} / মোট ক্লাস: ${course.totalClasses}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = (if (isSafe) Emerald600 else CrimsonError).copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.1f%%", pct),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSafe) Emerald600 else CrimsonError,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteCourse(course.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = CrimsonError)
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                            color = if (isSafe) Emerald600 else CrimsonError,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val guidanceText = when {
                            course.totalClasses == 0 -> "উপস্থিতি মার্ক করা শুরু করুন।"
                            pct >= 75f -> "চমৎকার! আপনি নিরাপদ জোনে আছেন (আরও ${course.safeSkipsAvailable()}টি ক্লাস মিস করলেও ৭৫% থাকবে)।"
                            else -> "সতর্কতা: ৭৫% পূর্ণ করতে পরবর্তী টানা ${course.classesNeededFor75()}টি ক্লাসে উপস্থিত থাকতে হবে।"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isSafe) Emerald600 else CrimsonError,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(guidanceText, style = MaterialTheme.typography.bodySmall)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onRecordAttendance(course.id, true) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+ উপস্থিত")
                            }
                            OutlinedButton(
                                onClick = { onRecordAttendance(course.id, false) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+ অনুপস্থিত")
                            }
                        }
                    }
                }
            }
        }
    }
}
