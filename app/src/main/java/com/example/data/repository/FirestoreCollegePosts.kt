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

private fun extractCleanHashtags(text: String, extraTags: List<String>): List<String> {
    val inline = Regex("#([\\p{L}\\p{N}_]{2,28})")
        .findAll(text)
        .map { "#${it.groupValues[1]}" }
        .toList()
    return (extraTags + inline)
        .map { it.trim().take(32) }
        .filter { it.length >= 2 }
        .distinct()
        .take(6)
}

suspend fun FirestoreRepository.createCollegePost(
    profile: UserProfile?,
    category: String,
    text: String,
    imageUrl: String = "",
    bgStyle: String = "",
    feeling: String = "",
    pollOptions: List<String> = emptyList(),
    hashtags: List<String> = emptyList()
): Result<Unit> {
    val docRef = db.collection("college_posts").document()
    return try {
        val uid = requireUserId()
        val cleanText = text.trim().take(3900)
        val cleanImage = imageUrl.trim()
        val cleanPoll = pollOptions.map { it.trim().take(90) }.filter { it.isNotEmpty() }.distinct().take(4)
        require(cleanText.isNotEmpty() || cleanImage.isNotEmpty() || cleanPoll.size >= 2) {
            "পোস্টে কিছু লিখুন, ছবি যুক্ত করুন অথবা পোল তৈরি করুন।"
        }
        require(cleanPoll.isEmpty() || cleanPoll.size >= 2) {
            "পোলের জন্য কমপক্ষে ২টি অপশন দিন।"
        }
        require(isValidCollegeImageInput(cleanImage)) {
            "ছবির ফরম্যাট বা সাইজ সঠিক নয়।"
        }
        val safeCategory = if (category in ALLOWED_POST_CATEGORIES) category else "general"
        val safeBgStyle = if (cleanImage.isBlank() && cleanPoll.isEmpty() && bgStyle in ALLOWED_BG_STYLES) bgStyle else ""
        val safeFeeling = feeling.trim().take(50)
        val cleanTags = extractCleanHashtags(cleanText, hashtags)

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
                "pollOptions" to cleanPoll,
                "pollVotes" to emptyMap<String, Int>(),
                "hashtags" to cleanTags,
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

suspend fun FirestoreRepository.updateCollegePost(
    postId: String,
    category: String,
    text: String,
    bgStyle: String,
    feeling: String,
    hashtags: List<String> = emptyList()
): Result<Unit> {
    val path = "college_posts/$postId"
    return try {
        requireUserId()
        val cleanText = text.trim().take(3900)
        require(cleanText.isNotEmpty()) { "পোস্টের লেখা খালি রাখা যাবে না।" }
        val safeCategory = if (category in ALLOWED_POST_CATEGORIES) category else "general"
        val safeBgStyle = if (bgStyle in ALLOWED_BG_STYLES) bgStyle else ""
        val safeFeeling = feeling.trim().take(50)
        val cleanTags = extractCleanHashtags(cleanText, hashtags)

        db.document(path).update(
            mapOf(
                "category" to safeCategory,
                "text" to cleanText,
                "bgStyle" to safeBgStyle,
                "feeling" to safeFeeling,
                "hashtags" to cleanTags,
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

suspend fun FirestoreRepository.voteCollegePostPoll(
    postId: String,
    optionIndex: Int
): Result<Unit> {
    val path = "college_posts/$postId"
    return try {
        val uid = requireUserId()
        require(optionIndex in 0..3) { "সঠিক পোল অপশন বাছাই করুন।" }
        db.document(path).update(
            mapOf(
                "pollVotes.$uid" to optionIndex,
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
