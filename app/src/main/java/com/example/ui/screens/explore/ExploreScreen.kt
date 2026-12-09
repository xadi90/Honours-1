package com.example.ui.screens.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.FeatureExecutionType
import com.example.data.catalog.SuperBrainCategory
import com.example.data.catalog.UniversalFeatureSpec
import com.example.data.catalog.UniversalSuperBrainCatalog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftGlassBackdrop

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    favoriteIds: Set<String>,
    recentIds: List<String>,
    onFeatureClick: (UniversalFeatureSpec) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenSuperHub: () -> Unit,
    onOpenFootballCenter: () -> Unit,
    onOpenJobCirculars: () -> Unit,
    onOpenNewsAndGk: () -> Unit,
    initialCategoryKey: String = "all",
    onOpenSmsPlatform: () -> Unit = {}
) {
    var selectedCategoryKey by remember(initialCategoryKey) {
        mutableStateOf(initialCategoryKey.ifBlank { "all" })
    }
    var searchQuery by remember { mutableStateOf("") }

    val q = searchQuery.trim()
    val filteredFeatures = remember(selectedCategoryKey, q, favoriteIds) {
        when (selectedCategoryKey) {
            "all" -> UniversalSuperBrainCatalog.searchFeatures(q, null)
            "favorites" -> UniversalSuperBrainCatalog.searchFeatures(q, null)
                .filter { favoriteIds.contains(it.id) }
            else -> {
                val cat = SuperBrainCategory.entries.firstOrNull { it.key == selectedCategoryKey }
                UniversalSuperBrainCatalog.searchFeatures(q, cat)
            }
        }
    }

    val recentFeatures = remember(recentIds) {
        recentIds.mapNotNull { id -> UniversalSuperBrainCatalog.allFeatures.firstOrNull { it.id == id } }
    }

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("explore_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Minimal Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Explore Solución",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "220+ AI capabilities, PC Keyboard Lab, Computer Skills & life systems across 12 domains",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

        // Clean Bordered Search Input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search AI, QR, PDF, invoice, habit, CV, coding...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search capabilities",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.58f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explore_search_input")
            )
        }

        // Category Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("explore_category_row")
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryKey == "all",
                        onClick = { selectedCategoryKey = "all" },
                        label = { Text("All (${UniversalSuperBrainCatalog.allFeatures.size})") },
                        modifier = Modifier.testTag("explore_cat_all")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedCategoryKey == "favorites",
                        onClick = { selectedCategoryKey = "favorites" },
                        label = { Text("Favorites (${favoriteIds.size})") },
                        modifier = Modifier.testTag("explore_cat_favorites")
                    )
                }
                items(SuperBrainCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategoryKey == cat.key,
                        onClick = { selectedCategoryKey = cat.key },
                        label = { Text(cat.title) },
                        modifier = Modifier.testTag("explore_cat_${cat.key}")
                    )
                }
            }
        }

        // Recently Used Strip
        if (recentFeatures.isNotEmpty() && q.isBlank() && selectedCategoryKey == "all") {
            item {
                SectionHeader(
                    title = "Recently Used",
                    subtitle = "Jump right back into your active tools"
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recentFeatures.take(8), key = { "rec_feat_${it.id}" }) { feat ->
                        Surface(
                            onClick = { onFeatureClick(feat) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(feat.category),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = feat.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 12 Category Overview Cards when on "all" without search
        if (selectedCategoryKey == "all" && q.isBlank()) {
            item {
                SectionHeader(
                    title = "${SuperBrainCategory.entries.size} Core Domains",
                    subtitle = "Tap any category to focus or browse everything below"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SuperBrainCategory.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { cat ->
                                MinimalSurfaceCard(
                                    onClick = { selectedCategoryKey = cat.key },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("explore_domain_card_${cat.key}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = categoryIcon(cat),
                                                        contentDescription = cat.title,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            MinimalBadgeChip(text = cat.rangeLabel)
                                        }
                                        Text(
                                            text = cat.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = cat.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Utility Portals Strip
            item {
                SectionHeader(
                    title = "Live Portals & Regional Suite",
                    subtitle = "Real-time hubs & Bangladesh-specific utilities"
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PortalActionChip("100+ Local Utility Hub", Icons.Default.Apps, onOpenSuperHub)
                    PortalActionChip("SMS & Plans Hub", Icons.Default.MarkEmailRead, onOpenSmsPlatform)
                    PortalActionChip("Live Football Scores", Icons.Default.SportsSoccer, onOpenFootballCenter)
                    PortalActionChip("Job Circulars & CV", Icons.Default.Work, onOpenJobCirculars)
                    PortalActionChip("Live News & GK", Icons.Default.AutoAwesome, onOpenNewsAndGk)
                }
            }
        }

        // Section title for active list
        item {
            val activeTitle = when (selectedCategoryKey) {
                "all" -> if (q.isBlank()) "All ${UniversalSuperBrainCatalog.allFeatures.size} Capabilities" else "Search Results (${filteredFeatures.size})"
                "favorites" -> "Saved Favorites (${filteredFeatures.size})"
                else -> SuperBrainCategory.entries.firstOrNull { it.key == selectedCategoryKey }?.title ?: "Capabilities"
            }
            SectionHeader(
                title = activeTitle,
                subtitle = if (q.isBlank()) "Tap any capability to launch its workspace" else "Matching \"$q\""
            )
        }

        if (filteredFeatures.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.Search,
                    title = if (selectedCategoryKey == "favorites") "No favorite capabilities yet" else "No matching feature found",
                    message = if (selectedCategoryKey == "favorites") {
                        "Tap the bookmark icon on any AI mode or tool to pin it here."
                    } else {
                        "Try searching another keyword or reset to All."
                    },
                    actionLabel = "Show All",
                    onActionClick = {
                        searchQuery = ""
                        selectedCategoryKey = "all"
                    }
                )
            }
        } else {
            items(filteredFeatures.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { spec ->
                        UniversalFeatureCard(
                            spec = spec,
                            isFavorite = favoriteIds.contains(spec.id),
                            onClick = { onFeatureClick(spec) },
                            onToggleFavorite = { onToggleFavorite(spec.id) },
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
private fun PortalActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun UniversalFeatureCard(
    spec: UniversalFeatureSpec,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    MinimalSurfaceCard(
        onClick = onClick,
        modifier = modifier.testTag("explore_feature_${spec.id}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val modeBadge = when (spec.executionType) {
                        FeatureExecutionType.AI_BRAIN_MODE -> "AI"
                        FeatureExecutionType.TOOL_WORKSPACE -> "TOOL"
                        FeatureExecutionType.DEDICATED_ROUTE -> "HUB"
                    }
                    MinimalBadgeChip(text = "#${spec.number}")
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = modeBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable(onClick = onToggleFavorite)
                        .testTag("explore_fav_${spec.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = spec.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun categoryIcon(cat: SuperBrainCategory): ImageVector = when (cat) {
    SuperBrainCategory.AI_SUPER_BRAIN -> Icons.Default.AutoAwesome
    SuperBrainCategory.EVERYDAY_TOOLS -> Icons.Default.Build
    SuperBrainCategory.PRODUCTIVITY_TIME -> Icons.Default.Schedule
    SuperBrainCategory.BUSINESS_PRO -> Icons.Default.BusinessCenter
    SuperBrainCategory.CREATIVE_STUDIO -> Icons.Default.Palette
    SuperBrainCategory.WRITING_COMM -> Icons.Default.Edit
    SuperBrainCategory.RESEARCH_KNOWLEDGE -> Icons.Default.Science
    SuperBrainCategory.CAREER_GROWTH -> Icons.Default.TrendingUp
    SuperBrainCategory.PERSONAL_LIFE -> Icons.Default.FavoriteBorder
    SuperBrainCategory.LEARNING_EDU -> Icons.Default.School
    SuperBrainCategory.PC_KEYBOARD_LAB -> Icons.Default.Keyboard
    SuperBrainCategory.COMPUTER_SKILLS -> Icons.Default.Computer
}
