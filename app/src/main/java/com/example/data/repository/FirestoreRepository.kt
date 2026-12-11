package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.R
import com.example.core.AppSecurityGuard
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.catalog.AcademicSeedCatalog
import com.example.data.catalog.CollegeSeedCatalog
import com.example.data.model.AdminLog
import com.example.data.model.AdminMember
import com.example.data.model.AiConversation
import com.example.data.model.AiLimitConfig
import com.example.data.model.AiLimitPurchaseRequest
import com.example.data.model.AiMessage
import com.example.data.model.AiQuotaState
import com.example.data.model.AiRemoteConfig
import com.example.data.model.Announcement
import com.example.data.model.AppBrandingConfig
import com.example.data.model.BookmarkItem
import com.example.data.model.Chapter
import com.example.data.model.CollegeProfileConfig
import com.example.data.model.CollegeSectionBlock
import com.example.data.model.Department
import com.example.data.model.DeveloperProfileConfig
import com.example.data.model.ModelTest
import com.example.data.model.ModelTestResult
import com.example.data.model.PdfResource
import com.example.data.model.StructuredAiAnswer
import com.example.data.model.StudyQuestion
import com.example.data.model.Subject
import com.example.data.model.UserProfile
import com.example.data.model.UserReport
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.io.File
import java.security.MessageDigest

