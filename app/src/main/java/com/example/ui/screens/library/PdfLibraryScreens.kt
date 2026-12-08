package com.example.ui.screens.library

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.PdfDownloadState
import com.example.core.PdfToolkitUtils
import com.example.core.PdfUtils
import com.example.data.catalog.AcademicSeedCatalog
import com.example.data.catalog.NuFullBookContentBuilder
import com.example.data.catalog.NuHonoursBookCatalog
import com.example.data.model.BookmarkItem
import com.example.data.model.Department
import com.example.data.model.PdfResource
import com.example.data.model.StructuredAiAnswer
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.components.SoftGlassSurface
import java.io.File

@Composable
fun AllDepartmentsPdfLibraryScreen(
    departments: List<Department>,
    pdfs: List<PdfResource>,
    onDepartmentYearClick: (String, Int) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenPdfReader: (String) -> Unit,
    onOpenFullBook: (String) -> Unit = onOpenPdfReader,
    onOpenExamResults: () -> Unit = {},
    bookmarks: List<BookmarkItem> = emptyList(),
    savedAnswers: List<StructuredAiAnswer> = emptyList(),
    onOpenSavedAnswer: (StructuredAiAnswer) -> Unit = {},
    onRemoveBookmark: (String) -> Unit = {},
    onDeleteSavedAnswer: (String) -> Unit = {},
    isDownloadedCheck: (PdfResource) -> Boolean = { false },
    offlineRefreshTick: Int = 0,
    onDeleteOfflinePdf: (PdfResource) -> Unit = {},
    onBackClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var exportsRefreshTick by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    val orderedDepartments = remember(departments) {
        val priorityOrder = listOf(
            "social_work", "history", "political_science", "accounting",
            "marketing", "management", "finance_banking", "bangla", "english",
            "economics", "sociology", "islamic_history", "philosophy",
            "mathematics", "physics", "chemistry", "botany", "zoology",
            "psychology", "geography", "statistics", "other_honours"
        )
        departments.sortedWith(
            compareBy<Department> { dept ->
                val idx = priorityOrder.indexOf(dept.id)
                if (idx >= 0) idx else 100 + dept.sortOrder.toInt()
            }
        )
    }

    val filteredDepts = remember(orderedDepartments, searchQuery) {
        if (searchQuery.isBlank()) orderedDepartments
        else orderedDepartments.filter {
            it.nameBn.contains(searchQuery, ignoreCase = true) ||
                it.nameEn.contains(searchQuery, ignoreCase = true) ||
                it.code.contains(searchQuery, ignoreCase = true)
        }
    }
    val matchingPdfs = remember(pdfs, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else NuHonoursBookCatalog.sortByCourseCode(
            pdfs.filter { NuHonoursBookCatalog.matchesBookQuery(it, searchQuery) }
        ).take(40)
    }
    val popularCourseCodes = remember {
        listOf("211501", "211901", "211903", "211905", "221109", "221901", "231901", "241901", "212501", "212201", "211001")
    }

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HonoursTopBar(
                title = "Solución Library",
                subtitle = "Books, Exports, Saved AI Notes & Offline PDFs",
                onBackClick = onBackClick,
                actions = {
                    IconButton(
                        onClick = onOpenExamResults,
                        modifier = Modifier.testTag("library_exam_results_button")
                    ) {
                        Icon(Icons.Default.Assessment, contentDescription = "সকল পরীক্ষার রেজাল্ট")
                    }
                    IconButton(
                        onClick = onOpenDownloads,
                        modifier = Modifier.testTag("library_downloads_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Download Manager")
                    }
                }
            )

            val libraryTabs = remember {
                listOf(
                    "Educational Library (NU)",
                    "Saved Docs & Exports",
                    "Bookmarks & AI Notes",
                    "Downloads"
                )
            }
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp,
                containerColor = Color.Transparent
            ) {
            libraryTabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            maxLines = 1,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("library_tab_$index")
                )
            }
        }

        if (selectedTab == 1) {
            val exportedFiles = remember(exportsRefreshTick, selectedTab) {
                PdfUtils.getExportDirectory(context)
                    .listFiles()
                    ?.filter { it.isFile }
                    ?.sortedByDescending { it.lastModified() }
                    ?: emptyList()
            }
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().testTag("library_exports_list")
            ) {
                if (exportedFiles.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.Description,
                            title = "No exported files yet",
                            message = "PDFs, resumes, invoices, QR codes, scanned docs, and JSON backups you export will appear here."
                        )
                    }
                } else {
                    items(exportedFiles, key = { it.absolutePath }) { file ->
                        val ext = file.extension.lowercase()
                        val mime = when (ext) {
                            "pdf" -> "application/pdf"
                            "png", "jpg", "jpeg" -> "image/$ext"
                            "json" -> "application/json"
                            "csv" -> "text/csv"
                            else -> "*/*"
                        }
                        val sizeLabel = if (file.length() >= 1024L * 1024L) {
                            String.format("%.2f MB", file.length() / (1024.0 * 1024.0))
                        } else {
                            "${(file.length() / 1024L).coerceAtLeast(1)} KB"
                        }
                        MinimalSurfaceCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (ext == "pdf") Icons.Default.PictureAsPdf else Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        MinimalBadgeChip(text = ext.uppercase().ifBlank { "FILE" })
                                        Text(
                                            text = sizeLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        PdfToolkitUtils.shareFile(context, file, mime, "Share ${file.name}")
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share file")
                                }
                                IconButton(
                                    onClick = {
                                        if (file.delete()) {
                                            exportsRefreshTick++
                                            Toast.makeText(context, "Deleted ${file.name}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete file")
                                }
                            }
                        }
                    }
                }
            }
        } else if (selectedTab == 2) {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().testTag("library_bookmarks_list")
            ) {
                if (savedAnswers.isEmpty() && bookmarks.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.Bookmark,
                            title = "No bookmarks or AI notes yet",
                            message = "Save AI Brain answers, books, or chapters to revisit them quickly here."
                        )
                    }
                } else {
                    if (savedAnswers.isNotEmpty()) {
                        item {
                            Text(
                                text = "Saved AI Notes (${savedAnswers.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(savedAnswers, key = { "lib_ans_${it.id}" }) { ans ->
                            MinimalSurfaceCard(onClick = { onOpenSavedAnswer(ans) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ans.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text("${ans.subjectName} • ${ans.answerLength}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(
                                        onClick = { onDeleteSavedAnswer(ans.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete AI note")
                                    }
                                }
                            }
                        }
                    }
                    if (bookmarks.isNotEmpty()) {
                        item {
                            Text(
                                text = "Bookmarks (${bookmarks.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(bookmarks, key = { "lib_bm_${it.id}" }) { bm ->
                            MinimalSurfaceCard(
                                onClick = {
                                    if (bm.itemType == "pdf" || bm.itemType == "pdf_page") {
                                        onOpenPdfReader(bm.targetId)
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        val sub = if (bm.pageNumber > 0) "${bm.subtitle} • Page ${bm.pageNumber}" else bm.subtitle
                                        Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(
                                        onClick = { onRemoveBookmark(bm.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove bookmark")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (selectedTab == 3) {
            val offlinePdfs = remember(pdfs, offlineRefreshTick) {
                pdfs.filter { isDownloadedCheck(it) }
            }
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().testTag("library_downloads_list")
            ) {
                item {
                    OutlinedButton(
                        onClick = onOpenDownloads,
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Open Full Download Manager")
                    }
                }
                if (offlinePdfs.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.FolderOpen,
                            title = "No offline PDFs saved",
                            message = "Save any book offline from the Educational Library to read anytime without internet."
                        )
                    }
                } else {
                    items(offlinePdfs, key = { "lib_dl_${it.id}" }) { pdf ->
                        val sizeKb = remember(pdf.id, offlineRefreshTick) {
                            (PdfUtils.getOfflinePdfFile(context, pdf.id, pdf.localFileName).length() / 1024L).coerceAtLeast(1L)
                        }
                        MinimalSurfaceCard(onClick = { onOpenPdfReader(pdf.id) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pdf.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${pdf.departmentName} • $sizeKb KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(
                                    onClick = { onDeleteOfflinePdf(pdf) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete offline PDF")
                                }
                            }
                        }
                    }
                }
            }
        } else {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("বিষয় কোড (211901 / ২১১৯০১), বই বা বিভাগ খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Cancel, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pdf_library_dept_search")
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text(
                            text = "কোড খুঁজুন:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0369A1),
                            modifier = Modifier.padding(end = 2.dp)
                        )
                    }
                    items(popularCourseCodes) { code ->
                        val active = NuHonoursBookCatalog.normalizeDigits(searchQuery.trim()) == code
                        FilterChip(
                            selected = active,
                            onClick = {
                                searchQuery = if (active) "" else code
                            },
                            label = { Text("$code (${toBanglaDigits(code)})", fontSize = 11.sp) }
                        )
                    }
                }
            }

            if (searchQuery.isBlank()) {
                item {
                    Card(
                        onClick = onOpenExamResults,
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0369A1)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_exam_results_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Assessment,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "সকল পরীক্ষার রেজাল্ট পোর্টাল",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "NU Honours • SSC / HSC • BTEB • ভর্তি ফলাফল ও CGPA ক্যালকুলেটর",
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Exam Results",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            if (matchingPdfs.isNotEmpty()) {
                item {
                    Text(
                        text = "কোড ও নাম অনুযায়ী বই (${matchingPdfs.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(matchingPdfs, key = { "search_pdf_${it.id}" }) { pdf ->
                    SoftGlassSurface(
                        onClick = { onOpenFullBook(pdf.id) },
                        shape = RoundedCornerShape(16.dp),
                        tinted = false,
                        elevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color(0xFF0284C7))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pdf.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pdf.departmentName} • Year ${pdf.yearNumber}" +
                                        if (pdf.courseCode.isNotBlank()) " • কোডঃ ${pdf.courseCode} (${toBanglaDigits(pdf.courseCode)})" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onOpenPdfReader(pdf.id) }) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "Read PDF", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            items(filteredDepts, key = { it.id }) { dept ->
                val meta = remember(dept.id) {
                    NuHonoursBookCatalog.metaForDepartment(dept.id, dept.nameBn, dept.nameEn)
                }
                val accentColor = remember(meta.accentColorHex) { Color(meta.accentColorHex) }
                val totalBooks = remember(pdfs, dept.id) {
                    pdfs.count { it.departmentId == dept.id }
                }

                SoftGlassSurface(
                    onClick = { onDepartmentYearClick(dept.id, 1) },
                    shape = RoundedCornerShape(20.dp),
                    tinted = false,
                    accentGlow = accentColor,
                    elevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dept_card_${dept.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NuDepartmentBookCoverBadge(
                            deptNameBn = meta.badgeTitleBn,
                            accentColor = accentColor
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                color = accentColor,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = meta.degreeTag,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = meta.englishHeaderTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = meta.badgeTitleBn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Total $totalBooks books in 4 years of education.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (1..4).forEach { yr ->
                                    CircularYearButton(
                                        yearNumber = yr,
                                        onClick = { onDepartmentYearClick(dept.id, yr) }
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
    }
}

@Composable
fun DepartmentPdfScreen(
    department: Department?,
    initialYear: Int = 1,
    pdfs: List<PdfResource>,
    downloadStates: Map<String, PdfDownloadState>,
    isDownloadedCheck: (PdfResource) -> Boolean,
    offlineRefreshTick: Int,
    onBackClick: () -> Unit,
    onOpenPdfReader: (String) -> Unit,
    onDownloadPdf: (PdfResource) -> Unit,
    onCancelDownload: (String) -> Unit,
    onOpenFullBook: (String) -> Unit = onOpenPdfReader
) {
    var selectedYear by remember(department?.id, initialYear) {
        mutableIntStateOf(initialYear.coerceIn(0, 4))
    }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedCode by remember(department?.id, selectedYear) { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val meta = remember(department?.id) {
        NuHonoursBookCatalog.metaForDepartment(
            departmentId = department?.id.orEmpty(),
            fallbackBn = department?.nameBn ?: "বিভাগীয় লাইব্রেরি",
            fallbackEn = department?.nameEn ?: "Honours Department"
        )
    }
    val accentColor = remember(meta.accentColorHex) { Color(meta.accentColorHex) }

    val yearScopedPdfs = remember(pdfs, department?.id, selectedYear) {
        NuHonoursBookCatalog.sortByCourseCode(
            pdfs.filter { pdf ->
                (department == null || pdf.departmentId == department.id) &&
                    (selectedYear == 0 || pdf.yearNumber == selectedYear.toLong())
            }
        )
    }
    val availableCodes = remember(yearScopedPdfs) {
        yearScopedPdfs.map { it.courseCode }.filter { it.isNotBlank() }.distinct()
    }

    val deptPdfs = remember(yearScopedPdfs, selectedCategory, selectedCode, searchQuery) {
        yearScopedPdfs.filter { pdf ->
            (selectedCategory == "All" || pdf.category.equals(selectedCategory, ignoreCase = true)) &&
                (selectedCode == "All" || pdf.courseCode == selectedCode) &&
                NuHonoursBookCatalog.matchesBookQuery(pdf, searchQuery)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FB))
    ) {
        // Signature bright azure header banner matching Reference Screenshot 2
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0284C7), Color(0xFF0EA5E9))
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 0.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = meta.englishHeaderTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = meta.badgeTitleBn,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "All subject list is given below. • ${deptPdfs.size}টি বই",
                        color = Color.White.copy(alpha = 0.92f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                // Top-right white curved Year badge
                Surface(
                    color = Color.White.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 24.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        val yrTop = when (selectedYear) {
                            1 -> "1st"
                            2 -> "2nd"
                            3 -> "3rd"
                            4 -> "4th"
                            else -> "All"
                        }
                        Text(
                            text = yrTop,
                            color = Color(0xFF0F172A),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic
                        )
                        Text(
                            text = "Year",
                            color = Color(0xFF334155),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            }
        }

        // Year, Code & Search Filter Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(4) { idx ->
                    val yr = idx + 1
                    FilterChip(
                        selected = selectedYear == yr,
                        onClick = { selectedYear = yr },
                        label = { Text(ordinalYearLabel(yr)) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedYear == 0,
                        onClick = { selectedYear = 0 },
                        label = { Text("All Years") }
                    )
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("বিষয়, বিষয় কোড (যেমন 211901 বা ২১১৯০১) খুঁজুন...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Cancel, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dept_pdf_search_input")
            )
            if (availableCodes.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCode == "All",
                            onClick = { selectedCode = "All" },
                            label = { Text("সব কোড (${availableCodes.size})") }
                        )
                    }
                    items(availableCodes) { code ->
                        FilterChip(
                            selected = selectedCode == code,
                            onClick = { selectedCode = if (selectedCode == code) "All" else code },
                            label = { Text("$code (${toBanglaDigits(code)})") }
                        )
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == "All",
                        onClick = { selectedCategory = "All" },
                        label = { Text("All (${deptPdfs.size})") }
                    )
                }
                items(AcademicSeedCatalog.pdfCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            val unsavedBooks = remember(deptPdfs, offlineRefreshTick, downloadStates) {
                deptPdfs.filter { !isDownloadedCheck(it) }
            }
            if (unsavedBooks.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        unsavedBooks.forEach { onDownloadPdf(it) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("download_all_year_pdfs_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "সব ${toBanglaDigits(unsavedBooks.size.toString())}টি বইয়ের PDF অফলাইনে সেভ করুন",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2-Column Geometric Book Cover Grid (NU Library style)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (deptPdfs.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    EmptyStateView(
                        icon = Icons.Default.PictureAsPdf,
                        title = "এই ফিল্টারে কোনো বই পাওয়া যায়নি",
                        message = "অন্য বর্ষ বা 'All Years' নির্বাচন করে দেখুন।"
                    )
                }
            } else {
                gridItems(deptPdfs, key = { it.id }) { pdf ->
                    val dlState = downloadStates[pdf.id]
                    val isOffline = remember(pdf.id, offlineRefreshTick, dlState) { isDownloadedCheck(pdf) }
                    val englishSubtitle = remember(pdf.titleEn, pdf.description) {
                        pdf.titleEn.ifBlank { pdf.description.substringBefore("•").trim() }
                    }
                    val chapterCount = remember(pdf.id, pdf.courseCode, pdf.chapterCount) {
                        NuFullBookContentBuilder.getChapterCount(pdf)
                    }
                    val isStarterBook = pdf.id.startsWith("book_") || pdf.id.startsWith("pdf_")
                    val hasRealRemotePdf = pdf.pdfUrl.isNotBlank() || pdf.storagePath.isNotBlank()
                    val openPrimaryAction = {
                        if (!isStarterBook && hasRealRemotePdf) onOpenPdfReader(pdf.id)
                        else onOpenFullBook(pdf.id)
                    }

                    Card(
                        onClick = openPrimaryAction,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nu_book_card_${pdf.id}")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                                NuSubjectBookCover(
                                    titleBn = pdf.subjectName.ifBlank { pdf.title },
                                    accentColor = accentColor,
                                    coverImageUrl = pdf.coverImageUrl
                                )
                            }

                            // Soft gray footer matching Reference NU Library Card
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF3F4F6))
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                if (pdf.courseCode.isNotBlank()) {
                                    Text(
                                        text = "বিষয় কোডঃ ${toBanglaDigits(pdf.courseCode)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF475569),
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                                Text(
                                    text = pdf.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (englishSubtitle.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = englishSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B),
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = buildString {
                                        append("মোট অধ্যায় সংখ্যা ${toBanglaDigits(chapterCount.toString())}")
                                        if (pdf.fileSizeBytes > 0L) {
                                            val mb = String.format("%.1f MB", pdf.fileSizeBytes / (1024.0 * 1024.0))
                                            append(" • $mb")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0369A1),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("nu_book_chapter_count_${pdf.id}")
                                )

                                if (dlState is PdfDownloadState.Downloading) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { dlState.progressPercent / 100f },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${dlState.progressPercent}%", fontSize = 11.sp)
                                        IconButton(onClick = { onCancelDownload(pdf.id) }) {
                                            Icon(Icons.Default.Cancel, contentDescription = "Cancel", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = openPrimaryAction,
                                        shape = RoundedCornerShape(9.dp),
                                        color = Color(0xFF0284C7),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (!isStarterBook && hasRealRemotePdf) "বই পড়ুন" else "অধ্যায় ও বই",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = { onOpenPdfReader(pdf.id) },
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (isOffline) Color(0xFF059669) else Color(0xFFE0F2FE),
                                        modifier = Modifier.testTag("nu_book_pdf_btn_${pdf.id}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 7.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isOffline) Icons.Default.CheckCircle else Icons.Default.PictureAsPdf,
                                                contentDescription = if (isOffline) "Read Offline PDF" else "Open Full Book PDF",
                                                tint = if (isOffline) Color.White else Color(0xFF0369A1),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "PDF",
                                                color = if (isOffline) Color.White else Color(0xFF0369A1),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    if (!isOffline) {
                                        IconButton(
                                            onClick = { onDownloadPdf(pdf) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Download,
                                                contentDescription = "Save Offline PDF",
                                                tint = Color(0xFF0369A1),
                                                modifier = Modifier.size(18.dp)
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
    }
}

@Composable
fun PdfReaderScreen(
    pdf: PdfResource?,
    isBookmarked: Boolean,
    ensureLocalPdf: suspend (PdfResource) -> Result<File>,
    getInitialPage: suspend (String) -> Int,
    onSavePageProgress: (String, Int) -> Unit,
    onRecordRecentPdf: (String) -> Unit,
    onTogglePageBookmark: (PdfResource, Int) -> Unit,
    onBackClick: () -> Unit,
    downloadState: PdfDownloadState? = null,
    isOfflineCached: Boolean = false,
    onAskAiAboutPage: (PdfResource, Int, Bitmap?) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    var localFile by remember { mutableStateOf<File?>(null) }
    var pageCount by remember { mutableIntStateOf(0) }
    var currentPage by remember { mutableIntStateOf(0) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var zoomScale by remember { mutableFloatStateOf(1.4f) }
    var gestureScale by remember { mutableFloatStateOf(1f) }
    var isFullScreen by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchInDoc by remember { mutableStateOf("") }
    var retryTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(pdf?.id, retryTick) {
        if (pdf == null) {
            errorMsg = "PDF পাওয়া যায়নি।"
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        errorMsg = null
        onRecordRecentPdf(pdf.id)
        val result = ensureLocalPdf(pdf)
        result.onSuccess { file ->
            localFile = file
            val total = PdfUtils.getPdfPageCount(file)
            pageCount = total
            val saved = getInitialPage(pdf.id).coerceIn(0, (total - 1).coerceAtLeast(0))
            currentPage = saved
        }.onFailure { err ->
            errorMsg = err.localizedMessage ?: "PDF ফাইল লোড করা যায়নি।"
            isLoading = false
        }
    }

    LaunchedEffect(localFile, currentPage, zoomScale) {
        val file = localFile ?: return@LaunchedEffect
        isLoading = true
        val bmp = PdfUtils.renderPdfPage(file, currentPage, zoomScale)
        renderedBitmap = bmp
        isLoading = false
        if (pdf != null) {
            onSavePageProgress(pdf.id, currentPage)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (!isFullScreen) {
            HonoursTopBar(
                title = pdf?.title ?: "PDF Reader",
                subtitle = buildString {
                    if (pageCount > 0) append("Page ${currentPage + 1} of $pageCount")
                    if (isOfflineCached || localFile != null) {
                        if (isNotEmpty()) append(" • ")
                        append("অফলাইন সেভ ✓")
                    }
                }.ifBlank { null },
                onBackClick = onBackClick,
                actions = {
                    if (pdf != null) {
                        IconButton(onClick = { showSearchBar = !showSearchBar }) {
                            Icon(Icons.Default.Search, contentDescription = "Search document details")
                        }
                        IconButton(onClick = { onTogglePageBookmark(pdf, currentPage + 1) }) {
                            Icon(
                                if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark page"
                            )
                        }
                        IconButton(onClick = {
                            localFile?.let { file ->
                                runCatching {
                                    val uri = PdfUtils.getShareUri(context, file)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share PDF"))
                                }.onFailure {
                                    Toast.makeText(context, "PDF শেয়ার করার অ্যাপ পাওয়া যায়নি।", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share PDF")
                        }
                        IconButton(onClick = { isFullScreen = true }) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Enter fullscreen")
                        }
                    }
                }
            )
        }

        if (showSearchBar && !isFullScreen && pdf != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchInDoc,
                    onValueChange = { searchInDoc = it },
                    placeholder = { Text("পৃষ্ঠা নম্বর লিখুন বা শিরোনাম খুঁজুন...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    val pageNum = searchInDoc.trim().toIntOrNull()
                    if (pageNum != null && pageNum in 1..pageCount) {
                        currentPage = pageNum - 1
                    } else {
                        val match = listOf(pdf.title, pdf.titleEn, pdf.subjectName, pdf.courseCode, pdf.description, pdf.category)
                            .any { it.contains(searchInDoc, ignoreCase = true) }
                        Toast.makeText(
                            context,
                            if (match) "বইয়ের তথ্য/সূচিতে পাওয়া গেছে" else "কোনো মিল নেই (১ থেকে $pageCount পৃষ্ঠা নম্বর দিন)",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }) { Text("Go") }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF1E293B))
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        gestureScale = (gestureScale * zoom).coerceIn(1f, 3f)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            val currentError = errorMsg
            val currentBitmap = renderedBitmap
            when {
                currentError != null -> {
                    ErrorStateCard(
                        message = currentError,
                        onRetry = { retryTick++ },
                        modifier = Modifier.padding(16.dp)
                    )
                }
                isLoading && currentBitmap == null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(color = Color.White)
                        if (downloadState is PdfDownloadState.Downloading) {
                            LinearProgressIndicator(
                                progress = { (downloadState.progressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.width(200.dp)
                            )
                            Text(
                                text = "PDF ডাউনলোড হচ্ছে: ${downloadState.progressPercent}%",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                        } else {
                            Text(
                                text = "PDF প্রস্তুত হচ্ছে...",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
                currentBitmap != null -> {
                    Image(
                        bitmap = currentBitmap.asImageBitmap(),
                        contentDescription = "PDF Page ${currentPage + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = gestureScale,
                                scaleY = gestureScale
                            )
                            .padding(8.dp)
                    )
                }
            }

            if (isFullScreen) {
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    IconButton(onClick = { isFullScreen = false }) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = "Exit fullscreen", tint = Color.White)
                    }
                }
            }
        }

        if (!isFullScreen) {
            Surface(tonalElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (currentPage > 0) currentPage-- },
                            enabled = currentPage > 0
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous page")
                        }
                        Text(
                            text = if (pageCount > 0) "${currentPage + 1}/$pageCount" else "0/0",
                            style = MaterialTheme.typography.labelMedium
                        )
                        IconButton(
                            onClick = { if (currentPage < pageCount - 1) currentPage++ },
                            enabled = currentPage < pageCount - 1
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next page")
                        }
                    }

                    if (pdf != null) {
                        OutlinedButton(
                            onClick = { onAskAiAboutPage(pdf, currentPage + 1, renderedBitmap) },
                            enabled = renderedBitmap != null,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("pdf_ask_ai_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI দিয়ে বুঝুন", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            zoomScale = (zoomScale - 0.3f).coerceAtLeast(1.0f)
                            gestureScale = 1f
                        }) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out")
                        }
                        IconButton(onClick = {
                            zoomScale = (zoomScale + 0.3f).coerceAtMost(2.8f)
                            gestureScale = 1f
                        }) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DownloadManagerScreen(
    pdfs: List<PdfResource>,
    downloadStates: Map<String, PdfDownloadState>,
    isDownloadedCheck: (PdfResource) -> Boolean,
    offlineRefreshTick: Int,
    onBackClick: () -> Unit,
    onOpenPdf: (String) -> Unit,
    onRetryDownload: (PdfResource) -> Unit,
    onCancelDownload: (String) -> Unit,
    onDeleteOfflinePdf: (PdfResource) -> Unit
) {
    val context = LocalContext.current
    val offlinePdfs = remember(pdfs, offlineRefreshTick, downloadStates) {
        pdfs.filter { isDownloadedCheck(it) }
    }
    val activeOrFailed = remember(pdfs, downloadStates) {
        pdfs.filter {
            val st = downloadStates[it.id]
            st is PdfDownloadState.Downloading || st is PdfDownloadState.Failed
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        HonoursTopBar(
            title = "Download Manager",
            subtitle = "${offlinePdfs.size} Offline PDFs Available",
            onBackClick = onBackClick
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeOrFailed.isNotEmpty()) {
                item {
                    Text("Active & Failed Downloads", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(activeOrFailed, key = { "dl_${it.id}" }) { pdf ->
                    val state = downloadStates[pdf.id]
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(pdf.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            if (state is PdfDownloadState.Downloading) {
                                LinearProgressIndicator(progress = { state.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${state.progressPercent}%", style = MaterialTheme.typography.labelSmall)
                                    IconButton(onClick = { onCancelDownload(pdf.id) }) {
                                        Icon(Icons.Default.Cancel, contentDescription = "Cancel")
                                    }
                                }
                            } else if (state is PdfDownloadState.Failed) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onRetryDownload(pdf) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Retry download")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Offline Saved PDFs (${offlinePdfs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }

            if (offlinePdfs.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Default.FolderOpen,
                        title = "No offline PDFs saved yet",
                        message = "Open any PDF from the Library and tap 'Save Offline' to read without internet."
                    )
                }
            } else {
                items(offlinePdfs, key = { "off_${it.id}" }) { pdf ->
                    val fileSizeKb = remember(pdf.id, offlineRefreshTick) {
                        PdfUtils.getOfflinePdfFile(context, pdf.id, pdf.localFileName).length() / 1024L
                    }
                    Card(
                        onClick = { onOpenPdf(pdf.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pdf.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("${pdf.departmentName} • ${fileSizeKb} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteOfflinePdf(pdf) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete offline copy")
                            }
                        }
                    }
                }
            }
        }
    }
}
