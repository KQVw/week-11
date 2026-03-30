package com.example.week11.ui.soccer

import com.example.week11.data.provider.DataProvider
import com.example.week11.data.repository.MatchRepository
import com.example.week11.data.repository.PlayerRepository
import com.example.week11.data.repository.TeamRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SoccerDashboardStateTest {

    private val teamRepository = TeamRepository(DataProvider.createTeamProvider())
    private val playerRepository = PlayerRepository(DataProvider.createPlayerProvider())
    private val matchRepository = MatchRepository(DataProvider.createMatchProvider())

    @Test
    fun collectTeamsWithIterator_readsEveryTeamInOrder() {
        val teams = collectTeamsWithIterator(teamRepository)

        assertEquals(8, teams.size)
        assertEquals("FC Barcelona", teams.first().name)
        assertEquals("Flamengo", teams.last().name)
    }

    @Test
    fun defaultSortKey_returnsExpectedDefaults() {
        assertEquals(TeamSortOption.NAME.name, defaultSortKey(SoccerTab.TEAMS))
        assertEquals(PlayerSortOption.NAME.name, defaultSortKey(SoccerTab.PLAYERS))
        assertEquals(MatchSortOption.DATE.name, defaultSortKey(SoccerTab.MATCHES))
    }

    @Test
    fun isControlStateDefault_detectsDefaultAndCustomStates() {
        assertTrue(
            isControlStateDefault(
                tab = SoccerTab.TEAMS,
                query = "",
                selectedFilter = ALL_FILTER,
                sortKey = TeamSortOption.NAME.name,
            )
        )

        assertFalse(
            isControlStateDefault(
                tab = SoccerTab.TEAMS,
                query = "Spain",
                selectedFilter = ALL_FILTER,
                sortKey = TeamSortOption.NAME.name,
            )
        )
    }

    @Test
    fun buildActiveSummary_reflectsSearchFilterAndSort() {
        val summary = buildActiveSummary(
            tab = SoccerTab.MATCHES,
            query = "Paris",
            selectedFilter = "Paris Saint-Germain",
            sortLabel = "Date",
        )

        assertEquals("Team focus: Paris Saint-Germain  |  Search: Paris  |  Sort: Date", summary)
    }

    @Test
    fun buildTeamResults_combinesLeagueFilterSearchAndSorting() {
        val teams = buildTeamResults(
            repository = teamRepository,
            query = "Spain",
            selectedLeague = "La Liga",
            sortOption = TeamSortOption.NAME,
        )

        assertEquals(listOf("FC Barcelona"), teams.map { team -> team.name })
    }

    @Test
    fun buildPlayerResults_sortsTeamPlayersByDescendingAge() {
        val players = buildPlayerResults(
            repository = playerRepository,
            query = "",
            selectedTeam = "Bayern Munich",
            sortOption = PlayerSortOption.AGE,
        )

        assertEquals(
            listOf("Manuel Neuer", "Robert Lewandowski", "Joshua Kimmich"),
            players.map { player -> player.name }
        )
    }

    @Test
    fun buildMatchResults_returnsNewestMatchesFirst() {
        val matches = buildMatchResults(
            repository = matchRepository,
            query = "Champions League",
            selectedTeam = ALL_FILTER,
            sortOption = MatchSortOption.DATE,
        )

        assertEquals("Manchester City", matches.first().homeTeam)
        assertEquals("2023-03-08", matches.first().date)
    }

    @Test
    fun matchFilterOptions_startWithAllAndContainTrackedTeams() {
        val filters = matchFilterOptions(matchRepository)

        assertEquals(ALL_FILTER, filters.first())
        assertTrue(filters.contains("Paris Saint-Germain"))
        assertTrue(filters.contains("Real Madrid"))
    }
}
