package com.example.data.repository

import com.example.core.AppSecurityGuard
import com.example.data.model.AgeCalculationResult
import com.example.data.model.CurrencyRatesData
import com.example.data.model.CvDraftInput
import com.example.data.model.DistrictLocation
import com.example.data.model.JobCategoryFilter
import com.example.data.model.JobCircularItem
import com.example.data.model.NewsArticleItem
import com.example.data.model.NewsCategoryFilter
import com.example.data.model.OnThisDayEventItem
import com.example.data.model.PrayerTimingsData
import com.example.data.model.WeatherForecastData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class RssRawEntry(
    val title: String,
    val link: String,
    val summary: String,
    val imageUrl: String,
    val categoryRaw: String,
    val pubDateRaw: String,
    val publishedEpochMs: Long
)

class SuperAppRepository(
    private val httpClient: OkHttpClient = defaultClient()
) {

    companion object {
        private const val BROWSER_UA =
            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
        private const val WIKIMEDIA_UA =
            "HonoursSolutionAndroid/1.0 (https://github.com/honourssolution; support@honourssolution.app)"

        private const val PA_CHAKRI_URL = "https://www.prothomalo.com/api/v1/collections/chakri-all?limit=35"
        private const val BBC_BANGLA_RSS = "https://feeds.bbci.co.uk/bengali/rss.xml"
        private const val JAGONEWS_RSS = "https://www.jagonews24.com/rss/rss.xml"
        private const val RISINGBD_RSS = "https://www.risingbd.com/rss/rss.xml"
        private const val DAILY_STAR_RSS = "https://www.thedailystar.net/rss.xml"

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()

        internal fun userAgentForUrl(url: String): String {
            val lower = url.lowercase(Locale.US)
            return if (lower.contains("wikipedia.org") || lower.contains("wikimedia.org")) {
                WIKIMEDIA_UA
            } else {
                BROWSER_UA
            }
        }

        fun stripHtmlAndDecode(raw: String): String {
            if (raw.isBlank()) return ""
            return raw
                .replace(Regex("<[^>]*>"), " ")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&nbsp;", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun classifyJobCategory(title: String, hintText: String = ""): JobCategoryFilter {
            val combined = "$title $hintText".lowercase(Locale.getDefault())
            return when {
                combined.contains("বিসিএস") || combined.contains("bcs") ||
                    combined.contains("মন্ত্রণালয়") || combined.contains("অধিদপ্তর") ||
                    combined.contains("সরকারি") || combined.contains("psc") ||
                    combined.contains("সেনা") || combined.contains("পুলিশ") ||
                    combined.contains("নৌবাহিনী") || combined.contains("রেলওয়ে") ||
                    combined.contains("টেলিটক") || combined.contains("জেলা প্রশাসক") ||
                    combined.contains("কমিশন") || combined.contains("প্রধানমন্ত্রী") -> JobCategoryFilter.GOVT

                combined.contains("ব্যাংক") || combined.contains("bank") ||
                    combined.contains("ব্র্যাক") || combined.contains("brac") ||
                    combined.contains("সাজেদা") || combined.contains("এনজিও") ||
                    combined.contains("ngo") || combined.contains("ফাউন্ডেশন") ||
                    combined.contains("বীমা") -> JobCategoryFilter.BANK

                combined.contains("শিক্ষক") || combined.contains("বিশ্ববিদ্যালয়") ||
                    combined.contains("বিশ্ববিদ্যালয়ে") || combined.contains("কলেজ") ||
                    combined.contains("স্কুল") || combined.contains("ntrca") ||
                    combined.contains("প্রাথমিক") || combined.contains("university") ||
                    combined.contains("প্রভাষক") || combined.contains("জাতীয় বিশ্ববিদ্যালয়") -> JobCategoryFilter.TEACHING

                else -> JobCategoryFilter.PRIVATE
            }
        }

        fun classifyNewsCategory(title: String, url: String, rawCategory: String = ""): NewsCategoryFilter {
            val combined = "$title $url $rawCategory".lowercase(Locale.getDefault())
            return when {
                combined.contains("/education") || combined.contains("/campus") ||
                    combined.contains("জাতীয় বিশ্ববিদ্যালয়") || combined.contains("পরীক্ষা") ||
                    combined.contains("বিশ্ববিদ্যালয়") || combined.contains("ভর্তি") ||
                    combined.contains("শিক্ষা") || combined.contains("স্কুল") ||
                    combined.contains("কলেজ") || combined.contains("বৃত্তি") -> NewsCategoryFilter.EDUCATION

                combined.contains("/science") || combined.contains("/tech") ||
                    combined.contains("technology") || combined.contains("প্রযুক্তি") ||
                    combined.contains("এআই") || combined.contains("ai") ||
                    combined.contains("স্যামসাং") || combined.contains("গুগল") ||
                    combined.contains("বিজ্ঞান") -> NewsCategoryFilter.TECH

                combined.contains("/international") || combined.contains("/world") ||
                    combined.contains("আন্তর্জাতিক") || combined.contains("জাতিসংঘ") ||
                    combined.contains("যুক্তরাষ্ট্র") || combined.contains("চীন") ||
                    combined.contains("ভারত") || combined.contains("পাকিস্তান") ||
                    combined.contains("হংকং") || combined.contains("মধ্যপ্রাচ্য") -> NewsCategoryFilter.WORLD

                else -> NewsCategoryFilter.BANGLADESH
            }
        }

        fun parseProthomAloChakriJson(jsonText: String): List<JobCircularItem> {
            val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return emptyList()
            val items = root.optJSONArray("items") ?: return emptyList()
            val results = mutableListOf<JobCircularItem>()
            for (i in 0 until items.length()) {
                val itemObj = items.optJSONObject(i) ?: continue
                val story = itemObj.optJSONObject("story") ?: continue
                val headline = stripHtmlAndDecode(story.optString("headline"))
                val rawUrl = story.optString("url")
                val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(rawUrl) ?: continue
                if (headline.isBlank()) continue

                val s3Key = story.optString("hero-image-s3-key").trim().trimStart('/')
                val imgUrl = if (s3Key.isNotBlank()) {
                    AppSecurityGuard.sanitizeHttpsUrl("https://media.prothomalo.com/$s3Key").orEmpty()
                } else {
                    ""
                }

                val pubMs = story.optLong("published-at", story.optLong("updated-at", 0L))
                val keywordsArr = story.optJSONObject("seo")?.optJSONArray("meta-keywords")
                val tagSb = StringBuilder()
                if (keywordsArr != null) {
                    for (k in 0 until keywordsArr.length()) {
                        tagSb.append(' ').append(keywordsArr.optString(k))
                    }
                }
                val subheadline = stripHtmlAndDecode(story.optString("subheadline"))
                    .takeIf { it.isNotBlank() && it != "null" }
                    ?: "বিস্তারিত নিয়োগ বিজ্ঞপ্তি ও আবেদনের নিয়মাবলী পড়তে ট্যাপ করুন।"

                results.add(
                    JobCircularItem(
                        id = "pa_${story.optString("id", safeUrl.hashCode().toString())}",
                        title = headline,
                        sourceName = "প্রথম আলো চাকরি",
                        category = classifyJobCategory(headline, tagSb.toString()),
                        url = safeUrl,
                        summary = subheadline,
                        imageUrl = imgUrl,
                        publishedLabel = formatEpochLabel(pubMs),
                        publishedEpochMs = pubMs
                    )
                )
            }
            return results
        }

        fun parseRssFeedXml(xmlText: String): List<RssRawEntry> {
            if (xmlText.isBlank()) return emptyList()
            val entries = mutableListOf<RssRawEntry>()
            val factory = XmlPullParserFactory.newInstance().apply {
                isNamespaceAware = false
            }
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xmlText.trim()))

            var eventType = parser.eventType
            var insideItem = false
            var title = ""
            var link = ""
            var description = ""
            var imageUrl = ""
            var categoryRaw = ""
            var pubDateRaw = ""

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val tag = parser.name.lowercase(Locale.US)
                        if (tag == "item" || tag == "entry") {
                            insideItem = true
                            title = ""
                            link = ""
                            description = ""
                            imageUrl = ""
                            categoryRaw = ""
                            pubDateRaw = ""
                        } else if (insideItem) {
                            when (tag) {
                                "title" -> title = stripHtmlAndDecode(readTextSafe(parser))
                                "link" -> {
                                    val href = parser.getAttributeValue(null, "href").orEmpty()
                                    val text = readTextSafe(parser)
                                    val candidate = href.ifBlank { text }.trim()
                                    if (link.isBlank()) link = candidate
                                }
                                "description", "summary", "content:encoded" -> {
                                    val txt = stripHtmlAndDecode(readTextSafe(parser))
                                    if (description.isBlank() || txt.length > description.length) {
                                        description = txt
                                    }
                                }
                                "category" -> {
                                    val c = stripHtmlAndDecode(readTextSafe(parser))
                                    if (c.isNotBlank()) categoryRaw = "$categoryRaw $c".trim()
                                }
                                "pubdate", "published", "updated" -> {
                                    pubDateRaw = readTextSafe(parser).trim()
                                }
                                "media:thumbnail", "media:content", "enclosure" -> {
                                    val attrUrl = parser.getAttributeValue(null, "url").orEmpty().trim()
                                    if (imageUrl.isBlank() && attrUrl.startsWith("https://")) {
                                        imageUrl = attrUrl
                                    }
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        val tag = parser.name.lowercase(Locale.US)
                        if ((tag == "item" || tag == "entry") && insideItem) {
                            insideItem = false
                            val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(link)
                            val safeImg = AppSecurityGuard.sanitizeHttpsUrl(imageUrl).orEmpty()
                            if (safeUrl != null && title.isNotBlank()) {
                                val epoch = parseRfcDateToEpoch(pubDateRaw)
                                entries.add(
                                    RssRawEntry(
                                        title = title,
                                        link = safeUrl,
                                        summary = description.take(260),
                                        imageUrl = safeImg,
                                        categoryRaw = categoryRaw,
                                        pubDateRaw = pubDateRaw,
                                        publishedEpochMs = epoch
                                    )
                                )
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
            return entries
        }

        private fun readTextSafe(parser: XmlPullParser): String {
            val sb = StringBuilder()
            var depth = 1
            while (depth > 0) {
                when (parser.next()) {
                    XmlPullParser.TEXT, XmlPullParser.CDSECT -> sb.append(parser.text.orEmpty())
                    XmlPullParser.START_TAG -> depth++
                    XmlPullParser.END_TAG -> depth--
                    XmlPullParser.END_DOCUMENT -> break
                }
            }
            return sb.toString()
        }

        private fun parseRfcDateToEpoch(raw: String): Long {
            if (raw.isBlank()) return 0L
            val patterns = listOf(
                "EEE, dd MMM yyyy HH:mm:ss XXX",
                "EEE, dd MMM yyyy HH:mm:ss Z",
                "EEE, dd MMM yyyy HH:mm:ss z",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss'Z'"
            )
            for (pattern in patterns) {
                val parsed = runCatching {
                    SimpleDateFormat(pattern, Locale.US).parse(raw)?.time
                }.getOrNull()
                if (parsed != null) return parsed
            }
            return 0L
        }

        internal fun formatEpochLabel(epochMs: Long): String {
            if (epochMs <= 0L) return "সাম্প্রতিক"
            val now = System.currentTimeMillis()
            val diffMin = ((now - epochMs) / 60_000L)
            return when {
                diffMin in 0..59 -> "${diffMin.coerceAtLeast(1)} মিনিট আগে"
                diffMin in 60..(24 * 60 - 1) -> "${diffMin / 60} ঘণ্টা আগে"
                else -> runCatching {
                    SimpleDateFormat("dd MMM yyyy", Locale("bn", "BD")).format(epochMs)
                }.getOrElse {
                    SimpleDateFormat("dd MMM yyyy", Locale.US).format(epochMs)
                }
            }
        }

        /**
         * Pure Gregorian exact age calculation compatible with Android API 24+ and JVM unit tests.
         * Expects YYYY-MM-DD strings.
         */
        fun calculateGovJobAge(birthDateStr: String, cutoffDateStr: String): AgeCalculationResult {
            val birth = parseIsoYmd(birthDateStr)
                ?: return AgeCalculationResult(isValid = false, errorMessage = "জন্ম তারিখ YYYY-MM-DD ফরম্যাটে দিন (যেমন: 2001-05-15)")
            val cutoff = parseIsoYmd(cutoffDateStr)
                ?: return AgeCalculationResult(isValid = false, errorMessage = "হিসাবের তারিখ YYYY-MM-DD ফরম্যাটে দিন (যেমন: 2026-12-05)")

            val (bY, bM, bD) = birth
            val (cY, cM, cD) = cutoff

            if (cY < bY || (cY == bY && cM < bM) || (cY == bY && cM == bM && cD < bD)) {
                return AgeCalculationResult(isValid = false, errorMessage = "হিসাবের তারিখ অবশ্যই জন্ম তারিখের পরে হতে হবে।")
            }

            var years = cY - bY
            var months = cM - bM
            var days = cD - bD

            if (days < 0) {
                months -= 1
                val prevMonth = if (cM == 1) 12 else cM - 1
                val prevMonthYear = if (cM == 1) cY - 1 else cY
                days += daysInMonth(prevMonthYear, prevMonth)
            }
            if (months < 0) {
                years -= 1
                months += 12
            }

            val standardEligible = years < 32 || (years == 32 && months == 0 && days == 0)
            val quotaEligible = years < 32 || (years == 32 && months == 0 && days == 0)
            return AgeCalculationResult(
                isValid = true,
                years = years,
                months = months,
                days = days,
                standardGovtEligible = standardEligible,
                freedomFighterQuotaEligible = quotaEligible
            )
        }

        private fun parseIsoYmd(raw: String): Triple<Int, Int, Int>? {
            val parts = raw.trim().split("-", "/")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (y !in 1940..2100 || m !in 1..12) return null
            if (d !in 1..daysInMonth(y, m)) return null
            return Triple(y, m, d)
        }

        private fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
            else -> 30
        }

        fun formatCvText(input: CvDraftInput): String = buildString {
            val name = input.fullName.ifBlank { "[আপনার পূর্ণ নাম]" }
            appendLine("==========================================")
            appendLine("CURRICULUM VITAE (জীবনবৃত্তান্ত)")
            appendLine("==========================================")
            appendLine("নাম / Name: $name")
            if (input.headline.isNotBlank()) appendLine("পদবি / Title: ${input.headline}")
            if (input.phone.isNotBlank()) appendLine("মোবাইল: ${input.phone}")
            if (input.email.isNotBlank()) appendLine("ইমেইল: ${input.email}")
            if (input.address.isNotBlank()) appendLine("ঠিকানা: ${input.address}")
            appendLine()
            appendLine("CAREER OBJECTIVE (ক্যারিয়ার লক্ষ্য):")
            appendLine(input.objective)
            appendLine()
            appendLine("EDUCATIONAL QUALIFICATION (শিক্ষাগত যোগ্যতা):")
            appendLine("• ডিগ্রি: ${input.degreeTitle} (${input.department})")
            appendLine("• বিশ্ববিদ্যালয়/প্রতিষ্ঠান: ${input.institution}")
            if (input.cgpaOrResult.isNotBlank()) appendLine("• ফলাফল / CGPA: ${input.cgpaOrResult}")
            if (input.passingYear.isNotBlank()) appendLine("• পাসের সন: ${input.passingYear}")
            appendLine()
            if (input.skills.isNotBlank()) {
                appendLine("SKILLS & COMPETENCIES (দক্ষতা):")
                input.skills.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach {
                    appendLine("• $it")
                }
                appendLine()
            }
            appendLine("PERSONAL DETAILS (ব্যক্তিগত তথ্য):")
            if (input.fatherName.isNotBlank()) appendLine("• পিতার নাম: ${input.fatherName}")
            if (input.motherName.isNotBlank()) appendLine("• মাতার নাম: ${input.motherName}")
            if (input.dateOfBirth.isNotBlank()) appendLine("• জন্ম তারিখ: ${input.dateOfBirth}")
            appendLine("• জাতীয়তা: বাংলাদেশি (Bangladeshi)")
            appendLine()
            appendLine("DECLARATION:")
            appendLine("I hereby declare that all information stated above is true and accurate to the best of my knowledge.")
            appendLine()
            appendLine("স্বাক্ষর: $name")
        }

        fun weatherCodeToBangla(code: Int): String = when (code) {
            0 -> "পরিষ্কার আকাশ"
            1, 2 -> "আংশিক মেঘলা"
            3 -> "মেঘলা আকাশ"
            45, 48 -> "হালকা বা ঘন কুয়াশা"
            51, 53, 55 -> "গুঁড়ি গুঁড়ি বৃষ্টি"
            61, 63, 65 -> "বৃষ্টিপাত"
            80, 81, 82 -> "দমকা বৃষ্টি"
            95, 96, 99 -> "বজ্রসহ বৃষ্টি"
            else -> "স্বাভাবিক আবহাওয়া"
        }

        fun todayIsoYmd(): String {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))
            return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    }

    private suspend fun executeGet(url: String): String = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", userAgentForUrl(url))
            .header("Accept", "application/json, application/xml, text/xml, */*")
            .build()
        httpClient.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}")
            }
            body
        }
    }

    suspend fun fetchLiveJobCirculars(): Result<List<JobCircularItem>> = coroutineScope {
        val paDeferred = async {
            runCatching {
                val json = executeGet(PA_CHAKRI_URL)
                parseProthomAloChakriJson(json)
            }.getOrDefault(emptyList())
        }
        val jagoDeferred = async {
            runCatching {
                val xml = executeGet(JAGONEWS_RSS)
                parseRssFeedXml(xml)
                    .filter { isCareerOrJobHeadline(it.title, it.link) }
                    .map { entry ->
                        JobCircularItem(
                            id = "jago_${entry.link.hashCode()}",
                            title = entry.title,
                            sourceName = "জাগোনিউজ চাকরি",
                            category = classifyJobCategory(entry.title, entry.categoryRaw),
                            url = entry.link,
                            summary = entry.summary.ifBlank { "চাকরি ও নিয়োগ সংক্রান্ত আপডেট পড়ুন।" },
                            imageUrl = entry.imageUrl,
                            publishedLabel = formatEpochLabel(entry.publishedEpochMs),
                            publishedEpochMs = entry.publishedEpochMs
                        )
                    }
            }.getOrDefault(emptyList())
        }
        val risingDeferred = async {
            runCatching {
                val xml = executeGet(RISINGBD_RSS)
                parseRssFeedXml(xml)
                    .filter { isCareerOrJobHeadline(it.title, it.link) }
                    .map { entry ->
                        JobCircularItem(
                            id = "rising_${entry.link.hashCode()}",
                            title = entry.title,
                            sourceName = "রাইজিংবিডি",
                            category = classifyJobCategory(entry.title, entry.categoryRaw),
                            url = entry.link,
                            summary = entry.summary.ifBlank { "শিক্ষা ও নিয়োগ সংক্রান্ত সংবাদ।" },
                            imageUrl = entry.imageUrl,
                            publishedLabel = formatEpochLabel(entry.publishedEpochMs),
                            publishedEpochMs = entry.publishedEpochMs
                        )
                    }
            }.getOrDefault(emptyList())
        }

        val combined = (paDeferred.await() + jagoDeferred.await() + risingDeferred.await())
            .distinctBy { it.url }
            .sortedByDescending { it.publishedEpochMs }

        if (combined.isEmpty()) {
            Result.failure(IllegalStateException("লাইভ সার্কুলার লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন অথবা নিচের সরকারি পোর্টালগুলো ব্যবহার করুন।"))
        } else {
            Result.success(combined)
        }
    }

    private fun isCareerOrJobHeadline(title: String, link: String): Boolean {
        val combined = "$title $link".lowercase(Locale.getDefault())
        return combined.contains("/jobs") || combined.contains("/chakri") ||
            combined.contains("/education") || combined.contains("/campus") ||
            combined.contains("চাকরি") || combined.contains("নিয়োগ") ||
            combined.contains("বিসিএস") || combined.contains("ব্যাংক") ||
            combined.contains("সার্কুলার") || combined.contains("প্রবেশপত্র") ||
            combined.contains("ভর্তি") || combined.contains("জাতীয় বিশ্ববিদ্যালয়")
    }

    suspend fun fetchLiveNews(): Result<List<NewsArticleItem>> = coroutineScope {
        val bbcDef = async {
            runCatching {
                parseRssFeedXml(executeGet(BBC_BANGLA_RSS)).map { entry ->
                    NewsArticleItem(
                        id = "bbc_${entry.link.hashCode()}",
                        title = entry.title,
                        sourceName = "BBC বাংলা",
                        category = classifyNewsCategory(entry.title, entry.link, entry.categoryRaw),
                        url = entry.link,
                        summary = entry.summary,
                        imageUrl = entry.imageUrl,
                        publishedLabel = formatEpochLabel(entry.publishedEpochMs),
                        publishedEpochMs = entry.publishedEpochMs
                    )
                }
            }.getOrDefault(emptyList())
        }
        val jagoDef = async {
            runCatching {
                parseRssFeedXml(executeGet(JAGONEWS_RSS)).take(20).map { entry ->
                    NewsArticleItem(
                        id = "jagon_${entry.link.hashCode()}",
                        title = entry.title,
                        sourceName = "জাগোনিউজ ২৪",
                        category = classifyNewsCategory(entry.title, entry.link, entry.categoryRaw),
                        url = entry.link,
                        summary = entry.summary,
                        imageUrl = entry.imageUrl,
                        publishedLabel = formatEpochLabel(entry.publishedEpochMs),
                        publishedEpochMs = entry.publishedEpochMs
                    )
                }
            }.getOrDefault(emptyList())
        }
        val risingDef = async {
            runCatching {
                parseRssFeedXml(executeGet(RISINGBD_RSS)).take(20).map { entry ->
                    NewsArticleItem(
                        id = "risingn_${entry.link.hashCode()}",
                        title = entry.title,
                        sourceName = "রাইজিংবিডি",
                        category = classifyNewsCategory(entry.title, entry.link, entry.categoryRaw),
                        url = entry.link,
                        summary = entry.summary,
                        imageUrl = entry.imageUrl,
                        publishedLabel = formatEpochLabel(entry.publishedEpochMs),
                        publishedEpochMs = entry.publishedEpochMs
                    )
                }
            }.getOrDefault(emptyList())
        }
        val dsDef = async {
            runCatching {
                parseRssFeedXml(executeGet(DAILY_STAR_RSS)).take(12).map { entry ->
                    NewsArticleItem(
                        id = "ds_${entry.link.hashCode()}",
                        title = entry.title,
                        sourceName = "The Daily Star",
                        category = classifyNewsCategory(entry.title, entry.link, entry.categoryRaw),
                        url = entry.link,
                        summary = entry.summary,
                        imageUrl = entry.imageUrl,
                        publishedLabel = formatEpochLabel(entry.publishedEpochMs),
                        publishedEpochMs = entry.publishedEpochMs
                    )
                }
            }.getOrDefault(emptyList())
        }

        val allNews = (bbcDef.await() + jagoDef.await() + risingDef.await() + dsDef.await())
            .distinctBy { it.url }
            .sortedByDescending { it.publishedEpochMs }

        if (allNews.isEmpty()) {
            Result.failure(IllegalStateException("সংবাদ লোড করা যায়নি। নেটওয়ার্ক পরীক্ষা করে পুনরায় চেষ্টা করুন।"))
        } else {
            Result.success(allNews)
        }
    }

    suspend fun fetchOnThisDay(): Result<List<OnThisDayEventItem>> = runCatching {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"))
        val mm = String.format(Locale.US, "%02d", cal.get(Calendar.MONTH) + 1)
        val dd = String.format(Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
        val url = "https://en.wikipedia.org/api/rest_v1/feed/onthisday/events/$mm/$dd"
        val json = JSONObject(executeGet(url))
        val eventsArr = json.optJSONArray("events") ?: return@runCatching emptyList()
        buildList {
            for (i in 0 until minOf(15, eventsArr.length())) {
                val obj = eventsArr.optJSONObject(i) ?: continue
                val year = obj.optInt("year", 0)
                val text = obj.optString("text").trim()
                if (year > 0 && text.isNotBlank()) {
                    val pages = obj.optJSONArray("pages")
                    val firstPage = pages?.optJSONObject(0)
                    val title = firstPage?.optString("title").orEmpty()
                    val articleUrl = firstPage?.optJSONObject("content_urls")
                        ?.optJSONObject("mobile")?.optString("page")
                        ?.let { AppSecurityGuard.sanitizeHttpsUrl(it) }
                        .orEmpty()
                    add(
                        OnThisDayEventItem(
                            year = year,
                            text = text,
                            pageTitle = title.replace('_', ' '),
                            articleUrl = articleUrl
                        )
                    )
                }
            }
        }
    }

    suspend fun fetchWeather(district: DistrictLocation): Result<WeatherForecastData> = runCatching {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=${district.latitude}&longitude=${district.longitude}" +
            "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m" +
            "&daily=temperature_2m_max,temperature_2m_min&timezone=Asia%2FDhaka"
        val json = JSONObject(executeGet(url))
        val current = json.getJSONObject("current")
        val daily = json.optJSONObject("daily")
        val maxTemp = daily?.optJSONArray("temperature_2m_max")?.optDouble(0, current.optDouble("temperature_2m"))
            ?: current.optDouble("temperature_2m")
        val minTemp = daily?.optJSONArray("temperature_2m_min")?.optDouble(0, current.optDouble("temperature_2m"))
            ?: current.optDouble("temperature_2m")
        val code = current.optInt("weather_code", 0)
        WeatherForecastData(
            districtNameBn = district.nameBn,
            temperatureC = current.optDouble("temperature_2m", 0.0),
            maxTempC = maxTemp,
            minTempC = minTemp,
            humidityPercent = current.optInt("relative_humidity_2m", 0),
            windSpeedKmh = current.optDouble("wind_speed_10m", 0.0),
            weatherCode = code,
            conditionBn = weatherCodeToBangla(code),
            updatedAtLabel = current.optString("time").substringAfter('T', "এখন")
        )
    }

    suspend fun fetchPrayerTimings(district: DistrictLocation): Result<PrayerTimingsData> = runCatching {
        val url = "https://api.aladhan.com/v1/timingsByCity?city=${district.cityEn}&country=Bangladesh&method=1"
        val json = JSONObject(executeGet(url))
        val data = json.getJSONObject("data")
        val timings = data.getJSONObject("timings")
        val dateObj = data.optJSONObject("date")
        val hijri = dateObj?.optJSONObject("hijri")
        val hijriText = if (hijri != null) {
            "${hijri.optString("day")} ${hijri.optJSONObject("month")?.optString("en").orEmpty()} ${hijri.optString("year")} AH"
        } else ""
        PrayerTimingsData(
            districtNameBn = district.nameBn,
            readableDate = dateObj?.optString("readable").orEmpty(),
            hijriDate = hijriText,
            fajr = timings.optString("Fajr"),
            sunrise = timings.optString("Sunrise"),
            dhuhr = timings.optString("Dhuhr"),
            asr = timings.optString("Asr"),
            maghrib = timings.optString("Maghrib"),
            isha = timings.optString("Isha"),
            imsak = timings.optString("Imsak")
        )
    }

    suspend fun fetchCurrencyRates(): Result<CurrencyRatesData> = runCatching {
        val url = "https://open.er-api.com/v6/latest/USD"
        val json = JSONObject(executeGet(url))
        val rates = json.getJSONObject("rates")
        val bdtPerUsd = rates.optDouble("BDT", 120.0)
        val trackedCodes = listOf("USD", "EUR", "GBP", "SAR", "AED", "INR", "MYR", "SGD", "CAD", "AUD")
        val toBdt = linkedMapOf<String, Double>()
        trackedCodes.forEach { code ->
            val perUsd = rates.optDouble(code, 0.0)
            if (perUsd > 0.0) {
                toBdt[code] = bdtPerUsd / perUsd
            }
        }
        CurrencyRatesData(
            baseCode = "BDT",
            updatedUtc = json.optString("time_last_update_utc").take(22),
            ratesToBdt = toBdt
        )
    }
}
