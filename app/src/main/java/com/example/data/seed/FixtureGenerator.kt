package com.example.data.seed

import com.example.data.local.ClubEntity
import com.example.data.local.FixtureEntity

object FixtureGenerator {
    /**
     * Generates a balanced double round-robin schedule (Home & Away) using the circle method.
     * For 20 clubs, creates 38 matchdays × 10 matches = 380 fixtures.
     */
    fun generateSeasonFixtures(
        leagueId: String,
        season: Int,
        clubs: List<ClubEntity>,
    ): List<FixtureEntity> {
        val list = clubs.map { it.id }.toMutableList()
        if (list.size % 2 != 0) list.add(-1L) // Bye placeholder if odd
        val n = list.size
        val roundsPerLeg = n - 1
        val matchesPerRound = n / 2
        val fixtures = mutableListOf<FixtureEntity>()

        // First half (Matchdays 1..19)
        for (round in 0 until roundsPerLeg) {
            for (match in 0 until matchesPerRound) {
                val a = list[match]
                val b = list[n - 1 - match]
                if (a != -1L && b != -1L) {
                    val swap = (round % 2 == 1 && match == 0) || (match % 2 == 1)
                    val home = if (swap) b else a
                    val away = if (swap) a else b
                    fixtures.add(
                        FixtureEntity(
                            leagueId = leagueId,
                            season = season,
                            matchday = round + 1,
                            homeClubId = home,
                            awayClubId = away,
                        )
                    )
                }
            }
            // Rotate all except index 0
            val last = list.removeAt(n - 1)
            list.add(1, last)
        }

        // Second half (reversed home/away, Matchdays 20..38)
        val firstLeg = fixtures.toList()
        for (fx in firstLeg) {
            fixtures.add(
                FixtureEntity(
                    leagueId = leagueId,
                    season = season,
                    matchday = fx.matchday + roundsPerLeg,
                    homeClubId = fx.awayClubId,
                    awayClubId = fx.homeClubId,
                )
            )
        }
        return fixtures
    }
}
