package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

enum class SportsHubDiscipline(val labelBn: String) {
    FOOTBALL("⚽ ফুটবল"),
    CRICKET("🏏 ক্রিকেট"),
    LIVE_TV("📺 লাইভ টিভি ও স্ট্রিম"),
    OTHER_SPORTS("🎾 টেনিস ও বাস্কেটবল")
}

enum class ArenaBottomNavTab(val labelEn: String) {
    HOME("Home"),
    TV_MODE("TV Mode"),
    CATEGORIES("Categories"),
    HIGHLIGHTS("Highlights")
}

enum class ArenaCategoryFilter(val label: String, val sportCodes: Set<String>) {
    ALL("All", setOf("football", "cricket", "racing", "mma", "basketball", "tennis")),
    CRICKET("Cricket", setOf("cricket")),
    FOOTBALL("Football", setOf("football")),
    MOTORSPORT("Motor", setOf("racing")),
    COMBAT("Combat", setOf("mma")),
    OTHER("NBA/Tennis", setOf("basketball", "tennis"))
}

enum class ArenaStatusFilter(val label: String) {
    RECENT("Recent"),
    LIVE("Live"),
    UPCOMING("Upcoming"),
    ALL("All")
}

@Keep
@IgnoreExtraProperties
data class LiveBroadcastChannel(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val sportType: String = "Football / Cricket",
    val hlsStreamUrl: String = "",
    val officialPortalUrl: String = "",
    val badge: String = "LIVE",
    val active: Boolean = true,
    val sourceKind: String = "official", // "hls", "public_hls", or "official"
    val logoUrl: String = "",
    val userAgent: String = "",
    val referrer: String = ""
)

data class LiveSportsChannelsConfig(
    val noticeText: String = "অফিসিয়াল স্পোর্টস চ্যানেল, ফ্রি-টু-এয়ার লাইভ টিভি ও এডমিন-যোগকৃত HLS (.m3u8) স্ট্রিম সরাসরি প্লে করুন।",
    val channels: List<LiveBroadcastChannel> = emptyList()
)

data class LiveSportEventItem(
    val id: String,
    val sportCode: String, // "football", "cricket", "racing", "mma", "basketball", "tennis"
    val seriesName: String,
    val formatLabel: String = "",
    val statusDetail: String = "",
    val matchState: MatchState = MatchState.UPCOMING,
    val homeName: String,
    val homeShort: String,
    val homeLogoUrl: String = "",
    val homeScore: String = "",
    val homeNote: String = "",
    val awayName: String,
    val awayShort: String,
    val awayLogoUrl: String = "",
    val awayScore: String = "",
    val awayNote: String = "",
    val venue: String = "",
    val kickoffLabel: String = "",
    val broadcastLabel: String = "",
    val situationNote: String = "",
    val sortEpochMs: Long = 0L,
    val rawFootballMatch: FootballMatch? = null
)

data class LiveHighlightItem(
    val id: String,
    val sportLabel: String,
    val headline: String,
    val summary: String,
    val thumbnailUrl: String = "",
    val videoStreamUrl: String = "",
    val webArticleUrl: String = "",
    val durationLabel: String = "",
    val publishedLabel: String = ""
)

object OfficialSportsBroadcastCatalog {
    val defaultChannels: List<LiveBroadcastChannel> = listOf(
        LiveBroadcastChannel(
            id = "tsports_bd",
            title = "T Sports Live (Bangladesh)",
            subtitle = "ক্রিকেট, BPL, ফুটবল ও বাংলাদেশ জাতীয় দলের অফিসিয়াল ব্রডকাস্ট",
            sportType = "Cricket & Football",
            officialPortalUrl = "https://www.tsports.com",
            badge = "OFFICIAL BD",
            sourceKind = "official"
        ),
        LiveBroadcastChannel(
            id = "rabbithole_bd",
            title = "RabbitholeBD Sports",
            subtitle = "বাংলাদেশ ক্রিকেট ও আন্তর্জাতিক সিরিজ অফিসিয়াল স্ট্রিমিং",
            sportType = "Cricket",
            officialPortalUrl = "https://www.rabbitholebd.com",
            badge = "CRICKET BD",
            sourceKind = "official"
        ),
        LiveBroadcastChannel(
            id = "toffee_live",
            title = "Toffee Live Sports",
            subtitle = "লাইভ টিভি চ্যানেল ও বড় টুর্নামেন্ট স্ট্রিমিং",
            sportType = "All Sports",
            officialPortalUrl = "https://toffeelive.com",
            badge = "LIVE TV",
            sourceKind = "official"
        ),
        LiveBroadcastChannel(
            id = "fifa_plus",
            title = "FIFA+ Free Live & Highlights",
            subtitle = "আন্তর্জাতিক ফুটবল ম্যাচ, রিপ্লে ও হাইলাইটস",
            sportType = "Football",
            officialPortalUrl = "https://www.plus.fifa.com",
            badge = "FREE LIVE",
            sourceKind = "official"
        ),
        LiveBroadcastChannel(
            id = "icc_tv",
            title = "ICC.tv Cricket Official",
            subtitle = "বিশ্বকাপ, বাছাইপর্ব ও অফিসিয়াল ক্রিকেট ব্রডকাস্ট",
            sportType = "Cricket",
            officialPortalUrl = "https://www.icc.tv",
            badge = "OFFICIAL ICC",
            sourceKind = "official"
        ),
        LiveBroadcastChannel(
            id = "bwf_tv",
            title = "BWF TV Badminton Live",
            subtitle = "অফিসিয়াল লাইভ ব্যাডমিন্টন ওয়ার্ল্ড ট্যুর",
            sportType = "Badminton",
            officialPortalUrl = "https://www.youtube.com/@bwftv",
            badge = "LIVE TOUR",
            sourceKind = "official"
        )
    )
}