class FirestoreRepository(
    internal val db: FirebaseFirestore,
    internal val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    @Volatile
    private var lastHeartbeatUid: String? = null

    companion object {
        const val PRIMARY_MOTHER_ADMIN_EMAIL = "xadiahmed7@gmail.com"
        internal val BOOTSTRAPPED_ADMIN_EMAILS = setOf(
            "xadiahmed7@gmail.com",
            "xadiahmed23@gmail.com"
        )
    }

    internal fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access this feature.")
    }

    fun resolvedUserEmail(): String {
        val user = auth.currentUser ?: return ""
        val direct = user.email?.trim()?.lowercase().orEmpty()
        if (direct.isNotBlank()) return direct
        return user.providerData
            .firstOrNull { !it.email.isNullOrBlank() }
            ?.email
            ?.trim()
            ?.lowercase()
            .orEmpty()
    }

    fun isBootstrappedAdminUser(): Boolean {
        val user = auth.currentUser ?: return false
        val email = resolvedUserEmail()
        return user.isEmailVerified && email in BOOTSTRAPPED_ADMIN_EMAILS
    }

    fun isMotherAdminUser(): Boolean = isBootstrappedAdminUser()

    suspend fun hasAdminCustomClaim(forceRefresh: Boolean = false): Boolean {
        val user = auth.currentUser ?: return false
        return try {
            val claims = user.getIdToken(forceRefresh).await().claims
            (claims["admin"] as? Boolean == true) || (claims["role"] as? String == "admin")
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun refreshAdminTokenClaims() {
        val user = auth.currentUser ?: return
        runCatching { user.getIdToken(true).await() }
    }

    suspend fun checkIsAdmin(): Boolean {
        if (isBootstrappedAdminUser()) return true
        val user = auth.currentUser ?: return false
        if (hasAdminCustomClaim(forceRefresh = false)) return true
        val email = resolvedUserEmail()
        if (user.isEmailVerified && email.isNotBlank() && isValidAdminEmailSyntax(email)) {
            val emailAdmin = try {
                val snap = db.collection("admin_members").document(email).get().await()
                snap.exists() && (snap.getBoolean("active") == true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, "admin_members/$email")
                false
            }
            if (emailAdmin) return true
        }
        val uid = user.uid
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists() && (snap.getBoolean("active") != false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun hasAdminPinConfigured(): Boolean {
        return try {
            val snap = db.collection("app_settings").document("admin_security").get().await()
            snap.exists() && !snap.getString("pinHash").isNullOrBlank()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "app_settings/admin_security")
            false
        }
    }

    suspend fun initializeAdminPin(pin: String): Result<Unit> {
        val path = "app_settings/admin_security"
        val cleanPin = pin.trim()
        return try {
            require(cleanPin.length >= 4) { "PIN must be at least 4 characters." }
            val uid = requireUserId()
            db.collection("app_settings").document("admin_security").set(
                mapOf(
                    "pinHash" to AppSecurityGuard.hashAdminPinPbkdf2(cleanPin),
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAdminAction("ADMIN_PIN_SET", "Initialized salted PBKDF2 backend admin PIN")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun verifyAdminPin(enteredPin: String): Result<Boolean> {
        val path = "app_settings/admin_security"
        return try {
            val snap = db.collection("app_settings").document("admin_security").get().await()
            val storedHash = snap.getString("pinHash")
            if (storedHash.isNullOrBlank()) {
                Result.failure(IllegalStateException("Admin PIN not initialized on backend yet."))
            } else {
                val matched = AppSecurityGuard.verifyAdminPinHash(enteredPin, storedHash)
                if (matched && !storedHash.startsWith("pbkdf2_v2$")) {
                    // Transparently upgrade legacy unsalted hash to salted PBKDF2 on verified admin unlock
                    runCatching {
                        val uid = auth.currentUser?.uid.orEmpty()
                        db.collection("app_settings").document("admin_security").set(
                            mapOf(
                                "pinHash" to AppSecurityGuard.hashAdminPinPbkdf2(enteredPin),
                                "updatedBy" to uid,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
                Result.success(matched)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    // --- User Profile ---
    suspend fun ensureUserProfileExists(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "NU Student"),
                    "email" to (user.email ?: ""),
                    "photoUrl" to (user.photoUrl?.toString() ?: ""),
                    "selectedDepartmentId" to "political_science",
                    "selectedDepartmentName" to "রাষ্ট্রবিজ্ঞান (Political Science)",
                    "selectedYear" to 1L,
                    "languagePreference" to "bn_en",
                    "savedAnswersCount" to 0L,
                    "bookmarksCount" to 0L,
                    "testsCompletedCount" to 0L,
                    "freeAiLimit" to 30L,
                    "aiUsageCount" to 0L,
                    "purchasedAiCredits" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                lastHeartbeatUid = user.uid
            } else if (lastHeartbeatUid != user.uid) {
                val updates = mutableMapOf<String, Any>(
                    "lastActiveAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val authEmail = user.email?.trim().orEmpty()
                if (authEmail.isNotBlank() && existing.getString("email").isNullOrBlank()) {
                    updates["email"] = authEmail.take(160)
                }
                val authName = user.displayName?.trim().orEmpty()
                val existingName = existing.getString("displayName").orEmpty()
                if (authName.isNotBlank() && (existingName.isBlank() || existingName == "NU Student")) {
                    updates["displayName"] = authName.take(100)
                }
                val authPhoto = user.photoUrl?.toString().orEmpty()
                if (authPhoto.isNotBlank() && existing.getString("photoUrl").isNullOrBlank()) {
                    updates["photoUrl"] = authPhoto.take(500)
                }
                docRef.update(updates).await()
                lastHeartbeatUid = user.uid
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snap ->
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    suspend fun updateUserPreferences(
        userId: String,
        displayName: String,
        departmentId: String,
        departmentName: String,
        yearNumber: Long,
        languagePreference: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "User mismatch" }
            db.collection("users").document(userId).update(
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "NU Student" }.take(100),
                    "selectedDepartmentId" to departmentId,
                    "selectedDepartmentName" to departmentName,
                    "selectedYear" to yearNumber.coerceIn(1L, 4L),
                    "languagePreference" to languagePreference,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOwnAccountAndCloudData(): Result<Unit> {
        val currentUser = auth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in required to delete account"))
        val uid = currentUser.uid
        val path = "users/$uid"
        return try {
            val userDoc = db.collection("users").document(uid)
            val subCollections = listOf("bookmarks", "ai_answers", "model_test_results")
            for (sub in subCollections) {
                val snaps = userDoc.collection(sub).limit(200).get().await()
                for (doc in snaps.documents) {
                    doc.reference.delete().await()
                }
            }
            val convos = userDoc.collection("ai_conversations").limit(100).get().await()
            for (conv in convos.documents) {
                val msgs = conv.reference.collection("messages").limit(200).get().await()
                for (m in msgs.documents) m.reference.delete().await()
                conv.reference.delete().await()
            }
            userDoc.delete().await()
            currentUser.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Saved AI Answers ---
    fun observeSavedAiAnswers(userId: String): Flow<List<StructuredAiAnswer>> =
        db.collection("users").document(userId).collection("ai_answers")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(StructuredAiAnswer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun saveAiAnswer(answer: StructuredAiAnswer): Result<String> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = if (answer.id.isNotBlank()) {
            db.collection("users").document(uid).collection("ai_answers").document(answer.id)
        } else {
            db.collection("users").document(uid).collection("ai_answers").document()
        }
        return try {
            val payload = mapOf(
                "userId" to uid,
                "question" to answer.question.take(2000),
                "answerLength" to answer.answerLength.take(80),
                "yearLabel" to answer.yearLabel.take(80),
                "subjectName" to answer.subjectName.take(150),
                "language" to answer.language.take(40),
                "prashno" to answer.prashno.ifBlank { answer.question }.take(2000),
                "bhumika" to answer.bhumika.ifBlank { "—" }.take(4000),
                "mulAlochona" to answer.mulAlochona.ifBlank { "—" }.take(20000),
                "importantPoints" to answer.importantPoints.take(25),
                "examples" to answer.examples.take(6000),
                "uposhonghar" to answer.uposhonghar.ifBlank { "—" }.take(4000),
                "sourceNote" to answer.sourceNote.take(1000),
                "hasImageInput" to answer.hasImageInput,
                "bookmarked" to answer.bookmarked,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleAnswerBookmark(userId: String, answerId: String, bookmarked: Boolean): Result<Unit> {
        val path = "users/$userId/ai_answers/$answerId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "bookmarked" to bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedAiAnswer(userId: String, answerId: String): Result<Unit> {
        val path = "users/$userId/ai_answers/$answerId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- AI Conversations & Messages ---
    fun observeConversations(userId: String): Flow<List<AiConversation>> =
        db.collection("users").document(userId).collection("ai_conversations")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(AiConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeConversationMessages(userId: String, conversationId: String): Flow<List<AiMessage>> =
        db.collection("users").document(userId)
            .collection("ai_conversations").document(conversationId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { it.toObjects(AiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun createConversation(
        title: String,
        mode: String,
        subjectName: String,
        yearNumber: Long
    ): Result<String> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("users").document(uid).collection("ai_conversations").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.take(200).ifBlank { "AI Study Chat" },
                    "mode" to mode.take(60),
                    "subjectName" to subjectName.take(150),
                    "yearNumber" to yearNumber.coerceIn(0L, 4L),
                    "lastMessage" to "",
                    "messageCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun appendConversationMessage(
        conversationId: String,
        role: String,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in required"))
        val convRef = db.collection("users").document(uid).collection("ai_conversations").document(conversationId)
        val msgRef = convRef.collection("messages").document()
        return try {
            msgRef.set(
                mapOf(
                    "userId" to uid,
                    "role" to role,
                    "text" to text.take(25000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            convRef.update(
                mapOf(
                    "lastMessage" to text.take(450),
                    "messageCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun renameConversation(userId: String, conversationId: String, newTitle: String): Result<Unit> {
        val cleanTitle = newTitle.trim().take(200)
        if (cleanTitle.isBlank()) return Result.failure(IllegalArgumentException("Title cannot be empty"))
        val convRef = db.collection("users").document(userId).collection("ai_conversations").document(conversationId)
        return try {
            requireUserId()
            convRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, convRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteConversationMessage(userId: String, conversationId: String, messageId: String): Result<Unit> {
        val msgRef = db.collection("users").document(userId)
            .collection("ai_conversations").document(conversationId)
            .collection("messages").document(messageId)
        return try {
            requireUserId()
            msgRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(userId: String, conversationId: String): Result<Unit> {
        val convRef = db.collection("users").document(userId).collection("ai_conversations").document(conversationId)
        return try {
            requireUserId()
            val msgs = convRef.collection("messages").get().await()
            for (doc in msgs.documents) {
                doc.reference.delete().await()
            }
            convRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, convRef.path)
            Result.failure(e)
        }
    }

    // --- Bookmarks & Model Test Results ---
    fun observeBookmarks(userId: String): Flow<List<BookmarkItem>> =
        db.collection("users").document(userId).collection("bookmarks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(BookmarkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun addBookmark(item: BookmarkItem): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in required"))
        val safeDocId = "${item.itemType}_${item.targetId}_${item.pageNumber}"
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(120)
        val docRef = db.collection("users").document(uid).collection("bookmarks").document(safeDocId)
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "itemType" to item.itemType,
                    "targetId" to item.targetId.take(150),
                    "title" to item.title.take(250),
                    "subtitle" to item.subtitle.take(300),
                    "pageNumber" to item.pageNumber,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun removeBookmark(userId: String, bookmarkId: String): Result<Unit> {
        val path = "users/$userId/bookmarks/$bookmarkId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeModelTestResults(userId: String): Flow<List<ModelTestResult>> =
        db.collection("users").document(userId).collection("model_test_results")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { it.toObjects(ModelTestResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun saveModelTestResult(result: ModelTestResult): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("users").document(uid).collection("model_test_results").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "testId" to result.testId.take(128),
                    "testTitle" to result.testTitle.take(200),
                    "yearNumber" to result.yearNumber.coerceIn(1L, 4L),
                    "subjectName" to result.subjectName.take(150),
                    "totalQuestions" to result.totalQuestions,
                    "correctCount" to result.correctCount,
                    "scorePercent" to result.scorePercent.coerceIn(0L, 100L),
                    "durationSeconds" to result.durationSeconds,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Published Shared Academic Streams (Aligned 1:1 with status == "published" rule) ---
    fun observePublishedDepartments(): Flow<List<Department>> =
        db.collection("departments")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(Department::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }

    fun observePublishedSubjects(): Flow<List<Subject>> =
        db.collection("subjects")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(Subject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy({ it.yearNumber }, { it.courseCode }))
            }

    fun observePublishedChapters(): Flow<List<Chapter>> =
        db.collection("chapters")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(Chapter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.chapterNumber }
            }

    fun observePublishedPdfs(): Flow<List<PdfResource>> =
        db.collection("pdf_library")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(PdfResource::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observePublishedQuestions(): Flow<List<StudyQuestion>> =
        db.collection("questions")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(StudyQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observePublishedModelTests(): Flow<List<ModelTest>> =
        db.collection("model_tests")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(ModelTest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observePublishedAnnouncements(): Flow<List<Announcement>> =
        db.collection("announcements")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<Announcement> { it.pinned }.thenByDescending { it.createdAt?.seconds ?: 0L })
            }

    // --- Remote Config / App Settings ---
    fun observeAiRemoteConfig(): Flow<AiRemoteConfig> =
        db.collection("app_settings").document("ai_config")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) AiRemoteConfig()
                else AiRemoteConfig(
                    modelName = snap.getString("modelName")?.takeIf { it.isNotBlank() } ?: "gemini-3.8-flash",
                    systemInstructions = snap.getString("systemInstructions").orEmpty(),
                    maintenanceMode = snap.getBoolean("maintenanceMode") ?: false,
                    maintenanceMessage = snap.getString("maintenanceMessage").orEmpty(),
                    allowUserModelSwitch = snap.getBoolean("allowUserModelSwitch") ?: true,
                    externalGatewayUrl = snap.getString("externalGatewayUrl").orEmpty(),
                    externalGatewayLabel = snap.getString("externalGatewayLabel").orEmpty(),
                    externalGatewayModel = snap.getString("externalGatewayModel").orEmpty()
                )
            }

    fun observeDeveloperProfile(): Flow<DeveloperProfileConfig> =
        db.collection("app_settings").document("developer_profile")
            .snapshots()
            .map { snap ->
                val defaults = DeveloperProfileConfig()
                if (!snap.exists()) defaults
                else DeveloperProfileConfig(
                    name = snap.getString("name")?.takeIf { it.isNotBlank() } ?: defaults.name,
                    tagline = snap.getString("tagline")?.takeIf { it.isNotBlank() } ?: defaults.tagline,
                    departmentFocus = snap.getString("departmentFocus")?.takeIf { it.isNotBlank() } ?: defaults.departmentFocus,
                    bio = snap.getString("bio")?.takeIf { it.isNotBlank() } ?: defaults.bio,
                    phone = snap.getString("phone")?.takeIf { it.isNotBlank() } ?: defaults.phone,
                    email = snap.getString("email")?.takeIf { it.isNotBlank() } ?: defaults.email,
                    websiteUrl = snap.getString("websiteUrl")?.takeIf { it.isNotBlank() } ?: defaults.websiteUrl,
                    websiteLabel = snap.getString("websiteLabel")?.takeIf { it.isNotBlank() } ?: defaults.websiteLabel
                )
            }

    fun observeAppBranding(): Flow<AppBrandingConfig> =
        db.collection("app_settings").document("app_branding")
            .snapshots()
            .map { snap ->
                val defaults = AppBrandingConfig()
                if (!snap.exists()) defaults
                else AppBrandingConfig(
                    appName = snap.getString("appName")?.takeIf { it.isNotBlank() } ?: defaults.appName,
                    appTagline = snap.getString("appTagline")?.takeIf { it.isNotBlank() } ?: defaults.appTagline,
                    appLogoUrl = snap.getString("appLogoUrl").orEmpty()
                )
            }

    fun observeVersionInfoMap(): Flow<Map<String, Any?>> =
        db.collection("app_settings").document("version_info")
            .snapshots()
            .map { snap -> snap.data ?: emptyMap() }

    suspend fun getVersionInfoMap(): Map<String, Any?> {
        return try {
            val snap = db.collection("app_settings").document("version_info").get().await()
            snap.data ?: emptyMap()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "app_settings/version_info")
            emptyMap()
        }
    }

    // --- AI Quota & Limit Purchase ---
    fun observeAiLimitConfig(): Flow<AiLimitConfig> =
        db.collection("app_settings").document("ai_limit_config")
            .snapshots()
            .map { snap ->
                val defaults = AiLimitConfig()
                if (!snap.exists()) defaults
                else AiLimitConfig(
                    freeLimit = (snap.getLong("freeLimit") ?: defaults.freeLimit).coerceIn(0L, 1000L),
                    paymentPhone = snap.getString("paymentPhone")?.takeIf { it.isNotBlank() } ?: defaults.paymentPhone,
                    paymentMethods = snap.getString("paymentMethods")?.takeIf { it.isNotBlank() } ?: defaults.paymentMethods,
                    paymentNote = snap.getString("paymentNote")?.takeIf { it.isNotBlank() } ?: defaults.paymentNote,
                    pack1Credits = (snap.getLong("pack1Credits") ?: defaults.pack1Credits).coerceAtLeast(1L),
                    pack1PriceBdt = (snap.getLong("pack1PriceBdt") ?: defaults.pack1PriceBdt).coerceAtLeast(1L),
                    pack2Credits = (snap.getLong("pack2Credits") ?: defaults.pack2Credits).coerceAtLeast(1L),
                    pack2PriceBdt = (snap.getLong("pack2PriceBdt") ?: defaults.pack2PriceBdt).coerceAtLeast(1L),
                    pack3Credits = (snap.getLong("pack3Credits") ?: defaults.pack3Credits).coerceAtLeast(1L),
                    pack3PriceBdt = (snap.getLong("pack3PriceBdt") ?: defaults.pack3PriceBdt).coerceAtLeast(1L)
                )
            }

    suspend fun saveAiLimitConfig(config: AiLimitConfig): Result<Unit> {
        val path = "app_settings/ai_limit_config"
        val defaults = AiLimitConfig()
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "freeLimit" to config.freeLimit.coerceIn(0L, 1000L),
                    "paymentPhone" to config.paymentPhone.trim().ifBlank { defaults.paymentPhone }.take(40),
                    "paymentMethods" to config.paymentMethods.trim().ifBlank { defaults.paymentMethods }.take(120),
                    "paymentNote" to config.paymentNote.trim().ifBlank { defaults.paymentNote }.take(800),
                    "pack1Credits" to config.pack1Credits.coerceIn(1L, 10000L),
                    "pack1PriceBdt" to config.pack1PriceBdt.coerceIn(1L, 100000L),
                    "pack2Credits" to config.pack2Credits.coerceIn(1L, 10000L),
                    "pack2PriceBdt" to config.pack2PriceBdt.coerceIn(1L, 100000L),
                    "pack3Credits" to config.pack3Credits.coerceIn(1L, 10000L),
                    "pack3PriceBdt" to config.pack3PriceBdt.coerceIn(1L, 100000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            logAdminAction("UPDATE_AI_LIMIT_CONFIG", "Free=${config.freeLimit}, Phone=${config.paymentPhone}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun consumeAiCredit(userId: String): Result<AiQuotaState> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "User mismatch" }
            ensureUserProfileExists()
            val userRef = db.collection("users").document(userId)
            val cfgRef = db.collection("app_settings").document("ai_limit_config")
            val updatedQuota = db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val cfgSnap = tx.get(cfgRef)
                if (!userSnap.exists()) {
                    throw IllegalStateException("ব্যবহারকারীর প্রোফাইল পাওয়া যায়নি।")
                }
                val freeLimit = (cfgSnap.getLong("freeLimit") ?: userSnap.getLong("freeAiLimit") ?: 30L).coerceAtLeast(0L)
                val purchased = (userSnap.getLong("purchasedAiCredits") ?: 0L).coerceAtLeast(0L)
                val used = (userSnap.getLong("aiUsageCount") ?: 0L).coerceAtLeast(0L)
                if (used >= freeLimit + purchased) {
                    throw IllegalStateException("আপনার AI লিমিট শেষ হয়ে গেছে। নতুন লিমিট কিনুন।")
                }
                val nextUsed = used + 1L
                tx.update(
                    userRef,
                    mapOf(
                        "aiUsageCount" to nextUsed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                AiQuotaState(
                    freeLimit = freeLimit,
                    purchasedCredits = purchased,
                    usedCount = nextUsed
                )
            }.await()
            Result.success(updatedQuota)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitAiLimitPurchaseRequest(request: AiLimitPurchaseRequest): Result<String> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("অনুগ্রহ করে আগে Google দিয়ে সাইন-ইন করুন।"))
        val docRef = db.collection("ai_purchase_requests").document()
        return try {
            require(request.creditsAmount > 0L) { "প্যাকেজ নির্বাচন করুন।" }
            require(request.senderNumber.trim().length >= 6) { "সঠিক পেমেন্ট নম্বর লিখুন।" }
            require(request.transactionId.trim().length >= 4) { "সঠিক Transaction ID (TrxID) লিখুন।" }
            docRef.set(
                mapOf(
                    "userId" to user.uid,
                    "userName" to (user.displayName?.takeIf { it.isNotBlank() } ?: request.userName.ifBlank { "NU Student" }).take(120),
                    "userEmail" to (user.email ?: request.userEmail).take(160),
                    "packageTitle" to request.packageTitle.trim().take(120),
                    "creditsAmount" to request.creditsAmount.coerceIn(1L, 10000L),
                    "priceBdt" to request.priceBdt.coerceIn(0L, 100000L),
                    "paymentMethod" to request.paymentMethod.take(40),
                    "senderNumber" to request.senderNumber.trim().take(40),
                    "transactionId" to request.transactionId.trim().take(80),
                    "status" to "pending",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeUserPurchaseRequests(userId: String): Flow<List<AiLimitPurchaseRequest>> =
        db.collection("ai_purchase_requests")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(AiLimitPurchaseRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllPurchaseRequestsForAdmin(): Flow<List<AiLimitPurchaseRequest>> =
        observeIsAdmin().flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(emptyList())
            } else {
                db.collection("ai_purchase_requests")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(AiLimitPurchaseRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedWith(
                                compareBy<AiLimitPurchaseRequest> { it.status != "pending" }
                                    .thenByDescending { it.createdAt?.seconds ?: 0L }
                            )
                    }
            }
        }

    suspend fun reviewAiLimitPurchaseRequest(
        requestId: String,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        val reqRef = db.collection("ai_purchase_requests").document(requestId)
        return try {
            requireUserId()
            val summaryInfo = db.runTransaction { tx ->
                val reqSnap = tx.get(reqRef)
                if (!reqSnap.exists()) {
                    throw IllegalStateException("পেমেন্ট রিকোয়েস্টটি পাওয়া যায়নি।")
                }
                val currentStatus = reqSnap.getString("status") ?: "pending"
                if (currentStatus != "pending") {
                    throw IllegalStateException("এই রিকোয়েস্টটি ইতিমধ্যেই $currentStatus অবস্থায় রয়েছে।")
                }
                val targetUid = reqSnap.getString("userId").orEmpty()
                val creditsAmount = (reqSnap.getLong("creditsAmount") ?: 0L).coerceAtLeast(0L)
                val targetEmail = reqSnap.getString("userEmail").orEmpty()
                val trxId = reqSnap.getString("transactionId").orEmpty()

                val userRef = db.collection("users").document(targetUid)
                val userSnap = if (approve && targetUid.isNotBlank()) tx.get(userRef) else null

                tx.update(
                    reqRef,
                    mapOf(
                        "status" to if (approve) "approved" else "rejected",
                        "adminNote" to adminNote.trim().take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (approve) {
                    if (userSnap == null || !userSnap.exists()) {
                        throw IllegalStateException("শিক্ষার্থীর প্রোফাইল ডকুমেন্ট পাওয়া যায়নি।")
                    }
                    val currentPurchased = (userSnap.getLong("purchasedAiCredits") ?: 0L).coerceAtLeast(0L)
                    tx.update(
                        userRef,
                        mapOf(
                            "purchasedAiCredits" to (currentPurchased + creditsAmount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                "${if (approve) "Approved" else "Rejected"} +$creditsAmount AI credits for $targetEmail (Trx: $trxId)"
            }.await()
            logAdminAction("REVIEW_AI_PURCHASE", summaryInfo)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, reqRef.path)
            Result.failure(e)
        }
    }

    // --- User Reports ---
    suspend fun submitUserReport(
        targetType: String,
        targetId: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in required"))
        val docRef = db.collection("user_reports").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to user.uid,
                    "reporterName" to (user.displayName ?: "Student").take(120),
                    "targetType" to targetType.take(60),
                    "targetId" to targetId.take(150),
                    "reason" to reason.take(200),
                    "details" to details.take(2000),
                    "status" to "open",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Admin Streams & Mutations ---
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllReportsForAdmin(): Flow<List<UserReport>> =
        observeIsAdmin().flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(emptyList())
            } else {
                db.collection("user_reports")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(UserReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAdminLogs(): Flow<List<AdminLog>> =
        observeIsAdmin().flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(emptyList())
            } else {
                db.collection("admin_logs")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(40)
                    .snapshots()
                    .map { it.toObjects(AdminLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            }
        }

    suspend fun logAdminAction(action: String, summary: String) {
        val user = auth.currentUser ?: return
        val docRef = db.collection("admin_logs").document()
        try {
            docRef.set(
                mapOf(
                    "adminUid" to user.uid,
                    "adminEmail" to (user.email ?: ""),
                    "action" to action.take(100),
                    "summary" to summary.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
        }
    }

    suspend fun upsertDepartment(dept: Department, syncMeta: Boolean = true): Result<Unit> {
        val docId = dept.id.ifBlank { db.collection("departments").document().id }
        val docRef = db.collection("departments").document(docId)
        return try {
            requireUserId()
            val existing = docRef.get().await()
            val payload = mapOf(
                "nameBn" to dept.nameBn.take(120),
                "nameEn" to dept.nameEn.take(120),
                "code" to dept.code.take(30),
                "description" to dept.description.take(500),
                "hasStructuredSolution" to dept.hasStructuredSolution,
                "sortOrder" to dept.sortOrder,
                "status" to dept.status,
                "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            if (syncMeta) {
                syncCatalogMetaEntry(docId, isDraft = dept.status == "draft", isDeleted = false)
            }
            logAdminAction("UPSERT_DEPARTMENT", "${dept.nameBn} (${dept.nameEn})")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDepartment(departmentId: String): Result<Unit> {
        val path = "departments/$departmentId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            syncCatalogMetaEntry(departmentId, isDeleted = true)
            logAdminAction("DELETE_DEPARTMENT", "Deleted department $departmentId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertSubject(subject: Subject, syncMeta: Boolean = true): Result<Unit> {
        val docId = subject.id.ifBlank { db.collection("subjects").document().id }
        val docRef = db.collection("subjects").document(docId)
        return try {
            requireUserId()
            val existing = docRef.get().await()
            docRef.set(
                mapOf(
                    "departmentId" to subject.departmentId.take(128),
                    "yearNumber" to subject.yearNumber.coerceIn(1L, 4L),
                    "courseCode" to subject.courseCode.take(30),
                    "titleBn" to subject.titleBn.take(200),
                    "titleEn" to subject.titleEn.take(200),
                    "credits" to subject.credits.coerceIn(1L, 10L),
                    "syllabusNote" to subject.syllabusNote.take(2000),
                    "status" to subject.status,
                    "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (syncMeta) {
                syncCatalogMetaEntry(docId, isDraft = subject.status == "draft", isDeleted = false)
            }
            logAdminAction("UPSERT_SUBJECT", "${subject.courseCode}: ${subject.titleBn}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteSubject(subjectId: String): Result<Unit> {
        val path = "subjects/$subjectId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            syncCatalogMetaEntry(subjectId, isDeleted = true)
            logAdminAction("DELETE_SUBJECT", "Deleted subject $subjectId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertChapter(chapter: Chapter, syncMeta: Boolean = true): Result<Unit> {
        val docId = chapter.id.ifBlank { db.collection("chapters").document().id }
        val docRef = db.collection("chapters").document(docId)
        return try {
            requireUserId()
            val existing = docRef.get().await()
            docRef.set(
                mapOf(
                    "subjectId" to chapter.subjectId.take(128),
                    "yearNumber" to chapter.yearNumber.coerceIn(1L, 4L),
                    "chapterNumber" to chapter.chapterNumber.coerceIn(1L, 100L),
                    "titleBn" to chapter.titleBn.take(250),
                    "titleEn" to chapter.titleEn.take(250),
                    "topics" to chapter.topics.take(40),
                    "summary" to chapter.summary.take(10000),
                    "definitions" to chapter.definitions.take(10000),
                    "shortQuestions" to chapter.shortQuestions.take(15000),
                    "broadQuestions" to chapter.broadQuestions.take(25000),
                    "creativeQuestions" to chapter.creativeQuestions.take(15000),
                    "status" to chapter.status,
                    "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (syncMeta) {
                syncCatalogMetaEntry(docId, isDraft = chapter.status == "draft", isDeleted = false)
            }
            logAdminAction("UPSERT_CHAPTER", "Chapter ${chapter.chapterNumber}: ${chapter.titleBn}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun newPdfDocumentId(): String = db.collection("pdf_library").document().id

    suspend fun uploadPdfFileToStorage(
        file: File,
        pdfId: String,
        onProgress: (Int) -> Unit = {}
    ): Result<Pair<String, String>> {
        return try {
            requireUserId()
            val safeId = pdfId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "book" }
            val safeName = file.name.filter { it.isLetterOrDigit() || it == '_' || it == '-' || it == '.' }
                .ifBlank { "book_${System.currentTimeMillis()}.pdf" }
            val storagePath = "books/$safeId/$safeName"
            val storageRef = Firebase.storage.reference.child(storagePath)
            val metadata = storageMetadata { contentType = "application/pdf" }
            val task = storageRef.putFile(Uri.fromFile(file), metadata)
            task.addOnProgressListener { snap ->
                val total = snap.totalByteCount
                if (total > 0L) {
                    val pct = ((snap.bytesTransferred * 100L) / total).toInt().coerceIn(0, 100)
                    onProgress(pct)
                }
            }
            task.await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            Result.success(storagePath to downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadCoverBytesToStorage(
        bytes: ByteArray,
        pdfId: String
    ): Result<String> {
        return try {
            requireUserId()
            val safeId = pdfId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "book" }
            val storagePath = "book_covers/$safeId/cover_${System.currentTimeMillis()}.jpg"
            val storageRef = Firebase.storage.reference.child(storagePath)
            val metadata = storageMetadata { contentType = "image/jpeg" }
            storageRef.putBytes(bytes, metadata).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resolveStorageDownloadUrl(storagePath: String): Result<String> {
        return try {
            requireUserId()
            val cleanPath = storagePath.trim()
            require(cleanPath.isNotBlank()) { "PDF Storage Path খালি।" }
            val url = Firebase.storage.reference.child(cleanPath).downloadUrl.await().toString()
            Result.success(url)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertPdfResource(pdf: PdfResource): Result<String> {
        val docId = pdf.id.ifBlank { db.collection("pdf_library").document().id }
        val docRef = db.collection("pdf_library").document(docId)
        return try {
            val uid = requireUserId()
            val cleanCover = pdf.coverImageUrl.trim()
            require(com.example.core.isValidCollegeImageInput(cleanCover)) {
                "সঠিক কভার ছবি অথবা https:// লিংক দিন।"
            }
            val isRealContentCategory = pdf.category in setOf(
                "Book PDFs",
                "Previous-Year Question Papers",
                "Question & Answer PDF"
            )
            val isBuiltInStarter = docId.startsWith("book_") || docId.startsWith("pdf_")
            if (pdf.status == "published" && isRealContentCategory && !isBuiltInStarter) {
                val hasSafeUrl = AppSecurityGuard.sanitizeHttpsUrl(pdf.pdfUrl) != null
                val hasStoragePath = pdf.storagePath.isNotBlank()
                require(hasSafeUrl || hasStoragePath) {
                    "পূর্ণাঙ্গ বই বা প্রশ্নপত্র Publish করার আগে সম্পূর্ণ PDF ফাইল বা https:// লিংক যুক্ত করুন।"
                }
            }
            val existing = docRef.get().await()
            docRef.set(
                mapOf(
                    "departmentId" to pdf.departmentId.take(128),
                    "departmentName" to pdf.departmentName.take(150),
                    "yearNumber" to pdf.yearNumber.coerceIn(1L, 4L),
                    "subjectName" to pdf.subjectName.take(200),
                    "courseCode" to pdf.courseCode.take(30),
                    "title" to pdf.title.take(250),
                    "titleEn" to pdf.titleEn.take(250),
                    "category" to pdf.category.take(80),
                    "description" to pdf.description.take(2000),
                    "pdfUrl" to pdf.pdfUrl.take(1000),
                    "storagePath" to pdf.storagePath.take(500),
                    "localFileName" to pdf.localFileName.take(200),
                    "coverImageUrl" to cleanCover,
                    "chapterCount" to pdf.chapterCount.coerceIn(0L, 200L),
                    "pageCount" to pdf.pageCount.coerceAtLeast(0L),
                    "fileSizeBytes" to pdf.fileSizeBytes.coerceAtLeast(0L),
                    "uploadedBy" to uid,
                    "status" to pdf.status,
                    "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncCatalogMetaEntry(docId, isDraft = pdf.status == "draft", isDeleted = false)
            logAdminAction("UPLOAD_PDF", "${pdf.title} (${pdf.status})")
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePdfResource(pdfId: String): Result<Unit> {
        val path = "pdf_library/$pdfId"
        return try {
            requireUserId()
            val existingSnap = runCatching { db.document(path).get().await() }.getOrNull()
            val storagePath = existingSnap?.getString("storagePath").orEmpty().trim()
            db.document(path).delete().await()
            if (storagePath.isNotBlank()) {
                runCatching { Firebase.storage.reference.child(storagePath).delete().await() }
            }
            syncCatalogMetaEntry(pdfId, isDeleted = true)
            logAdminAction("DELETE_PDF", "Deleted PDF $pdfId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertQuestion(question: StudyQuestion, syncMeta: Boolean = true): Result<Unit> {
        val docId = question.id.ifBlank { db.collection("questions").document().id }
        val docRef = db.collection("questions").document(docId)
        return try {
            requireUserId()
            val existing = docRef.get().await()
            docRef.set(
                mapOf(
                    "departmentId" to question.departmentId.take(128),
                    "yearNumber" to question.yearNumber.coerceIn(1L, 4L),
                    "subjectId" to question.subjectId.take(128),
                    "subjectName" to question.subjectName.take(200),
                    "courseCode" to question.courseCode.take(30),
                    "questionType" to question.questionType,
                    "examYear" to question.examYear.take(20),
                    "partLabel" to question.partLabel.take(60),
                    "prompt" to question.prompt.take(4000),
                    "answerText" to question.answerText.take(20000),
                    "options" to question.options.take(6),
                    "correctOptionIndex" to question.correctOptionIndex.coerceIn(0L, 5L),
                    "explanation" to question.explanation.take(4000),
                    "priority" to question.priority.take(40),
                    "status" to question.status,
                    "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (syncMeta) {
                syncCatalogMetaEntry(docId, isDraft = question.status == "draft", isDeleted = false)
            }
            logAdminAction("UPSERT_QUESTION", "${question.questionType}: ${question.prompt.take(60)}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun upsertAnnouncement(announcement: Announcement, syncMeta: Boolean = true): Result<Unit> {
        val docId = announcement.id.ifBlank { db.collection("announcements").document().id }
        val docRef = db.collection("announcements").document(docId)
        return try {
            requireUserId()
            val existing = docRef.get().await()
            docRef.set(
                mapOf(
                    "title" to announcement.title.take(200),
                    "body" to announcement.body.take(4000),
                    "tag" to announcement.tag.take(50),
                    "pinned" to announcement.pinned,
                    "status" to announcement.status,
                    "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (syncMeta) {
                syncCatalogMetaEntry(docId, isDraft = announcement.status == "draft", isDeleted = false)
            }
            logAdminAction("PUBLISH_ANNOUNCEMENT", announcement.title)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> {
        val path = "announcements/$id"
        return try {
            requireUserId()
            db.document(path).delete().await()
            syncCatalogMetaEntry(id, isDeleted = true)
            logAdminAction("DELETE_ANNOUNCEMENT", "Deleted announcement $id")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReportStatus(reportId: String, status: String, adminNote: String): Result<Unit> {
        val path = "user_reports/$reportId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "status" to status,
                    "adminNote" to adminNote.take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAdminAction("REVIEW_REPORT", "Report $reportId -> $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAiRemoteConfig(config: AiRemoteConfig): Result<Unit> {
        val path = "app_settings/ai_config"
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "modelName" to config.modelName.ifBlank { "gemini-3.8-flash" },
                    "systemInstructions" to config.systemInstructions.take(4000),
                    "maintenanceMode" to config.maintenanceMode,
                    "maintenanceMessage" to config.maintenanceMessage.take(500),
                    "allowUserModelSwitch" to config.allowUserModelSwitch,
                    "externalGatewayUrl" to config.externalGatewayUrl.trim().take(400),
                    "externalGatewayLabel" to config.externalGatewayLabel.trim().take(80),
                    "externalGatewayModel" to config.externalGatewayModel.trim().take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            logAdminAction("UPDATE_AI_CONFIG", "Model=${config.modelName}, maintenance=${config.maintenanceMode}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDeveloperProfile(config: DeveloperProfileConfig): Result<Unit> {
        val path = "app_settings/developer_profile"
        val defaults = DeveloperProfileConfig()
        return try {
            requireUserId()
            val cleanName = config.name.trim().ifBlank { defaults.name }.take(120)
            db.document(path).set(
                mapOf(
                    "name" to cleanName,
                    "tagline" to config.tagline.trim().ifBlank { defaults.tagline }.take(160),
                    "departmentFocus" to config.departmentFocus.trim().ifBlank { defaults.departmentFocus }.take(200),
                    "bio" to config.bio.trim().ifBlank { defaults.bio }.take(1000),
                    "phone" to config.phone.trim().ifBlank { defaults.phone }.take(40),
                    "email" to config.email.trim().ifBlank { defaults.email }.take(160),
                    "websiteUrl" to config.websiteUrl.trim().ifBlank { defaults.websiteUrl }.take(300),
                    "websiteLabel" to config.websiteLabel.trim().ifBlank { defaults.websiteLabel }.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            logAdminAction("UPDATE_DEVELOPER_PROFILE", "Updated developer info ($cleanName)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppBranding(config: AppBrandingConfig): Result<Unit> {
        val path = "app_settings/app_branding"
        val defaults = AppBrandingConfig()
        return try {
            requireUserId()
            val cleanLogo = config.appLogoUrl.trim()
            require(com.example.core.isValidCollegeImageInput(cleanLogo)) {
                "সঠিক লোগো ছবি অথবা https:// লিংক দিন।"
            }
            val cleanName = config.appName.trim().ifBlank { defaults.appName }.take(80)
            val cleanTagline = config.appTagline.trim().take(140)
            db.document(path).set(
                mapOf(
                    "appName" to cleanName,
                    "appTagline" to cleanTagline,
                    "appLogoUrl" to cleanLogo,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            logAdminAction("UPDATE_APP_BRANDING", "App branding updated ($cleanName)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppVersionInfo(
        versionCode: Int,
        versionName: String,
        downloadUrl: String,
        releaseNotes: String,
        forceUpdate: Boolean,
        updateEnabled: Boolean = true,
        minSupportedVersionCode: Int = 1,
        websiteApkUrl: String = "",
        playStoreUrl: String = "",
        sha256Checksum: String = ""
    ): Result<Unit> {
        val path = "app_settings/version_info"
        return try {
            requireUserId()
            val cleanCode = versionCode.coerceAtLeast(1)
            val cleanMinSupported = minSupportedVersionCode.coerceAtLeast(1)
            val cleanName = versionName.trim().take(40).ifBlank { "1.0.$cleanCode" }
            val cleanUrl = AppSecurityGuard.sanitizeHttpsUrl(
                downloadUrl.trim().ifBlank { com.example.core.UpdateChecker.DEFAULT_RELEASE_APK_URL }
            ) ?: throw IllegalArgumentException("ডাউনলোড লিংকটি অবশ্যই নিরাপদ https:// পাবলিক ডোমেইন হতে হবে।")
            val trimmedWebUrl = websiteApkUrl.trim()
            val cleanWebUrl = if (trimmedWebUrl.isBlank()) {
                ""
            } else {
                AppSecurityGuard.sanitizeHttpsUrl(trimmedWebUrl)
                    ?: throw IllegalArgumentException("ওয়েবসাইট APK লিংকটি অবশ্যই নিরাপদ https:// হতে হবে।")
            }
            val trimmedPlayUrl = playStoreUrl.trim()
            val cleanPlayUrl = if (trimmedPlayUrl.isBlank()) {
                ""
            } else {
                AppSecurityGuard.sanitizeHttpsUrl(trimmedPlayUrl)
                    ?: throw IllegalArgumentException("Google Play Store লিংকটি অবশ্যই নিরাপদ https:// হতে হবে।")
            }
            val cleanSha256 = sha256Checksum.trim().filter { it.isLetterOrDigit() || it == '-' || it == ':' }.take(128)

            db.document(path).set(
                mapOf(
                    "versionCode" to cleanCode.toLong(),
                    "versionName" to cleanName,
                    "downloadUrl" to cleanUrl,
                    "releaseNotes" to releaseNotes.trim().take(1500),
                    "forceUpdate" to forceUpdate,
                    "updateEnabled" to updateEnabled,
                    "minSupportedVersionCode" to cleanMinSupported.toLong(),
                    "websiteApkUrl" to cleanWebUrl,
                    "playStoreUrl" to cleanPlayUrl,
                    "sha256Checksum" to cleanSha256,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            logAdminAction(
                "PUBLISH_APP_UPDATE",
                "v$cleanName (code=$cleanCode, min=$cleanMinSupported, force=$forceUpdate, enabled=$updateEnabled)"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setAppUpdateEnabled(enabled: Boolean): Result<Unit> {
        val path = "app_settings/version_info"
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "updateEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            logAdminAction(
                "TOGGLE_APP_UPDATE_FEATURE",
                if (enabled) "Enabled app update popup" else "Disabled app update popup"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultCatalogToFirestore(): Result<Int> {
        return try {
            requireUserId()
            var count = 0
            for (dept in AcademicSeedCatalog.defaultDepartments) {
                upsertDepartment(dept, syncMeta = false).getOrThrow()
                count++
            }
            for (subj in AcademicSeedCatalog.starterSubjects) {
                upsertSubject(subj, syncMeta = false).getOrThrow()
                count++
            }
            for (chap in AcademicSeedCatalog.starterChapters) {
                upsertChapter(chap, syncMeta = false).getOrThrow()
                count++
            }
            for (q in AcademicSeedCatalog.starterQuestions) {
                upsertQuestion(q, syncMeta = false).getOrThrow()
                count++
            }
            for (ann in AcademicSeedCatalog.starterAnnouncements) {
                upsertAnnouncement(ann, syncMeta = false).getOrThrow()
                count++
            }
            count += seedAllHonoursPdfsToFirestore().getOrThrow()
            logAdminAction("SEED_CATALOG", "Published $count starter academic items & all-department PDFs to Firestore")
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_catalog")
            Result.failure(e)
        }
    }

    // --- Sujat Ali Honours College, Pingna (Customizable Portal) ---
    fun observeCollegeProfile(): Flow<CollegeProfileConfig> =
        db.collection("app_settings").document("sujat_ali_college")
            .snapshots()
            .map { snap ->
                val defaults = CollegeProfileConfig()
                if (!snap.exists()) defaults
                else CollegeProfileConfig(
                    collegeNameBn = snap.getString("collegeNameBn")?.takeIf { it.isNotBlank() } ?: defaults.collegeNameBn,
                    collegeNameEn = snap.getString("collegeNameEn")?.takeIf { it.isNotBlank() } ?: defaults.collegeNameEn,
                    locationText = snap.getString("locationText")?.takeIf { it.isNotBlank() } ?: defaults.locationText,
                    affiliationText = snap.getString("affiliationText")?.takeIf { it.isNotBlank() } ?: defaults.affiliationText,
                    collegeCode = snap.getString("collegeCode").orEmpty(),
                    mottoText = snap.getString("mottoText").orEmpty(),
                    noticeTicker = snap.getString("noticeTicker").orEmpty(),
                    heroThemePreset = snap.getString("heroThemePreset")?.takeIf { it.isNotBlank() } ?: defaults.heroThemePreset,
                    layoutMode = snap.getString("layoutMode")?.takeIf { it.isNotBlank() } ?: defaults.layoutMode,
                    showQuickInfoStrip = snap.getBoolean("showQuickInfoStrip") ?: defaults.showQuickInfoStrip,
                    quickStat1Label = snap.getString("quickStat1Label").orEmpty(),
                    quickStat1Value = snap.getString("quickStat1Value").orEmpty(),
                    quickStat2Label = snap.getString("quickStat2Label").orEmpty(),
                    quickStat2Value = snap.getString("quickStat2Value").orEmpty(),
                    quickStat3Label = snap.getString("quickStat3Label").orEmpty(),
                    quickStat3Value = snap.getString("quickStat3Value").orEmpty(),
                    contactPhone = snap.getString("contactPhone").orEmpty(),
                    contactEmail = snap.getString("contactEmail").orEmpty(),
                    websiteUrl = snap.getString("websiteUrl").orEmpty(),
                    officeHours = snap.getString("officeHours").orEmpty(),
                    heroImageUrl = snap.getString("heroImageUrl").orEmpty()
                )
            }

    suspend fun saveCollegeProfile(config: CollegeProfileConfig): Result<Unit> {
        val path = "app_settings/sujat_ali_college"
        val defaults = CollegeProfileConfig()
        return try {
            requireUserId()
            val cleanHeroImage = config.heroImageUrl.trim()
            require(com.example.core.isValidCollegeImageInput(cleanHeroImage)) {
                "সঠিক ব্যানার ছবি অথবা https:// লিংক দিন।"
            }
            val cleanNameBn = config.collegeNameBn.trim().ifBlank { defaults.collegeNameBn }.take(160)
            db.document(path).set(
                mapOf(
                    "collegeNameBn" to cleanNameBn,
                    "collegeNameEn" to config.collegeNameEn.trim().ifBlank { defaults.collegeNameEn }.take(160),
                    "locationText" to config.locationText.trim().ifBlank { defaults.locationText }.take(180),
                    "affiliationText" to config.affiliationText.trim().ifBlank { defaults.affiliationText }.take(180),
                    "collegeCode" to config.collegeCode.trim().take(120),
                    "mottoText" to config.mottoText.trim().take(300),
                    "noticeTicker" to config.noticeTicker.trim().take(600),
                    "heroThemePreset" to config.heroThemePreset.ifBlank { defaults.heroThemePreset }.take(40),
                    "layoutMode" to config.layoutMode.ifBlank { defaults.layoutMode }.take(40),
                    "showQuickInfoStrip" to config.showQuickInfoStrip,
                    "quickStat1Label" to config.quickStat1Label.trim().take(60),
                    "quickStat1Value" to config.quickStat1Value.trim().take(80),
                    "quickStat2Label" to config.quickStat2Label.trim().take(60),
                    "quickStat2Value" to config.quickStat2Value.trim().take(80),
                    "quickStat3Label" to config.quickStat3Label.trim().take(60),
                    "quickStat3Value" to config.quickStat3Value.trim().take(80),
                    "contactPhone" to config.contactPhone.trim().take(40),
                    "contactEmail" to config.contactEmail.trim().take(160),
                    "websiteUrl" to config.websiteUrl.trim().take(300),
                    "officeHours" to config.officeHours.trim().take(160),
                    "heroImageUrl" to cleanHeroImage,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            if (checkIsAdmin()) {
                logAdminAction("UPDATE_COLLEGE_PROFILE", "Updated Sujat Ali Honours College layout (${config.layoutMode}, ${config.heroThemePreset})")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observePublishedCollegeSections(): Flow<List<CollegeSectionBlock>> =
        db.collection("college_sections")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snap ->
                snap.toObjects(CollegeSectionBlock::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<CollegeSectionBlock> { it.pinned }.thenBy { it.sortOrder })
            }

    fun observeAllCollegeSectionsForAdmin(): Flow<List<CollegeSectionBlock>> =
        db.collection("college_sections")
            .snapshots()
            .map { snap ->
                snap.toObjects(CollegeSectionBlock::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<CollegeSectionBlock> { it.sortOrder }.thenByDescending { it.pinned })
            }

    suspend fun upsertCollegeSection(section: CollegeSectionBlock): Result<Unit> {
        val docId = section.id.ifBlank { db.collection("college_sections").document().id }
        val docRef = db.collection("college_sections").document(docId)
        val allowedTypes = setOf("notice", "principal", "department", "routine", "faculty", "admission", "link", "custom")
        val allowedIcons = setOf("school", "campaign", "schedule", "groups", "book", "info", "phone", "link", "star")
        val allowedAccents = setOf("primary", "gold", "emerald", "teal", "crimson")
        val allowedSpans = setOf("full", "half")
        return try {
            requireUserId()
            val cleanTitle = section.title.trim().take(200)
            require(cleanTitle.isNotBlank()) { "কার্ডের শিরোনাম লিখুন।" }
            val cleanImageUrl = section.imageUrl.trim()
            require(com.example.core.isValidCollegeImageInput(cleanImageUrl)) {
                "সঠিক ছবি অথবা https:// লিংক দিন।"
            }
            val existing = docRef.get().await()
            docRef.set(
                mapOf(
                    "blockType" to section.blockType.takeIf { it in allowedTypes }.orEmpty().ifBlank { "custom" },
                    "title" to cleanTitle,
                    "subtitle" to section.subtitle.trim().take(250),
                    "body" to section.body.trim().take(15000),
                    "badgeText" to section.badgeText.trim().take(50),
                    "iconKey" to section.iconKey.takeIf { it in allowedIcons }.orEmpty().ifBlank { "school" },
                    "accentStyle" to section.accentStyle.takeIf { it in allowedAccents }.orEmpty().ifBlank { "primary" },
                    "layoutSpan" to section.layoutSpan.takeIf { it in allowedSpans }.orEmpty().ifBlank { "full" },
                    "actionLabel" to section.actionLabel.trim().take(80),
                    "actionUrl" to section.actionUrl.trim().take(500),
                    "imageUrl" to cleanImageUrl,
                    "pinned" to section.pinned,
                    "sortOrder" to section.sortOrder,
                    "status" to if (section.status == "draft") "draft" else "published",
                    "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (checkIsAdmin()) {
                logAdminAction("UPSERT_COLLEGE_SECTION", "${section.blockType}: $cleanTitle")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCollegeSection(sectionId: String): Result<Unit> {
        val path = "college_sections/$sectionId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            if (checkIsAdmin()) {
                logAdminAction("DELETE_COLLEGE_SECTION", "Deleted college section $sectionId")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun swapCollegeSectionOrder(
        first: CollegeSectionBlock,
        second: CollegeSectionBlock
    ): Result<Unit> {
        val firstRef = db.collection("college_sections").document(first.id)
        val secondRef = db.collection("college_sections").document(second.id)
        return try {
            requireUserId()
            val firstNewOrder = if (first.sortOrder == second.sortOrder) second.sortOrder + 1L else second.sortOrder
            val secondNewOrder = if (first.sortOrder == second.sortOrder) first.sortOrder else first.sortOrder
            db.runBatch { batch ->
                batch.update(
                    firstRef,
                    mapOf(
                        "sortOrder" to firstNewOrder,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    secondRef,
                    mapOf(
                        "sortOrder" to secondNewOrder,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "college_sections/reorder")
            Result.failure(e)
        }
    }

    suspend fun seedDefaultCollegeToFirestore(): Result<Int> {
        return try {
            requireUserId()
            saveCollegeProfile(CollegeSeedCatalog.defaultProfile).getOrThrow()
            var count = 0
            for (section in CollegeSeedCatalog.starterSections) {
                upsertCollegeSection(section).getOrThrow()
                count++
            }
            if (checkIsAdmin()) {
                logAdminAction("SEED_COLLEGE_PORTAL", "Published Sujat Ali Honours College template ($count sections)")
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "college_sections/seed")
            Result.failure(e)
        }
    }

    suspend fun saveLearningProgressSummary(
        userId: String,
        progress: com.example.core.KeyboardLabProgress,
        completedSkills: Set<String>
    ): Result<Unit> {
        val path = "users/$userId/learning_progress/summary"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "User mismatch" }
            db.document(path).set(
                mapOf(
                    "userId" to uid,
                    "bestWpm" to progress.bestWpm.coerceIn(0, 350),
                    "avgAccuracy" to progress.avgAccuracy.coerceIn(0, 100),
                    "totalTypingSessions" to progress.totalSessions.coerceIn(0, 100000),
                    "totalWordsTyped" to progress.totalWordsTyped.coerceIn(0, 10000000),
                    "completedLessonCount" to progress.completedLessonIds.size.coerceIn(0, 200),
                    "streakDays" to progress.streakDays.coerceIn(0, 10000),
                    "completedSkillIds" to completedSkills.take(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun loadLearningProgressSummary(userId: String): Result<com.example.data.model.LearningProgressSummary?> {
        val path = "users/$userId/learning_progress/summary"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "User mismatch" }
            val snap = db.document(path).get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                Result.success(
                    snap.toObject(
                        com.example.data.model.LearningProgressSummary::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }
}
