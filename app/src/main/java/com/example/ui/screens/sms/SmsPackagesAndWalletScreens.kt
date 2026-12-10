package com.example.ui.screens.sms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.SmsPackage
import com.example.data.model.SmsPaymentOrder
import com.example.data.model.SmsPhoneFormatter
import com.example.data.model.SmsPublicConfig
import com.example.data.model.SmsSubscription
import com.example.data.model.SmsWallet
import com.example.data.model.WalletTransaction
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.SoftGlassSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.KeyFingerIndexRight
import com.example.ui.theme.KeyFingerPinkyRight
import com.example.ui.theme.SolucionPrimaryBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PackagesScreen(
    packages: List<SmsPackage>,
    subscription: SmsSubscription?,
    wallet: SmsWallet,
    publicConfig: SmsPublicConfig,
    nowMs: Long,
    isBusy: Boolean,
    onBuyWithWallet: (SmsPackage) -> Unit,
    onSubmitGatewayOrder: (
        packageItem: SmsPackage,
        paymentMethod: String,
        senderNumber: String,
        transactionId: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var checkoutPackage by remember { mutableStateOf<SmsPackage?>(null) }
    val isSubActive = subscription?.isActiveNow(nowMs) == true

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Section header matching Screenshot 1
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(KeyFingerIndexRight)
                    )
                    Text(
                        text = "Standard SMS Packages",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                MinimalBadgeChip(
                    text = "${packages.size} plans",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (packages.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    title = "No Active SMS Packages",
                    message = "Admin can publish dynamic Starter, Standard, Pro, or Custom packages from the Admin Panel.",
                    modifier = Modifier.widthIn(max = 600.dp)
                )
            }
        } else {
            items(packages, key = { it.id }) { pkg ->
                val isCurrentActivePlan = isSubActive && subscription?.packageId == pkg.id
                SmsPackageCard(
                    pkg = pkg,
                    isActivePlan = isCurrentActivePlan,
                    onActionClick = { checkoutPackage = pkg }
                )
            }
        }
    }

    checkoutPackage?.let { selectedPkg ->
        SmsCheckoutDialog(
            title = if (isSubActive && subscription?.packageId == selectedPkg.id) {
                "Renew ${selectedPkg.name}"
            } else {
                "Activate ${selectedPkg.name}"
            },
            amountBdt = selectedPkg.priceBdt,
            walletBalanceBdt = wallet.balanceBdt,
            publicConfig = publicConfig,
            allowWalletPay = true,
            isBusy = isBusy,
            onDismiss = { checkoutPackage = null },
            onPayWithWallet = {
                onBuyWithWallet(selectedPkg)
                checkoutPackage = null
            },
            onSubmitGateway = { method, sender, trx ->
                onSubmitGatewayOrder(selectedPkg, method, sender, trx) {
                    checkoutPackage = null
                }
            }
        )
    }
}

