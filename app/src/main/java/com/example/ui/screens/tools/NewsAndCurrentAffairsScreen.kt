package com.example.ui.screens.tools

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.model.BcsDailyGkItem
import com.example.data.model.NewsArticleItem
import com.example.data.model.NewsCategoryFilter
import com.example.data.model.OnThisDayEventItem
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.SecureInAppWebBrowser
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Navy900
import com.example.ui.viewmodel.SuperAppViewModel

@Composable
fun NewsAndCurrentAffairsScreen(
    viewModel: SuperAppViewModel,
    onBackClick: () -> Unit,
    onAskAi: (String) -> Unit
) {
    val context = LocalContext.current
    val newsState by viewModel.liveNews.collectAsStateWithLifecycle()
    val onThisDayState by viewModel.onThisDay.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf(NewsCategoryFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var activeBrowserTitle by remember { mutableStateOf("") }
    var activeBrowserUrl by remember { mutableStateOf("") }
    val selectedGkAnswers = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(Unit) {
        if (newsState is UiState.Loading) {
            viewModel.refreshNewsAndGk()
        }
    }

    val openArticle: (String, String) -> Unit = { title, rawUrl ->
        val safe = AppSecurityGuard.sanitizeHttpsUrl(rawUrl)
        if (safe == null) {
            Toast.makeText(context, "অবৈধ বা অনিরাপদ লিংক।", Toast.LENGTH_SHORT).show()
        } else {
            activeBrowserTitle = title
            activeBrowserUrl = safe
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "দৈনিক সংবাদ ও কারেন্ট অ্যাফেয়ার্স",
            subtitle = "তাজা খবর • আজকের ইতিহাস • BCS GK কুইজ",
            onBackClick = onBackClick,
            actions = {
                IconButton(
                    onClick = { viewModel.refreshNewsAndGk() },
                    modifier = Modifier.testTag("news_refresh_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "রিফ্রেশ")
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("তাজা সংবাদ", maxLines = 1) },
                modifier = Modifier.testTag("news_tab_0")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("আজকের ইতিহাস", maxLines = 1) },
                modifier = Modifier.testTag("news_tab_1")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("GK কুইজ", maxLines = 1) },
                modifier = Modifier.testTag("news_tab_2")
            )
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
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Navy900),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.horizontalGradient(listOf(Navy900, Color(0xFF1E3A8A))))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "বাংলাদেশ ও বিশ্ব সংবাদ (লাইভ)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "BBC বাংলা, জাগোনিউজ ২৪, রাইজিংবিডি ও দ্য ডেইলি স্টারের সর্বশেষ শিক্ষা, জাতীয় ও আন্তর্জাতিক খবর।",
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
                            placeholder = { Text("শিরোনাম বা বিষয় লিখে খুঁজুন...") },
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
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NewsCategoryFilter.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.labelBn) }
                                )
                            }
                        }
                    }

                    when (val state = newsState) {
                        is UiState.Idle, is UiState.Loading -> {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text("সর্বশেষ সংবাদ লোড হচ্ছে...")
                                }
                            }
                        }
                        is UiState.Error -> {
                            item {
                                EmptyStateView(
                                    icon = Icons.Default.Newspaper,
                                    title = "সংবাদ লোড করা যায়নি",
                                    message = state.message,
                                    actionLabel = "পুনরায় চেষ্টা করুন",
                                    onActionClick = { viewModel.refreshNewsAndGk() }
                                )
                            }
                        }
                        is UiState.Success -> {
                            val filtered = state.data.filter { article ->
                                val catOk = selectedCategory == NewsCategoryFilter.ALL || article.category == selectedCategory
                                val q = searchQuery.trim()
                                val qOk = q.isBlank() ||
                                    article.title.contains(q, ignoreCase = true) ||
                                    article.summary.contains(q, ignoreCase = true) ||
                                    article.sourceName.contains(q, ignoreCase = true)
                                catOk && qOk
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        icon = Icons.Default.Search,
                                        title = "কোনো সংবাদ পাওয়া যায়নি",
                                        message = "অন্য ক্যাটাগরি নির্বাচন করে চেষ্টা করুন।"
                                    )
                                }
                            } else {
                                items(filtered, key = { it.id }) { article ->
                                    NewsArticleCard(
                                        article = article,
                                        onRead = { openArticle(article.title, article.url) },
                                        onAskAiExplain = {
                                            onAskAi("এই সংবাদটির মূল বিষয় এবং এর সাধারণ জ্ঞান / বিসিএস গুরুত্ব বাংলায় সংক্ষেপে ব্যাখ্যা করো: \"${article.title}\"")
                                        },
                                        onShare = {
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "${article.title}\n${article.url}")
                                            }
                                            runCatching {
                                                context.startActivity(Intent.createChooser(share, "সংবাদ শেয়ার করুন"))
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
                            text = "আজকের দিনে বিশ্ব ইতিহাস (On This Day)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "বিসিএস ও ভর্তি পরীক্ষার আন্তর্জাতিক সাধারণ জ্ঞানের জন্য প্রতিদিনকার ঐতিহাসিক ঘটনা।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    when (val state = onThisDayState) {
                        is UiState.Idle, is UiState.Loading -> {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text("আজকের ইতিহাস লোড হচ্ছে...")
                                }
                            }
                        }
                        is UiState.Error -> {
                            item {
                                EmptyStateView(
                                    icon = Icons.Default.HistoryEdu,
                                    title = "ইতিহাস তথ্য পাওয়া যায়নি",
                                    message = state.message,
                                    actionLabel = "রিফ্রেশ করুন",
                                    onActionClick = { viewModel.refreshNewsAndGk() }
                                )
                            }
                        }
                        is UiState.Success -> {
                            items(state.data, key = { "${it.year}_${it.text.hashCode()}" }) { ev ->
                                OnThisDayCard(
                                    event = ev,
                                    onOpenWiki = {
                                        if (ev.articleUrl.isNotBlank()) {
                                            openArticle(ev.pageTitle.ifBlank { "Wikipedia" }, ev.articleUrl)
                                        }
                                    },
                                    onExplainBn = {
                                        onAskAi("এই ঐতিহাসিক ঘটনাটি সহজ বাংলায় বিস্তারিত ব্যাখ্যা করো (${ev.year}): ${ev.text}")
                                    }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        val correctCount = SuperAppCatalog.dailyGkFlashcards.count { q ->
                            selectedGkAnswers[q.id] == q.correctIndex
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "দৈনিক সাধারণ জ্ঞান ও BCS অনুশীলন",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "স্কোর: $correctCount/${SuperAppCatalog.dailyGkFlashcards.size}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    items(SuperAppCatalog.dailyGkFlashcards, key = { it.id }) { gk ->
                        GkFlashcardItemCard(
                            item = gk,
                            selectedOption = selectedGkAnswers[gk.id],
                            onSelectOption = { idx -> selectedGkAnswers[gk.id] = idx }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticleItem,
    onRead: () -> Unit,
    onAskAiExplain: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        onClick = onRead,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (article.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 92.dp, height = 74.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = article.sourceName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${article.category.labelBn} • ${article.publishedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (article.summary.isNotBlank()) {
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onRead, modifier = Modifier.weight(1f)) {
                    Text("পড়ুন", maxLines = 1)
                }
                OutlinedButton(onClick = onAskAiExplain) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI ব্যাখ্যা", maxLines = 1)
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = "শেয়ার")
                }
            }
        }
    }
}

@Composable
private fun OnThisDayCard(
    event: OnThisDayEventItem,
    onOpenWiki: () -> Unit,
    onExplainBn: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "সাল ${event.year}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(text = event.text, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onExplainBn, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("বাংলায় ব্যাখ্যা (AI)")
                }
                if (event.articleUrl.isNotBlank()) {
                    OutlinedButton(onClick = onOpenWiki) {
                        Text("Wikipedia")
                    }
                }
            }
        }
    }
}

@Composable
private fun GkFlashcardItemCard(
    item: BcsDailyGkItem,
    selectedOption: Int?,
    onSelectOption: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gk_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = item.categoryBn,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = item.questionBn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            item.options.forEachIndexed { idx, opt ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == item.correctIndex
                val bg = when {
                    selectedOption == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    isCorrect -> Emerald600.copy(alpha = 0.16f)
                    isSelected -> CrimsonError.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                }
                val border = when {
                    selectedOption != null && isCorrect -> BorderStroke(1.dp, Emerald600)
                    selectedOption != null && isSelected -> BorderStroke(1.dp, CrimsonError)
                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
                Surface(
                    onClick = { onSelectOption(idx) },
                    color = bg,
                    border = border,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = opt, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        if (selectedOption != null && isCorrect) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "সঠিক উত্তর", tint = Emerald600, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            if (selectedOption != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ব্যাখ্যা: ${item.explanationBn}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
