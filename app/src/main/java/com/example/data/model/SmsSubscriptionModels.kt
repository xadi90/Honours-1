package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class SmsHubTab(val label: String) {
    DASHBOARD("Dashboard"),
    SEND_SMS("SMS"),
    CUSTOM_SMS("Custom SMS"),
    PLANS("Plans"),
    CHAT("Chat"),
    WALLET("Wallet"),
    PROFILE("Profile")
}

@Keep
@IgnoreExtraProperties
data class SmsPackage(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val planType: String = "limited", // "limited" | "unlimited"
    val priceBdt: Double = 0.0,
    val durationDays: Int = 7,
    val totalSmsQuota: Int = 0,
    val dailyLimit: Int = 0,
    val monthlyLimit: Int = 0,
    val campaignLimit: Int = 10,
    val active: Boolean = true,
    val badgeText: String = "STANDARD SMS",
    val featured: Boolean = false,
    val sortOrder: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isUnlimitedPlan: Boolean get() = planType.equals("unlimited", ignoreCase = true)
    val durationLabel: String
        get() = when {
            durationDays == 30 -> "30 Days"
            durationDays % 30 == 0 && durationDays >= 60 -> "${durationDays / 30} Months"
            else -> "$durationDays Days"
        }
}

@Keep
@IgnoreExtraProperties
data class SmsSubscription(
    @DocumentId val id: String = "",
    val userId: String = "",
    val packageId: String = "",
    val packageName: String = "",
    val planType: String = "limited",
    val status: String = "expired", // "active" | "expired" | "cancelled"
    val totalSmsQuota: Int = 0,
    val usedSmsCount: Int = 0,
    val remainingSmsQuota: Int = 0,
    val dailyLimit: Int = 0,
    val monthlyLimit: Int = 0,
    val campaignLimit: Int = 10,
    val dailyUsedCount: Int = 0,
    val monthlyUsedCount: Int = 0,
    val dailyResetDate: String = "",
    val lastSentAtMs: Long = 0L,
    val startedAt: Timestamp? = null,
    val expiresAt: Timestamp? = null,
    val expiresAtMs: Long = 0L,
    val autoRenew: Boolean = false,
    val lastPaymentTransactionId: String = "",
    val updatedAt: Timestamp? = null
) {
    val resolvedExpiresAtMs: Long
        get() = expiresAt?.toDate()?.time ?: expiresAtMs

    fun isActiveNow(nowMs: Long = System.currentTimeMillis()): Boolean {
        return status.equals("active", ignoreCase = true) && resolvedExpiresAtMs > nowMs
    }

    val isUnlimitedPlan: Boolean
        get() = planType.equals("unlimited", ignoreCase = true)

    fun effectiveRemainingSms(): Int {
        return if (isUnlimitedPlan) {
            Int.MAX_VALUE
        } else {
            (totalSmsQuota - usedSmsCount).coerceAtLeast(0)
        }
    }
}

