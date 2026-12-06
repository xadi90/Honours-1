package com.example.core

import java.io.File
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.URI
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Centralized client-side defense-in-depth safeguards:
 * - Strict HTTPS URL & SSRF host validation before opening external links or downloading files
 * - Canonical file path confinement preventing directory traversal
 * - Control-character input sanitization
 * - Salted PBKDF2-HMAC-SHA256 verification with constant-time comparison
 * - Sliding-window action rate limiting against spam/flood bursts
 */
object AppSecurityGuard {

    private const val PBKDF2_PREFIX = "pbkdf2_v2"
    private const val PBKDF2_ITERATIONS = 100_000
    private const val PBKDF2_KEY_BITS = 256
    private val secureRandom = SecureRandom()

    private val CONTROL_CHARS_REGEX = Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u007F]")
    private val IPV4_REGEX = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$")

    fun sanitizeText(raw: String, maxLen: Int): String {
        if (raw.isEmpty()) return ""
        return CONTROL_CHARS_REGEX.replace(raw, "").trim().take(maxLen)
    }

    fun sanitizeHttpsUrl(rawUrl: String): String? {
        val candidate = rawUrl.trim()
        if (candidate.isEmpty() || candidate.length > 1000) return null
        if (CONTROL_CHARS_REGEX.containsMatchIn(candidate)) return null

        val parsed = runCatching { URI(candidate) }.getOrNull() ?: return null
        val scheme = parsed.scheme?.lowercase() ?: return null
        if (scheme != "https") return null
        if (!parsed.userInfo.isNullOrEmpty()) return null

        val host = parsed.host?.trim()?.lowercase()?.trimEnd('.') ?: return null
        if (host.isEmpty() || isDisallowedHost(host)) return null

        return parsed.toASCIIString()
    }

    fun sanitizeActionUri(rawTarget: String): String? {
        val target = rawTarget.trim()
        if (target.isEmpty() || target.length > 500) return null
        if (CONTROL_CHARS_REGEX.containsMatchIn(target)) return null

        val lower = target.lowercase()
        return when {
            lower.startsWith("javascript:") ||
                lower.startsWith("data:") ||
                lower.startsWith("file:") ||
                lower.startsWith("content:") ||
                lower.startsWith("intent:") ||
                lower.startsWith("http://") -> null

            lower.startsWith("https://") -> sanitizeHttpsUrl(target)

            lower.startsWith("mailto:") -> {
                val addr = target.substringAfter("mailto:", "").trim()
                if (addr.length in 5..160 && addr.contains("@") && !addr.contains(" ")) {
                    "mailto:$addr"
                } else null
            }

            lower.startsWith("tel:") -> {
                val phone = target.substringAfter("tel:", "").replace(" ", "").trim()
                if (phone.length in 3..24 &&
                    phone.any { it.isDigit() } &&
                    phone.all { it.isDigit() || it == '+' || it == '-' }
                ) {
                    "tel:$phone"
                } else null
            }

            target.contains("@") && !target.contains("/") -> {
                if (target.length in 5..160 && !target.contains(" ")) "mailto:$target" else null
            }

            target.all { it.isDigit() || it == '+' || it == '-' || it == ' ' } -> {
                val phone = target.replace(" ", "")
                if (phone.length in 3..24 && phone.any { it.isDigit() }) "tel:$phone" else null
            }

            else -> sanitizeHttpsUrl("https://$target")
        }
    }

    private fun isDisallowedHost(host: String): Boolean {
        val unbracketed = host.removePrefix("[").removeSuffix("]")
        if (unbracketed == "localhost" ||
            unbracketed.endsWith(".localhost") ||
            unbracketed.endsWith(".local") ||
            unbracketed.endsWith(".internal") ||
            unbracketed.endsWith(".arpa")
        ) {
            return true
        }

        val ipv4Match = IPV4_REGEX.matchEntire(unbracketed)
        if (ipv4Match != null) {
            val octets = ipv4Match.groupValues.drop(1).map { it.toIntOrNull() ?: return true }
            if (octets.any { it !in 0..255 }) return true
            val (a, b) = octets[0] to octets[1]
            return when {
                a == 0 -> true // 0.0.0.0/8
                a == 10 -> true // 10.0.0.0/8 private
                a == 127 -> true // 127.0.0.0/8 loopback
                a == 169 && b == 254 -> true // link-local / cloud metadata 169.254.169.254
                a == 172 && b in 16..31 -> true // 172.16.0.0/12 private
                a == 192 && b == 168 -> true // 192.168.0.0/16 private
                a == 100 && b in 64..127 -> true // CGNAT
                a >= 224 -> true // multicast & reserved
                else -> false
            }
        }

        // Reject raw IPv6 literals targeting local/loopback/unique-local addresses
        if (":" in unbracketed) {
            val addr = runCatching { InetAddress.getByName(unbracketed) }.getOrNull() ?: return true
            if (addr.isAnyLocalAddress ||
                addr.isLoopbackAddress ||
                addr.isLinkLocalAddress ||
                addr.isSiteLocalAddress ||
                addr.isMulticastAddress
            ) {
                return true
            }
            if (addr is Inet6Address) {
                val firstByte = addr.address.firstOrNull()?.toInt()?.and(0xFF) ?: return true
                if ((firstByte and 0xFE) == 0xFC) return true // fc00::/7 unique local
            }
            if (addr is Inet4Address) {
                if (addr.isSiteLocalAddress || addr.isLoopbackAddress || addr.isLinkLocalAddress) return true
            }
        }

        return false
    }

    fun resolveConfinedFile(baseDir: File, rawFileName: String, fallbackName: String): File {
        val cleaned = rawFileName
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace("..", "")
            .replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
            .trim('_')
            .take(120)
            .ifBlank { fallbackName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_").ifBlank { "file.pdf" } }

        val canonicalBase = baseDir.canonicalFile
        val target = File(canonicalBase, cleaned).canonicalFile
        val basePrefix = canonicalBase.path.let { if (it.endsWith(File.separator)) it else it + File.separator }
        require(target.path.startsWith(basePrefix)) {
            "Invalid file path outside confined storage directory."
        }
        return target
    }

    fun hashAdminPinPbkdf2(pin: String): String {
        val cleanPin = pin.trim()
        require(cleanPin.length >= 4) { "PIN must be at least 4 characters." }
        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)
        val derived = pbkdf2(cleanPin, salt, PBKDF2_ITERATIONS)
        return "$PBKDF2_PREFIX$${salt.toHex()}$$PBKDF2_ITERATIONS$${derived.toHex()}"
    }

    fun verifyAdminPinHash(enteredPin: String, storedHash: String): Boolean {
        val cleanPin = enteredPin.trim()
        val stored = storedHash.trim()
        if (cleanPin.isEmpty() || stored.isEmpty()) return false

        if (stored.startsWith("$PBKDF2_PREFIX$")) {
            val parts = stored.split("$")
            if (parts.size != 4) return false
            val salt = hexToBytes(parts[1]) ?: return false
            val iterations = parts[2].toIntOrNull()?.coerceIn(10_000, 300_000) ?: return false
            val expectedHash = hexToBytes(parts[3]) ?: return false
            val actualHash = pbkdf2(cleanPin, salt, iterations)
            return MessageDigest.isEqual(actualHash, expectedHash)
        }

        // Legacy unsalted SHA-256 verification using constant-time byte comparison
        val legacyDigest = MessageDigest.getInstance("SHA-256")
            .digest(cleanPin.toByteArray(Charsets.UTF_8))
            .toHex()
        return MessageDigest.isEqual(
            legacyDigest.toByteArray(Charsets.UTF_8),
            stored.lowercase().toByteArray(Charsets.UTF_8)
        )
    }

    private fun pbkdf2(pin: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, PBKDF2_KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0 || hex.isEmpty()) return null
        return runCatching {
            ByteArray(hex.length / 2) { i ->
                hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }
}

