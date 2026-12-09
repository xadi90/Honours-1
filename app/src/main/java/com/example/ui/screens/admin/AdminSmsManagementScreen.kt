package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.model.SmsGatewayConfig
import com.example.data.model.SmsPackage
import com.example.data.model.SmsPhoneFormatter
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.theme.CrimsonContainerLight
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.SolucionPrimaryBlue
import com.example.ui.viewmodel.SmsPlatformViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSmsManagementScreen(
    smsViewModel: SmsPlatformViewModel,
    totalUsersCount: Int,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        smsViewModel.setAdminModeEnabled(true)
    }

    val packages by smsViewModel.allPackagesAdmin.collectAsStateWithLifecycle()
    val subscriptions by smsViewModel.allSubscriptionsAdmin.collectAsStateWithLifecycle()
    val orders by smsViewModel.allPaymentOrdersAdmin.collectAsStateWithLifecycle()
    val transactions by smsViewModel.allTransactionsAdmin.collectAsStateWithLifecycle()
    val campaigns by smsViewModel.allCampaignsAdmin.collectAsStateWithLifecycle()
    val gatewayConfig by smsViewModel.gatewayConfigAdmin.collectAsStateWithLifecycle()
    val nowMs by smsViewModel.tickerNowMs.collectAsStateWithLifecycle()
    val isBusy by smsViewModel.isBusy.collectAsStateWithLifecycle()
    val statusBanner by smsViewModel.statusBanner.collectAsStateWithLifecycle()
    val errorBanner by smsViewModel.errorBanner.collectAsStateWithLifecycle()

    var selectedSectionTab by rememberSaveable { mutableIntStateOf(0) }
    var dateFilterDays by rememberSaveable { mutableIntStateOf(0) } // 0 = All Time, 1 = 24h, 7 = 7d, 30 = 30d
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var editingPkg by remember { mutableStateOf<SmsPackage?>(null) }
    var showWalletAdjDialog by remember { mutableStateOf(false) }

    val cutoffMs = if (dateFilterDays > 0) nowMs - dateFilterDays * 24L * 60L * 60L * 1000L else 0L
    val filteredTrx = remember(transactions, cutoffMs) {
        transactions.filter { (it.createdAt?.toDate()?.time ?: nowMs) >= cutoffMs }
    }
    val filteredCampaigns = remember(campaigns, cutoffMs) {
        campaigns.filter { (it.createdAt?.toDate()?.time ?: nowMs) >= cutoffMs }
    }

    val activeSubsCount = subscriptions.count { it.isActiveNow(nowMs) }
    val expiredSubsCount = subscriptions.count { !it.isActiveNow(nowMs) }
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
                    onBackClick = onBack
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
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = statusBanner.orEmpty(),
                            color = Emerald600,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (!errorBanner.isNullOrBlank()) {
                    Surface(
                        color = CrimsonContainerLight,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = errorBanner.orEmpty(),
                            color = CrimsonError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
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
                                    SmsAdminStatCard("Active Plans", "$activeSubsCount", Modifier.weight(1f))
                                    SmsAdminStatCard("Expired Plans", "$expiredSubsCount", Modifier.weight(1f))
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
                            items(filteredCampaigns.take(12), key = { it.id }) { camp ->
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

                        1 -> {
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { editingPkg = SmsPackage() },
                                        modifier = Modifier.weight(1f).testTag("admin_new_package_btn")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Create Package")
                                    }
                                    OutlinedButton(
                                        onClick = { smsViewModel.adminSeedStarterPackages() },
                                        enabled = !isBusy,
                                        modifier = Modifier.weight(1f).testTag("admin_seed_sms_packages_btn")
                                    ) {
                                        Text("Seed Templates")
                                    }
                                }
                            }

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
                                        Text(
                                            "Daily ${pkg.dailyLimit} | Monthly ${pkg.monthlyLimit} | Batch ${pkg.campaignLimit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { editingPkg = pkg }) {
                                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Edit")
                                            }
                                            OutlinedButton(onClick = { smsViewModel.adminTogglePackageActive(pkg) }) {
                                                Text(if (pkg.active) "Deactivate" else "Activate")
                                            }
                                            IconButton(onClick = { smsViewModel.adminDeletePackage(pkg.id) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonError)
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
                                    label = { Text("Search UID, TrxID, or Package") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                Button(
                                    onClick = { showWalletAdjDialog = true },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_wallet_adjust_btn")
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Manual Verified Wallet Deposit / Refund")
                                }
                            }

                            val pendingOrders = orders.filter {
                                it.status == "pending" &&
                                    (searchQuery.isBlank() || it.transactionId.contains(searchQuery, true) || it.userId.contains(searchQuery, true))
                            }
                            item {
                                SectionHeader(
                                    title = "Pending Payment Orders (${pendingOrders.size})",
                                    subtitle = "Approve after verifying bKash/Nagad/SSLCommerz TrxID"
                                )
                            }
                            items(pendingOrders, key = { it.id }) { order ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${order.packageName} • ${SmsPhoneFormatter.formatBdt(order.amountBdt)}", fontWeight = FontWeight.Bold)
                                        Text("Method: ${order.paymentMethod} | TrxID: ${order.transactionId} | Sender: ${order.senderNumber}", style = MaterialTheme.typography.bodySmall)
                                        Text("User UID: ${order.userId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { smsViewModel.adminProcessOrder(order.id, approve = true, note = "Verified by Admin") },
                                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Approve")
                                            }
                                            OutlinedButton(
                                                onClick = { smsViewModel.adminProcessOrder(order.id, approve = false, note = "Transaction not matched") }
                                            ) {
                                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Reject")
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
                                        Text("UID: ${sub.userId} | Sent: ${sub.usedSmsCount}", style = MaterialTheme.typography.labelSmall)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { smsViewModel.adminManageSubscription(sub.userId, "extend", 7) }) {
                                                Text("+7 Days")
                                            }
                                            OutlinedButton(onClick = { smsViewModel.adminManageSubscription(sub.userId, "extend", 30) }) {
                                                Text("+30 Days")
                                            }
                                            if (active) {
                                                TextButton(onClick = { smsViewModel.adminManageSubscription(sub.userId, "cancel", 0) }) {
                                                    Text("Cancel", color = CrimsonError)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            item {
                                GatewaySettingsCard(
                                    config = gatewayConfig,
                                    isBusy = isBusy,
                                    onSave = { smsViewModel.adminSaveGatewaySettings(it) }
                                )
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
                smsViewModel.adminSavePackage(updated) { editingPkg = null }
            },
            onDismiss = { editingPkg = null }
        )
    }

    if (showWalletAdjDialog) {
        AdminWalletAdjustmentDialog(
            isBusy = isBusy,
            onSubmit = { uid, isRefund, amount, note ->
                smsViewModel.adminWalletAdjustment(uid, isRefund, amount, note)
                showWalletAdjDialog = false
            },
            onDismiss = { showWalletAdjDialog = false }
        )
    }
}

@Composable
private fun GatewaySettingsCard(
    config: SmsGatewayConfig,
    isBusy: Boolean,
    onSave: (SmsGatewayConfig) -> Unit
) {
    var intervalStr by remember(config) { mutableStateOf(config.orderIntervalSeconds.toString()) }
    var maxRecStr by remember(config) { mutableStateOf(config.maxRecipientPer24h.toString()) }
    var costStr by remember(config) { mutableStateOf(config.providerCostPerSmsBdt.toString()) }
    var providerName by remember(config) { mutableStateOf(config.providerName) }
    var senderId by remember(config) { mutableStateOf(config.senderId) }
    var functionsUrl by remember(config) { mutableStateOf(config.functionsBaseUrl) }
    var bkashNum by remember(config) { mutableStateOf(config.bKashMerchantNumber) }
    var nagadNum by remember(config) { mutableStateOf(config.nagadMerchantNumber) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = SolucionPrimaryBlue)
                Text("SMS Gateway & Rate-Limit Settings", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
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
                label = { Text("Gateway Label (e.g. SSLWireless / BulkSMSBD / Twilio)") },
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
            Button(
                onClick = {
                    onSave(
                        config.copy(
                            orderIntervalSeconds = intervalStr.toIntOrNull() ?: 60,
                            maxRecipientPer24h = maxRecStr.toIntOrNull() ?: 3,
                            providerCostPerSmsBdt = costStr.toDoubleOrNull() ?: 0.35,
                            providerName = providerName,
                            senderId = senderId,
                            functionsBaseUrl = functionsUrl,
                            bKashMerchantNumber = bkashNum,
                            nagadMerchantNumber = nagadNum
                        )
                    )
                },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().testTag("admin_sms_save_gateway_btn")
            ) {
                Text("Save Gateway & Cooldown Config", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EditSmsPackageDialog(
    initial: SmsPackage,
    isBusy: Boolean,
    onSave: (SmsPackage) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var description by remember { mutableStateOf(initial.description) }
    var isUnlimited by remember { mutableStateOf(initial.isUnlimitedPlan) }
    var priceStr by remember { mutableStateOf(if (initial.priceBdt > 0) initial.priceBdt.toString() else "10") }
    var daysStr by remember { mutableStateOf(initial.durationDays.toString()) }
    var totalQuotaStr by remember { mutableStateOf(initial.totalSmsQuota.toString()) }
    var dailyLimitStr by remember { mutableStateOf(initial.dailyLimit.toString()) }
    var monthlyLimitStr by remember { mutableStateOf(initial.monthlyLimit.toString()) }
    var campaignLimitStr by remember { mutableStateOf(initial.campaignLimit.toString()) }
    var badgeText by remember { mutableStateOf(initial.badgeText) }
    var active by remember { mutableStateOf(initial.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Create SMS Package" else "Edit SMS Package", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Package Name") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 2)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Unlimited Monthly Plan", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isUnlimited, onCheckedChange = { isUnlimited = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("Price (BDT)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = daysStr,
                        onValueChange = { daysStr = it },
                        label = { Text("Days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (!isUnlimited) {
                    OutlinedTextField(
                        value = totalQuotaStr,
                        onValueChange = { totalQuotaStr = it },
                        label = { Text("Total SMS Quota") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyLimitStr,
                        onValueChange = { dailyLimitStr = it },
                        label = { Text("Daily Cap") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = campaignLimitStr,
                        onValueChange = { campaignLimitStr = it },
                        label = { Text("Batch Cap") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = badgeText, onValueChange = { badgeText = it }, label = { Text("Badge Label") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Package Active (Visible to Users)")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            name = name,
                            description = description,
                            planType = if (isUnlimited) "unlimited" else "limited",
                            priceBdt = priceStr.toDoubleOrNull() ?: 10.0,
                            durationDays = daysStr.toIntOrNull() ?: 7,
                            totalSmsQuota = totalQuotaStr.toIntOrNull() ?: 100,
                            dailyLimit = dailyLimitStr.toIntOrNull() ?: 100,
                            monthlyLimit = monthlyLimitStr.toIntOrNull() ?: 0,
                            campaignLimit = campaignLimitStr.toIntOrNull() ?: 20,
                            badgeText = badgeText,
                            active = active
                        )
                    )
                },
                enabled = !isBusy && name.isNotBlank()
            ) {
                Text("Save Package")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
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
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
