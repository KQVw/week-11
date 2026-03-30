package com.example.week11.data.provider

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class DataProviderTest {

    @Test
    fun teamProvider_returnsExpectedHardcodedTeams() {
        val provider = DataProvider.createTeamProvider()

        val teams = provider.getAll()

        assertEquals(8, teams.size)
        assertEquals("FC Barcelona", teams.first().name)
        assertEquals("Flamengo", teams.last().name)
    }

    @Test
    fun playerProvider_canFindEntityByGeneratedId() {
        val provider = DataProvider.createPlayerProvider()

        val player = provider.getById("player-neymar-jr-paris-saint-germain-10")

        assertNotNull(player)
        assertEquals("Neymar Jr.", player!!.name)
    }

    @Test
    fun matchProvider_filtersUsingGenericLambda() {
        val provider = DataProvider.createMatchProvider()

        val championsLeagueMatches = provider.filter { match -> match.league == "Champions League" }

        assertEquals(3, championsLeagueMatches.size)
    }
}
