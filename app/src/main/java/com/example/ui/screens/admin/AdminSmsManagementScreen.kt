package com.example.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SmsCampaign
import com.example.data.model.SmsGatewayConfig
import com.example.data.model.SmsPackage
import com.example.data.model.SmsPaymentOrder
import com.example.data.model.SmsPhoneFormatter
import com.example.data.model.SmsSubscription
import com.example.data.model.SmsTestLog
import com.example.data.model.WalletTransaction
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.theme.CrimsonContainerLight
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold200
import com.example.ui.theme.Gold600
import com.example.ui.theme.SolucionPrimaryBlue
import com.example.ui.viewmodel.SmsPlatformViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSmsManagementScreen(
    smsViewModel: SmsPlatformViewModel,
    totalUsersCount: Int,
    isOnline: Boolean = true,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        smsViewModel.setAdminModeEnabled(true)
    }
    DisposableEffect(Unit) {
        onDispose {
            smsViewModel.setAdminModeEnabled(false)
        }
    }

    val packages by smsViewModel.allPackagesAdmin.collectAsStateWithLifecycle()
    val subscriptions by smsViewModel.allSubscriptionsAdmin.collectAsStateWithLifecycle()
    val orders by smsViewModel.allPaymentOrdersAdmin.collectAsStateWithLifecycle()
    val transactions by smsViewModel.allTransactionsAdmin.collectAsStateWithLifecycle()
    val campaigns by smsViewModel.allCampaignsAdmin.collectAsStateWithLifecycle()
    val testLogs by smsViewModel.smsTestLogsAdmin.collectAsStateWithLifecycle()
    val gatewayConfig by smsViewModel.gatewayConfigAdmin.collectAsStateWithLifecycle()
    val nowMs by smsViewModel.tickerNowMs.collectAsStateWithLifecycle()
    val isBusy by smsViewModel.isBusy.collectAsStateWithLifecycle()
    val isInitialLoading by smsViewModel.isAdminInitialLoading.collectAsStateWithLifecycle()
    val statusBanner by smsViewModel.statusBanner.collectAsStateWithLifecycle()
    val errorBanner by smsViewModel.errorBanner.collectAsStateWithLifecycle()
    val streamError by smsViewModel.adminStreamError.collectAsStateWithLifecycle()

    AdminSmsManagementContent(
        totalUsersCount = totalUsersCount,
        isOnline = isOnline,
        packages = packages,
        subscriptions = subscriptions,
        orders = orders,
        transactions = transactions,
        campaigns = campaigns,
        testLogs = testLogs,
        gatewayConfig = gatewayConfig,
        nowMs = nowMs,
        isBusy = isBusy,
        isInitialLoading = isInitialLoading,
        statusBanner = statusBanner,
        activeError = errorBanner ?: streamError,
        onBack = onBack,
        onRefresh = { smsViewModel.refreshAdminData() },
        onClearBanners = { smsViewModel.clearBanners() },
        onSeedStarterPackages = { smsViewModel.adminSeedStarterPackages() },
        onSavePackage = { pkg, onDone -> smsViewModel.adminSavePackage(pkg, onDone) },
        onTogglePackageActive = { smsViewModel.adminTogglePackageActive(it) },
        onDeletePackage = { smsViewModel.adminDeletePackage(it) },
        onProcessOrder = { id, approve, note -> smsViewModel.adminProcessOrder(id, approve, note) },
        onManageSubscription = { uid, action, days -> smsViewModel.adminManageSubscription(uid, action, days) },
        onWalletAdjustment = { uid, isRefund, amount, note -> smsViewModel.adminWalletAdjustment(uid, isRefund, amount, note) },
        onSaveGatewaySettings = { smsViewModel.adminSaveGatewaySettings(it) },
        onTestGatewayConnectivity = { smsViewModel.adminTestGatewayConnectivity(it) },
        onSendSafeTestSms = { phone, body, mode -> smsViewModel.adminSendSafeTestSms(phone, body, mode, gatewayConfig) }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSmsManagementContent(
    totalUsersCount: Int,
    isOnline: Boolean = true,
    packages: List<SmsPackage>,
    subscriptions: List<SmsSubscription>,
    orders: List<SmsPaymentOrder>,
    transactions: List<WalletTransaction>,
    campaigns: List<SmsCampaign>,
    testLogs: List<SmsTestLog>,
    gatewayConfig: SmsGatewayConfig,
    nowMs: Long,
    isBusy: Boolean = false,
    isInitialLoading: Boolean = false,
    statusBanner: String? = null,
    activeError: String? = null,
    onBack: () -> Unit,
    onRefresh: () -> Unit = {},
    onClearBanners: () -> Unit = {},
    onSeedStarterPackages: () -> Unit = {},
    onSavePackage: (SmsPackage, () -> Unit) -> Unit = { _, _ -> },
    onTogglePackageActive: (SmsPackage) -> Unit = {},
    onDeletePackage: (String) -> Unit = {},
    onProcessOrder: (orderId: String, approve: Boolean, note: String) -> Unit = { _, _, _ -> },
    onManageSubscription: (userId: String, action: String, extendDays: Int) -> Unit = { _, _, _ -> },
    onWalletAdjustment: (uid: String, isRefund: Boolean, amount: Double, note: String) -> Unit = { _, _, _, _ -> },
    onSaveGatewaySettings: (SmsGatewayConfig) -> Unit = {},
    onTestGatewayConnectivity: (SmsGatewayConfig) -> Unit = {},
    onSendSafeTestSms: (recipientPhone: String, messageBody: String, mode: String) -> Unit = { _, _, _ -> }
) {
    var selectedSectionTab by rememberSaveable { mutableIntStateOf(0) }
    var dateFilterDays by rememberSaveable { mutableIntStateOf(0) } // 0 = All Time, 1 = 24h, 7 = 7d, 30 = 30d
    var orderStatusFilter by rememberSaveable { mutableStateOf("all") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var editingPkg by remember { mutableStateOf<SmsPackage?>(null) }
    var pendingDeletePkg by remember { mutableStateOf<SmsPackage?>(null) }
    var showWalletAdjDialog by remember { mutableStateOf(false) }

    val cutoffMs = if (dateFilterDays > 0) nowMs - dateFilterDays * 24L * 60L * 60L * 1000L else 0L
    val filteredTrx = remember(transactions, cutoffMs) {
        transactions.filter { (it.createdAt?.toDate()?.time ?: nowMs) >= cutoffMs }
    }
    val filteredOrders = remember(orders, cutoffMs) {
        orders.filter { (it.createdAt?.toDate()?.time ?: nowMs) >= cutoffMs }
    }
    val filteredCampaigns = remember(campaigns, cutoffMs) {
        campaigns.filter { (it.createdAt?.toDate()?.time ?: nowMs) >= cutoffMs }
    }

    val activeSubsCount = subscriptions.count { it.isActiveNow(nowMs) }
    val expiredSubsCount = subscriptions.count { !it.isActiveNow(nowMs) }
    val pendingOrdersCount = orders.count { it.status == "pending" }
    val activePackagesCount = packages.count { it.active }
    val totalSalesBdt = filteredTrx
        .filter { it.status == "verified" && (it.type == "purchase" || it.type == "renewal") }
        .sumOf { it.amountBdt }
    val verifiedPaymentsCount = filteredTrx.count { it.status == "verified" }
    val smsSentCount = filteredCampaigns.sumOf { it.sentCount }
    val smsDeliveredCount = filteredCampaigns.sumOf { it.deliveredCount }
    val smsFailedCount = filteredCampaigns.sumOf { it.failedCount }
    val totalProviderCostBdt = filteredCampaigns.sumOf { it.totalCostBdt }

    SoftGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                HonoursTopBar(
                    title = "SMS & Plans Admin",
                    subtitle = "Packages, Sales Analytics, Wallet & Gateway",
                    onBackClick = onBack,
                    actions = {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("admin_sms_refresh_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Admin Data")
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
                OfflineStatusBanner(isOnline = isOnline)

                if (isBusy || isInitialLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                if (!statusBanner.isNullOrBlank()) {
                    Surface(
                        color = Emerald100,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("admin_sms_status_banner"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = statusBanner.orEmpty(),
                                color = Emerald600,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onClearBanners,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Emerald600, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                if (!activeError.isNullOrBlank()) {
                    Surface(
                        color = CrimsonContainerLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("admin_sms_error_banner"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(18.dp))
                            Text(
                                text = activeError,
                                color = CrimsonError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onRefresh,
                                modifier = Modifier.testTag("admin_sms_retry_btn")
                            ) {
                                Text("Retry", color = CrimsonError, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                TabRow(selectedTabIndex = selectedSectionTab) {
                    Tab(selected = selectedSectionTab == 0, onClick = { selectedSectionTab = 0 }, text = { Text("Analytics") })
                    Tab(selected = selectedSectionTab == 1, onClick = { selectedSectionTab = 1 }, text = { Text("Packages") })
                    Tab(selected = selectedSectionTab == 2, onClick = { selectedSectionTab = 2 }, text = { Text("Orders & Users") })
                    Tab(selected = selectedSectionTab == 3, onClick = { selectedSectionTab = 3 }, text = { Text("Gateway") })
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                        .testTag("admin_sms_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedSectionTab) {
                        0 -> {
                            item {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(0 to "All Time", 1 to "24h", 7 to "7 Days", 30 to "30 Days").forEach { (days, label) ->
                                        FilterChip(
                                            selected = dateFilterDays == days,
                                            onClick = { dateFilterDays = days },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SmsAdminStatCard("Total Users", "$totalUsersCount", Modifier.weight(1f))
                                    SmsAdminStatCard("Total Packages", "${packages.size} (${activePackagesCount} on)", Modifier.weight(1f))
                                    SmsAdminStatCard("Total Orders", "${filteredOrders.size}", Modifier.weight(1f))
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SmsAdminStatCard("Active Plans", "$activeSubsCount", Modifier.weight(1f))
                                    SmsAdminStatCard("Expired Plans", "$expiredSubsCount", Modifier.weight(1f))
                                    SmsAdminStatCard("Pending Orders", "$pendingOrdersCount", Modifier.weight(1f))
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SmsAdminStatCard("Total Sales", SmsPhoneFormatter.formatBdt(totalSalesBdt), Modifier.weight(1f))
                                    SmsAdminStatCard("Verified Pay", "$verifiedPaymentsCount", Modifier.weight(1f))
                                    SmsAdminStatCard("Provider Cost", SmsPhoneFormatter.formatBdt(totalProviderCostBdt), Modifier.weight(1f))
                                }
                            }
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SmsAdminStatCard("SMS Sent", "$smsSentCount", Modifier.weight(1f))
                                    SmsAdminStatCard("Delivered", "$smsDeliveredCount", Modifier.weight(1f))
                                    SmsAdminStatCard("Failed", "$smsFailedCount", Modifier.weight(1f))
                                }
                            }
                            item {
                                SectionHeader(
                                    title = "Recent Campaigns (${filteredCampaigns.size})",
                                    subtitle = "Verified server dispatch records"
                                )
                            }
                            if (filteredCampaigns.isEmpty()) {
                                item {
                                    EmptyAdminHintCard("No SMS campaigns recorded for this period yet.")
                                }
                            } else {
                                items(filteredCampaigns.take(15), key = { it.id }) { camp ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("${camp.campaignName} • ${camp.userId.take(8)}", fontWeight = FontWeight.Bold)
                                            Text(
                                                "Sent: ${camp.sentCount} | Delivered: ${camp.deliveredCount} | Failed: ${camp.failedCount} | Cost: ${SmsPhoneFormatter.formatBdt(camp.totalCostBdt)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { editingPkg = SmsPackage(dailyLimit = 50, campaignLimit = 10, priceBdt = 10.0, durationDays = 7) },
                                        enabled = !isBusy && isOnline,
                                        modifier = Modifier.weight(1f).testTag("admin_new_package_btn")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Create Package")
                                    }
                                    OutlinedButton(
                                        onClick = onSeedStarterPackages,
                                        enabled = !isBusy && isOnline,
                                        modifier = Modifier.weight(1f).testTag("admin_seed_sms_packages_btn")
                                    ) {
                                        Text("Seed Templates")
                                    }
                                }
                            }

                            if (packages.isEmpty() && !isInitialLoading) {
                                item {
                                    EmptyAdminHintCard("No SMS packages created yet. Tap 'Create Package' or 'Seed Templates' to initialize plans.")
                                }
                            } else {
                                items(packages, key = { it.id }) { pkg ->
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(pkg.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                                    Text(
                                                        "${if (pkg.isUnlimitedPlan) "UNLIMITED" else "LIMITED (${pkg.totalSmsQuota} SMS)"} • ${SmsPhoneFormatter.formatBdt(pkg.priceBdt)} • ${pkg.durationDays}d",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = SolucionPrimaryBlue
                                                    )
                                                }
                                                MinimalBadgeChip(
                                                    text = if (pkg.active) "ACTIVE" else "INACTIVE",
                                                    containerColor = if (pkg.active) Emerald100 else CrimsonContainerLight,
                                                    contentColor = if (pkg.active) Emerald600 else CrimsonError
                                                )
                                            }
                                            if (pkg.description.isNotBlank()) {
                                                Text(
                                                    pkg.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                "Daily ${pkg.dailyLimit} | Monthly ${pkg.monthlyLimit} | Batch ${pkg.campaignLimit} | ${pkg.badgeText}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = { editingPkg = pkg },
                                                    enabled = !isBusy
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Edit")
                                                }
                                                OutlinedButton(
                                                    onClick = { onTogglePackageActive(pkg) },
                                                    enabled = !isBusy && isOnline
                                                ) {
                                                    Text(if (pkg.active) "Deactivate" else "Activate")
                                                }
                                                IconButton(
                                                    onClick = { pendingDeletePkg = pkg },
                                                    enabled = !isBusy && isOnline
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete Package", tint = CrimsonError)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            item {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    label = { Text("Search UID, TrxID, Method, or Package") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                Button(
                                    onClick = { showWalletAdjDialog = true },
                                    enabled = !isBusy && isOnline,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_wallet_adjust_btn")
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Manual Verified Wallet Deposit / Refund")
                                }
                            }

                            item {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "all" to "All (${orders.size})",
                                        "pending" to "Pending ($pendingOrdersCount)",
                                        "verified" to "Verified",
                                        "rejected" to "Rejected",
                                        "failed" to "Failed"
                                    ).forEach { (key, label) ->
                                        FilterChip(
                                            selected = orderStatusFilter == key,
                                            onClick = { orderStatusFilter = key },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }

                            val matchingOrders = orders.filter { order ->
                                val statusMatch = orderStatusFilter == "all" || order.status.equals(orderStatusFilter, ignoreCase = true)
                                val queryMatch = searchQuery.isBlank() ||
                                    order.transactionId.contains(searchQuery, true) ||
                                    order.userId.contains(searchQuery, true) ||
                                    order.packageName.contains(searchQuery, true) ||
                                    order.paymentMethod.contains(searchQuery, true)
                                statusMatch && queryMatch
                            }

                            item {
                                SectionHeader(
                                    title = "Payment Orders (${matchingOrders.size})",
                                    subtitle = "Verify bKash / Nagad / SSLCommerz TrxIDs or inspect history"
                                )
                            }
                            if (matchingOrders.isEmpty()) {
                                item {
                                    EmptyAdminHintCard("No payment orders match your current filter.")
                                }
                            } else {
                                items(matchingOrders, key = { it.id }) { order ->
                                    val statusColors = when (order.status.lowercase()) {
                                        "verified" -> Emerald100 to Emerald600
                                        "pending" -> Gold200 to Gold600
                                        else -> CrimsonContainerLight to CrimsonError
                                    }
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("${order.packageName} • ${SmsPhoneFormatter.formatBdt(order.amountBdt)}", fontWeight = FontWeight.Bold)
                                                MinimalBadgeChip(
                                                    text = order.status.uppercase(),
                                                    containerColor = statusColors.first,
                                                    contentColor = statusColors.second
                                                )
                                            }
                                            Text(
                                                "Type: ${order.orderType} | Method: ${order.paymentMethod} | TrxID: ${order.transactionId}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                "Sender: ${order.senderNumber} | UID: ${order.userId}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (order.gatewayReason.isNotBlank()) {
                                                Text(
                                                    "Note: ${order.gatewayReason}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SolucionPrimaryBlue
                                                )
                                            }
                                            if (order.status == "pending") {
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(
                                                        onClick = { onProcessOrder(order.id, true, "Verified by Admin") },
                                                        enabled = !isBusy && isOnline,
                                                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                                                    ) {
                                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Approve")
                                                    }
                                                    OutlinedButton(
                                                        onClick = { onProcessOrder(order.id, false, "Transaction not matched") },
                                                        enabled = !isBusy && isOnline
                                                    ) {
                                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Reject")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val matchingSubs = subscriptions.filter {
                                searchQuery.isBlank() || it.userId.contains(searchQuery, true) || it.packageName.contains(searchQuery, true)
                            }
                            item {
                                SectionHeader(
                                    title = "Subscribers (${matchingSubs.size})",
                                    subtitle = "Extend or pause active SMS subscriptions"
                                )
                            }
                            if (matchingSubs.isEmpty()) {
                                item {
                                    EmptyAdminHintCard("No subscriptions found.")
                                }
                            } else {
                                items(matchingSubs, key = { it.id }) { sub ->
                                    val active = sub.isActiveNow(nowMs)
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(sub.packageName, fontWeight = FontWeight.Bold)
                                                MinimalBadgeChip(
                                                    text = if (active) SmsPhoneFormatter.formatCountdown(sub.resolvedExpiresAtMs, nowMs) else "EXPIRED",
                                                    containerColor = if (active) Emerald100 else CrimsonContainerLight,
                                                    contentColor = if (active) Emerald600 else CrimsonError
                                                )
                                            }
                                            Text("UID: ${sub.userId} | Sent: ${sub.usedSmsCount} | Plan: ${sub.planType}", style = MaterialTheme.typography.labelSmall)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = { onManageSubscription(sub.userId, "extend", 7) },
                                                    enabled = !isBusy && isOnline
                                                ) {
                                                    Text("+7 Days")
                                                }
                                                OutlinedButton(
                                                    onClick = { onManageSubscription(sub.userId, "extend", 30) },
                                                    enabled = !isBusy && isOnline
                                                ) {
                                                    Text("+30 Days")
                                                }
                                                if (active) {
                                                    TextButton(
                                                        onClick = { onManageSubscription(sub.userId, "cancel", 0) },
                                                        enabled = !isBusy && isOnline
                                                    ) {
                                                        Text("Cancel", color = CrimsonError)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val matchingTrx = transactions.filter {
                                searchQuery.isBlank() ||
                                    it.userId.contains(searchQuery, true) ||
                                    it.invoiceNumber.contains(searchQuery, true) ||
                                    it.referenceId.contains(searchQuery, true) ||
                                    it.packageName.contains(searchQuery, true)
                            }
                            item {
                                SectionHeader(
                                    title = "Transaction Ledger (${matchingTrx.size})",
                                    subtitle = "Verified deposits, plan purchases, renewals & refunds"
                                )
                            }
                            items(matchingTrx.take(25), key = { it.id }) { trx ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("${trx.type.uppercase()} • ${SmsPhoneFormatter.formatBdt(trx.amountBdt)}", fontWeight = FontWeight.Bold)
                                            Text(trx.invoiceNumber.ifBlank { trx.id.take(8) }, style = MaterialTheme.typography.labelSmall, color = SolucionPrimaryBlue)
                                        }
                                        Text(
                                            "${trx.packageName.ifBlank { "Wallet" }} | ${trx.paymentMethod} | Ref: ${trx.referenceId}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            "UID: ${trx.userId} | Status: ${trx.status.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        3 -> {
                            item {
                                GatewaySettingsCard(
                                    config = gatewayConfig,
                                    isBusy = isBusy,
                                    isOnline = isOnline,
                                    onSave = onSaveGatewaySettings,
                                    onTestConnectivity = onTestGatewayConnectivity
                                )
                            }
                            item {
                                SafeSmsTestDispatchCard(
                                    config = gatewayConfig,
                                    isBusy = isBusy,
                                    isOnline = isOnline,
                                    onSendTestSms = onSendSafeTestSms
                                )
                            }
                            item {
                                SectionHeader(
                                    title = "Gateway Test & Delivery Logs (${testLogs.size})",
                                    subtitle = "Immutable connectivity & sandbox/production test reports"
                                )
                            }
                            if (testLogs.isEmpty()) {
                                item {
                                    EmptyAdminHintCard("No gateway test logs yet. Run a connectivity probe or safe sandbox test above.")
                                }
                            } else {
                                items(testLogs, key = { it.id }) { log ->
                                    val logColors = when (log.status.lowercase()) {
                                        "delivered", "submitted", "sandbox_passed" -> Emerald100 to Emerald600
                                        else -> CrimsonContainerLight to CrimsonError
                                    }
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "${log.mode.uppercase()} • ${log.provider} (${log.latencyMs}ms)",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                MinimalBadgeChip(
                                                    text = log.status.uppercase(),
                                                    containerColor = logColors.first,
                                                    contentColor = logColors.second
                                                )
                                            }
                                            if (log.recipientPhone.isNotBlank()) {
                                                Text("To: ${log.recipientPhone}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            if (log.messagePreview.isNotBlank()) {
                                                Text(
                                                    log.messagePreview,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (log.errorMessage.isNotBlank()) {
                                                Text(
                                                    log.errorMessage,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (log.status == "failed" || log.status == "blocked") CrimsonError else SolucionPrimaryBlue
                                                )
                                            }
                                            log.createdAt?.toDate()?.let { date ->
                                                val formatted = SimpleDateFormat("dd MMM, hh:mm:ss a", Locale.US).format(date)
                                                Text(formatted, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

    editingPkg?.let { targetPkg ->
        EditSmsPackageDialog(
            initial = targetPkg,
            isBusy = isBusy,
            onSave = { updated ->
                onSavePackage(updated) { editingPkg = null }
            },
            onDismiss = { editingPkg = null }
        )
    }

    pendingDeletePkg?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeletePkg = null },
            title = { Text("Delete SMS Package?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${target.name}'? Existing subscribers are unaffected, but new purchases are disabled.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePackage(target.id)
                        pendingDeletePkg = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePkg = null }) { Text("Cancel") }
            }
        )
    }

    if (showWalletAdjDialog) {
        AdminWalletAdjustmentDialog(
            isBusy = isBusy,
            onSubmit = { uid, isRefund, amount, note ->
                onWalletAdjustment(uid, isRefund, amount, note)
                showWalletAdjDialog = false
            },
            onDismiss = { showWalletAdjDialog = false }
        )
    }
}

@Composable
private fun EmptyAdminHintCard(message: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GatewaySettingsCard(
    config: SmsGatewayConfig,
    isBusy: Boolean,
    isOnline: Boolean,
    onSave: (SmsGatewayConfig) -> Unit,
    onTestConnectivity: (SmsGatewayConfig) -> Unit
) {
    var intervalStr by remember(config) { mutableStateOf(config.orderIntervalSeconds.toString()) }
    var maxRecStr by remember(config) { mutableStateOf(config.maxRecipientPer24h.toString()) }
    var costStr by remember(config) { mutableStateOf(config.providerCostPerSmsBdt.toString()) }
    var providerName by remember(config) { mutableStateOf(config.providerName) }
    var senderId by remember(config) { mutableStateOf(config.senderId) }
    var gatewayMode by remember(config) { mutableStateOf(config.gatewayMode.ifBlank { "sandbox" }) }
    var sandboxTestNumber by remember(config) { mutableStateOf(config.sandboxTestNumber) }
    var testCooldownStr by remember(config) { mutableStateOf(config.testCooldownSeconds.toString()) }
    var dailyTestCapStr by remember(config) { mutableStateOf(config.dailyTestCap.toString()) }
    var functionsUrl by remember(config) { mutableStateOf(config.functionsBaseUrl) }
    var bkashNum by remember(config) { mutableStateOf(config.bKashMerchantNumber) }
    var nagadNum by remember(config) { mutableStateOf(config.nagadMerchantNumber) }

    fun buildUpdatedConfig(): SmsGatewayConfig = config.copy(
        orderIntervalSeconds = intervalStr.toIntOrNull() ?: 60,
        maxRecipientPer24h = maxRecStr.toIntOrNull() ?: 3,
        providerCostPerSmsBdt = costStr.toDoubleOrNull() ?: 0.35,
        providerName = providerName,
        senderId = senderId,
        gatewayMode = gatewayMode,
        sandboxTestNumber = sandboxTestNumber,
        testCooldownSeconds = testCooldownStr.toIntOrNull() ?: 30,
        dailyTestCap = dailyTestCapStr.toIntOrNull() ?: 20,
        functionsBaseUrl = functionsUrl,
        bKashMerchantNumber = bkashNum,
        nagadMerchantNumber = nagadNum
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = SolucionPrimaryBlue)
                Text("SMS Gateway, Sandbox Mode & Rate Limits", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                "API keys & webhook secrets live exclusively on Cloud Functions environment variables and are never stored in Firestore or APK code.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = gatewayMode != "production",
                    onClick = { gatewayMode = "sandbox" },
                    label = { Text("Test / Sandbox Mode") }
                )
                FilterChip(
                    selected = gatewayMode == "production",
                    onClick = { gatewayMode = "production" },
                    label = { Text("Production Mode") }
                )
            }

            OutlinedTextField(
                value = intervalStr,
                onValueChange = { intervalStr = it },
                label = { Text("Order Cooldown Interval (seconds)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_sms_interval_input")
            )
            OutlinedTextField(
                value = maxRecStr,
                onValueChange = { maxRecStr = it },
                label = { Text("Max SMS / Recipient / 24h") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = costStr,
                onValueChange = { costStr = it },
                label = { Text("Provider Cost per SMS (BDT)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = providerName,
                onValueChange = { providerName = it },
                label = { Text("Gateway Label (SSLWireless / BulkSMSBD / Twilio)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = senderId,
                onValueChange = { senderId = it },
                label = { Text("Registered Masking / Sender ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sandboxTestNumber,
                onValueChange = { sandboxTestNumber = it },
                label = { Text("Verified Test Number Lock (optional, e.g. 017XXXXXXXX)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = testCooldownStr,
                    onValueChange = { testCooldownStr = it },
                    label = { Text("Test Cooldown (s)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dailyTestCapStr,
                    onValueChange = { dailyTestCapStr = it },
                    label = { Text("Daily Test Cap") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = bkashNum,
                onValueChange = { bkashNum = it },
                label = { Text("bKash Merchant Number (Display)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nagadNum,
                onValueChange = { nagadNum = it },
                label = { Text("Nagad Merchant Number (Display)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = functionsUrl,
                onValueChange = { functionsUrl = it },
                label = { Text("Cloud Functions HTTPS Base URL (optional override)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onSave(buildUpdatedConfig()) },
                    enabled = !isBusy && isOnline,
                    modifier = Modifier.weight(1f).testTag("admin_sms_save_gateway_btn")
                ) {
                    Text("Save Config", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onTestConnectivity(buildUpdatedConfig()) },
                    enabled = !isBusy && isOnline,
                    modifier = Modifier.weight(1f).testTag("admin_test_gateway_conn_btn")
                ) {
                    Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Connection")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SafeSmsTestDispatchCard(
    config: SmsGatewayConfig,
    isBusy: Boolean,
    isOnline: Boolean,
    onSendTestSms: (recipientPhone: String, messageBody: String, mode: String) -> Unit
) {
    var testPhone by remember(config.sandboxTestNumber) { mutableStateOf(config.sandboxTestNumber) }
    var testMessage by remember { mutableStateOf("Solución admin SMS verification check.") }
    var testMode by remember(config.gatewayMode) { mutableStateOf(config.gatewayMode.ifBlank { "sandbox" }) }
    var authorizedConsentChecked by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.testTag("admin_send_test_sms_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = SolucionPrimaryBlue)
                Text("Safe SMS Verification Test", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                "Sends 1 single verification message strictly within configured cooldown (${config.testCooldownSeconds}s) and daily cap (${config.dailyTestCap}/day).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = testMode != "production",
                    onClick = { testMode = "sandbox" },
                    label = { Text("Sandbox Dry-Run") }
                )
                FilterChip(
                    selected = testMode == "production",
                    onClick = { testMode = "production" },
                    label = { Text("Live Production Test") }
                )
            }

            OutlinedTextField(
                value = testPhone,
                onValueChange = { testPhone = it },
                label = { Text("Verified Test Mobile Number (e.g. 017XXXXXXXX)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_test_sms_phone_input")
            )
            OutlinedTextField(
                value = testMessage,
                onValueChange = { if (it.length <= 320) testMessage = it },
                label = { Text("Verification Message (${testMessage.length}/320)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("admin_test_sms_message_input")
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = authorizedConsentChecked,
                    onCheckedChange = { authorizedConsentChecked = it },
                    modifier = Modifier.testTag("admin_test_sms_consent_checkbox")
                )
                Text(
                    text = "I confirm this number belongs to an authorized tester and consents to receive 1 test message.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = { onSendTestSms(testPhone, testMessage, testMode) },
                enabled = !isBusy && isOnline && authorizedConsentChecked && testPhone.isNotBlank() && testMessage.isNotBlank(),
                modifier = Modifier.fillMaxWidth().testTag("admin_send_test_sms_btn")
            ) {
                Text(
                    if (testMode == "production") "Send 1 Live Production Test SMS" else "Run Sandbox Validation Test",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditSmsPackageDialog(
    initial: SmsPackage,
    isBusy: Boolean,
    onSave: (SmsPackage) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial.name) }
    var description by remember { mutableStateOf(initial.description) }
    var isUnlimited by remember { mutableStateOf(initial.isUnlimitedPlan) }
    var priceStr by remember { mutableStateOf(if (initial.priceBdt > 0) initial.priceBdt.toString() else "10") }
    var daysStr by remember { mutableStateOf(initial.durationDays.coerceAtLeast(1).toString()) }
    var totalQuotaStr by remember { mutableStateOf(initial.totalSmsQuota.coerceAtLeast(100).toString()) }
    var dailyLimitStr by remember { mutableStateOf(initial.dailyLimit.coerceAtLeast(1).toString()) }
    var monthlyLimitStr by remember { mutableStateOf(initial.monthlyLimit.toString()) }
    var campaignLimitStr by remember { mutableStateOf(initial.campaignLimit.coerceAtLeast(1).toString()) }
    var badgeText by remember { mutableStateOf(initial.badgeText) }
    var active by remember { mutableStateOf(initial.active) }

    val parsedPrice = priceStr.toDoubleOrNull()
    val parsedDays = daysStr.toIntOrNull()
    val isFormValid = name.isNotBlank() &&
        parsedPrice != null && parsedPrice >= 0.0 &&
        parsedDays != null && parsedDays >= 1

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (initial.id.isBlank()) "Create SMS Package" else "Edit SMS Package",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Package Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Unlimited Plan", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = isUnlimited, onCheckedChange = { isUnlimited = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (BDT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = daysStr,
                    onValueChange = { daysStr = it },
                    label = { Text("Days (>=1)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            if (!isUnlimited) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = totalQuotaStr,
                        onValueChange = { totalQuotaStr = it },
                        label = { Text("Total SMS Quota") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthlyLimitStr,
                        onValueChange = { monthlyLimitStr = it },
                        label = { Text("Monthly Cap") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dailyLimitStr,
                    onValueChange = { dailyLimitStr = it },
                    label = { Text("Daily Cap (>=1)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = campaignLimitStr,
                    onValueChange = { campaignLimitStr = it },
                    label = { Text("Batch Cap (>=1)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = badgeText,
                onValueChange = { badgeText = it },
                label = { Text("Badge Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Package Active (Visible to Users)")
                Switch(checked = active, onCheckedChange = { active = it })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onSave(
                            initial.copy(
                                name = name.trim(),
                                description = description.trim(),
                                planType = if (isUnlimited) "unlimited" else "limited",
                                priceBdt = (parsedPrice ?: 10.0).coerceAtLeast(0.0),
                                durationDays = (parsedDays ?: 7).coerceAtLeast(1),
                                totalSmsQuota = if (isUnlimited) 0 else (totalQuotaStr.toIntOrNull() ?: 100).coerceAtLeast(0),
                                dailyLimit = (dailyLimitStr.toIntOrNull() ?: 50).coerceAtLeast(1),
                                monthlyLimit = if (isUnlimited) 0 else (monthlyLimitStr.toIntOrNull() ?: 0).coerceAtLeast(0),
                                campaignLimit = (campaignLimitStr.toIntOrNull() ?: 20).coerceAtLeast(1),
                                badgeText = badgeText.trim().ifBlank { "STANDARD SMS" },
                                active = active
                            )
                        )
                    },
                    enabled = !isBusy && isFormValid,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Package")
                }
            }
        }
    }
}

@Composable
private fun SmsAdminStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SolucionPrimaryBlue
            )
        }
    }
}

@Composable
private fun AdminWalletAdjustmentDialog(
    isBusy: Boolean,
    onSubmit: (uid: String, isRefund: Boolean, amount: Double, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var targetUid by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("50") }
    var isRefund by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Admin Wallet Adjustment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = targetUid, onValueChange = { targetUid = it }, label = { Text("Target User UID") }, singleLine = true)
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (BDT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark as Refund (instead of Deposit)")
                    Switch(checked = isRefund, onCheckedChange = { isRefund = it })
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Invoice / Audit Note") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (targetUid.isNotBlank() && amt > 0.0) {
                        onSubmit(targetUid, isRefund, amt, note)
                    }
                },
                enabled = !isBusy && targetUid.isNotBlank() && (amountStr.toDoubleOrNull() ?: 0.0) > 0.0
            ) {
                Text("Execute Server Credit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
