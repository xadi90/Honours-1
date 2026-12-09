package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AdminLockoutState
import com.example.core.ApkLinkVerification
import com.example.core.AppSecurityGuard
import com.example.core.CollegeImage
import com.example.core.UpdateChecker
import com.example.core.encodePickedImageToDataUri
import com.example.core.formatBlockRemainingTime
import com.example.data.catalog.AcademicSeedCatalog
import com.example.data.model.AdminLog
import com.example.data.model.AdminMember
import com.example.data.model.AdminUserUsageSummary
import com.example.data.model.AiRemoteConfig
import com.example.data.model.Announcement
import com.example.data.model.AppBrandingConfig
import com.example.data.model.AuthPolicyConfig
import com.example.data.model.Chapter
import com.example.data.model.ChatBlockStatus
import com.example.data.model.Department
import com.example.data.model.DeveloperProfileConfig
import com.example.data.model.LiveSportsChannelsConfig
import com.example.data.model.PdfResource
import com.example.data.model.StudyQuestion
import com.example.data.model.Subject
import com.example.data.model.UiState
import com.example.data.model.UserReport
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.SectionHeader
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AdminPasswordScreen(
    isBackendAdminAccount: Boolean,
    hasPinConfigured: Boolean?,
    lockoutState: AdminLockoutState,
    isVerifying: Boolean,
    authError: String?,
    onBack: () -> Unit,
    onRefreshStatus: () -> Unit,
    onVerifyPin: (String) -> Unit,
    onInitializePin: (String) -> Unit,
    onClearError: () -> Unit = {},
    isCollegeModerator: Boolean = false,
    onOpenCollegeModeratorEditor: () -> Unit = {}
) {
    var pinInput by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var resetMode by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val isSettingNewPin = (hasPinConfigured == false) || (isBackendAdminAccount && resetMode)

    LaunchedEffect(Unit) {
        onRefreshStatus()
    }

    LaunchedEffect(lockoutState.lockoutUntilMs) {
        while (lockoutState.lockoutUntilMs > System.currentTimeMillis()) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
        nowMs = System.currentTimeMillis()
    }

    val remainingLockoutSec = ((lockoutState.lockoutUntilMs - nowMs) / 1000L).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "কনটেন্ট ম্যানেজমেন্ট",
            subtitle = "Secure Admin Access Gate",
            onBackClick = onBack
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Admin Lock",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Text(
                        text = "অ্যাডমিনিস্ট্রেটর যাচাইকরণ",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (!isBackendAdminAccount && isCollegeModerator) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "আপনি সুজাত আলী অনার্স কলেজের অনুমোদিত মডারেটর। সরাসরি কলেজ ইন্টারফেস সাজাতে নিচের বাটনে চাপ দিন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Button(
                                    onClick = onOpenCollegeModeratorEditor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("moderator_open_college_editor_button")
                                ) {
                                    Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("সুজাত আলী কলেজ এডিটর খুলুন")
                                }
                            }
                        }
                    } else if (!isBackendAdminAccount) {
                        ErrorStateCard(
                            message = "এই Google অ্যাকাউন্টটি নির্ধারিত এডমিন তালিকাভুক্ত নয়। শুধুমাত্র অনুমোদিত এডমিন অ্যাকাউন্ট দিয়ে কনটেন্ট ম্যানেজমেন্ট ব্যবহার করা যাবে।"
                        )
                    } else if (isSettingNewPin) {
                        Text(
                            text = if (resetMode) {
                                "যাচাইকৃত অ্যাডমিন অ্যাকাউন্ট থেকে কমপক্ষে ৪ সংখ্যার নতুন অ্যাডমিন পাসওয়ার্ড সেট করুন।"
                            } else {
                                "প্রথমবার সেটআপ: কমপক্ষে ৪ সংখ্যার আপনার নিজের অ্যাডমিন পিন/পাসওয়ার্ড দিয়ে আনলক করুন।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "মাদার অ্যাডমিন / অনুমোদিত পূর্ণ-অ্যাক্সেস অ্যাডমিন হিসেবে কনটেন্ট ম্যানেজমেন্ট প্যানেলে প্রবেশ করতে অ্যাডমিন পাসওয়ার্ড লিখুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (remainingLockoutSec > 0) {
                        ErrorStateCard(message = "একাধিক ভুল প্রচেষ্টার কারণে লক করা হয়েছে। অপেক্ষা করুন: ${remainingLockoutSec}s")
                    } else if (!authError.isNullOrBlank()) {
                        ErrorStateCard(message = authError)
                    }

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = {
                            Text(if (isSettingNewPin) "নতুন অ্যাডমিন পাসওয়ার্ড (কমপক্ষে ৪ সংখ্যা)" else "অ্যাডমিন পাসওয়ার্ড")
                        },
                        singleLine = true,
                        visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        trailingIcon = {
                            IconButton(onClick = { showPin = !showPin }) {
                                Icon(
                                    imageVector = if (showPin) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )

                    Button(
                        onClick = {
                            if (isSettingNewPin) {
                                onInitializePin(pinInput.trim())
                            } else {
                                onVerifyPin(pinInput.trim())
                            }
                        },
                        enabled = !isVerifying && remainingLockoutSec == 0L &&
                            pinInput.trim().length >= (if (isSettingNewPin) 4 else 1) &&
                            isBackendAdminAccount,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("admin_unlock_button")
                    ) {
                        if (isVerifying) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("যাচাই করা হচ্ছে...")
                        } else {
                            Text(if (isSettingNewPin) "নতুন পিন সেট ও আনলক করুন" else "আনলক করুন")
                        }
                    }

                    if (isBackendAdminAccount && hasPinConfigured != false) {
                        TextButton(
                            onClick = {
                                resetMode = !resetMode
                                pinInput = ""
                                onClearError()
                            },
                            modifier = Modifier.testTag("admin_reset_pin_toggle")
                        ) {
                            Text(
                                if (resetMode) "আগের পাসওয়ার্ড দিয়ে আনলক করুন"
                                else "পাসওয়ার্ড ভুলে গেছেন? নতুন পাসওয়ার্ড সেট করুন"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    departmentsCount: Int,
    subjectsCount: Int,
    pdfsCount: Int,
    openReportsCount: Int,
    remoteConfig: AiRemoteConfig,
    adminLogs: List<AdminLog>,
    onBack: () -> Unit,
    onLockPanel: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveAiConfig: (AiRemoteConfig) -> Unit,
    onNavigatePdfUpload: () -> Unit,
    onNavigateContentEditor: () -> Unit,
    onNavigateAnnouncements: () -> Unit,
    onNavigateReports: () -> Unit,
    developerProfile: DeveloperProfileConfig = DeveloperProfileConfig(),
    onSaveDeveloperProfile: (DeveloperProfileConfig) -> Unit = {},
    pendingPurchasesCount: Int = 0,
    onNavigateAiLimits: () -> Unit = {},
    onNavigateCollegeEditor: () -> Unit = {},
    userUsageSummary: AdminUserUsageSummary = AdminUserUsageSummary(),
    onSeedAllPdfs: () -> Unit = {},
    authPolicy: AuthPolicyConfig = AuthPolicyConfig(),
    onSaveAuthPolicy: (AuthPolicyConfig) -> Unit = {},
    appVersionInfo: Map<String, Any?> = emptyMap(),
    apkVerification: UiState<ApkLinkVerification> = UiState.Idle,
    onVerifyApkUrl: (String) -> Unit = {},
    onToggleAppUpdateEnabled: (Boolean) -> Unit = {},
    onPublishAppUpdate: (Int, String, String, String, Boolean, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    isMotherAdmin: Boolean = false,
    currentAdminEmail: String = "",
    adminMembers: List<AdminMember> = emptyList(),
    onSaveAdminMember: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onDeleteAdminMember: (String) -> Unit = {},
    appBranding: AppBrandingConfig = AppBrandingConfig(),
    onSaveAppBranding: (AppBrandingConfig) -> Unit = {},
    onPublishFullAppUpdate: ((Int, String, String, String, Boolean, Boolean, Int, String, String, String) -> Unit)? = null,
    liveChannelsConfig: LiveSportsChannelsConfig = LiveSportsChannelsConfig(),
    onSaveLiveChannelsConfig: (LiveSportsChannelsConfig) -> Unit = {},
    onNavigateSmsManagement: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentAppCode = com.example.BuildConfig.VERSION_CODE
    val savedCode = (appVersionInfo["versionCode"] as? Number)?.toInt() ?: (currentAppCode + 1)
    val savedName = (appVersionInfo["versionName"] as? String).orEmpty().ifBlank { "1.0.${savedCode}" }
    val savedUrl = (appVersionInfo["downloadUrl"] as? String).orEmpty().ifBlank { UpdateChecker.DEFAULT_RELEASE_APK_URL }
    val savedNotes = (appVersionInfo["releaseNotes"] as? String).orEmpty()
    val savedForce = appVersionInfo["forceUpdate"] as? Boolean ?: false
    val savedUpdateEnabled = appVersionInfo["updateEnabled"] as? Boolean ?: true
    val savedMinSupportedCode = ((appVersionInfo["minSupportedVersionCode"] as? Number)?.toInt() ?: 1).coerceAtLeast(1)
    val savedWebsiteApkUrl = (appVersionInfo["websiteApkUrl"] as? String).orEmpty()
    val savedPlayStoreUrl = (appVersionInfo["playStoreUrl"] as? String).orEmpty()
    val savedSha256Checksum = (appVersionInfo["sha256Checksum"] as? String).orEmpty()

    var updateCodeInput by remember(savedCode) { mutableStateOf(savedCode.toString()) }
    var updateNameInput by remember(savedName) { mutableStateOf(savedName) }
    var updateUrlInput by remember(savedUrl) { mutableStateOf(savedUrl) }
    var updateNotesInput by remember(savedNotes) { mutableStateOf(savedNotes) }
    var forceUpdateInput by remember(savedForce) { mutableStateOf(savedForce) }
    var updateEnabledInput by remember(savedUpdateEnabled) { mutableStateOf(savedUpdateEnabled) }
    var updateMinCodeInput by remember(savedMinSupportedCode) { mutableStateOf(savedMinSupportedCode.toString()) }
    var updateWebsiteApkInput by remember(savedWebsiteApkUrl) { mutableStateOf(savedWebsiteApkUrl) }
    var updatePlayStoreInput by remember(savedPlayStoreUrl) { mutableStateOf(savedPlayStoreUrl) }
    var updateSha256Input by remember(savedSha256Checksum) { mutableStateOf(savedSha256Checksum) }

    var modelName by remember(remoteConfig.modelName) { mutableStateOf(remoteConfig.modelName) }
    var sysInstructions by remember(remoteConfig.systemInstructions) { mutableStateOf(remoteConfig.systemInstructions) }
    var maintenanceMode by remember(remoteConfig.maintenanceMode) { mutableStateOf(remoteConfig.maintenanceMode) }
    var maintenanceMsg by remember(remoteConfig.maintenanceMessage) { mutableStateOf(remoteConfig.maintenanceMessage) }
    var allowUserModelSwitch by remember(remoteConfig.allowUserModelSwitch) { mutableStateOf(remoteConfig.allowUserModelSwitch) }
    var externalGatewayLabel by remember(remoteConfig.externalGatewayLabel) { mutableStateOf(remoteConfig.externalGatewayLabel) }
    var externalGatewayModel by remember(remoteConfig.externalGatewayModel) { mutableStateOf(remoteConfig.externalGatewayModel) }
    var externalGatewayUrl by remember(remoteConfig.externalGatewayUrl) { mutableStateOf(remoteConfig.externalGatewayUrl) }

    var showUserDirectory by remember { mutableStateOf(false) }
    var userSearchQuery by remember { mutableStateOf("") }
    var showEmailJsConfig by remember { mutableStateOf(false) }
    var emailJsServiceId by remember(authPolicy.emailJsServiceId) { mutableStateOf(authPolicy.emailJsServiceId) }
    var emailJsTemplateId by remember(authPolicy.emailJsTemplateId) { mutableStateOf(authPolicy.emailJsTemplateId) }
    var emailJsPublicKey by remember(authPolicy.emailJsPublicKey) { mutableStateOf(authPolicy.emailJsPublicKey) }

    var devName by remember(developerProfile.name) { mutableStateOf(developerProfile.name) }
    var devTagline by remember(developerProfile.tagline) { mutableStateOf(developerProfile.tagline) }
    var devDeptFocus by remember(developerProfile.departmentFocus) { mutableStateOf(developerProfile.departmentFocus) }
    var devBio by remember(developerProfile.bio) { mutableStateOf(developerProfile.bio) }
    var devPhone by remember(developerProfile.phone) { mutableStateOf(developerProfile.phone) }
    var devEmail by remember(developerProfile.email) { mutableStateOf(developerProfile.email) }
    var devWebsiteUrl by remember(developerProfile.websiteUrl) { mutableStateOf(developerProfile.websiteUrl) }
    var devWebsiteLabel by remember(developerProfile.websiteLabel) { mutableStateOf(developerProfile.websiteLabel) }

    var brandAppName by remember(appBranding.appName) { mutableStateOf(appBranding.appName) }
    var brandTagline by remember(appBranding.appTagline) { mutableStateOf(appBranding.appTagline) }
    var brandLogoUrl by remember(appBranding.appLogoUrl) { mutableStateOf(appBranding.appLogoUrl) }
    var brandingImageError by remember { mutableStateOf<String?>(null) }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                brandingImageError = null
                encodePickedImageToDataUri(context, uri)
                    .onSuccess { dataUri -> brandLogoUrl = dataUri }
                    .onFailure { err -> brandingImageError = err.localizedMessage ?: "ছবি লোড করা যায়নি।" }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "Admin Dashboard",
            subtitle = if (isMotherAdmin) "মাদার অ্যাডমিন • Full Control" else "অনুমোদিত অ্যাডমিন • Full Access",
            onBackClick = onBack,
            actions = {
                IconButton(onClick = onLockPanel, modifier = Modifier.testTag("lock_admin_button")) {
                    Icon(Icons.Default.Lock, contentDescription = "Lock Admin Panel")
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .testTag("admin_dashboard_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminStatCard("বিভাগ", "$departmentsCount", Modifier.weight(1f))
                    AdminStatCard("বিষয়", "$subjectsCount", Modifier.weight(1f))
                    AdminStatCard("PDF", "$pdfsCount", Modifier.weight(1f))
                    AdminStatCard("রিপোর্ট", "$openReportsCount", Modifier.weight(1f))
                }
            }

            item {
                AdminTeamManagementCard(
                    isMotherAdmin = isMotherAdmin,
                    currentAdminEmail = currentAdminEmail,
                    adminMembers = adminMembers,
                    onSaveAdminMember = onSaveAdminMember,
                    onDeleteAdminMember = onDeleteAdminMember
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_user_usage_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.People, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            SectionHeader(
                                title = "অ্যাপ ব্যবহারকারী ও অ্যাক্টিভিটি পরিসংখ্যান",
                                subtitle = "রিয়েল-টাইম ব্যবহারকারীর সংখ্যা ও সক্রিয়তা"
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminStatCard(
                                label = "মোট ইউজার",
                                value = "${userUsageSummary.totalUsers}",
                                modifier = Modifier.weight(1f).testTag("admin_total_users_count")
                            )
                            AdminStatCard(
                                label = "আজ অ্যাক্টিভ",
                                value = "${userUsageSummary.activeTodayCount}",
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                label = "৭ দিনে অ্যাক্টিভ",
                                value = "${userUsageSummary.activeLast7DaysCount}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("নতুন ইউজার (৭ দিন)", style = MaterialTheme.typography.labelSmall)
                                    Text("+${userUsageSummary.newUsersLast7DaysCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("মোট AI সমাধান", style = MaterialTheme.typography.labelSmall)
                                    Text("${userUsageSummary.totalAiQueriesUsed}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (userUsageSummary.yearCounts.any { it.second > 0 }) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(userUsageSummary.yearCounts) { (yr, cnt) ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "${yr}ম/য় বর্ষ: $cnt জন",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (userUsageSummary.departmentCounts.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("জনপ্রিয় বিভাগ অনুযায়ী শিক্ষার্থী", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                userUsageSummary.departmentCounts.forEach { (deptName, cnt) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(deptName, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        Text("$cnt জন", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "জিরো-ট্রাস্ট প্রাইভেসি: ইউজারের নাম ও মেইল তালিকা শুধুমাত্র অনুমোদিত অ্যাডমিনরা দেখতে পারেন; ব্যক্তিগত নোট ও AI চ্যাট সম্পূর্ণ সুরক্ষিত।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { showUserDirectory = !showUserDirectory },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("admin_user_directory_toggle")
                        ) {
                            Icon(
                                imageVector = if (showUserDirectory) Icons.Default.VisibilityOff else Icons.Default.People,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (showUserDirectory) {
                                    "ইউজার তালিকা লুকান"
                                } else {
                                    "নিবন্ধিত ইউজার তালিকা (নাম ও মেইল • ${userUsageSummary.users.size} জন)"
                                }
                            )
                        }
                    }
                }
            }

            if (showUserDirectory) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = userSearchQuery,
                                onValueChange = { userSearchQuery = it },
                                label = { Text("নাম বা ইমেইল দিয়ে খুঁজুন") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_user_directory_search")
                            )
                            val filteredUsers = remember(userUsageSummary.users, userSearchQuery) {
                                val q = userSearchQuery.trim().lowercase()
                                if (q.isBlank()) userUsageSummary.users
                                else userUsageSummary.users.filter {
                                    it.displayName.lowercase().contains(q) ||
                                        it.email.lowercase().contains(q) ||
                                        it.selectedDepartmentName.lowercase().contains(q)
                                }
                            }
                            if (filteredUsers.isEmpty()) {
                                Text(
                                    text = "কোনো নিবন্ধিত ইউজার পাওয়া যায়নি।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_user_directory_list"),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    filteredUsers.take(100).forEach { entry ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = entry.displayName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = "AI: ${entry.aiUsageCount}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                Text(
                                                    text = entry.email.ifBlank { "ইমেইল পাওয়া যায়নি" },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${entry.selectedDepartmentName} • ${entry.selectedYear}ম/য় বর্ষ",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val normalizedEntryEmail = entry.email.trim().lowercase()
                                                val isAlreadyMother = normalizedEntryEmail == "xadiahmed7@gmail.com" ||
                                                    normalizedEntryEmail == "xadiahmed23@gmail.com"
                                                val isAlreadyActiveAdmin = adminMembers.any {
                                                    it.email.trim().lowercase() == normalizedEntryEmail && it.active
                                                }
                                                if (isMotherAdmin && normalizedEntryEmail.contains("@") && !isAlreadyMother && !isAlreadyActiveAdmin) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    OutlinedButton(
                                                        onClick = {
                                                            onSaveAdminMember(
                                                                normalizedEntryEmail,
                                                                entry.displayName.ifBlank { normalizedEntryEmail.substringBefore("@") },
                                                                "অ্যাপ থেকে পূর্ণ-অ্যাক্সেস অ্যাডমিন",
                                                                true
                                                            )
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("promote_user_admin_$normalizedEntryEmail")
                                                    ) {
                                                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("এডমিন বানান (সব অ্যাক্সেস)", style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (filteredUsers.size > 100) {
                                        Text(
                                            text = "প্রথম ১০০ জন ইউজার দেখানো হচ্ছে — বাকিদের দেখতে উপরে সার্চ করুন।",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                val safeUsers = userUsageSummary.totalUsers.coerceAtLeast(1)
                val engagementPct = if (userUsageSummary.totalUsers > 0) {
                    (userUsageSummary.activeLast7DaysCount * 100 / safeUsers).coerceIn(0, 100)
                } else 0
                val avgAiPerUser = if (userUsageSummary.totalUsers > 0) {
                    String.format("%.1f", userUsageSummary.totalAiQueriesUsed.toDouble() / safeUsers)
                } else "0.0"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                            .testTag("admin_analytics_kpis_row"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminStatCard(
                            label = "৭-দিনের সক্রিয়তা",
                            value = "$engagementPct%",
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            label = "গড় AI / ইউজার",
                            value = avgAiPerUser,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            label = "আপডেট স্ট্যাটাস",
                            value = if (savedUpdateEnabled) "সক্রিয়" else "বন্ধ",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "লগইনে ৫ সংখ্যার ইমেইল ভেরিফিকেশন কোড",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "চালু থাকলে প্রতিবার নতুন লগইনের সময় ইউজারের ইমেইলে ৫ সংখ্যার OTP কোড যাবে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = authPolicy.requireEmailOtp,
                                onCheckedChange = { enabled ->
                                    onSaveAuthPolicy(
                                        authPolicy.copy(
                                            requireEmailOtp = enabled,
                                            emailJsServiceId = emailJsServiceId.trim(),
                                            emailJsTemplateId = emailJsTemplateId.trim(),
                                            emailJsPublicKey = emailJsPublicKey.trim()
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("admin_email_otp_policy_switch")
                            )
                        }
                        Text(
                            text = if (authPolicy.hasEmailJsConfigured) {
                                "স্ট্যাটাস: EmailJS সংযুক্ত আছে — ৫ সংখ্যার ইমেইল OTP সরাসরি কাজ করবে।"
                            } else {
                                "টিপস: সার্ভার/Cloud Function ছাড়াই ৫ সংখ্যার ইমেইল কোড চালু করতে নিচে ফ্রি EmailJS আইডি যুক্ত করুন।"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (authPolicy.hasEmailJsConfigured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { showEmailJsConfig = !showEmailJsConfig },
                            modifier = Modifier.testTag("admin_emailjs_toggle")
                        ) {
                            Text(
                                if (showEmailJsConfig) "EmailJS সেটআপ লুকান"
                                else "EmailJS ফ্রি সেটআপ (ক্লাউড ফাংশন ছাড়াই OTP)"
                            )
                        }
                        if (showEmailJsConfig) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "emailjs.com-এ ফ্রি অ্যাকাউন্ট খুলে Gmail কানেক্ট করুন এবং টেমপ্লেটে {{to_email}} ও {{otp_code}} ব্যবহার করে নিচের ৩টি তথ্য দিন:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedTextField(
                                        value = emailJsServiceId,
                                        onValueChange = { emailJsServiceId = it },
                                        label = { Text("EmailJS Service ID") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("admin_emailjs_service_input")
                                    )
                                    OutlinedTextField(
                                        value = emailJsTemplateId,
                                        onValueChange = { emailJsTemplateId = it },
                                        label = { Text("EmailJS Template ID") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("admin_emailjs_template_input")
                                    )
                                    OutlinedTextField(
                                        value = emailJsPublicKey,
                                        onValueChange = { emailJsPublicKey = it },
                                        label = { Text("EmailJS Public Key") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("admin_emailjs_key_input")
                                    )
                                    Button(
                                        onClick = {
                                            onSaveAuthPolicy(
                                                authPolicy.copy(
                                                    emailJsServiceId = emailJsServiceId.trim(),
                                                    emailJsTemplateId = emailJsTemplateId.trim(),
                                                    emailJsPublicKey = emailJsPublicKey.trim()
                                                )
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("admin_save_auth_policy_button")
                                    ) {
                                        Text("EmailJS সেটআপ সংরক্ষণ করুন")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "একাডেমিক ম্যানেজমেন্ট টুলস",
                            subtitle = "এখানে আপডেট করা সকল বিভাগ, সিলেবাস, PDF ও নোটিশ সবার কাছে অটো সিঙ্ক হয়"
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminActionCard("PDF আপলোড", Icons.Default.CloudUpload, onNavigatePdfUpload, Modifier.weight(1f), "admin_nav_pdf_upload")
                            AdminActionCard("সিলেবাস ও প্রশ্ন", Icons.Default.School, onNavigateContentEditor, Modifier.weight(1f), "admin_nav_content_editor")
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminActionCard("ঘোষণা / নোটিশ", Icons.Default.Campaign, onNavigateAnnouncements, Modifier.weight(1f), "admin_nav_announcements")
                            AdminActionCard("ইউজার রিপোর্ট ($openReportsCount)", Icons.Default.Flag, onNavigateReports, Modifier.weight(1f), "admin_nav_reports")
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminActionCard(
                                "AI লিমিট ও পেমেন্ট ($pendingPurchasesCount)",
                                Icons.Default.Payments,
                                onNavigateAiLimits,
                                Modifier.weight(1f),
                                "admin_nav_ai_limits"
                            )
                            AdminActionCard(
                                "সুজাত আলী কলেজ সাজান",
                                Icons.Default.AccountBalance,
                                onNavigateCollegeEditor,
                                Modifier.weight(1f),
                                "admin_nav_college_editor"
                            )
                        }
                        AdminActionCard(
                            "SMS ও প্যাকেজ প্ল্যাটফর্ম ম্যানেজার",
                            Icons.Default.MarkEmailRead,
                            onNavigateSmsManagement,
                            Modifier.fillMaxWidth(),
                            "admin_nav_sms_management"
                        )
                        OutlinedButton(
                            onClick = onSeedCatalog,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("admin_seed_catalog_button")
                        ) {
                            Text("ডিফল্ট ২২টি বিভাগ ও প্রারম্ভিক সিলেবাস Firestore-এ প্রকাশ করুন")
                        }
                        OutlinedButton(
                            onClick = onSeedAllPdfs,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("admin_seed_all_pdfs_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("সকল বিষয়ের পিডিএফ (২২ বিভাগ) প্রকাশ করুন")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Firebase AI ও মাল্টি-মডেল কনফিগারেশন",
                            subtitle = "ডিফল্ট Gemini মডেল, ইউজার মডেল সুইচ এবং ঐচ্ছিক Admin HTTPS গেটওয়ে নিয়ন্ত্রণ করুন"
                        )
                        OutlinedTextField(
                            value = modelName,
                            onValueChange = { modelName = it },
                            label = { Text("Default Gemini Model ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    "gemini-4-hydrogen" to "Gemini 4 Hydrogen",
                                    "gemini-3.8-flash" to "Gemini 3.8 Flash",
                                    "gemini-3.5-flash-lite" to "Gemini 3.5 Lite",
                                    "gemini-4-argon" to "Gemini 4 Argon"
                                )
                            ) { (id, label) ->
                                FilterChip(
                                    selected = modelName == id,
                                    onClick = { modelName = id },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text("ইউজারকে AI মডেল বেছে নেওয়ার অনুমতি দিন", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "চালু থাকলে চ্যাট স্ক্রিন থেকে ইউজার দ্রুত/ডিপ মডেল সুইচ করতে পারবে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = allowUserModelSwitch, onCheckedChange = { allowUserModelSwitch = it })
                        }
                        OutlinedTextField(
                            value = sysInstructions,
                            onValueChange = { sysInstructions = it },
                            label = { Text("Custom AI System Instructions (ঐচ্ছিক)") },
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = externalGatewayLabel,
                            onValueChange = { externalGatewayLabel = it },
                            label = { Text("Admin HTTPS AI Gateway Label (ঐচ্ছিক)") },
                            placeholder = { Text("যেমন: Custom Cloud LLM") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = externalGatewayModel,
                            onValueChange = { externalGatewayModel = it },
                            label = { Text("Admin Gateway Model Name (ঐচ্ছিক)") },
                            placeholder = { Text("যেমন: gpt-4o-mini / claude-sonnet") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = externalGatewayUrl,
                            onValueChange = { externalGatewayUrl = it },
                            label = { Text("Admin HTTPS Gateway URL (ঐচ্ছিক, HTTPS only)") },
                            placeholder = { Text("https://your-secure-proxy.example.com/v1/chat") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("AI Maintenance Mode", style = MaterialTheme.typography.titleSmall)
                            Switch(checked = maintenanceMode, onCheckedChange = { maintenanceMode = it })
                        }
                        if (maintenanceMode) {
                            OutlinedTextField(
                                value = maintenanceMsg,
                                onValueChange = { maintenanceMsg = it },
                                label = { Text("Maintenance Message") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Button(
                            onClick = {
                                onSaveAiConfig(
                                    AiRemoteConfig(
                                        modelName = modelName.trim().ifBlank { "gemini-4-hydrogen" },
                                        systemInstructions = sysInstructions.trim(),
                                        maintenanceMode = maintenanceMode,
                                        maintenanceMessage = maintenanceMsg.trim(),
                                        allowUserModelSwitch = allowUserModelSwitch,
                                        externalGatewayUrl = externalGatewayUrl.trim(),
                                        externalGatewayLabel = externalGatewayLabel.trim(),
                                        externalGatewayModel = externalGatewayModel.trim()
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI কনফিগারেশন আপডেট করুন")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "ডেভেলপারের সকল তথ্য পরিবর্তন (Admin Only)",
                            subtitle = "শুধুমাত্র অ্যাডমিন এখান থেকে ডেভেলপারের নাম, নম্বর, ইমেইল, বায়ো ও ওয়েবসাইট পরিবর্তন করতে পারবেন; সাধারণ ইউজার পরিবর্তন করতে পারবে না।"
                        )
                        OutlinedTextField(
                            value = devName,
                            onValueChange = { devName = it },
                            label = { Text("ডেভেলপারের নাম (Developer Name)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = devTagline,
                            onValueChange = { devTagline = it },
                            label = { Text("প্রতিষ্ঠান / ট্যাগলাইন") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = devDeptFocus,
                            onValueChange = { devDeptFocus = it },
                            label = { Text("বিভাগ / ফোকাস") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = devPhone,
                            onValueChange = { devPhone = it },
                            label = { Text("ফোন নম্বর") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = devEmail,
                            onValueChange = { devEmail = it },
                            label = { Text("ইমেইল") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = devWebsiteUrl,
                            onValueChange = { devWebsiteUrl = it },
                            label = { Text("ওয়েবসাইট লিংক (URL)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = devWebsiteLabel,
                            onValueChange = { devWebsiteLabel = it },
                            label = { Text("ওয়েবসাইট বাটনের লেখা") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = devBio,
                            onValueChange = { devBio = it },
                            label = { Text("পরিচিতি / বায়ো") },
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveDeveloperProfile(
                                    DeveloperProfileConfig(
                                        name = devName.trim(),
                                        tagline = devTagline.trim(),
                                        departmentFocus = devDeptFocus.trim(),
                                        bio = devBio.trim(),
                                        phone = devPhone.trim(),
                                        email = devEmail.trim(),
                                        websiteUrl = devWebsiteUrl.trim(),
                                        websiteLabel = devWebsiteLabel.trim()
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("admin_save_developer_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ডেভেলপার তথ্য সংরক্ষণ করুন")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_app_branding_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "অ্যাপের নাম ও ছবি (লোগো) পরিবর্তন",
                            subtitle = "এখান থেকে অ্যাপের নাম, ট্যাগলাইন ও হেডার লোগো যেকোনো সময় পরিবর্তন করলে সব ইউজারের অ্যাপে লাইভ আপডেট হবে।"
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(64.dp)
                            ) {
                                if (brandLogoUrl.isNotBlank()) {
                                    CollegeImage(
                                        imageSource = brandLogoUrl,
                                        contentDescription = "App Logo Preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_solucion_logo),
                                        contentDescription = "Default App Logo",
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        logoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_pick_app_logo_button")
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ফোন থেকে লোগো ছবি বাছুন")
                                }
                                if (brandLogoUrl.isNotBlank()) {
                                    TextButton(
                                        onClick = { brandLogoUrl = "" },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("ডিফল্ট লোগোতে ফিরুন")
                                    }
                                }
                            }
                        }
                        if (!brandingImageError.isNullOrBlank()) {
                            ErrorStateCard(message = brandingImageError.orEmpty())
                        }
                        OutlinedTextField(
                            value = brandAppName,
                            onValueChange = { brandAppName = it },
                            label = { Text("অ্যাপের নাম (App Name) *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_app_name_input")
                        )
                        OutlinedTextField(
                            value = brandTagline,
                            onValueChange = { brandTagline = it },
                            label = { Text("ট্যাগলাইন / সাবটাইটেল") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_app_tagline_input")
                        )
                        OutlinedTextField(
                            value = if (brandLogoUrl.startsWith("data:image/")) "" else brandLogoUrl,
                            onValueChange = { brandLogoUrl = it },
                            label = { Text("অথবা লোগো ছবি HTTPS URL (ঐচ্ছিক)") },
                            placeholder = { Text("https://example.com/logo.png") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveAppBranding(
                                    AppBrandingConfig(
                                        appName = brandAppName.trim().ifBlank { "Solución" },
                                        appTagline = brandTagline.trim(),
                                        appLogoUrl = brandLogoUrl.trim()
                                    )
                                )
                            },
                            enabled = brandAppName.trim().isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("admin_save_branding_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("অ্যাপের নাম ও ছবি সংরক্ষণ করুন")
                        }
                        OutlinedButton(
                            onClick = {
                                val currentBrand = AppBrandingConfig(
                                    appName = brandAppName.trim().ifBlank { "Solución" },
                                    appTagline = brandTagline.trim(),
                                    appLogoUrl = brandLogoUrl.trim()
                                )
                                scope.launch {
                                    com.example.core.requestPinCustomBrandingShortcut(context, currentBrand)
                                        .onSuccess { msg -> brandingImageError = msg }
                                        .onFailure { err -> brandingImageError = err.localizedMessage ?: "শর্টকাট যোগ করা যায়নি।" }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("admin_pin_shortcut_button")
                        ) {
                            Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("হোম স্ক্রিনে কাস্টম নাম ও লোগো শর্টকাট যোগ করুন")
                        }
                        Text(
                            text = "টিপস: সেভ করলে অ্যাপের ভেতরের সব স্ক্রিন (হোম, ড্রয়ার, স্প্ল্যাশ, প্রোফাইল ও পরিচিতি) সাথে সাথে আপডেট হবে। ফোনের হোম স্ক্রিনে নতুন নাম-লোগোর আইকন পেতে উপরের শর্টকাট বাটনে চাপুন।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                AdminLiveChannelsCard(
                    config = liveChannelsConfig,
                    onSaveConfig = onSaveLiveChannelsConfig
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_app_update_publisher_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "অ্যাপ অটো-আপডেট ও ভার্সন প্রকাশ",
                            subtitle = "এখানে আপডেট ফিচার চালু/বন্ধ করতে এবং নতুন ভার্সন প্রকাশ করতে পারবেন।"
                        )
                        Surface(
                            color = if (updateEnabledInput) {
                                com.example.ui.theme.Emerald600.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = if (updateEnabledInput) {
                                            "আপডেট পপ-আপ ফিচার: চালু (ON)"
                                        } else {
                                            "আপডেট পপ-আপ ফিচার: বন্ধ (OFF)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (updateEnabledInput) {
                                            "ইউজাররা নতুন ভার্সন থাকলে আপডেট ডায়ালগ দেখতে পাবেন।"
                                        } else {
                                            "সকল ইউজারের অ্যাপ থেকে আপডেট ডায়ালগ সাথে সাথে বন্ধ থাকবে।"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = updateEnabledInput,
                                    onCheckedChange = { enabled ->
                                        updateEnabledInput = enabled
                                        onToggleAppUpdateEnabled(enabled)
                                    },
                                    modifier = Modifier.testTag("admin_update_enabled_switch")
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = updateCodeInput,
                                onValueChange = { updateCodeInput = it.filter(Char::isDigit) },
                                label = { Text("Version Code") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("admin_update_code_input")
                            )
                            OutlinedTextField(
                                value = updateNameInput,
                                onValueChange = { updateNameInput = it },
                                label = { Text("Version Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f).testTag("admin_update_name_input")
                            )
                        }
                        OutlinedTextField(
                            value = updateUrlInput,
                            onValueChange = { updateUrlInput = it },
                            label = { Text("Direct .apk Download URL (GitHub Release)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("admin_update_url_input")
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = updateMinCodeInput,
                                onValueChange = { updateMinCodeInput = it.filter(Char::isDigit) },
                                label = { Text("Min Supported Code") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("admin_update_min_supported_input")
                            )
                            OutlinedTextField(
                                value = updateSha256Input,
                                onValueChange = { updateSha256Input = it },
                                label = { Text("SHA-256 Checksum (ঐচ্ছিক)") },
                                singleLine = true,
                                modifier = Modifier.weight(1.6f).testTag("admin_update_sha256_input")
                            )
                        }
                        OutlinedTextField(
                            value = updateWebsiteApkInput,
                            onValueChange = { updateWebsiteApkInput = it },
                            label = { Text("Official Website APK URL (honourssolution.com, ঐচ্ছিক)") },
                            placeholder = { Text("https://honourssolution.com/downloads/Solucion.apk") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("admin_update_website_apk_input")
                        )
                        OutlinedTextField(
                            value = updatePlayStoreInput,
                            onValueChange = { updatePlayStoreInput = it },
                            label = { Text("Google Play Store URL (ঐচ্ছিক)") },
                            placeholder = { Text("https://play.google.com/store/apps/details?id=...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("admin_update_play_store_input")
                        )
                        OutlinedTextField(
                            value = updateNotesInput,
                            onValueChange = { updateNotesInput = it },
                            label = { Text("রিলিজ নোট / কী কী নতুন যুক্ত হয়েছে") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("admin_update_notes_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("বাধ্যতামূলক আপডেট (Force Update)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "চালু করলে বা বর্তমান ভার্সন Min Supported-এর নিচে থাকলে ডায়ালগ বন্ধ করা যাবে না।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = forceUpdateInput,
                                onCheckedChange = { forceUpdateInput = it },
                                modifier = Modifier.testTag("admin_force_update_switch")
                            )
                        }

                        if (apkVerification is UiState.Success) {
                            val check = apkVerification.data
                            Surface(
                                color = if (check.isValid) {
                                    com.example.ui.theme.Emerald600.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = check.diagnosticMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (check.isValid) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onVerifyApkUrl(updateUrlInput) },
                                enabled = apkVerification !is UiState.Loading,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_verify_apk_url_button")
                            ) {
                                if (apkVerification is UiState.Loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text("লিংক যাচাই", maxLines = 1)
                                }
                            }
                            Button(
                                onClick = {
                                    val code = updateCodeInput.toIntOrNull() ?: (currentAppCode + 1)
                                    val minCode = (updateMinCodeInput.toIntOrNull() ?: 1).coerceAtLeast(1)
                                    val fullCallback = onPublishFullAppUpdate
                                    if (fullCallback != null) {
                                        fullCallback(
                                            code,
                                            updateNameInput,
                                            updateUrlInput,
                                            updateNotesInput,
                                            forceUpdateInput,
                                            updateEnabledInput,
                                            minCode,
                                            updateWebsiteApkInput,
                                            updatePlayStoreInput,
                                            updateSha256Input
                                        )
                                    } else {
                                        onPublishAppUpdate(
                                            code,
                                            updateNameInput,
                                            updateUrlInput,
                                            updateNotesInput,
                                            forceUpdateInput,
                                            updateEnabledInput
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.4f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_publish_update_button")
                            ) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("আপডেট পুশ করুন", maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (adminLogs.isNotEmpty()) {
                item {
                    SectionHeader(title = "সাম্প্রতিক অ্যাডমিন লগ (${adminLogs.size})")
                }
                items(adminLogs.take(10), key = { it.id }) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(log.action, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(log.summary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTeamManagementCard(
    isMotherAdmin: Boolean,
    currentAdminEmail: String,
    adminMembers: List<AdminMember>,
    onSaveAdminMember: (String, String, String, Boolean) -> Unit,
    onDeleteAdminMember: (String) -> Unit
) {
    var newAdminEmail by remember { mutableStateOf("") }
    var newAdminName by remember { mutableStateOf("") }
    var newAdminNote by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_team_management_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                SectionHeader(
                    title = "অ্যাডমিন দল ও পূর্ণ অ্যাক্সেস নিয়ন্ত্রণ",
                    subtitle = "মাদার অ্যাডমিন (আপনি) যেকোনো Gmail-কে সব ফিচারের পূর্ণ অ্যাক্সেসসহ অ্যাডমিন বানাতে পারবেন"
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mother_admin_badge_card")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "মাদার অ্যাডমিন (স্থায়ী ও অপরিবর্তনীয়)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "xadiahmed7@gmail.com • সর্বোচ্চ নিয়ন্ত্রণ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "MOTHER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (isMotherAdmin) {
                OutlinedTextField(
                    value = newAdminEmail,
                    onValueChange = { newAdminEmail = it },
                    label = { Text("নতুন অ্যাডমিনের Gmail ঠিকানা *") },
                    placeholder = { Text("example@gmail.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_member_email_input")
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newAdminName,
                        onValueChange = { newAdminName = it },
                        label = { Text("নাম / পদবি") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_member_name_input")
                    )
                    OutlinedTextField(
                        value = newAdminNote,
                        onValueChange = { newAdminNote = it },
                        label = { Text("দায়িত্ব নোট (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_member_note_input")
                    )
                }
                Button(
                    onClick = {
                        onSaveAdminMember(
                            newAdminEmail.trim().lowercase(),
                            newAdminName.trim(),
                            newAdminNote.trim().ifBlank { "পূর্ণ অ্যাক্সেস অ্যাডমিন" },
                            true
                        )
                        newAdminEmail = ""
                        newAdminName = ""
                        newAdminNote = ""
                    },
                    enabled = newAdminEmail.trim().contains("@"),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("admin_member_add_button")
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("নতুন এডমিন এড করুন (সব অ্যাক্সেস)")
                }

                if (adminMembers.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                    Text(
                        text = "নিয়োগকৃত পূর্ণ-অ্যাক্সেস অ্যাডমিন তালিকা (${adminMembers.size} জন)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    adminMembers.forEach { member ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_member_card_${member.email}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = member.displayName.ifBlank { member.email.substringBefore("@") },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            color = if (member.active) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.errorContainer
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (member.active) "FULL ACCESS" else "PAUSED",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = member.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (member.note.isNotBlank()) {
                                        Text(
                                            text = member.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Switch(
                                    checked = member.active,
                                    onCheckedChange = { enabled ->
                                        onSaveAdminMember(
                                            member.email,
                                            member.displayName,
                                            member.note,
                                            enabled
                                        )
                                    },
                                    modifier = Modifier.testTag("toggle_admin_${member.email}")
                                )
                                IconButton(
                                    onClick = { onDeleteAdminMember(member.email) },
                                    modifier = Modifier.testTag("delete_admin_${member.email}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove admin ${member.email}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "এখনও অন্য কোনো অ্যাডমিন যোগ করা হয়নি। উপরে Gmail লিখে অথবা নিচের নিবন্ধিত ইউজার তালিকা থেকে ১-ট্যাপেই পূর্ণ-অ্যাক্সেস অ্যাডমিন যোগ করতে পারবেন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("appointed_admin_access_notice")
                ) {
                    Text(
                        text = "আপনি অনুমোদিত পূর্ণ-অ্যাক্সেস অ্যাডমিন (${currentAdminEmail.ifBlank { "Verified Admin" }})। আপনি অ্যাপের সকল কনটেন্ট, ইউজার ও সেটিংস পরিচালনা করতে পারবেন। তবে নতুন অ্যাডমিন যুক্ত বা বাতিল করার ক্ষমতা শুধুমাত্র মাদার অ্যাডমিন (xadiahmed7@gmail.com)-এর।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun AdminPdfUploadScreen(
    departments: List<Department>,
    pdfs: List<PdfResource>,
    onBack: () -> Unit,
    onUploadPdf: (PdfResource, Uri?) -> Unit,
    onDeletePdf: (String) -> Unit,
    uploadProgress: Int? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editingId by remember { mutableStateOf("") }
    var selectedDeptId by remember { mutableStateOf(departments.firstOrNull()?.id ?: "political_science") }
    var yearNumber by remember { mutableLongStateOf(1L) }
    var subjectName by remember { mutableStateOf("") }
    var courseCode by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var chapterCountInput by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AcademicSeedCatalog.pdfCategories.first()) }
    var description by remember { mutableStateOf("") }
    var pdfUrl by remember { mutableStateOf("") }
    var storagePath by remember { mutableStateOf("") }
    var localFileName by remember { mutableStateOf("") }
    var existingPageCount by remember { mutableLongStateOf(0L) }
    var existingFileSizeBytes by remember { mutableLongStateOf(0L) }
    var coverUrl by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("published") }
    var pickedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var pickedPdfName by remember { mutableStateOf("") }
    var pickedPdfSizeBytes by remember { mutableLongStateOf(0L) }
    var coverError by remember { mutableStateOf<String?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pickedPdfUri = uri
            val resolver = context.contentResolver
            runCatching {
                resolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME, android.provider.OpenableColumns.SIZE), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                            val sizeIdx = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                            pickedPdfName = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else "document.pdf"
                            pickedPdfSizeBytes = if (sizeIdx >= 0) cursor.getLong(sizeIdx) else 0L
                        }
                    }
            }
        }
    }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                coverError = null
                encodePickedImageToDataUri(context, uri)
                    .onSuccess { dataUri -> coverUrl = dataUri }
                    .onFailure { err -> coverError = err.localizedMessage ?: "কভার ছবি পড়া যায়নি।" }
            }
        }
    }

    val selectedDept = departments.firstOrNull { it.id == selectedDeptId }
    val requiresRealPdfForLive = category in setOf(
        "Book PDFs",
        "Previous-Year Question Papers",
        "Question & Answer PDF"
    ) && !editingId.startsWith("book_") && !editingId.startsWith("pdf_")
    val hasValidPdfSource = pickedPdfUri != null ||
        AppSecurityGuard.sanitizeHttpsUrl(pdfUrl) != null ||
        storagePath.isNotBlank()
    val sizeTooLarge = pickedPdfSizeBytes > 50L * 1024L * 1024L
    val sizeLargeWarning = pickedPdfSizeBytes > 25L * 1024L * 1024L && !sizeTooLarge
    val publishValidationBlocked = status == "published" && requiresRealPdfForLive && !hasValidPdfSource

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(title = "বই ও PDF আপলোড প্যানেল", subtitle = "Firebase Storage + Firestore Library", onBackClick = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = if (editingId.isBlank()) "নতুন বই / প্রশ্নপত্র PDF যোগ করুন" else "বই / PDF সম্পাদনা করুন")
                        Text("বিভাগ নির্বাচন করুন", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(departments, key = { it.id }) { dept ->
                                FilterChip(
                                    selected = selectedDeptId == dept.id,
                                    onClick = { selectedDeptId = dept.id },
                                    label = { Text(dept.nameBn) }
                                )
                            }
                        }
                        Text("অনার্স বর্ষ", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(1L, 2L, 3L, 4L)) { yr ->
                                FilterChip(selected = yearNumber == yr, onClick = { yearNumber = yr }, label = { Text("Year $yr") })
                            }
                        }
                        Text("ক্যাটাগরি", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AcademicSeedCatalog.pdfCategories) { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("বইয়ের বাংলা শিরোনাম *") },
                            modifier = Modifier.fillMaxWidth().testTag("admin_pdf_title_bn_input")
                        )
                        OutlinedTextField(
                            value = titleEn,
                            onValueChange = { titleEn = it },
                            label = { Text("ইংরেজি নাম (English Book Title)") },
                            modifier = Modifier.fillMaxWidth().testTag("admin_pdf_title_en_input")
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = subjectName,
                                onValueChange = { subjectName = it },
                                label = { Text("বিষয়ের নাম") },
                                modifier = Modifier.weight(1.4f)
                            )
                            OutlinedTextField(
                                value = courseCode,
                                onValueChange = { courseCode = it },
                                label = { Text("বিষয় কোড") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("admin_pdf_code_input")
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chapterCountInput,
                                onValueChange = { chapterCountInput = it.filter(Char::isDigit) },
                                label = { Text("অধ্যায় সংখ্যা (Chapter Count)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("admin_pdf_chapter_count_input")
                            )
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("বিবরণ / নোট") },
                                maxLines = 2,
                                modifier = Modifier.weight(1.4f)
                            )
                        }

                        // Cover preview & picker
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(width = 70.dp, height = 96.dp)
                            ) {
                                if (coverUrl.isNotBlank()) {
                                    CollegeImage(
                                        imageSource = coverUrl,
                                        contentDescription = "Book Cover Preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                        Icon(Icons.Default.Image, contentDescription = "No cover selected", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = if (coverUrl.startsWith("data:image/")) "গ্যালারি ছবি নির্বাচিত ✓" else coverUrl,
                                    onValueChange = { coverUrl = it },
                                    label = { Text("কভার ছবির HTTPS URL (ঐচ্ছিক)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        modifier = Modifier.weight(1f).testTag("admin_pick_pdf_cover_button")
                                    ) {
                                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("কভার ছবি বাছুন")
                                    }
                                    if (coverUrl.isNotBlank()) {
                                        TextButton(onClick = { coverUrl = "" }) { Text("মুছুন") }
                                    }
                                }
                            }
                        }
                        if (!coverError.isNullOrBlank()) {
                            ErrorStateCard(message = coverError.orEmpty())
                        }

                        OutlinedTextField(
                            value = pdfUrl,
                            onValueChange = { pdfUrl = it },
                            label = { Text("PDF HTTPS URL (অথবা নিচ থেকে ফাইল আপলোড করুন)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedButton(
                            onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("admin_pick_pdf_file_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                when {
                                    pickedPdfUri != null -> {
                                        val mb = String.format("%.2f MB", pickedPdfSizeBytes / (1024.0 * 1024.0))
                                        "নির্বাচিত: ${pickedPdfName.ifBlank { "book.pdf" }} ($mb) ✓"
                                    }
                                    storagePath.isNotBlank() -> "Storage PDF সংযুক্ত ✓ (নতুন ফাইল দিয়ে প্রতিস্থাপন করতে চাপুন)"
                                    else -> "ডিভাইস থেকে সম্পূর্ণ PDF ফাইল বাছুন (Firebase Storage)"
                                }
                            )
                        }

                        if (sizeTooLarge) {
                            ErrorStateCard(message = "ফাইলের সাইজ ৫০ MB-এর বেশি! দয়া করে ৫০ MB-এর কম সাইজের PDF দিন।")
                        } else if (sizeLargeWarning) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "সতর্কতা: ফাইলটি ২৫ MB-এর বড়। দ্রুত লোডিং ও Firebase Storage কোটা সাশ্রয়ের জন্য কমপ্রেসড PDF ব্যবহার করা ভালো।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        if (uploadProgress != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = { (uploadProgress / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_pdf_upload_progress")
                                )
                                Text(
                                    text = "Firebase Storage-এ PDF আপলোড হচ্ছে: $uploadProgress%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (publishValidationBlocked) {
                            ErrorStateCard(
                                message = "বই বা প্রশ্নপত্র 'Published' করতে হলে অবশ্যই ডিভাইস থেকে সম্পূর্ণ PDF আপলোড করুন অথবা https:// PDF লিংক দিন।"
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = status == "published", onClick = { status = "published" }, label = { Text("Published") })
                            FilterChip(selected = status == "draft", onClick = { status = "draft" }, label = { Text("Draft") })
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (editingId.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        editingId = ""; title = ""; titleEn = ""; subjectName = ""; courseCode = ""
                                        chapterCountInput = ""; description = ""; pdfUrl = ""; storagePath = ""
                                        localFileName = ""; existingPageCount = 0L; existingFileSizeBytes = 0L
                                        coverUrl = ""; pickedPdfUri = null; pickedPdfName = ""; pickedPdfSizeBytes = 0L
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("বাতিল") }
                            }
                            Button(
                                onClick = {
                                    val finalSubject = subjectName.trim().ifBlank { title.trim() }
                                    onUploadPdf(
                                        PdfResource(
                                            id = editingId,
                                            departmentId = selectedDeptId,
                                            departmentName = selectedDept?.nameBn ?: selectedDeptId,
                                            yearNumber = yearNumber,
                                            subjectName = finalSubject,
                                            courseCode = courseCode.trim(),
                                            title = title.trim(),
                                            category = category,
                                            description = description.trim(),
                                            pdfUrl = pdfUrl.trim(),
                                            localFileName = localFileName,
                                            coverImageUrl = coverUrl.trim(),
                                            pageCount = existingPageCount,
                                            fileSizeBytes = existingFileSizeBytes,
                                            status = status,
                                            titleEn = titleEn.trim(),
                                            storagePath = storagePath.trim(),
                                            chapterCount = chapterCountInput.toLongOrNull() ?: 0L
                                        ),
                                        pickedPdfUri
                                    )
                                    editingId = ""
                                    title = ""
                                    titleEn = ""
                                    subjectName = ""
                                    courseCode = ""
                                    chapterCountInput = ""
                                    description = ""
                                    pdfUrl = ""
                                    storagePath = ""
                                    localFileName = ""
                                    existingPageCount = 0L
                                    existingFileSizeBytes = 0L
                                    coverUrl = ""
                                    pickedPdfUri = null
                                    pickedPdfName = ""
                                    pickedPdfSizeBytes = 0L
                                },
                                enabled = title.isNotBlank() && uploadProgress == null && !sizeTooLarge && !publishValidationBlocked,
                                modifier = Modifier
                                    .weight(1.8f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_save_pdf_button")
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (status == "published") "সংরক্ষণ ও প্রকাশ করুন" else "ড্রাফট হিসেবে সংরক্ষণ করুন")
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "বিদ্যমান বই ও PDF তালিকা (${pdfs.size})")
            }

            items(pdfs, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (item.coverImageUrl.isNotBlank()) {
                            CollegeImage(
                                imageSource = item.coverImageUrl,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(width = 44.dp, height = 60.dp).clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                                Surface(
                                    color = if (item.status == "published") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (item.status == "published") "LIVE" else "DRAFT",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (item.titleEn.isNotBlank()) {
                                Text(
                                    text = item.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${item.departmentName} • Year ${item.yearNumber} • ${item.category}" +
                                    (if (item.courseCode.isNotBlank()) " • কোড: ${item.courseCode}" else "") +
                                    (if (item.chapterCount > 0) " • ${item.chapterCount} অধ্যায়" else ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            editingId = item.id
                            selectedDeptId = item.departmentId
                            yearNumber = item.yearNumber
                            subjectName = item.subjectName
                            courseCode = item.courseCode
                            title = item.title
                            titleEn = item.titleEn
                            chapterCountInput = if (item.chapterCount > 0L) item.chapterCount.toString() else ""
                            category = item.category
                            description = item.description
                            pdfUrl = item.pdfUrl
                            storagePath = item.storagePath
                            localFileName = item.localFileName
                            existingPageCount = item.pageCount
                            existingFileSizeBytes = item.fileSizeBytes
                            coverUrl = item.coverImageUrl
                            status = item.status
                            pickedPdfUri = null
                            pickedPdfName = ""
                            pickedPdfSizeBytes = 0L
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit PDF")
                        }
                        IconButton(onClick = { onDeletePdf(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete PDF")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminContentEditorScreen(
    departments: List<Department>,
    subjects: List<Subject>,
    chapters: List<Chapter>,
    questions: List<StudyQuestion>,
    onBack: () -> Unit,
    onSaveDepartment: (Department) -> Unit,
    onDeleteDepartment: (String) -> Unit,
    onSaveSubject: (Subject) -> Unit,
    onDeleteSubject: (String) -> Unit,
    onSaveChapter: (Chapter) -> Unit,
    onSaveQuestion: (StudyQuestion) -> Unit,
    onDeleteChapter: (String) -> Unit = {},
    onDeleteQuestion: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("বিভাগ", "বিষয়", "অধ্যায়", "প্রশ্ন ও MCQ")

    // Tab 0 state
    var editingDeptId by remember { mutableStateOf("") }
    var deptNameBn by remember { mutableStateOf("") }
    var deptNameEn by remember { mutableStateOf("") }
    var deptCode by remember { mutableStateOf("") }
    var deptDesc by remember { mutableStateOf("") }
    var deptStatus by remember { mutableStateOf("published") }

    // Tab 1 state
    var editingSubjectId by remember { mutableStateOf("") }
    var subjDeptId by remember { mutableStateOf(departments.firstOrNull()?.id ?: "political_science") }
    var subjYear by remember { mutableLongStateOf(1L) }
    var subjCourseCode by remember { mutableStateOf("") }
    var subjTitleBn by remember { mutableStateOf("") }
    var subjTitleEn by remember { mutableStateOf("") }
    var subjNote by remember { mutableStateOf("") }
    var subjStatus by remember { mutableStateOf("published") }

    // Tab 2 state
    var editingChapterId by remember { mutableStateOf("") }
    var chapSubjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "") }
    var chapNum by remember { mutableStateOf("1") }
    var chapTitleBn by remember { mutableStateOf("") }
    var chapSummary by remember { mutableStateOf("") }
    var chapDefinitions by remember { mutableStateOf("") }
    var chapShortQ by remember { mutableStateOf("") }
    var chapBroadQ by remember { mutableStateOf("") }
    var chapStatus by remember { mutableStateOf("published") }

    // Tab 3 state
    var editingQuestionId by remember { mutableStateOf("") }
    var qDeptId by remember { mutableStateOf(departments.firstOrNull()?.id ?: "political_science") }
    var qType by remember { mutableStateOf("previous_year") }
    var qYear by remember { mutableLongStateOf(1L) }
    var qSubjectName by remember { mutableStateOf("রাজনৈতিক তত্ত্ব পরিচিতি") }
    var qExamYear by remember { mutableStateOf("2024") }
    var qPrompt by remember { mutableStateOf("") }
    var qAnswerText by remember { mutableStateOf("") }
    var qOptA by remember { mutableStateOf("") }
    var qOptB by remember { mutableStateOf("") }
    var qOptC by remember { mutableStateOf("") }
    var qOptD by remember { mutableStateOf("") }
    var qCorrectIdx by remember { mutableIntStateOf(0) }
    var qStatus by remember { mutableStateOf("published") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(title = "সিলেবাস ও কনটেন্ট এডিটর", subtitle = "Auto-Sync NU Curriculum CRUD", onBackClick = onBack)
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(label) })
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_live_sync_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "অটো-সিঙ্ক চালু: এখানে যেকোনো পরিবর্তন সেভ করলে সকল শিক্ষার্থীর অ্যাপে রিয়েল-টাইমে আপডেট হয়ে যাবে।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionHeader(title = if (editingDeptId.isBlank()) "নতুন বিভাগ যুক্ত করুন" else "বিভাগ সম্পাদনা করুন")
                                OutlinedTextField(value = deptNameBn, onValueChange = { deptNameBn = it }, label = { Text("বিভাগের বাংলা নাম *") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = deptNameEn, onValueChange = { deptNameEn = it }, label = { Text("English Name") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = deptCode, onValueChange = { deptCode = it }, label = { Text("Short Code (e.g., SOC)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = deptDesc, onValueChange = { deptDesc = it }, label = { Text("বিবরণ") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = deptStatus == "published", onClick = { deptStatus = "published" }, label = { Text("Published (Live)") })
                                    FilterChip(selected = deptStatus == "draft", onClick = { deptStatus = "draft" }, label = { Text("Draft (Hidden)") })
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    if (editingDeptId.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                editingDeptId = ""; deptNameBn = ""; deptNameEn = ""; deptCode = ""; deptDesc = ""; deptStatus = "published"
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("বাতিল") }
                                    }
                                    Button(
                                        onClick = {
                                            val computedId = editingDeptId.ifBlank {
                                                deptNameEn.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                                            }
                                            val existingOrder = departments.firstOrNull { it.id == computedId }?.sortOrder
                                            val existingStructured = departments.firstOrNull { it.id == computedId }?.hasStructuredSolution ?: false
                                            onSaveDepartment(
                                                Department(
                                                    id = computedId,
                                                    nameBn = deptNameBn.trim(),
                                                    nameEn = deptNameEn.trim(),
                                                    code = deptCode.trim(),
                                                    description = deptDesc.trim(),
                                                    hasStructuredSolution = existingStructured,
                                                    sortOrder = existingOrder ?: (departments.size + 1).toLong(),
                                                    status = deptStatus
                                                )
                                            )
                                            editingDeptId = ""; deptNameBn = ""; deptNameEn = ""; deptCode = ""; deptDesc = ""; deptStatus = "published"
                                        },
                                        enabled = deptNameBn.isNotBlank(),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (editingDeptId.isBlank()) "বিভাগ প্রকাশ করুন" else "আপডেট ও সিঙ্ক করুন")
                                    }
                                }
                            }
                        }
                    }

                    items(departments, key = { it.id }) { dept ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${dept.nameBn} (${dept.nameEn})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                                        Surface(
                                            color = if (dept.status == "published") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(if (dept.status == "published") "LIVE" else "DRAFT", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    Text(dept.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    editingDeptId = dept.id
                                    deptNameBn = dept.nameBn
                                    deptNameEn = dept.nameEn
                                    deptCode = dept.code
                                    deptDesc = dept.description
                                    deptStatus = dept.status
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit department")
                                }
                                IconButton(onClick = { onDeleteDepartment(dept.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete department")
                                }
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionHeader(title = if (editingSubjectId.isBlank()) "নতুন বিষয় / কোর্স যুক্ত করুন" else "বিষয় / কোর্স সম্পাদনা করুন")
                                Text("বিভাগ নির্বাচন করুন", style = MaterialTheme.typography.labelMedium)
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.testTag("admin_subject_dept_picker")
                                ) {
                                    items(departments, key = { it.id }) { dept ->
                                        FilterChip(
                                            selected = subjDeptId == dept.id,
                                            onClick = { subjDeptId = dept.id },
                                            label = { Text(dept.nameBn) }
                                        )
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(1L, 2L, 3L, 4L)) { yr ->
                                        FilterChip(selected = subjYear == yr, onClick = { subjYear = yr }, label = { Text("Year $yr") })
                                    }
                                }
                                OutlinedTextField(value = subjCourseCode, onValueChange = { subjCourseCode = it }, label = { Text("NU Course Code *") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = subjTitleBn, onValueChange = { subjTitleBn = it }, label = { Text("বাংলা শিরোনাম *") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = subjTitleEn, onValueChange = { subjTitleEn = it }, label = { Text("English Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = subjNote, onValueChange = { subjNote = it }, label = { Text("Syllabus Note") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = subjStatus == "published", onClick = { subjStatus = "published" }, label = { Text("Published (Live)") })
                                    FilterChip(selected = subjStatus == "draft", onClick = { subjStatus = "draft" }, label = { Text("Draft (Hidden)") })
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    if (editingSubjectId.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                editingSubjectId = ""; subjCourseCode = ""; subjTitleBn = ""; subjTitleEn = ""; subjNote = ""; subjStatus = "published"
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("বাতিল") }
                                    }
                                    Button(
                                        onClick = {
                                            onSaveSubject(
                                                Subject(
                                                    id = editingSubjectId,
                                                    departmentId = subjDeptId,
                                                    yearNumber = subjYear,
                                                    courseCode = subjCourseCode.trim(),
                                                    titleBn = subjTitleBn.trim(),
                                                    titleEn = subjTitleEn.trim(),
                                                    syllabusNote = subjNote.trim(),
                                                    status = subjStatus
                                                )
                                            )
                                            editingSubjectId = ""; subjCourseCode = ""; subjTitleBn = ""; subjTitleEn = ""; subjNote = ""; subjStatus = "published"
                                        },
                                        enabled = subjCourseCode.isNotBlank() && subjTitleBn.isNotBlank(),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (editingSubjectId.isBlank()) "বিষয় প্রকাশ করুন" else "আপডেট ও সিঙ্ক করুন")
                                    }
                                }
                            }
                        }
                    }
                    items(subjects, key = { it.id }) { subj ->
                        val deptName = departments.firstOrNull { it.id == subj.departmentId }?.nameBn ?: subj.departmentId
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${subj.courseCode} • ${subj.titleBn}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                                        Surface(
                                            color = if (subj.status == "published") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(if (subj.status == "published") "LIVE" else "DRAFT", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    Text("$deptName • অনার্স ${subj.yearNumber} বর্ষ • ${subj.titleEn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    editingSubjectId = subj.id
                                    subjDeptId = subj.departmentId.ifBlank { "political_science" }
                                    subjYear = subj.yearNumber
                                    subjCourseCode = subj.courseCode
                                    subjTitleBn = subj.titleBn
                                    subjTitleEn = subj.titleEn
                                    subjNote = subj.syllabusNote
                                    subjStatus = subj.status
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit subject")
                                }
                                IconButton(onClick = { onDeleteSubject(subj.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete subject")
                                }
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionHeader(title = if (editingChapterId.isBlank()) "অধ্যায় ও পাঠ্য বিষয়বস্তু যুক্ত করুন" else "অধ্যায় সম্পাদনা করুন")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(subjects, key = { it.id }) { subj ->
                                        FilterChip(selected = chapSubjectId == subj.id, onClick = { chapSubjectId = subj.id }, label = { Text("${subj.courseCode} (${subj.titleBn.take(14)})") })
                                    }
                                }
                                OutlinedTextField(value = chapNum, onValueChange = { chapNum = it }, label = { Text("Chapter Number") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chapTitleBn, onValueChange = { chapTitleBn = it }, label = { Text("অধ্যায়ের নাম *") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chapSummary, onValueChange = { chapSummary = it }, label = { Text("অধ্যায়ের সারসংক্ষেপ") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chapDefinitions, onValueChange = { chapDefinitions = it }, label = { Text("গুরুত্বপূর্ণ সংজ্ঞা") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chapShortQ, onValueChange = { chapShortQ = it }, label = { Text("সংক্ষিপ্ত প্রশ্ন ও উত্তর") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chapBroadQ, onValueChange = { chapBroadQ = it }, label = { Text("রচনামূলক প্রশ্ন ও উত্তর") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = chapStatus == "published", onClick = { chapStatus = "published" }, label = { Text("Published (Live)") })
                                    FilterChip(selected = chapStatus == "draft", onClick = { chapStatus = "draft" }, label = { Text("Draft (Hidden)") })
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    if (editingChapterId.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                editingChapterId = ""; chapTitleBn = ""; chapSummary = ""; chapDefinitions = ""; chapShortQ = ""; chapBroadQ = ""; chapStatus = "published"
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("বাতিল") }
                                    }
                                    Button(
                                        onClick = {
                                            val subj = subjects.firstOrNull { it.id == chapSubjectId }
                                            onSaveChapter(
                                                Chapter(
                                                    id = editingChapterId,
                                                    subjectId = chapSubjectId,
                                                    yearNumber = subj?.yearNumber ?: 1L,
                                                    chapterNumber = chapNum.toLongOrNull() ?: 1L,
                                                    titleBn = chapTitleBn.trim(),
                                                    summary = chapSummary.trim(),
                                                    definitions = chapDefinitions.trim(),
                                                    shortQuestions = chapShortQ.trim(),
                                                    broadQuestions = chapBroadQ.trim(),
                                                    status = chapStatus
                                                )
                                            )
                                            editingChapterId = ""; chapTitleBn = ""; chapSummary = ""; chapDefinitions = ""; chapShortQ = ""; chapBroadQ = ""; chapStatus = "published"
                                        },
                                        enabled = chapSubjectId.isNotBlank() && chapTitleBn.isNotBlank(),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (editingChapterId.isBlank()) "অধ্যায় সংরক্ষণ করুন" else "আপডেট ও সিঙ্ক করুন")
                                    }
                                }
                            }
                        }
                    }
                    items(chapters, key = { it.id }) { ch ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("অধ্যায় ${ch.chapterNumber}: ${ch.titleBn}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                                        Surface(
                                            color = if (ch.status == "published") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(if (ch.status == "published") "LIVE" else "DRAFT", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    Text(ch.summary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = {
                                    editingChapterId = ch.id
                                    chapSubjectId = ch.subjectId
                                    chapNum = ch.chapterNumber.toString()
                                    chapTitleBn = ch.titleBn
                                    chapSummary = ch.summary
                                    chapDefinitions = ch.definitions
                                    chapShortQ = ch.shortQuestions
                                    chapBroadQ = ch.broadQuestions
                                    chapStatus = ch.status
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit chapter")
                                }
                                IconButton(onClick = { onDeleteChapter(ch.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete chapter")
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionHeader(title = if (editingQuestionId.isBlank()) "প্রশ্ন / সাজেশন / MCQ যোগ করুন" else "প্রশ্ন সম্পাদনা করুন")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(departments, key = { it.id }) { dept ->
                                        FilterChip(selected = qDeptId == dept.id, onClick = { qDeptId = dept.id }, label = { Text(dept.nameBn) })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = qType == "previous_year", onClick = { qType = "previous_year" }, label = { Text("Previous") })
                                    FilterChip(selected = qType == "suggestion", onClick = { qType = "suggestion" }, label = { Text("Suggestion") })
                                    FilterChip(selected = qType == "mcq", onClick = { qType = "mcq" }, label = { Text("MCQ") })
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(1L, 2L, 3L, 4L)) { yr ->
                                        FilterChip(selected = qYear == yr, onClick = { qYear = yr }, label = { Text("Year $yr") })
                                    }
                                }
                                OutlinedTextField(value = qSubjectName, onValueChange = { qSubjectName = it }, label = { Text("বিষয়ের নাম") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = qExamYear, onValueChange = { qExamYear = it }, label = { Text("Exam Year / Tag") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text("প্রশ্ন *") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                                if (qType == "mcq") {
                                    OutlinedTextField(value = qOptA, onValueChange = { qOptA = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = qOptB, onValueChange = { qOptB = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = qOptC, onValueChange = { qOptC = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = qOptD, onValueChange = { qOptD = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(0, 1, 2, 3).forEach { idx ->
                                            FilterChip(selected = qCorrectIdx == idx, onClick = { qCorrectIdx = idx }, label = { Text("Ans: ${'A' + idx}") })
                                        }
                                    }
                                }
                                OutlinedTextField(value = qAnswerText, onValueChange = { qAnswerText = it }, label = { Text("উত্তর / ব্যাখ্যা") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = qStatus == "published", onClick = { qStatus = "published" }, label = { Text("Published (Live)") })
                                    FilterChip(selected = qStatus == "draft", onClick = { qStatus = "draft" }, label = { Text("Draft (Hidden)") })
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    if (editingQuestionId.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                editingQuestionId = ""; qPrompt = ""; qAnswerText = ""; qOptA = ""; qOptB = ""; qOptC = ""; qOptD = ""; qStatus = "published"
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("বাতিল") }
                                    }
                                    Button(
                                        onClick = {
                                            val opts = if (qType == "mcq") listOf(qOptA, qOptB, qOptC, qOptD).filter { it.isNotBlank() } else emptyList()
                                            onSaveQuestion(
                                                StudyQuestion(
                                                    id = editingQuestionId,
                                                    departmentId = qDeptId,
                                                    yearNumber = qYear,
                                                    subjectName = qSubjectName.trim(),
                                                    questionType = qType,
                                                    examYear = qExamYear.trim(),
                                                    prompt = qPrompt.trim(),
                                                    answerText = qAnswerText.trim(),
                                                    options = opts,
                                                    correctOptionIndex = qCorrectIdx.toLong(),
                                                    explanation = qAnswerText.trim(),
                                                    status = qStatus
                                                )
                                            )
                                            editingQuestionId = ""; qPrompt = ""; qAnswerText = ""; qOptA = ""; qOptB = ""; qOptC = ""; qOptD = ""; qStatus = "published"
                                        },
                                        enabled = qPrompt.isNotBlank(),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (editingQuestionId.isBlank()) "প্রশ্ন প্রকাশ করুন" else "আপডেট ও সিঙ্ক করুন")
                                    }
                                }
                            }
                        }
                    }
                    items(questions, key = { it.id }) { q ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${q.questionType.uppercase()} • ${q.subjectName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f, fill = false))
                                        Surface(
                                            color = if (q.status == "published") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(if (q.status == "published") "LIVE" else "DRAFT", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    Text(q.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = {
                                    editingQuestionId = q.id
                                    qDeptId = q.departmentId.ifBlank { "political_science" }
                                    qType = q.questionType
                                    qYear = q.yearNumber
                                    qSubjectName = q.subjectName
                                    qExamYear = q.examYear
                                    qPrompt = q.prompt
                                    qAnswerText = q.answerText.ifBlank { q.explanation }
                                    qOptA = q.options.getOrNull(0).orEmpty()
                                    qOptB = q.options.getOrNull(1).orEmpty()
                                    qOptC = q.options.getOrNull(2).orEmpty()
                                    qOptD = q.options.getOrNull(3).orEmpty()
                                    qCorrectIdx = q.correctOptionIndex.toInt().coerceIn(0, 3)
                                    qStatus = q.status
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit question")
                                }
                                IconButton(onClick = { onDeleteQuestion(q.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete question")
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
fun AdminAnnouncementScreen(
    announcements: List<Announcement>,
    onBack: () -> Unit,
    onSaveAnnouncement: (Announcement) -> Unit,
    onDeleteAnnouncement: (String) -> Unit
) {
    var editingId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("NU Notice") }
    var pinned by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("published") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(title = "ঘোষণা ও নোটিশ ম্যানেজার", subtitle = "Announcements Auto-Sync", onBackClick = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = if (editingId.isBlank()) "নতুন ঘোষণা প্রকাশ করুন" else "ঘোষণা সম্পাদনা করুন")
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("শিরোনাম *") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("বিস্তারিত বার্তা *") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = tag, onValueChange = { tag = it }, label = { Text("ট্যাগ (e.g., NU Notice, Exam Update)") }, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("হোম স্ক্রিনে পিন করুন")
                            Switch(checked = pinned, onCheckedChange = { pinned = it })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = status == "published", onClick = { status = "published" }, label = { Text("Published (Live)") })
                            FilterChip(selected = status == "draft", onClick = { status = "draft" }, label = { Text("Draft (Hidden)") })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (editingId.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { editingId = ""; title = ""; body = ""; tag = "NU Notice"; pinned = true; status = "published" },
                                    modifier = Modifier.weight(1f)
                                ) { Text("বাতিল") }
                            }
                            Button(
                                onClick = {
                                    onSaveAnnouncement(
                                        Announcement(
                                            id = editingId,
                                            title = title.trim(),
                                            body = body.trim(),
                                            tag = tag.trim(),
                                            pinned = pinned,
                                            status = status
                                        )
                                    )
                                    editingId = ""; title = ""; body = ""; status = "published"
                                },
                                enabled = title.isNotBlank() && body.isNotBlank(),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Campaign, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (editingId.isBlank()) "ঘোষণা প্রকাশ করুন" else "আপডেট ও সিঙ্ক করুন")
                            }
                        }
                    }
                }
            }

            items(announcements, key = { it.id }) { ann ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (ann.pinned) Icon(Icons.Default.PushPin, contentDescription = "Pinned", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(ann.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                                Surface(
                                    color = if (ann.status == "published") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(if (ann.status == "published") "LIVE" else "DRAFT", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            editingId = ann.id
                            title = ann.title
                            body = ann.body
                            tag = ann.tag
                            pinned = ann.pinned
                            status = ann.status
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit announcement")
                        }
                        IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete announcement")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminReportScreen(
    reportsState: UiState<List<UserReport>>,
    onBack: () -> Unit,
    onUpdateReport: (reportId: String, status: String, note: String) -> Unit,
    activeBlocks: Map<String, ChatBlockStatus> = emptyMap(),
    onBlockUser: (targetUid: String, durationMinutes: Long, reason: String, reportId: String) -> Unit = { _, _, _, _ -> },
    onUnblockUser: (targetUid: String, reportId: String) -> Unit = { _, _ -> }
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeBlocks) {
        while (activeBlocks.values.any { it.isCurrentlyBlocked() }) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
        nowMs = System.currentTimeMillis()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(title = "শিক্ষার্থীদের রিপোর্ট", subtitle = "User Content & Chat Moderation", onBackClick = onBack)

        when (reportsState) {
            is UiState.Loading -> LoadingStateBox("রিপোর্ট লোড হচ্ছে...")
            is UiState.Error -> Box(modifier = Modifier.padding(16.dp)) { ErrorStateCard(reportsState.message) }
            is UiState.Success -> {
                val reports = reportsState.data
                if (reports.isEmpty()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyStateView(
                            icon = Icons.Default.Flag,
                            title = "কোনো রিপোর্ট নেই",
                            message = "শিক্ষার্থীরা কোনো প্রশ্ন, উত্তর, চ্যাট বা PDF নিয়ে রিপোর্ট করলে এখানে দেখা যাবে।"
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .align(Alignment.CenterHorizontally),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(reports, key = { it.id }) { report ->
                            var adminNote by remember(report.id) { mutableStateOf(report.adminNote) }
                            val isUserReport = report.targetType == "chat_user" && report.targetId.isNotBlank()
                            val activeBlock = if (isUserReport) activeBlocks[report.targetId] else null
                            val isCurrentlyBlocked = activeBlock?.isCurrentlyBlocked(nowMs) == true

                            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${report.targetType} • ${report.reporterName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                                            Text(report.status.uppercase(), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                    }
                                    Text(report.reason, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (report.details.isNotBlank()) {
                                        Text(report.details, style = MaterialTheme.typography.bodySmall)
                                    }

                                    if (isUserReport) {
                                        Surface(
                                            color = if (isCurrentlyBlocked) {
                                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = if (isCurrentlyBlocked && activeBlock != null) {
                                                        "⛔ বর্তমানে ব্লক করা আছে • বাকি: ${formatBlockRemainingTime(activeBlock.remainingMillis(nowMs))}"
                                                    } else {
                                                        "অভিযুক্ত ইউজারকে সাময়িক চ্যাট ব্লক করুন:"
                                                    },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCurrentlyBlocked) {
                                                        MaterialTheme.colorScheme.onErrorContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    OutlinedButton(
                                                        onClick = { onBlockUser(report.targetId, 10L, report.reason, report.id) },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("admin_block_10m_${report.id}")
                                                    ) {
                                                        Text("১০ মিনিট", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                                    }
                                                    OutlinedButton(
                                                        onClick = { onBlockUser(report.targetId, 20L, report.reason, report.id) },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("admin_block_20m_${report.id}")
                                                    ) {
                                                        Text("২০ মিনিট", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                                    }
                                                    Button(
                                                        onClick = { onBlockUser(report.targetId, 1440L, report.reason, report.id) },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("admin_block_1d_${report.id}")
                                                    ) {
                                                        Text("১ দিন", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                                if (isCurrentlyBlocked) {
                                                    TextButton(
                                                        onClick = { onUnblockUser(report.targetId, report.id) },
                                                        modifier = Modifier
                                                            .align(Alignment.End)
                                                            .testTag("admin_unblock_${report.id}")
                                                    ) {
                                                        Text("ব্লক তুলে নিন (Unblock)")
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider()
                                    OutlinedTextField(
                                        value = adminNote,
                                        onValueChange = { adminNote = it },
                                        label = { Text("Admin Moderation Note") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onUpdateReport(report.id, "reviewed", adminNote) }, modifier = Modifier.weight(1f)) {
                                            Text("Reviewed")
                                        }
                                        Button(onClick = { onUpdateReport(report.id, "resolved", adminNote) }, modifier = Modifier.weight(1f)) {
                                            Text("Resolved")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> Unit
        }
    }
}
