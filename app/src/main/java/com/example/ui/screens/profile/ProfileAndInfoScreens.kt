package com.example.ui.screens.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.core.AppUpdateInfo
import com.example.core.PdfUtils
import com.example.data.model.AiQuotaState
import com.example.data.model.AppBrandingConfig
import com.example.data.model.BookmarkItem
import com.example.data.model.Department
import com.example.data.model.DeveloperProfileConfig
import com.example.data.model.ModelTestResult
import com.example.data.model.StructuredAiAnswer
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import com.example.core.KeyboardLabProgress
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.components.SoftGlassSurface
import com.example.ui.screens.ai.AiQuotaBannerCard
import com.example.ui.screens.keyboard.ComputerSkillsCatalog
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.Emerald600

@Composable
fun BookmarkScreen(
    bookmarks: List<BookmarkItem>,
    savedAnswers: List<StructuredAiAnswer>,
    onOpenSavedAnswer: (StructuredAiAnswer) -> Unit,
    onOpenPdf: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onDeleteSavedAnswer: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("AI উত্তর", "PDF", "অধ্যায় ও অন্যান্য")

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HonoursTopBar(
                title = "বুকমার্ক ও সংরক্ষিত নোট",
                subtitle = "${savedAnswers.size} AI উত্তর • ${bookmarks.size} বুকমার্ক"
            )

            TabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        val displayed = savedAnswers
                        if (displayed.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Default.AutoAwesome,
                                    title = "কোনো AI উত্তর সংরক্ষিত নেই",
                                    message = "AI প্রশ্ন সমাধান ব্যবহার করে যেকোনো প্রশ্নের উত্তর এখানে সংরক্ষণ ও বুকমার্ক করতে পারবেন।"
                                )
                            }
                        } else {
                            items(displayed, key = { it.id }) { ans ->
                                SoftGlassSurface(
                                    onClick = { onOpenSavedAnswer(ans) },
                                    shape = RoundedCornerShape(18.dp),
                                    elevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ans.question,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${ans.subjectName} • ${ans.answerLength}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (ans.bookmarked) {
                                        Icon(
                                            Icons.Default.Bookmark,
                                            contentDescription = "Bookmarked",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteSavedAnswer(ans.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete saved answer")
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val pdfBookmarks = bookmarks.filter { it.itemType == "pdf" || it.itemType == "pdf_page" }
                    if (pdfBookmarks.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Default.PictureAsPdf,
                                title = "কোনো PDF বুকমার্ক নেই",
                                message = "PDF রিডার বা লাইব্রেরি থেকে যেকোনো PDF অথবা নির্দিষ্ট পৃষ্ঠা বুকমার্ক করুন।"
                            )
                        }
                    } else {
                        items(pdfBookmarks, key = { it.id }) { item ->
                            BookmarkRowCard(
                                item = item,
                                onClick = { onOpenPdf(item.targetId) },
                                onDelete = { onRemoveBookmark(item.id) }
                            )
                        }
                    }
                }
                else -> {
                    val otherBookmarks = bookmarks.filter { it.itemType != "pdf" && it.itemType != "pdf_page" }
                    if (otherBookmarks.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Default.MenuBook,
                                title = "কোনো অধ্যায় বা সাজেশন বুকমার্ক নেই",
                                message = "অধ্যায় বা সাজেশন কার্ডের বুকমার্ক আইকনে ট্যাপ করে এখানে সংরক্ষণ করুন।"
                            )
                        }
                    } else {
                        items(otherBookmarks, key = { it.id }) { item ->
                            BookmarkRowCard(
                                item = item,
                                onClick = {},
                                onDelete = { onRemoveBookmark(item.id) }
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun BookmarkRowCard(
    item: BookmarkItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    SoftGlassSurface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = if (item.pageNumber > 0) "${item.subtitle} • Page ${item.pageNumber}" else item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Default.Delete, contentDescription = "Remove bookmark")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    departments: List<Department>,
    bookmarksCount: Int,
    savedAnswersCount: Int,
    testResults: List<ModelTestResult>,
    isBackendAdmin: Boolean,
    onSavePreferences: (name: String, deptId: String, deptName: String, year: Long, lang: String) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenAboutDeveloper: () -> Unit,
    onSignOut: () -> Unit,
    developerProfile: DeveloperProfileConfig = DeveloperProfileConfig(),
    aiQuotaState: AiQuotaState = AiQuotaState(),
    onOpenBuyLimit: () -> Unit = {},
    appBranding: AppBrandingConfig = AppBrandingConfig(),
    onOpenPrivacyCenter: () -> Unit = {},
    keyboardProgress: KeyboardLabProgress = KeyboardLabProgress(),
    completedSkillsCount: Int = 0,
    totalSkillsCount: Int = ComputerSkillsCatalog.modules.size,
    conversationsCount: Int = 0,
    cloudSyncEnabled: Boolean = true,
    cloudSyncStatus: String = "",
    onSyncLearningNow: () -> Unit = {},
    onOpenAiChats: () -> Unit = {},
    onOpenKeyboardLab: () -> Unit = {},
    onOpenComputerSkills: () -> Unit = {}
) {
    val resolvedAppName = appBranding.appName.ifBlank { "Solución" }
    var nameInput by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }
    var selectedYear by remember(profile?.selectedYear) { mutableLongStateOf(profile?.selectedYear ?: 1L) }
    var selectedDeptId by remember(profile?.selectedDepartmentId) { mutableStateOf(profile?.selectedDepartmentId ?: "political_science") }
    var selectedLang by remember(profile?.languagePreference) { mutableStateOf(profile?.languagePreference ?: "bn_en") }

    val selectedDeptName = departments.firstOrNull { it.id == selectedDeptId }
        ?.let { "${it.nameBn} (${it.nameEn})" }
        ?: profile?.selectedDepartmentName
        ?: "রাষ্ট্রবিজ্ঞান (Political Science)"

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HonoursTopBar(title = "Smart User Dashboard", subtitle = "Profile, Learning Analytics & Cloud • $resolvedAppName")
            }

            item {
                SoftGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    tinted = true,
                    elevation = 3.dp
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!profile?.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.photoUrl,
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "Solución Learner" } ?: "Solución Learner",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = profile?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "অনার্স ${selectedYear}ম/য়/র্থ বর্ষ".replace("1ম/য়/র্থ", "১ম").replace("2ম/য়/র্থ", "২য়").replace("3ম/য়/র্থ", "৩য়").replace("4ম/য়/র্থ", "৪র্থ") + " • $selectedDeptName",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatBox("AI Chats", conversationsCount.toString(), Modifier.weight(1f))
                ProfileStatBox("AI উত্তর", savedAnswersCount.toString(), Modifier.weight(1f))
                ProfileStatBox("বুকমার্ক", bookmarksCount.toString(), Modifier.weight(1f))
                ProfileStatBox("মডেল টেস্ট", testResults.size.toString(), Modifier.weight(1f))
            }
        }

        item {
            val skillsRatio = if (totalSkillsCount > 0) {
                (completedSkillsCount.toFloat() / totalSkillsCount.toFloat()).coerceIn(0f, 1f)
            } else 0f
            SoftGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_learning_progress_card"),
                shape = RoundedCornerShape(20.dp),
                tinted = true,
                elevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader(title = "Typing & Computer Skills Progress")
                        MinimalBadgeChip(text = "${keyboardProgress.streakDays}d Streak")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatBox("Best WPM", "${keyboardProgress.bestWpm}", Modifier.weight(1f))
                        ProfileStatBox("Avg Acc", "${keyboardProgress.avgAccuracy}%", Modifier.weight(1f))
                        ProfileStatBox("Sessions", "${keyboardProgress.totalSessions}", Modifier.weight(1f))
                    }
                    Text(
                        text = "Computer Skills Academy: $completedSkillsCount/$totalSkillsCount modules (${(skillsRatio * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    LinearProgressIndicator(progress = { skillsRatio }, modifier = Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenKeyboardLab,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Typing Lab", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenComputerSkills,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Computer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Skills Track", maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (cloudSyncEnabled) "Cloud Learning Sync: Active" else "Cloud Learning Sync: Off",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (cloudSyncStatus.isNotBlank()) {
                                Text(
                                    text = cloudSyncStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald600
                                )
                            }
                        }
                        Button(
                            onClick = onSyncLearningNow,
                            modifier = Modifier.testTag("profile_sync_learning_button")
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sync Now")
                        }
                    }
                }
            }
        }

        item {
            val unlockedAiExplorer = conversationsCount > 0 || savedAnswersCount > 0 || aiQuotaState.usedCount > 0L
            val unlockedDedicatedTypist = keyboardProgress.totalSessions >= 5 || testResults.size >= 3
            val unlockedSpeedster = keyboardProgress.bestWpm >= 35
            val unlockedSkillGraduate = totalSkillsCount > 0 && completedSkillsCount >= totalSkillsCount

            val badges = listOf(
                Triple("AI Explorer", unlockedAiExplorer, "Start an AI chat or solve a question"),
                Triple("Dedicated Learner", unlockedDedicatedTypist, "Complete 5+ typing sessions or 3+ tests"),
                Triple("Speedster (35+ WPM)", unlockedSpeedster, "Reach 35+ WPM in Keyboard Lab"),
                Triple("Skill Graduate", unlockedSkillGraduate, "Finish all $totalSkillsCount Computer Skills")
            )
            val unlockedCount = badges.count { it.second }

            SoftGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_achievements_card"),
                shape = RoundedCornerShape(20.dp),
                elevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Achievement Badges", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        MinimalBadgeChip(text = "$unlockedCount/${badges.size} Unlocked")
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        badges.forEach { (title, unlocked, _) ->
                            MinimalBadgeChip(
                                text = if (unlocked) "✓ $title" else "🔒 $title",
                                containerColor = if (unlocked) Emerald600.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (unlocked) Emerald600 else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onOpenAiChats, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI Studio", maxLines = 1)
                        }
                        OutlinedButton(onClick = onOpenPrivacyCenter, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Privacy", maxLines = 1)
                        }
                    }
                }
            }
        }

        item {
            AiQuotaBannerCard(
                quota = aiQuotaState,
                onBuyLimitClick = onOpenBuyLimit
            )
        }

        item {
            SoftGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "একাডেমিক তথ্য সম্পাদনা")
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("শিক্ষার্থীর নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("অনার্স বর্ষ নির্বাচন করুন", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(1L, 2L, 3L, 4L)) { yr ->
                            val lbl = when (yr) {
                                1L -> "১ম বর্ষ"
                                2L -> "২য় বর্ষ"
                                3L -> "৩য় বর্ষ"
                                else -> "৪র্থ বর্ষ"
                            }
                            FilterChip(
                                selected = selectedYear == yr,
                                onClick = { selectedYear = yr },
                                label = { Text(lbl) }
                            )
                        }
                    }
                    Text("পছন্দের বিভাগ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(departments.take(10), key = { it.id }) { dept ->
                            FilterChip(
                                selected = selectedDeptId == dept.id,
                                onClick = { selectedDeptId = dept.id },
                                label = { Text(dept.nameBn) }
                            )
                        }
                    }
                    Text("অ্যাপের ভাষা", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = selectedLang == "bn_en", onClick = { selectedLang = "bn_en" }, label = { Text("বাংলা + English") })
                        FilterChip(selected = selectedLang == "bn", onClick = { selectedLang = "bn" }, label = { Text("শুধু বাংলা") })
                        FilterChip(selected = selectedLang == "en", onClick = { selectedLang = "en" }, label = { Text("English") })
                    }
                    Button(
                        onClick = { onSavePreferences(nameInput, selectedDeptId, selectedDeptName, selectedYear, selectedLang) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("save_profile_prefs_button")
                    ) {
                        Text("তথ্য সংরক্ষণ করুন")
                    }
                }
            }
        }

        item {
            SoftGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    ProfileActionRow(
                        icon = Icons.Default.Download,
                        title = "ডাউনলোড ম্যানেজার",
                        subtitle = "অফলাইন সংরক্ষিত PDF ফাইলসমূহ",
                        testTag = "profile_downloads_row",
                        onClick = onOpenDownloads
                    )
                    HorizontalDivider()
                    ProfileActionRow(
                        icon = Icons.Default.Settings,
                        title = "সেটিংস ও আপডেট চেকার",
                        subtitle = "থিম, ভাষা এবং অ্যাপের সর্বশেষ ভার্সন যাচাই",
                        testTag = "profile_settings_row",
                        onClick = onOpenSettings
                    )
                    HorizontalDivider()
                    ProfileActionRow(
                        icon = Icons.Default.Shield,
                        title = "Privacy & Data Center",
                        subtitle = "AI memory, JSON backup export, local cleanup & account",
                        testTag = "profile_privacy_row",
                        onClick = onOpenPrivacyCenter
                    )
                    HorizontalDivider()
                    ProfileActionRow(
                        icon = Icons.Default.AdminPanelSettings,
                        title = "কনটেন্ট ম্যানেজমেন্ট (Admin Panel)",
                        subtitle = if (isBackendAdmin) "এডমিন অনুমোদিত অ্যাকাউন্ট • পাসওয়ার্ড দিয়ে প্রবেশ করুন" else "শুধুমাত্র নির্ধারিত এডমিনের জন্য",
                        testTag = "profile_admin_row",
                        onClick = onOpenAdminPanel
                    )
                    HorizontalDivider()
                    ProfileActionRow(
                        icon = Icons.Default.Info,
                        title = "ডেভেলপার পরিচিতি",
                        subtitle = "${developerProfile.name} • ${developerProfile.tagline}",
                        testTag = "profile_about_row",
                        onClick = onOpenAboutDeveloper
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out (লগ আউট করুন)")
            }
        }
        }
    }
}

