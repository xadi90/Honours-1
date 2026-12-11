package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.SolucionFirebaseMessagingService
import com.example.core.handleFirestoreError
import com.example.core.toUserFriendlyFirestoreMessage
import com.example.data.model.SmsCampaign
import com.example.data.model.SmsGatewayConfig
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
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class CampaignDispatchOutcome(
    val campaignId: String = "",
    val sentCount: Int = 0,
    val failedCount: Int = 0,
    val message: String = ""
)

data class PaymentSubmitOutcome(
    val orderId: String = "",
    val verifiedImmediately: Boolean = false,
    val pendingAdminOrGateway: Boolean = false,
    val invoiceNumber: String = "",
    val message: String = ""
)

class SmsPlatformRepository(
    internal val db: FirebaseFirestore,
    internal val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun resolveFunctionsBaseUrl(overrideUrl: String? = null): String {
        val clean = overrideUrl?.trim()?.trimEnd('/')
        if (!clean.isNullOrBlank() && clean.startsWith("https://")) {
            return clean
        }
        val projectId = runCatching { FirebaseApp.getInstance().options.projectId }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: "gen-lang-client-0015527715"
        return "https://us-central1-$projectId.cloudfunctions.net"
    }

    private fun requireUid(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google first.")
    }

    private fun unwrapFirestoreCatch(error: Throwable, path: String) {
        if (error is CancellationException) throw error
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
    }

    private val adminRefreshTick = MutableStateFlow(0)

    fun triggerAdminRefresh() {
        adminRefreshTick.value += 1
    }

    private suspend fun ensureFreshAdminToken() {
        runCatching { auth.currentUser?.getIdToken(true)?.await() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeActivePackages(uid: String): Flow<List<SmsPackage>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("packages")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SmsPackage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.getOrNull()
                }.sortedWith(compareBy<SmsPackage> { it.sortOrder }.thenBy { it.priceBdt })
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "packages")
                emit(emptyList())
            }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllPackagesAdminState(): Flow<UiState<List<SmsPackage>>> {
        return adminRefreshTick.flatMapLatest {
            db.collection("packages")
                .snapshots()
                .map<_, UiState<List<SmsPackage>>> { snap ->
                    val items = snap.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(SmsPackage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id)
                        }.getOrNull()
                    }.sortedWith(compareBy<SmsPackage> { it.sortOrder }.thenBy { it.priceBdt })
                    UiState.Success(items)
                }
                .onStart { emit(UiState.Loading) }
                .catch { err ->
                    unwrapFirestoreCatch(err, "packages")
                    emit(UiState.Error(err.toUserFriendlyFirestoreMessage("Unable to load SMS packages.")))
                }
        }
    }

    fun observeAllPackagesAdmin(): Flow<List<SmsPackage>> {
        return observeAllPackagesAdminState().map { (it as? UiState.Success)?.data ?: emptyList() }
    }

    fun observeUserSubscription(uid: String): Flow<SmsSubscription?> {
        if (uid.isBlank()) return flowOf(null)
        return db.collection("subscriptions").document(uid)
            .snapshots()
            .map { doc ->
                if (!doc.exists()) null
                else runCatching {
                    doc.toObject(SmsSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(id = doc.id)
                }.getOrNull()
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "subscriptions/$uid")
                emit(null)
            }
    }

    fun observeUserWallet(uid: String): Flow<SmsWallet> {
        if (uid.isBlank()) return flowOf(SmsWallet())
        return db.collection("wallets").document(uid)
            .snapshots()
            .map { doc ->
                if (!doc.exists()) SmsWallet(userId = uid)
                else runCatching {
                    doc.toObject(SmsWallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(id = doc.id)
                }.getOrNull() ?: SmsWallet(userId = uid)
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "wallets/$uid")
                emit(SmsWallet(userId = uid))
            }
    }

    fun observeUserTransactions(uid: String): Flow<List<WalletTransaction>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("transactions")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.getOrNull()
                }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "transactions")
                emit(emptyList())
            }
    }

    fun observeUserPaymentOrders(uid: String): Flow<List<SmsPaymentOrder>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("sms_payment_orders")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SmsPaymentOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.getOrNull()
                }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "sms_payment_orders")
                emit(emptyList())
            }
    }

    fun observeUserConsents(uid: String): Flow<List<SmsRecipientConsent>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("sms_consents")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SmsRecipientConsent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.getOrNull()
                }.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "sms_consents")
                emit(emptyList())
            }
    }

    fun observeUserSuppressions(uid: String): Flow<List<SmsSuppression>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("sms_suppressions")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SmsSuppression::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.getOrNull()
                }
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "sms_suppressions")
                emit(emptyList())
            }
    }

    fun observeUserCampaigns(uid: String): Flow<List<SmsCampaign>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("sms_campaigns")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SmsCampaign::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.getOrNull()
                }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "sms_campaigns")
                emit(emptyList())
            }
    }

    fun observeUserMessages(uid: String): Flow<List<SmsMessageLog>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return db.collection("sms_messages")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SmsMessageLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.getOrNull()
                }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "sms_messages")
                emit(emptyList())
            }
    }

    fun observePublicConfig(): Flow<SmsPublicConfig> {
        return db.collection("app_settings").document("sms_public_config")
            .snapshots()
            .map { doc ->
                if (!doc.exists()) SmsPublicConfig()
                else runCatching {
                    doc.toObject(SmsPublicConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.getOrNull() ?: SmsPublicConfig()
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "app_settings/sms_public_config")
                emit(SmsPublicConfig())
            }
    }

    fun observeNotificationPrefs(uid: String): Flow<SmsNotificationPrefs> {
        if (uid.isBlank()) return flowOf(SmsNotificationPrefs())
        return db.collection("users").document(uid)
            .snapshots()
            .map { doc ->
                SmsNotificationPrefs(
                    packageActivation = doc.getBoolean("smsNotifPackage") ?: true,
                    expiryReminder = doc.getBoolean("smsNotifExpiry") ?: true,
                    paymentAlerts = doc.getBoolean("smsNotifPayment") ?: true,
                    campaignReports = doc.getBoolean("smsNotifCampaign") ?: true,
                    promoOffers = doc.getBoolean("smsNotifPromo") ?: true
                )
            }
            .catch { emit(SmsNotificationPrefs()) }
    }

    // ---- ADMIN OBSERVERS ----

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeGatewayConfigAdminState(): Flow<UiState<SmsGatewayConfig>> {
        return adminRefreshTick.flatMapLatest {
            db.collection("admin_settings").document("sms_gateway_config")
                .snapshots()
                .map<_, UiState<SmsGatewayConfig>> { doc ->
                    val cfg = if (!doc.exists()) {
                        SmsGatewayConfig()
                    } else {
                        runCatching {
                            doc.toObject(SmsGatewayConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrNull() ?: SmsGatewayConfig()
                    }
                    UiState.Success(cfg)
                }
                .onStart { emit(UiState.Loading) }
                .catch { err ->
                    unwrapFirestoreCatch(err, "admin_settings/sms_gateway_config")
                    emit(UiState.Error(err.toUserFriendlyFirestoreMessage("Unable to load SMS gateway config.")))
                }
        }
    }

    fun observeGatewayConfigAdmin(): Flow<SmsGatewayConfig> {
        return observeGatewayConfigAdminState().map { (it as? UiState.Success)?.data ?: SmsGatewayConfig() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllSubscriptionsAdminState(): Flow<UiState<List<SmsSubscription>>> {
        return adminRefreshTick.flatMapLatest {
            db.collection("subscriptions")
                .snapshots()
                .map<_, UiState<List<SmsSubscription>>> { snap ->
                    val items = snap.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(SmsSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id)
                        }.getOrNull()
                    }.sortedByDescending { it.resolvedExpiresAtMs }
                    UiState.Success(items)
                }
                .onStart { emit(UiState.Loading) }
                .catch { err ->
                    unwrapFirestoreCatch(err, "subscriptions")
                    emit(UiState.Error(err.toUserFriendlyFirestoreMessage("Unable to load subscriptions.")))
                }
        }
    }

    fun observeAllSubscriptionsAdmin(): Flow<List<SmsSubscription>> {
        return observeAllSubscriptionsAdminState().map { (it as? UiState.Success)?.data ?: emptyList() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllPaymentOrdersAdminState(): Flow<UiState<List<SmsPaymentOrder>>> {
        return adminRefreshTick.flatMapLatest {
            val legacyOrdersFlow = db.collection("sms_payment_orders")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(SmsPaymentOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id)
                        }.getOrNull()
                    }
                }
            val canonicalOrdersFlow = db.collection("orders")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(SmsPaymentOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id)
                        }.getOrNull()
                    }
                }
                .catch { err ->
                    if (err is CancellationException) throw err
                    emit(emptyList())
                }
            combine(legacyOrdersFlow, canonicalOrdersFlow) { a, b ->
                val merged = (a + b).associateBy { it.id }.values
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                UiState.Success(merged) as UiState<List<SmsPaymentOrder>>
            }
                .onStart { emit(UiState.Loading) }
                .catch { err ->
                    unwrapFirestoreCatch(err, "sms_payment_orders")
                    emit(UiState.Error(err.toUserFriendlyFirestoreMessage("Unable to load payment orders.")))
                }
        }
    }

    fun observeAllPaymentOrdersAdmin(): Flow<List<SmsPaymentOrder>> {
        return observeAllPaymentOrdersAdminState().map { (it as? UiState.Success)?.data ?: emptyList() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllTransactionsAdminState(): Flow<UiState<List<WalletTransaction>>> {
        return adminRefreshTick.flatMapLatest {
            db.collection("transactions")
                .snapshots()
                .map<_, UiState<List<WalletTransaction>>> { snap ->
                    val items = snap.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id)
                        }.getOrNull()
                    }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                    UiState.Success(items)
                }
                .onStart { emit(UiState.Loading) }
                .catch { err ->
                    unwrapFirestoreCatch(err, "transactions")
                    emit(UiState.Error(err.toUserFriendlyFirestoreMessage("Unable to load wallet transactions.")))
                }
        }
    }

    fun observeAllTransactionsAdmin(): Flow<List<WalletTransaction>> {
        return observeAllTransactionsAdminState().map { (it as? UiState.Success)?.data ?: emptyList() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllCampaignsAdminState(): Flow<UiState<List<SmsCampaign>>> {
        return adminRefreshTick.flatMapLatest {
            db.collection("sms_campaigns")
                .snapshots()
                .map<_, UiState<List<SmsCampaign>>> { snap ->
                    val items = snap.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(SmsCampaign::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id)
                        }.getOrNull()
                    }.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                    UiState.Success(items)
                }
                .onStart { emit(UiState.Loading) }
                .catch { err ->
                    unwrapFirestoreCatch(err, "sms_campaigns")
                    emit(UiState.Error(err.toUserFriendlyFirestoreMessage("Unable to load SMS campaigns.")))
                }
        }
    }

    fun observeAllCampaignsAdmin(): Flow<List<SmsCampaign>> {
        return observeAllCampaignsAdminState().map { (it as? UiState.Success)?.data ?: emptyList() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeSmsTestLogsAdminState(): Flow<UiState<List<SmsTestLog>>> {
        return adminRefreshTick.flatMapLatest {
            db.collection("sms_test_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map<_, UiState<List<SmsTestLog>>> { snap ->
                    val items = snap.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(SmsTestLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id)
                        }.getOrNull()
                    }
                    UiState.Success(items)
                }
                .onStart { emit(UiState.Loading) }
                .catch { err ->
                    unwrapFirestoreCatch(err, "sms_test_logs")
                    emit(UiState.Error(err.toUserFriendlyFirestoreMessage("Unable to load SMS gateway test logs.")))
                }
        }
    }

    // ---- USER MUTATIONS (CONSENTS, SUPPRESSIONS, NOTIF PREFS, ORDERS) ----

    suspend fun syncFcmTokenAndChannel(context: Context) {
        val uid = auth.currentUser?.uid ?: return
        SolucionFirebaseMessagingService.createNotificationChannel(context)
        SolucionFirebaseMessagingService.syncCurrentToken(context, db, uid)
    }

    suspend fun saveNotificationPrefs(prefs: SmsNotificationPrefs): Result<Unit> {
        return try {
            val uid = requireUid()
            db.collection("users").document(uid).set(
                mapOf(
                    "smsNotifPackage" to prefs.packageActivation,
                    "smsNotifExpiry" to prefs.expiryReminder,
                    "smsNotifPayment" to prefs.paymentAlerts,
                    "smsNotifCampaign" to prefs.campaignReports,
                    "smsNotifPromo" to prefs.promoOffers,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users")
            Result.failure(e)
        }
    }

    suspend fun saveRecipientConsent(
        recipientName: String,
        rawPhone: String,
        consented: Boolean = true,
        consentSource: String = "In-app explicit opt-in"
    ): Result<String> {
        return try {
            val uid = requireUid()
            val normalized = SmsPhoneFormatter.normalizeToE164(rawPhone)
                ?: return Result.failure(IllegalArgumentException("Enter a valid mobile number (e.g. 017XXXXXXXX or +88017XXXXXXXX)."))
            val docId = "${uid}_${normalized.removePrefix("+")}"
            val payload = hashMapOf(
                "userId" to uid,
                "recipientName" to recipientName.trim().ifBlank { "Verified Contact" },
                "phoneNumber" to rawPhone.trim(),
                "phoneNormalized" to normalized,
                "consented" to consented,
                "consentSource" to consentSource.trim().ifBlank { "In-app opt-in" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("sms_consents").document(docId).set(payload, SetOptions.merge()).await()
            Result.success(normalized)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "sms_consents")
            Result.failure(e)
        }
    }

    suspend fun removeRecipientConsent(consentId: String): Result<Unit> {
        return try {
            requireUid()
            db.collection("sms_consents").document(consentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "sms_consents/$consentId")
            Result.failure(e)
        }
    }

    suspend fun addSuppressionNumber(rawPhone: String, reason: String = "User opted out"): Result<Unit> {
        return try {
            val uid = requireUid()
            val normalized = SmsPhoneFormatter.normalizeToE164(rawPhone)
                ?: return Result.failure(IllegalArgumentException("Enter a valid mobile number to suppress."))
            val docId = "${uid}_${normalized.removePrefix("+")}"
            db.collection("sms_suppressions").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "phoneNormalized" to normalized,
                    "reason" to reason.trim().ifBlank { "Opt-out" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "sms_suppressions")
            Result.failure(e)
        }
    }

    suspend fun removeSuppressionNumber(suppressionId: String): Result<Unit> {
        return try {
            requireUid()
            db.collection("sms_suppressions").document(suppressionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "sms_suppressions/$suppressionId")
            Result.failure(e)
        }
    }

    // ---- SERVER-VERIFIED CLOUD FUNCTIONS CALLS ----

    private suspend fun authorizedPostJson(
        endpointName: String,
        body: JSONObject,
        functionsBaseUrl: String
    ): Result<JSONObject> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Google Sign-In required."))
        val idToken = runCatching { user.getIdToken(false).await().token }.getOrNull()
            ?: return Result.failure(IllegalStateException("Unable to acquire Firebase session token."))
        val appCheckToken = runCatching {
            FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token
        }.getOrNull()

        return withContext(Dispatchers.IO) {
            try {
                val baseUrl = resolveFunctionsBaseUrl(functionsBaseUrl)
                val reqBuilder = Request.Builder()
                    .url("$baseUrl/$endpointName")
                    .post(body.toString().toRequestBody(jsonMediaType))
                    .header("Authorization", "Bearer $idToken")

                if (!appCheckToken.isNullOrBlank()) {
                    reqBuilder.header("X-Firebase-AppCheck", appCheckToken)
                }

                httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    val json = runCatching { JSONObject(raw) }.getOrNull() ?: JSONObject()
                    if (resp.isSuccessful) {
                        Result.success(json)
                    } else if (resp.code == 404) {
                        Result.failure(
                            IllegalStateException("Cloud Function '$endpointName' is not deployed at $baseUrl yet. Deploy /functions first.")
                        )
                    } else {
                        val errMsg = json.optString("error")
                            .takeIf { it.isNotBlank() }
                            ?: "Server request failed (HTTP ${resp.code})."
                        Result.failure(
                            ServerHttpException(
                                code = resp.code,
                                message = errMsg,
                                pendingAdminOrGateway = json.optBoolean("pendingAdminOrGateway", false)
                            )
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun purchaseWithWallet(
        packageId: String,
        functionsBaseUrl: String
    ): Result<PaymentSubmitOutcome> {
        val payload = JSONObject().put("packageId", packageId)
        val res = authorizedPostJson("purchasePackageWithWallet", payload, functionsBaseUrl)
        return res.map { json ->
            PaymentSubmitOutcome(
                verifiedImmediately = true,
                invoiceNumber = json.optString("invoiceNumber", ""),
                message = "Package activated successfully! Invoice: ${json.optString("invoiceNumber", "")}"
            )
        }
    }

    suspend fun submitAndVerifyPaymentOrder(
        orderType: String, // "package" | "wallet_deposit"
        packageItem: SmsPackage?,
        amountBdt: Double,
        paymentMethod: String,
        senderNumber: String,
        transactionId: String,
        functionsBaseUrl: String
    ): Result<PaymentSubmitOutcome> {
        val cleanTrx = transactionId.trim()
        val cleanSender = senderNumber.trim()
        if (cleanTrx.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid Transaction ID from $paymentMethod."))
        }
        if (cleanSender.length < 6) {
            return Result.failure(IllegalArgumentException("Enter sender mobile number."))
        }
        if (amountBdt <= 0.0) {
            return Result.failure(IllegalArgumentException("Amount must be greater than 0."))
        }

        val orderId = try {
            val uid = requireUid()
            val ref = db.collection("sms_payment_orders").document()
            val data = hashMapOf<String, Any>(
                "userId" to uid,
                "packageId" to (packageItem?.id ?: ""),
                "packageName" to (packageItem?.name ?: "Wallet Deposit"),
                "orderType" to orderType,
                "amountBdt" to amountBdt,
                "paymentMethod" to paymentMethod,
                "senderNumber" to cleanSender,
                "transactionId" to cleanTrx,
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(data).await()
            ref.id
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "sms_payment_orders")
            return Result.failure(e)
        }

        val verifyRes = authorizedPostJson(
            endpointName = "verifyAndActivatePayment",
            body = JSONObject().put("orderId", orderId),
            functionsBaseUrl = functionsBaseUrl
        )

        return verifyRes.fold(
            onSuccess = { json ->
                Result.success(
                    PaymentSubmitOutcome(
                        orderId = orderId,
                        verifiedImmediately = json.optBoolean("verified", true),
                        invoiceNumber = json.optString("invoiceNumber", ""),
                        message = "Payment verified & credited! Invoice: ${json.optString("invoiceNumber", "")}"
                    )
                )
            },
            onFailure = { err ->
                if (err is ServerHttpException && err.pendingAdminOrGateway) {
                    Result.success(
                        PaymentSubmitOutcome(
                            orderId = orderId,
                            verifiedImmediately = false,
                            pendingAdminOrGateway = true,
                            message = err.message ?: "Payment order submitted & pending backend/Admin verification."
                        )
                    )
                } else {
                    Result.failure(err)
                }
            }
        )
    }

    suspend fun dispatchConsentedSmsCampaign(
        campaignName: String,
        recipients: List<String>,
        messageBody: String,
        functionsBaseUrl: String
    ): Result<CampaignDispatchOutcome> {
        val arr = JSONArray()
        recipients.forEach { arr.put(it) }
        val payload = JSONObject()
            .put("campaignName", campaignName.trim().ifBlank { "SMS Campaign" })
            .put("recipients", arr)
            .put("messageBody", messageBody.trim())

        return authorizedPostJson("dispatchConsentedSmsCampaign", payload, functionsBaseUrl)
            .map { json ->
                CampaignDispatchOutcome(
                    campaignId = json.optString("campaignId", ""),
                    sentCount = json.optInt("sentCount", 0),
                    failedCount = json.optInt("failedCount", 0),
                    message = "Submitted ${json.optInt("sentCount", 0)} SMS message(s) via gateway."
                )
            }
    }

    // ---- ADMIN PACKAGE, SETTINGS & SERVER ACTIONS ----

    suspend fun adminSavePackage(pkg: SmsPackage): Result<String> {
        return try {
            requireUid()
            ensureFreshAdminToken()
            val cleanName = pkg.name.trim()
            if (cleanName.isBlank()) {
                return Result.failure(IllegalArgumentException("Package name is required."))
            }
            val col = db.collection("packages")
            val docRef = if (pkg.id.isBlank()) col.document() else col.document(pkg.id)
            val isUnlimited = pkg.isUnlimitedPlan
            val normalizedData = hashMapOf<String, Any>(
                "name" to cleanName.take(120),
                "description" to pkg.description.trim().take(1000),
                "planType" to if (isUnlimited) "unlimited" else "limited",
                "priceBdt" to pkg.priceBdt.coerceIn(0.0, 500000.0),
                "durationDays" to pkg.durationDays.coerceIn(1, 3650),
                "totalSmsQuota" to if (isUnlimited) 0 else pkg.totalSmsQuota.coerceIn(0, 10000000),
                "dailyLimit" to pkg.dailyLimit.coerceIn(1, 100000),
                "monthlyLimit" to if (isUnlimited) 0 else pkg.monthlyLimit.coerceIn(0, 10000000),
                "campaignLimit" to pkg.campaignLimit.coerceIn(1, 10000),
                "active" to pkg.active,
                "badgeText" to pkg.badgeText.trim().ifBlank { "STANDARD SMS" }.take(40),
                "featured" to pkg.featured,
                "sortOrder" to pkg.sortOrder.coerceIn(0, 10000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (pkg.id.isBlank()) {
                normalizedData["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(normalizedData).await()
            } else {
                val existingSnap = docRef.get().await()
                if (!existingSnap.exists() || existingSnap.getTimestamp("createdAt") == null) {
                    normalizedData["createdAt"] = FieldValue.serverTimestamp()
                }
                docRef.set(normalizedData, SetOptions.merge()).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "packages")
            Result.failure(Exception(e.toUserFriendlyFirestoreMessage("Failed to save SMS package."), e))
        }
    }

    suspend fun adminDeletePackage(packageId: String): Result<Unit> {
        return try {
            requireUid()
            ensureFreshAdminToken()
            db.collection("packages").document(packageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "packages/$packageId")
            Result.failure(Exception(e.toUserFriendlyFirestoreMessage("Failed to delete SMS package."), e))
        }
    }

    suspend fun adminSeedStarterPackages(functionsBaseUrl: String): Result<Int> {
        ensureFreshAdminToken()
        val serverRes = adminInvokeServerAction("seed_starter_packages", emptyMap(), functionsBaseUrl)
        if (serverRes.isSuccess) {
            return Result.success(serverRes.getOrNull()?.optInt("count", 4) ?: 4)
        }
        return try {
            requireUid()
            val starterList = listOf(
                SmsPackage(
                    id = "pkg_starter_7d",
                    name = "7 Days Starter",
                    description = "7-day verified consent SMS starter package with unlimited plan ceiling & anti-abuse guard.",
                    planType = "unlimited",
                    priceBdt = 10.0,
                    durationDays = 7,
                    totalSmsQuota = 0,
                    dailyLimit = 200,
                    monthlyLimit = 0,
                    campaignLimit = 20,
                    active = true,
                    badgeText = "STARTER • 7 DAYS",
                    featured = true,
                    sortOrder = 1
                ),
                SmsPackage(
                    id = "pkg_standard_30d",
                    name = "30 Days Standard",
                    description = "1-month standard SMS campaign plan for regular consent-based notifications.",
                    planType = "unlimited",
                    priceBdt = 20.0,
                    durationDays = 30,
                    totalSmsQuota = 0,
                    dailyLimit = 300,
                    monthlyLimit = 0,
                    campaignLimit = 50,
                    active = true,
                    badgeText = "POPULAR • 1 MONTH",
                    featured = true,
                    sortOrder = 2
                ),
                SmsPackage(
                    id = "pkg_pro_90d",
                    name = "90 Days Professional",
                    description = "Quarterly pro plan with priority gateway throughput and expanded batch size.",
                    planType = "limited",
                    priceBdt = 50.0,
                    durationDays = 90,
                    totalSmsQuota = 2500,
                    dailyLimit = 250,
                    monthlyLimit = 1000,
                    campaignLimit = 100,
                    active = true,
                    badgeText = "PRO • 90 DAYS",
                    featured = false,
                    sortOrder = 3
                ),
                SmsPackage(
                    id = "pkg_custom_admin",
                    name = "Custom Admin Package",
                    description = "Flexible limited quota plan configurable by Admin.",
                    planType = "limited",
                    priceBdt = 99.0,
                    durationDays = 60,
                    totalSmsQuota = 5000,
                    dailyLimit = 500,
                    monthlyLimit = 2500,
                    campaignLimit = 200,
                    active = false,
                    badgeText = "CUSTOM",
                    featured = false,
                    sortOrder = 4
                )
            )
            for (pkg in starterList) {
                adminSavePackage(pkg).getOrThrow()
            }
            Result.success(starterList.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "packages/seed")
            Result.failure(Exception(e.toUserFriendlyFirestoreMessage("Failed to seed starter packages."), e))
        }
    }

    suspend fun adminSaveGatewaySettings(config: SmsGatewayConfig): Result<Unit> {
        return try {
            requireUid()
            ensureFreshAdminToken()
            val now = FieldValue.serverTimestamp()
            val cleanMode = if (config.gatewayMode.equals("production", ignoreCase = true)) "production" else "sandbox"
            val rawTestNum = config.sandboxTestNumber.trim()
            val cleanTestNum = if (rawTestNum.isBlank()) {
                ""
            } else {
                SmsPhoneFormatter.normalizeToE164(rawTestNum)
                    ?: return Result.failure(IllegalArgumentException("Enter a valid verified test number (e.g. 017XXXXXXXX or +88017XXXXXXXX)."))
            }

            val adminData = mapOf(
                "orderIntervalSeconds" to config.orderIntervalSeconds.coerceIn(10, 86400),
                "maxRecipientPer24h" to config.maxRecipientPer24h.coerceIn(1, 50),
                "providerCostPerSmsBdt" to config.providerCostPerSmsBdt.coerceAtLeast(0.0),
                "providerName" to config.providerName.trim().ifBlank { "SSLWireless" },
                "senderId" to config.senderId.trim().ifBlank { "SOLUCION" },
                "gatewayMode" to cleanMode,
                "sandboxTestNumber" to cleanTestNum,
                "testCooldownSeconds" to config.testCooldownSeconds.coerceIn(10, 3600),
                "dailyTestCap" to config.dailyTestCap.coerceIn(1, 100),
                "functionsBaseUrl" to config.functionsBaseUrl.trim(),
                "bKashMerchantNumber" to config.bKashMerchantNumber.trim(),
                "nagadMerchantNumber" to config.nagadMerchantNumber.trim(),
                "updatedAt" to now
            )
            val publicData = mapOf(
                "orderIntervalSeconds" to config.orderIntervalSeconds.coerceIn(10, 86400),
                "functionsBaseUrl" to config.functionsBaseUrl.trim(),
                "bKashMerchantNumber" to config.bKashMerchantNumber.trim(),
                "nagadMerchantNumber" to config.nagadMerchantNumber.trim(),
                "supportNote" to "Consent-based SMS campaign dispatch. Order interval: ${config.orderIntervalSeconds.coerceIn(10, 86400)}s.",
                "updatedAt" to now
            )
            db.collection("admin_settings").document("sms_gateway_config").set(adminData, SetOptions.merge()).await()
            db.collection("gateway_config").document("sms_gateway_config").set(adminData, SetOptions.merge()).await()
            db.collection("app_settings").document("sms_public_config").set(publicData, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "admin_settings/sms_gateway_config")
            Result.failure(Exception(e.toUserFriendlyFirestoreMessage("Failed to save gateway settings."), e))
        }
    }

    suspend fun adminTestGatewayConnectivity(config: SmsGatewayConfig): Result<String> {
        ensureFreshAdminToken()
        val fnUrl = config.functionsBaseUrl
        val serverRes = adminInvokeServerAction("test_gateway_connection", emptyMap(), fnUrl)
        if (serverRes.isSuccess) {
            val json = serverRes.getOrThrow()
            return Result.success(
                json.optString("message").ifBlank { "Gateway connectivity test completed." }
            )
        }
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Google Sign-In required."))
        val email = auth.currentUser?.email.orEmpty()
        return try {
            val started = System.currentTimeMillis()
            db.collection("admin_settings").document("sms_gateway_config").get().await()
            val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
            val msg = "Firestore admin link OK (${latency}ms). Sandbox mode ready; deploy Cloud Functions for live carrier secrets."
            db.collection("sms_test_logs").add(
                mapOf(
                    "adminUid" to uid,
                    "adminEmail" to email,
                    "mode" to "connectivity",
                    "provider" to config.providerName.trim().ifBlank { "SSLWireless" },
                    "recipientPhone" to "",
                    "messagePreview" to "Admin connectivity probe",
                    "status" to "sandbox_passed",
                    "latencyMs" to latency,
                    "errorMessage" to msg,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "sms_test_logs")
            Result.failure(Exception(e.toUserFriendlyFirestoreMessage("Gateway connectivity test failed."), e))
        }
    }

    suspend fun adminSendSafeTestSms(
        recipientPhone: String,
        messageBody: String,
        mode: String,
        config: SmsGatewayConfig,
        recentLogs: List<SmsTestLog>
    ): Result<String> {
        ensureFreshAdminToken()
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Google Sign-In required."))
        val email = auth.currentUser?.email.orEmpty()
        val normalizedPhone = SmsPhoneFormatter.normalizeToE164(recipientPhone)
            ?: return Result.failure(IllegalArgumentException("Enter a valid mobile test number (e.g. 017XXXXXXXX or +88017XXXXXXXX)."))
        val cleanVerified = SmsPhoneFormatter.normalizeToE164(config.sandboxTestNumber)
        if (cleanVerified != null && cleanVerified != normalizedPhone) {
            return Result.failure(IllegalStateException("Safe test mode locked to verified test number: $cleanVerified"))
        }
        val cleanMsg = messageBody.trim()
        if (cleanMsg.isBlank() || cleanMsg.length > 320) {
            return Result.failure(IllegalArgumentException("Test message must be 1 to 320 characters."))
        }

        val nowMs = System.currentTimeMillis()
        val minCooldownMs = config.testCooldownSeconds.coerceIn(10, 3600) * 1000L
        val lastLogMs = recentLogs.maxOfOrNull { it.createdAt?.toDate()?.time ?: 0L } ?: 0L
        if (lastLogMs > 0L && nowMs - lastLogMs < minCooldownMs) {
            val waitSec = ((lastLogMs + minCooldownMs - nowMs) / 1000L).coerceAtLeast(1L)
            return Result.failure(IllegalStateException("Test cooldown active. Please wait ${waitSec}s."))
        }
        val dayMs = 24L * 60L * 60L * 1000L
        val recentCount = recentLogs.count { (it.createdAt?.toDate()?.time ?: 0L) >= nowMs - dayMs }
        if (recentCount >= config.dailyTestCap.coerceIn(1, 100)) {
            return Result.failure(IllegalStateException("Daily test SMS safety cap (${config.dailyTestCap}) reached."))
        }

        val cleanMode = if (mode.equals("production", ignoreCase = true)) "production" else "sandbox"
        val serverRes = adminInvokeServerAction(
            action = "send_test_sms",
            params = mapOf(
                "recipientPhone" to normalizedPhone,
                "messageBody" to cleanMsg,
                "mode" to cleanMode
            ),
            functionsBaseUrl = config.functionsBaseUrl
        )
        if (serverRes.isSuccess) {
            val json = serverRes.getOrThrow()
            return Result.success(json.optString("message").ifBlank { "Test SMS logged ($cleanMode)." })
        }

        val serverErr = serverRes.exceptionOrNull()
        if (cleanMode == "production") {
            runCatching {
                db.collection("sms_test_logs").add(
                    mapOf(
                        "adminUid" to uid,
                        "adminEmail" to email,
                        "mode" to "production",
                        "provider" to config.providerName.trim().ifBlank { "SSLWireless" },
                        "recipientPhone" to normalizedPhone,
                        "messagePreview" to cleanMsg.take(320),
                        "status" to "failed",
                        "latencyMs" to 0L,
                        "errorMessage" to (serverErr?.localizedMessage ?: "Production gateway unavailable.").take(500),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            return Result.failure(
                Exception(
                    serverErr?.localizedMessage
                        ?: "Production SMS dispatch requires deployed Cloud Functions with provider API secrets."
                )
            )
        }

        // Sandbox local dry-run audit log when Cloud Functions endpoint is offline/not yet deployed
        return try {
            db.collection("sms_test_logs").add(
                mapOf(
                    "adminUid" to uid,
                    "adminEmail" to email,
                    "mode" to "sandbox",
                    "provider" to config.providerName.trim().ifBlank { "SSLWireless" },
                    "recipientPhone" to normalizedPhone,
                    "messagePreview" to cleanMsg.take(320),
                    "status" to "sandbox_passed",
                    "latencyMs" to 12L,
                    "errorMessage" to "Sandbox dry-run passed (no live carrier SMS sent).",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success("Sandbox dry-run validated for $normalizedPhone (no live SMS sent).")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "sms_test_logs")
            Result.failure(Exception(e.toUserFriendlyFirestoreMessage("Failed to record sandbox test log."), e))
        }
    }

    suspend fun adminProcessOrderWithFallback(
        orderId: String,
        approve: Boolean,
        note: String,
        functionsBaseUrl: String
    ): Result<String> {
        ensureFreshAdminToken()
        val action = if (approve) "approve_pending_order" else "reject_pending_order"
        val res = adminInvokeServerAction(action, mapOf("orderId" to orderId, "note" to note), functionsBaseUrl)
        if (res.isSuccess) {
            return Result.success(if (approve) "Order approved & activated." else "Order rejected.")
        }
        if (approve) {
            return Result.failure(
                res.exceptionOrNull()
                    ?: IllegalStateException("Approving orders requires Cloud Functions backend to credit wallet/subscription atomically.")
            )
        }
        // Admin can safely reject a pending order via Firestore rule fallback
        return try {
            val legacyRef = db.collection("sms_payment_orders").document(orderId)
            val legacySnap = legacyRef.get().await()
            val targetRef = if (legacySnap.exists()) legacyRef else db.collection("orders").document(orderId)
            targetRef.update(
                mapOf(
                    "status" to "rejected",
                    "gatewayReason" to note.ifBlank { "Rejected by Admin review" }.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success("Order rejected.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "sms_payment_orders/$orderId")
            Result.failure(Exception(e.toUserFriendlyFirestoreMessage("Failed to reject order."), e))
        }
    }

    suspend fun adminInvokeServerAction(
        action: String,
        params: Map<String, Any>,
        functionsBaseUrl: String
    ): Result<JSONObject> {
        val body = JSONObject().put("action", action)
        params.forEach { (k, v) -> body.put(k, v) }
        return authorizedPostJson("adminManageSmsSystem", body, functionsBaseUrl)
    }
}

class ServerHttpException(
    val code: Int,
    override val message: String?,
    val pendingAdminOrGateway: Boolean = false
) : Exception(message)
