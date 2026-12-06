package com.example.ui.screens.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.SuperAppCatalog
import com.example.data.model.OfficialLetterTemplate
import com.example.data.model.QuickNoteItem
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesLettersAndVocabTabContent(
    notes: List<QuickNoteItem>,
    onAddNote: (title: String, body: String, tag: String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        QuickNotepadCard(
            notes = notes,
            onAddNote = onAddNote,
            onDeleteNote = onDeleteNote
        )
        OfficialApplicationGeneratorCard()
        BcsVocabularyBoosterCard()
    }
}

@Composable
private fun QuickNotepadCard(
    notes: List<QuickNoteItem>,
    onAddNote: (title: String, body: String, tag: String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val context = LocalContext.current
    var titleText by remember { mutableStateOf("") }
    var bodyText by remember { mutableStateOf("") }
    var tagText by remember { mutableStateOf("পরীক্ষা") }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("quick_notepad_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("অফলাইন স্মার্ট নোটপ্যাড ও জরুরি মেমো", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("পরীক্ষা", "ক্লাস নোট", "চাকরি", "ব্যক্তিগত")) { tag ->
                    FilterChip(selected = tagText == tag, onClick = { tagText = tag }, label = { Text(tag) })
                }
            }
            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("নোটের শিরোনাম") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("note_title_input")
            )
            OutlinedTextField(
                value = bodyText,
                onValueChange = { bodyText = it },
                label = { Text("বিস্তারিত নোট / সূত্র / রুটিন লিখুন") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("note_body_input")
            )
            Button(
                onClick = {
                    if (titleText.isNotBlank() || bodyText.isNotBlank()) {
                        onAddNote(titleText, bodyText, tagText)
                        titleText = ""
                        bodyText = ""
                        Toast.makeText(context, "নোট সেভ করা হয়েছে।", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("save_note_btn")
            ) {
                Text("নোট সেভ করুন")
            }

            if (notes.isNotEmpty()) {
                notes.take(12).forEach { note ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(note.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText(note.title, "${note.title}\n${note.body}"))
                                        Toast.makeText(context, "নোট কপি হয়েছে।", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "কপি করুন")
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = CrimsonError)
                                }
                            }
                            Text(note.tag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            if (note.body.isNotBlank()) {
                                Text(note.body, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialApplicationGeneratorCard() {
    val context = LocalContext.current
    val templates = SuperAppCatalog.applicationTemplates
    var selectedTemplate by remember { mutableStateOf(templates.first()) }
    var name by remember { mutableStateOf("") }
    var college by remember { mutableStateOf("সরকারি সুজাত আলী কলেজ") }
    var department by remember { mutableStateOf("রাষ্ট্রবিজ্ঞান") }
    var year by remember { mutableStateOf("৪র্থ বর্ষ") }
    var roll by remember { mutableStateOf("") }

    val dateStr = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }
    val generatedText = remember(selectedTemplate, name, college, department, year, roll, dateStr) {
        selectedTemplate.bodyTemplate
            .replace("{DATE}", dateStr)
            .replace("{NAME}", name.ifBlank { "[আপনার নাম]" })
            .replace("{COLLEGE}", college.ifBlank { "[কলেজের নাম]" })
            .replace("{DEPARTMENT}", department.ifBlank { "[বিভাগের নাম]" })
            .replace("{YEAR}", year.ifBlank { "[বর্ষ]" })
            .replace("{ROLL}", roll.ifBlank { "[রোল/রেজি নং]" })
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("application_generator_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Description, contentDescription = null, tint = Emerald600)
                Text("আবেদনপত্র ও কভার লেটার জেনারেটর", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(templates, key = { it.id }) { tpl ->
                    FilterChip(
                        selected = selectedTemplate.id == tpl.id,
                        onClick = { selectedTemplate = tpl },
                        label = { Text(tpl.titleBn) }
                    )
                }
            }
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("শিক্ষার্থী/প্রার্থীর নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = college, onValueChange = { college = it }, label = { Text("কলেজ / প্রতিষ্ঠানের নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = department, onValueChange = { department = it }, label = { Text("বিভাগ") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("রোল/রেজি") }, singleLine = true, modifier = Modifier.weight(0.8f))
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = generatedText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText(selectedTemplate.titleBn, generatedText))
                        Toast.makeText(context, "আবেদনপত্র কপি করা হয়েছে।", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.height(0.dp))
                    Text(" কপি")
                }
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, selectedTemplate.subjectLine)
                            putExtra(Intent.EXTRA_TEXT, generatedText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "আবেদনপত্র শেয়ার করুন"))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Text(" শেয়ার")
                }
            }
        }
    }
}

@Composable
private fun BcsVocabularyBoosterCard() {
    val words = SuperAppCatalog.bcsVocabItems
    var idx by remember { mutableIntStateOf(0) }
    var showDetails by remember { mutableStateOf(true) }
    val item = words[idx % words.size]

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("bcs_vocab_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("BCS ও ব্যাংক ভোকাবুলারি বুস্টার", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text("${(idx % words.size) + 1}/${words.size}", style = MaterialTheme.typography.labelMedium)
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${item.word} (${item.partOfSpeech})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    if (showDetails) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        Text("অর্থ: ${item.meaningBn}", fontWeight = FontWeight.SemiBold, color = Emerald600)
                        Text("Synonym: ${item.synonym}", style = MaterialTheme.typography.bodySmall)
                        Text("Antonym: ${item.antonym}", style = MaterialTheme.typography.bodySmall)
                        Text("Example: ${item.exampleEn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showDetails = !showDetails },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (showDetails) "অর্থ লুকান" else "অর্থ দেখুন")
                }
                Button(
                    onClick = { idx = (idx + 1) % words.size },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("পরবর্তী শব্দ ->")
                }
            }
        }
    }
}
