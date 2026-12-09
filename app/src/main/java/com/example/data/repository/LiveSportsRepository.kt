package com.example.data.repository

import com.example.core.AppSecurityGuard
import com.example.data.model.LiveBroadcastChannel
import com.example.data.model.LiveHighlightItem
import com.example.data.model.LiveSportEventItem
import com.example.data.model.MatchState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class LiveSportsRepository(
    private val httpClient: OkHttpClient = defaultClient()
) {
    companion object {
        const val IPTV_ORG_SPORTS_M3U_URL = "https://iptv-org.github.io/iptv/categories/sports.m3u"

        private fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(18, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }

    suspend fun fetchCricketScoreboard(): Result<List<LiveSportEventItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val urls = listOf(
                "https://site.api.espn.com/apis/site/v2/sports/cricket/scoreboard",
                "https://site.web.api.espn.com/apis/site/v2/sports/cricket/all/scoreboard"
            )
            var lastError: Throwable? = null
            val merged = mutableListOf<LiveSportEventItem>()
            for (url in urls) {
                val attempt = runCatching {
                    val body = fetchHttpsText(url) ?: return@runCatching emptyList()
                    parseCricketScoreboardJson(body)
                }
                if (attempt.isFailure) {
                    lastError = attempt.exceptionOrNull()
                } else {
                    merged.addAll(attempt.getOrDefault(emptyList()))
                }
            }
            if (merged.isEmpty() && lastError != null) {
                throw lastError
            }
            merged.distinctBy { it.id }
                .sortedWith(compareBy<LiveSportEventItem>({ stateOrder(it.matchState) }, { it.sortEpochMs }))
        }
    }

    suspend fun fetchOtherLiveSports(apiDate: String): Result<List<LiveSportEventItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val targets = listOf(
                "basketball" to "nba",
                "tennis" to "atp",
                "tennis" to "wta",
                "racing" to "f1",
                "mma" to "ufc"
            )
            val results = supervisorScope {
                targets.map { (sport, league) ->
                    async {
                        runCatching {
                            val dateQuery = if (sport == "racing" || sport == "mma") "" else "?dates=$apiDate&limit=30"
                            val url = "https://site.api.espn.com/apis/site/v2/sports/$sport/$league/scoreboard$dateQuery"
                            val body = fetchHttpsText(url) ?: return@runCatching emptyList()
                            parseGenericEspnSportScoreboard(body, sportCode = sport, defaultSeries = league.uppercase())
                        }
                    }
                }.awaitAll()
            }
            if (results.all { it.isFailure }) {
                throw (results.firstNotNullOfOrNull { it.exceptionOrNull() }
                    ?: IllegalStateException("লাইভ স্পোর্টস ডেটা লোড করা যায়নি।"))
            }
            results.mapNotNull { it.getOrNull() }
                .flatten()
                .distinctBy { "${it.sportCode}_${it.id}" }
                .sortedWith(compareBy<LiveSportEventItem>({ stateOrder(it.matchState) }, { it.sortEpochMs }))
        }
    }

    suspend fun fetchFreePublicSportsTvChannels(): Result<List<LiveBroadcastChannel>> = withContext(Dispatchers.IO) {
        runCatching {
            val m3u = fetchHttpsText(IPTV_ORG_SPORTS_M3U_URL, accept = "text/plain, audio/x-mpegurl, */*")
                ?: return@runCatching emptyList()
            parseM3uSportsChannels(m3u)
        }
    }

    suspend fun fetchSportsHighlights(): Result<List<LiveHighlightItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val feeds = listOf(
                Triple("Cricket", "https://site.api.espn.com/apis/site/v2/sports/cricket/news", 15),
                Triple("Football • EPL", "https://site.api.espn.com/apis/site/v2/sports/soccer/eng.1/news", 15),
                Triple("Football • UCL", "https://site.api.espn.com/apis/site/v2/sports/soccer/uefa.champions/news", 12),
                Triple("Motorsport • F1", "https://site.api.espn.com/apis/site/v2/sports/racing/f1/news", 8),
                Triple("UFC / MMA", "https://site.api.espn.com/apis/site/v2/sports/mma/ufc/news", 8)
            )
            val results = supervisorScope {
                feeds.map { (label, url, limit) ->
                    async {
                        runCatching {
                            val body = fetchHttpsText(url) ?: return@runCatching emptyList()
                            parseHighlightsNewsJson(body, sportLabel = label).take(limit)
                        }
                    }
                }.awaitAll()
            }
            if (results.all { it.isFailure }) {
                throw (results.firstNotNullOfOrNull { it.exceptionOrNull() }
                    ?: IllegalStateException("হাইলাইটস লোড করা যায়নি।"))
            }
            results.mapNotNull { it.getOrNull() }
                .flatten()
                .distinctBy { it.headline.lowercase() }
                .sortedByDescending { it.videoStreamUrl.isNotBlank() }
        }
    }

    internal fun parseM3uSportsChannels(m3uContent: String): List<LiveBroadcastChannel> {
        val lines = m3uContent.lineSequence().map { it.trim() }.toList()
        val channels = mutableListOf<LiveBroadcastChannel>()
        var currentTitle = ""
        var currentLogo = ""
        var currentGroup = "Live Sports TV"
        var currentUserAgent = ""
        var currentReferrer = ""

        fun attr(meta: String, key: String): String {
            val regex = Regex("""$key="([^"]*)"""")
            return regex.find(meta)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        }

        for (line in lines) {
            when {
                line.isEmpty() -> continue
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    val commaIdx = line.lastIndexOf(',')
                    currentTitle = if (commaIdx >= 0 && commaIdx + 1 < line.length) {
                        line.substring(commaIdx + 1).trim()
                    } else {
                        attr(line, "tvg-name")
                    }.ifBlank { "Sports TV" }
                    currentLogo = AppSecurityGuard.sanitizeHttpsUrl(attr(line, "tvg-logo")).orEmpty()
                    currentGroup = attr(line, "group-title").ifBlank { "Live Sports TV" }
                    attr(line, "http-user-agent").takeIf { it.isNotBlank() }?.let { currentUserAgent = it }
                    attr(line, "http-referrer").takeIf { it.isNotBlank() }?.let { currentReferrer = it }
                }
                line.startsWith("#EXTVLCOPT:http-user-agent=", ignoreCase = true) -> {
                    currentUserAgent = line.substringAfter('=').trim()
                }
                line.startsWith("#EXTVLCOPT:http-referrer=", ignoreCase = true) -> {
                    currentReferrer = line.substringAfter('=').trim()
                }
                line.startsWith("#") -> continue
                else -> {
                    // Android Manifest uses usesCleartextTraffic="false", so only accept HTTPS streams
                    val safeStream = AppSecurityGuard.sanitizeHttpsUrl(line)
                    if (safeStream != null && currentTitle.isNotBlank()) {
                        channels.add(
                            LiveBroadcastChannel(
                                id = "pub_${currentTitle.lowercase().replace(Regex("[^a-z0-9]"), "_")}_${channels.size}",
                                title = currentTitle,
                                subtitle = "$currentGroup • Free-to-Air Public HLS",
                                sportType = currentGroup,
                                hlsStreamUrl = safeStream,
                                badge = if (safeStream.contains(".m3u8", ignoreCase = true)) "TV LIVE" else "STREAM",
                                active = true,
                                sourceKind = "public_hls",
                                logoUrl = currentLogo,
                                userAgent = currentUserAgent,
                                referrer = currentReferrer
                            )
                        )
                    }
                    currentTitle = ""
                    currentLogo = ""
                    currentGroup = "Live Sports TV"
                    currentUserAgent = ""
                    currentReferrer = ""
                }
            }
        }
        return channels.distinctBy { it.hlsStreamUrl }
            .take(120)
    }

    internal fun parseHighlightsNewsJson(jsonStr: String, sportLabel: String): List<LiveHighlightItem> {
        val root = JSONObject(jsonStr)
        val out = mutableListOf<LiveHighlightItem>()

        // Direct videos array if endpoint returns videos collection
        val rootVideos = root.optJSONArray("videos")
        if (rootVideos != null) {
            for (i in 0 until rootVideos.length()) {
                val v = rootVideos.optJSONObject(i) ?: continue
                parseVideoObject(v, sportLabel)?.let { out.add(it) }
            }
        }

        val articles = root.optJSONArray("articles")
        if (articles != null) {
            for (i in 0 until articles.length()) {
                val a = articles.optJSONObject(i) ?: continue
                val headline = a.optString("headline").ifBlank { a.optString("title") }.trim()
                if (headline.isBlank()) continue
                val summary = a.optString("description").trim()
                val thumb = AppSecurityGuard.sanitizeHttpsUrl(
                    a.optJSONArray("images")?.optJSONObject(0)?.optString("url").orEmpty()
                ).orEmpty()
                val webUrl = AppSecurityGuard.sanitizeHttpsUrl(
                    a.optJSONObject("links")?.optJSONObject("web")?.optString("href").orEmpty()
                ).orEmpty()

                var streamUrl = ""
                var durationLabel = ""
                val videos = a.optJSONArray("video") ?: a.optJSONArray("videos")
                if (videos != null && videos.length() > 0) {
                    val v = videos.optJSONObject(0)
                    streamUrl = extractBestVideoStreamUrl(v)
                    durationLabel = formatSecondsDuration(v?.optInt("duration", 0) ?: 0)
                }

                out.add(
                    LiveHighlightItem(
                        id = a.optString("id").ifBlank { "hl_${sportLabel.hashCode()}_$i" },
                        sportLabel = sportLabel,
                        headline = headline,
                        summary = summary,
                        thumbnailUrl = thumb,
                        videoStreamUrl = streamUrl,
                        webArticleUrl = webUrl,
                        durationLabel = durationLabel,
                        publishedLabel = formatLocalKickoff(parseIsoEpoch(a.optString("published")))
                    )
                )
            }
        }
        return out
    }

    private fun parseVideoObject(v: JSONObject, sportLabel: String): LiveHighlightItem? {
        val headline = v.optString("headline").ifBlank { v.optString("title") }.trim()
        if (headline.isBlank()) return null
        val streamUrl = extractBestVideoStreamUrl(v)
        val thumb = AppSecurityGuard.sanitizeHttpsUrl(v.optString("thumbnail")).orEmpty()
        val webUrl = AppSecurityGuard.sanitizeHttpsUrl(
            v.optJSONObject("links")?.optJSONObject("web")?.optString("href").orEmpty()
        ).orEmpty()
        if (streamUrl.isBlank() && webUrl.isBlank()) return null
        return LiveHighlightItem(
            id = v.optString("id").ifBlank { "vid_${headline.hashCode()}" },
            sportLabel = sportLabel,
            headline = headline,
            summary = v.optString("description").trim(),
            thumbnailUrl = thumb,
            videoStreamUrl = streamUrl,
            webArticleUrl = webUrl,
            durationLabel = formatSecondsDuration(v.optInt("duration", 0)),
            publishedLabel = formatLocalKickoff(parseIsoEpoch(v.optString("originalPublishDate")))
        )
    }

    private fun extractBestVideoStreamUrl(v: JSONObject?): String {
        if (v == null) return ""
        val source = v.optJSONObject("links")?.optJSONObject("source")
        val candidates = listOf(
            source?.optJSONObject("HLS")?.optString("href"),
            source?.optJSONObject("HD")?.optString("href"),
            source?.optJSONObject("mezzanine")?.optString("href"),
            source?.optJSONObject("full")?.optString("href"),
            source?.optString("href"),
            v.optJSONObject("links")?.optJSONObject("mobile")?.optJSONObject("source")?.optString("href")
        )
        return candidates.firstNotNullOfOrNull { raw ->
            AppSecurityGuard.sanitizeHttpsUrl(raw.orEmpty())
        }.orEmpty()
    }

    private fun formatSecondsDuration(totalSec: Int): String {
        if (totalSec <= 0) return ""
        val min = totalSec / 60
        val sec = totalSec % 60
        return String.format(Locale.US, "%d:%02d", min, sec)
    }

    internal fun parseCricketScoreboardJson(jsonStr: String): List<LiveSportEventItem> {
        val root = JSONObject(jsonStr)
        val out = mutableListOf<LiveSportEventItem>()

        val events = root.optJSONArray("events")
        if (events != null) {
            for (i in 0 until events.length()) {
                val ev = events.optJSONObject(i) ?: continue
                parseSingleCricketEvent(ev, defaultSeries = "")?.let { out.add(it) }
            }
        }

        val leagues = root.optJSONArray("leagues")
        if (leagues != null) {
            for (l in 0 until leagues.length()) {
                val lObj = leagues.optJSONObject(l) ?: continue
                val seriesTitle = lObj.optString("name").ifBlank { lObj.optString("shortName") }
                val lEvents = lObj.optJSONArray("events") ?: continue
                for (i in 0 until lEvents.length()) {
                    val ev = lEvents.optJSONObject(i) ?: continue
                    parseSingleCricketEvent(ev, defaultSeries = seriesTitle)?.let { out.add(it) }
                }
            }
        }
        return out.distinctBy { it.id }
    }

    private fun parseSingleCricketEvent(ev: JSONObject, defaultSeries: String): LiveSportEventItem? {
        val id = ev.optString("id").trim()
        if (id.isEmpty()) return null

        val comp = ev.optJSONArray("competitions")?.optJSONObject(0)
        val competitors = comp?.optJSONArray("competitors") ?: ev.optJSONArray("competitors")
        if (competitors == null || competitors.length() < 2) return null

        val seriesName = comp?.optJSONObject("series")?.optString("title")
            ?.ifBlank { ev.optString("leagueName") }
            ?.ifBlank { defaultSeries }
            ?.ifBlank { ev.optString("shortName") }
            ?.ifBlank { "International Cricket" }
            ?: defaultSeries.ifBlank { "Cricket" }

        val formatLabel = comp?.optJSONObject("format")?.optString("abbreviation")
            ?.ifBlank { comp.optJSONObject("type")?.optString("abbreviation").orEmpty() }
            .orEmpty()

        val c0 = competitors.optJSONObject(0) ?: return null
        val c1 = competitors.optJSONObject(1) ?: return null
        val homeObj = if (c1.optString("homeAway") == "home") c1 else c0
        val awayObj = if (homeObj === c1) c0 else c1

        fun teamName(c: JSONObject): String {
            val t = c.optJSONObject("team")
            return t?.optString("displayName")?.ifBlank { t.optString("name") }
                ?.ifBlank { c.optString("name") }
                ?.ifBlank { "Team" }
                ?: "Team"
        }

        fun teamShort(c: JSONObject, full: String): String {
            val t = c.optJSONObject("team")
            return t?.optString("abbreviation")?.ifBlank { t.optString("shortDisplayName") }
                ?.ifBlank { full.take(3).uppercase() }
                ?: full.take(3).uppercase()
        }

        fun teamLogo(c: JSONObject): String {
            val t = c.optJSONObject("team")
            val raw = t?.optString("logo")?.ifBlank {
                t.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
            }.orEmpty()
            return AppSecurityGuard.sanitizeHttpsUrl(raw).orEmpty()
        }

        fun cricketScore(c: JSONObject): String {
            val direct = c.optString("score").trim()
            if (direct.isNotBlank() && direct != "null") return direct
            val linescores = c.optJSONArray("linescores")
            if (linescores != null && linescores.length() > 0) {
                val parts = mutableListOf<String>()
                for (idx in 0 until linescores.length()) {
                    val ls = linescores.optJSONObject(idx) ?: continue
                    val runs = ls.optString("value").ifBlank { ls.optString("runs") }.trim()
                    val wkts = ls.optString("wickets").trim()
                    val ovs = ls.optString("overs").trim()
                    val formatted = buildString {
                        if (runs.isNotBlank()) append(runs.substringBefore("."))
                        if (wkts.isNotBlank()) append("/$wkts")
                        if (ovs.isNotBlank()) append(" ($ovs)")
                    }.trim()
                    if (formatted.isNotBlank()) parts.add(formatted)
                }
                if (parts.isNotEmpty()) return parts.joinToString(" & ")
            }
            return "-"
        }

        val statusObj = comp?.optJSONObject("status") ?: ev.optJSONObject("status")
        val statusType = statusObj?.optJSONObject("type")
        val stateRaw = statusType?.optString("state")?.lowercase().orEmpty()
        val matchState = when (stateRaw) {
            "in" -> MatchState.LIVE
            "post" -> MatchState.FINISHED
            else -> MatchState.UPCOMING
        }
        val statusDetail = statusObj?.optString("summary")
            ?.ifBlank { statusType?.optString("detail").orEmpty() }
            ?.ifBlank { statusType?.optString("shortDetail").orEmpty() }
            ?.ifBlank { statusType?.optString("description").orEmpty() }
            .orEmpty()

        val situationNote = comp?.optJSONObject("situation")?.optString("lastPlayText")
            ?.ifBlank { statusObj?.optString("summary").orEmpty() }
            .orEmpty()

        val venueObj = comp?.optJSONObject("venue")
        val venue = listOf(
            venueObj?.optString("fullName").orEmpty(),
            venueObj?.optJSONObject("address")?.optString("city").orEmpty()
        ).filter { it.isNotBlank() }.joinToString(", ")

        val broadcasts = extractBroadcasts(comp)
        val dateIso = ev.optString("date").ifBlank { comp?.optString("date").orEmpty() }
        val epochMs = parseIsoEpoch(dateIso)

        val homeName = teamName(homeObj)
        val awayName = teamName(awayObj)
        return LiveSportEventItem(
            id = id,
            sportCode = "cricket",
            seriesName = seriesName,
            formatLabel = formatLabel,
            statusDetail = statusDetail,
            matchState = matchState,
            homeName = homeName,
            homeShort = teamShort(homeObj, homeName),
            homeLogoUrl = teamLogo(homeObj),
            homeScore = cricketScore(homeObj),
            awayName = awayName,
            awayShort = teamShort(awayObj, awayName),
            awayLogoUrl = teamLogo(awayObj),
            awayScore = cricketScore(awayObj),
            venue = venue,
            kickoffLabel = formatLocalKickoff(epochMs),
            broadcastLabel = broadcasts,
            situationNote = situationNote,
            sortEpochMs = epochMs
        )
    }

    internal fun parseGenericEspnSportScoreboard(
        jsonStr: String,
        sportCode: String,
        defaultSeries: String
    ): List<LiveSportEventItem> {
        val root = JSONObject(jsonStr)
        val seriesTitle = root.optJSONArray("leagues")?.optJSONObject(0)?.optString("name")
            ?.ifBlank { defaultSeries } ?: defaultSeries
        val events = root.optJSONArray("events") ?: return emptyList()
        val list = mutableListOf<LiveSportEventItem>()

        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            val id = ev.optString("id").trim()
            if (id.isEmpty()) continue
            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
            val statusObj = comp.optJSONObject("status") ?: ev.optJSONObject("status")
            val statusType = statusObj?.optJSONObject("type")
            val state = when (statusType?.optString("state")?.lowercase()) {
                "in" -> MatchState.LIVE
                "post" -> MatchState.FINISHED
                else -> MatchState.UPCOMING
            }
            val detail = statusType?.optString("shortDetail")
                ?.ifBlank { statusType.optString("description") }
                ?.ifBlank { ev.optString("shortName") }
                .orEmpty()
            val epochMs = parseIsoEpoch(ev.optString("date").ifBlank { comp.optString("date") })
            val venue = listOf(
                comp.optJSONObject("venue")?.optString("fullName").orEmpty(),
                comp.optJSONObject("circuit")?.optString("fullName").orEmpty()
            ).firstOrNull { it.isNotBlank() }.orEmpty()

            val competitors = comp.optJSONArray("competitors")
            if (sportCode == "racing") {
                val raceTitle = ev.optString("shortName").ifBlank { ev.optString("name") }.ifBlank { seriesTitle }
                val leader = competitors?.optJSONObject(0)?.optJSONObject("athlete")?.optString("displayName")
                    ?.ifBlank { "Qualifying / Race Grid" } ?: "F1 Grand Prix"
                val second = competitors?.optJSONObject(1)?.optJSONObject("athlete")?.optString("displayName")
                    ?.ifBlank { venue.ifBlank { "Grand Prix Circuit" } } ?: venue.ifBlank { "Circuit" }
                list.add(
                    LiveSportEventItem(
                        id = id,
                        sportCode = "racing",
                        seriesName = seriesTitle,
                        formatLabel = "F1",
                        statusDetail = detail.ifBlank { raceTitle },
                        matchState = state,
                        homeName = leader,
                        homeShort = leader.take(3).uppercase(),
                        homeScore = if (competitors != null && competitors.length() > 0) "P1" else "-",
                        awayName = second,
                        awayShort = second.take(3).uppercase(),
                        awayScore = if (competitors != null && competitors.length() > 1) "P2" else "-",
                        venue = venue,
                        kickoffLabel = formatLocalKickoff(epochMs),
                        broadcastLabel = extractBroadcasts(comp),
                        situationNote = raceTitle,
                        sortEpochMs = epochMs
                    )
                )
                continue
            }

            if (competitors == null || competitors.length() < 2) continue
            val c0 = competitors.optJSONObject(0) ?: continue
            val c1 = competitors.optJSONObject(1) ?: continue
            val homeObj = if (c1.optString("homeAway") == "home") c1 else c0
            val awayObj = if (homeObj === c1) c0 else c1

            fun nameOf(c: JSONObject): String {
                val t = c.optJSONObject("team")
                val athlete = c.optJSONObject("athlete")
                return t?.optString("displayName")?.ifBlank { t.optString("name") }
                    ?: athlete?.optString("displayName")?.ifBlank { athlete.optString("shortName") }
                    ?: "Participant"
            }

            fun shortOf(c: JSONObject, full: String): String {
                val t = c.optJSONObject("team")
                return t?.optString("abbreviation")?.ifBlank { t.optString("shortDisplayName") }
                    ?: full.take(4).uppercase()
            }

            fun logoOf(c: JSONObject): String {
                val t = c.optJSONObject("team")
                val raw = t?.optString("logo")?.ifBlank {
                    c.optJSONObject("athlete")?.optJSONObject("flag")?.optString("href").orEmpty()
                }.orEmpty()
                return AppSecurityGuard.sanitizeHttpsUrl(raw).orEmpty()
            }

            fun scoreOf(c: JSONObject): String {
                val s = c.optString("score").trim()
                if (s.isNotBlank() && s != "null") return s
                val ls = c.optJSONArray("linescores")
                if (ls != null && ls.length() > 0) {
                    val sets = (0 until ls.length()).mapNotNull { idx ->
                        ls.optJSONObject(idx)?.optString("value")?.substringBefore(".")?.takeIf { it.isNotBlank() }
                    }
                    if (sets.isNotEmpty()) return sets.joinToString(" ")
                }
                return "-"
            }

            val hName = nameOf(homeObj)
            val aName = nameOf(awayObj)
            list.add(
                LiveSportEventItem(
                    id = id,
                    sportCode = sportCode,
                    seriesName = if (sportCode == "mma") ev.optString("name").ifBlank { seriesTitle } else seriesTitle,
                    formatLabel = defaultSeries,
                    statusDetail = detail,
                    matchState = state,
                    homeName = hName,
                    homeShort = shortOf(homeObj, hName),
                    homeLogoUrl = logoOf(homeObj),
                    homeScore = scoreOf(homeObj),
                    awayName = aName,
                    awayShort = shortOf(awayObj, aName),
                    awayLogoUrl = logoOf(awayObj),
                    awayScore = scoreOf(awayObj),
                    venue = venue,
                    kickoffLabel = formatLocalKickoff(epochMs),
                    broadcastLabel = extractBroadcasts(comp),
                    sortEpochMs = epochMs
                )
            )
        }
        return list
    }

    private fun extractBroadcasts(comp: JSONObject?): String {
        val broadcasts = comp?.optJSONArray("broadcasts") ?: return ""
        val names = mutableListOf<String>()
        for (i in 0 until broadcasts.length()) {
            val arr = broadcasts.optJSONObject(i)?.optJSONArray("names") ?: continue
            for (j in 0 until arr.length()) {
                arr.optString(j).takeIf { it.isNotBlank() }?.let { names.add(it) }
            }
        }
        return names.distinct().take(2).joinToString(", ")
    }

    private fun stateOrder(state: MatchState): Int = when (state) {
        MatchState.LIVE -> 0
        MatchState.UPCOMING -> 1
        MatchState.FINISHED -> 2
    }

    private fun fetchHttpsText(url: String, accept: String = "application/json"): String? {
        val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(url) ?: return null
        val req = Request.Builder()
            .url(safeUrl)
            .header("Accept", accept)
            .header("User-Agent", FootballRepository.BROWSER_USER_AGENT)
            .build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}")
            }
            return resp.body?.string()
        }
    }

    private fun parseIsoEpoch(iso: String): Long {
        if (iso.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(iso)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return 0L
    }

    private fun formatLocalKickoff(epochMs: Long): String {
        if (epochMs <= 0L) return ""
        return SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(epochMs)
    }
}