@Keep
@IgnoreExtraProperties
data class SmsWallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val balanceBdt: Double = 0.0,
    val totalDepositedBdt: Double = 0.0,
    val totalSpentBdt: Double = 0.0,
    val totalRefundedBdt: Double = 0.0,
    val currency: String = "BDT",
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "purchase", // "deposit" | "purchase" | "renewal" | "refund"
    val packageId: String = "",
    val packageName: String = "",
    val amountBdt: Double = 0.0,
    val paymentMethod: String = "",
    val referenceId: String = "",
    val invoiceNumber: String = "",
    val status: String = "verified", // "verified" | "pending" | "failed" | "refunded"
    val note: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsPaymentOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val packageId: String = "",
    val packageName: String = "",
    val orderType: String = "package", // "package" | "wallet_deposit"
    val amountBdt: Double = 0.0,
    val paymentMethod: String = "bKash",
    val senderNumber: String = "",
    val transactionId: String = "",
    val status: String = "pending", // "pending" | "verified" | "failed" | "rejected"
    val gatewayReason: String = "",
    val gatewayRef: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsRecipientConsent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val recipientName: String = "",
    val phoneNumber: String = "",
    val phoneNormalized: String = "",
    val consented: Boolean = true,
    val consentSource: String = "In-app explicit opt-in",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsSuppression(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phoneNormalized: String = "",
    val reason: String = "Opt-out / suppressed",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsCampaign(
    @DocumentId val id: String = "",
    val userId: String = "",
    val campaignName: String = "",
    val messageBody: String = "",
    val recipientCount: Int = 0,
    val sentCount: Int = 0,
    val deliveredCount: Int = 0,
    val failedCount: Int = 0,
    val blockedCount: Int = 0,
    val totalCostBdt: Double = 0.0,
    val status: String = "submitted",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsMessageLog(
    @DocumentId val id: String = "",
    val campaignId: String = "",
    val userId: String = "",
    val recipientPhone: String = "",
    val messageBody: String = "",
    val providerMessageId: String = "",
    val status: String = "sent", // "queued" | "sent" | "delivered" | "failed"
    val failureReason: String = "",
    val costBdt: Double = 0.0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsGatewayConfig(
    @DocumentId val id: String = "sms_gateway_config",
    val orderIntervalSeconds: Int = 60,
    val maxRecipientPer24h: Int = 3,
    val providerCostPerSmsBdt: Double = 0.35,
    val providerName: String = "SSLWireless",
    val senderId: String = "SOLUCION",
    val gatewayMode: String = "sandbox", // "sandbox" | "production"
    val sandboxTestNumber: String = "",
    val testCooldownSeconds: Int = 30,
    val dailyTestCap: Int = 20,
    val functionsBaseUrl: String = "",
    val bKashMerchantNumber: String = "",
    val nagadMerchantNumber: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsTestLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val mode: String = "sandbox", // "sandbox" | "production" | "connectivity"
    val provider: String = "",
    val recipientPhone: String = "",
    val messagePreview: String = "",
    val status: String = "sandbox_passed", // "sandbox_passed" | "delivered" | "submitted" | "failed" | "blocked"
    val latencyMs: Long = 0L,
    val errorMessage: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsPublicConfig(
    @DocumentId val id: String = "sms_public_config",
    val orderIntervalSeconds: Int = 60,
    val functionsBaseUrl: String = "",
    val bKashMerchantNumber: String = "",
    val nagadMerchantNumber: String = "",
    val supportNote: String = "Consent-based SMS campaign dispatch. Anti-abuse rate controls active.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class SmsNotificationPrefs(
    val packageActivation: Boolean = true,
    val expiryReminder: Boolean = true,
    val paymentAlerts: Boolean = true,
    val campaignReports: Boolean = true,
    val promoOffers: Boolean = true
)

object SmsPhoneFormatter {
    private val e164Regex = Regex("""^\+[1-9]\d{7,14}$""")

    fun normalizeToE164(raw: String): String? {
        val cleaned = raw.replace(Regex("""[\s\-().]"""), "").trim()
        if (cleaned.isBlank()) return null
        val candidate = when {
            cleaned.matches(Regex("""^01[3-9]\d{8}$""")) -> "+880${cleaned.drop(1)}"
            cleaned.matches(Regex("""^8801[3-9]\d{8}$""")) -> "+$cleaned"
            cleaned.matches(Regex("""^1[3-9]\d{8}$""")) -> "+880$cleaned"
            cleaned.startsWith("00") && cleaned.length > 8 -> "+${cleaned.drop(2)}"
            else -> cleaned
        }
        return candidate.takeIf { e164Regex.matches(it) }
    }

    fun formatCountdown(expiresAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        val diff = (expiresAtMs - nowMs).coerceAtLeast(0L)
        if (diff <= 0L) return "Expired"
        val totalSeconds = diff / 1000L
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%dd %dh %dm %ds", days, hours, minutes, seconds)
    }

    fun formatBdt(amount: Double): String {
        return String.format(Locale.US, "৳%.2f", amount)
    }
}
