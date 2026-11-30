package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

val campusReactionChoices: List<Pair<String, String>> = listOf(
    "👍" to "লাইক",
    "❤️" to "লাভ",
    "🔥" to "দারুণ",
    "👏" to "সাবাস",
    "😂" to "মজা",
    "😮" to "ওয়াও",
    "😢" to "স্যাড"
)

val campusFeelingChoices: List<String> = listOf(
    "",
    "অনুপ্রাণিত ✨",
    "পড়াশোনা করছি 📚",
    "পরীক্ষার প্রস্তুতি ✍️",
    "লাইব্রেরি টাইম 🏛️",
    "ক্যাম্পাসে আড্ডা ☕",
    "সাহায্য প্রয়োজন 🤝"
)

val campusBgStyleIds: List<String> = listOf(
    "",
    "emerald",
    "fb_blue",
    "sunset",
    "purple",
    "crimson",
    "gold"
)

val campusQuickHashtags: List<String> = listOf(
    "#অনার্স_সাজেশন",
    "#ক্লাস_নোট",
    "#পরীক্ষার_রুটিন",
    "#ক্যাম্পাস_আড্ডা",
    "#প্রশ্ন_উত্তর",
    "#বিভাগীয়_তথ্য"
)

fun campusFriendshipPairId(uidA: String, uidB: String): String =
    if (uidA <= uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"

@Keep
@IgnoreExtraProperties
data class CampusStory(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorDept: String = "",
    val authorPhotoUrl: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val bgStyle: String = "fb_blue",
    val viewedBy: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun isActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        val created = createdAt?.toDate()?.time ?: return true
        return (nowMs - created) <= 86_400_000L
    }
}

@Keep
@IgnoreExtraProperties
data class CampusFriendship(
    @DocumentId val id: String = "",
    val userIds: List<String> = emptyList(),
    val requesterId: String = "",
    val receiverId: String = "",
    val status: String = "pending", // pending | accepted
    val userNames: Map<String, String> = emptyMap(),
    val userDepts: Map<String, String> = emptyMap(),
    val userPhotos: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun partnerUid(myUid: String): String =
        userIds.firstOrNull { it != myUid } ?: if (requesterId == myUid) receiverId else requesterId

    fun partnerName(myUid: String): String {
        val partner = partnerUid(myUid)
        return userNames[partner]?.takeIf { it.isNotBlank() } ?: "সহপাঠী"
    }

    fun partnerDept(myUid: String): String {
        val partner = partnerUid(myUid)
        return userDepts[partner]?.takeIf { it.isNotBlank() } ?: "অনার্স শিক্ষার্থী"
    }

    fun partnerPhoto(myUid: String): String {
        val partner = partnerUid(myUid)
        return userPhotos[partner].orEmpty()
    }
}

@Keep
@IgnoreExtraProperties
data class CampusNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val actorPhotoUrl: String = "",
    val type: String = "reaction", // reaction | comment | friend_request | friend_accept
    val targetId: String = "",
    val message: String = "",
    @get:PropertyName("isRead") @PropertyName("isRead")
    val isRead: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)
