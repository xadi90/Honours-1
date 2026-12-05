package com.example

import com.example.core.AppSecurityGuard
import com.example.core.ClientRateLimiter
import com.example.core.UpdateChecker
import com.example.data.model.CampusFriendship
import com.example.data.model.CampusStory
import com.example.data.model.CollegePost
import com.example.data.model.campusFriendshipPairId
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.security.MessageDigest
import java.util.Date

class CampusBookAndUpdateUnitTest {

    @Test
    fun updateChecker_respectsRemoteUpdateDisabledToggle() = runBlocking {
        val disabled = UpdateChecker.checkForUpdates(
            remoteVersionCode = 999,
            remoteVersionName = "9.9.9",
            remoteNotes = "Test release",
            remoteDownloadUrl = "https://github.com/xadi90/Honours-1/releases/latest/download/HonoursSolution.apk",
            remoteForceUpdate = true,
            remoteUpdateEnabled = false
        )
        assertFalse(disabled.updateAvailable)
        assertFalse(disabled.forceUpdate)

        val enabled = UpdateChecker.checkForUpdates(
            remoteVersionCode = 999,
            remoteVersionName = "9.9.9",
            remoteNotes = "Test release",
            remoteDownloadUrl = "https://github.com/xadi90/Honours-1/releases/latest/download/HonoursSolution.apk",
            remoteForceUpdate = true,
            remoteUpdateEnabled = true
        )
        assertTrue(enabled.updateAvailable)
        assertTrue(enabled.forceUpdate)

        assertEquals("HonoursSolution-v1.0.42.apk", UpdateChecker.buildVersionedApkFileName("v1.0.42"))
        assertEquals("HonoursSolution-v1.0.42.apk", UpdateChecker.buildVersionedApkFileName("1.0.42"))
        assertEquals("HonoursSolution-v1.0_43.apk", UpdateChecker.buildVersionedApkFileName("../1.0/43"))
    }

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

    @Test
    fun collegePost_threadQuoteAndRepostHelpersWorkCleanly() {
        val post = CollegePost(
            id = "th_1",
            authorId = "u1",
            threadItems = listOf("পর্ব ২: সংবিধান", "পর্ব ৩: সারসংক্ষেপ"),
            quotedPostId = "orig_9",
            quotedAuthorName = "Rahim",
            quotedText = "মূল প্রশ্ন",
            repostedBy = listOf("u2", "u3"),
            repostCount = 2L
        )
        assertTrue(post.isThread())
        assertTrue(post.isQuotePost())
        assertTrue(post.isRepostedBy("u2"))
        assertFalse(post.isRepostedBy("u99"))
    }

    @Test
    fun securityGuard_blocksUnsafeUrlsAndPrivateHosts() {
        assertNull(AppSecurityGuard.sanitizeHttpsUrl("http://example.com/app.apk"))
        assertNull(AppSecurityGuard.sanitizeHttpsUrl("javascript:alert(1)"))
        assertNull(AppSecurityGuard.sanitizeHttpsUrl("https://localhost/admin"))
        assertNull(AppSecurityGuard.sanitizeHttpsUrl("https://127.0.0.1/internal"))
        assertNull(AppSecurityGuard.sanitizeHttpsUrl("https://169.254.169.254/latest/meta-data"))
        assertNull(AppSecurityGuard.sanitizeHttpsUrl("https://192.168.1.50/secret"))
        assertNull(AppSecurityGuard.sanitizeHttpsUrl("https://user:pass@github.com/repo"))

        assertEquals(
            "https://github.com/xadi90/Honours-1/releases/latest",
            AppSecurityGuard.sanitizeHttpsUrl(" https://github.com/xadi90/Honours-1/releases/latest ")
        )
        assertNull(AppSecurityGuard.sanitizeActionUri("intent:#Intent;end"))
        assertNull(AppSecurityGuard.sanitizeActionUri("file:///etc/passwd"))
        assertEquals("mailto:college@example.com", AppSecurityGuard.sanitizeActionUri("mailto:college@example.com"))
        assertEquals("tel:+8801711000000", AppSecurityGuard.sanitizeActionUri("tel:+880 1711 000000"))
    }

    @Test
    fun securityGuard_confinesFilesAndHashesPinWithPbkdf2() {
        val tempDir = Files.createTempDirectory("honours_sec_test").toFile()
        try {
            val confined = AppSecurityGuard.resolveConfinedFile(
                baseDir = tempDir,
                rawFileName = "../../etc/passwd",
                fallbackName = "safe.pdf"
            )
            assertTrue(confined.canonicalPath.startsWith(tempDir.canonicalPath))
            assertFalse(confined.name.contains(".."))
        } finally {
            tempDir.deleteRecursively()
        }

        val pbkdfHash = AppSecurityGuard.hashAdminPinPbkdf2("7890")
        assertTrue(pbkdfHash.startsWith("pbkdf2_v2$"))
        assertTrue(AppSecurityGuard.verifyAdminPinHash("7890", pbkdfHash))
        assertFalse(AppSecurityGuard.verifyAdminPinHash("0000", pbkdfHash))

        // Legacy SHA-256 compatibility also verifies safely
        val legacySha = MessageDigest.getInstance("SHA-256")
            .digest("1234".toByteArray())
            .joinToString("") { "%02x".format(it) }
        assertTrue(AppSecurityGuard.verifyAdminPinHash("1234", legacySha))
    }

    @Test
    fun clientRateLimiter_throttlesBurstRequests() {
        var nowMs = 1_000L
        val limiter = ClientRateLimiter { nowMs }

        assertTrue(limiter.tryAcquire("post", minCooldownMs = 2000L, maxPerWindow = 3).allowed)
        nowMs += 500L
        val blocked = limiter.tryAcquire("post", minCooldownMs = 2000L, maxPerWindow = 3)
        assertFalse(blocked.allowed)
        assertNotNull(blocked.retryAfterSeconds)

        nowMs += 2000L
        assertTrue(limiter.tryAcquire("post", minCooldownMs = 2000L, maxPerWindow = 3).allowed)
    }
}
