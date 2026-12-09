package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.SolucionFirebaseMessagingService
import com.example.core.handleFirestoreError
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
import com.example.data.model.SmsWallet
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
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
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

    fun observeAllPackagesAdmin(): Flow<List<SmsPackage>> {
        return db.collection("packages")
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

    fun observeGatewayConfigAdmin(): Flow<SmsGatewayConfig> {
        return db.collection("admin_settings").document("sms_gateway_config")
            .snapshots()
            .map { doc ->
                if (!doc.exists()) SmsGatewayConfig()
                else runCatching {
                    doc.toObject(SmsGatewayConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.getOrNull() ?: SmsGatewayConfig()
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "admin_settings/sms_gateway_config")
                emit(SmsGatewayConfig())
            }
    }

    fun observeAllSubscriptionsAdmin(): Flow<List<SmsSubscription>> {
        return db.collection("subscriptions")
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(SmsSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.getOrNull()
                }.sortedByDescending { it.resolvedExpiresAtMs }
            }
            .catch { err ->
                unwrapFirestoreCatch(err, "subscriptions")
                emit(emptyList())
            }
    }

    fun observeAllPaymentOrdersAdmin(): Flow<List<SmsPaymentOrder>> {
        return db.collection("sms_payment_orders")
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

    fun observeAllTransactionsAdmin(): Flow<List<WalletTransaction>> {
        return db.collection("transactions")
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

    fun observeAllCampaignsAdmin(): Flow<List<SmsCampaign>> {
        return db.collection("sms_campaigns")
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
            val col = db.collection("packages")
            val docRef = if (pkg.id.isBlank()) col.document() else col.document(pkg.id)
            val isCreate = pkg.id.isBlank()
            val data = hashMapOf<String, Any>(
                "name" to pkg.name.trim(),
                "description" to pkg.description.trim(),
                "planType" to if (pkg.isUnlimitedPlan) "unlimited" else "limited",
                "priceBdt" to pkg.priceBdt.coerceAtLeast(0.0),
                "durationDays" to pkg.durationDays.coerceAtLeast(1),
                "totalSmsQuota" to if (pkg.isUnlimitedPlan) 0 else pkg.totalSmsQuota.coerceAtLeast(0),
                "dailyLimit" to pkg.dailyLimit.coerceAtLeast(0),
                "monthlyLimit" to if (pkg.isUnlimitedPlan) 0 else pkg.monthlyLimit.coerceAtLeast(0),
                "campaignLimit" to pkg.campaignLimit.coerceAtLeast(1),
                "active" to pkg.active,
                "badgeText" to pkg.badgeText.trim().ifBlank { "STANDARD SMS" },
                "featured" to pkg.featured,
                "sortOrder" to pkg.sortOrder.coerceAtLeast(0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                data["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(data).await()
            } else {
                docRef.set(data, SetOptions.merge()).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "packages")
            Result.failure(e)
        }
    }

    suspend fun adminDeletePackage(packageId: String): Result<Unit> {
        return try {
            requireUid()
            db.collection("packages").document(packageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "packages/$packageId")
            Result.failure(e)
        }
    }

    suspend fun adminSaveGatewaySettings(config: SmsGatewayConfig): Result<Unit> {
        return try {
            requireUid()
            val now = FieldValue.serverTimestamp()
            val adminData = mapOf(
                "orderIntervalSeconds" to config.orderIntervalSeconds.coerceIn(10, 86400),
                "maxRecipientPer24h" to config.maxRecipientPer24h.coerceIn(1, 50),
                "providerCostPerSmsBdt" to config.providerCostPerSmsBdt.coerceAtLeast(0.0),
                "providerName" to config.providerName.trim().ifBlank { "SSLWireless" },
                "senderId" to config.senderId.trim().ifBlank { "SOLUCION" },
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
            db.collection("app_settings").document("sms_public_config").set(publicData, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "admin_settings/sms_gateway_config")
            Result.failure(e)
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
