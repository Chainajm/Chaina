package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "leagues")
data class LeagueEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortCode: String,
    val country: String,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val trophyName: String,
    val hasPromotionRelegation: Boolean,
    val relegatedCount: Int,
    val currentSeason: Int = 1,
    val currentMatchday: Int = 1,
    val isCustomOwned: Boolean = false,
)

@Entity(
    tableName = "clubs",
    indices = [Index("leagueId")],
)
data class ClubEntity(
    @PrimaryKey val id: Long,
    val leagueId: String,
    val name: String,
    val shortName: String,
    val city: String,
    val stadiumName: String,
    val stadiumCapacity: Int,
    val badgeStyle: String,
    val homeKitPrimaryHex: Long,
    val homeKitSecondaryHex: Long,
    val homeKitShortsHex: Long,
    val homeKitSocksHex: Long,
    val homeKitPattern: String,
    val awayKitPrimaryHex: Long,
    val awayKitSecondaryHex: Long,
    val awayKitShortsHex: Long,
    val awayKitSocksHex: Long,
    val awayKitPattern: String,
    val attackRating: Int,
    val midfieldRating: Int,
    val defenseRating: Int,
    val overallRating: Int,
    val isPromotedThisSeason: Boolean = false,
    val tierPool: String = "TOP", // TOP or SECOND for realistic promotion/relegation rotation
)

@Entity(
    tableName = "players",
    indices = [Index("clubId")],
)
data class PlayerEntity(
    @PrimaryKey val id: Long,
    val clubId: Long,
    val name: String,
    val number: Int,
    val position: String, // GK, DEF, MID, FWD
    val skinToneHex: Long,
    val hairStyle: String,
    val hairColorHex: Long,
    val bootColorHex: Long,
    val heightScale: Float,
    val pace: Int,
    val shooting: Int,
    val passing: Int,
    val defending: Int,
    val dribbling: Int,
    val gkReflex: Int,
    val overall: Int,
    val goals: Int = 0,
    val assists: Int = 0,
    val appearances: Int = 0,
    val motmAwards: Int = 0,
    val yellowCards: Int = 0,
)

@Entity(
    tableName = "fixtures",
    indices = [Index("leagueId"), Index("matchday")],
)
data class FixtureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val leagueId: String,
    val season: Int,
    val matchday: Int,
    val homeClubId: Long,
    val awayClubId: Long,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val isPlayed: Boolean = false,
    val motmPlayerName: String? = null,
    val scorerSummary: String? = null,
)

@Entity(
    tableName = "standings",
    indices = [Index("leagueId"), Index("clubId")],
)
data class StandingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val leagueId: String,
    val season: Int,
    val clubId: Long,
    val played: Int = 0,
    val won: Int = 0,
    val drawn: Int = 0,
    val lost: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val goalDifference: Int = 0,
    val points: Int = 0,
    val form: String = "", // Last 5 results e.g. "WWDLW"
)

@Entity(tableName = "season_history")
data class SeasonHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val leagueId: String,
    val leagueName: String,
    val season: Int,
    val championClubId: Long,
    val championClubName: String,
    val championPoints: Int,
    val runnerUpClubName: String,
    val topScorerName: String,
    val topScorerClubName: String,
    val topScorerGoals: Int,
    val promotedSummary: String,
    val relegatedSummary: String,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "career_state")
data class CareerStateEntity(
    @PrimaryKey val id: Int = 1,
    val clubId: Long,
    val leagueId: String,
    val managerName: String,
    val season: Int,
    val trophiesWon: Int = 0,
    val totalMatchesPlayed: Int = 0,
    val totalWins: Int = 0,
    val totalDraws: Int = 0,
    val totalLosses: Int = 0,
    val totalGoalsScored: Int = 0,
    val totalMotmAwards: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis(),
)

@Entity(tableName = "tournament_matches")
data class TournamentMatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roundNumber: Int, // 1 = R16, 2 = QF, 3 = SF, 4 = Final
    val slotIndex: Int,
    val homeClubId: Long?,
    val awayClubId: Long?,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val winnerClubId: Long? = null,
    val isPlayed: Boolean = false,
)
