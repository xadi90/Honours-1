package com.example.ui.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.NuFullBookContentBuilder
import com.example.data.model.FullBookChapter
import com.example.data.model.PdfResource
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HonoursTopBar

private enum class BookReaderTheme(
    val label: String,
    val bg: Color,
    val surface: Color,
    val text: Color,
    val secondaryText: Color
) {
    DAY("দিন", Color(0xFFFDFBF7), Color.White, Color(0xFF0F172A), Color(0xFF475569)),
    SEPIA("সেপিয়া", Color(0xFFF4ECD8), Color(0xFFFAF3E3), Color(0xFF3E2723), Color(0xFF5D4037)),
    NIGHT("রাত", Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFFE2E8F0), Color(0xFF94A3B8))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullBookReaderScreen(
    pdf: PdfResource?,
    isBookmarked: Boolean,
    getInitialChapter: suspend (String) -> Int,
    onSaveChapterProgress: (String, Int) -> Unit,
    onRecordRecentPdf: (String) -> Unit,
    onToggleBookmark: (PdfResource, Int) -> Unit,
    onOpenPdfReader: (String) -> Unit,
    onAskAi: (String) -> Unit,
    onBackClick: () -> Unit
) {
    if (pdf == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            HonoursTopBar(title = "বই পাঠক", onBackClick = onBackClick)
            EmptyStateView(
                icon = Icons.Default.PictureAsPdf,
                title = "বইটি পাওয়া যায়নি",
                message = "লাইব্রেরি থেকে অন্য একটি বই নির্বাচন করুন।"
            )
        }
        return
    }

    val chapters: List<FullBookChapter> = remember(pdf.id) {
        NuFullBookContentBuilder.buildFullBookChapters(pdf)
    }

    var currentChapterIndex by remember(pdf.id) { mutableIntStateOf(0) }
    var fontSizeSp by remember { mutableIntStateOf(16) }
    var readerTheme by remember { mutableStateOf(BookReaderTheme.DAY) }
    var selectedQaTab by remember { mutableIntStateOf(0) }
    var showTocSheet by remember { mutableStateOf(false) }

    LaunchedEffect(pdf.id) {
        onRecordRecentPdf(pdf.id)
        val savedIdx = getInitialChapter("fullbook_${pdf.id}")
        currentChapterIndex = savedIdx.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    }

    LaunchedEffect(pdf.id, currentChapterIndex) {
        onSaveChapterProgress("fullbook_${pdf.id}", currentChapterIndex)
    }

    val activeChapter = chapters.getOrNull(currentChapterIndex) ?: chapters.first()

    Scaffold(
        containerColor = readerTheme.bg,
        topBar = {
            HonoursTopBar(
                title = pdf.subjectName.ifBlank { pdf.title },
                subtitle = buildString {
                    append(pdf.departmentName)
                    if (pdf.courseCode.isNotBlank()) {
                        append(" • কোডঃ ${toBanglaDigits(pdf.courseCode)}")
                    }
                    append(" • অধ্যায় ${toBanglaDigits((currentChapterIndex + 1).toString())}/${toBanglaDigits(chapters.size.toString())}")
                },
                onBackClick = onBackClick,
                actions = {
                    IconButton(
                        onClick = { showTocSheet = true },
                        modifier = Modifier.testTag("full_book_toc_btn")
                    ) {
                        Icon(Icons.Default.FormatListBulleted, contentDescription = "সূচিপত্র")
                    }
                    IconButton(
                        onClick = { onToggleBookmark(pdf, currentChapterIndex + 1) },
                        modifier = Modifier.testTag("full_book_bookmark_btn")
                    ) {
                        Icon(
                            if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "বুকমার্ক"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                color = readerTheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (currentChapterIndex > 0) currentChapterIndex-- },
                        enabled = currentChapterIndex > 0
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("পূর্ববর্তী")
                    }

                    Text(
                        text = "অধ্যায় ${currentChapterIndex + 1} / ${chapters.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = readerTheme.text
                    )

                    Button(
                        onClick = { if (currentChapterIndex < chapters.lastIndex) currentChapterIndex++ },
                        enabled = currentChapterIndex < chapters.lastIndex
                    ) {
                        Text("পরবর্তী")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(readerTheme.bg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = readerTheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, readerTheme.secondaryText.copy(alpha = 0.16f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BookReaderTheme.entries.forEach { mode ->
                                    FilterChip(
                                        selected = readerTheme == mode,
                                        onClick = { readerTheme = mode },
                                        label = { Text(mode.label, fontSize = 12.sp) }
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { fontSizeSp = (fontSizeSp - 1).coerceAtLeast(13) }) {
                                    Icon(Icons.Default.TextDecrease, contentDescription = "লেখা ছোট করুন", tint = readerTheme.text)
                                }
                                Text("${fontSizeSp}sp", fontSize = 12.sp, color = readerTheme.secondaryText)
                                IconButton(onClick = { fontSizeSp = (fontSizeSp + 1).coerceAtMost(22) }) {
                                    Icon(Icons.Default.TextIncrease, contentDescription = "লেখা বড় করুন", tint = readerTheme.text)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onOpenPdfReader(pdf.id) },
                                modifier = Modifier.weight(1f).testTag("full_book_open_pdf_btn")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("সম্পূর্ণ PDF / সেভ")
                            }
                            Button(
                                onClick = {
                                    onAskAi("${pdf.subjectName} (${pdf.courseCode}) — অধ্যায় ${activeChapter.chapterNumber}: ${activeChapter.titleBn} সম্পর্কে বিস্তারিত পরীক্ষার উত্তর ও সহজ ব্যাখ্যা দাও।")
                                },
                                modifier = Modifier.weight(1f).testTag("full_book_ask_ai_btn")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI দিয়ে বুঝুন")
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(chapters) { idx, ch ->
                        FilterChip(
                            selected = currentChapterIndex == idx,
                            onClick = { currentChapterIndex = idx },
                            label = {
                                Text(text = "অধ্যায় ${ch.chapterNumber}", maxLines = 1)
                            }
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0284C7),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "অধ্যায় ${activeChapter.chapterNumber}",
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeChapter.titleBn,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeChapter.titleEn,
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (activeChapter.learningObjectives.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = readerTheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "শিখনফল (Learning Objectives)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0284C7)
                            )
                            activeChapter.learningObjectives.forEach { obj ->
                                Text(
                                    text = "• $obj",
                                    fontSize = (fontSizeSp - 1).sp,
                                    lineHeight = (fontSizeSp + 6).sp,
                                    color = readerTheme.text
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = readerTheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "মূল পাঠ ও বিস্তারিত আলোচনা",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = readerTheme.text
                        )
                        HorizontalDivider(color = readerTheme.secondaryText.copy(alpha = 0.15f))
                        Text(
                            text = activeChapter.coreDiscussionBn,
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp + 9).sp,
                            color = readerTheme.text
                        )
                    }
                }
            }

            if (activeChapter.keyTerms.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = readerTheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "গুরুত্বপূর্ণ পরিভাষা (Key Concepts)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F766E)
                            )
                            activeChapter.keyTerms.forEach { (term, definition) ->
                                Surface(
                                    color = readerTheme.bg,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = term,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = fontSizeSp.sp,
                                            color = readerTheme.text
                                        )
                                        Text(
                                            text = definition,
                                            fontSize = (fontSizeSp - 1).sp,
                                            lineHeight = (fontSizeSp + 6).sp,
                                            color = readerTheme.secondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = readerTheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "পরীক্ষার প্রশ্নোত্তর (Part A / B / C)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = readerTheme.text
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ক-বিভাগ", "খ-বিভাগ", "গ-বিভাগ").forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = selectedQaTab == idx,
                                    onClick = { selectedQaTab = idx },
                                    label = { Text(label) }
                                )
                            }
                        }

                        val activeQaList = when (selectedQaTab) {
                            0 -> activeChapter.briefQuestions
                            1 -> activeChapter.shortQuestions
                            else -> activeChapter.broadQuestions
                        }

                        activeQaList.forEachIndexed { i, (question, answer) ->
                            Surface(
                                color = readerTheme.bg,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "প্রশ্ন ${i + 1}: $question",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = fontSizeSp.sp,
                                        color = readerTheme.text
                                    )
                                    Text(
                                        text = if (selectedQaTab == 2) "উত্তর রূপরেখা: $answer" else "উত্তর: $answer",
                                        fontSize = (fontSizeSp - 1).sp,
                                        lineHeight = (fontSizeSp + 6).sp,
                                        color = readerTheme.secondaryText
                                    )
                                    if (selectedQaTab >= 1) {
                                        OutlinedButton(
                                            onClick = {
                                                onAskAi("${pdf.subjectName} (${pdf.courseCode}): '$question' প্রশ্নটির জাতীয় বিশ্ববিদ্যালয় অনার্স পরীক্ষার উপযোগী পূর্ণাঙ্গ উত্তর লেখো।")
                                            }
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("AI দিয়ে পূর্ণাঙ্গ উত্তর পান")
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

    if (showTocSheet) {
        ModalBottomSheet(onDismissRequest = { showTocSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "সূচিপত্র — ${pdf.subjectName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "যেকোনো অধ্যায়ে সরাসরি যেতে ট্যাপ করুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()
                chapters.forEachIndexed { idx, ch ->
                    Surface(
                        color = if (idx == currentChapterIndex) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                currentChapterIndex = idx
                                showTocSheet = false
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "অধ্যায় ${ch.chapterNumber}: ${ch.titleBn}",
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ch.titleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
