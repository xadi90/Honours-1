package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppBrandingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlin.math.roundToInt

object AppBrandingCache {
    private const val PREF_NAME = "app_branding_cache"
    private const val KEY_APP_NAME = "app_name"
    private const val KEY_APP_TAGLINE = "app_tagline"
    private const val KEY_APP_LOGO_URL = "app_logo_url"

    private val _cachedBranding = MutableStateFlow(AppBrandingConfig())
    val cachedBranding: StateFlow<AppBrandingConfig> = _cachedBranding.asStateFlow()

    @Volatile
    private var initialized = false

    fun load(context: Context): AppBrandingConfig {
        if (!initialized) {
            val prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val loaded = AppBrandingConfig(
                appName = prefs.getString(KEY_APP_NAME, null)?.takeIf { it.isNotBlank() && it != "Honours Solution" } ?: "Solución",
                appTagline = prefs.getString(KEY_APP_TAGLINE, null)?.takeIf {
                    it.isNotBlank() &&
                        it != "National University, Bangladesh" &&
                        it != "Learn • Solve • Excel"
                } ?: "One App. Unlimited Intelligence.",
                appLogoUrl = prefs.getString(KEY_APP_LOGO_URL, "") ?: ""
            )
            _cachedBranding.value = loaded
            initialized = true
        }
        return _cachedBranding.value
    }

    fun save(context: Context, config: AppBrandingConfig) {
        val sanitized = AppBrandingConfig(
            appName = config.appName.trim().ifBlank { "Solución" },
            appTagline = config.appTagline.trim().ifBlank { "One App. Unlimited Intelligence." },
            appLogoUrl = config.appLogoUrl.trim()
        )
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_APP_NAME, sanitized.appName)
            .putString(KEY_APP_TAGLINE, sanitized.appTagline)
            .putString(KEY_APP_LOGO_URL, sanitized.appLogoUrl)
            .apply()
        _cachedBranding.value = sanitized
        initialized = true
    }
}

@Composable
fun AppBrandLogoImage(
    branding: AppBrandingConfig,
    contentDescription: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    val clippedModifier = modifier.clip(RoundedCornerShape(cornerRadius))
    if (branding.appLogoUrl.isNotBlank()) {
        CollegeImage(
            imageSource = branding.appLogoUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = clippedModifier
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.ic_solucion_logo),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = clippedModifier
        )
    }
}

suspend fun requestPinCustomBrandingShortcut(
    context: Context,
    branding: AppBrandingConfig
): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            error("আপনার ফোনের লঞ্চারটি কাস্টম হোম স্ক্রিন শর্টকাট সমর্থন করছে না।")
        }
        val safeName = branding.appName.trim().ifBlank { "Solución" }.take(28)
        val bitmap = decodeBrandingBitmapForShortcut(context, branding.appLogoUrl)
        val icon = if (bitmap != null) {
            IconCompat.createWithBitmap(bitmap)
        } else {
            IconCompat.createWithResource(context, R.mipmap.ic_launcher)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val shortcutId = "custom_brand_${safeName.lowercase().replace(Regex("[^a-z0-9]"), "_")}_${System.currentTimeMillis() % 10000}"
        val shortcutInfo = ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(safeName)
            .setLongLabel(safeName)
            .setIcon(icon)
            .setIntent(launchIntent)
            .build()

        val requested = ShortcutManagerCompat.requestPinShortcut(context, shortcutInfo, null)
        if (!requested) {
            error("শর্টকাট যোগ করার অনুরোধ পাঠানো যায়নি।")
        }
        "হোম স্ক্রিনে '$safeName' নাম ও লোগোসহ শর্টকাট যোগ করার পপ-আপ পাঠানো হয়েছে! Add/যোগ করুন চাপুন।"
    }
}

private fun decodeBrandingBitmapForShortcut(context: Context, logoUrl: String): Bitmap? {
    val trimmed = logoUrl.trim()
    val rawBitmap = when {
        trimmed.startsWith("data:image/", ignoreCase = true) -> runCatching {
            val commaIndex = trimmed.indexOf(',')
            if (commaIndex <= 0) null
            else {
                val bytes = Base64.decode(trimmed.substring(commaIndex + 1), Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        }.getOrNull()

        trimmed.startsWith("https://", ignoreCase = true) -> runCatching {
            val safe = AppSecurityGuard.sanitizeHttpsUrl(trimmed) ?: return@runCatching null
            val conn = (URL(safe).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            conn.inputStream.use { BitmapFactory.decodeStream(it) }
        }.getOrNull()

        else -> runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_solucion_logo)
        }.getOrNull()
    } ?: return null

    val maxSide = max(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
    if (maxSide <= 192 && rawBitmap.width == rawBitmap.height) return rawBitmap
    val targetSize = 192
    val scale = targetSize.toFloat() / maxSide.toFloat()
    val scaledW = (rawBitmap.width * scale).roundToInt().coerceAtLeast(1)
    val scaledH = (rawBitmap.height * scale).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(rawBitmap, scaledW, scaledH, true)
}
