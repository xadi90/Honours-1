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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.catalog.AcademicSeedCatalog
import com.example.data.catalog.NuHonoursBookCatalog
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
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CrimsonContainerLight
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold200
import com.example.ui.theme.Gold500
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy900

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
    appBranding: AppBrandingConfig = AppBrandingConfig()
) {
    val studentName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "NU Student"
    val resolvedAppName = appBranding.appName.ifBlank { "Honours Solution" }
    val recentPdfs = remember(pdfs, recentPdfIds) {
        recentPdfIds.mapNotNull { id -> pdfs.firstOrNull { it.id == id } }
    }
    val recentSubjects = remember(subjects, recentSubjectIds) {
        recentSubjectIds.mapNotNull { id -> subjects.firstOrNull { it.id == id } }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header: App Logo, Name, Welcome, Drawer Button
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
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("home_app_logo")
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_honours_emblem),
                            contentDescription = "$resolvedAppName Logo",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("home_app_logo")
                        )
                    }
                    Column {
                        Text(
                            text = resolvedAppName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("home_app_name")
                        )
                        Text(
                            text = "স্বাগতম, $studentName • Year ${profile?.selectedYear ?: 1L}",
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
                                contentDescription = "শিক্ষার্থী চ্যাট",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("home_menu_button")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Open menu")
                    }
                }
            }
        }

        // Global Search Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSearchClick)
                    .testTag("home_search_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Search course, subject, PDF, chapter (বাংলা / English)...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // AI Question Solver Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onAiSolverClick)
                    .testTag("home_ai_solver_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ai_solver_banner),
                    contentDescription = "AI Question Solver Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Navy900.copy(alpha = 0.94f),
                                    Navy900.copy(alpha = 0.70f),
                                    Navy900.copy(alpha = 0.25f)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = Gold500,
                                contentColor = Navy900,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "GEMINI AI TUTOR",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            HeroSystemStatusBadge(
                                maintenanceMode = aiRemoteConfig.maintenanceMode,
                                isOnline = isOnline
                            )
                        }
                        Text(
                            text = "AI প্রশ্ন সমাধান",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (aiRemoteConfig.maintenanceMode) {
                                aiRemoteConfig.maintenanceMessage.ifBlank {
                                    "AI সার্ভিসে রক্ষণাবেক্ষণ কাজ চলছে — শীঘ্রই আবার চালু হবে"
                                }
                            } else {
                                "টাইপ করুন, ছবি তুলুন বা PDF দিন — পরীক্ষার উপযোগী পূর্ণাঙ্গ উত্তর পান"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (aiRemoteConfig.maintenanceMode) Gold200 else Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 280.dp)
                        )
                    }
                }
            }
        }

        // Announcements
        if (announcements.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Announcements & NU Notices",
                    subtitle = "গুরুত্বপূর্ণ নোটিশ ও আপডেট"
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(announcements, key = { it.id }) { ann ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.width(280.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Campaign,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = ann.tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = ann.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = ann.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Political Science 1st-4th Year Cards
        item {
            SectionHeader(
                title = "রাষ্ট্রবিজ্ঞান (Political Science)",
                subtitle = "Main Structured Academic Solution (1st–4th Year)",
                actionLabel = "All Years",
                onActionClick = onPoliticalScienceClick
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AcademicSeedCatalog.honoursYears.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (yearNum, titleBn) ->
                            val courseCount = subjects.count { it.yearNumber == yearNum.toLong() }
                            Card(
                                onClick = { onYearClick(yearNum) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_year_${yearNum}_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "Year $yearNum",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = titleBn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$courseCount courses • Notes & Q&A",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // All Departments PDF Library Banner
        item {
            Card(
                onClick = onPdfLibraryClick,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Navy900),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_all_dept_pdf_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = Gold500.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = Gold500,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NU সকল বিভাগের বই ও PDF লাইব্রেরি",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "22+ Departments • 1st–4th Year Full Honours Books, Notes & Offline PDFs",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open PDF Library",
                        tint = Gold500
                    )
                }
            }
        }

        // All Exam Results Portal Card (NU, SSC, HSC, Technical, Medical & Admission)
        item {
            Card(
                onClick = onExamResultsClick,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C4A6E)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_exam_results_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF0C4A6E), Color(0xFF0284C7))))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Assessment,
                                contentDescription = "সকল পরীক্ষার রেজাল্ট",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "সকল পরীক্ষার রেজাল্ট (All Exam Results)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "NU Honours • SSC / HSC • BTEB • ভর্তি ফলাফল, 16222 SMS ও CGPA হিসাব",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open All Exam Results",
                        tint = Color.White
                    )
                }
            }
        }

        // Job Circulars & Career Hub Card
        item {
            Card(
                onClick = onJobCircularsClick,
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_job_circulars_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF064E3B), Emerald600)))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = Gold500.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Work,
                                contentDescription = "চাকুরীর সার্কুলার",
                                tint = Gold500,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "চাকুরীর সার্কুলার ও ক্যারিয়ার হাব",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Gold500
                            ) {
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Navy900,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "সরকারি/বিসিএস/ব্যাংক লাইভ সার্কুলার, টেলিটক পোর্টাল, বয়স হিসাব ও CV নির্মাতা",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "চাকুরীর সার্কুলার খুলুন",
                        tint = Gold500
                    )
                }
            }
        }

        // Daily Engagement Row: Live News & GK + Everyday Super-Tools
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    onClick = onNewsAndGkClick,
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Navy700.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_news_gk_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Newspaper, contentDescription = "সংবাদ ও GK", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Text(
                            text = "তাজা সংবাদ ও GK",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "BBC বাংলা, ইতিহাস ও বিসিএস কুইজ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Card(
                    onClick = { onDailyToolsClick(0) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Gold500.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_daily_tools_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Gold500.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.WbSunny, contentDescription = "দৈনন্দিন সুপার-টুলস", tint = Gold500)
                            }
                        }
                        Text(
                            text = "দৈনন্দিন সুপার-টুলস",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "নামাজ, আবহাওয়া, মুদ্রা ও ৭৫% হাজিরা",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 100+ Super-Tools & Utilities Hub Card
        item {
            Card(
                onClick = { onSuperHubClick("all", "") },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Navy900),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_100_super_hub_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Navy900, Color(0xFF1E3A8A))))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            color = Gold500.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Apps,
                                    contentDescription = "১০০+ সুপার-টুলস",
                                    tint = Gold500,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "১০০+ সুপার-টুলস ও ইউটিলিটি হাব",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Gold500
                                ) {
                                    Text(
                                        text = "100+",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Navy900,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "পড়াশোনা, মেস হিসাব, বিকাশ/ব্যাংক, জমি মাপ, স্বাস্থ্য, ইসলামিক ও ICT টুলস",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "১০০+ সুপার-টুলস খুলুন",
                            tint = Gold500
                        )
                    }
                    val quickCats = listOf(
                        "পড়াশোনা" to "academic",
                        "মেস হিসাব" to "math_daily",
                        "বিকাশ/ব্যাংক" to "finance_bd",
                        "জমি মাপ" to "land_units",
                        "স্বাস্থ্য" to "health_fit",
                        "ইসলামিক" to "islamic_life",
                        "বাংলা/ICT" to "tech_ict"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickCats.forEach { (label, key) ->
                            Surface(
                                onClick = { onSuperHubClick(key, "") },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                                modifier = Modifier.testTag("home_hub_chip_$key")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sujat Ali Honours College, Pingna Portal Card
        item {
            Card(
                onClick = onCollegePortalClick,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Gold500.copy(alpha = 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_sujat_ali_college_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = Gold500.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.AccountBalance,
                                contentDescription = collegeTitleBn,
                                tint = Gold500,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = collegeTitleBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$collegeSubtitleEn • কলেজ নোটিশ, রুটিন ও বিভাগীয় তথ্য",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Sujat Ali Honours College",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // CampusBook 2.0 (Distinctive Campus Study Club & Social Hub Card)
        item {
            val clubTeal = Color(0xFF0E7490)
            val clubDeep = Color(0xFF0A3642)
            val clubGold = Color(0xFFF59E0B)
            Card(
                onClick = onCampusBookClick,
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = clubDeep),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_campus_book_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(clubDeep, clubTeal)))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = clubGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Public,
                                contentDescription = "CampusBook",
                                tint = clubGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "CampusBook ২.০ • ক্যাম্পাসবুক",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (campusUnreadCount > 0) {
                                Badge(
                                    containerColor = clubGold,
                                    contentColor = Color.Black
                                ) {
                                    Text("$campusUnreadCount")
                                }
                            }
                        }
                        Text(
                            text = "মোমেন্টস, লাইভ পোল, লিডারবোর্ড, #হ্যাশট্যাগ ও স্টাডি ক্লাব",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open CampusBook",
                        tint = clubGold
                    )
                }
            }
        }

        // Student-to-Student Live Chat Card
        item {
            Card(
                onClick = onUserChatClick,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_user_chat_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = Emerald600.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Forum,
                                contentDescription = "শিক্ষার্থী চ্যাট",
                                tint = Emerald600,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "শিক্ষার্থী চ্যাট (লাইভ মেসেজিং)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (unreadChatCount > 0) {
                                Badge(
                                    containerColor = Emerald600,
                                    contentColor = Color.White
                                ) {
                                    Text("$unreadChatCount")
                                }
                            }
                        }
                        Text(
                            text = "সহপাঠীদের সাথে রিয়েল-টাইম মেসেজ ও ছবি শেয়ার করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "চ্যাট খুলুন",
                        tint = Emerald600
                    )
                }
            }
        }

        // All Football-style Live Score & Match Center Card
        item {
            val pitchDeep = Color(0xFF062C22)
            val pitchEmerald = Color(0xFF0B5D43)
            Card(
                onClick = onFootballCenterClick,
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = pitchDeep),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_football_center_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(pitchDeep, pitchEmerald, Navy900)))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = Gold500.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.SportsSoccer,
                                contentDescription = "ফুটবল লাইভ স্কোর",
                                tint = Gold500,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ফুটবল স্কোর সেন্টার • Live Football",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Gold500
                            ) {
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Navy900,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "EPL, La Liga, UCL, আন্তর্জাতিক • লাইভ স্কোর, লাইনআপ, স্ট্যাটস ও পয়েন্ট টেবিল",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "ফুটবল স্কোর খুলুন",
                        tint = Gold500
                    )
                }
            }
        }

        // Quick Tools Grid (Previous Questions, Suggestions, Notes & Books, Model Test, MCQ, Bookmarks, Downloads)
        item {
            SectionHeader(
                title = "Exam & Study Tools",
                subtitle = "প্রশ্নব্যাংক, সাজেশন, মডেল টেস্ট ও অফলাইন টুলস"
            )
            Spacer(modifier = Modifier.height(10.dp))
            val tools = listOf(
                Triple("Previous Questions", Icons.Default.History, onPreviousQuestionsClick),
                Triple("Suggestions", Icons.Default.Lightbulb, onSuggestionsClick),
                Triple("Notes & Books", Icons.Default.MenuBook, onPdfLibraryClick),
                Triple("Model Test", Icons.Default.Timer, onModelTestClick),
                Triple("MCQ Practice", Icons.Default.Quiz, onMcqPracticeClick),
                Triple("NU CGPA হিসাব", Icons.Default.School) { onSuperHubClick("academic", "nu_cgpa") },
                Triple("৪-বাহু জমি মাপ", Icons.Default.Calculate) { onSuperHubClick("land_units", "land_irregular") },
                Triple("বিকাশ/নগদ ফি", Icons.Default.AccountBalanceWallet) { onSuperHubClick("finance_bd", "mfs_cashout_fee") },
                Triple("মেস মিল রেট", Icons.Default.AccountBalanceWallet) { onSuperHubClick("math_daily", "mess_meal_rate") },
                Triple("পোমোডোরো ও রুটিন", Icons.Default.Timer) { onDailyToolsClick(1) },
                Triple("৭৫% ক্লাস হাজিরা", Icons.Default.School) { onDailyToolsClick(2) },
                Triple("জরুরি হেল্পলাইন", Icons.Default.SupportAgent) { onDailyToolsClick(3) },
                Triple("আয়-ব্যয় ও মেস হিসাব", Icons.Default.AccountBalanceWallet) { onDailyToolsClick(4) },
                Triple("ডিজিটাল তসবীহ", Icons.Default.AutoAwesome) { onSuperHubClick("islamic_life", "digital_tasbih") },
                Triple("সব ১০০+ টুলস", Icons.Default.Apps) { onSuperHubClick("all", "") },
                Triple("নোটপ্যাড ও আবেদনপত্র", Icons.Default.EditNote) { onDailyToolsClick(5) },
                Triple("BCS ভোকাবুলারি", Icons.Default.Translate) { onDailyToolsClick(5) },
                Triple("Bookmarks ($bookmarksCount)", Icons.Default.Bookmark, onBookmarksClick),
                Triple("Downloads", Icons.Default.Download, onDownloadsClick)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tools.chunked(2).forEach { rowTools ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowTools.forEach { (label, icon, onClick) ->
                            QuickToolTile(
                                label = label,
                                icon = icon,
                                onClick = onClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Recently Viewed
        if (recentSubjects.isNotEmpty() || recentPdfs.isNotEmpty()) {
            item {
                SectionHeader(title = "Recently Viewed", subtitle = "আপনার সাম্প্রতিক পাঠ্যবিষয় ও PDF")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recentSubjects, key = { "subj_${it.id}" }) { subj ->
                        Card(
                            onClick = { onSubjectClick(subj.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.width(200.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(subj.courseCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(subj.titleBn, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Year ${subj.yearNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    items(recentPdfs, key = { "pdf_${it.id}" }) { pdf ->
                        Card(
                            onClick = { onPdfClick(pdf.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.width(220.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(pdf.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(pdf.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(pdf.departmentName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Latest Uploaded PDFs
        item {
            SectionHeader(
                title = "Latest Uploaded PDFs",
                subtitle = "সাম্প্রতিক যুক্ত হওয়া বই ও নোট",
                actionLabel = "See All",
                onActionClick = onPdfLibraryClick
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pdfs.take(4).forEach { pdf ->
                    Card(
                        onClick = { onPdfClick(pdf.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pdf.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pdf.departmentName} • Year ${pdf.yearNumber} • ${pdf.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Developer Info Card
        item {
            Card(
                onClick = onAboutDeveloperClick,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Developed by ${developerProfile.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${developerProfile.tagline} • Contact & Info", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "View developer info")
                }
            }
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

    val targetContainerColor = when {
        maintenanceMode -> Gold500.copy(alpha = 0.24f)
        !isOnline -> CrimsonError.copy(alpha = 0.28f)
        else -> Emerald600.copy(alpha = 0.26f)
    }
    val targetBorderColor = when {
        maintenanceMode -> Gold500.copy(alpha = 0.78f)
        !isOnline -> CrimsonError.copy(alpha = 0.80f)
        else -> Emerald600.copy(alpha = 0.85f)
    }
    val targetContentColor = when {
        maintenanceMode -> Gold200
        !isOnline -> CrimsonContainerLight
        else -> Emerald100
    }
    val dotColor = when {
        maintenanceMode -> Gold500
        !isOnline -> CrimsonError
        else -> Emerald600
    }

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
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .testTag("hero_system_status_badge")
            .semantics { contentDescription = label }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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

@Composable
private fun QuickToolTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
    appName: String = "Honours Solution"
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Departments", "Subjects", "Chapters", "PDFs", "Questions")

    val q = query.trim().lowercase()
    val normQ = NuHonoursBookCatalog.normalizeDigits(q)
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

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        HonoursTopBar(title = "Global Search", subtitle = "Bengali & English Academic Search", onBackClick = onBackClick)

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search course code, subject, chapter, PDF...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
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
                        message = "Try searching 'রাষ্ট্রবিজ্ঞান', 'সংবিধান', 'PS-101', 'প্লেটো', or any department name."
                    )
                }
            } else {
                val noResults = matchedDepts.isEmpty() && matchedSubjects.isEmpty() &&
                    matchedChapters.isEmpty() && matchedPdfs.isEmpty() && matchedQuestions.isEmpty()

                if (noResults) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.AutoAwesome,
                            title = "No local match for \"$query\"",
                            message = "Ask our Gemini AI Question Solver for an immediate academic explanation.",
                            actionLabel = "Ask AI Tutor",
                            onActionClick = {
                                onRecordSearch(query)
                                onAskAiClick(query)
                            }
                        )
                    }
                } else {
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
                            val codePart = if (pdf.courseCode.isNotBlank()) " • কোড ${pdf.courseCode}" else ""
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
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
