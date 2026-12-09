package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.data.model.SmsCampaign
import com.example.data.model.SmsMessageLog
import com.example.data.model.SmsPackage
import com.example.data.model.SmsPhoneFormatter
import com.example.data.model.SmsPublicConfig
import com.example.data.model.SmsRecipientConsent
import com.example.data.model.SmsSubscription
import com.example.data.model.SmsWallet
import com.example.data.model.WalletTransaction
import com.example.ui.screens.sms.PackagesScreen
import com.example.ui.screens.sms.SendSmsScreen
import com.example.ui.screens.sms.WalletScreen
import com.example.ui.theme.HonoursSolutionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

class SmsPhoneAndModelUnitTest {

    @Test
    fun smsPhoneFormatter_normalizesE164AndFormatsCountdownAndQuota() {
        assertEquals("+8801712345678", SmsPhoneFormatter.normalizeToE164("01712-345 678"))
        assertEquals("+8801878864913", SmsPhoneFormatter.normalizeToE164("8801878864913"))
        assertEquals("+8801911223344", SmsPhoneFormatter.normalizeToE164("+8801911223344"))
        assertEquals("+14155552671", SmsPhoneFormatter.normalizeToE164("+1 (415) 555-2671"))
        assertNull(SmsPhoneFormatter.normalizeToE164("1234"))

        val now = 1_700_000_000_000L
        val target = now + ((6L * 86400L) + (20L * 3600L) + (20L * 60L) + 51L) * 1000L
        assertEquals("6d 20h 20m 51s", SmsPhoneFormatter.formatCountdown(target, now))
        assertEquals("Expired", SmsPhoneFormatter.formatCountdown(now - 5000L, now))
        assertEquals("৳250.50", SmsPhoneFormatter.formatBdt(250.5))

        val limitedSub = SmsSubscription(
            id = "u1",
            userId = "u1",
            packageId = "pkg_7d",
            planType = "limited",
            status = "active",
            totalSmsQuota = 250,
            usedSmsCount = 40,
            expiresAtMs = now + 3600_000L
        )
        assertTrue(limitedSub.isActiveNow(now))
        assertFalse(limitedSub.isUnlimitedPlan)
        assertEquals(210, limitedSub.effectiveRemainingSms())
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class SmsPlatformAndSubscriptionTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun packagesScreen_displaysActiveAndBuyPlansAndOpensCheckoutDialog() {
        val now = 1_700_000_000_000L
        var purchasedWalletPkgId = ""
        val activePkg = SmsPackage(
            id = "pkg_7d",
            name = "Starter SMS 7 Days",
            planType = "unlimited",
            priceBdt = 10.0,
            durationDays = 7,
            dailyLimit = 25,
            campaignLimit = 5,
            active = true
        )
        val monthlyPkg = SmsPackage(
            id = "pkg_30d",
            name = "Pro SMS 30 Days",
            planType = "unlimited",
            priceBdt = 20.0,
            durationDays = 30,
            dailyLimit = 80,
            campaignLimit = 20,
            active = true
        )
        val activeSub = SmsSubscription(
            id = "usr_1",
            userId = "usr_1",
            packageId = "pkg_7d",
            packageName = "Starter SMS 7 Days",
            planType = "unlimited",
            status = "active",
            expiresAtMs = now + 5 * 86400_000L
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                PackagesScreen(
                    packages = listOf(activePkg, monthlyPkg),
                    subscription = activeSub,
                    wallet = SmsWallet(userId = "usr_1", balanceBdt = 120.0),
                    publicConfig = SmsPublicConfig(bKashMerchantNumber = "01700000000"),
                    nowMs = now,
                    isBusy = false,
                    onBuyWithWallet = { purchasedWalletPkgId = it.id },
                    onSubmitGatewayOrder = { _, _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Starter SMS 7 Days").assertIsDisplayed()
        composeRule.onNodeWithTag("sms_package_action_pkg_30d").performScrollTo()
        composeRule.onNodeWithText("Pro SMS 30 Days").assertIsDisplayed()
        composeRule.onNodeWithText("RENEW PLAN").assertIsDisplayed()
        composeRule.onNodeWithText("BUY NOW").assertIsDisplayed()

        // Tap BUY NOW on Pro SMS 30 Days -> opens checkout modal
        composeRule.onNodeWithTag("sms_package_action_pkg_30d").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Merchant bKash: 01700000000").assertIsDisplayed()
        composeRule.onNodeWithTag("checkout_pay_wallet_btn").performClick()

        assertEquals("pkg_30d", purchasedWalletPkgId)
    }

    @Test
    fun sendSmsScreen_requiresOptInConsentAndShowsLivePreviewAndCountdown() {
        val now = 1_700_000_000_000L
        var dispatchedPhone = ""
        var dispatchedBody = ""
        var dispatchedConsentSave = false

        val sub = SmsSubscription(
            id = "usr_1",
            userId = "usr_1",
            packageId = "pkg_7d",
            packageName = "Unlimited 7 Days",
            planType = "unlimited",
            status = "active",
            dailyLimit = 40,
            dailyUsedCount = 2,
            expiresAtMs = now + ((6L * 86400L) + (20L * 3600L) + (20L * 60L) + 51L) * 1000L
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                SendSmsScreen(
                    subscription = sub,
                    consents = listOf(
                        SmsRecipientConsent(
                            id = "c1",
                            userId = "usr_1",
                            recipientName = "Amina",
                            phoneNormalized = "+8801811223344",
                            consented = true
                        )
                    ),
                    campaigns = listOf(
                        SmsCampaign(
                            id = "camp_1",
                            campaignName = "Class Notice",
                            messageBody = "Exam starts at 10 AM.",
                            recipientCount = 1,
                            deliveredCount = 1,
                            status = "delivered"
                        )
                    ),
                    messageLogs = listOf(
                        SmsMessageLog(
                            id = "log_1",
                            campaignId = "camp_1",
                            recipientPhone = "+8801811223344",
                            status = "delivered"
                        )
                    ),
                    orderIntervalSeconds = 60,
                    nowMs = now,
                    isBusy = false,
                    onSendSms = { phone, msg, saveConsent ->
                        dispatchedPhone = phone
                        dispatchedBody = msg
                        dispatchedConsentSave = saveConsent
                    },
                    onOpenPlans = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Send SMS").assertIsDisplayed()
        composeRule.onNodeWithText("PLAN: UNLIMITED").assertIsDisplayed()
        composeRule.onNodeWithTag("sms_dispatch_button").performScrollTo()
        composeRule.onNodeWithText("Order interval set by Admin: 60s between orders").assertIsDisplayed()

        // Dispatch disabled until valid number, message, and explicit consent
        composeRule.onNodeWithTag("sms_dispatch_button").assertIsNotEnabled()

        composeRule.onNodeWithTag("sms_recipient_input").performScrollTo().performTextReplacement("01712345678")
        composeRule.onNodeWithTag("sms_message_composer_input").performScrollTo().performTextReplacement("Class postponed to Sunday 10 AM.")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sms_message_preview_card").performScrollTo().assertIsDisplayed()

        // Still disabled without checking opt-in consent box
        composeRule.onNodeWithTag("sms_dispatch_button").performScrollTo().assertIsNotEnabled()

        composeRule.onNodeWithTag("sms_consent_confirm_row").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sms_dispatch_button").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()

        assertEquals("01712345678", dispatchedPhone)
        assertEquals("Class postponed to Sunday 10 AM.", dispatchedBody)
        assertTrue(dispatchedConsentSave)
    }

    @Test
    fun walletScreen_showsBalanceHeroAndOpensTransactionInvoiceDialog() {
        val trx = WalletTransaction(
            id = "trx_901",
            userId = "usr_1",
            type = "deposit",
            packageName = "Wallet Deposit",
            amountBdt = 500.0,
            paymentMethod = "bKash",
            referenceId = "BKS778899",
            invoiceNumber = "INV-2026-9901",
            status = "verified"
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                WalletScreen(
                    wallet = SmsWallet(
                        userId = "usr_1",
                        balanceBdt = 490.0,
                        totalDepositedBdt = 500.0,
                        totalSpentBdt = 10.0
                    ),
                    transactions = listOf(trx),
                    paymentOrders = emptyList(),
                    publicConfig = SmsPublicConfig(),
                    isBusy = false,
                    onDepositSubmit = { _, _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("sms_wallet_hero_card").assertIsDisplayed()
        composeRule.onNodeWithText("৳490.00").assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_trx_card_trx_901").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Invoice INV-2026-9901").assertIsDisplayed()
        composeRule.onNodeWithText("Reference ID: BKS778899").assertIsDisplayed()
    }
}
