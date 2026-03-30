package com.example.week11.data.repository

import com.example.week11.data.provider.DataProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SoccerRepositoryTest {

    @Test
    fun teamRepository_filtersTeamsByLeague() {
        val repository = TeamRepository(DataProvider.createTeamProvider())

        val teams = repository.filterByLeague("bundesliga")

        assertEquals(1, teams.size)
        assertEquals("Bayern Munich", teams.single().name)
    }

    @Test
    fun playerRepository_filtersPlayersByTeam() {
        val repository = PlayerRepository(DataProvider.createPlayerProvider())

        val players = repository.filterByTeam("Bayern Munich")

        assertEquals(3, players.size)
    }

    @Test
    fun matchRepository_returnsMatchesForHomeOrAwayTeam() {
        val repository = MatchRepository(DataProvider.createMatchProvider())

        val matches = repository.filterByTeam("Paris Saint-Germain")

        assertEquals(2, matches.size)
    }

    @Test
    fun teamRepository_rejectsBlankLeagueFilters() {
        val repository = TeamRepository(DataProvider.createTeamProvider())

        assertThrows(IllegalArgumentException::class.java) {
            repository.filterByLeague("   ")
        }
    }
}
