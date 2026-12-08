package com.example.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.CollegeImage
import com.example.data.catalog.NuHonoursBookCatalog
import com.example.data.catalog.SuperBrainCategory
import com.example.data.catalog.UniversalFeatureSpec
import com.example.data.catalog.UniversalSuperBrainCatalog
import com.example.data.model.AiRemoteConfig
import com.example.data.model.Announcement
import com.example.data.model.AppBrandingConfig
import com.example.data.model.Chapter
import com.example.data.model.Department
import com.example.data.model.DeveloperProfileConfig
import com.example.data.model.PdfResource
import com.example.data.model.StudyQuestion
import com.example.data.model.Subject
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSearchTrigger
import com.example.ui.components.MinimalSurfaceCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.components.SoftGlassSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    profile: UserProfile?,
    subjects: List<Subject>,
    pdfs: List<PdfResource>,
    announcements: List<Announcement>,
    recentPdfIds: List<String>,
    recentSubjectIds: List<String>,
    bookmarksCount: Int,
    onOpenDrawer: () -> Unit,
    onSearchClick: () -> Unit,
    onAiSolverClick: () -> Unit,
    onPoliticalScienceClick: () -> Unit,
    onYearClick: (Int) -> Unit,
    onPdfLibraryClick: () -> Unit,
    onPreviousQuestionsClick: () -> Unit,
    onSuggestionsClick: () -> Unit,
    onMcqPracticeClick: () -> Unit,
    onModelTestClick: () -> Unit,
    onBookmarksClick: () -> Unit,
    onDownloadsClick: () -> Unit,
    onSubjectClick: (String) -> Unit,
    onPdfClick: (String) -> Unit,
    onAboutDeveloperClick: () -> Unit,
    developerProfile: DeveloperProfileConfig = DeveloperProfileConfig(),
    aiRemoteConfig: AiRemoteConfig = AiRemoteConfig(),
    isOnline: Boolean = true,
    collegeTitleBn: String = "সুজাত আলী অনার্স কলেজ, পিংনা",
    collegeSubtitleEn: String = "Sujat Ali Honours College, Pingna",
    onCollegePortalClick: () -> Unit = {},
    unreadChatCount: Int = 0,
    onUserChatClick: () -> Unit = {},
    campusUnreadCount: Int = 0,
    onCampusBookClick: () -> Unit = {},
    onFootballCenterClick: () -> Unit = {},
    onExamResultsClick: () -> Unit = {},
    onJobCircularsClick: () -> Unit = {},
    onNewsAndGkClick: () -> Unit = {},
    onDailyToolsClick: (Int) -> Unit = {},
    onSuperHubClick: (String, String) -> Unit = { _, _ -> },
    appBranding: AppBrandingConfig = AppBrandingConfig(),
    onExploreClick: (String) -> Unit = {},
    onFeatureClick: (UniversalFeatureSpec) -> Unit = {},
    onPrivacyCenterClick: () -> Unit = {},
    recentFeatureIds: List<String> = emptyList(),
    onKeyboardLabClick: () -> Unit = {},
    onComputerSkillsClick: () -> Unit = {}
) {
    val userName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "Explorer"
    val resolvedAppName = appBranding.appName.ifBlank { "Solución" }
    val resolvedTagline = appBranding.appTagline.ifBlank { "One App. Unlimited Intelligence." }
    val recentFeatures = remember(recentFeatureIds) {
        recentFeatureIds.mapNotNull { id -> UniversalSuperBrainCatalog.allFeatures.firstOrNull { it.id == id } }
    }
    val recentPdfs = remember(pdfs, recentPdfIds) {
        recentPdfIds.mapNotNull { id -> pdfs.firstOrNull { it.id == id } }
    }
    val recentSubjects = remember(subjects, recentSubjectIds) {
        recentSubjectIds.mapNotNull { id -> subjects.firstOrNull { it.id == id } }
    }

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
        // 1. Minimal Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (appBranding.appLogoUrl.isNotBlank()) {
                        CollegeImage(
                            imageSource = appBranding.appLogoUrl,
                            contentDescription = "$resolvedAppName Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("home_app_logo")
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_solucion_logo),
                            contentDescription = "$resolvedAppName Logo",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("home_app_logo")
                        )
                    }
                    Column {
                        Text(
                            text = resolvedAppName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("home_app_name")
                        )
                        Text(
                            text = "Hello, $userName • $resolvedTagline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onUserChatClick,
                        modifier = Modifier.testTag("home_chat_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadChatCount > 0) {
                                    Badge {
                                        Text(if (unreadChatCount > 99) "99+" else "$unreadChatCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = "Community Messages",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("home_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open menu",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // 2. Universal Search Trigger
        item {
            MinimalSearchTrigger(
                placeholder = "Search 220+ AI tools, Keyboard Lab, skills & PDFs...",
                leadingIcon = Icons.Default.Search,
                onClick = onSearchClick,
                modifier = Modifier.testTag("home_search_bar")
            )
        }

        // 3. Minimal Premium Ask Solución AI Hero Card
        item {
            MinimalSurfaceCard(
                onClick = onAiSolverClick,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_ai_solver_banner")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MinimalBadgeChip(
                            text = "SOLUCIÓN AI BRAIN",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                        HeroSystemStatusBadge(
                            maintenanceMode = aiRemoteConfig.maintenanceMode,
                            isOnline = isOnline
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ask Solución AI Anything",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (aiRemoteConfig.maintenanceMode) {
                                    aiRemoteConfig.maintenanceMessage.ifBlank {
                                        "AI maintenance is in progress — normal tools remain available offline."
                                    }
                                } else {
                                    "Think, write, code, analyze documents, solve math & build faster."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open AI Workspace",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val quickAiSpecs = listOfNotNull(
                            UniversalSuperBrainCatalog.findByIdOrTarget("universal_ai"),
                            UniversalSuperBrainCatalog.findByIdOrTarget("deep_thinking"),
                            UniversalSuperBrainCatalog.findByIdOrTarget("coding_assistant"),
                            UniversalSuperBrainCatalog.findByIdOrTarget("summarize_pdf_doc")
                        )
                        quickAiSpecs.forEach { spec ->
                            Surface(
                                onClick = { onFeatureClick(spec) },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = spec.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3B. PC Keyboard Learning Lab & Computer Skills Launchpad
        item {
            SectionHeader(
                title = "PC Keyboard & Computer Skills",
                subtitle = "Master desktop touch typing, shortcuts & digital literacy on your phone"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SoftGlassSurface(
                    onClick = onKeyboardLabClick,
                    tinted = true,
                    elevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_keyboard_lab_card")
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
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Keyboard,
                                        contentDescription = "PC Keyboard Learning Lab",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            MinimalBadgeChip(text = "104-KEY")
                        }
                        Text(
                            text = "PC Keyboard Lab",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "WPM speed tests, courses, 8 games & Avro guide",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                SoftGlassSurface(
                    onClick = onComputerSkillsClick,
                    tinted = false,
                    elevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_computer_skills_card")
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
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Computer,
                                        contentDescription = "Computer Skills Center",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            MinimalBadgeChip(text = "20 MODS")
                        }
                        Text(
                            text = "Computer Skills",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Windows, Word, Excel, PDF workflow & cyber safety",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 4. Frequently Used Smart Tools (Clean 2x2 Minimal Grid)
        item {
            SectionHeader(
                title = "Everyday Essentials",
                subtitle = "Fast tools built for daily work & clarity",
                actionLabel = "Explore 220+",
                onActionClick = { onExploreClick("all") }
            )
            Spacer(modifier = Modifier.height(10.dp))
            val essentials = listOfNotNull(
                UniversalSuperBrainCatalog.findByIdOrTarget("scientific_calculator")?.let { Triple(it, Icons.Default.Calculate, "Math & expressions") },
                UniversalSuperBrainCatalog.findByIdOrTarget("pomodoro_timer")?.let { Triple(it, Icons.Default.Timer, "Focus timer & logs") },
                UniversalSuperBrainCatalog.findByIdOrTarget("expense_tracker")?.let { Triple(it, Icons.Default.AccountBalanceWallet, "Budget & ledger") },
                UniversalSuperBrainCatalog.findByIdOrTarget("qr_code_generator")?.let { Triple(it, Icons.Default.QrCode2, "QR & docs utilities") }
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                essentials.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (spec, icon, hint) ->
                            MinimalToolCard(
                                title = spec.title,
                                subtitle = hint,
                                icon = icon,
                                onClick = { onFeatureClick(spec) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 5. Explore Categories Grid (Universal Domains)
        item {
            SectionHeader(
                title = "Super Brain Domains",
                subtitle = "12 categories across AI, typing lab, computer skills & life",
                actionLabel = "See All",
                onActionClick = { onExploreClick("all") }
            )
            Spacer(modifier = Modifier.height(10.dp))
            val featuredCategories = listOf(
                Triple(SuperBrainCategory.PRODUCTIVITY_TIME, Icons.Default.Schedule, "Planner, tasks, habits & calendar"),
                Triple(SuperBrainCategory.BUSINESS_PRO, Icons.Default.BusinessCenter, "Plans, invoices, pitch & SEO"),
                Triple(SuperBrainCategory.CREATIVE_STUDIO, Icons.Default.Palette, "Posters, scripts, mind maps"),
                Triple(SuperBrainCategory.RESEARCH_KNOWLEDGE, Icons.Default.Science, "Fact-check, papers & coding")
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                featuredCategories.chunked(2).forEach { rowCats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowCats.forEach { (cat, icon, desc) ->
                            MinimalSurfaceCard(
                                onClick = { onExploreClick(cat.key) },
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_cat_${cat.key}")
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
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = cat.title,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = cat.rangeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        text = cat.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = desc,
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

        // 6. Recent Tools & Saved Activity (if any)
        if (recentFeatures.isNotEmpty() || recentSubjects.isNotEmpty() || recentPdfs.isNotEmpty()) {
            item {
                SectionHeader(title = "Recently Used", subtitle = "Pick up where you left off")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recentFeatures, key = { "feat_${it.id}" }) { feat ->
                        MinimalSurfaceCard(
                            onClick = { onFeatureClick(feat) },
                            modifier = Modifier.width(200.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "#${feat.number} • ${feat.category.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = feat.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    items(recentSubjects, key = { "subj_${it.id}" }) { subj ->
                        MinimalSurfaceCard(
                            onClick = { onSubjectClick(subj.id) },
                            modifier = Modifier.width(190.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(subj.courseCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(subj.titleBn, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Year ${subj.yearNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    items(recentPdfs, key = { "pdf_${it.id}" }) { pdf ->
                        MinimalSurfaceCard(
                            onClick = { onPdfClick(pdf.id) },
                            modifier = Modifier.width(210.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(pdf.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(pdf.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(pdf.departmentName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // 7. 100+ Local Utility & Smart Calculators Hub Card (minimal surface + test-verified chips)
        item {
            MinimalSurfaceCard(
                onClick = { onSuperHubClick("all", "") },
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_100_super_hub_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Apps,
                                    contentDescription = "Super Utilities Hub",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Smart Calculators & Utility Suite",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                MinimalBadgeChip(text = "100+")
                            }
                            Text(
                                text = "Finance, land units, health, daily trackers, Islamic & ICT utilities",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Smart Utilities",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    val quickCats = listOf(
                        "Finance" to "finance_bd",
                        "Land Units" to "land_units",
                        "Math & Bills" to "math_daily",
                        "Health" to "health_fit",
                        "Islamic" to "islamic_life",
                        "Tech & ICT" to "tech_ict",
                        "Academic" to "academic"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickCats.forEach { (label, key) ->
                            Surface(
                                onClick = { onSuperHubClick(key, "") },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.testTag("home_hub_chip_$key")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Live Portals & Community Grid (Jobs, Football, News, Daily Tools, Social, College, Chat)
        item {
            SectionHeader(
                title = "Live Portals & Community",
                subtitle = "Real-time matches, career circulars, news & social feed"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PortalTileCard(
                        title = "Job Circulars",
                        subtitle = "Live gov, BCS, bank & CV tools",
                        icon = Icons.Default.Work,
                        badge = "LIVE",
                        onClick = onJobCircularsClick,
                        modifier = Modifier.weight(1f).testTag("home_job_circulars_card")
                    )
                    PortalTileCard(
                        title = "Football Scores",
                        subtitle = "Live matches, stats & standings",
                        icon = Icons.Default.SportsSoccer,
                        badge = "LIVE",
                        onClick = onFootballCenterClick,
                        modifier = Modifier.weight(1f).testTag("home_football_center_card")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PortalTileCard(
                        title = "News & GK",
                        subtitle = "Current affairs & daily quiz",
                        icon = Icons.Default.Newspaper,
                        onClick = onNewsAndGkClick,
                        modifier = Modifier.weight(1f).testTag("home_news_gk_card")
                    )
                    PortalTileCard(
                        title = "Daily Planner",
                        subtitle = "Prayer, weather, focus & notes",
                        icon = Icons.Default.WbSunny,
                        onClick = { onDailyToolsClick(0) },
                        modifier = Modifier.weight(1f).testTag("home_daily_tools_card")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PortalTileCard(
                        title = "CampusBook",
                        subtitle = "Social feed, polls & clubs",
                        icon = Icons.Default.Public,
                        badge = if (campusUnreadCount > 0) "$campusUnreadCount" else null,
                        onClick = onCampusBookClick,
                        modifier = Modifier.weight(1f).testTag("home_campus_book_card")
                    )
                    PortalTileCard(
                        title = "Direct Chat",
                        subtitle = "Real-time messages & groups",
                        icon = Icons.Default.Forum,
                        badge = if (unreadChatCount > 0) "$unreadChatCount" else null,
                        onClick = onUserChatClick,
                        modifier = Modifier.weight(1f).testTag("home_user_chat_card")
                    )
                }
                PortalTileCard(
                    title = collegeTitleBn,
                    subtitle = collegeSubtitleEn,
                    icon = Icons.Default.AccountBalance,
                    onClick = onCollegePortalClick,
                    modifier = Modifier.fillMaxWidth().testTag("home_sujat_ali_college_card")
                )
            }
        }

        // 9. Supporting Category: Learning & Education Library Card
        item {
            SectionHeader(
                title = "Learning & Education",
                subtitle = "Supporting books, exam prep, results & study resources",
                actionLabel = "Library",
                onActionClick = onPdfLibraryClick
            )
            Spacer(modifier = Modifier.height(10.dp))
            MinimalSurfaceCard(
                onClick = onPdfLibraryClick,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_all_dept_pdf_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "Library",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Digital Library & Honours Books",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "22+ Departments • Offline PDFs, Notes, Model Tests & Results",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Library",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Exam Results" to onExamResultsClick,
                            "MCQ Practice" to onMcqPracticeClick,
                            "Model Test" to onModelTestClick,
                            "Question Bank" to onPreviousQuestionsClick,
                            "Suggestions" to onSuggestionsClick,
                            "Political Science" to onPoliticalScienceClick,
                            "Bookmarks ($bookmarksCount)" to onBookmarksClick,
                            "Downloads" to onDownloadsClick
                        ).forEach { (label, action) ->
                            Surface(
                                onClick = action,
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 10. Announcements (Clean minimal row if active)
        if (announcements.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Updates & Notices",
                    subtitle = "Latest platform & community announcements"
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(announcements, key = { it.id }) { ann ->
                        MinimalSurfaceCard(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.width(272.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Campaign,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = ann.tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = ann.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ann.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 11. Developer & Privacy Footer
        item {
            MinimalSurfaceCard(
                onClick = onAboutDeveloperClick,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_developer_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "Built by ${developerProfile.name}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${developerProfile.tagline} • Contact & App Info",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "View developer info",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun MinimalToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MinimalSurfaceCard(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PortalTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    MinimalSurfaceCard(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier.width(205.dp)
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
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (!badge.isNullOrBlank()) {
                    MinimalBadgeChip(text = badge)
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeroSystemStatusBadge(
    maintenanceMode: Boolean,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    val label = when {
        maintenanceMode -> stringResource(R.string.system_status_maintenance)
        !isOnline -> stringResource(R.string.system_status_offline)
        else -> stringResource(R.string.system_status_online)
    }

    val dotColor = when {
        maintenanceMode -> Gold500
        !isOnline -> CrimsonError
        else -> Emerald600
    }
    val targetContainerColor = dotColor.copy(alpha = 0.12f)
    val targetBorderColor = dotColor.copy(alpha = 0.35f)
    val targetContentColor = dotColor

    val containerColor by animateColorAsState(targetValue = targetContainerColor, label = "status_bg")
    val borderColor by animateColorAsState(targetValue = targetBorderColor, label = "status_border")
    val contentColor by animateColorAsState(targetValue = targetContentColor, label = "status_fg")

    val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .testTag("hero_system_status_badge")
            .semantics { contentDescription = label }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = if (isOnline) pulseAlpha else 1f))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    departments: List<Department>,
    subjects: List<Subject>,
    chapters: List<Chapter>,
    pdfs: List<PdfResource>,
    questions: List<StudyQuestion>,
    searchHistory: List<String>,
    onBackClick: () -> Unit,
    onRecordSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onDepartmentClick: (String) -> Unit,
    onSubjectClick: (String) -> Unit,
    onChapterClick: (String, String) -> Unit,
    onPdfClick: (String) -> Unit,
    onAskAiClick: (String) -> Unit,
    appName: String = "Solución",
    onFeatureClick: (UniversalFeatureSpec) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Features", "Departments", "Subjects", "Chapters", "PDFs", "Questions")

    val q = query.trim().lowercase()
    val normQ = NuHonoursBookCatalog.normalizeDigits(q)
    val matchedFeatures = remember(q) {
        if (q.isBlank()) emptyList()
        else UniversalSuperBrainCatalog.searchFeatures(q)
    }
    val matchedDepts = remember(q, departments) {
        if (q.isBlank()) emptyList()
        else departments.filter {
            it.nameBn.lowercase().contains(q) || it.nameEn.lowercase().contains(q) || it.code.lowercase().contains(q)
        }
    }
    val matchedSubjects = remember(q, normQ, subjects) {
        if (q.isBlank()) emptyList()
        else subjects.filter {
            it.titleBn.lowercase().contains(q) || it.titleEn.lowercase().contains(q) ||
                it.courseCode.lowercase().contains(q) || it.courseCode.lowercase().contains(normQ) ||
                "year ${it.yearNumber}".contains(q)
        }
    }
    val matchedChapters = remember(q, chapters) {
        if (q.isBlank()) emptyList()
        else chapters.filter {
            it.titleBn.lowercase().contains(q) || it.titleEn.lowercase().contains(q) ||
                it.summary.lowercase().contains(q)
        }
    }
    val matchedPdfs = remember(q, pdfs) {
        if (q.isBlank()) emptyList()
        else NuHonoursBookCatalog.sortByCourseCode(
            pdfs.filter { NuHonoursBookCatalog.matchesBookQuery(it, query) || it.category.lowercase().contains(q) }
        )
    }
    val matchedQuestions = remember(q, questions) {
        if (q.isBlank()) emptyList()
        else questions.filter {
            it.prompt.lowercase().contains(q) || it.subjectName.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "Search $appName",
            subtitle = "220+ AI tools, Keyboard Lab, skills, books & subjects",
            onBackClick = onBackClick
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search tools, invoice, QR, Pomodoro, course code, PDF...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (q.isBlank()) {
                if (searchHistory.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Recent Searches", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            TextButton(onClick = onClearHistory) { Text("Clear") }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(searchHistory) { term ->
                                AssistChip(
                                    onClick = { query = term },
                                    label = { Text(term) },
                                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                            }
                        }
                    }
                }
                item {
                    EmptyStateView(
                        icon = Icons.Default.Search,
                        title = "Search Across $appName",
                        message = "Try searching 'Invoice', 'QR Code', 'Deep Thinking', 'Pomodoro', 'Journal', 'PDF', or any course."
                    )
                }
            } else {
                val noResults = matchedFeatures.isEmpty() && matchedDepts.isEmpty() && matchedSubjects.isEmpty() &&
                    matchedChapters.isEmpty() && matchedPdfs.isEmpty() && matchedQuestions.isEmpty()

                if (noResults) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.AutoAwesome,
                            title = "No local match for \"$query\"",
                            message = "Ask Solución AI directly for an instant structured response.",
                            actionLabel = "Ask Solución AI",
                            onActionClick = {
                                onRecordSearch(query)
                                onAskAiClick(query)
                            }
                        )
                    }
                } else {
                    if (selectedFilter in listOf("All", "Features")) {
                        items(matchedFeatures, key = { "f_${it.id}" }) { feat ->
                            SearchResultCard(
                                badge = "#${feat.number} • ${feat.category.title}",
                                title = feat.title,
                                subtitle = feat.description,
                                onClick = {
                                    onRecordSearch(query)
                                    onFeatureClick(feat)
                                }
                            )
                        }
                    }
                    if (selectedFilter in listOf("All", "Departments")) {
                        items(matchedDepts, key = { "d_${it.id}" }) { dept ->
                            SearchResultCard(
                                badge = "Department",
                                title = "${dept.nameBn} (${dept.nameEn})",
                                subtitle = dept.code,
                                onClick = {
                                    onRecordSearch(query)
                                    onDepartmentClick(dept.id)
                                }
                            )
                        }
                    }
                    if (selectedFilter in listOf("All", "Subjects")) {
                        items(matchedSubjects, key = { "s_${it.id}" }) { subj ->
                            SearchResultCard(
                                badge = "Year ${subj.yearNumber} • ${subj.courseCode}",
                                title = subj.titleBn,
                                subtitle = subj.titleEn,
                                onClick = {
                                    onRecordSearch(query)
                                    onSubjectClick(subj.id)
                                }
                            )
                        }
                    }
                    if (selectedFilter in listOf("All", "Chapters")) {
                        items(matchedChapters, key = { "c_${it.id}" }) { chap ->
                            SearchResultCard(
                                badge = "Chapter ${chap.chapterNumber}",
                                title = chap.titleBn,
                                subtitle = chap.titleEn,
                                onClick = {
                                    onRecordSearch(query)
                                    onChapterClick(chap.subjectId, chap.id)
                                }
                            )
                        }
                    }
                    if (selectedFilter in listOf("All", "PDFs")) {
                        items(matchedPdfs, key = { "p_${it.id}" }) { pdf ->
                            val codePart = if (pdf.courseCode.isNotBlank()) " • Code ${pdf.courseCode}" else ""
                            SearchResultCard(
                                badge = "PDF • ${pdf.category}$codePart",
                                title = pdf.title,
                                subtitle = "${pdf.departmentName} • Year ${pdf.yearNumber}",
                                onClick = {
                                    onRecordSearch(query)
                                    onPdfClick(pdf.id)
                                }
                            )
                        }
                    }
                    if (selectedFilter in listOf("All", "Questions")) {
                        items(matchedQuestions, key = { "q_${it.id}" }) { question ->
                            SearchResultCard(
                                badge = question.questionType.uppercase(),
                                title = question.prompt,
                                subtitle = "${question.subjectName} • Year ${question.yearNumber}",
                                onClick = {
                                    onRecordSearch(query)
                                    onAskAiClick(question.prompt)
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
private fun SearchResultCard(
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    MinimalSurfaceCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
