package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChainaDao {
    // Leagues
    @Query("SELECT * FROM leagues ORDER BY CASE WHEN isCustomOwned = 1 THEN 0 ELSE 1 END, name ASC")
    fun observeLeagues(): Flow<List<LeagueEntity>>

    @Query("SELECT * FROM leagues")
    suspend fun getAllLeagues(): List<LeagueEntity>

    @Query("SELECT * FROM leagues WHERE id = :leagueId")
    suspend fun getLeagueById(leagueId: String): LeagueEntity?

    @Query("SELECT COUNT(*) FROM leagues")
    suspend fun getLeagueCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeagues(leagues: List<LeagueEntity>)

    @Update
    suspend fun updateLeague(league: LeagueEntity)

    // Clubs
    @Query("SELECT * FROM clubs ORDER BY overallRating DESC")
    fun observeAllClubs(): Flow<List<ClubEntity>>

    @Query("SELECT * FROM clubs WHERE leagueId = :leagueId ORDER BY overallRating DESC")
    fun observeClubsByLeague(leagueId: String): Flow<List<ClubEntity>>

    @Query("SELECT * FROM clubs WHERE leagueId = :leagueId ORDER BY overallRating DESC")
    suspend fun getClubsByLeague(leagueId: String): List<ClubEntity>

    @Query("SELECT * FROM clubs")
    suspend fun getAllClubs(): List<ClubEntity>

    @Query("SELECT * FROM clubs WHERE id = :clubId")
    suspend fun getClubById(clubId: Long): ClubEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClubs(clubs: List<ClubEntity>)

    @Update
    suspend fun updateClubs(clubs: List<ClubEntity>)

    // Players
    @Query("SELECT * FROM players WHERE clubId = :clubId ORDER BY number ASC")
    fun observePlayersByClub(clubId: Long): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE clubId = :clubId ORDER BY overall DESC")
    suspend fun getPlayersByClub(clubId: Long): List<PlayerEntity>

    @Query("SELECT * FROM players WHERE id = :playerId")
    suspend fun getPlayerById(playerId: Long): PlayerEntity?

    @Query(
        """
        SELECT p.* FROM players p
        INNER JOIN clubs c ON p.clubId = c.id
        WHERE c.leagueId = :leagueId AND p.goals > 0
        ORDER BY p.goals DESC, p.assists DESC, p.overall DESC
        LIMIT 25
        """
    )
    fun observeTopScorers(leagueId: String): Flow<List<PlayerEntity>>

    @Query(
        """
        SELECT p.* FROM players p
        INNER JOIN clubs c ON p.clubId = c.id
        WHERE c.leagueId = :leagueId AND p.motmAwards > 0
        ORDER BY p.motmAwards DESC, p.goals DESC, p.assists DESC
        LIMIT 20
        """
    )
    fun observeTopMotm(leagueId: String): Flow<List<PlayerEntity>>

    @Query(
        """
        SELECT p.* FROM players p
        INNER JOIN clubs c ON p.clubId = c.id
        WHERE c.leagueId = :leagueId
        ORDER BY p.goals DESC, p.assists DESC
        LIMIT 1
        """
    )
    suspend fun getTopScorerForLeague(leagueId: String): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayers(players: List<PlayerEntity>)

    @Update
    suspend fun updatePlayer(player: PlayerEntity)

    @Query(
        """
        UPDATE players SET goals = 0, assists = 0, appearances = 0, motmAwards = 0, yellowCards = 0
        WHERE clubId IN (SELECT id FROM clubs WHERE leagueId = :leagueId)
        """
    )
    suspend fun resetPlayerStatsForLeague(leagueId: String)

    // Fixtures
    @Query("SELECT * FROM fixtures WHERE leagueId = :leagueId AND season = :season ORDER BY matchday ASC, id ASC")
    fun observeFixtures(leagueId: String, season: Int): Flow<List<FixtureEntity>>

    @Query("SELECT * FROM fixtures WHERE leagueId = :leagueId AND season = :season AND matchday = :matchday")
    suspend fun getFixturesForMatchday(leagueId: String, season: Int, matchday: Int): List<FixtureEntity>

    @Query("SELECT * FROM fixtures WHERE id = :fixtureId")
    suspend fun getFixtureById(fixtureId: Long): FixtureEntity?

    @Query(
        """
        SELECT * FROM fixtures
        WHERE leagueId = :leagueId AND season = :season AND isPlayed = 0
        AND (homeClubId = :clubId OR awayClubId = :clubId)
        ORDER BY matchday ASC LIMIT 1
        """
    )
    suspend fun getNextFixtureForClub(leagueId: String, season: Int, clubId: Long): FixtureEntity?

    @Query(
        """
        SELECT COUNT(*) FROM fixtures
        WHERE leagueId = :leagueId AND season = :season AND isPlayed = 0
        """
    )
    suspend fun countUnplayedFixtures(leagueId: String, season: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFixtures(fixtures: List<FixtureEntity>)

    @Update
    suspend fun updateFixture(fixture: FixtureEntity)

    @Query("DELETE FROM fixtures WHERE leagueId = :leagueId AND season = :season")
    suspend fun deleteFixturesForSeason(leagueId: String, season: Int)

    // Standings
    @Query(
        """
        SELECT * FROM standings
        WHERE leagueId = :leagueId AND season = :season
        ORDER BY points DESC, goalDifference DESC, goalsFor DESC, clubId ASC
        """
    )
    fun observeStandings(leagueId: String, season: Int): Flow<List<StandingEntity>>

    @Query(
        """
        SELECT * FROM standings
        WHERE leagueId = :leagueId AND season = :season
        ORDER BY points DESC, goalDifference DESC, goalsFor DESC, clubId ASC
        """
    )
    suspend fun getStandings(leagueId: String, season: Int): List<StandingEntity>

    @Query("SELECT * FROM standings WHERE leagueId = :leagueId AND season = :season AND clubId = :clubId LIMIT 1")
    suspend fun getStanding(leagueId: String, season: Int, clubId: Long): StandingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStandings(standings: List<StandingEntity>)

    @Update
    suspend fun updateStanding(standing: StandingEntity)

    @Query("DELETE FROM standings WHERE leagueId = :leagueId AND season = :season")
    suspend fun deleteStandingsForSeason(leagueId: String, season: Int)

    // Season History
    @Query("SELECT * FROM season_history ORDER BY timestamp DESC")
    fun observeSeasonHistory(): Flow<List<SeasonHistoryEntity>>

    @Query("SELECT * FROM season_history WHERE leagueId = :leagueId ORDER BY season DESC")
    fun observeSeasonHistoryForLeague(leagueId: String): Flow<List<SeasonHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeasonHistory(history: SeasonHistoryEntity)

    // Career State
    @Query("SELECT * FROM career_state WHERE id = 1")
    fun observeCareerState(): Flow<CareerStateEntity?>

    @Query("SELECT * FROM career_state WHERE id = 1")
    suspend fun getCareerState(): CareerStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCareerState(careerState: CareerStateEntity)

    @Query("DELETE FROM career_state")
    suspend fun clearCareerState()

    // Tournament
    @Query("SELECT * FROM tournament_matches ORDER BY roundNumber ASC, slotIndex ASC")
    fun observeTournamentMatches(): Flow<List<TournamentMatchEntity>>

    @Query("SELECT * FROM tournament_matches ORDER BY roundNumber ASC, slotIndex ASC")
    suspend fun getTournamentMatches(): List<TournamentMatchEntity>

    @Query("SELECT * FROM tournament_matches WHERE id = :matchId")
    suspend fun getTournamentMatchById(matchId: Long): TournamentMatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournamentMatches(matches: List<TournamentMatchEntity>)

    @Update
    suspend fun updateTournamentMatch(match: TournamentMatchEntity)

    @Query("DELETE FROM tournament_matches")
    suspend fun clearTournament()
}
