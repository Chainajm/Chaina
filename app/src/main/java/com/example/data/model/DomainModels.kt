package com.example.data.model

enum class PlayerPosition(val label: String) {
    GK("GK"),
    DEF("DEF"),
    MID("MID"),
    FWD("FWD"),
}

enum class KitPattern {
    SOLID,
    STRIPES,
    HOOPS,
    HALVES,
    SASH,
    CHEVRON,
}

enum class BadgeStyle {
    SHIELD,
    DIAMOND,
    HEXAGON,
    CREST_CROWN,
    CIRCLE_STAR,
    PENNANT,
}

enum class HairStyle {
    SHORT_FADE,
    CURLY_AFRO,
    BUZZ_CUT,
    SWEPT_QUIFF,
    BRAIDS,
    SIDE_PART,
    LONG_TIED,
    BALD,
}

enum class Difficulty(val label: String, val aiSkill: Float, val aiSpeedMul: Float) {
    AMATEUR("Amateur", 0.52f, 0.78f),
    SEMI_PRO("Semi-Pro", 0.68f, 0.88f),
    PROFESSIONAL("Pro", 0.82f, 0.96f),
    WORLD_CLASS("World Class", 0.95f, 1.04f),
}

enum class MatchDuration(val label: String, val secondsPerHalf: Int) {
    SHORT("1.5 min", 45),
    STANDARD("2.5 min", 75),
    EXTENDED("4 min", 120),
}

enum class MatchMode {
    QUICK_MATCH,
    LEAGUE,
    CAREER,
    TOURNAMENT,
}

data class GameSettings(
    val difficulty: Difficulty = Difficulty.SEMI_PRO,
    val matchDuration: MatchDuration = MatchDuration.STANDARD,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoSwitch: Boolean = true,
    val preferAwayKit: Boolean = false,
    val showPlayerNames: Boolean = true,
)

data class GoalEvent(
    val minute: Int,
    val scorerPlayerId: Long,
    val scorerName: String,
    val assistPlayerId: Long?,
    val assistName: String?,
    val isHomeTeam: Boolean,
)

data class MatchResultData(
    val homeClubId: Long,
    val awayClubId: Long,
    val homeClubName: String,
    val awayClubName: String,
    val homeClubShort: String,
    val awayClubShort: String,
    val homeScore: Int,
    val awayScore: Int,
    val goals: List<GoalEvent>,
    val homePossession: Int,
    val homeShots: Int,
    val awayShots: Int,
    val homeShotsOnTarget: Int,
    val awayShotsOnTarget: Int,
    val homePasses: Int,
    val awayPasses: Int,
    val homeTackles: Int,
    val awayTackles: Int,
    val homeFouls: Int,
    val awayFouls: Int,
    val homeYellows: Int,
    val awayYellows: Int,
    val motmPlayerId: Long,
    val motmPlayerName: String,
    val motmClubName: String,
    val motmRating: Float,
    val playerStatsDeltas: List<PlayerMatchDelta>,
    val mode: MatchMode,
    val fixtureId: Long? = null,
    val tournamentMatchId: Long? = null,
    val leagueId: String? = null,
)

data class PlayerMatchDelta(
    val playerId: Long,
    val goals: Int,
    val assists: Int,
    val shots: Int,
    val tackles: Int,
    val saves: Int,
    val yellows: Int,
    val isMotm: Boolean,
)
