package com.example

import com.example.core.UpdateChecker
import com.example.data.model.CampusFriendship
import com.example.data.model.CampusStory
import com.example.data.model.CollegePost
import com.example.data.model.campusFriendshipPairId
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class CampusBookAndUpdateUnitTest {

    @Test
    fun compareSemanticVersions_handlesPatchMinorMajor() {
        assertTrue(UpdateChecker.compareSemanticVersions("1.0.5", "1.0.4") > 0)
        assertTrue(UpdateChecker.compareSemanticVersions("1.1.0", "1.0.9") > 0)
        assertTrue(UpdateChecker.compareSemanticVersions("2.0", "1.9.9") > 0)
        assertEquals(0, UpdateChecker.compareSemanticVersions("v1.2.0", "1.2"))
        assertTrue(UpdateChecker.compareSemanticVersions("1.0.2", "1.0.3") < 0)
    }

    @Test
    fun collegePost_reactionsAndLegacyLikedByMergeCleanly() {
        val post = CollegePost(
            id = "p1",
            authorId = "u1",
            likedBy = listOf("u2", "u3"),
            reactions = mapOf("u2" to "❤️", "u4" to "😂")
        )
        assertEquals("❤️", post.myReaction("u2"))
        assertEquals("👍", post.myReaction("u3"))
        assertEquals("😂", post.myReaction("u4"))
        assertNull(post.myReaction("u99"))
        assertEquals(3, post.totalReactionCount())

        val top = post.topReactionEmojis()
        assertEquals(3, top.size)
        assertTrue(top.containsAll(listOf("❤️", "😂", "👍")))
    }

    @Test
    fun campusStory_activeWithin24HoursAndExpiredAfter() {
        val nowMs = 1_700_000_000_000L
        val freshStory = CampusStory(
            id = "s_fresh",
            createdAt = Timestamp(Date(nowMs - 3_600_000L)) // 1 hour ago
        )
        val expiredStory = CampusStory(
            id = "s_old",
            createdAt = Timestamp(Date(nowMs - 90_000_000L)) // 25 hours ago
        )
        assertTrue(freshStory.isActive(nowMs))
        assertFalse(expiredStory.isActive(nowMs))
    }

    @Test
    fun campusFriendship_deterministicPairIdAndPartnerResolution() {
        val idAB = campusFriendshipPairId("uid_a", "uid_b")
        val idBA = campusFriendshipPairId("uid_b", "uid_a")
        assertEquals("uid_a_uid_b", idAB)
        assertEquals(idAB, idBA)

        val friendship = CampusFriendship(
            id = idAB,
            userIds = listOf("uid_a", "uid_b"),
            requesterId = "uid_a",
            receiverId = "uid_b",
            status = "accepted",
            userNames = mapOf("uid_a" to "আয়েশা", "uid_b" to "রহিম"),
            userDepts = mapOf("uid_a" to "রাষ্ট্রবিজ্ঞান", "uid_b" to "ইতিহাস")
        )
        assertEquals("uid_b", friendship.partnerUid("uid_a"))
        assertEquals("রহিম", friendship.partnerName("uid_a"))
        assertEquals("ইতিহাস", friendship.partnerDept("uid_a"))
        assertEquals("uid_a", friendship.partnerUid("uid_b"))
        assertEquals("আয়েশা", friendship.partnerName("uid_b"))
    }

    @Test
    fun collegePost_pollCountsAndUserVoteResolveCorrectly() {
        val pollPost = CollegePost(
            id = "poll_1",
            authorId = "u1",
            pollOptions = listOf("সকাল ১০টা", "বিকাল ৩টা", "সন্ধ্যা ৭টা"),
            pollVotes = mapOf("u1" to 0, "u2" to 1, "u3" to 1, "u4" to 99),
            hashtags = listOf("#রুটিন", "#পরীক্ষা")
        )
        assertTrue(pollPost.hasPoll())
        assertEquals(0, pollPost.myPollVote("u1"))
        assertEquals(1, pollPost.myPollVote("u2"))
        assertNull(pollPost.myPollVote("u4")) // out-of-range vote ignored
        assertNull(pollPost.myPollVote("u99"))
        assertEquals(1, pollPost.pollVoteCount(0))
        assertEquals(2, pollPost.pollVoteCount(1))
        assertEquals(0, pollPost.pollVoteCount(2))
        assertEquals(3, pollPost.totalPollVotes())
    }
}
