package com.example.ui.screens.career

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.AppSecurityGuard
import com.example.data.catalog.SuperAppCatalog
import com.example.data.model.JobCategoryFilter
import com.example.data.model.JobCircularItem
import com.example.data.model.JobPortalInfo
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.SecureInAppWebBrowser
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500
import com.example.ui.theme.Navy900
import com.example.ui.viewmodel.SuperAppViewModel

@Composable
fun JobCircularsScreen(
    viewModel: SuperAppViewModel,
    studentName: String,
    studentDepartment: String,
    onBackClick: () -> Unit,
    onAskAiPrep: (String) -> Unit
) {
    val context = LocalContext.current
    val liveJobsState by viewModel.liveJobs.collectAsStateWithLifecycle()
    val savedJobs by viewModel.savedJobs.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf(JobCategoryFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var activeBrowserTitle by remember { mutableStateOf("") }
    var activeBrowserUrl by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (liveJobsState is UiState.Loading) {
            viewModel.refreshJobCirculars()
        }
    }

    val openInApp: (String, String) -> Unit = { title, rawUrl ->
        val safe = AppSecurityGuard.sanitizeHttpsUrl(rawUrl)
        if (safe == null) {
            Toast.makeText(context, "শুধুমাত্র নিরাপদ HTTPS লিংক খোলা যায়।", Toast.LENGTH_SHORT).show()
        } else {
            activeBrowserTitle = title
            activeBrowserUrl = safe
        }
    }

    val openExternal: (String) -> Unit = { rawUrl ->
        val safe = AppSecurityGuard.sanitizeHttpsUrl(rawUrl)
        if (safe == null) {
            Toast.makeText(context, "অবৈধ বা অনিরাপদ লিংক।", Toast.LENGTH_SHORT).show()
        } else {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
            }.onFailure {
                Toast.makeText(context, "ব্রাউজার চালু করা যায়নি।", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (activeBrowserUrl.isNotBlank()) {
        SecureInAppWebBrowser(
            pageTitle = activeBrowserTitle,
            initialUrl = activeBrowserUrl,
            onClose = {
                activeBrowserTitle = ""
                activeBrowserUrl = ""
            }
        )
        return
    }

    val tabs = listOf(
        "লাইভ সার্কুলার",
        "সরকারি পোর্টাল",
        "বয়স ও সিলেবাস",
        "CV নির্মাতা",
        "সেভড (${savedJobs.size})"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "চাকুরীর সার্কুলার ও ক্যারিয়ার",
            subtitle = "লাইভ সার্কুলার • সরকারি পোর্টাল • বয়স • CV",
            onBackClick = onBackClick,
            actions = {
                IconButton(
                    onClick = { viewModel.refreshJobCirculars() },
                    modifier = Modifier.testTag("jobs_refresh_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "সার্কুলার রিফ্রেশ")
                }
            }
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("jobs_tab_$index")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Navy900),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.horizontalGradient(listOf(Navy900, Color(0xFF065F46))))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "বাংলাদেশ চাকুরি ও নিয়োগ বুলেটিন",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "বিসিএস, ব্যাংক, প্রাইমারি, NTRCA, সরকারি ও বেসরকারি চলমান সব নিয়োগ বিজ্ঞপ্তি সরাসরি পড়ুন এবং সেভ করে রাখুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("চাকুরির পদ, ব্যাংক, বিসিএস বা প্রতিষ্ঠান খুঁজুন...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "মুছুন")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("jobs_search_input")
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(JobCategoryFilter.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.labelBn) },
                                    modifier = Modifier.testTag("job_cat_${cat.name.lowercase()}")
                                )
                            }
                        }
                    }

                    when (val state = liveJobsState) {
                        is UiState.Idle, is UiState.Loading -> {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(
                                        text = "লাইভ চাকুরির সার্কুলার লোড হচ্ছে...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        is UiState.Error -> {
                            item {
                                EmptyStateView(
                                    icon = Icons.Default.Work,
                                    title = "লাইভ সার্কুলার পাওয়া যায়নি",
                                    message = state.message,
                                    actionLabel = "আবার চেষ্টা করুন",
                                    onActionClick = { viewModel.refreshJobCirculars() }
                                )
                            }
                            item {
                                OutlinedButton(
                                    onClick = { selectedTab = 1 },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("অফিশিয়াল সরকারি চাকুরি পোর্টালগুলো দেখুন")
                                }
                            }
                        }

                        is UiState.Success -> {
                            val filtered = state.data.filter { item ->
                                val catOk = selectedCategory == JobCategoryFilter.ALL || item.category == selectedCategory
                                val q = searchQuery.trim()
                                val qOk = q.isBlank() ||
                                    item.title.contains(q, ignoreCase = true) ||
                                    item.summary.contains(q, ignoreCase = true) ||
                                    item.sourceName.contains(q, ignoreCase = true)
                                catOk && qOk
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        icon = Icons.Default.Search,
                                        title = "কোনো সার্কুলার মেলেনি",
                                        message = "ফিল্টার পরিবর্তন করে অথবা 'সরকারি পোর্টাল' ট্যাবে গিয়ে মূল সাইটগুলো দেখুন।"
                                    )
                                }
                            } else {
                                items(filtered, key = { it.id }) { job ->
                                    val isSaved = savedJobs.any { it.id == job.id || it.url == job.url }
                                    JobCircularCard(
                                        item = job,
                                        isSaved = isSaved,
                                        onReadInApp = { openInApp(job.title, job.url) },
                                        onToggleSave = { viewModel.toggleSaveJob(job) },
                                        onShare = {
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "${job.title}\n${job.url}")
                                            }
                                            runCatching {
                                                context.startActivity(Intent.createChooser(share, "সার্কুলার শেয়ার করুন"))
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Text(
                            text = "যাচাইকৃত সরকারি ও বেসরকারি চাকুরি পোর্টাল",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "সরাসরি ট্যাপ করলে অ্যাপের নিরাপদ HTTPS ব্রাউজারে আবেদন ও বিজ্ঞপ্তি পোর্টাল খুলবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(SuperAppCatalog.officialJobPortals, key = { it.id }) { portal ->
                        OfficialJobPortalCard(
                            portal = portal,
                            onOpenInApp = { openInApp(portal.titleBn, portal.url) },
                            onOpenExternal = { openExternal(portal.url) }
                        )
                    }
                }

                2 -> {
                    item {
                        JobAgeAndGuideTabContent(onAskAiPrep = onAskAiPrep)
                    }
                }

                3 -> {
                    item {
                        SmartCvBuilderTabContent(
                            initialName = studentName,
                            initialDepartment = studentDepartment
                        )
                    }
                }

                4 -> {
                    if (savedJobs.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Default.BookmarkBorder,
                                title = "কোনো সার্কুলার সেভ করা নেই",
                                message = "পছন্দের নিয়োগ বিজ্ঞপ্তির বুকমার্ক আইকনে ট্যাপ করলে তা এখানে অফলাইনে সংরক্ষিত থাকবে।",
                                actionLabel = "সার্কুলার দেখুন",
                                onActionClick = { selectedTab = 0 }
                            )
                        }
                    } else {
                        items(savedJobs, key = { it.id }) { job ->
                            JobCircularCard(
                                item = job,
                                isSaved = true,
                                onReadInApp = { openInApp(job.title, job.url) },
                                onToggleSave = { viewModel.toggleSaveJob(job) },
                                onShare = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${job.title}\n${job.url}")
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(share, "সার্কুলার শেয়ার করুন"))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JobCircularCard(
    item: JobCircularItem,
    isSaved: Boolean,
    onReadInApp: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        onClick = onReadInApp,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("job_circular_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (item.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 88.dp, height = 74.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Emerald600.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = item.category.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald600,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${item.sourceName} • ${item.publishedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (item.summary.isNotBlank()) {
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onReadInApp, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                    Text("বিস্তারিত পড়ুন")
                }
                Row {
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isSaved) "সেভ সরান" else "সেভ করুন",
                            tint = if (isSaved) Gold500 else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "শেয়ার করুন")
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialJobPortalCard(
    portal: JobPortalInfo,
    onOpenInApp: () -> Unit,
    onOpenExternal: () -> Unit
) {
    Card(
        onClick = onOpenInApp,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("job_portal_${portal.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = if (portal.isGovtOfficial) Navy900.copy(alpha = 0.12f) else Gold500.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Public,
                            contentDescription = null,
                            tint = if (portal.isGovtOfficial) MaterialTheme.colorScheme.primary else Gold500
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = portal.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = portal.organization,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = portal.titleBn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = portal.descriptionBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenInApp, modifier = Modifier.weight(1f)) {
                    Text("অ্যাপে খুলুন")
                }
                OutlinedButton(onClick = onOpenExternal) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ব্রাউজার")
                }
            }
        }
    }
}
