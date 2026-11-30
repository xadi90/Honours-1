package com.example.data.repository

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.isValidCollegeImageInput
import com.example.data.model.CollegePost
import com.example.data.model.CollegePostComment
import com.example.data.model.UserProfile
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val ALLOWED_POST_CATEGORIES = setOf("general", "notice", "notes", "question", "campus")
private val ALLOWED_BG_STYLES = setOf("", "fb_blue", "sunset", "emerald", "purple", "crimson", "gold")

private fun FirestoreRepository.resolvePostAuthorName(profile: UserProfile?): String {
    val fromProfile = profile?.displayName?.trim().orEmpty()
    if (fromProfile.isNotEmpty()) return fromProfile.take(100)
    val fromAuth = auth.currentUser?.displayName?.trim().orEmpty()
    if (fromAuth.isNotEmpty()) return fromAuth.take(100)
    return "কলেজ শিক্ষার্থী"
}

private fun FirestoreRepository.resolvePostAuthorDept(profile: UserProfile?): String {
    val dept = profile?.selectedDepartmentName?.trim().orEmpty()
    return if (dept.isNotEmpty()) dept.take(110) else "সুজাত আলী অনার্স কলেজ"
}

private fun FirestoreRepository.resolvePostAuthorPhoto(profile: UserProfile?): String {
    val candidate = profile?.photoUrl?.trim()?.takeIf { it.isNotEmpty() }
        ?: auth.currentUser?.photoUrl?.toString()?.trim().orEmpty()
    return if (isValidCollegeImageInput(candidate)) candidate else ""
}

fun FirestoreRepository.observeCollegePosts(): Flow<List<CollegePost>> =
    db.collection("college_posts")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(120)
        .snapshots()
        .map { snap ->
            snap.documents.mapNotNull { doc ->
                runCatching {
                    doc.toObject(
                        CollegePost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.getOrNull()
            }.sortedWith(
                compareByDescending<CollegePost> { it.pinned }
                    .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
        }

fun FirestoreRepository.observeCollegePostComments(postId: String): Flow<List<CollegePostComment>> =
    db.collection("college_posts")
        .document(postId)
        .collection("comments")
        .orderBy("createdAt", Query.Direction.ASCENDING)
        .limit(200)
        .snapshots()
        .map { snap ->
            snap.documents.mapNotNull { doc ->
                runCatching {
                    doc.toObject(
                        CollegePostComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.getOrNull()
            }
        }

suspend fun FirestoreRepository.createCollegePost(
    profile: UserProfile?,
    category: String,
    text: String,
    imageUrl: String = "",
    bgStyle: String = "",
    feeling: String = ""
): Result<Unit> {
    val docRef = db.collection("college_posts").document()
    return try {
        val uid = requireUserId()
        val cleanText = text.trim().take(3900)
        val cleanImage = imageUrl.trim()
        require(cleanText.isNotEmpty() || cleanImage.isNotEmpty()) {
            "পোস্টে কিছু লিখুন অথবা ছবি যুক্ত করুন।"
        }
        require(isValidCollegeImageInput(cleanImage)) {
            "ছবির ফরম্যাট বা সাইজ সঠিক নয়।"
        }
        val safeCategory = if (category in ALLOWED_POST_CATEGORIES) category else "general"
        val safeBgStyle = if (cleanImage.isBlank() && bgStyle in ALLOWED_BG_STYLES) bgStyle else ""
        val safeFeeling = feeling.trim().take(50)

        docRef.set(
            mapOf(
                "authorId" to uid,
                "authorName" to resolvePostAuthorName(profile),
                "authorDept" to resolvePostAuthorDept(profile),
                "authorYear" to (profile?.selectedYear ?: 1L).coerceIn(1L, 4L),
                "authorPhotoUrl" to resolvePostAuthorPhoto(profile),
                "category" to safeCategory,
                "text" to cleanText,
                "imageUrl" to cleanImage,
                "likedBy" to emptyList<String>(),
                "reactions" to emptyMap<String, String>(),
                "bgStyle" to safeBgStyle,
                "feeling" to safeFeeling,
                "shareCount" to 0L,
                "commentCount" to 0L,
                "pinned" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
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

suspend fun FirestoreRepository.toggleLikeCollegePost(
    postId: String,
    currentlyLiked: Boolean
): Result<Unit> = setCollegePostReaction(
    postId = postId,
    emoji = "👍",
    currentlySameReaction = currentlyLiked
)

suspend fun FirestoreRepository.setCollegePostReaction(
    postId: String,
    emoji: String,
    currentlySameReaction: Boolean
): Result<Unit> {
    val path = "college_posts/$postId"
    return try {
        val uid = requireUserId()
        val safeEmoji = emoji.trim().take(8).ifBlank { "👍" }
        val likeOp = if (currentlySameReaction) FieldValue.arrayRemove(uid) else FieldValue.arrayUnion(uid)
        val reactionOp: Any = if (currentlySameReaction) FieldValue.delete() else safeEmoji
        db.document(path).update(
            mapOf(
                "likedBy" to likeOp,
                "reactions.$uid" to reactionOp,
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

suspend fun FirestoreRepository.incrementCollegePostShare(postId: String): Result<Unit> {
    val path = "college_posts/$postId"
    return try {
        requireUserId()
        db.document(path).update(
            mapOf(
                "shareCount" to FieldValue.increment(1L),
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

suspend fun FirestoreRepository.togglePinCollegePost(
    postId: String,
    currentlyPinned: Boolean
): Result<Unit> {
    val path = "college_posts/$postId"
    return try {
        requireUserId()
        db.document(path).update(
            mapOf(
                "pinned" to !currentlyPinned,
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

suspend fun FirestoreRepository.deleteCollegePost(postId: String): Result<Unit> {
    val path = "college_posts/$postId"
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

suspend fun FirestoreRepository.addCollegePostComment(
    postId: String,
    profile: UserProfile?,
    text: String
): Result<Unit> {
    val postRef = db.collection("college_posts").document(postId)
    val commentRef = postRef.collection("comments").document()
    return try {
        val uid = requireUserId()
        val cleanText = text.trim().take(1450)
        require(cleanText.isNotEmpty()) { "মন্তব্য লিখুন।" }

        val batch = db.batch()
        batch.set(
            commentRef,
            mapOf(
                "postId" to postId,
                "authorId" to uid,
                "authorName" to resolvePostAuthorName(profile),
                "authorDept" to resolvePostAuthorDept(profile),
                "authorPhotoUrl" to resolvePostAuthorPhoto(profile),
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            postRef,
            mapOf(
                "commentCount" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, commentRef.path)
        Result.failure(e)
    }
}

suspend fun FirestoreRepository.deleteCollegePostComment(
    postId: String,
    commentId: String
): Result<Unit> {
    val postRef = db.collection("college_posts").document(postId)
    val commentRef = postRef.collection("comments").document(commentId)
    return try {
        requireUserId()
        val postSnap = postRef.get().await()
        val currentCount = postSnap.getLong("commentCount") ?: 0L
        val batch = db.batch()
        batch.delete(commentRef)
        if (currentCount > 0L) {
            batch.update(
                postRef,
                mapOf(
                    "commentCount" to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, commentRef.path)
        Result.failure(e)
    }
}
