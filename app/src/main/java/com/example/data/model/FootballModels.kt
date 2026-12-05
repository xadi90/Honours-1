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

enum class CompetitionGroup(val label: String) {
    ALL("🌍 সব ধরনের"),
    NATIONAL("🏳️ ন্যাশনাল / আন্তর্জাতিক"),
    CLUB_LEAGUES("🏟️ ক্লাব লিগ"),
    CUPS("🏆 চ্যাম্পিয়ন্স / কাপ")
}

data class FootballLeague(
    val slug: String,
    val name: String,
    val shortName: String,
    val regionLabel: String,
    val supportsStandings: Boolean = true,
    val badgeEmoji: String = "⚽",
    val group: CompetitionGroup = CompetitionGroup.CLUB_LEAGUES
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
    val playerId: String = "",
    val playerPhotoUrl: String = "",
    val fallbackPhotoUrl: String = "",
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
    val competitionGroup: CompetitionGroup = CompetitionGroup.CLUB_LEAGUES,
    val startTimeIso: String = "",
    val localKickoffLabel: String = "",
    val localDateLabel: String = "",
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
    val secondaryText: String = "",
    val primaryPlayerId: String = "",
    val primaryPlayerName: String = "",
    val primaryPlayerPhotoUrl: String = "",
    val primaryPlayerFallbackPhotoUrl: String = ""
)

data class MatchLineupPlayer(
    val athleteId: String = "",
    val name: String,
    val shortName: String = "",
    val jersey: String,
    val position: String,
    val positionName: String = "",
    val headshotUrl: String = "",
    val fallbackHeadshotUrl: String = "",
    val nationality: String = "",
    val flagUrl: String = "",
    val formationPlace: Int = 0,
    val isStarter: Boolean,
    val isCaptain: Boolean = false,
    val subbedInOut: String = "",
    val goals: Int = 0,
    val assists: Int = 0,
    val yellowCards: Int = 0,
    val redCards: Int = 0,
    val shots: Int = 0,
    val shotsOnTarget: Int = 0,
    val saves: Int = 0,
    val rating: String = ""
)

data class MatchLineupTeam(
    val teamId: String,
    val teamName: String,
    val teamLogoUrl: String = "",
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
    val refereeName: String = "",
    val isPartialFallback: Boolean = false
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

data class PlayerStatBox(
    val label: String,
    val value: String
)

data class PlayerAchievementItem(
    val title: String,
    val detail: String = "",
    val category: String = "অর্জন"
)

data class PlayerSearchResult(
    val athleteId: String,
    val fullName: String,
    val displayName: String,
    val teamName: String = "",
    val leagueName: String = "",
    val leagueSlug: String = "eng.1",
    val position: String = "",
    val jersey: String = "",
    val headshotUrl: String = "",
    val fallbackHeadshotUrl: String = "",
    val nationality: String = "",
    val source: String = "espn"
)

data class FootballPlayerDetail(
    val athleteId: String,
    val leagueSlug: String,
    val fullName: String,
    val displayName: String,
    val jersey: String = "",
    val position: String = "",
    val headshotUrl: String = "",
    val fallbackHeadshotUrl: String = "",
    val rating: String = "",
    val ratingLabel: String = "রেটিং",
    val teamId: String = "",
    val teamName: String = "",
    val teamLogoUrl: String = "",
    val citizenship: String = "",
    val flagUrl: String = "",
    val age: String = "",
    val dateOfBirth: String = "",
    val birthplace: String = "",
    val height: String = "",
    val weight: String = "",
    val foot: String = "",
    val seasonLabel: String = "",
    val careerSummary: String = "",
    val bioItems: List<PlayerStatBox> = emptyList(),
    val seasonStats: List<PlayerStatBox> = emptyList(),
    val matchStats: List<PlayerStatBox> = emptyList(),
    val achievements: List<PlayerAchievementItem> = emptyList()
)

data class SquadPlayerItem(
    val athleteId: String,
    val fullName: String,
    val displayName: String,
    val jersey: String = "",
    val positionGroup: String = "", // Goalkeeper, Defender, Midfielder, Forward
    val positionAbbr: String = "",
    val headshotUrl: String = "",
    val fallbackHeadshotUrl: String = "",
    val rating: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val nationality: String = "",
    val flagUrl: String = "",
    val statsSummary: String = ""
)

data class FootballTeamDirectoryItem(
    val id: String,
    val name: String,
    val shortName: String,
    val abbreviation: String = "",
    val logoUrl: String = "",
    val leagueSlug: String,
    val leagueName: String,
    val isNationalTeam: Boolean = false
)

data class TeamScheduleItem(
    val matchId: String,
    val leagueName: String = "",
    val shortName: String = "",
    val dateTimeLabel: String = "",
    val statusDetail: String = "",
    val scoreLabel: String = "",
    val isCompleted: Boolean = false
)

data class FootballTeamRoster(
    val teamId: String,
    val teamName: String,
    val shortName: String = "",
    val logoUrl: String = "",
    val leagueSlug: String,
    val leagueName: String = "",
    val isNationalTeam: Boolean = false,
    val recordSummary: String = "",
    val standingSummary: String = "",
    val venueName: String = "",
    val nextMatchLabel: String = "",
    val scheduleMatches: List<TeamScheduleItem> = emptyList(),
    val players: List<SquadPlayerItem> = emptyList()
)