/**
 * Sliding-window client anti-spam limiter to throttle rapid automated floods
 * (e.g., repeated posting, echoing, commenting, or friend requests).
 */
class ClientRateLimiter(
    private val timeProviderMs: () -> Long = { System.currentTimeMillis() }
) {
    private val history = ConcurrentHashMap<String, ArrayDeque<Long>>()

    data class RateDecision(
        val allowed: Boolean,
        val retryAfterSeconds: Int = 0
    )

    fun tryAcquire(
        actionKey: String,
        minCooldownMs: Long = 1500L,
        maxPerWindow: Int = 8,
        windowMs: Long = 60_000L
    ): RateDecision {
        val now = timeProviderMs()
        val queue = history.getOrPut(actionKey) { ArrayDeque() }
        synchronized(queue) {
            while (queue.isNotEmpty() && now - queue.first() >= windowMs) {
                queue.removeFirst()
            }
            val lastTs = queue.lastOrNull()
            if (lastTs != null && now - lastTs < minCooldownMs) {
                val waitSec = (((minCooldownMs - (now - lastTs)) + 999L) / 1000L).toInt().coerceAtLeast(1)
                return RateDecision(allowed = false, retryAfterSeconds = waitSec)
            }
            if (queue.size >= maxPerWindow) {
                val oldest = queue.first()
                val waitSec = (((windowMs - (now - oldest)) + 999L) / 1000L).toInt().coerceAtLeast(1)
                return RateDecision(allowed = false, retryAfterSeconds = waitSec)
            }
            queue.addLast(now)
            return RateDecision(allowed = true, retryAfterSeconds = 0)
        }
    }
}
