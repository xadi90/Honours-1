package com.example.data.model

enum class MatchState {
    LIVE,
    UPCOMING,
    FINISHED
}

enum class MatchStatusFilter(val label: String) {
    ALL("সব ম্যাচ"),
    LIVE("🔴 লাইভ"),
    UPCOMING("⏰ আসন্ন"),
    FINISHED("✅ সমাপ্ত"),
    FAVORITES("⭐ প্রিয়")
}

data class FootballLeague(
    val slug: String,
    val name: String,
    val shortName: String,
    val regionLabel: String,
    val supportsStandings: Boolean = true,
    val badgeEmoji: String = "⚽"
)

data class FootballTeamInfo(
    val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val logoUrl: String = "",
    val score: String = "",
    val winner: Boolean = false,
    val recentForm: String = ""
)

data class MatchScorerPreview(
    val playerName: String,
    val clock: String,
    val teamId: String,
    val isOwnGoal: Boolean = false,
    val isPenalty: Boolean = false,
    val isRedCard: Boolean = false
)

data class FootballMatch(
    val id: String,
    val leagueSlug: String,
    val leagueName: String,
    val leagueLogoUrl: String = "",
    val startTimeIso: String = "",
    val localKickoffLabel: String = "",
    val matchState: MatchState = MatchState.UPCOMING,
    val statusDetail: String = "",
    val displayClock: String = "",
    val homeTeam: FootballTeamInfo = FootballTeamInfo(),
    val awayTeam: FootballTeamInfo = FootballTeamInfo(),
    val venueName: String = "",
    val venueCity: String = "",
    val broadcastLabel: String = "",
    val scorers: List<MatchScorerPreview> = emptyList(),
    val sortEpochMs: Long = 0L
)

data class MatchStatItem(
    val label: String,
    val homeValue: String,
    val awayValue: String,
    val homeFraction: Float
)

data class MatchTimelineEvent(
    val id: String,
    val clock: String,
    val teamId: String,
    val teamName: String,
    val eventType: String, // "goal", "yellow_card", "red_card", "substitution", "other"
    val primaryText: String,
    val secondaryText: String = ""
)

data class MatchLineupPlayer(
    val name: String,
    val jersey: String,
    val position: String,
    val isStarter: Boolean,
    val isCaptain: Boolean = false,
    val subbedInOut: String = ""
)

data class MatchLineupTeam(
    val teamId: String,
    val teamName: String,
    val formation: String,
    val starters: List<MatchLineupPlayer>,
    val substitutes: List<MatchLineupPlayer>
)

data class HeadToHeadGame(
    val dateLabel: String,
    val homeName: String,
    val awayName: String,
    val scoreLabel: String,
    val competition: String = ""
)

data class FootballMatchSummary(
    val match: FootballMatch,
    val stats: List<MatchStatItem> = emptyList(),
    val timeline: List<MatchTimelineEvent> = emptyList(),
    val lineups: List<MatchLineupTeam> = emptyList(),
    val headToHead: List<HeadToHeadGame> = emptyList(),
    val attendance: String = "",
    val refereeName: String = ""
)

data class FootballStandingRow(
    val rank: Int,
    val teamId: String,
    val teamName: String,
    val teamShortName: String,
    val teamLogoUrl: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int,
    val qualificationNote: String = ""
)

data class FootballNewsItem(
    val id: String,
    val headline: String,
    val description: String,
    val imageUrl: String = "",
    val articleUrl: String = "",
    val publishedLabel: String = "",
    val sourceLabel: String = ""
)

data class FootballDateOption(
    val apiDate: String, // yyyyMMdd
    val shortLabel: String,
    val subLabel: String,
    val isToday: Boolean = false
)
