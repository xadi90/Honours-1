package com.example.ui.screens.superhub

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.HundredFeaturesCatalog
import com.example.data.catalog.SuperToolCategory
import com.example.data.catalog.SuperToolSpec
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HonoursTopBar
import com.example.ui.theme.Gold500
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.viewmodel.SuperAppViewModel

@Composable
fun HundredFeaturesHubScreen(
    viewModel: SuperAppViewModel,
    initialCategoryKey: String = "all",
    initialToolId: String = "",
    onOpenDailyToolsTab: (Int) -> Unit,
    onOpenJobCircularsHub: () -> Unit,
    onBackClick: () -> Unit
) {
    val favoriteIds by viewModel.favoriteSuperToolIds.collectAsStateWithLifecycle()
    val recentIds by viewModel.recentSuperToolIds.collectAsStateWithLifecycle()

    var selectedCategoryKey by remember(initialCategoryKey) { mutableStateOf(initialCategoryKey.ifBlank { "all" }) }
    var searchQuery by remember { mutableStateOf("") }
    var activeTool by remember(initialToolId) {
        mutableStateOf(
            if (initialToolId.isNotBlank()) HundredFeaturesCatalog.allTools.firstOrNull { it.id == initialToolId }
            else null
        )
    }

    val openTool: (SuperToolSpec) -> Unit = { spec ->
        viewModel.recordRecentSuperTool(spec.id)
        when (spec.id) {
            "class_attendance" -> onOpenDailyToolsTab(2)
            "pomodoro_timer" -> onOpenDailyToolsTab(1)
            "expense_ledger" -> onOpenDailyToolsTab(4)
            "live_currency", "prayer_times_bd", "district_weather" -> onOpenDailyToolsTab(0)
            "official_letters", "smart_notepad", "bcs_vocab" -> onOpenDailyToolsTab(5)
            "govt_job_age", "cv_biodata" -> onOpenJobCircularsHub()
            else -> activeTool = spec
        }
    }

    val openedTool = activeTool
    if (openedTool != null) {
        BackHandler { activeTool = null }
        ToolWorkspaceView(
            tool = openedTool,
            isFavorite = favoriteIds.contains(openedTool.id),
            onToggleFavorite = { viewModel.toggleFavoriteSuperTool(openedTool.id) },
            onBackClick = { activeTool = null }
        )
        return
    }

    val q = searchQuery.trim().lowercase()
    val filteredTools = remember(selectedCategoryKey, q, favoriteIds) {
        HundredFeaturesCatalog.allTools.filter { tool ->
            val catMatch = when (selectedCategoryKey) {
                "all" -> true
                "favorites" -> favoriteIds.contains(tool.id)
                else -> tool.category.key == selectedCategoryKey
            }
            val queryMatch = q.isBlank() ||
                tool.titleBn.lowercase().contains(q) ||
                tool.subtitleBn.lowercase().contains(q) ||
                tool.keywords.lowercase().contains(q) ||
                "#${tool.number}".contains(q)
            catMatch && queryMatch
        }
    }

    val recentTools = remember(recentIds) {
        recentIds.mapNotNull { id -> HundredFeaturesCatalog.allTools.firstOrNull { it.id == id } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "১০০+ সুপার-টুলস হাব",
            subtitle = "সব কাজের সমাধান এক অ্যাপে • সম্পূর্ণ অফলাইন ও ফাস্ট",
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("super_hub_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Navy900),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Navy900, Navy800)))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = Gold500.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Gold500)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "১০০টি স্মার্ট ডেইলি ও একাডেমিক টুল",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "পড়াশোনা • মেস হিসাব • জমি মাপ • ব্যাংক/বিকাশ • স্বাস্থ্য • বাংলা ও ICT",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("খুঁজুন: জমি, CGPA, বিকাশ, যাকাত, তসবীহ, BMI...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("super_hub_search_input")
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("super_hub_category_row")
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryKey == "all",
                            onClick = { selectedCategoryKey = "all" },
                            label = { Text("সব (১০০)") },
                            modifier = Modifier.testTag("super_hub_cat_all")
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedCategoryKey == "favorites",
                            onClick = { selectedCategoryKey = "favorites" },
                            label = { Text("প্রিয় (${favoriteIds.size})") },
                            modifier = Modifier.testTag("super_hub_cat_favorites")
                        )
                    }
                    items(SuperToolCategory.entries) { cat ->
                        val count = HundredFeaturesCatalog.allTools.count { it.category == cat }
                        FilterChip(
                            selected = selectedCategoryKey == cat.key,
                            onClick = { selectedCategoryKey = cat.key },
                            label = { Text("${cat.shortTitleBn} ($count)") },
                            modifier = Modifier.testTag("super_hub_cat_${cat.key}")
                        )
                    }
                }
            }

            if (recentTools.isNotEmpty() && q.isBlank() && selectedCategoryKey == "all") {
                item {
                    Text(
                        text = "সাম্প্রতিক ব্যবহৃত টুলস",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentTools, key = { "rec_${it.id}" }) { tool ->
                            FilterChip(
                                selected = false,
                                onClick = { openTool(tool) },
                                label = { Text("#${tool.number} ${tool.titleBn}", maxLines = 1) }
                            )
                        }
                    }
                }
            }

            if (filteredTools.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Default.Apps,
                        title = "কোনো টুল পাওয়া যায়নি",
                        message = "অন্য কোনো কী-ওয়ার্ড লিখে খুঁজুন অথবা 'সব (১০০)' সিলেক্ট করুন।"
                    )
                }
            } else {
                items(filteredTools.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { spec ->
                            SuperToolGridCard(
                                spec = spec,
                                isFavorite = favoriteIds.contains(spec.id),
                                onClick = { openTool(spec) },
                                onToggleFavorite = { viewModel.toggleFavoriteSuperTool(spec.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuperToolGridCard(
    spec: SuperToolSpec,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(spec.category.accentHex)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.testTag("super_hub_tool_${spec.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = categoryIcon(spec.category),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "#${spec.number}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("super_hub_fav_${spec.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isFavorite) "প্রিয় থেকে সরান" else "প্রিয়তে রাখুন",
                        tint = if (isFavorite) Gold500 else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = spec.titleBn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.subtitleBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ToolWorkspaceView(
    tool: SuperToolSpec,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "#${tool.number} ${tool.titleBn}",
            subtitle = tool.category.titleBn,
            onBackClick = onBackClick,
            actions = {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "প্রিয়"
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
                text = tool.subtitleBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when (tool.category) {
                SuperToolCategory.ACADEMIC -> AcademicToolWorkspace(tool.id)
                SuperToolCategory.MATH_DAILY -> MathDailyToolWorkspace(tool.id)
                SuperToolCategory.FINANCE_BD -> FinanceBdToolWorkspace(tool.id)
                SuperToolCategory.LAND_UNITS -> LandAndUnitToolWorkspace(tool.id)
                SuperToolCategory.HEALTH_FIT -> HealthToolWorkspace(tool.id)
                SuperToolCategory.CAREER_TEXT -> CareerAndTextToolWorkspace(tool.id)
                SuperToolCategory.ISLAMIC_LIFE -> IslamicToolWorkspace(tool.id)
                SuperToolCategory.TECH_ICT -> TechIctToolWorkspace(tool.id)
            }
        }
    }
}

private fun categoryIcon(cat: SuperToolCategory): ImageVector = when (cat) {
    SuperToolCategory.ACADEMIC -> Icons.Default.School
    SuperToolCategory.MATH_DAILY -> Icons.Default.Calculate
    SuperToolCategory.FINANCE_BD -> Icons.Default.AccountBalanceWallet
    SuperToolCategory.LAND_UNITS -> Icons.Default.Landscape
    SuperToolCategory.HEALTH_FIT -> Icons.Default.Favorite
    SuperToolCategory.CAREER_TEXT -> Icons.Default.Work
    SuperToolCategory.ISLAMIC_LIFE -> Icons.Default.Mosque
    SuperToolCategory.TECH_ICT -> Icons.Default.Code
}