@Composable
fun SmsPackageCard(
    pkg: SmsPackage,
    isActivePlan: Boolean,
    onActionClick: () -> Unit
) {
    val cardBorderColor = if (isActivePlan) Emerald600 else Color(0xFF4F46E5).copy(alpha = 0.25f)
    SoftGlassSurface(
        shape = RoundedCornerShape(24.dp),
        elevation = if (isActivePlan) 6.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .border(
                width = if (isActivePlan) 2.dp else 1.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(24.dp)
            )
            .testTag("sms_package_card_${pkg.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top indigo-violet accent bar matching Screenshot 1
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            if (isActivePlan) listOf(Emerald600, Color(0xFF10B981))
                            else listOf(SolucionPrimaryBlue, KeyFingerIndexRight, KeyFingerPinkyRight)
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEAE8FF),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = pkg.name,
                                    tint = KeyFingerIndexRight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        MinimalBadgeChip(
                            text = pkg.badgeText.uppercase().ifBlank { "STANDARD SMS" },
                            containerColor = Color(0xFFEEECFF),
                            contentColor = KeyFingerIndexRight
                        )
                    }
                    if (isActivePlan) {
                        MinimalBadgeChip(
                            text = "✓ ACTIVE",
                            containerColor = Emerald100,
                            contentColor = Emerald600
                        )
                    }
                }

                Text(
                    text = pkg.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                if (pkg.description.isNotBlank()) {
                    Text(
                        text = pkg.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Price + Duration inner card matching Screenshot 1
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val priceDisplay = if (pkg.priceBdt % 1.0 == 0.0) "৳${pkg.priceBdt.toInt()}" else "৳${pkg.priceBdt}"
                            Text(
                                text = priceDisplay,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "BDT",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Duration",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = pkg.durationLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Quota Summary bar matching Screenshot 1
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE0E7FF),
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Included",
                                        tint = KeyFingerIndexRight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Daily ${pkg.dailyLimit} • Batch ${pkg.campaignLimit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (pkg.isUnlimitedPlan) {
                                Icon(
                                    imageVector = Icons.Default.AllInclusive,
                                    contentDescription = "Unlimited",
                                    tint = KeyFingerIndexRight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Unlimited",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = KeyFingerIndexRight
                                )
                            } else {
                                Text(
                                    text = "${pkg.totalSmsQuota} SMS",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SolucionPrimaryBlue
                                )
                            }
                        }
                    }
                }

                // CTA Button matching Screenshot 1
                Button(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActivePlan) Emerald600 else KeyFingerIndexRight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sms_package_action_${pkg.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isActivePlan) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("RENEW PLAN", fontWeight = FontWeight.ExtraBold, color = Color.White)
                        } else {
                            Text("BUY NOW", fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "Instant top-up via Wallet / bKash / Nagad / SSLCommerz",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun WalletScreen(
    wallet: SmsWallet,
    transactions: List<WalletTransaction>,
    paymentOrders: List<SmsPaymentOrder>,
    publicConfig: SmsPublicConfig,
    isBusy: Boolean,
    onDepositSubmit: (amountBdt: Double, method: String, sender: String, trxId: String, onDone: () -> Unit) -> Unit
) {
    var showDepositDialog by remember { mutableStateOf(false) }
    var depositAmountText by rememberSaveable { mutableStateOf("100") }
    var selectedInvoiceTrx by remember { mutableStateOf<WalletTransaction?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1D4ED8), Color(0xFF5B21B6))
                        )
                    )
                    .padding(22.dp)
                    .testTag("sms_wallet_hero_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "WALLET BALANCE",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = SmsPhoneFormatter.formatBdt(wallet.balanceBdt),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricPillDark("Deposited", SmsPhoneFormatter.formatBdt(wallet.totalDepositedBdt), Modifier.weight(1f))
                        MetricPillDark("Total Spent", SmsPhoneFormatter.formatBdt(wallet.totalSpentBdt), Modifier.weight(1f))
                        MetricPillDark("Refunds", SmsPhoneFormatter.formatBdt(wallet.totalRefundedBdt), Modifier.weight(1f))
                    }

                    Button(
                        onClick = { showDepositDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SolucionPrimaryBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wallet_add_funds_btn")
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("Add Funds via bKash / Nagad / SSLCommerz", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (paymentOrders.isNotEmpty()) {
            item {
                Text(
                    text = "Submitted Payment Orders",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            }
            items(paymentOrders.take(6), key = { it.id }) { order ->
                SoftGlassSurface(
                    shape = RoundedCornerShape(16.dp),
                    elevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${order.packageName} • ${SmsPhoneFormatter.formatBdt(order.amountBdt)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            MinimalBadgeChip(
                                text = order.status.uppercase(),
                                containerColor = when (order.status) {
                                    "verified" -> Emerald100
                                    "failed", "rejected" -> Color(0xFFFEE2E2)
                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                },
                                contentColor = when (order.status) {
                                    "verified" -> Emerald600
                                    "failed", "rejected" -> CrimsonError
                                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }
                        Text(
                            text = "${order.paymentMethod} • TrxID: ${order.transactionId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (order.gatewayReason.isNotBlank()) {
                            Text(
                                text = order.gatewayReason,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Verified Wallet Ledger & Invoices",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            )
        }

        if (transactions.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Default.ReceiptLong,
                    title = "No Verified Transactions Yet",
                    message = "Deposits, package purchases, renewals, and refunds will appear here with downloadable invoice references.",
                    modifier = Modifier.widthIn(max = 600.dp)
                )
            }
        } else {
            items(transactions, key = { it.id }) { trx ->
                val isCredit = trx.type == "deposit" || trx.type == "refund"
                SoftGlassSurface(
                    onClick = { selectedInvoiceTrx = trx },
                    shape = RoundedCornerShape(16.dp),
                    elevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .testTag("wallet_trx_card_${trx.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = trx.note.ifBlank { "${trx.type.uppercase()} (${trx.paymentMethod})" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Invoice: ${trx.invoiceNumber.ifBlank { trx.id.take(10) }} • ${trx.paymentMethod}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${if (isCredit) "+" else "-"}${SmsPhoneFormatter.formatBdt(trx.amountBdt)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCredit) Emerald600 else SolucionPrimaryBlue
                            )
                            Text(
                                text = "View Invoice",
                                style = MaterialTheme.typography.labelSmall,
                                color = KeyFingerIndexRight
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDepositDialog) {
        val parsedAmount = depositAmountText.toDoubleOrNull() ?: 0.0
        SmsCheckoutDialog(
            title = "Deposit to Wallet",
            amountBdt = parsedAmount,
            walletBalanceBdt = wallet.balanceBdt,
            publicConfig = publicConfig,
            allowWalletPay = false,
            customAmountEditable = true,
            customAmountText = depositAmountText,
            onCustomAmountChange = { depositAmountText = it },
            isBusy = isBusy,
            onDismiss = { showDepositDialog = false },
            onPayWithWallet = {},
            onSubmitGateway = { method, sender, trx ->
                if (parsedAmount > 0.0) {
                    onDepositSubmit(parsedAmount, method, sender, trx) {
                        showDepositDialog = false
                    }
                }
            }
        )
    }

    selectedInvoiceTrx?.let { trx ->
        val dateText = trx.createdAt?.toDate()?.let {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(it)
        } ?: "Verified"
        AlertDialog(
            onDismissRequest = { selectedInvoiceTrx = null },
            icon = { Icon(Icons.Default.Verified, contentDescription = null, tint = Emerald600) },
            title = { Text("Invoice ${trx.invoiceNumber.ifBlank { trx.id }}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Type: ${trx.type.uppercase()}")
                    if (trx.packageName.isNotBlank()) Text("Package: ${trx.packageName}")
                    Text("Amount: ${SmsPhoneFormatter.formatBdt(trx.amountBdt)}")
                    Text("Method: ${trx.paymentMethod}")
                    Text("Reference ID: ${trx.referenceId}")
                    Text("Status: ${trx.status.uppercase()}")
                    Text("Timestamp: $dateText")
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedInvoiceTrx = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun MetricPillDark(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmsCheckoutDialog(
    title: String,
    amountBdt: Double,
    walletBalanceBdt: Double,
    publicConfig: SmsPublicConfig,
    allowWalletPay: Boolean,
    customAmountEditable: Boolean = false,
    customAmountText: String = "",
    onCustomAmountChange: (String) -> Unit = {},
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onPayWithWallet: () -> Unit,
    onSubmitGateway: (paymentMethod: String, senderNumber: String, transactionId: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMethod by remember { mutableStateOf("bKash") }
    var senderNumber by remember { mutableStateOf("") }
    var transactionId by remember { mutableStateOf("") }

    val methods = listOf("bKash", "Nagad", "SSLCommerz", "Rocket")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )

            if (customAmountEditable) {
                OutlinedTextField(
                    value = customAmountText,
                    onValueChange = onCustomAmountChange,
                    label = { Text("Deposit Amount (BDT)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_amount_input")
                )
            } else {
                Text(
                    text = "Payable: ${SmsPhoneFormatter.formatBdt(amountBdt)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SolucionPrimaryBlue
                )
            }

            if (allowWalletPay) {
                val enoughWallet = walletBalanceBdt >= amountBdt
                Button(
                    onClick = onPayWithWallet,
                    enabled = !isBusy && enoughWallet,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_pay_wallet_btn")
                ) {
                    Text(
                        text = if (enoughWallet) {
                            "Instant Pay from Wallet (${SmsPhoneFormatter.formatBdt(walletBalanceBdt)})"
                        } else {
                            "Wallet Balance Insufficient (${SmsPhoneFormatter.formatBdt(walletBalanceBdt)})"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider()
                Text(
                    text = "Or pay via verified Payment Gateway:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                methods.chunked(2).forEach { rowMethods ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowMethods.forEach { method ->
                            FilterChip(
                                selected = selectedMethod == method,
                                onClick = { selectedMethod = method },
                                label = { Text(method, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            val merchantNote = when (selectedMethod) {
                "bKash" -> publicConfig.bKashMerchantNumber.takeIf { it.isNotBlank() }?.let { "Merchant bKash: $it" }
                "Nagad" -> publicConfig.nagadMerchantNumber.takeIf { it.isNotBlank() }?.let { "Merchant Nagad: $it" }
                else -> "Enter your verified $selectedMethod Val ID / TrxID."
            } ?: "Enter your $selectedMethod transaction details for Cloud Function verification."
            Text(
                text = merchantNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = senderNumber,
                onValueChange = { senderNumber = it },
                label = { Text("Sender Number") },
                placeholder = { Text("01XXXXXXXXX") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_sender_input")
            )

            OutlinedTextField(
                value = transactionId,
                onValueChange = { transactionId = it },
                label = { Text("Transaction ID / Val ID") },
                placeholder = { Text("e.g. BKS8X92...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_trx_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.size(8.dp))
                Button(
                    onClick = { onSubmitGateway(selectedMethod, senderNumber, transactionId) },
                    enabled = !isBusy && amountBdt > 0.0 && senderNumber.trim().length >= 6 && transactionId.trim().length >= 4,
                    modifier = Modifier.testTag("checkout_submit_gateway_btn")
                ) {
                    if (isBusy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Text("Verify & Submit")
                }
            }
        }
    }
}
