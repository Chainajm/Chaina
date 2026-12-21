package com.example.data.repository

import com.example.data.local.CareerStateEntity
import com.example.data.local.ChainaDao
import com.example.data.local.ClubEntity
import com.example.data.local.FixtureEntity
import com.example.data.local.LeagueEntity
import com.example.data.local.PlayerEntity
import com.example.data.local.SeasonHistoryEntity
import com.example.data.local.StandingEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.model.MatchResultData
import com.example.data.seed.FixtureGenerator
import com.example.data.seed.LeagueSeedData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.random.Random

class FootballRepository(private val dao: ChainaDao) {
    val leagues: Flow<List<LeagueEntity>> = dao.observeLeagues()
    val allClubs: Flow<List<ClubEntity>> = dao.observeAllClubs()
    val careerState: Flow<CareerStateEntity?> = dao.observeCareerState()
    val seasonHistory: Flow<List<SeasonHistoryEntity>> = dao.observeSeasonHistory()
    val tournamentMatches: Flow<List<TournamentMatchEntity>> = dao.observeTournamentMatches()

    fun observeClubsByLeague(leagueId: String): Flow<List<ClubEntity>> =
        dao.observeClubsByLeague(leagueId)

    fun observePlayersByClub(clubId: Long): Flow<List<PlayerEntity>> =
        dao.observePlayersByClub(clubId)

    fun observeStandings(leagueId: String, season: Int): Flow<List<StandingEntity>> =
        dao.observeStandings(leagueId, season)

    fun observeFixtures(leagueId: String, season: Int): Flow<List<FixtureEntity>> =
        dao.observeFixtures(leagueId, season)

    fun observeTopScorers(leagueId: String): Flow<List<PlayerEntity>> =
        dao.observeTopScorers(leagueId)

    fun observeTopMotm(leagueId: String): Flow<List<PlayerEntity>> =
        dao.observeTopMotm(leagueId)

    suspend fun getClubById(clubId: Long): ClubEntity? = dao.getClubById(clubId)

    suspend fun getPlayersByClub(clubId: Long): List<PlayerEntity> = dao.getPlayersByClub(clubId)

    suspend fun getLeagueById(leagueId: String): LeagueEntity? = dao.getLeagueById(leagueId)

    suspend fun getStandings(leagueId: String, season: Int): List<StandingEntity> =
        dao.getStandings(leagueId, season)

