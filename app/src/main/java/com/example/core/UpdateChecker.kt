package com.example.core

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AppUpdateInfo(
    val currentVersionCode: Int,
    val currentVersionName: String,
    val latestVersionCode: Int,
    val latestVersionName: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val updateAvailable: Boolean,
    val sourceLabel: String,
    val forceUpdate: Boolean = false,
    val minSupportedVersionCode: Int = 1,
    val websiteApkUrl: String = "",
    val playStoreUrl: String = "",
    val sha256Checksum: String = ""
)

data class ApkLinkVerification(
    val isValid: Boolean,
    val statusCode: Int,
    val contentLengthBytes: Long,
    val diagnosticMessage: String
)

object UpdateChecker {
    private const val GITHUB_RELEASES_API =
        "https://api.github.com/repos/xadi90/Honours-1/releases/latest"
    const val DEFAULT_RELEASE_APK_URL =
        "https://github.com/xadi90/Honours-1/releases/latest/download/Solucion.apk"
    const val OFFICIAL_WEBSITE_URL = "https://honourssolution.com"

    private val client by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    suspend fun checkForUpdates(
        remoteVersionCode: Int? = null,
        remoteVersionName: String? = null,
        remoteNotes: String? = null,
        remoteDownloadUrl: String? = null,
        remoteForceUpdate: Boolean = false,
        remoteUpdateEnabled: Boolean = true,
        remoteMinSupportedVersionCode: Int? = null,
        remoteWebsiteApkUrl: String? = null,
        remotePlayStoreUrl: String? = null,
        remoteSha256Checksum: String? = null
    ): AppUpdateInfo = withContext(Dispatchers.IO) {
        val currentCode = BuildConfig.VERSION_CODE
        val currentName = BuildConfig.VERSION_NAME
        val safeMinSupported = (remoteMinSupportedVersionCode ?: 1).coerceAtLeast(1)
        val cleanWebsiteApkUrl = remoteWebsiteApkUrl
            ?.takeIf { it.isNotBlank() }
            ?.let { AppSecurityGuard.sanitizeHttpsUrl(it) }
            .orEmpty()
        val cleanPlayStoreUrl = remotePlayStoreUrl
            ?.takeIf { it.isNotBlank() }
            ?.let { AppSecurityGuard.sanitizeHttpsUrl(it) }
            .orEmpty()
        val cleanChecksum = remoteSha256Checksum?.trim()?.take(128).orEmpty()

        if (!remoteUpdateEnabled) {
            return@withContext AppUpdateInfo(
                currentVersionCode = currentCode,
                currentVersionName = currentName,
                latestVersionCode = remoteVersionCode ?: currentCode,
                latestVersionName = remoteVersionName?.takeIf { it.isNotBlank() } ?: currentName,
                releaseNotes = "অ্যাডমিন প্যানেল থেকে অ্যাপ আপডেট ফিচার সাময়িকভাবে বন্ধ রাখা হয়েছে।",
                downloadUrl = remoteDownloadUrl?.let { AppSecurityGuard.sanitizeHttpsUrl(it) }
                    ?: cleanWebsiteApkUrl.ifBlank { OFFICIAL_WEBSITE_URL },
                updateAvailable = false,
                sourceLabel = "Admin Controlled (Disabled)",
                forceUpdate = false,
                minSupportedVersionCode = safeMinSupported,
                websiteApkUrl = cleanWebsiteApkUrl,
                playStoreUrl = cleanPlayStoreUrl,
                sha256Checksum = cleanChecksum
            )
        }

        // 1. Prefer Firestore-managed version_info when populated by Admin (instant push)
        if (remoteVersionCode != null && remoteVersionCode > 0 && !remoteVersionName.isNullOrBlank()) {
            val url = remoteDownloadUrl?.let { AppSecurityGuard.sanitizeHttpsUrl(it) }
                ?: cleanWebsiteApkUrl.ifBlank { DEFAULT_RELEASE_APK_URL }
            val belowMinSupported = safeMinSupported > 1 && currentCode < safeMinSupported
            val isNewer = belowMinSupported ||
                remoteVersionCode > currentCode ||
                compareSemanticVersions(remoteVersionName, currentName) > 0
            return@withContext AppUpdateInfo(
                currentVersionCode = currentCode,
                currentVersionName = currentName,
                latestVersionCode = remoteVersionCode,
                latestVersionName = remoteVersionName,
                releaseNotes = remoteNotes.orEmpty(),
                downloadUrl = url,
                updateAvailable = isNewer,
                sourceLabel = "Official Solución Server",
                forceUpdate = (remoteForceUpdate || belowMinSupported) && isNewer,
                minSupportedVersionCode = safeMinSupported,
                websiteApkUrl = cleanWebsiteApkUrl,
                playStoreUrl = cleanPlayStoreUrl,
                sha256Checksum = cleanChecksum
            )
        }

        // 2. Fallback to GitHub Releases API check (prefers direct .apk binary asset URL)
        try {
            val request = Request.Builder()
                .url(GITHUB_RELEASES_API)
                .header("Accept", "application/vnd.github+json")
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val tagName = json.optString("tag_name", "v$currentName").removePrefix("v")
                    val htmlUrl = json.optString("html_url", OFFICIAL_WEBSITE_URL)
                    val assets = json.optJSONArray("assets")
                    var directApkUrl = ""
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val asset = assets.optJSONObject(i) ?: continue
                            val assetUrl = asset.optString("browser_download_url", "")
                            if (assetUrl.endsWith(".apk", ignoreCase = true)) {
                                directApkUrl = assetUrl
                                break
                            }
                        }
                    }
                    val notes = json.optString("body", "Latest stable build from GitHub Releases.")
                    val belowMinSupported = safeMinSupported > 1 && currentCode < safeMinSupported
                    val isNewer = belowMinSupported || compareSemanticVersions(tagName, currentName) > 0
                    return@withContext AppUpdateInfo(
                        currentVersionCode = currentCode,
                        currentVersionName = currentName,
                        latestVersionCode = if (isNewer) currentCode + 1 else currentCode,
                        latestVersionName = tagName,
                        releaseNotes = notes,
                        downloadUrl = directApkUrl.ifBlank { cleanWebsiteApkUrl.ifBlank { htmlUrl } },
                        updateAvailable = isNewer,
                        sourceLabel = "GitHub Releases",
                        forceUpdate = (remoteForceUpdate || belowMinSupported) && isNewer,
                        minSupportedVersionCode = safeMinSupported,
                        websiteApkUrl = cleanWebsiteApkUrl.ifBlank { OFFICIAL_WEBSITE_URL },
                        playStoreUrl = cleanPlayStoreUrl,
                        sha256Checksum = cleanChecksum
                    )
                }
            }
        } catch (_: Exception) {
        }

        AppUpdateInfo(
            currentVersionCode = currentCode,
            currentVersionName = currentName,
            latestVersionCode = currentCode,
            latestVersionName = currentName,
            releaseNotes = "You are running the latest installed version.",
            downloadUrl = cleanWebsiteApkUrl.ifBlank { OFFICIAL_WEBSITE_URL },
            updateAvailable = false,
            sourceLabel = "Installed Build",
            forceUpdate = false,
            minSupportedVersionCode = safeMinSupported,
            websiteApkUrl = cleanWebsiteApkUrl.ifBlank { OFFICIAL_WEBSITE_URL },
            playStoreUrl = cleanPlayStoreUrl,
            sha256Checksum = cleanChecksum
        )
    }

    suspend fun verifyApkDownloadUrl(url: String): ApkLinkVerification = withContext(Dispatchers.IO) {
        val cleanUrl = AppSecurityGuard.sanitizeHttpsUrl(url)
        if (cleanUrl == null) {
            return@withContext ApkLinkVerification(
                isValid = false,
                statusCode = 0,
                contentLengthBytes = 0L,
                diagnosticMessage = "ডাউনলোড লিংকটি অবশ্যই নিরাপদ https:// পাবলিক ডোমেইন হতে হবে।"
            )
        }
        return@withContext try {
            val req = Request.Builder()
                .url(cleanUrl)
                .header("Range", "bytes=0-63")
                .build()
            client.newCall(req).execute().use { resp ->
                val code = resp.code
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                val contentRange = resp.header("Content-Range").orEmpty()
                val reportedSize = contentRange.substringAfterLast("/", "")
                    .toLongOrNull()
                    ?: resp.header("Content-Length")?.toLongOrNull()
                    ?: 0L
                val headBytes = resp.body?.bytes() ?: ByteArray(0)
                val hasZipMagic = headBytes.size >= 2 &&
                    headBytes[0] == 0x50.toByte() &&
                    headBytes[1] == 0x4B.toByte()
                val looksHtml = "text/html" in contentType ||
                    String(headBytes.take(32).toByteArray()).lowercase().let {
                        "<html" in it || "<!doctype" in it
                    }

                when {
                    code !in 200..299 -> ApkLinkVerification(
                        isValid = false,
                        statusCode = code,
                        contentLengthBytes = reportedSize,
                        diagnosticMessage = "HTTP $code: লিংক পাওয়া যায়নি। GitHub repo টি Public আছে কিনা ও Latest Release-এ .apk ফাইল আছে কিনা দেখুন।"
                    )
                    looksHtml || !hasZipMagic -> ApkLinkVerification(
                        isValid = false,
                        statusCode = code,
                        contentLengthBytes = reportedSize,
                        diagnosticMessage = "লিংকটি সরাসরি APK ফাইল নয় (ওয়েবপেইজ/HTML রিটার্ন করছে)। এই কারণেই ফোনে packageInfo is null আসে!"
                    )
                    else -> {
                        val sizeMb = if (reportedSize > 0L) {
                            String.format("%.1f MB", reportedSize / (1024.0 * 1024.0))
                        } else {
                            "Verified APK"
                        }
                        ApkLinkVerification(
                            isValid = true,
                            statusCode = code,
                            contentLengthBytes = reportedSize,
                            diagnosticMessage = "APK লিংক সম্পূর্ণ সঠিক ($sizeMb • Valid ZIP/APK)!"
                        )
                    }
                }
            }
        } catch (e: Exception) {
            ApkLinkVerification(
                isValid = false,
                statusCode = 0,
                contentLengthBytes = 0L,
                diagnosticMessage = "নেটওয়ার্ক ত্রুটি: ${e.localizedMessage ?: "লিংক যাচাই করা যায়নি"}"
            )
        }
    }

    internal fun buildVersionedApkFileName(versionName: String): String {
        val cleanVersion = versionName.trim()
            .removePrefix("v")
            .removePrefix("V")
            .replace("..", "")
            .replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
            .trim('.', '_', '-')
            .ifBlank { "latest" }
        return "Solucion-v$cleanVersion.apk"
    }

    /**
     * Downloads the APK via Android's built-in DownloadManager (API 29+) using a clean
     * versioned filename into Downloads/, avoiding Chrome FileProvider handoff bugs
     * on Xiaomi/MIUI ("There was a problem parsing the package (33) / packageInfo is null").
     * Falls back cleanly to Chrome external download on API < 29 or if DownloadManager is unavailable.
     */
    fun enqueueApkViaSystemDownloadManager(
        context: Context,
        url: String,
        versionName: String
    ): Boolean {
        val cleanUrl = AppSecurityGuard.sanitizeHttpsUrl(url) ?: DEFAULT_RELEASE_APK_URL
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return openApkDownloadExternally(context, cleanUrl)
        }
        val fileName = buildVersionedApkFileName(versionName)
        return runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                ?: return openApkDownloadExternally(context, cleanUrl)

            val request = DownloadManager.Request(Uri.parse(cleanUrl)).apply {
                setTitle("Solución ($fileName)")
                setDescription("নতুন অ্যাপ আপডেট ডাউনলোড হচ্ছে...")
                setMimeType("application/vnd.android.package-archive")
                addRequestHeader("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            dm.enqueue(request)
            Toast.makeText(
                context,
                "ডাউনলোড শুরু হয়েছে ($fileName)। শেষ হলে Downloads বা File Manager থেকে ইনস্টল করুন।",
                Toast.LENGTH_LONG
            ).show()
            runCatching {
                val downloadsIntent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(downloadsIntent)
            }
            true
        }.getOrElse {
            openApkDownloadExternally(context, cleanUrl)
        }
    }

    fun openApkDownloadExternally(context: Context, url: String): Boolean {
        val cleanUrl = AppSecurityGuard.sanitizeHttpsUrl(url) ?: DEFAULT_RELEASE_APK_URL
        val baseIntent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        // Prefer Chrome directly on Xiaomi/MIUI so it never opens inside Messenger/Telegram WebView
        val chromeIntent = Intent(baseIntent).apply {
            setPackage("com.android.chrome")
        }
        return runCatching {
            context.startActivity(chromeIntent)
            true
        }.getOrElse {
            runCatching {
                context.startActivity(baseIntent)
                true
            }.getOrDefault(false)
        }
    }

    internal fun compareSemanticVersions(remote: String, local: String): Int {
        val rParts = remote.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val lParts = local.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }
}
