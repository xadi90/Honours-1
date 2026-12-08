package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.isValidCollegeImageInput
import com.example.data.model.CampusFriendship
import com.example.data.model.CampusNotification
import com.example.data.model.CampusStory
import com.example.data.model.ChatUserProfile
import com.example.data.model.UserProfile
import com.example.data.model.campusFriendshipPairId
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val ALLOWED_STORY_BG_STYLES = setOf("fb_blue", "sunset", "emerald", "purple", "crimson", "gold")

class FirestoreCampusBookRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
    }
    private val auth: FirebaseAuth by lazy { Firebase.auth }

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google to use Solución Social.")

    private fun resolveMyName(profile: UserProfile?): String {
        val fromProfile = profile?.displayName?.trim().orEmpty()
        if (fromProfile.isNotEmpty()) return fromProfile.take(100)
        val fromAuth = auth.currentUser?.displayName?.trim().orEmpty()
        if (fromAuth.isNotEmpty()) return fromAuth.take(100)
        return "শিক্ষার্থী"
    }

    private fun resolveMyDept(profile: UserProfile?): String {
        val dept = profile?.selectedDepartmentName?.trim().orEmpty()
        return if (dept.isNotEmpty()) dept.take(110) else "অনার্স শিক্ষার্থী"
    }

    private fun resolveMyPhoto(profile: UserProfile?): String {
        val candidate = profile?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: auth.currentUser?.photoUrl?.toString()?.trim().orEmpty()
        return if (isValidCollegeImageInput(candidate)) candidate else ""
    }

    // --- Stories ---
    fun observeStories(): Flow<List<CampusStory>> =
        db.collection("campus_stories")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(80)
            .snapshots()
            .map { snap ->
                val now = System.currentTimeMillis()
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(
                            CampusStory::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }.getOrNull()
                }.filter { it.isActive(now) }
            }

    suspend fun createStory(
        profile: UserProfile?,
        text: String,
        imageUrl: String,
        bgStyle: String
    ): Result<Unit> {
        val docRef = db.collection("campus_stories").document()
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(400)
            val cleanImage = imageUrl.trim()
            require(cleanText.isNotEmpty() || cleanImage.isNotEmpty()) {
                "স্টোরিতে কিছু লিখুন অথবা ছবি যুক্ত করুন।"
            }
            require(isValidCollegeImageInput(cleanImage)) {
                "স্টোরির ছবির ফরম্যাট বা সাইজ সঠিক নয়।"
            }
            val safeBg = if (bgStyle in ALLOWED_STORY_BG_STYLES) bgStyle else "fb_blue"

            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to resolveMyName(profile),
                    "authorDept" to resolveMyDept(profile),
                    "authorPhotoUrl" to resolveMyPhoto(profile),
                    "text" to cleanText,
                    "imageUrl" to cleanImage,
                    "bgStyle" to safeBg,
                    "viewedBy" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markStoryViewed(storyId: String): Result<Unit> {
        val path = "campus_stories/$storyId"
        return try {
            val uid = requireUserId()
            db.document(path).update(
                mapOf("viewedBy" to FieldValue.arrayUnion(uid))
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStory(storyId: String): Result<Unit> {
        val path = "campus_stories/$storyId"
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

    // --- Friendships ---
    fun observeMyFriendships(myUid: String): Flow<List<CampusFriendship>> =
        db.collection("campus_friendships")
            .whereArrayContains("userIds", myUid)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(
                            CampusFriendship::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }.getOrNull()
                }.sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            }

    suspend fun sendFriendRequest(
        myProfile: UserProfile?,
        target: ChatUserProfile
    ): Result<Unit> {
        val myUid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("দয়া করে লগইন করুন।"))
        if (target.userId.isBlank() || target.userId == myUid) {
            return Result.failure(IllegalArgumentException("সঠিক ব্যবহারকারী নির্বাচন করুন।"))
        }
        val pairId = campusFriendshipPairId(myUid, target.userId)
        val docRef = db.collection("campus_friendships").document(pairId)
        return try {
            val myName = resolveMyName(myProfile)
            val myDept = resolveMyDept(myProfile)
            val myPhoto = resolveMyPhoto(myProfile)
            val targetPhoto = target.photoUrl.trim().takeIf { isValidCollegeImageInput(it) }.orEmpty()
            val sortedIds = if (myUid <= target.userId) {
                listOf(myUid, target.userId)
            } else {
                listOf(target.userId, myUid)
            }

            docRef.set(
                mapOf(
                    "userIds" to sortedIds,
                    "requesterId" to myUid,
                    "receiverId" to target.userId,
                    "status" to "pending",
                    "userNames" to mapOf(
                        myUid to myName,
                        target.userId to target.displayName.ifBlank { "সহপাঠী" }.take(100)
                    ),
                    "userDepts" to mapOf(
                        myUid to myDept,
                        target.userId to target.departmentName.ifBlank { "অনার্স শিক্ষার্থী" }.take(110)
                    ),
                    "userPhotos" to mapOf(
                        myUid to myPhoto,
                        target.userId to targetPhoto
                    ),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            createNotification(
                recipientUid = target.userId,
                actorProfile = myProfile,
                type = "friend_request",
                targetId = pairId,
                message = "$myName আপনাকে ফ্রেন্ড রিকোয়েস্ট পাঠিয়েছেন।"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(
        friendship: CampusFriendship,
        myProfile: UserProfile?
    ): Result<Unit> {
        val pairId = friendship.id.ifBlank {
            campusFriendshipPairId(friendship.requesterId, friendship.receiverId)
        }
        val path = "campus_friendships/$pairId"
        return try {
            val myUid = requireUserId()
            val myName = resolveMyName(myProfile)
            val updatedNames = friendship.userNames.toMutableMap().apply { put(myUid, myName) }
            val updatedDepts = friendship.userDepts.toMutableMap().apply { put(myUid, resolveMyDept(myProfile)) }
            val updatedPhotos = friendship.userPhotos.toMutableMap().apply { put(myUid, resolveMyPhoto(myProfile)) }

            db.document(path).update(
                mapOf(
                    "status" to "accepted",
                    "userNames" to updatedNames,
                    "userDepts" to updatedDepts,
                    "userPhotos" to updatedPhotos,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (friendship.requesterId.isNotBlank() && friendship.requesterId != myUid) {
                createNotification(
                    recipientUid = friendship.requesterId,
                    actorProfile = myProfile,
                    type = "friend_accept",
                    targetId = pairId,
                    message = "$myName আপনার ফ্রেন্ড রিকোয়েস্ট গ্রহণ করেছেন।"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriendship(pairId: String): Result<Unit> {
        val path = "campus_friendships/$pairId"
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

    // --- Social Notifications ---
    fun observeMyNotifications(myUid: String): Flow<List<CampusNotification>> =
        db.collection("campus_notifications")
            .whereEqualTo("userId", myUid)
            .limit(60)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { doc ->
                    runCatching {
                        doc.toObject(
                            CampusNotification::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }.getOrNull()
                }.sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun createNotification(
        recipientUid: String,
        actorProfile: UserProfile?,
        type: String,
        targetId: String,
        message: String
    ): Result<Unit> {
        val docRef = db.collection("campus_notifications").document()
        return try {
            val actorUid = requireUserId()
            if (recipientUid.isBlank() || recipientUid == actorUid) {
                return Result.success(Unit)
            }
            val safeType = if (type in setOf("reaction", "comment", "friend_request", "friend_accept")) type else "reaction"
            docRef.set(
                mapOf(
                    "userId" to recipientUid.take(128),
                    "actorId" to actorUid,
                    "actorName" to resolveMyName(actorProfile),
                    "actorPhotoUrl" to resolveMyPhoto(actorProfile),
                    "type" to safeType,
                    "targetId" to targetId.take(128),
                    "message" to message.trim().take(280),
                    "isRead" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort notification: don't fail the primary action (reaction/comment/friend request)
            Result.success(Unit)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "campus_notifications/$notificationId"
        return try {
            requireUserId()
            db.document(path).update("isRead", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> {
        if (unreadIds.isEmpty()) return Result.success(Unit)
        return try {
            requireUserId()
            val batch = db.batch()
            unreadIds.take(40).forEach { id ->
                batch.update(db.collection("campus_notifications").document(id), "isRead", true)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "campus_notifications/batch")
            Result.failure(e)
        }
    }
}
