package com.example.data.repository

import com.example.core.AppSecurityGuard
import com.example.data.model.CompetitionGroup
import com.example.data.model.FootballDateOption
import com.example.data.model.FootballLeague
import com.example.data.model.FootballMatch
import com.example.data.model.FootballMatchSummary
import com.example.data.model.FootballNewsItem
import com.example.data.model.FootballPlayerDetail
import com.example.data.model.FootballStandingRow
import com.example.data.model.FootballTeamDirectoryItem
import com.example.data.model.FootballTeamInfo
import com.example.data.model.FootballTeamRoster
import com.example.data.model.HeadToHeadGame
import com.example.data.model.MatchLineupPlayer
import com.example.data.model.MatchLineupTeam
import com.example.data.model.MatchScorerPreview
import com.example.data.model.MatchStatItem
import com.example.data.model.MatchState
import com.example.data.model.MatchTimelineEvent
import com.example.data.model.PlayerAchievementItem
import com.example.data.model.PlayerSearchResult
import com.example.data.model.PlayerStatBox
import com.example.data.model.SquadPlayerItem
import com.example.data.model.TeamScheduleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class FootballRepository(
    private val httpClient: OkHttpClient = defaultClient()
) {

    companion object {
        const val ALL_LEAGUES_SLUG = "all"
        const val BROWSER_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
        const val WIKIMEDIA_USER_AGENT =
            "HonoursSolution/1.0 (Android; contact@honourssolution.app)"

        fun userAgentForUrl(rawUrl: String): String {
            val host = runCatching { java.net.URI(rawUrl).host?.lowercase().orEmpty() }.getOrDefault("")
            return if (host.endsWith("wikipedia.org") || host.endsWith("wikimedia.org")) {
                WIKIMEDIA_USER_AGENT
            } else {
                BROWSER_USER_AGENT
            }
        }

        private fun defaultClient(): OkHttpClient {
            val dispatcher = okhttp3.Dispatcher().apply {
                maxRequests = 32
                maxRequestsPerHost = 12
            }
            return OkHttpClient.Builder()
                .dispatcher(dispatcher)
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }

        val curatedLeagues: List<FootballLeague> = listOf(
            FootballLeague("all", "সব ম্যাচ (All Leagues)", "সব লিগ", "বিশ্বব্যাপী", supportsStandings = false, badgeEmoji = "🌍", group = CompetitionGroup.ALL),
            // Club Leagues
            FootballLeague("eng.1", "English Premier League", "Premier League", "ইংল্যান্ড", supportsStandings = true, badgeEmoji = "🏴󠁧󠁢󠁥󠁮󠁧󠁿", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("esp.1", "Spanish La Liga", "La Liga", "স্পেন", supportsStandings = true, badgeEmoji = "🇪🇸", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("ita.1", "Italian Serie A", "Serie A", "ইতালি", supportsStandings = true, badgeEmoji = "🇮🇹", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("ger.1", "German Bundesliga", "Bundesliga", "জার্মানি", supportsStandings = true, badgeEmoji = "🇩🇪", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("fra.1", "French Ligue 1", "Ligue 1", "ফ্রান্স", supportsStandings = true, badgeEmoji = "🇫🇷", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("ksa.1", "Saudi Pro League", "Saudi League", "সৌদি আরব", supportsStandings = true, badgeEmoji = "🇸🇦", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("por.1", "Portuguese Primeira Liga", "Primeira Liga", "পর্তুগাল", supportsStandings = true, badgeEmoji = "🇵🇹", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("ned.1", "Dutch Eredivisie", "Eredivisie", "নেদারল্যান্ডস", supportsStandings = true, badgeEmoji = "🇳🇱", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("tur.1", "Turkish Super Lig", "Super Lig", "তুরস্ক", supportsStandings = true, badgeEmoji = "🇹🇷", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("usa.1", "Major League Soccer", "MLS", "যুক্তরাষ্ট্র", supportsStandings = true, badgeEmoji = "🇺🇸", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("ind.1", "Indian Super League", "ISL", "ভারত", supportsStandings = true, badgeEmoji = "🇮🇳", group = CompetitionGroup.CLUB_LEAGUES),
            // Continental & Domestic Cups
            FootballLeague("uefa.champions", "UEFA Champions League", "UCL", "ইউরোপ", supportsStandings = true, badgeEmoji = "🏆", group = CompetitionGroup.CUPS),
            FootballLeague("uefa.europa", "UEFA Europa League", "Europa", "ইউরোপ", supportsStandings = true, badgeEmoji = "🟠", group = CompetitionGroup.CUPS),
            FootballLeague("uefa.europa.conf", "UEFA Conference League", "Conference", "ইউরোপ", supportsStandings = true, badgeEmoji = "🟢", group = CompetitionGroup.CUPS),
            FootballLeague("conmebol.libertadores", "Copa Libertadores", "Libertadores", "দ. আমেরিকা", supportsStandings = true, badgeEmoji = "🌎", group = CompetitionGroup.CUPS),
            FootballLeague("eng.fa", "English FA Cup", "FA Cup", "ইংল্যান্ড কাপ", supportsStandings = false, badgeEmoji = "🏅", group = CompetitionGroup.CUPS),
            FootballLeague("eng.league_cup", "Carabao Cup (EFL)", "Carabao Cup", "ইংল্যান্ড কাপ", supportsStandings = false, badgeEmoji = "🏆", group = CompetitionGroup.CUPS),
            FootballLeague("esp.copa_del_rey", "Copa del Rey", "Copa del Rey", "স্পেন কাপ", supportsStandings = false, badgeEmoji = "👑", group = CompetitionGroup.CUPS),
            FootballLeague("ita.coppa_italia", "Coppa Italia", "Coppa Italia", "ইতালি কাপ", supportsStandings = false, badgeEmoji = "🇮🇹", group = CompetitionGroup.CUPS),
            FootballLeague("ger.dfb_pokal", "DFB-Pokal", "DFB Pokal", "জার্মানি কাপ", supportsStandings = false, badgeEmoji = "🇩🇪", group = CompetitionGroup.CUPS),
            // National Teams & International Competitions
            FootballLeague("fifa.world", "FIFA World Cup", "World Cup", "ন্যাশনাল বিশ্বকাপ", supportsStandings = true, badgeEmoji = "🏆", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.friendly", "International Friendlies", "Int'l Friendly", "ন্যাশনাল প্রীতি", supportsStandings = false, badgeEmoji = "🏳️", group = CompetitionGroup.NATIONAL),
            FootballLeague("uefa.nations", "UEFA Nations League", "Nations League", "ন্যাশনাল ইউরোপ", supportsStandings = true, badgeEmoji = "🇪🇺", group = CompetitionGroup.NATIONAL),
            FootballLeague("uefa.euro", "UEFA European Championship", "UEFA Euro", "ন্যাশনাল ইউরো", supportsStandings = true, badgeEmoji = "🇪🇺", group = CompetitionGroup.NATIONAL),
            FootballLeague("conmebol.america", "Copa America", "Copa America", "ন্যাশনাল দ. আমেরিকা", supportsStandings = true, badgeEmoji = "🌎", group = CompetitionGroup.NATIONAL),
            FootballLeague("afc.cup", "AFC Champions League Two / Asian Cup", "AFC Cup", "ন্যাশনাল এশিয়া", supportsStandings = true, badgeEmoji = "🌏", group = CompetitionGroup.NATIONAL),
            FootballLeague("caf.nations", "Africa Cup of Nations", "AFCON", "ন্যাশনাল আফ্রিকা", supportsStandings = true, badgeEmoji = "🌍", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.uefa", "WCQ Europe (UEFA)", "WCQ Europe", "বিশ্বকাপ বাছাই", supportsStandings = true, badgeEmoji = "🌐", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.conmebol", "WCQ South America", "WCQ CONMEBOL", "বিশ্বকাপ বাছাই", supportsStandings = true, badgeEmoji = "🌐", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.afc", "WCQ Asia (AFC)", "WCQ Asia", "এশিয়া বাছাই", supportsStandings = true, badgeEmoji = "🌏", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.caf", "WCQ Africa (CAF)", "WCQ Africa", "আফ্রিকা বাছাই", supportsStandings = true, badgeEmoji = "🌍", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.concacaf", "WCQ CONCACAF", "WCQ North Am.", "বিশ্বকাপ বাছাই", supportsStandings = true, badgeEmoji = "🌎", group = CompetitionGroup.NATIONAL)
        )

        private val marqueeFeedLeagueSlugs = listOf(
            "uefa.champions",
            "eng.1",
            "esp.1",
            "ita.1",
            "ger.1",
            "fra.1",
            "ksa.1",
            "fifa.world",
            "fifa.friendly"
        )

        private val espnLeagueIdToSlug: Map<String, String> = mapOf(
            "700" to "eng.1",
            "740" to "esp.1",
            "730" to "ita.1",
            "720" to "ger.1",
            "710" to "fra.1",
            "21231" to "ksa.1",
            "715" to "por.1",
            "725" to "ned.1",
            "3946" to "tur.1",
            "770" to "usa.1",
            "8316" to "ind.1",
            "775" to "uefa.champions",
            "776" to "uefa.europa",
            "20296" to "uefa.europa.conf",
            "783" to "conmebol.libertadores",
            "3918" to "eng.fa",
            "3920" to "eng.league_cup",
            "3951" to "esp.copa_del_rey",
            "3956" to "ita.coppa_italia",
            "3954" to "ger.dfb_pokal",
            "606" to "fifa.world",
            "3922" to "fifa.friendly",
            "2395" to "uefa.nations",
            "781" to "uefa.euro",
            "780" to "conmebol.america",
            "2466" to "afc.cup",
            "3908" to "caf.nations"
        )

        private val leaguePriorityOrder: Map<String, Int> = mapOf(
            "uefa.champions" to 0,
            "eng.1" to 1,
            "esp.1" to 2,
            "ita.1" to 3,
            "ger.1" to 4,
            "fra.1" to 5,
            "fifa.world" to 6,
            "fifa.friendly" to 7,
            "uefa.nations" to 8,
            "uefa.europa" to 9,
            "ksa.1" to 10,
            "usa.1" to 11,
            "por.1" to 12,
            "ned.1" to 13,
            "tur.1" to 14
        )

        val nationalDirectorySlugs = listOf(
            "fifa.world",
            "fifa.friendly",
            "uefa.nations",
            "conmebol.america",
            "fifa.worldq.afc",
            "fifa.worldq.uefa",
            "fifa.worldq.conmebol"
        )

        val clubDirectoryLeagues = curatedLeagues.filter {
            it.group == CompetitionGroup.CLUB_LEAGUES || it.slug == "uefa.champions"
        }

        fun buildPlayerHeadshotFallback(athleteId: String): String {
            val clean = athleteId.trim()
            if (clean.isEmpty() || !clean.all { it.isDigit() }) return ""
            return "https://a.espncdn.com/i/headshots/soccer/players/full/$clean.png"
        }

        fun buildPlayerCombinerHeadshot(athleteId: String): String {
            val clean = athleteId.trim()
            if (clean.isEmpty() || !clean.all { it.isDigit() }) return ""
            return "https://a.espncdn.com/combiner/i?img=/i/headshots/soccer/players/full/$clean.png&w=256&h=256"
        }

        internal fun computePerformanceRating(
            explicitRating: String,
            goals: Int,
            assists: Int,
            yellowCards: Int,
            redCards: Int,
            shots: Int,
            shotsOnTarget: Int,
            saves: Int,
            isStarter: Boolean,
            playedInMatch: Boolean,
            subbedIn: Boolean
        ): String {
            val parsed = explicitRating.trim().toDoubleOrNull()
            if (parsed != null && parsed in 1.0..10.0) {
                return String.format(Locale.US, "%.1f", parsed)
            }
            if (!playedInMatch) return ""
            val base = if (isStarter) 6.3 else if (subbedIn) 6.1 else 6.0
            val offTarget = (shots - shotsOnTarget).coerceAtLeast(0)
            val raw = base +
                goals * 1.15 +
                assists * 0.70 +
                minOf(saves, 6) * 0.28 +
                minOf(shotsOnTarget, 4) * 0.18 +
                minOf(offTarget, 4) * 0.05 -
                yellowCards * 0.35 -
                redCards * 1.40
            return String.format(Locale.US, "%.1f", raw.coerceIn(4.5, 9.9))
        }

        internal fun computeSeasonRating(
            statMap: Map<String, Double>,
            explicitRating: String = ""
        ): String {
            val parsed = explicitRating.trim().toDoubleOrNull()
            if (parsed != null && parsed in 1.0..10.0) {
                return String.format(Locale.US, "%.1f", parsed)
            }
            val apps = statMap["appearances"] ?: statMap["gamesplayed"] ?: statMap["matches"] ?: 0.0
            if (apps <= 0.0) return ""
            val goals = statMap["totalgoals"] ?: statMap["goals"] ?: 0.0
            val assists = statMap["goalassists"] ?: statMap["assists"] ?: 0.0
            val saves = statMap["saves"] ?: 0.0
            val shotsOnTarget = statMap["shotsontarget"] ?: 0.0
            val yellows = statMap["yellowcards"] ?: 0.0
            val reds = statMap["redcards"] ?: 0.0

            val contribPerGame = (goals * 1.0 + assists * 0.65) / apps
            val gkPerGame = (saves * 0.25) / apps
            val shotBonus = minOf((shotsOnTarget / apps) * 0.28, 0.5)
            val disciplinePenalty = (yellows * 0.12 + reds * 0.60) / apps

            val rating = (6.4 + minOf(contribPerGame * 1.8, 2.4) + minOf(gkPerGame, 1.5) + shotBonus - disciplinePenalty)
                .coerceIn(5.2, 9.6)
            return String.format(Locale.US, "%.1f", rating)
        }

        internal fun computeCareerHonoursRating(
            achievementsCount: Int,
            hasInternationalCap: Boolean = false
        ): String {
            if (achievementsCount <= 0 && !hasInternationalCap) return ""
            val raw = 6.7 + minOf(achievementsCount * 0.16, 2.5) + if (hasInternationalCap) 0.2 else 0.0
            return String.format(Locale.US, "%.1f", raw.coerceIn(6.5, 9.6))
        }

        fun buildDateOptions(daysBack: Int = 3, daysAhead: Int = 7): List<FootballDateOption> {
            val apiFmt = SimpleDateFormat("yyyyMMdd", Locale.US)
            val subFmt = SimpleDateFormat("d MMM", Locale.getDefault())
            val dayNameFmt = SimpleDateFormat("EEE", Locale.getDefault())
            val list = mutableListOf<FootballDateOption>()
            for (offset in -daysBack..daysAhead) {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                val date = cal.time
                val shortLabel = when (offset) {
                    -1 -> "গতকাল"
                    0 -> "আজ"
                    1 -> "আগামীকাল"
                    else -> dayNameFmt.format(date)
                }
                list.add(
                    FootballDateOption(
                        apiDate = apiFmt.format(date),
                        shortLabel = shortLabel,
                        subLabel = subFmt.format(date),
                        isToday = offset == 0
                    )
                )
            }
            return list
        }

        internal fun addDaysToApiDate(apiDate: String, days: Int): String {
            return runCatching {
                val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
                val parsed = fmt.parse(apiDate) ?: return apiDate
                val cal = Calendar.getInstance().apply {
                    time = parsed
                    add(Calendar.DAY_OF_YEAR, days)
                }
                fmt.format(cal.time)
            }.getOrDefault(apiDate)
        }
    }

    suspend fun fetchScoreboard(leagueSlug: String, apiDate: String): Result<List<FootballMatch>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val collected: MutableList<FootballMatch> = mutableListOf()

                if (leagueSlug == ALL_LEAGUES_SLUG) {
                    val (allRes, marqueeResults) = supervisorScope {
                        val globalJob = async {
                            runCatching {
                                val allUrl = "https://site.api.espn.com/apis/site/v2/sports/soccer/all/scoreboard?dates=$apiDate&limit=100"
                                val body = fetchHttpsJson(allUrl)
                                if (body != null) parseAllScoreboardJson(body) else emptyList()
                            }
                        }
                        val marqueeJobs = marqueeFeedLeagueSlugs.map { slug ->
                            async {
                                runCatching {
                                    val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$slug/scoreboard?dates=$apiDate&limit=40"
                                    val body = fetchHttpsJson(url)
                                    if (body != null) parseScoreboardJson(body, slug) else emptyList()
                                }
                            }
                        }
                        globalJob.await() to marqueeJobs.awaitAll()
                    }

                    val allResults = listOf(allRes) + marqueeResults
                    if (allResults.all { it.isFailure }) {
                        throw (allRes.exceptionOrNull()
                            ?: IllegalStateException("লাইভ ম্যাচ লোড করা যায়নি।"))
                    }

                    // Prefer marquee items first on duplicate IDs so curated league names/logos win
                    collected.addAll(marqueeResults.mapNotNull { it.getOrNull() }.flatten())
                    collected.addAll(allRes.getOrNull().orEmpty())

                    // If selected date has 0 matches globally, fallback to nearby window then active global scoreboard
                    if (collected.isEmpty()) {
                        val rangeStart = addDaysToApiDate(apiDate, -1)
                        val rangeEnd = addDaysToApiDate(apiDate, 7)
                        val rangeUrl = "https://site.api.espn.com/apis/site/v2/sports/soccer/all/scoreboard?dates=$rangeStart-$rangeEnd&limit=100"
                        val rangeBody = runCatching { fetchHttpsJson(rangeUrl) }.getOrNull()
                        if (rangeBody != null) {
                            collected.addAll(parseAllScoreboardJson(rangeBody))
                        }
                    }
                    if (collected.isEmpty()) {
                        val activeUrl = "https://site.api.espn.com/apis/site/v2/sports/soccer/all/scoreboard?limit=80"
                        val activeBody = runCatching { fetchHttpsJson(activeUrl) }.getOrNull()
                        if (activeBody != null) {
                            collected.addAll(parseAllScoreboardJson(activeBody))
                        }
                    }
                } else {
                    val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$leagueSlug/scoreboard?dates=$apiDate&limit=100"
                    val body = fetchHttpsJson(url)
                    if (body != null) {
                        collected.addAll(parseScoreboardJson(body, leagueSlug))
                    }
                    // If chosen date has no matches in this league, surface recent/upcoming window & current matchweek
                    if (collected.isEmpty()) {
                        val startDate = addDaysToApiDate(apiDate, -3)
                        val endDate = addDaysToApiDate(apiDate, 14)
                        val rangeUrl = "https://site.api.espn.com/apis/site/v2/sports/soccer/$leagueSlug/scoreboard?dates=$startDate-$endDate&limit=60"
                        val rangeBody = runCatching { fetchHttpsJson(rangeUrl) }.getOrNull()
                        if (rangeBody != null) {
                            collected.addAll(parseScoreboardJson(rangeBody, leagueSlug))
                        }
                    }
                    if (collected.isEmpty()) {
                        val latestUrl = "https://site.api.espn.com/apis/site/v2/sports/soccer/$leagueSlug/scoreboard?limit=50"
                        val latestBody = runCatching { fetchHttpsJson(latestUrl) }.getOrNull()
                        if (latestBody != null) {
                            collected.addAll(parseScoreboardJson(latestBody, leagueSlug))
                        }
                    }
                }

                collected
                    .distinctBy { it.id }
                    .sortedWith(
                        compareBy<FootballMatch>(
                            { stateSortOrder(it.matchState) },
                            { leaguePriorityOrder[it.leagueSlug] ?: 50 },
                            { it.sortEpochMs },
                            { it.leagueName }
                        )
                    )
            }
        }

    suspend fun fetchMatchSummary(leagueSlug: String, matchId: String, fallbackMatch: FootballMatch): Result<FootballMatchSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeLeague = leagueSlug.ifBlank { "eng.1" }
                val primaryUrl = "https://site.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/summary?event=$matchId"
                val fallbackUrl = "https://site.web.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/summary?event=$matchId"
                val body = fetchHttpsJson(primaryUrl) ?: fetchHttpsJson(fallbackUrl)
                    ?: throw IllegalStateException("ম্যাচের বিস্তারিত তথ্য লোড করা যায়নি।")
                parseMatchSummaryJson(body, safeLeague, fallbackMatch)
            }
        }

    suspend fun fetchStandings(leagueSlug: String): Result<Pair<String, List<FootballStandingRow>>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeLeague = if (leagueSlug == ALL_LEAGUES_SLUG) "eng.1" else leagueSlug
                val url = "https://site.web.api.espn.com/apis/v2/sports/soccer/$safeLeague/standings?level=3"
                val body = fetchHttpsJson(url)
                    ?: throw IllegalStateException("পয়েন্ট টেবিল লোড করা যায়নি।")
                parseStandingsJson(body, safeLeague)
            }
        }

    suspend fun fetchNews(leagueSlug: String): Result<List<FootballNewsItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetSlugs = if (leagueSlug == ALL_LEAGUES_SLUG) {
                    listOf("uefa.champions", "eng.1", "esp.1", "fifa.world")
                } else {
                    listOf(leagueSlug)
                }

                val results = supervisorScope {
                    targetSlugs.map { slug ->
                        async {
                            runCatching {
                                val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$slug/news?limit=15"
                                val body = fetchHttpsJson(url)
                                if (body != null) parseNewsJson(body) else emptyList()
                            }
                        }
                    }.awaitAll()
                }
                if (results.all { it.isFailure }) {
                    throw (results.firstNotNullOfOrNull { it.exceptionOrNull() }
                        ?: IllegalStateException("ফুটবল খবর লোড করা যায়নি।"))
                }
                results.mapNotNull { it.getOrNull() }
                    .flatten()
                    .distinctBy { it.headline.lowercase() }
                    .take(30)
            }
        }

    suspend fun fetchTeamsDirectory(nationalOnly: Boolean, clubLeagueSlug: String = "eng.1"): Result<List<FootballTeamDirectoryItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val slugs = if (nationalOnly) nationalDirectorySlugs else listOf(clubLeagueSlug)
                val results = supervisorScope {
                    slugs.map { slug ->
                        async {
                            runCatching {
                                val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$slug/teams?limit=120"
                                val body = fetchHttpsJson(url)
                                if (body != null) parseTeamsDirectoryJson(body, slug, isNational = nationalOnly) else emptyList()
                            }
                        }
                    }.awaitAll()
                }
                if (results.all { it.isFailure }) {
                    throw (results.firstNotNullOfOrNull { it.exceptionOrNull() }
                        ?: IllegalStateException("টিম তালিকা লোড করা যায়নি।"))
                }
                results.mapNotNull { it.getOrNull() }
                    .flatten()
                    .distinctBy { it.id.ifBlank { it.name.lowercase() } }
                    .sortedBy { it.name }
            }
        }

    suspend fun fetchTeamRoster(leagueSlug: String, teamId: String, fallbackName: String = "", fallbackLogo: String = ""): Result<FootballTeamRoster> =
        withContext(Dispatchers.IO) {
            runCatching {
                var safeLeague = leagueSlug.ifBlank { "eng.1" }
                var prefetchedTeamBody: String? = null
                if (safeLeague.startsWith("league.") || safeLeague == ALL_LEAGUES_SLUG || safeLeague == "world") {
                    prefetchedTeamBody = runCatching {
                        fetchHttpsJson("https://site.api.espn.com/apis/site/v2/sports/soccer/all/teams/$teamId")
                    }.getOrNull()
                    val resolvedDefaultSlug = prefetchedTeamBody?.let {
                        runCatching {
                            JSONObject(it).optJSONObject("team")
                                ?.optJSONObject("defaultLeague")
                                ?.optCleanString("slug")
                        }.getOrNull()
                    }.orEmpty()
                    if (resolvedDefaultSlug.isNotBlank()) {
                        safeLeague = resolvedDefaultSlug
                    } else {
                        safeLeague = "eng.1"
                    }
                }

                val (fetchedTeamBody, rosterBody, scheduleBody) = supervisorScope {
                    val tJob = async {
                        prefetchedTeamBody
                            ?: runCatching { fetchHttpsJson("https://site.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/teams/$teamId") }.getOrNull()
                            ?: runCatching { fetchHttpsJson("https://site.api.espn.com/apis/site/v2/sports/soccer/all/teams/$teamId") }.getOrNull()
                    }
                    val rJob = async {
                        runCatching { fetchHttpsJson("https://site.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/teams/$teamId/roster?enable=stats") }.getOrNull()
                            ?: runCatching { fetchHttpsJson("https://site.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/teams/$teamId/roster") }.getOrNull()
                    }
                    val sJob = async { runCatching { fetchHttpsJson("https://site.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/teams/$teamId/schedule") }.getOrNull() }
                    Triple(tJob.await(), rJob.await(), sJob.await())
                }
                val teamBody = fetchedTeamBody
                val combinedSource = rosterBody ?: teamBody
                    ?: throw IllegalStateException("টিম ও স্কোয়াডের তথ্য পাওয়া যায়নি।")
                parseTeamRosterJson(
                    rosterJsonStr = combinedSource,
                    teamJsonStr = teamBody,
                    leagueSlug = safeLeague,
                    teamId = teamId,
                    fallbackName = fallbackName,
                    fallbackLogo = fallbackLogo,
                    scheduleJsonStr = scheduleBody
                )
            }
        }

    suspend fun searchPlayers(query: String): Result<List<PlayerSearchResult>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanQuery = query.trim()
                if (cleanQuery.length < 2) return@runCatching emptyList()
                val encoded = URLEncoder.encode(cleanQuery, StandardCharsets.UTF_8.name())
                val wikiQueryEncoded = URLEncoder.encode("$cleanQuery football", StandardCharsets.UTF_8.name())

                val (espnBody, wikiBody) = supervisorScope {
                    val espnJob = async {
                        fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/search?query=$encoded&limit=25&type=player")
                    }
                    val wikiJob = async {
                        fetchHttpsJson("https://en.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch=$wikiQueryEncoded&gsrlimit=8&prop=pageimages|description&piprop=thumbnail&pithumbsize=320&format=json&formatversion=2")
                    }
                    espnJob.await() to wikiJob.await()
                }

                val espnResults = espnBody?.let { runCatching { parsePlayerSearchJson(it) }.getOrNull() }.orEmpty()
                val wikiResults = wikiBody?.let { runCatching { parseWikipediaSearchJson(it) }.getOrNull() }.orEmpty()

                val wikiPhotoByName = wikiResults.associate {
                    it.fullName.lowercase() to it.headshotUrl
                }
                val enrichedEspn = espnResults.map { item ->
                    val wikiImg = wikiPhotoByName[item.fullName.lowercase()].orEmpty()
                    val fallback = wikiImg.ifBlank { item.fallbackHeadshotUrl }
                    item.copy(fallbackHeadshotUrl = fallback)
                }

                val seenNames = enrichedEspn.map { it.fullName.lowercase() }.toMutableSet()
                val merged = enrichedEspn.toMutableList()
                for (wItem in wikiResults) {
                    val key = wItem.fullName.lowercase()
                    if (seenNames.add(key)) {
                        merged.add(wItem)
                    }
                }
                merged.take(25)
            }
        }

    suspend fun fetchPlayerDetail(
        athleteId: String,
        leagueSlug: String,
        seedName: String = "",
        seedPhoto: String = "",
        seedPosition: String = "",
        seedJersey: String = "",
        seedTeamName: String = "",
        seedTeamLogo: String = "",
        seedRating: String = "",
        seedMatchStats: List<PlayerStatBox> = emptyList()
    ): Result<FootballPlayerDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val safeLeague = leagueSlug.ifBlank { "eng.1" }
            val isWikiOnly = athleteId.startsWith("wiki:")
            val wikiSeedHint = if (isWikiOnly) athleteId.removePrefix("wiki:") else seedName

            val (espnTriple, initialWiki) = supervisorScope {
                val espnJob = async {
                    if (isWikiOnly || athleteId.isBlank()) {
                        Triple(null, null, null)
                    } else {
                        val common = runCatching {
                            fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/athletes/$athleteId")
                                ?: fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/$safeLeague/athletes/$athleteId")
                        }.getOrNull()
                        val resolvedLeague = extractLeagueSlugFromCommon(common) ?: safeLeague
                        val overview = runCatching {
                            fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/athletes/$athleteId/overview")
                                ?: fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/$resolvedLeague/athletes/$athleteId/overview")
                        }.getOrNull()
                        val statsOnly = if (overview == null) {
                            runCatching {
                                fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/athletes/$athleteId/stats")
                            }.getOrNull()
                        } else null
                        Triple(common, overview, statsOnly)
                    }
                }
                val wikiJob = async {
                    if (wikiSeedHint.isNotBlank()) runCatching { fetchWikipediaPlayerBundle(wikiSeedHint) }.getOrNull() else null
                }
                espnJob.await() to wikiJob.await()
            }

            val commonBody = espnTriple.first
            val overviewBody = espnTriple.second
            val statsBody = espnTriple.third

            val baseDetail = if (commonBody == null && overviewBody == null && statsBody == null) {
                FootballPlayerDetail(
                    athleteId = athleteId,
                    leagueSlug = safeLeague,
                    fullName = wikiSeedHint.ifBlank { seedName },
                    displayName = wikiSeedHint.ifBlank { seedName },
                    jersey = seedJersey,
                    position = seedPosition,
                    headshotUrl = AppSecurityGuard.sanitizeHttpsUrl(seedPhoto).orEmpty()
                        .ifBlank { AppSecurityGuard.sanitizeHttpsUrl(buildPlayerHeadshotFallback(athleteId)).orEmpty() },
                    fallbackHeadshotUrl = AppSecurityGuard.sanitizeHttpsUrl(buildPlayerCombinerHeadshot(athleteId)).orEmpty(),
                    rating = seedRating,
                    ratingLabel = if (seedMatchStats.isNotEmpty() && seedRating.isNotBlank()) "ম্যাচ রেটিং" else "রেটিং",
                    teamName = seedTeamName,
                    teamLogoUrl = seedTeamLogo,
                    matchStats = seedMatchStats
                )
            } else {
                parsePlayerDetailJson(
                    commonJsonStr = commonBody,
                    overviewJsonStr = overviewBody ?: statsBody,
                    athleteId = athleteId,
                    leagueSlug = safeLeague,
                    seedName = seedName,
                    seedPhoto = seedPhoto,
                    seedPosition = seedPosition,
                    seedJersey = seedJersey,
                    seedTeamName = seedTeamName,
                    seedTeamLogo = seedTeamLogo,
                    seedRating = seedRating,
                    seedMatchStats = seedMatchStats
                )
            }

            val finalWiki = initialWiki ?: baseDetail.fullName.takeIf { it.isNotBlank() }?.let {
                runCatching { fetchWikipediaPlayerBundle(it) }.getOrNull()
            }

            val wikiPhoto = finalWiki?.photoUrl.orEmpty()
            val espnHadExplicitPhoto = commonBody?.let { raw ->
                runCatching {
                    val obj = JSONObject(raw)
                    val ath = obj.optJSONObject("athlete") ?: obj
                    ath.optJSONObject("headshot")?.optString("href").orEmpty().isNotBlank()
                }.getOrDefault(false)
            } ?: false

            val primaryPhoto: String
            val fallbackPhoto: String
            if (espnHadExplicitPhoto && baseDetail.headshotUrl.isNotBlank()) {
                primaryPhoto = baseDetail.headshotUrl
                fallbackPhoto = wikiPhoto.ifBlank { baseDetail.fallbackHeadshotUrl }
            } else if (wikiPhoto.isNotBlank()) {
                primaryPhoto = wikiPhoto
                fallbackPhoto = baseDetail.headshotUrl.ifBlank { baseDetail.fallbackHeadshotUrl }
            } else {
                primaryPhoto = baseDetail.headshotUrl.ifBlank { AppSecurityGuard.sanitizeHttpsUrl(seedPhoto).orEmpty() }
                fallbackPhoto = baseDetail.fallbackHeadshotUrl.ifBlank { AppSecurityGuard.sanitizeHttpsUrl(seedPhoto).orEmpty() }
            }

            val mergedAchievements = (baseDetail.achievements + finalWiki?.achievements.orEmpty())
                .distinctBy { "${it.category.lowercase()}_${it.title.lowercase()}" }

            val finalRating: String
            val finalRatingLabel: String
            if (baseDetail.rating.isNotBlank()) {
                finalRating = baseDetail.rating
                finalRatingLabel = baseDetail.ratingLabel
            } else {
                val careerIdx = computeCareerHonoursRating(
                    achievementsCount = mergedAchievements.size,
                    hasInternationalCap = mergedAchievements.any { "আন্তর্জাতিক" in it.category }
                )
                if (careerIdx.isNotBlank()) {
                    finalRating = careerIdx
                    finalRatingLabel = "ক্যারিয়ার রেটিং"
                } else {
                    finalRating = ""
                    finalRatingLabel = "রেটিং"
                }
            }

            val mergedBio = if (baseDetail.bioItems.isNotEmpty() || finalWiki == null) {
                baseDetail.bioItems
            } else {
                buildList {
                    if (baseDetail.position.isNotBlank()) add(PlayerStatBox("পজিশন", baseDetail.position))
                    if (baseDetail.teamName.isNotBlank()) add(PlayerStatBox("দল", baseDetail.teamName))
                }
            }

            baseDetail.copy(
                headshotUrl = primaryPhoto,
                fallbackHeadshotUrl = if (fallbackPhoto != primaryPhoto) fallbackPhoto else "",
                rating = finalRating,
                ratingLabel = finalRatingLabel,
                careerSummary = finalWiki?.summary.orEmpty(),
                achievements = mergedAchievements,
                bioItems = mergedBio
            )
        }
    }

    private fun extractLeagueSlugFromCommon(commonJson: String?): String? {
        if (commonJson.isNullOrBlank()) return null
        return runCatching {
            val root = JSONObject(commonJson)
            val ath = root.optJSONObject("athlete") ?: root
            ath.optJSONObject("league")?.optString("slug")?.takeIf { it.isNotBlank() }
                ?: ath.optJSONObject("team")?.optJSONObject("defaultLeague")?.optString("slug")?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    private data class WikiPlayerBundle(
        val photoUrl: String = "",
        val summary: String = "",
        val achievements: List<PlayerAchievementItem> = emptyList()
    )

    private suspend fun fetchWikipediaPlayerBundle(playerName: String): WikiPlayerBundle? {
        val clean = playerName.trim()
        if (clean.length < 2) return null

        // Resolve canonical page title via Wikipedia search so accents/short names resolve cleanly
        val query = if (clean.contains(" ")) clean else "$clean footballer"
        val searchEncoded = URLEncoder.encode("$query footballer", StandardCharsets.UTF_8.name())
        val fallbackSearchEncoded = URLEncoder.encode(clean, StandardCharsets.UTF_8.name())
        val searchJson = fetchHttpsJson(
            "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=$searchEncoded&srlimit=3&format=json&formatversion=2"
        ) ?: fetchHttpsJson(
            "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=$fallbackSearchEncoded&srlimit=3&format=json&formatversion=2"
        )

        val resolvedTitle = searchJson?.let { raw ->
            runCatching {
                val arr = JSONObject(raw).optJSONObject("query")?.optJSONArray("search")
                if (arr != null && arr.length() > 0) {
                    val items = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
                    val footballMatch = items.firstOrNull { item ->
                        val snip = item.optString("snippet").lowercase()
                        "football" in snip || "soccer" in snip || "goalkeeper" in snip || "midfielder" in snip || "forward" in snip || "defender" in snip
                    }
                    (footballMatch ?: items.firstOrNull())?.optString("title").orEmpty()
                } else ""
            }.getOrDefault("")
        }?.ifBlank { clean } ?: clean

        val titleSlug = URLEncoder.encode(resolvedTitle.replace(' ', '_'), StandardCharsets.UTF_8.name())
        val titleQuery = URLEncoder.encode(resolvedTitle, StandardCharsets.UTF_8.name())

        val (summaryBody, sectionsBody) = supervisorScope {
            val sJob = async { fetchHttpsJson("https://en.wikipedia.org/api/rest_v1/page/summary/$titleSlug") }
            val secJob = async {
                fetchHttpsJson("https://en.wikipedia.org/w/api.php?action=parse&page=$titleQuery&prop=sections&format=json&formatversion=2")
            }
            sJob.await() to secJob.await()
        }

        var photoUrl = ""
        var summaryText = ""
        if (summaryBody != null) {
            runCatching {
                val obj = JSONObject(summaryBody)
                val rawThumb = obj.optJSONObject("thumbnail")?.optString("source").orEmpty()
                    .ifBlank { obj.optJSONObject("originalimage")?.optString("source").orEmpty() }
                photoUrl = AppSecurityGuard.sanitizeHttpsUrl(rawThumb).orEmpty()
                summaryText = obj.optString("extract").trim()
            }
        }

        val honoursIdx = sectionsBody?.let { raw ->
            runCatching {
                val secs = JSONObject(raw).optJSONObject("parse")?.optJSONArray("sections")
                var foundIdx: String? = null
                if (secs != null) {
                    for (i in 0 until secs.length()) {
                        val s = secs.optJSONObject(i) ?: continue
                        val line = s.optString("line").lowercase()
                        if (line.contains("honour") || line.contains("honor") || line.contains("achievement") || line.contains("awards")) {
                            foundIdx = s.optString("index")
                            break
                        }
                    }
                }
                foundIdx
            }.getOrNull()
        }

        val achievements = if (!honoursIdx.isNullOrBlank()) {
            val wtJson = fetchHttpsJson(
                "https://en.wikipedia.org/w/api.php?action=parse&page=$titleQuery&section=$honoursIdx&prop=wikitext&format=json&formatversion=2"
            )
            wtJson?.let { raw ->
                runCatching {
                    val wt = JSONObject(raw).optJSONObject("parse")?.optString("wikitext").orEmpty()
                    parseWikipediaHonoursWikitext(wt)
                }.getOrDefault(emptyList())
            }.orEmpty()
        } else {
            emptyList()
        }

        return WikiPlayerBundle(
            photoUrl = photoUrl,
            summary = summaryText,
            achievements = achievements
        )
    }

    private fun fetchHttpsJson(rawUrl: String): String? {
        val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(rawUrl) ?: return null
        val request = Request.Builder()
            .url(safeUrl)
            .header("Accept", "application/json")
            .header("User-Agent", userAgentForUrl(safeUrl))
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (response.code == 403 || response.code == 429 || response.code >= 500) {
                throw java.io.IOException("HTTP ${response.code}: সার্ভার থেকে তথ্য পাওয়া যায়নি।")
            }
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }

    private fun stateSortOrder(state: MatchState): Int = when (state) {
        MatchState.LIVE -> 0
        MatchState.UPCOMING -> 1
        MatchState.FINISHED -> 2
    }

    private fun JSONObject.optCleanString(key: String): String {
        if (!has(key) || isNull(key)) return ""
        val value = optString(key, "").trim()
        return if (value.equals("null", ignoreCase = true)) "" else value
    }

    private fun extractScoreText(competitorObj: JSONObject): String {
        val raw = competitorObj.optCleanString("score")
        if (raw.isNotBlank() && !raw.startsWith("{")) return raw
        return competitorObj.optJSONObject("score")?.optCleanString("displayValue").orEmpty()
    }

    private fun formatSeasonSlugTitle(slug: String): String {
        if (slug.isBlank()) return ""
        val withoutYear = slug.replace(Regex("^\\d{4}(?:-\\d{2})?-"), "")
            .replace("---", " • ")
            .replace("-", " ")
            .trim()
        if (withoutYear.isBlank()) return ""
        return withoutYear.split(" ").filter { it.isNotBlank() }.joinToString(" ") { word ->
            word.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase(Locale.US) else ch.toString() }
        }
    }

    private fun inferGroupFromSlugOrName(slugOrName: String): CompetitionGroup {
        val lower = slugOrName.lowercase()
        return when {
            "friendly" in lower || "international" in lower || "world cup" in lower ||
                "nations" in lower || "copa america" in lower || "euro" in lower ||
                "afcon" in lower || "asian cup" in lower || "qualif" in lower -> CompetitionGroup.NATIONAL
            "cup" in lower || "champions" in lower || "europa" in lower ||
                "conference" in lower || "libertadores" in lower || "playoff" in lower ||
                "pokal" in lower || "copa" in lower || "trophy" in lower -> CompetitionGroup.CUPS
            else -> CompetitionGroup.CLUB_LEAGUES
        }
    }

    internal fun parseAllScoreboardJson(jsonStr: String): List<FootballMatch> {
        val root = JSONObject(jsonStr)
        val events = root.optJSONArray("events") ?: return emptyList()
        val matches = mutableListOf<FootballMatch>()

        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            val matchId = ev.optCleanString("id")
            if (matchId.isEmpty()) continue
            val dateIso = ev.optCleanString("date")
            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue

            val uid = ev.optCleanString("uid")
            val espnLeagueId = Regex("~l:(\\d+)").find(uid)?.groupValues?.getOrNull(1).orEmpty()
            val mappedSlug = espnLeagueIdToSlug[espnLeagueId]
            val curatedLeague = mappedSlug?.let { slug -> curatedLeagues.firstOrNull { it.slug == slug } }

            val seasonSlug = ev.optJSONObject("season")?.optCleanString("slug").orEmpty()
            val leagueSlug = curatedLeague?.slug ?: (if (espnLeagueId.isNotBlank()) "league.$espnLeagueId" else "world")
            val leagueName = curatedLeague?.name
                ?: formatSeasonSlugTitle(seasonSlug).ifBlank { "আন্তর্জাতিক ও ক্লাব ফুটবল" }
            val leagueLogoUrl = if (espnLeagueId.isNotBlank()) {
                AppSecurityGuard.sanitizeHttpsUrl("https://a.espncdn.com/i/leaguelogos/soccer/500/$espnLeagueId.png").orEmpty()
            } else {
                ""
            }
            val compGroup = curatedLeague?.group ?: inferGroupFromSlugOrName("$seasonSlug $leagueName")

            val match = parseCompetitionToMatch(
                matchId = matchId,
                dateIso = dateIso,
                comp = comp,
                leagueSlug = leagueSlug,
                leagueName = leagueName,
                leagueLogoUrl = leagueLogoUrl,
                competitionGroup = compGroup
            )
            if (match != null) matches.add(match)
        }
        return matches
    }

    internal fun parseScoreboardJson(jsonStr: String, leagueSlug: String): List<FootballMatch> {
        val root = JSONObject(jsonStr)
        val leaguesArr = root.optJSONArray("leagues")
        val leagueObj = leaguesArr?.optJSONObject(0)
        val curatedLeague = curatedLeagues.firstOrNull { it.slug == leagueSlug }
        val leagueName = leagueObj?.optCleanString("name")?.takeIf { it.isNotBlank() }
            ?: curatedLeague?.name
            ?: leagueSlug
        val leagueLogoUrl = leagueObj?.optJSONArray("logos")?.optJSONObject(0)?.optCleanString("href").orEmpty()
            .let { AppSecurityGuard.sanitizeHttpsUrl(it).orEmpty() }
        val compGroup = curatedLeague?.group ?: CompetitionGroup.CLUB_LEAGUES

        val events = root.optJSONArray("events") ?: return emptyList()
        val matches = mutableListOf<FootballMatch>()

        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            val matchId = ev.optCleanString("id")
            if (matchId.isEmpty()) continue
            val dateIso = ev.optCleanString("date")
            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
            val match = parseCompetitionToMatch(
                matchId = matchId,
                dateIso = dateIso,
                comp = comp,
                leagueSlug = leagueSlug,
                leagueName = leagueName,
                leagueLogoUrl = leagueLogoUrl,
                competitionGroup = compGroup
            )
            if (match != null) matches.add(match)
        }
        return matches
    }

    private fun parseCompetitionToMatch(
        matchId: String,
        dateIso: String,
        comp: JSONObject,
        leagueSlug: String,
        leagueName: String,
        leagueLogoUrl: String,
        competitionGroup: CompetitionGroup
    ): FootballMatch? {
        val competitors = comp.optJSONArray("competitors") ?: return null
        if (competitors.length() < 2) return null

        var home = FootballTeamInfo()
        var away = FootballTeamInfo()

        for (j in 0 until competitors.length()) {
            val c = competitors.optJSONObject(j) ?: continue
            val teamObj = c.optJSONObject("team") ?: JSONObject()
            val rawLogo = teamObj.optCleanString("logo").ifBlank {
                teamObj.optJSONArray("logos")?.optJSONObject(0)?.optCleanString("href").orEmpty()
            }
            val safeLogo = AppSecurityGuard.sanitizeHttpsUrl(rawLogo).orEmpty()
            val info = FootballTeamInfo(
                id = teamObj.optCleanString("id").ifBlank { c.optCleanString("id") },
                name = teamObj.optCleanString("displayName").ifBlank { teamObj.optCleanString("name").ifBlank { "Team" } },
                shortName = teamObj.optCleanString("shortDisplayName").ifBlank {
                    teamObj.optCleanString("abbreviation").ifBlank { teamObj.optCleanString("displayName") }
                },
                logoUrl = safeLogo,
                score = extractScoreText(c),
                winner = c.optBoolean("winner", false),
                recentForm = c.optCleanString("form")
            )
            if (c.optString("homeAway") == "away") {
                away = info
            } else if (home.name.isEmpty()) {
                home = info
            } else {
                away = info
            }
        }

        val statusObj = comp.optJSONObject("status")
        val statusType = statusObj?.optJSONObject("type")
        val stateCode = statusType?.optString("state")?.lowercase().orEmpty()
        val matchState = when (stateCode) {
            "in" -> MatchState.LIVE
            "post" -> MatchState.FINISHED
            else -> MatchState.UPCOMING
        }
        val displayClock = statusObj?.optString("displayClock").orEmpty().trim()
        val shortDetail = statusType?.optString("shortDetail")
            ?.takeIf { it.isNotBlank() }
            ?: statusType?.optString("description").orEmpty()

        val venueObj = comp.optJSONObject("venue")
        val venueName = venueObj?.optString("fullName").orEmpty()
        val venueCity = venueObj?.optJSONObject("address")?.optString("city").orEmpty()

        val broadcasts = comp.optJSONArray("broadcasts")
        val broadcastNames = mutableListOf<String>()
        if (broadcasts != null) {
            for (b in 0 until broadcasts.length()) {
                val bObj = broadcasts.optJSONObject(b) ?: continue
                val namesArr = bObj.optJSONArray("names")
                if (namesArr != null) {
                    for (n in 0 until namesArr.length()) {
                        namesArr.optString(n).takeIf { it.isNotBlank() }?.let { broadcastNames.add(it) }
                    }
                }
            }
        }

        val scorers = mutableListOf<MatchScorerPreview>()
        val detailsArr = comp.optJSONArray("details")
        if (detailsArr != null) {
            for (d in 0 until detailsArr.length()) {
                val dObj = detailsArr.optJSONObject(d) ?: continue
                val isGoal = dObj.optBoolean("scoringPlay", false)
                val isRed = dObj.optBoolean("redCard", false)
                if (!isGoal && !isRed) continue
                val clockStr = dObj.optJSONObject("clock")?.optString("displayValue").orEmpty()
                val teamId = dObj.optJSONObject("team")?.optString("id").orEmpty()
                val athleteObj = dObj.optJSONArray("athletesInvolved")?.optJSONObject(0)
                val athleteId = athleteObj?.optString("id").orEmpty()
                val athleteName = athleteObj?.optString("shortName")
                    ?.ifBlank { athleteObj.optString("displayName") }
                    .orEmpty()
                val photo = extractAthletePhoto(athleteObj, athleteId)
                val fallbackPhoto = AppSecurityGuard.sanitizeHttpsUrl(buildPlayerCombinerHeadshot(athleteId)).orEmpty()
                if (athleteName.isNotBlank()) {
                    scorers.add(
                        MatchScorerPreview(
                            playerName = athleteName,
                            playerId = athleteId,
                            playerPhotoUrl = photo,
                            fallbackPhotoUrl = fallbackPhoto,
                            clock = clockStr,
                            teamId = teamId,
                            isOwnGoal = dObj.optBoolean("ownGoal", false),
                            isPenalty = dObj.optBoolean("penaltyKick", false),
                            isRedCard = isRed && !isGoal
                        )
                    )
                }
            }
        }

        val effectiveDateIso = dateIso.ifBlank { comp.optString("date", "").trim() }
        val epochMs = parseIsoEpoch(effectiveDateIso)
        val kickoffLabel = formatLocalKickoff(epochMs)
        val dateLabel = formatLocalDate(epochMs)

        return FootballMatch(
            id = matchId,
            leagueSlug = leagueSlug,
            leagueName = leagueName,
            leagueLogoUrl = leagueLogoUrl,
            competitionGroup = competitionGroup,
            startTimeIso = effectiveDateIso,
            localKickoffLabel = kickoffLabel,
            localDateLabel = dateLabel,
            matchState = matchState,
            statusDetail = shortDetail,
            displayClock = displayClock,
            homeTeam = home,
            awayTeam = away,
            venueName = venueName,
            venueCity = venueCity,
            broadcastLabel = broadcastNames.distinct().take(2).joinToString(", "),
            scorers = scorers,
            sortEpochMs = epochMs
        )
    }

    internal fun parseMatchSummaryJson(
        jsonStr: String,
        leagueSlug: String,
        fallbackMatch: FootballMatch
    ): FootballMatchSummary {
        val root = JSONObject(jsonStr)
        val header = root.optJSONObject("header")
        val comp = header?.optJSONArray("competitions")?.optJSONObject(0)
        val rawDateIso = comp?.optString("date")?.takeIf { it.isNotBlank() }
            ?: header?.optString("date")?.takeIf { it.isNotBlank() }
            ?: fallbackMatch.startTimeIso

        val refreshedMatch = if (comp != null) {
            val parsed = parseCompetitionToMatch(
                matchId = fallbackMatch.id,
                dateIso = rawDateIso,
                comp = comp,
                leagueSlug = leagueSlug,
                leagueName = header.optJSONObject("league")?.optString("name")
                    ?.takeIf { it.isNotBlank() } ?: fallbackMatch.leagueName,
                leagueLogoUrl = fallbackMatch.leagueLogoUrl,
                competitionGroup = fallbackMatch.competitionGroup
            )
            parsed?.copy(
                startTimeIso = parsed.startTimeIso.ifBlank { fallbackMatch.startTimeIso },
                localKickoffLabel = parsed.localKickoffLabel.ifBlank { fallbackMatch.localKickoffLabel },
                localDateLabel = parsed.localDateLabel.ifBlank { fallbackMatch.localDateLabel },
                broadcastLabel = parsed.broadcastLabel.ifBlank { fallbackMatch.broadcastLabel },
                homeTeam = parsed.homeTeam.copy(
                    recentForm = parsed.homeTeam.recentForm.ifBlank { fallbackMatch.homeTeam.recentForm }
                ),
                awayTeam = parsed.awayTeam.copy(
                    recentForm = parsed.awayTeam.recentForm.ifBlank { fallbackMatch.awayTeam.recentForm }
                )
            ) ?: fallbackMatch
        } else {
            fallbackMatch
        }

        val statsList = parseStatsFromBoxscore(root, refreshedMatch.homeTeam.id, refreshedMatch.awayTeam.id)
        val timeline = parseTimelineEvents(root, refreshedMatch)
        val lineups = parseRosters(root, refreshedMatch.matchState)
        val h2h = parseHeadToHead(root)

        val gameInfo = root.optJSONObject("gameInfo")
        val venueName = gameInfo?.optJSONObject("venue")?.optString("fullName")?.takeIf { it.isNotBlank() }
            ?: refreshedMatch.venueName
        val venueCity = gameInfo?.optJSONObject("venue")?.optJSONObject("address")?.optString("city")
            ?.takeIf { it.isNotBlank() } ?: refreshedMatch.venueCity
        val attendanceInt = gameInfo?.optInt("attendance", 0) ?: 0
        val attendanceLabel = if (attendanceInt > 0) "%,d".format(Locale.US, attendanceInt) else ""
        val refName = gameInfo?.optJSONArray("officials")?.optJSONObject(0)?.optString("displayName").orEmpty()

        return FootballMatchSummary(
            match = refreshedMatch.copy(venueName = venueName, venueCity = venueCity),
            stats = statsList,
            timeline = timeline,
            lineups = lineups,
            headToHead = h2h,
            attendance = attendanceLabel,
            refereeName = refName,
            isPartialFallback = false
        )
    }

    private fun parseStatsFromBoxscore(
        root: JSONObject,
        homeTeamId: String,
        awayTeamId: String
    ): List<MatchStatItem> {
        val teams = root.optJSONObject("boxscore")?.optJSONArray("teams") ?: return emptyList()
        if (teams.length() < 2) return emptyList()

        val teamStatsMap = mutableMapOf<String, Map<String, Pair<String, Double>>>()
        var firstId = ""
        var secondId = ""

        for (i in 0 until teams.length()) {
            val tObj = teams.optJSONObject(i) ?: continue
            val tId = tObj.optJSONObject("team")?.optString("id").orEmpty()
            if (i == 0) firstId = tId else secondId = tId
            val statsArr = tObj.optJSONArray("statistics") ?: JSONArray()
            val map = linkedMapOf<String, Pair<String, Double>>()
            for (s in 0 until statsArr.length()) {
                val sObj = statsArr.optJSONObject(s) ?: continue
                val key = sObj.optString("name").ifBlank { sObj.optString("label") }
                val disp = sObj.optString("displayValue", "0")
                val num = disp.replace("%", "").trim().toDoubleOrNull() ?: 0.0
                if (key.isNotBlank()) map[key] = disp to num
            }
            teamStatsMap[tId] = map
        }

        val hStats = teamStatsMap[homeTeamId] ?: teamStatsMap[firstId] ?: return emptyList()
        val aStats = teamStatsMap[awayTeamId] ?: teamStatsMap[secondId] ?: return emptyList()

        val desiredStats = listOf(
            "possessionPct" to "বল দখল (%)",
            "totalShots" to "মোট শট",
            "shotsOnTarget" to "টার্গেটে শট",
            "wonCorners" to "কর্নার কিক",
            "foulsCommitted" to "ফাউল",
            "offsides" to "অফসাইড",
            "yellowCards" to "হলুদ কার্ড",
            "redCards" to "লাল কার্ড",
            "saves" to "গোলকিপার সেভ",
            "passPct" to "পাস অ্যাকুরেসি (%)"
        )

        val result = mutableListOf<MatchStatItem>()
        for ((key, bnLabel) in desiredStats) {
            val hPair = hStats[key]
            val aPair = aStats[key]
            if (hPair == null && aPair == null) continue
            val hVal = hPair?.first ?: "0"
            val aVal = aPair?.first ?: "0"
            val hNum = hPair?.second ?: 0.0
            val aNum = aPair?.second ?: 0.0
            val total = hNum + aNum
            val frac = if (total > 0.0) (hNum / total).toFloat().coerceIn(0.05f, 0.95f) else 0.5f
            result.add(MatchStatItem(bnLabel, hVal, aVal, frac))
        }
        return result
    }

    private fun parseTimelineEvents(root: JSONObject, match: FootballMatch): List<MatchTimelineEvent> {
        val eventsArr = root.optJSONArray("keyEvents") ?: return emptyList()
        val list = mutableListOf<MatchTimelineEvent>()
        for (i in 0 until eventsArr.length()) {
            val ev = eventsArr.optJSONObject(i) ?: continue
            val clock = ev.optJSONObject("clock")?.optString("displayValue").orEmpty()
            val typeObj = ev.optJSONObject("type")
            val typeText = typeObj?.optString("text").orEmpty()
            val lowerType = typeText.lowercase()
            val teamObj = ev.optJSONObject("team")
            val teamId = teamObj?.optString("id").orEmpty()
            val teamName = teamObj?.optString("displayName").orEmpty()
            val participants = ev.optJSONArray("participants")
            val athlete1 = participants?.optJSONObject(0)?.optJSONObject("athlete")
            val athlete2 = participants?.optJSONObject(1)?.optJSONObject("athlete")
            val p1 = athlete1?.optString("displayName").orEmpty()
            val p1Id = athlete1?.optString("id").orEmpty()
            val p1Photo = extractAthletePhoto(athlete1, p1Id)
            val p2 = athlete2?.optString("displayName").orEmpty()

            val isGoal = ev.optBoolean("scoringPlay", false) || "goal" in lowerType
            val isRed = ev.optBoolean("redCard", false) || "red card" in lowerType
            val isYellow = ev.optBoolean("yellowCard", false) || "yellow card" in lowerType
            val isSub = "substitution" in lowerType

            val kind = when {
                isGoal -> "goal"
                isRed -> "red_card"
                isYellow -> "yellow_card"
                isSub -> "substitution"
                else -> "other"
            }

            if (kind == "other" && clock.isBlank()) continue

            val primary = when {
                isGoal && p1.isNotBlank() -> "$p1 ($typeText)"
                isSub && p1.isNotBlank() && p2.isNotBlank() -> "আউট: $p2 → ইন: $p1"
                p1.isNotBlank() -> "$p1 • $typeText"
                else -> ev.optString("shortText").ifBlank { ev.optString("text", typeText) }
            }
            val secondary = if (isGoal && p2.isNotBlank()) "অ্যাসিস্ট: $p2" else ev.optString("text").takeIf { it != primary }.orEmpty()

            list.add(
                MatchTimelineEvent(
                    id = ev.optString("id", "ev_$i"),
                    clock = clock.ifBlank { "•" },
                    teamId = teamId,
                    teamName = teamName.ifBlank {
                        when (teamId) {
                            match.homeTeam.id -> match.homeTeam.shortName
                            match.awayTeam.id -> match.awayTeam.shortName
                            else -> ""
                        }
                    },
                    eventType = kind,
                    primaryText = primary,
                    secondaryText = secondary,
                    primaryPlayerId = p1Id,
                    primaryPlayerName = p1,
                    primaryPlayerPhotoUrl = p1Photo,
                    primaryPlayerFallbackPhotoUrl = AppSecurityGuard.sanitizeHttpsUrl(buildPlayerCombinerHeadshot(p1Id)).orEmpty()
                )
            )
        }
        return list
    }

    private fun parseRosters(root: JSONObject, matchState: MatchState = MatchState.LIVE): List<MatchLineupTeam> {
        val rostersArr = root.optJSONArray("rosters") ?: return emptyList()
        val result = mutableListOf<MatchLineupTeam>()
        for (i in 0 until rostersArr.length()) {
            val rObj = rostersArr.optJSONObject(i) ?: continue
            val teamObj = rObj.optJSONObject("team") ?: continue
            val teamId = teamObj.optString("id")
            val teamName = teamObj.optString("displayName").ifBlank { teamObj.optString("shortDisplayName", "Team") }
            val teamLogo = AppSecurityGuard.sanitizeHttpsUrl(
                teamObj.optString("logo").ifBlank { teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty() }
            ).orEmpty()
            val formation = rObj.optString("formation").ifBlank { "XI" }
            val playersArr = rObj.optJSONArray("roster") ?: JSONArray()
            val starters = mutableListOf<MatchLineupPlayer>()
            val subs = mutableListOf<MatchLineupPlayer>()

            for (p in 0 until playersArr.length()) {
                val pObj = playersArr.optJSONObject(p) ?: continue
                val athlete = pObj.optJSONObject("athlete") ?: continue
                val athleteId = athlete.optString("id").trim()
                val fullName = athlete.optString("displayName").ifBlank { athlete.optString("shortName", "") }
                val shortName = athlete.optString("shortName").ifBlank {
                    fullName.substringAfterLast(' ').ifBlank { fullName }
                }
                val posObj = pObj.optJSONObject("position")
                val statsArr = pObj.optJSONArray("stats") ?: JSONArray()
                val playerStatMap = mutableMapOf<String, String>()
                for (stIdx in 0 until statsArr.length()) {
                    val sObj = statsArr.optJSONObject(stIdx) ?: continue
                    val sName = sObj.optString("name").lowercase()
                    val sDisp = sObj.optString("displayValue", sObj.optString("value", "0"))
                    if (sName.isNotBlank()) playerStatMap[sName] = sDisp
                }

                val headshotUrl = extractAthletePhoto(athlete, athleteId)
                val fallbackHeadshotUrl = AppSecurityGuard.sanitizeHttpsUrl(buildPlayerCombinerHeadshot(athleteId)).orEmpty()
                val flagUrl = AppSecurityGuard.sanitizeHttpsUrl(
                    athlete.optJSONObject("flag")?.optString("href").orEmpty()
                ).orEmpty()

                val isStarter = pObj.optBoolean("starter", false)
                val subbedIn = pObj.optBoolean("subbedIn", false)
                val goals = playerStatMap["totalgoals"]?.toIntOrNull()
                    ?: playerStatMap["goals"]?.toIntOrNull() ?: 0
                val assists = playerStatMap["goalassists"]?.toIntOrNull()
                    ?: playerStatMap["assists"]?.toIntOrNull() ?: 0
                val yellowCards = playerStatMap["yellowcards"]?.toIntOrNull() ?: 0
                val redCards = playerStatMap["redcards"]?.toIntOrNull() ?: 0
                val shots = playerStatMap["totalshots"]?.toIntOrNull() ?: 0
                val shotsOnTarget = playerStatMap["shotsontarget"]?.toIntOrNull() ?: 0
                val saves = playerStatMap["saves"]?.toIntOrNull() ?: 0
                val explicitRating = playerStatMap["rating"]
                    ?: playerStatMap["matchrating"]
                    ?: playerStatMap["playerrating"]
                    ?: playerStatMap["overallrating"]
                    ?: ""
                val playedInMatch = matchState != MatchState.UPCOMING && (
                    isStarter || subbedIn || goals > 0 || assists > 0 || saves > 0 || shots > 0 ||
                        (playerStatMap["minutesplayed"]?.toIntOrNull() ?: 0) > 0 ||
                        (playerStatMap["appearances"]?.toIntOrNull() ?: 0) > 0
                    )
                val computedRating = computePerformanceRating(
                    explicitRating = explicitRating,
                    goals = goals,
                    assists = assists,
                    yellowCards = yellowCards,
                    redCards = redCards,
                    shots = shots,
                    shotsOnTarget = shotsOnTarget,
                    saves = saves,
                    isStarter = isStarter,
                    playedInMatch = playedInMatch,
                    subbedIn = subbedIn
                )

                val player = MatchLineupPlayer(
                    athleteId = athleteId,
                    name = fullName,
                    shortName = shortName,
                    jersey = pObj.optString("jersey", ""),
                    position = posObj?.optString("abbreviation").orEmpty(),
                    positionName = posObj?.optString("displayName").orEmpty(),
                    headshotUrl = headshotUrl,
                    fallbackHeadshotUrl = fallbackHeadshotUrl,
                    nationality = athlete.optString("citizenship", ""),
                    flagUrl = flagUrl,
                    formationPlace = pObj.optInt("formationPlace", 0),
                    isStarter = isStarter,
                    isCaptain = pObj.optBoolean("captain", false),
                    subbedInOut = when {
                        subbedIn -> "ইন"
                        pObj.optBoolean("subbedOut", false) -> "আউট"
                        else -> ""
                    },
                    goals = goals,
                    assists = assists,
                    yellowCards = yellowCards,
                    redCards = redCards,
                    shots = shots,
                    shotsOnTarget = shotsOnTarget,
                    saves = saves,
                    rating = computedRating
                )
                if (player.name.isNotBlank()) {
                    if (player.isStarter) starters.add(player) else subs.add(player)
                }
            }
            if (starters.isNotEmpty() || subs.isNotEmpty()) {
                result.add(
                    MatchLineupTeam(
                        teamId = teamId,
                        teamName = teamName,
                        teamLogoUrl = teamLogo,
                        formation = formation,
                        starters = starters.sortedBy { if (it.formationPlace > 0) it.formationPlace else 99 },
                        substitutes = subs
                    )
                )
            }
        }
        return result
    }

    private fun extractAthletePhoto(athleteObj: JSONObject?, athleteId: String): String {
        val explicitHref = athleteObj?.optJSONObject("headshot")?.optString("href").orEmpty()
            .ifBlank { athleteObj?.optJSONArray("images")?.optJSONObject(0)?.optString("url").orEmpty() }
        val safeExplicit = AppSecurityGuard.sanitizeHttpsUrl(explicitHref).orEmpty()
        if (safeExplicit.isNotEmpty()) return safeExplicit
        val fallback = buildPlayerHeadshotFallback(athleteId)
        return AppSecurityGuard.sanitizeHttpsUrl(fallback).orEmpty()
    }

    private fun parseHeadToHead(root: JSONObject): List<HeadToHeadGame> {
        val h2hArr = root.optJSONArray("headToHeadGames") ?: return emptyList()
        val items = mutableListOf<HeadToHeadGame>()
        for (i in 0 until h2hArr.length()) {
            val group = h2hArr.optJSONObject(i) ?: continue
            val events = group.optJSONArray("events") ?: continue
            for (e in 0 until events.length()) {
                val ev = events.optJSONObject(e) ?: continue
                val dateIso = ev.optString("gameDate", ev.optString("date", ""))
                val score = ev.optString("score", "")
                val homeName = ev.optString("homeTeamName", ev.optString("opponentName", ""))
                val awayName = ev.optString("awayTeamName", "")
                val leagueName = ev.optString("leagueName", "")
                val epoch = parseIsoEpoch(dateIso)
                val dateLabel = if (epoch > 0L) {
                    SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(epoch)
                } else {
                    dateIso.take(10)
                }
                if (score.isNotBlank() || homeName.isNotBlank()) {
                    items.add(
                        HeadToHeadGame(
                            dateLabel = dateLabel,
                            homeName = homeName,
                            awayName = awayName,
                            scoreLabel = score,
                            competition = leagueName
                        )
                    )
                }
            }
        }
        return items.take(10)
    }

    internal fun parseStandingsJson(jsonStr: String, leagueSlug: String): Pair<String, List<FootballStandingRow>> {
        val root = JSONObject(jsonStr)
        val leagueTitle = root.optString("name")
            .ifBlank { curatedLeagues.firstOrNull { it.slug == leagueSlug }?.name ?: leagueSlug }
        val children = root.optJSONArray("children")
        val standingsContainer = if (children != null && children.length() > 0) {
            children.optJSONObject(0)?.optJSONObject("standings")
        } else {
            root.optJSONObject("standings")
        }
        val entries = standingsContainer?.optJSONArray("entries") ?: return leagueTitle to emptyList()
        val rows = mutableListOf<FootballStandingRow>()

        for (i in 0 until entries.length()) {
            val entry = entries.optJSONObject(i) ?: continue
            val teamObj = entry.optJSONObject("team") ?: continue
            val logoUrl = teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
                .let { AppSecurityGuard.sanitizeHttpsUrl(it).orEmpty() }
            val note = entry.optJSONObject("note")?.optString("description").orEmpty()
            val statsArr = entry.optJSONArray("stats") ?: JSONArray()

            val statsByKey = mutableMapOf<String, Int>()
            for (s in 0 until statsArr.length()) {
                val st = statsArr.optJSONObject(s) ?: continue
                val key = st.optString("name").lowercase()
                val abbr = st.optString("abbreviation").lowercase()
                val valueInt = st.optDouble("value", Double.NaN).let {
                    if (it.isNaN()) st.optString("displayValue").toIntOrNull() ?: 0 else it.toInt()
                }
                if (key.isNotBlank()) statsByKey[key] = valueInt
                if (abbr.isNotBlank()) statsByKey[abbr] = valueInt
            }

            rows.add(
                FootballStandingRow(
                    rank = statsByKey["rank"] ?: (i + 1),
                    teamId = teamObj.optString("id"),
                    teamName = teamObj.optString("displayName").ifBlank { teamObj.optString("name", "Club") },
                    teamShortName = teamObj.optString("shortDisplayName").ifBlank { teamObj.optString("abbreviation") },
                    teamLogoUrl = logoUrl,
                    played = statsByKey["gamesplayed"] ?: statsByKey["gp"] ?: 0,
                    won = statsByKey["wins"] ?: statsByKey["w"] ?: 0,
                    drawn = statsByKey["ties"] ?: statsByKey["d"] ?: 0,
                    lost = statsByKey["losses"] ?: statsByKey["l"] ?: 0,
                    goalsFor = statsByKey["pointsfor"] ?: statsByKey["gf"] ?: 0,
                    goalsAgainst = statsByKey["pointsagainst"] ?: statsByKey["ga"] ?: 0,
                    goalDifference = statsByKey["pointdifferential"] ?: statsByKey["gd"] ?: 0,
                    points = statsByKey["points"] ?: statsByKey["p"] ?: statsByKey["pts"] ?: 0,
                    qualificationNote = note
                )
            )
        }
        return leagueTitle to rows.sortedBy { it.rank }
    }

    internal fun parseNewsJson(jsonStr: String): List<FootballNewsItem> {
        val root = JSONObject(jsonStr)
        val articles = root.optJSONArray("articles") ?: return emptyList()
        val list = mutableListOf<FootballNewsItem>()

        for (i in 0 until articles.length()) {
            val art = articles.optJSONObject(i) ?: continue
            val headline = art.optString("headline").trim()
            if (headline.isEmpty()) continue
            val description = art.optString("description").trim()
            val images = art.optJSONArray("images")
            val rawImg = images?.optJSONObject(0)?.optString("url").orEmpty()
            val safeImg = AppSecurityGuard.sanitizeHttpsUrl(rawImg).orEmpty()
            val webUrl = art.optJSONObject("links")?.optJSONObject("web")?.optString("href").orEmpty()
            val safeArticleUrl = AppSecurityGuard.sanitizeHttpsUrl(webUrl).orEmpty()
            val publishedIso = art.optString("published", "")
            val epoch = parseIsoEpoch(publishedIso)
            val publishedLabel = if (epoch > 0L) {
                SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(epoch)
            } else {
                ""
            }
            val byline = art.optString("byline").ifBlank { "ESPN Football" }

            list.add(
                FootballNewsItem(
                    id = art.optString("dataSourceIdentifier", "news_$i"),
                    headline = headline,
                    description = description,
                    imageUrl = safeImg,
                    articleUrl = safeArticleUrl,
                    publishedLabel = publishedLabel,
                    sourceLabel = byline
                )
            )
        }
        return list
    }

    internal fun parseTeamsDirectoryJson(
        jsonStr: String,
        leagueSlug: String,
        isNational: Boolean
    ): List<FootballTeamDirectoryItem> {
        val root = JSONObject(jsonStr)
        val sportLeague = root.optJSONArray("sports")
            ?.optJSONObject(0)
            ?.optJSONArray("leagues")
            ?.optJSONObject(0)
        val leagueName = sportLeague?.optString("name")?.takeIf { it.isNotBlank() }
            ?: curatedLeagues.firstOrNull { it.slug == leagueSlug }?.name
            ?: leagueSlug
        val teamsArr = sportLeague?.optJSONArray("teams") ?: root.optJSONArray("teams") ?: return emptyList()
        val list = mutableListOf<FootballTeamDirectoryItem>()

        for (i in 0 until teamsArr.length()) {
            val wrapper = teamsArr.optJSONObject(i) ?: continue
            val tObj = wrapper.optJSONObject("team") ?: wrapper
            val id = tObj.optString("id").trim()
            val name = tObj.optString("displayName").ifBlank { tObj.optString("name") }.trim()
            if (id.isEmpty() || name.isEmpty()) continue
            val logo = AppSecurityGuard.sanitizeHttpsUrl(
                tObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                    ?: tObj.optString("logo")
            ).orEmpty()
            list.add(
                FootballTeamDirectoryItem(
                    id = id,
                    name = name,
                    shortName = tObj.optString("shortDisplayName").ifBlank { name },
                    abbreviation = tObj.optString("abbreviation").orEmpty(),
                    logoUrl = logo,
                    leagueSlug = leagueSlug,
                    leagueName = leagueName,
                    isNationalTeam = isNational
                )
            )
        }
        return list
    }

    internal fun parseTeamRosterJson(
        rosterJsonStr: String,
        teamJsonStr: String?,
        leagueSlug: String,
        teamId: String,
        fallbackName: String = "",
        fallbackLogo: String = "",
        scheduleJsonStr: String? = null
    ): FootballTeamRoster {
        val rRoot = JSONObject(rosterJsonStr)
        val tRoot = teamJsonStr?.let { runCatching { JSONObject(it) }.getOrNull() }
        val teamObj = tRoot?.optJSONObject("team") ?: rRoot.optJSONObject("team") ?: JSONObject()

        val teamName = teamObj.optString("displayName")
            .ifBlank { teamObj.optString("name") }
            .ifBlank { fallbackName }
            .ifBlank { "Team" }
        val shortName = teamObj.optString("shortDisplayName").ifBlank { teamName }
        val logoUrl = AppSecurityGuard.sanitizeHttpsUrl(
            teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                ?: teamObj.optString("logo")
        ).orEmpty().ifBlank { fallbackLogo }

        val recordSummary = teamObj.optJSONObject("record")
            ?.optJSONArray("items")
            ?.optJSONObject(0)
            ?.optString("summary")
            .orEmpty()
        val standingSummary = teamObj.optString("standingSummary").orEmpty()
        val venueName = teamObj.optJSONObject("franchise")?.optJSONObject("venue")?.optString("fullName")
            .orEmpty()
        val nextEventObj = teamObj.optJSONArray("nextEvent")?.optJSONObject(0)
        val nextEventName = nextEventObj?.optString("shortName").orEmpty()
        val nextEventEpoch = parseIsoEpoch(nextEventObj?.optString("date").orEmpty())
        val nextEventWhen = formatLocalKickoff(nextEventEpoch)
        val nextMatchLabel = if (nextEventName.isNotBlank() && nextEventWhen.isNotBlank()) {
            "$nextEventName • $nextEventWhen"
        } else {
            nextEventName
        }

        val scheduleMatches = parseTeamScheduleJson(scheduleJsonStr)

        val players = mutableListOf<SquadPlayerItem>()
        val athletesArr = rRoot.optJSONArray("athletes") ?: JSONArray()
        for (i in 0 until athletesArr.length()) {
            val node = athletesArr.optJSONObject(i) ?: continue
            // ESPN roster sometimes groups by position (`items`) or lists athletes flatly
            val nestedItems = node.optJSONArray("items")
            if (nestedItems != null) {
                val groupTitle = node.optString("position", "")
                for (j in 0 until nestedItems.length()) {
                    val pObj = nestedItems.optJSONObject(j) ?: continue
                    parseSquadPlayer(pObj, groupTitle)?.let { players.add(it) }
                }
            } else {
                parseSquadPlayer(node, "")?.let { players.add(it) }
            }
        }

        val curatedLeague = curatedLeagues.firstOrNull { it.slug == leagueSlug }
        return FootballTeamRoster(
            teamId = teamId,
            teamName = teamName,
            shortName = shortName,
            logoUrl = logoUrl,
            leagueSlug = leagueSlug,
            leagueName = curatedLeague?.name ?: leagueSlug,
            isNationalTeam = curatedLeague?.group == CompetitionGroup.NATIONAL,
            recordSummary = recordSummary,
            standingSummary = standingSummary,
            venueName = venueName,
            nextMatchLabel = nextMatchLabel.ifBlank {
                scheduleMatches.firstOrNull { !it.isCompleted }?.let { "${it.shortName} • ${it.dateTimeLabel}" }.orEmpty()
            },
            scheduleMatches = scheduleMatches,
            players = players
        )
    }

    internal fun parseTeamScheduleJson(scheduleJsonStr: String?): List<TeamScheduleItem> {
        if (scheduleJsonStr.isNullOrBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(scheduleJsonStr)
            val events = root.optJSONArray("events") ?: return emptyList()
            val out = mutableListOf<TeamScheduleItem>()
            for (i in 0 until events.length()) {
                val ev = events.optJSONObject(i) ?: continue
                val id = ev.optString("id").trim()
                val shortName = ev.optString("shortName").ifBlank { ev.optString("name") }.trim()
                val dateIso = ev.optString("date").trim()
                val epoch = parseIsoEpoch(dateIso)
                val whenLabel = formatLocalKickoff(epoch)
                val comp = ev.optJSONArray("competitions")?.optJSONObject(0)
                val statusType = comp?.optJSONObject("status")?.optJSONObject("type")
                val stateCode = statusType?.optString("state")?.lowercase().orEmpty()
                val isDone = stateCode == "post" || statusType?.optBoolean("completed", false) == true
                val statusDetail = statusType?.optString("shortDetail").orEmpty()
                val leagueTitle = ev.optJSONObject("league")?.optString("abbreviation")
                    ?.ifBlank { ev.optJSONObject("league")?.optString("name") }.orEmpty()

                val competitors = comp?.optJSONArray("competitors")
                val scoreLabel = if (isDone && competitors != null && competitors.length() >= 2) {
                    val s1 = competitors.optJSONObject(0)?.optString("score")
                        ?.ifBlank { competitors.optJSONObject(0)?.optJSONObject("score")?.optString("displayValue").orEmpty() }
                        .orEmpty()
                    val s2 = competitors.optJSONObject(1)?.optString("score")
                        ?.ifBlank { competitors.optJSONObject(1)?.optJSONObject("score")?.optString("displayValue").orEmpty() }
                        .orEmpty()
                    if (s1.isNotBlank() && s2.isNotBlank()) "$s1 - $s2" else ""
                } else ""

                if (shortName.isNotBlank()) {
                    out.add(
                        TeamScheduleItem(
                            matchId = id.ifBlank { "sched_$i" },
                            leagueName = leagueTitle,
                            shortName = shortName,
                            dateTimeLabel = whenLabel.ifBlank { dateIso.take(10) },
                            statusDetail = statusDetail,
                            scoreLabel = scoreLabel,
                            isCompleted = isDone
                        )
                    )
                }
            }
            out.take(14)
        }.getOrDefault(emptyList())
    }

    private fun parseSquadPlayer(pObj: JSONObject, groupPos: String): SquadPlayerItem? {
        val id = pObj.optString("id").trim()
        val fullName = pObj.optString("fullName").ifBlank { pObj.optString("displayName") }.trim()
        if (fullName.isEmpty()) return null
        val displayName = pObj.optString("displayName").ifBlank { fullName }
        val posObj = pObj.optJSONObject("position")
        val posAbbr = posObj?.optString("abbreviation").orEmpty()
        val posName = posObj?.optString("displayName").orEmpty().ifBlank { groupPos }
        val posGroup = normalizePositionGroup(posAbbr.ifBlank { posName })
        val ageInt = pObj.optInt("age", 0)
        val height = pObj.optString("displayHeight", "")
        val weight = pObj.optString("displayWeight", "")
        val nationality = pObj.optString("citizenship")
            .ifBlank { pObj.optJSONObject("birthPlace")?.optString("country").orEmpty() }
        val flagUrl = AppSecurityGuard.sanitizeHttpsUrl(
            pObj.optJSONObject("flag")?.optString("href").orEmpty()
        ).orEmpty()
        val headshotUrl = extractAthletePhoto(pObj, id)
        val fallbackHeadshotUrl = AppSecurityGuard.sanitizeHttpsUrl(buildPlayerCombinerHeadshot(id)).orEmpty()

        val statNumMap = extractStatNumbersFromCategories(pObj.optJSONObject("statistics"))
        val computedRating = computeSeasonRating(statNumMap)
        val statsSummary = extractCompactStatsFromJson(pObj.optJSONObject("statistics"))
        return SquadPlayerItem(
            athleteId = id,
            fullName = fullName,
            displayName = displayName,
            jersey = pObj.optString("jersey", ""),
            positionGroup = posGroup,
            positionAbbr = posAbbr.ifBlank { posGroup.take(3).uppercase() },
            headshotUrl = headshotUrl,
            fallbackHeadshotUrl = fallbackHeadshotUrl,
            rating = computedRating,
            age = if (ageInt > 0) "$ageInt" else "",
            height = height,
            weight = weight,
            nationality = nationality,
            flagUrl = flagUrl,
            statsSummary = statsSummary
        )
    }

    private fun normalizePositionGroup(raw: String): String {
        val upper = raw.uppercase()
        return when {
            upper.startsWith("G") || "GOAL" in upper -> "গোলকিপার (GK)"
            upper.contains("D") || "BACK" in upper || "DEF" in upper -> "ডিফেন্ডার (DEF)"
            upper.contains("M") || "MID" in upper -> "মিডফিল্ডার (MID)"
            upper.contains("F") || "ST" in upper || "W" in upper || "FORW" in upper -> "ফরোয়ার্ড (FWD)"
            else -> "অন্যান্য"
        }
    }

    private fun extractStatNumbersFromCategories(statsObj: JSONObject?): Map<String, Double> {
        val categories = statsObj?.optJSONObject("splits")?.optJSONArray("categories") ?: return emptyMap()
        val map = mutableMapOf<String, Double>()
        for (c in 0 until categories.length()) {
            val stats = categories.optJSONObject(c)?.optJSONArray("stats") ?: continue
            for (s in 0 until stats.length()) {
                val st = stats.optJSONObject(s) ?: continue
                val key = st.optString("name").lowercase()
                val num = st.optDouble("value", Double.NaN).let {
                    if (it.isNaN()) st.optString("displayValue").toDoubleOrNull() else it
                }
                if (key.isNotBlank() && num != null && !num.isNaN()) {
                    map[key] = num
                }
            }
        }
        return map
    }

    private fun extractCompactStatsFromJson(statsObj: JSONObject?): String {
        val categories = statsObj?.optJSONObject("splits")?.optJSONArray("categories") ?: return ""
        val parts = mutableListOf<String>()
        for (c in 0 until categories.length()) {
            val stats = categories.optJSONObject(c)?.optJSONArray("stats") ?: continue
            for (s in 0 until stats.length()) {
                val st = stats.optJSONObject(s) ?: continue
                val key = st.optString("name").lowercase()
                val disp = st.optString("displayValue", "")
                if (disp.isBlank()) continue
                when (key) {
                    "appearances" -> parts.add("ম্যাচ $disp")
                    "totalgoals" -> parts.add("গোল $disp")
                    "goalassists" -> parts.add("অ্যাসিস্ট $disp")
                }
            }
        }
        return parts.distinct().take(3).joinToString(" • ")
    }

    internal fun parsePlayerDetailJson(
        commonJsonStr: String?,
        overviewJsonStr: String?,
        athleteId: String,
        leagueSlug: String,
        seedName: String,
        seedPhoto: String,
        seedPosition: String,
        seedJersey: String,
        seedTeamName: String,
        seedTeamLogo: String,
        seedRating: String = "",
        seedMatchStats: List<PlayerStatBox>
    ): FootballPlayerDetail {
        val cRoot = commonJsonStr?.let { runCatching { JSONObject(it) }.getOrNull() }
        val oRoot = overviewJsonStr?.let { runCatching { JSONObject(it) }.getOrNull() }
        val ath = cRoot?.optJSONObject("athlete") ?: cRoot ?: JSONObject()

        val fullName = ath.optString("fullName").ifBlank { ath.optString("displayName") }.ifBlank { seedName }
        val displayName = ath.optString("displayName").ifBlank { fullName }
        val jersey = ath.optString("jersey").ifBlank { seedJersey }
        val pos = ath.optJSONObject("position")?.optString("displayName")
            ?.ifBlank { ath.optJSONObject("position")?.optString("abbreviation") }
            ?.ifBlank { seedPosition }
            ?: seedPosition
        val headshotUrl = extractAthletePhoto(ath, athleteId).ifBlank { seedPhoto }
        val fallbackHeadshotUrl = AppSecurityGuard.sanitizeHttpsUrl(buildPlayerCombinerHeadshot(athleteId)).orEmpty()

        val teamObj = ath.optJSONObject("team")
        val teamId = teamObj?.optString("id").orEmpty()
        val teamName = teamObj?.optString("displayName")?.ifBlank { teamObj.optString("name") }
            ?.ifBlank { seedTeamName }
            ?: seedTeamName
        val teamLogoUrl = AppSecurityGuard.sanitizeHttpsUrl(
            (teamObj?.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                ?: teamObj?.optString("logo")).orEmpty()
        ).orEmpty().ifBlank { seedTeamLogo }

        val citizenship = ath.optString("citizenship").ifBlank {
            ath.optJSONObject("birthPlace")?.optString("country").orEmpty()
        }
        val flagUrl = AppSecurityGuard.sanitizeHttpsUrl(
            ath.optJSONObject("flag")?.optString("href").orEmpty()
        ).orEmpty()

        val ageInt = ath.optInt("age", 0)
        val age = if (ageInt > 0) "$ageInt বছর" else ""
        val dobRaw = ath.optString("dateOfBirth", "")
        val dob = if (dobRaw.length >= 10) dobRaw.take(10) else ""
        val bp = ath.optJSONObject("birthPlace")
        val birthplace = listOfNotNull(
            bp?.optString("city")?.takeIf { it.isNotBlank() },
            bp?.optString("country")?.takeIf { it.isNotBlank() }
        ).joinToString(", ")
        val height = ath.optString("displayHeight", "")
        val weight = ath.optString("displayWeight", "")

        val bioBoxes = buildList {
            if (citizenship.isNotBlank()) add(PlayerStatBox("দেশ / ন্যাশনাল", citizenship))
            if (age.isNotBlank()) add(PlayerStatBox("বয়স", age))
            if (dob.isNotBlank()) add(PlayerStatBox("জন্ম তারিখ", dob))
            if (birthplace.isNotBlank()) add(PlayerStatBox("জন্মস্থান", birthplace))
            if (height.isNotBlank()) add(PlayerStatBox("উচ্চতা", height))
            if (weight.isNotBlank()) add(PlayerStatBox("ওজন", weight))
            if (pos.isNotBlank()) add(PlayerStatBox("পজিশন", pos))
            if (jersey.isNotBlank()) add(PlayerStatBox("জার্সি নম্বর", "#$jersey"))
        }

        // Parse season statistics from overview, athlete statsSummary, or athlete splits
        val seasonBoxes = mutableListOf<PlayerStatBox>()
        val seasonNumMap = mutableMapOf<String, Double>()
        var explicitSeasonRating = ""
        var seasonLabel = ""
        val statMapping = mapOf(
            "appearances" to "ম্যাচ খেলেছেন",
            "gamesplayed" to "ম্যাচ খেলেছেন",
            "subins" to "বদলি হিসেবে",
            "goals" to "গোল",
            "totalgoals" to "গোল",
            "goalassists" to "অ্যাসিস্ট",
            "assists" to "অ্যাসিস্ট",
            "totalshots" to "মোট শট",
            "shotsontarget" to "অন টার্গেট",
            "yellowcards" to "হলুদ কার্ড",
            "redcards" to "লাল কার্ড",
            "foulscommitted" to "ফাউল",
            "saves" to "সেভ (GK)",
            "goalsconceded" to "হজম করা গোল"
        )

        val ovStats = oRoot?.optJSONObject("statistics") ?: ath.optJSONObject("statistics")
        if (ovStats != null) {
            seasonLabel = ovStats.optString("displayName", "চলতি মৌসুম")
            val names = ovStats.optJSONArray("names")
            val labels = ovStats.optJSONArray("displayNames") ?: ovStats.optJSONArray("labels")
            val splits = ovStats.optJSONArray("splits")
            val vals = splits?.optJSONObject(0)?.optJSONArray("stats")
            if (names != null && vals != null) {
                for (i in 0 until minOf(names.length(), vals.length())) {
                    val key = names.optString(i).lowercase()
                    val v = vals.optString(i)
                    if (v.isBlank()) continue
                    v.toDoubleOrNull()?.let { seasonNumMap[key] = it }
                    if (key == "rating" || key == "avgrating") explicitSeasonRating = v
                    val bnLabel = statMapping[key] ?: labels?.optString(i)?.takeIf { it.isNotBlank() } ?: continue
                    seasonBoxes.add(PlayerStatBox(bnLabel, v))
                }
            }
            // Also check splits.categories format if names/splits was absent
            if (seasonBoxes.isEmpty()) {
                val catNumMap = extractStatNumbersFromCategories(ovStats)
                seasonNumMap.putAll(catNumMap)
                catNumMap.forEach { (k, v) ->
                    val bnLabel = statMapping[k] ?: return@forEach
                    seasonBoxes.add(PlayerStatBox(bnLabel, if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)))
                }
            }
        }

        // Check common athlete.statsSummary.statistics array format
        val statsSummaryObj = ath.optJSONObject("statsSummary")
        val summaryArr = statsSummaryObj?.optJSONArray("statistics")
        if (summaryArr != null) {
            if (seasonLabel.isBlank()) {
                seasonLabel = statsSummaryObj.optString("displayName", "মৌসুম পরিসংখ্যান")
            }
            for (i in 0 until summaryArr.length()) {
                val sObj = summaryArr.optJSONObject(i) ?: continue
                val key = sObj.optString("name").lowercase()
                val disp = sObj.optString("displayValue", sObj.optString("value", "")).trim()
                if (key.isBlank() || disp.isBlank()) continue
                disp.toDoubleOrNull()?.let { if (key !in seasonNumMap) seasonNumMap[key] = it }
                if (explicitSeasonRating.isBlank() && (key == "rating" || key == "avgrating")) {
                    explicitSeasonRating = disp
                }
                val bnLabel = statMapping[key] ?: sObj.optString("shortDisplayName").ifBlank { sObj.optString("displayName") }
                if (bnLabel.isNotBlank()) {
                    seasonBoxes.add(PlayerStatBox(bnLabel, disp))
                }
            }
        }

        val seasonRating = computeSeasonRating(seasonNumMap, explicitSeasonRating)
        val matchSeedRating = seedRating.ifBlank {
            seedMatchStats.firstOrNull { it.label.contains("রেটিং") }?.value.orEmpty()
        }
        val computedRating = matchSeedRating.ifBlank { seasonRating }
        val ratingLabel = when {
            matchSeedRating.isNotBlank() && seedMatchStats.isNotEmpty() -> "ম্যাচ রেটিং"
            seasonRating.isNotBlank() -> "মৌসুম রেটিং"
            else -> "রেটিং"
        }

        val espnAwards = mutableListOf<PlayerAchievementItem>()
        val awardsArr = ath.optJSONArray("awards") ?: oRoot?.optJSONArray("awards")
        if (awardsArr != null) {
            for (i in 0 until awardsArr.length()) {
                val aw = awardsArr.optJSONObject(i) ?: continue
                val title = aw.optString("name").ifBlank { aw.optString("title") }.trim()
                val detail = aw.optString("season").ifBlank { aw.optString("description") }.trim()
                if (title.isNotBlank()) {
                    espnAwards.add(PlayerAchievementItem(title = title, detail = detail, category = "পুরস্কার / অ্যাওয়ার্ড"))
                }
            }
        }

        return FootballPlayerDetail(
            athleteId = athleteId,
            leagueSlug = leagueSlug,
            fullName = fullName,
            displayName = displayName,
            jersey = jersey,
            position = pos,
            headshotUrl = headshotUrl,
            fallbackHeadshotUrl = fallbackHeadshotUrl,
            rating = computedRating,
            ratingLabel = ratingLabel,
            teamId = teamId,
            teamName = teamName,
            teamLogoUrl = teamLogoUrl,
            citizenship = citizenship,
            flagUrl = flagUrl,
            age = age,
            dateOfBirth = dob,
            birthplace = birthplace,
            height = height,
            weight = weight,
            seasonLabel = seasonLabel,
            bioItems = bioBoxes,
            seasonStats = seasonBoxes.distinctBy { it.label }.take(10),
            matchStats = seedMatchStats,
            achievements = espnAwards
        )
    }

    internal fun parsePlayerSearchJson(jsonStr: String): List<PlayerSearchResult> {
        val root = JSONObject(jsonStr)
        val rawItems = mutableListOf<JSONObject>()
        root.optJSONArray("items")?.let { arr ->
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { rawItems.add(it) }
        }
        root.optJSONArray("results")?.let { resArr ->
            for (i in 0 until resArr.length()) {
                val res = resArr.optJSONObject(i) ?: continue
                val type = res.optString("type").lowercase()
                if (type.isNotBlank() && type != "player" && type != "athlete") continue
                val contents = res.optJSONArray("contents") ?: continue
                for (j in 0 until contents.length()) contents.optJSONObject(j)?.let { rawItems.add(it) }
            }
        }

        val list = mutableListOf<PlayerSearchResult>()
        for (obj in rawItems) {
            val sport = obj.optString("sport").lowercase()
            val uid = obj.optString("uid").lowercase()
            if (sport.isNotBlank() && "soccer" !in sport && "football" !in sport && !uid.startsWith("s:600")) continue
            val id = obj.optString("id").trim()
            val fullName = obj.optString("displayName").ifBlank { obj.optString("fullName") }.trim()
            if (id.isEmpty() || fullName.isEmpty()) continue

            val relCore = obj.optJSONArray("teamRelationships")?.optJSONObject(0)?.optJSONObject("core")
            val teamName = relCore?.optString("displayName").orEmpty()
                .ifBlank { obj.optString("subtitle").orEmpty() }
            val leagueSlug = obj.optString("league").ifBlank {
                obj.optJSONObject("league")?.optString("slug").orEmpty()
            }.ifBlank { "eng.1" }
            val leagueName = obj.optJSONObject("league")?.optString("abbreviation").orEmpty()
                .ifBlank { obj.optJSONObject("league")?.optString("name").orEmpty() }
            val position = obj.optJSONObject("position")?.optString("displayName").orEmpty()
                .ifBlank { obj.optString("position") }
            val headshot = extractAthletePhoto(obj, id)
            val fallback = AppSecurityGuard.sanitizeHttpsUrl(buildPlayerCombinerHeadshot(id)).orEmpty()

            list.add(
                PlayerSearchResult(
                    athleteId = id,
                    fullName = fullName,
                    displayName = obj.optString("shortName").ifBlank { fullName },
                    teamName = teamName,
                    leagueName = leagueName,
                    leagueSlug = leagueSlug,
                    position = position,
                    jersey = obj.optString("jersey"),
                    headshotUrl = headshot,
                    fallbackHeadshotUrl = fallback,
                    nationality = obj.optString("citizenship"),
                    source = "espn"
                )
            )
        }
        return list.distinctBy { it.athleteId }
    }

    internal fun parseWikipediaSearchJson(jsonStr: String): List<PlayerSearchResult> {
        val root = JSONObject(jsonStr)
        val queryObj = root.optJSONObject("query") ?: return emptyList()
        val pagesList = mutableListOf<JSONObject>()
        queryObj.optJSONArray("pages")?.let { arr ->
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { pagesList.add(it) }
        }
        if (pagesList.isEmpty()) {
            queryObj.optJSONObject("pages")?.let { mapObj ->
                val keys = mapObj.keys()
                while (keys.hasNext()) {
                    mapObj.optJSONObject(keys.next())?.let { pagesList.add(it) }
                }
            }
        }

        val out = mutableListOf<PlayerSearchResult>()
        for (page in pagesList) {
            val title = page.optString("title").trim()
            if (title.isEmpty()) continue
            val desc = page.optString("description").trim()
            val descLower = desc.lowercase()
            val isFootballRelated = descLower.isEmpty() ||
                "football" in descLower ||
                "soccer" in descLower ||
                "goalkeeper" in descLower ||
                "midfielder" in descLower ||
                "forward" in descLower ||
                "striker" in descLower ||
                "defender" in descLower ||
                "winger" in descLower
            if (!isFootballRelated) continue

            val thumb = AppSecurityGuard.sanitizeHttpsUrl(
                page.optJSONObject("thumbnail")?.optString("source").orEmpty()
            ).orEmpty()

            out.add(
                PlayerSearchResult(
                    athleteId = "wiki:$title",
                    fullName = title,
                    displayName = title,
                    teamName = desc,
                    leagueName = "বিশ্ব ফুটবল প্রোফাইল",
                    leagueSlug = "fifa.world",
                    position = "",
                    headshotUrl = thumb,
                    fallbackHeadshotUrl = "",
                    source = "wiki"
                )
            )
        }
        return out
    }

    internal fun parseWikipediaHonoursWikitext(wikitext: String): List<PlayerAchievementItem> {
        if (wikitext.isBlank()) return emptyList()
        val items = mutableListOf<PlayerAchievementItem>()
        var currentCategory = "ক্লাব ও আন্তর্জাতিক অর্জন"
        var currentClub = ""

        val cleanMarkup: (String) -> String = { raw ->
            raw
                .replace(Regex("<ref[^>]*>.*?</ref>", RegexOption.DOT_MATCHES_ALL), "")
                .replace(Regex("<ref[^>]*/>"), "")
                .replace(Regex("<[^>]+>"), " ")
                .replace(Regex("\\[\\[File:[^\\]]+\\]\\]", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\[\\[Image:[^\\]]+\\]\\]", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\[\\[[^|\\]]*\\|([^\\]]+)\\]\\]")) { it.groupValues[1] }
                .replace(Regex("\\[\\[([^\\]]+)\\]\\]")) { it.groupValues[1] }
                .replace(Regex("\\{\\{(?:fb|flagicon|flagu|flag)\\|([^}|]+)[^}]*\\}\\}", RegexOption.IGNORE_CASE)) { it.groupValues[1] }
                .replace(Regex("\\{\\{[^}]*\\}\\}"), " ")
                .replace("'''", "")
                .replace("''", "")
                .replace("&ndash;", "–")
                .replace("&mdash;", "—")
                .replace("&nbsp;", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        for (rawLine in wikitext.lines()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("==")) {
                val heading = cleanMarkup(line.trim('=').trim())
                val hLower = heading.lowercase()
                when {
                    "club" in hLower -> {
                        currentCategory = "ক্লাব শিরোপা"
                        currentClub = ""
                    }
                    "international" in hLower || "national" in hLower -> {
                        currentCategory = "আন্তর্জাতিক শিরোপা"
                        currentClub = ""
                    }
                    "individual" in hLower || "personal" in hLower -> {
                        currentCategory = "ব্যক্তিগত অ্যাওয়ার্ড"
                        currentClub = ""
                    }
                    "honour" !in hLower && "honor" !in hLower && "order" !in hLower && "record" !in hLower -> {
                        if (heading.isNotBlank()) currentClub = heading
                    }
                }
                continue
            }
            if (line.startsWith(";")) {
                val sub = cleanMarkup(line.removePrefix(";"))
                if (sub.isNotBlank()) currentClub = sub
                continue
            }
            if (!line.startsWith("*")) continue

            val cleaned = cleanMarkup(line.trimStart('*', ' '))
            if (cleaned.length < 3) continue
            // If bold club header without colon and no trophy years, treat as sub-club label
            if (line.startsWith("* '''") && ':' !in cleaned && !Regex("\\d{4}").containsMatchIn(cleaned)) {
                currentClub = cleaned
                continue
            }

            val parts = cleaned.split(":", limit = 2)
            val titlePart = parts[0].trim()
            val yearsPart = parts.getOrNull(1)?.trim().orEmpty()
            val fullTitle = if (currentClub.isNotBlank() && currentClub !in titlePart && !currentCategory.contains("ব্যক্তিগত")) {
                "$titlePart ($currentClub)"
            } else {
                titlePart
            }
            if (fullTitle.isNotBlank()) {
                items.add(
                    PlayerAchievementItem(
                        title = fullTitle,
                        detail = yearsPart,
                        category = currentCategory
                    )
                )
            }
        }
        return items.take(35)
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

    private fun formatLocalDate(epochMs: Long): String {
        if (epochMs <= 0L) return ""
        return SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(epochMs)
    }
}
