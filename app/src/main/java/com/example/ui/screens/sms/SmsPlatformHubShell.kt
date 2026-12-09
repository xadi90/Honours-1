package com.example.ui.screens.sms

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MarkAsUnread
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SolucionFirebaseMessagingService
import com.example.data.model.SmsHubTab
import com.example.data.model.SmsNotificationPrefs
import com.example.data.model.SmsPhoneFormatter
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.theme.CrimsonContainerLight
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.KeyFingerIndexRight
import com.example.ui.theme.KeyFingerPinkyRight
import com.example.ui.viewmodel.SmsPlatformViewModel

@Composable
fun SmsPlatformHubShell(
    viewModel: SmsPlatformViewModel,
    initialTab: SmsHubTab? = null,
    onBackClick: () -> Unit,
    onMenuClick: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val context = LocalContext.current
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val packages by viewModel.activePackages.collectAsStateWithLifecycle()
    val subscription by viewModel.subscription.collectAsStateWithLifecycle()
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val paymentOrders by viewModel.paymentOrders.collectAsStateWithLifecycle()
    val consents by viewModel.consents.collectAsStateWithLifecycle()
    val suppressions by viewModel.suppressions.collectAsStateWithLifecycle()
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val messageLogs by viewModel.messageLogs.collectAsStateWithLifecycle()
    val publicConfig by viewModel.publicConfig.collectAsStateWithLifecycle()
    val notificationPrefs by viewModel.notificationPrefs.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val errorBanner by viewModel.errorBanner.collectAsStateWithLifecycle()
    val nowMs by viewModel.tickerNowMs.collectAsStateWithLifecycle()

    var showNotifDialog by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.syncNotifications(context)
        }
    }

    LaunchedEffect(initialTab) {
        if (initialTab != null) {
            viewModel.selectTab(initialTab)
        }
        viewModel.syncNotifications(context)
    }

    BackHandler {
        if (selectedTab != SmsHubTab.SEND_SMS) {
            viewModel.selectTab(SmsHubTab.SEND_SMS)
        } else {
            onBackClick()
        }
    }

    val headerTitle = when (selectedTab) {
        SmsHubTab.DASHBOARD -> "SMS Dashboard"
        SmsHubTab.SEND_SMS -> "Send SMS"
        SmsHubTab.CUSTOM_SMS -> "Custom SMS"
        SmsHubTab.PLANS -> "Packages"
        SmsHubTab.CHAT -> "Chat"
        SmsHubTab.WALLET -> "Wallet"
        SmsHubTab.PROFILE -> "Profile"
    }

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SmsHubTopBar(
                    title = headerTitle,
                    walletBalanceBdt = wallet.balanceBdt,
                    onMenuClick = onMenuClick,
                    onBackClick = onBackClick,
                    onWalletClick = { viewModel.selectTab(SmsHubTab.WALLET) },
                    onNotificationClick = { showNotifDialog = true },
                    onProfileClick = onOpenProfile
                )
            },
            bottomBar = {
                SmsHubBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        when (tab) {
                            SmsHubTab.CHAT -> onOpenChat()
                            SmsHubTab.PROFILE -> onOpenProfile()
                            else -> viewModel.selectTab(tab)
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!statusBanner.isNullOrBlank()) {
                    Surface(
                        color = Emerald100,
                        border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("sms_status_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = statusBanner.orEmpty(),
                                color = Emerald600,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.clearBanners() }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Emerald600, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                if (!errorBanner.isNullOrBlank()) {
                    Surface(
                        color = CrimsonContainerLight,
                        border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("sms_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = errorBanner.orEmpty(),
                                color = CrimsonError,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.clearBanners() }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = CrimsonError, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                when (selectedTab) {
                    SmsHubTab.DASHBOARD -> {
                        SmsHubDashboardScreen(
                            subscription = subscription,
                            wallet = wallet,
                            consents = consents,
                            suppressions = suppressions,
                            campaigns = campaigns,
                            nowMs = nowMs,
                            onOpenSendSms = { viewModel.selectTab(SmsHubTab.SEND_SMS) },
                            onOpenPlans = { viewModel.selectTab(SmsHubTab.PLANS) },
                            onOpenWallet = { viewModel.selectTab(SmsHubTab.WALLET) },
                            onAddConsent = { n, p, src -> viewModel.addRecipientConsent(n, p, src) },
                            onDeleteConsent = { viewModel.deleteConsent(it) },
                            onAddSuppression = { p, r -> viewModel.suppressNumber(p, r) },
                            onRemoveSuppression = { viewModel.removeSuppression(it) }
                        )
                    }

                    SmsHubTab.SEND_SMS -> {
                        SendSmsScreen(
                            subscription = subscription,
                            consents = consents,
                            campaigns = campaigns,
                            messageLogs = messageLogs,
                            orderIntervalSeconds = publicConfig.orderIntervalSeconds,
                            nowMs = nowMs,
                            isBusy = isBusy,
                            onSendSms = { phone, msg, confirmOptIn ->
                                viewModel.sendConsentVerifiedSms(
                                    campaignName = "Single Consented SMS",
                                    rawRecipients = listOf(phone),
                                    messageBody = msg,
                                    confirmOptInAndSave = confirmOptIn
                                )
                            },
                            onOpenPlans = { viewModel.selectTab(SmsHubTab.PLANS) }
                        )
                    }

                    SmsHubTab.CUSTOM_SMS -> {
                        CustomSmsScreen(
                            subscription = subscription,
                            consents = consents,
                            campaigns = campaigns,
                            messageLogs = messageLogs,
                            orderIntervalSeconds = publicConfig.orderIntervalSeconds,
                            nowMs = nowMs,
                            isBusy = isBusy,
                            onSendBatchCampaign = { name, phones, body, confirm ->
                                viewModel.sendConsentVerifiedSms(
                                    campaignName = name,
                                    rawRecipients = phones,
                                    messageBody = body,
                                    confirmOptInAndSave = confirm
                                )
                            },
                            onOpenPlans = { viewModel.selectTab(SmsHubTab.PLANS) }
                        )
                    }

                    SmsHubTab.PLANS -> {
                        PackagesScreen(
                            packages = packages,
                            subscription = subscription,
                            wallet = wallet,
                            publicConfig = publicConfig,
                            nowMs = nowMs,
                            isBusy = isBusy,
                            onBuyWithWallet = { pkg -> viewModel.purchasePackageUsingWallet(pkg) },
                            onSubmitGatewayOrder = { pkg, method, sender, trx, onDone ->
                                viewModel.submitPaymentOrder(
                                    orderType = "package",
                                    packageItem = pkg,
                                    amountBdt = pkg.priceBdt,
                                    paymentMethod = method,
                                    senderNumber = sender,
                                    transactionId = trx,
                                    onComplete = onDone
                                )
                            }
                        )
                    }

                    SmsHubTab.WALLET -> {
                        WalletScreen(
                            wallet = wallet,
                            transactions = transactions,
                            paymentOrders = paymentOrders,
                            publicConfig = publicConfig,
                            isBusy = isBusy,
                            onDepositSubmit = { amt, method, sender, trx, onDone ->
                                viewModel.submitPaymentOrder(
                                    orderType = "wallet_deposit",
                                    packageItem = null,
                                    amountBdt = amt,
                                    paymentMethod = method,
                                    senderNumber = sender,
                                    transactionId = trx,
                                    onComplete = onDone
                                )
                            }
                        )
                    }

                    SmsHubTab.CHAT, SmsHubTab.PROFILE -> {
                        // Handled cleanly via navigation callbacks above
                    }
                }
            }
        }
    }

    if (showNotifDialog) {
        NotificationPreferencesDialog(
            prefs = notificationPrefs,
            hasSystemPermission = SolucionFirebaseMessagingService.hasNotificationPermission(context),
            onRequestPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onSavePrefs = {
                viewModel.updateNotificationPrefs(it)
                showNotifDialog = false
            },
            onDismiss = { showNotifDialog = false }
        )
    }
}

@Composable
private fun SmsHubTopBar(
    title: String,
    walletBalanceBdt: Double,
    onMenuClick: () -> Unit,
    onBackClick: () -> Unit,
    onWalletClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onBackClick,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("sms_hub_back_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                    }
                }

                Surface(
                    onClick = onMenuClick,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("sms_hub_menu_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Menu, contentDescription = "Open menu", modifier = Modifier.size(20.dp))
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Wallet Balance Pill matching Screenshot 1 & 2
                Surface(
                    onClick = onWalletClick,
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFEEECFF),
                    border = BorderStroke(1.dp, KeyFingerIndexRight.copy(alpha = 0.25f)),
                    modifier = Modifier.testTag("sms_topbar_wallet_chip")
                ) {
                    Text(
                        text = SmsPhoneFormatter.formatBdt(walletBalanceBdt),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = KeyFingerIndexRight,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Surface(
                    onClick = onNotificationClick,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("sms_topbar_notif_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    onClick = onProfileClick,
                    shape = CircleShape,
                    color = Color(0xFFEEECFF),
                    border = BorderStroke(1.dp, KeyFingerIndexRight.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("sms_topbar_profile_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = KeyFingerIndexRight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmsHubBottomBar(
    selectedTab: SmsHubTab,
    onTabSelected: (SmsHubTab) -> Unit
) {
    val items = listOf(
        SmsHubTab.DASHBOARD to Icons.Default.Home,
        SmsHubTab.SEND_SMS to Icons.AutoMirrored.Filled.Send,
        SmsHubTab.CUSTOM_SMS to Icons.Default.MarkAsUnread,
        SmsHubTab.PLANS to Icons.Default.CardMembership,
        SmsHubTab.CHAT to Icons.AutoMirrored.Filled.Chat,
        SmsHubTab.WALLET to Icons.Default.AccountBalanceWallet,
        SmsHubTab.PROFILE to Icons.Default.Person
    )

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, icon) ->
                val isSelected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .then(
                            if (isSelected) {
                                Modifier.background(
                                    Brush.verticalGradient(
                                        listOf(KeyFingerIndexRight, KeyFingerPinkyRight)
                                    )
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("sms_nav_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationPreferencesDialog(
    prefs: SmsNotificationPrefs,
    hasSystemPermission: Boolean,
    onRequestPermission: () -> Unit,
    onSavePrefs: (SmsNotificationPrefs) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(prefs) { mutableStateOf(prefs) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("FCM Push & Alert Preferences", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!hasSystemPermission) {
                    OutlinedButton(
                        onClick = onRequestPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Allow Device Push Notifications")
                    }
                    HorizontalDivider()
                }
                PrefToggleRow("Package activation & renewal", draft.packageActivation) {
                    draft = draft.copy(packageActivation = it)
                }
                PrefToggleRow("Plan expiry countdown reminders", draft.expiryReminder) {
                    draft = draft.copy(expiryReminder = it)
                }
                PrefToggleRow("Payment verification & wallet alerts", draft.paymentAlerts) {
                    draft = draft.copy(paymentAlerts = it)
                }
                PrefToggleRow("Campaign delivery reports", draft.campaignReports) {
                    draft = draft.copy(campaignReports = it)
                }
                PrefToggleRow("New promotional packages", draft.promoOffers) {
                    draft = draft.copy(promoOffers = it)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSavePrefs(draft) }) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun PrefToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
