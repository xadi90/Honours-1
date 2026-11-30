package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CollegeProfileConfig(
    val collegeNameBn: String = "সুজাত আলী অনার্স কলেজ, পিংনা",
    val collegeNameEn: String = "Sujat Ali Honours College, Pingna",
    val locationText: String = "পিংনা, সরিষাবাড়ী, জামালপুর",
    val affiliationText: String = "জাতীয় বিশ্ববিদ্যালয় অধিভুক্ত",
    val collegeCode: String = "Sujat Ali Honours College • Pingna",
    val mottoText: String = "জ্ঞান, শৃঙ্খলা ও মানবিক উৎকর্ষের ঐতিহ্যবাহী বিদ্যাপীঠ",
    val noticeTicker: String = "সুজাত আলী অনার্স কলেজ, পিংনা-এর সকল জরুরি নোটিশ, ক্লাস রুটিন, অনার্স বিভাগ ও ক্যাম্পাস আপডেট এখান থেকে নিয়মিত দেখুন।",
    val heroThemePreset: String = "navy_gold", // navy_gold | emerald_teal | royal_indigo | crimson_gold
    val layoutMode: String = "cards", // cards | compact | grid
    val showQuickInfoStrip: Boolean = true,
    val quickStat1Label: String = "অধিভুক্তি",
    val quickStat1Value: String = "জাতীয় বিশ্ববিদ্যালয়",
    val quickStat2Label: String = "ক্যাম্পাস",
    val quickStat2Value: String = "পিংনা, সরিষাবাড়ী",
    val quickStat3Label: String = "প্রোগ্রাম",
    val quickStat3Value: String = "অনার্স ও ডিগ্রি",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val websiteUrl: String = "",
    val officeHours: String = "রবিবার – বৃহস্পতিবার • সকাল ৯:০০ – বিকাল ৪:০০",
    val heroImageUrl: String = ""
)

@Keep
@IgnoreExtraProperties
data class CollegeSectionBlock(
    @DocumentId val id: String = "",
    val blockType: String = "custom", // notice | principal | department | routine | faculty | admission | link | custom
    val title: String = "",
    val subtitle: String = "",
    val body: String = "",
    val badgeText: String = "",
    val iconKey: String = "school", // school | campaign | schedule | groups | book | info | phone | link | star
    val accentStyle: String = "primary", // primary | gold | emerald | teal | crimson
    val layoutSpan: String = "full", // full | half
    val actionLabel: String = "",
    val actionUrl: String = "",
    val imageUrl: String = "",
    val pinned: Boolean = false,
    val sortOrder: Long = 0L,
    val status: String = "published", // published | draft
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CollegeModerator(
    @DocumentId val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val note: String = "",
    val active: Boolean = true,
    val addedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CollegePost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorDept: String = "",
    val authorYear: Long = 1L,
    val authorPhotoUrl: String = "",
    val category: String = "general", // general | notice | notes | question | campus
    val text: String = "",
    val imageUrl: String = "",
    val likedBy: List<String> = emptyList(),
    val reactions: Map<String, String> = emptyMap(),
    val bgStyle: String = "",
    val feeling: String = "",
    val shareCount: Long = 0L,
    val commentCount: Long = 0L,
    val pinned: Boolean = false,
    val pollOptions: List<String> = emptyList(),
    val pollVotes: Map<String, Int> = emptyMap(),
    val hashtags: List<String> = emptyList(),
    val threadItems: List<String> = emptyList(),
    val repostCount: Long = 0L,
    val repostedBy: List<String> = emptyList(),
    val quotedPostId: String = "",
    val quotedAuthorName: String = "",
    val quotedAuthorDept: String = "",
    val quotedText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun myReaction(uid: String): String? {
        if (uid.isBlank()) return null
        val mapped = reactions[uid]?.takeIf { it.isNotBlank() }
        if (mapped != null) return mapped
        return if (uid in likedBy) "👍" else null
    }

    fun totalReactionCount(): Int = (reactions.keys + likedBy).toSet().size

    fun topReactionEmojis(): List<String> {
        val counts = linkedMapOf<String, Int>()
        for ((_, emoji) in reactions) {
            if (emoji.isNotBlank()) {
                counts[emoji] = (counts[emoji] ?: 0) + 1
            }
        }
        val legacyThumbs = likedBy.count { it !in reactions.keys }
        if (legacyThumbs > 0) {
            counts["👍"] = (counts["👍"] ?: 0) + legacyThumbs
        }
        return counts.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
    }

    fun hasPoll(): Boolean = pollOptions.size >= 2

    fun myPollVote(uid: String): Int? =
        if (uid.isBlank()) null else pollVotes[uid]?.takeIf { it in pollOptions.indices }

    fun pollVoteCount(optionIndex: Int): Int =
        pollVotes.values.count { it == optionIndex }

    fun totalPollVotes(): Int =
        pollVotes.values.count { it in pollOptions.indices }

    fun isThread(): Boolean = threadItems.any { it.isNotBlank() }

    fun isQuotePost(): Boolean = quotedPostId.isNotBlank()

    fun isRepostedBy(uid: String): Boolean = uid.isNotBlank() && uid in repostedBy
}

@Keep
@IgnoreExtraProperties
data class CollegePostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorDept: String = "",
    val authorPhotoUrl: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