    suspend fun getNextFixtureForClub(leagueId: String, season: Int, clubId: Long): FixtureEntity? =
        dao.getNextFixtureForClub(leagueId, season, clubId)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getLeagueCount() == 0) {
            seedAllFreshData()
        }
    }

    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        dao.clearCareerState()
        dao.clearTournament()
        seedAllFreshData()
    }

    private suspend fun seedAllFreshData() {
        val leagues = LeagueSeedData.buildLeagues()
        val clubs = LeagueSeedData.buildAllClubs()
        val players = LeagueSeedData.buildAllPlayers(clubs)

        dao.insertLeagues(leagues)
        dao.insertClubs(clubs)
        dao.insertPlayers(players)

        for (league in leagues) {
            val leagueClubs = clubs.filter { it.leagueId == league.id }
            val standings = leagueClubs.map { club ->
                StandingEntity(
                    leagueId = league.id,
                    season = 1,
                    clubId = club.id,
                )
            }
            dao.insertStandings(standings)
            val fixtures = FixtureGenerator.generateSeasonFixtures(league.id, 1, leagueClubs)
            dao.insertFixtures(fixtures)
        }

        // Initialize a Chaina Champions Cup knockout bracket
        createNewTournamentInternal(clubs)
    }

    suspend fun startCareer(club: ClubEntity, managerName: String = "Manager") = withContext(Dispatchers.IO) {
        val league = dao.getLeagueById(club.leagueId) ?: return@withContext
        val career = CareerStateEntity(
            id = 1,
            clubId = club.id,
            leagueId = club.leagueId,
            managerName = managerName.ifBlank { "Manager" },
            season = league.currentSeason,
            lastUpdated = System.currentTimeMillis(),
        )
        dao.saveCareerState(career)
    }

    suspend fun recordMatchResult(result: MatchResultData): SeasonHistoryEntity? = withContext(Dispatchers.IO) {
        // Update individual player stats
        for (delta in result.playerStatsDeltas) {
            val player = dao.getPlayerById(delta.playerId) ?: continue
            dao.updatePlayer(
                player.copy(
                    goals = player.goals + delta.goals,
                    assists = player.assists + delta.assists,
                    appearances = player.appearances + 1,
                    motmAwards = player.motmAwards + (if (delta.isMotm) 1 else 0),
                    yellowCards = player.yellowCards + delta.yellows,
                )
            )
        }

        // Update career lifetime totals if playing career match
        val career = dao.getCareerState()
        if (career != null && (result.homeClubId == career.clubId || result.awayClubId == career.clubId)) {
            val isHome = result.homeClubId == career.clubId
            val gf = if (isHome) result.homeScore else result.awayScore
            val ga = if (isHome) result.awayScore else result.homeScore
            val won = if (gf > ga) 1 else 0
            val draw = if (gf == ga) 1 else 0
            val loss = if (gf < ga) 1 else 0
            val motmHome = result.playerStatsDeltas.any { it.isMotm && (dao.getPlayerById(it.playerId)?.clubId == career.clubId) }
            dao.saveCareerState(
                career.copy(
                    totalMatchesPlayed = career.totalMatchesPlayed + 1,
                    totalWins = career.totalWins + won,
                    totalDraws = career.totalDraws + draw,
                    totalLosses = career.totalLosses + loss,
                    totalGoalsScored = career.totalGoalsScored + gf,
                    totalMotmAwards = career.totalMotmAwards + (if (motmHome) 1 else 0),
                    lastUpdated = System.currentTimeMillis(),
                )
            )
        }

        // Tournament match update
        result.tournamentMatchId?.let { tmId ->
            recordTournamentMatchResult(tmId, result.homeScore, result.awayScore)
            return@withContext null
        }

        // League / Career fixture update
        val fixtureId = result.fixtureId ?: return@withContext null
        val fixture = dao.getFixtureById(fixtureId) ?: return@withContext null
        if (fixture.isPlayed) return@withContext null

        val scorerText = result.goals.joinToString(", ") { "${it.scorerName.substringAfterLast(" ")} ${it.minute}'" }
        dao.updateFixture(
            fixture.copy(
                homeScore = result.homeScore,
                awayScore = result.awayScore,
                isPlayed = true,
                motmPlayerName = result.motmPlayerName,
                scorerSummary = scorerText.ifBlank { null },
            )
        )
        applyResultToStandings(
            leagueId = fixture.leagueId,
            season = fixture.season,
            homeClubId = fixture.homeClubId,
            awayClubId = fixture.awayClubId,
            homeScore = result.homeScore,
            awayScore = result.awayScore,
        )

        // Advance matchday if all fixtures on current matchday played
        return@withContext checkAndAdvanceLeague(fixture.leagueId, fixture.season)
    }

    /**
     * Simulates all remaining unplayed fixtures of the current matchday (optionally skipping a user club match).
     */
    suspend fun simulateCurrentMatchday(
        leagueId: String,
        skipClubId: Long? = null,
    ): SeasonHistoryEntity? = withContext(Dispatchers.IO) {
        val league = dao.getLeagueById(leagueId) ?: return@withContext null
        val unplayed = dao.getFixturesForMatchday(leagueId, league.currentSeason, league.currentMatchday)
            .filter { !it.isPlayed }

        for (fx in unplayed) {
            if (skipClubId != null && (fx.homeClubId == skipClubId || fx.awayClubId == skipClubId)) {
                continue
            }
            simulateSingleFixture(fx)
        }
        return@withContext checkAndAdvanceLeague(leagueId, league.currentSeason)
    }

    /**
     * Simulates an entire remaining season quickly (for testing or fast-forwarding to Trophy Ceremony!).
     */
    suspend fun simulateRestOfSeason(leagueId: String): SeasonHistoryEntity? = withContext(Dispatchers.IO) {
        val league = dao.getLeagueById(leagueId) ?: return@withContext null
        for (md in league.currentMatchday..38) {
            val fxList = dao.getFixturesForMatchday(leagueId, league.currentSeason, md).filter { !it.isPlayed }
            for (fx in fxList) {
                simulateSingleFixture(fx)
            }
        }
        return@withContext checkAndAdvanceLeague(leagueId, league.currentSeason)
    }

    private suspend fun simulateSingleFixture(fixture: FixtureEntity) {
        val homeClub = dao.getClubById(fixture.homeClubId) ?: return
        val awayClub = dao.getClubById(fixture.awayClubId) ?: return
        val rng = Random(fixture.id * 48271L + System.nanoTime())

        // Rating-weighted realistic football scoreline with home advantage
        val homeEdge = (homeClub.attackRating - awayClub.defenseRating + 4) * 0.045
        val awayEdge = (awayClub.attackRating - homeClub.defenseRating - 1) * 0.045

        val homeGoals = sampleGoals((1.35 + homeEdge).coerceIn(0.35, 3.8), rng)
        val awayGoals = sampleGoals((1.05 + awayEdge).coerceIn(0.25, 3.4), rng)

        val homeSquad = dao.getPlayersByClub(homeClub.id)
        val awaySquad = dao.getPlayersByClub(awayClub.id)

        val scorerParts = mutableListOf<String>()
        val goalPlayers = mutableListOf<PlayerEntity>()

        repeat(homeGoals) {
            val scorer = pickScorer(homeSquad, rng)
            if (scorer != null) {
                goalPlayers.add(scorer)
                scorerParts.add("${scorer.name.substringAfterLast(" ")} ${rng.nextInt(4, 90)}'")
                val assist = pickAssister(homeSquad, scorer.id, rng)
                dao.updatePlayer(scorer.copy(goals = scorer.goals + 1, appearances = scorer.appearances + 1))
                if (assist != null) {
                    dao.updatePlayer(assist.copy(assists = assist.assists + 1))
                }
            }
        }
        repeat(awayGoals) {
            val scorer = pickScorer(awaySquad, rng)
            if (scorer != null) {
                goalPlayers.add(scorer)
                scorerParts.add("${scorer.name.substringAfterLast(" ")} ${rng.nextInt(4, 90)}'")
                val assist = pickAssister(awaySquad, scorer.id, rng)
                dao.updatePlayer(scorer.copy(goals = scorer.goals + 1, appearances = scorer.appearances + 1))
                if (assist != null) {
                    dao.updatePlayer(assist.copy(assists = assist.assists + 1))
                }
            }
        }

        // Award appearance bumps to starters
        val motm = goalPlayers.groupingBy { it.id }.eachCount().maxByOrNull { it.value }?.let { entry ->
            goalPlayers.firstOrNull { it.id == entry.key }
        } ?: (if (homeGoals >= awayGoals) homeSquad else awaySquad).firstOrNull()

        if (motm != null) {
            val fresh = dao.getPlayerById(motm.id)
            if (fresh != null) {
                dao.updatePlayer(fresh.copy(motmAwards = fresh.motmAwards + 1))
            }
        }

        dao.updateFixture(
            fixture.copy(
                homeScore = homeGoals,
                awayScore = awayGoals,
                isPlayed = true,
                motmPlayerName = motm?.name,
                scorerSummary = scorerParts.take(4).joinToString(", ").ifBlank { null },
            )
        )
        applyResultToStandings(
            leagueId = fixture.leagueId,
            season = fixture.season,
            homeClubId = fixture.homeClubId,
            awayClubId = fixture.awayClubId,
            homeScore = homeGoals,
            awayScore = awayGoals,
        )
    }

    private fun sampleGoals(lambda: Double, rng: Random): Int {
        // Knuth Poisson sampler capped at 6 for realistic scores
        val limit = kotlin.math.exp(-lambda)
        var k = 0
        var p = 1.0
        do {
            k++
            p *= rng.nextDouble()
        } while (p > limit && k < 6)
        return (k - 1).coerceAtLeast(0)
    }

    private fun pickScorer(squad: List<PlayerEntity>, rng: Random): PlayerEntity? {
        if (squad.isEmpty()) return null
        val weights = squad.map { p ->
            when (p.position) {
                "FWD" -> 6.0
                "MID" -> 3.0
                "DEF" -> 0.8
                else -> 0.05
            }
        }
        val total = weights.sum()
        var r = rng.nextDouble() * total
        for (i in squad.indices) {
            r -= weights[i]
            if (r <= 0) return squad[i]
        }
        return squad.first()
    }

    private fun pickAssister(squad: List<PlayerEntity>, excludeId: Long, rng: Random): PlayerEntity? {
        if (rng.nextFloat() < 0.25f) return null
        val eligible = squad.filter { it.id != excludeId && it.position != "GK" }
        return eligible.randomOrNull(rng)
    }

    private suspend fun applyResultToStandings(
        leagueId: String,
        season: Int,
        homeClubId: Long,
        awayClubId: Long,
        homeScore: Int,
        awayScore: Int,
    ) {
        val home = dao.getStanding(leagueId, season, homeClubId) ?: return
        val away = dao.getStanding(leagueId, season, awayClubId) ?: return

        val homeWin = homeScore > awayScore
        val draw = homeScore == awayScore

        dao.updateStanding(
            home.copy(
                played = home.played + 1,
                won = home.won + if (homeWin) 1 else 0,
                drawn = home.drawn + if (draw) 1 else 0,
                lost = home.lost + if (!homeWin && !draw) 1 else 0,
                goalsFor = home.goalsFor + homeScore,
                goalsAgainst = home.goalsAgainst + awayScore,
                goalDifference = (home.goalsFor + homeScore) - (home.goalsAgainst + awayScore),
                points = home.points + if (homeWin) 3 else if (draw) 1 else 0,
                form = (home.form + if (homeWin) "W" else if (draw) "D" else "L").takeLast(5),
            )
        )
        dao.updateStanding(
            away.copy(
                played = away.played + 1,
                won = away.won + if (!homeWin && !draw) 1 else 0,
                drawn = away.drawn + if (draw) 1 else 0,
                lost = away.lost + if (homeWin) 1 else 0,
                goalsFor = away.goalsFor + awayScore,
                goalsAgainst = away.goalsAgainst + homeScore,
                goalDifference = (away.goalsFor + awayScore) - (away.goalsAgainst + homeScore),
                points = away.points + if (!homeWin && !draw) 3 else if (draw) 1 else 0,
                form = (away.form + if (!homeWin && !draw) "W" else if (draw) "D" else "L").takeLast(5),
            )
        )
    }

    private suspend fun checkAndAdvanceLeague(leagueId: String, season: Int): SeasonHistoryEntity? {
        val league = dao.getLeagueById(leagueId) ?: return null
        val unplayedTotal = dao.countUnplayedFixtures(leagueId, season)

        if (unplayedTotal == 0) {
            return finalizeSeasonHistory(league)
        }

        // Advance currentMatchday to the earliest matchday with an unplayed fixture
        for (md in league.currentMatchday..38) {
            val mdFixtures = dao.getFixturesForMatchday(leagueId, season, md)
            if (mdFixtures.any { !it.isPlayed }) {
                if (md != league.currentMatchday) {
                    dao.updateLeague(league.copy(currentMatchday = md))
                }
                break
            }
        }
        return null
    }

    private suspend fun finalizeSeasonHistory(league: LeagueEntity): SeasonHistoryEntity? {
        val table = dao.getStandings(league.id, league.currentSeason)
        if (table.isEmpty()) return null
        val championStanding = table.first()
        val runnerUpStanding = table.getOrNull(1)
        val champion = dao.getClubById(championStanding.clubId) ?: return null
        val runnerUp = runnerUpStanding?.let { dao.getClubById(it.clubId) }
        val topScorer = dao.getTopScorerForLeague(league.id)
        val topScorerClub = topScorer?.let { dao.getClubById(it.clubId) }

        val relegated = if (league.hasPromotionRelegation) {
            table.takeLast(league.relegatedCount).mapNotNull { dao.getClubById(it.clubId)?.shortName }
        } else emptyList()

        val promoted = if (league.hasPromotionRelegation) {
            LeagueSeedData.promotedPoolNames[league.id]?.take(league.relegatedCount)?.map { it.second }.orEmpty()
        } else emptyList()

        val history = SeasonHistoryEntity(
            leagueId = league.id,
            leagueName = league.name,
            season = league.currentSeason,
            championClubId = champion.id,
            championClubName = champion.name,
            championPoints = championStanding.points,
            runnerUpClubName = runnerUp?.name ?: "-",
            topScorerName = topScorer?.name ?: "-",
            topScorerClubName = topScorerClub?.shortName ?: "-",
            topScorerGoals = topScorer?.goals ?: 0,
            promotedSummary = promoted.joinToString(", "),
            relegatedSummary = relegated.joinToString(", "),
        )
        dao.insertSeasonHistory(history)

        // Update career trophy counter if user won the league!
        val career = dao.getCareerState()
        if (career != null && career.clubId == champion.id && career.leagueId == league.id) {
            dao.saveCareerState(career.copy(trophiesWon = career.trophiesWon + 1))
        }
        return history
    }

    /**
     * Rolls a league over into a brand-new season with automatic promotion/relegation rotation!
     */
    suspend fun startNewSeason(leagueId: String): Int = withContext(Dispatchers.IO) {
        val league = dao.getLeagueById(leagueId) ?: return@withContext 1
        val oldSeason = league.currentSeason
        val newSeason = oldSeason + 1

        val table = dao.getStandings(leagueId, oldSeason)
        val clubs = dao.getClubsByLeague(leagueId).toMutableList()
        val career = dao.getCareerState()

        // Apply automatic promotion/relegation (protecting user's career club by keeping them in league or cycling others)
        if (league.hasPromotionRelegation && table.size >= league.relegatedCount) {
            val pool = LeagueSeedData.promotedPoolNames[leagueId].orEmpty()
            val bottom = table.takeLast(league.relegatedCount)
            val updates = mutableListOf<ClubEntity>()

            bottom.forEachIndexed { idx, standing ->
                val club = clubs.firstOrNull { it.id == standing.clubId } ?: return@forEachIndexed
                if (career?.clubId != club.id && idx < pool.size) {
                    val incoming = pool[idx]
                    val updated = club.copy(
                        name = incoming.first,
                        shortName = incoming.second,
                        stadiumName = incoming.third,
                        overallRating = max(72, club.overallRating - 1),
                        isPromotedThisSeason = true,
                    )
                    updates.add(updated)
                }
            }
            if (updates.isNotEmpty()) {
                dao.updateClubs(updates)
            }
        }

        val freshClubs = dao.getClubsByLeague(leagueId)
        dao.resetPlayerStatsForLeague(leagueId)
        dao.deleteStandingsForSeason(leagueId, newSeason)
        dao.deleteFixturesForSeason(leagueId, newSeason)

        val newStandings = freshClubs.map { StandingEntity(leagueId = leagueId, season = newSeason, clubId = it.id) }
        dao.insertStandings(newStandings)
        val newFixtures = FixtureGenerator.generateSeasonFixtures(leagueId, newSeason, freshClubs)
        dao.insertFixtures(newFixtures)

        dao.updateLeague(league.copy(currentSeason = newSeason, currentMatchday = 1))
        if (career != null && career.leagueId == leagueId) {
            dao.saveCareerState(career.copy(season = newSeason))
        }
        return@withContext newSeason
    }

    // --- KNOCKOUT TOURNAMENT (Chaina Champions Cup - 16 elite clubs across all 6 leagues) ---
    suspend fun createNewTournament() = withContext(Dispatchers.IO) {
        val all = dao.getAllClubs()
        createNewTournamentInternal(all)
    }

    private suspend fun createNewTournamentInternal(allClubs: List<ClubEntity>) {
        dao.clearTournament()
        // Pick top clubs across all 6 leagues so Chaina Super League champions clash with European giants
        val byLeague = allClubs.groupBy { it.leagueId }
        val contenders = mutableListOf<ClubEntity>()
        val picks = mapOf(
            LeagueSeedData.LEAGUE_CSL to 4,
            LeagueSeedData.LEAGUE_ENG to 3,
            LeagueSeedData.LEAGUE_ESP to 3,
            LeagueSeedData.LEAGUE_ITA to 2,
            LeagueSeedData.LEAGUE_GER to 2,
            LeagueSeedData.LEAGUE_FRA to 2,
        )
        picks.forEach { (lid, count) ->
            contenders.addAll(byLeague[lid].orEmpty().sortedByDescending { it.overallRating }.take(count))
        }
        val shuffled = contenders.shuffled(Random(System.currentTimeMillis())).take(16)
        if (shuffled.size < 16) return

        val matches = mutableListOf<TournamentMatchEntity>()
        // Round 1 (R16): 8 matches
        for (i in 0 until 8) {
            matches.add(
                TournamentMatchEntity(
                    roundNumber = 1,
                    slotIndex = i,
                    homeClubId = shuffled[i * 2].id,
                    awayClubId = shuffled[i * 2 + 1].id,
                )
            )
        }
        // Round 2 (QF): 4 matches
        for (i in 0 until 4) {
            matches.add(TournamentMatchEntity(roundNumber = 2, slotIndex = i, homeClubId = null, awayClubId = null))
        }
        // Round 3 (SF): 2 matches
        for (i in 0 until 2) {
            matches.add(TournamentMatchEntity(roundNumber = 3, slotIndex = i, homeClubId = null, awayClubId = null))
        }
        // Round 4 (Final): 1 match
        matches.add(TournamentMatchEntity(roundNumber = 4, slotIndex = 0, homeClubId = null, awayClubId = null))

        dao.insertTournamentMatches(matches)
    }

    suspend fun simulateTournamentMatch(matchId: Long) = withContext(Dispatchers.IO) {
        val m = dao.getTournamentMatchById(matchId) ?: return@withContext
        val homeId = m.homeClubId ?: return@withContext
        val awayId = m.awayClubId ?: return@withContext
        if (m.isPlayed) return@withContext

        val home = dao.getClubById(homeId) ?: return@withContext
        val away = dao.getClubById(awayId) ?: return@withContext
        val rng = Random(matchId * 31337L + System.nanoTime())

        var hs = sampleGoals((1.3 + (home.attackRating - away.defenseRating) * 0.045).coerceIn(0.4, 3.6), rng)
        var as_ = sampleGoals((1.2 + (away.attackRating - home.defenseRating) * 0.045).coerceIn(0.4, 3.6), rng)
        // Knockout tiebreaker (extra time / penalties)
        if (hs == as_) {
            if (rng.nextInt(home.overallRating + away.overallRating) < home.overallRating) hs++ else as_++
        }
        recordTournamentMatchResult(matchId, hs, as_)
    }

    private suspend fun recordTournamentMatchResult(matchId: Long, homeScore: Int, awayScore: Int) {
        val m = dao.getTournamentMatchById(matchId) ?: return
        val homeId = m.homeClubId ?: return
        val awayId = m.awayClubId ?: return
        val winner = if (homeScore >= awayScore) homeId else awayId

        dao.updateTournamentMatch(
            m.copy(
                homeScore = homeScore,
                awayScore = awayScore,
                winnerClubId = winner,
                isPlayed = true,
            )
        )

        // Advance winner into next round bracket slot
        if (m.roundNumber < 4) {
            val all = dao.getTournamentMatches()
            val nextRound = m.roundNumber + 1
            val targetSlot = m.slotIndex / 2
            val isHomeSlot = (m.slotIndex % 2) == 0
            val nextMatch = all.firstOrNull { it.roundNumber == nextRound && it.slotIndex == targetSlot }
            if (nextMatch != null) {
                dao.updateTournamentMatch(
                    if (isHomeSlot) nextMatch.copy(homeClubId = winner) else nextMatch.copy(awayClubId = winner)
                )
            }
        }
    }
}