@Composable
private fun ProfileStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    SoftGlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        tinted = true,
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsScreen(
    themeMode: AppThemeMode,
    languagePref: String,
    updateState: UiState<AppUpdateInfo>,
    onBack: () -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenPrivacyCenter: () -> Unit = {},
    notifStudyReminders: Boolean = true,
    notifJobAlerts: Boolean = true,
    notifAppUpdates: Boolean = true,
    cloudSyncEnabled: Boolean = true,
    onToggleNotifStudyReminders: (Boolean) -> Unit = {},
    onToggleNotifJobAlerts: (Boolean) -> Unit = {},
    onToggleNotifAppUpdates: (Boolean) -> Unit = {},
    onToggleCloudSync: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val offlineFiles = remember {
        PdfUtils.getPdfDirectory(context).listFiles()?.filter { it.extension.equals("pdf", true) } ?: emptyList()
    }
    val totalMb = remember(offlineFiles) {
        val bytes = offlineFiles.sumOf { it.length() }
        String.format("%.2f MB", bytes / (1024.0 * 1024.0))
    }

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HonoursTopBar(title = "সেটিংস ও আপডেট", subtitle = "Preferences & App Updates", onBackClick = onBack)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SoftGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(title = "অ্যাপ থিম (Theme Mode)")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppThemeMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = themeMode == mode,
                                        onClick = { onThemeModeChange(mode) },
                                        label = { Text(mode.label) }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SoftGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(title = "ভাষার পছন্দ (Language)")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = languagePref == "bn_en", onClick = { onLanguageChange("bn_en") }, label = { Text("বাংলা + English") })
                                FilterChip(selected = languagePref == "bn", onClick = { onLanguageChange("bn") }, label = { Text("বাংলা") })
                                FilterChip(selected = languagePref == "en", onClick = { onLanguageChange("en") }, label = { Text("English") })
                            }
                        }
                    }
                }

                item {
                    SoftGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_notifications_card"),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                SectionHeader(title = "Notification & Cloud Sync Preferences")
                            }
                            SettingsToggleRow("Study & Typing Streak Reminders", notifStudyReminders, onToggleNotifStudyReminders, "settings_toggle_study_reminders")
                            SettingsToggleRow("Job Circular Alerts", notifJobAlerts, onToggleNotifJobAlerts, "settings_toggle_job_alerts")
                            SettingsToggleRow("App Update Announcements", notifAppUpdates, onToggleNotifAppUpdates, "settings_toggle_app_updates")
                            HorizontalDivider()
                            SettingsToggleRow("Cloud Learning Progress Sync", cloudSyncEnabled, onToggleCloudSync, "settings_toggle_cloud_sync")
                        }
                    }
                }

                item {
                    SoftGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 2.dp
                    ) {
                        ProfileActionRow(
                            icon = Icons.Default.Shield,
                            title = "Privacy & Data Center",
                            subtitle = "Manage AI Memory, Policies, Terms, export JSON backup & account",
                            testTag = "settings_privacy_row",
                            onClick = onOpenPrivacyCenter
                        )
                    }
                }

                item {
                    SoftGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(title = "অফলাইন PDF ক্যাশ")
                            Text(
                                text = "${offlineFiles.size}টি PDF অফলাইনে সংরক্ষিত ($totalMb)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    SoftGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        tinted = true,
                        elevation = 2.dp
                    ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "অ্যাপ আপডেট চেকার",
                            subtitle = "Current Version: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                        )
                        Button(
                            onClick = onCheckUpdates,
                            enabled = updateState !is UiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("check_updates_button")
                        ) {
                            if (updateState is UiState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Checking...")
                            } else {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("নতুন আপডেট যাচাই করুন")
                            }
                        }

                        when (updateState) {
                            is UiState.Success -> {
                                val info = updateState.data
                                Surface(
                                    color = if (info.updateAvailable) MaterialTheme.colorScheme.primaryContainer else Emerald600.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald600, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = if (info.updateAvailable) {
                                                    "New Update Available: v${info.latestVersionName}"
                                                } else {
                                                    "আপনি সর্বশেষ সংস্করণ (v${info.currentVersionName}) ব্যবহার করছেন।"
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (info.releaseNotes.isNotBlank()) {
                                            Text(info.releaseNotes, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Text(
                                            text = "Source: ${info.sourceLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (info.updateAvailable) {
                                             Button(
                                                 onClick = {
                                                     com.example.core.UpdateChecker.enqueueApkViaSystemDownloadManager(
                                                         context = context,
                                                         url = info.downloadUrl,
                                                         versionName = info.latestVersionName
                                                     )
                                                 },
                                                 modifier = Modifier.fillMaxWidth()
                                             ) {
                                                 Icon(Icons.Default.Download, contentDescription = null)
                                                 Spacer(modifier = Modifier.width(6.dp))
                                                 Text("সরাসরি ফোনে APK সেভ করুন (v${info.latestVersionName})")
                                             }
                                             OutlinedButton(
                                                 onClick = {
                                                     com.example.core.UpdateChecker.openApkDownloadExternally(
                                                         context = context,
                                                         url = info.downloadUrl
                                                     )
                                                 },
                                                 modifier = Modifier.fillMaxWidth()
                                             ) {
                                                 Icon(Icons.Default.OpenInBrowser, contentDescription = null)
                                                 Spacer(modifier = Modifier.width(6.dp))
                                                 Text("Chrome ব্রাউজার দিয়ে খুলুন")
                                             }
                                         }
                                     }
                                 }
                            }
                            is UiState.Error -> {
                                ErrorStateCard(message = updateState.message, onRetry = onCheckUpdates)
                            }
                            else -> Unit
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Xiaomi/MIUI ফোনে 'packageInfo is null (33)' এড়াতে:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "• সরাসরি ফোনে APK সেভ করে ফোনের File Manager > Download ফোল্ডার থেকে ইনস্টল করুন (Chrome এর ভিতর থেকে ইনস্টল করলে MIUI অনেক সময় ব্লক করে)।\n• এরপরও সমস্যা হলে Settings > Apps > Manage apps > Show all apps > Package Installer > Clear Data দিয়ে আবার চেষ্টা করুন।",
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
    }
}

@Composable
fun AboutDeveloperScreen(
    onBack: () -> Unit,
    developerProfile: DeveloperProfileConfig = DeveloperProfileConfig(),
    appBranding: AppBrandingConfig = AppBrandingConfig()
) {
    val context = LocalContext.current
    val resolvedAppName = appBranding.appName.ifBlank { "Solución" }
    val resolvedTagline = appBranding.appTagline.ifBlank { "Learn • Solve • Excel" }

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HonoursTopBar(title = "ডেভেলপার ও অ্যাপ পরিচিতি", subtitle = resolvedAppName, onBackClick = onBack)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SoftGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        tinted = true,
                        elevation = 3.dp
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        com.example.core.AppBrandLogoImage(
                            branding = appBranding,
                            contentDescription = "$resolvedAppName Emblem",
                            cornerRadius = 22.dp,
                            modifier = Modifier
                                .size(88.dp)
                                .testTag("about_app_logo")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = resolvedAppName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("about_app_name")
                        )
                        Text(
                            text = resolvedTagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = developerProfile.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SoftGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(title = "Developer Information")
                        Text("Developer Name: ${developerProfile.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Department Focus: ${developerProfile.departmentFocus}", style = MaterialTheme.typography.bodySmall)
                        Text("App Version: v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${developerProfile.phone.trim()}")))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("developer_call_button")
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(developerProfile.phone, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${developerProfile.email.trim()}")).apply {
                                            putExtra(Intent.EXTRA_SUBJECT, "Solución — Feedback / Support")
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("developer_email_button")
                            ) {
                                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Email")
                            }
                        }
                        Text(
                            text = "Email: ${developerProfile.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (developerProfile.websiteUrl.isNotBlank()) {
                item {
                    SoftGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(title = "Official Web & Releases")
                            OutlinedButton(
                                onClick = {
                                    val safeUrl = com.example.core.AppSecurityGuard.sanitizeActionUri(developerProfile.websiteUrl)
                                    if (safeUrl != null) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Language, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(developerProfile.websiteLabel.ifBlank { "Official Website" })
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
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
