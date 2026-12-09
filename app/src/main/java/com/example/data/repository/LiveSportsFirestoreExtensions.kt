package com.example.data.repository

import com.example.core.AppSecurityGuard
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.LiveBroadcastChannel
import com.example.data.model.LiveSportsChannelsConfig
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val DOC_LIVE_SPORTS_CHANNELS = "live_sports_channels"

fun FirestoreRepository.observeLiveSportsChannels(): Flow<LiveSportsChannelsConfig> {
    val path = "app_settings/$DOC_LIVE_SPORTS_CHANNELS"
    return db.collection("app_settings").document(DOC_LIVE_SPORTS_CHANNELS)
        .snapshots()
        .map { snap ->
            val notice = snap.getString("noticeText").orEmpty()
                .ifBlank { LiveSportsChannelsConfig().noticeText }
            val rawChannels = snap.get("channels") as? List<*>
            val parsed = rawChannels.orEmpty().mapNotNull { entry ->
                val map = entry as? Map<*, *> ?: return@mapNotNull null
                val title = (map["title"] as? String)?.trim().orEmpty()
                val hlsUrl = AppSecurityGuard.sanitizeHttpsUrl((map["hlsStreamUrl"] as? String).orEmpty()).orEmpty()
                val portalUrl = AppSecurityGuard.sanitizeHttpsUrl((map["officialPortalUrl"] as? String).orEmpty()).orEmpty()
                if (title.isBlank() || (hlsUrl.isBlank() && portalUrl.isBlank())) return@mapNotNull null
                LiveBroadcastChannel(
                    id = (map["id"] as? String)?.ifBlank { title.lowercase().replace(" ", "_") } ?: title,
                    title = title,
                    subtitle = (map["subtitle"] as? String).orEmpty(),
                    sportType = (map["sportType"] as? String)?.ifBlank { "Live Sports" } ?: "Live Sports",
                    hlsStreamUrl = hlsUrl,
                    officialPortalUrl = portalUrl,
                    badge = (map["badge"] as? String)?.ifBlank { "LIVE" } ?: "LIVE",
                    active = (map["active"] as? Boolean) ?: true,
                    sourceKind = if (hlsUrl.isNotBlank()) "hls" else "official"
                )
            }
            LiveSportsChannelsConfig(
                noticeText = notice,
                channels = parsed.filter { it.active }
            )
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            handleFirestoreError(firestoreError ?: (error as? Exception ?: Exception(error)), OperationType.GET, path)
            emit(LiveSportsChannelsConfig())
        }
}

suspend fun FirestoreRepository.saveLiveSportsChannels(config: LiveSportsChannelsConfig): Result<Unit> {
    val path = "app_settings/$DOC_LIVE_SPORTS_CHANNELS"
    return try {
        val cleanChannels = config.channels.take(30).mapNotNull { ch ->
            val cleanTitle = ch.title.trim().take(80)
            val safeHls = AppSecurityGuard.sanitizeHttpsUrl(ch.hlsStreamUrl).orEmpty()
            val safePortal = AppSecurityGuard.sanitizeHttpsUrl(ch.officialPortalUrl).orEmpty()
            if (cleanTitle.isBlank() || (safeHls.isBlank() && safePortal.isBlank())) return@mapNotNull null
            mapOf(
                "id" to ch.id.ifBlank { "ch_${cleanTitle.hashCode()}" },
                "title" to cleanTitle,
                "subtitle" to ch.subtitle.trim().take(180),
                "sportType" to ch.sportType.trim().take(40).ifBlank { "Live Sports" },
                "hlsStreamUrl" to safeHls,
                "officialPortalUrl" to safePortal,
                "badge" to ch.badge.trim().take(24).ifBlank { "LIVE" },
                "active" to ch.active,
                "sourceKind" to if (safeHls.isNotBlank()) "hls" else "official"
            )
        }
        val payload = mapOf(
            "noticeText" to config.noticeText.trim().take(300),
            "channels" to cleanChannels,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("app_settings").document(DOC_LIVE_SPORTS_CHANNELS)
            .set(payload, SetOptions.merge())
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, path)
        Result.failure(e)
    }
}
