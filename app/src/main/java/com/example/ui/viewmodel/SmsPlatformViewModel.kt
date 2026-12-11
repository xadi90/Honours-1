package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.SmsCampaign
import com.example.data.model.SmsGatewayConfig
import com.example.data.model.SmsHubTab
import com.example.data.model.SmsMessageLog
import com.example.data.model.SmsNotificationPrefs
import com.example.data.model.SmsPackage
import com.example.data.model.SmsPaymentOrder
import com.example.data.model.SmsPhoneFormatter
import com.example.data.model.SmsPublicConfig
import com.example.data.model.SmsRecipientConsent
import com.example.data.model.SmsSubscription
import com.example.data.model.SmsSuppression
import com.example.data.model.SmsTestLog
import com.example.data.model.SmsWallet
import com.example.data.model.UiState
import com.example.data.model.WalletTransaction
import com.example.data.repository.SmsPlatformRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SmsPlatformViewModel(
    private val repository: SmsPlatformRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(SmsHubTab.SEND_SMS)
    val selectedTab: StateFlow<SmsHubTab> = _selectedTab.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private val _adminModeEnabled = MutableStateFlow(false)

    // Live 1-second ticker for subscription expiry countdown & cooldown interval
    val tickerNowMs: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), System.currentTimeMillis())

    val activePackages: StateFlow<List<SmsPackage>> =
        repository.observeActivePackages(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subscription: StateFlow<SmsSubscription?> =
        repository.observeUserSubscription(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val wallet: StateFlow<SmsWallet> =
        repository.observeUserWallet(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SmsWallet(userId = currentUserId))

    val transactions: StateFlow<List<WalletTransaction>> =
        repository.observeUserTransactions(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentOrders: StateFlow<List<SmsPaymentOrder>> =
        repository.observeUserPaymentOrders(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consents: StateFlow<List<SmsRecipientConsent>> =
        repository.observeUserConsents(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suppressions: StateFlow<List<SmsSuppression>> =
        repository.observeUserSuppressions(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val campaigns: StateFlow<List<SmsCampaign>> =
        repository.observeUserCampaigns(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messageLogs: StateFlow<List<SmsMessageLog>> =
        repository.observeUserMessages(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publicConfig: StateFlow<SmsPublicConfig> =
        repository.observePublicConfig()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SmsPublicConfig())

    val notificationPrefs: StateFlow<SmsNotificationPrefs> =
        repository.observeNotificationPrefs(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SmsNotificationPrefs())

    // Admin streams — gated behind _adminModeEnabled so normal users never open admin-only queries
    val allPackagesAdminState: StateFlow<UiState<List<SmsPackage>>> = adminGatedStateFlow {
        repository.observeAllPackagesAdminState()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val allPackagesAdmin: StateFlow<List<SmsPackage>> = allPackagesAdminState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubscriptionsAdminState: StateFlow<UiState<List<SmsSubscription>>> = adminGatedStateFlow {
        repository.observeAllSubscriptionsAdminState()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val allSubscriptionsAdmin: StateFlow<List<SmsSubscription>> = allSubscriptionsAdminState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPaymentOrdersAdminState: StateFlow<UiState<List<SmsPaymentOrder>>> = adminGatedStateFlow {
        repository.observeAllPaymentOrdersAdminState()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val allPaymentOrdersAdmin: StateFlow<List<SmsPaymentOrder>> = allPaymentOrdersAdminState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactionsAdminState: StateFlow<UiState<List<WalletTransaction>>> = adminGatedStateFlow {
        repository.observeAllTransactionsAdminState()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val allTransactionsAdmin: StateFlow<List<WalletTransaction>> = allTransactionsAdminState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCampaignsAdminState: StateFlow<UiState<List<SmsCampaign>>> = adminGatedStateFlow {
        repository.observeAllCampaignsAdminState()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val allCampaignsAdmin: StateFlow<List<SmsCampaign>> = allCampaignsAdminState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val smsTestLogsAdmin: StateFlow<List<SmsTestLog>> = adminGatedStateFlow {
        repository.observeSmsTestLogsAdminState()
    }
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gatewayConfigAdminState: StateFlow<UiState<SmsGatewayConfig>> = _adminModeEnabled
        .flatMapLatest { enabled ->
            if (enabled) repository.observeGatewayConfigAdminState() else flowOf(UiState.Success(SmsGatewayConfig()))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    val gatewayConfigAdmin: StateFlow<SmsGatewayConfig> = gatewayConfigAdminState
        .map { (it as? UiState.Success)?.data ?: SmsGatewayConfig() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SmsGatewayConfig())

    val adminStreamError: StateFlow<String?> = combine(
        listOf(
            allPackagesAdminState,
            allSubscriptionsAdminState,
            allPaymentOrdersAdminState,
            allTransactionsAdminState,
            allCampaignsAdminState,
            gatewayConfigAdminState
        )
    ) { states ->
        states.filterIsInstance<UiState.Error>().firstOrNull()?.message
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isAdminInitialLoading: StateFlow<Boolean> = combine(
        _adminModeEnabled,
        allPackagesAdminState,
        allPaymentOrdersAdminState
    ) { enabled, pkgState, ordState ->
        enabled && (pkgState is UiState.Loading || ordState is UiState.Loading)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private fun <T> adminGatedStateFlow(provider: () -> Flow<UiState<T>>): Flow<UiState<T>> =
        _adminModeEnabled.flatMapLatest { enabled ->
            if (enabled) provider() else flowOf(UiState.Idle)
        }

    fun setAdminModeEnabled(enabled: Boolean) {
        if (_adminModeEnabled.value != enabled) {
            _adminModeEnabled.value = enabled
            if (enabled) {
                repository.triggerAdminRefresh()
            }
        }
    }

    fun refreshAdminData() {
        clearBanners()
        repository.triggerAdminRefresh()
    }

    fun selectTab(tab: SmsHubTab) {
        _selectedTab.value = tab
    }

    fun clearBanners() {
        _statusBanner.value = null
        _errorBanner.value = null
    }

    fun syncNotifications(context: Context) {
        viewModelScope.launch {
            repository.syncFcmTokenAndChannel(context)
        }
    }

    fun updateNotificationPrefs(prefs: SmsNotificationPrefs) {
        viewModelScope.launch {
            repository.saveNotificationPrefs(prefs)
                .onSuccess { _statusBanner.value = "Notification preferences saved." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Failed to save notification settings." }
        }
    }

    fun addRecipientConsent(
        name: String,
        rawPhone: String,
        consentSource: String = "Explicit user opt-in"
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            repository.saveRecipientConsent(
                recipientName = name,
                rawPhone = rawPhone,
                consented = true,
                consentSource = consentSource
            ).onSuccess { normalized ->
                _statusBanner.value = "Opt-in consent saved for $normalized"
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Unable to save consent."
            }
            _isBusy.value = false
        }
    }

    fun deleteConsent(consentId: String) {
        viewModelScope.launch {
            repository.removeRecipientConsent(consentId)
                .onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun suppressNumber(rawPhone: String, reason: String = "Recipient requested STOP") {
        viewModelScope.launch {
            repository.addSuppressionNumber(rawPhone, reason)
                .onSuccess { _statusBanner.value = "Number added to suppression list." }
                .onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun removeSuppression(suppressionId: String) {
        viewModelScope.launch {
            repository.removeSuppressionNumber(suppressionId)
                .onFailure { _errorBanner.value = it.localizedMessage }
        }
    }

    fun purchasePackageUsingWallet(packageItem: SmsPackage) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            repository.purchaseWithWallet(
                packageId = packageItem.id,
                functionsBaseUrl = publicConfig.value.functionsBaseUrl
            ).onSuccess { out ->
                _statusBanner.value = out.message
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Wallet checkout failed."
            }
            _isBusy.value = false
        }
    }

    fun submitPaymentOrder(
        orderType: String,
        packageItem: SmsPackage?,
        amountBdt: Double,
        paymentMethod: String,
        senderNumber: String,
        transactionId: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            repository.submitAndVerifyPaymentOrder(
                orderType = orderType,
                packageItem = packageItem,
                amountBdt = amountBdt,
                paymentMethod = paymentMethod,
                senderNumber = senderNumber,
                transactionId = transactionId,
                functionsBaseUrl = publicConfig.value.functionsBaseUrl
            ).onSuccess { out ->
                _statusBanner.value = out.message
                onComplete()
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Payment verification failed."
            }
            _isBusy.value = false
        }
    }

    /**
     * Dispatches consent-verified SMS campaign.
     * If `confirmOptInAndSave` is true, records recipient opt-in consent first before dispatching via Cloud Functions.
     */
    fun sendConsentVerifiedSms(
        campaignName: String,
        rawRecipients: List<String>,
        messageBody: String,
        confirmOptInAndSave: Boolean,
        consentNote: String = "Explicit recipient opt-in confirmed",
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()

            val cleanedPhones = rawRecipients.mapNotNull { SmsPhoneFormatter.normalizeToE164(it) }.distinct()
            if (cleanedPhones.isEmpty()) {
                _errorBanner.value = "Enter at least one valid mobile number (e.g. 017XXXXXXXX or +88017XXXXXXXX)."
                _isBusy.value = false
                return@launch
            }
            val cleanBody = messageBody.trim()
            if (cleanBody.isEmpty()) {
                _errorBanner.value = "Enter an SMS message to send."
                _isBusy.value = false
                return@launch
            }

            if (confirmOptInAndSave) {
                for (phone in cleanedPhones) {
                    val saveRes = repository.saveRecipientConsent(
                        recipientName = "Campaign Recipient",
                        rawPhone = phone,
                        consented = true,
                        consentSource = consentNote
                    )
                    if (saveRes.isFailure) {
                        _errorBanner.value = saveRes.exceptionOrNull()?.localizedMessage ?: "Failed to record consent."
                        _isBusy.value = false
                        return@launch
                    }
                }
            }

            repository.dispatchConsentedSmsCampaign(
                campaignName = campaignName,
                recipients = cleanedPhones,
                messageBody = cleanBody,
                functionsBaseUrl = publicConfig.value.functionsBaseUrl
            ).onSuccess { out ->
                _statusBanner.value = out.message
                onSuccess()
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Failed to dispatch SMS campaign."
            }
            _isBusy.value = false
        }
    }

    // ---- ADMIN OPERATIONS ----

    fun adminSavePackage(pkg: SmsPackage, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            repository.adminSavePackage(pkg)
                .onSuccess {
                    _statusBanner.value = "Package '${pkg.name}' saved."
                    onDone()
                }
                .onFailure {
                    _errorBanner.value = it.localizedMessage ?: "Failed to save package."
                }
            _isBusy.value = false
        }
    }

    fun adminDeletePackage(packageId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            repository.adminDeletePackage(packageId)
                .onSuccess { _statusBanner.value = "Package deleted." }
                .onFailure { _errorBanner.value = it.localizedMessage }
            _isBusy.value = false
        }
    }

    fun adminTogglePackageActive(pkg: SmsPackage) {
        adminSavePackage(pkg.copy(active = !pkg.active))
    }

    fun adminSeedStarterPackages() {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val url = gatewayConfigAdmin.value.functionsBaseUrl.ifBlank { publicConfig.value.functionsBaseUrl }
            repository.adminSeedStarterPackages(url)
                .onSuccess { count ->
                    _statusBanner.value = "Seeded $count starter SMS packages (7d / 30d / 90d / Custom)."
                }
                .onFailure {
                    _errorBanner.value = it.localizedMessage ?: "Failed to seed starter packages."
                }
            _isBusy.value = false
        }
    }

    fun adminSaveGatewaySettings(config: SmsGatewayConfig) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            repository.adminSaveGatewaySettings(config)
                .onSuccess { _statusBanner.value = "Gateway, test mode & rate-limit settings saved." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Failed to save gateway settings." }
            _isBusy.value = false
        }
    }

    fun adminTestGatewayConnectivity(config: SmsGatewayConfig = gatewayConfigAdmin.value) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            repository.adminTestGatewayConnectivity(config)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _errorBanner.value = err.localizedMessage ?: "Connectivity check failed." }
            _isBusy.value = false
        }
    }

    fun adminSendSafeTestSms(
        recipientPhone: String,
        messageBody: String,
        mode: String,
        config: SmsGatewayConfig = gatewayConfigAdmin.value
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            repository.adminSendSafeTestSms(
                recipientPhone = recipientPhone,
                messageBody = messageBody,
                mode = mode,
                config = config,
                recentLogs = smsTestLogsAdmin.value
            )
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _errorBanner.value = err.localizedMessage ?: "Test SMS dispatch failed." }
            _isBusy.value = false
        }
    }

    fun adminProcessOrder(orderId: String, approve: Boolean, note: String = "") {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val url = gatewayConfigAdmin.value.functionsBaseUrl.ifBlank { publicConfig.value.functionsBaseUrl }
            repository.adminProcessOrderWithFallback(orderId, approve, note, url)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Failed to process order." }
            _isBusy.value = false
        }
    }

    fun adminWalletAdjustment(targetUid: String, isRefund: Boolean, amountBdt: Double, note: String) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val url = gatewayConfigAdmin.value.functionsBaseUrl.ifBlank { publicConfig.value.functionsBaseUrl }
            repository.adminInvokeServerAction(
                action = "wallet_adjustment",
                params = mapOf(
                    "targetUid" to targetUid.trim(),
                    "adjType" to if (isRefund) "refund" else "deposit",
                    "amountBdt" to amountBdt,
                    "note" to note.trim()
                ),
                functionsBaseUrl = url
            ).onSuccess {
                _statusBanner.value = if (isRefund) "Wallet refund recorded." else "Wallet credited successfully."
            }.onFailure { _errorBanner.value = it.localizedMessage ?: "Failed to adjust wallet." }
            _isBusy.value = false
        }
    }

    fun adminManageSubscription(targetUid: String, op: String, extraDays: Int) {
        viewModelScope.launch {
            _isBusy.value = true
            clearBanners()
            val url = gatewayConfigAdmin.value.functionsBaseUrl.ifBlank { publicConfig.value.functionsBaseUrl }
            repository.adminInvokeServerAction(
                action = "manage_subscription",
                params = mapOf(
                    "targetUid" to targetUid.trim(),
                    "op" to op,
                    "extraDays" to extraDays
                ),
                functionsBaseUrl = url
            ).onSuccess {
                _statusBanner.value = "Subscription updated."
            }.onFailure { _errorBanner.value = it.localizedMessage ?: "Failed to update subscription." }
            _isBusy.value = false
        }
    }
}
