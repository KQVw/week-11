package com.example.week11.data.repository

import com.example.week11.domain.model.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryTest {

    private fun createTeamRepository(): Repository<Team> {
        return Repository(
            initialItems = listOf(
                Team(
                    name = "FC Barcelona",
                    country = "Spain",
                    league = "La Liga",
                    stadium = "Camp Nou",
                    foundedYear = 1899,
                ),
                Team(
                    name = "Bayern Munich",
                    country = "Germany",
                    league = "Bundesliga",
                    stadium = "Allianz Arena",
                    foundedYear = 1900,
                ),
            )
        )
    }

    @Test
    fun getAll_returnsSeededItems() {
        val repository = createTeamRepository()

        assertEquals(2, repository.size())
        assertEquals("FC Barcelona", repository.getAll().first().name)
    }

    @Test
    fun add_rejectsDuplicateIds() {
        val repository = createTeamRepository()

        val exception = org.junit.Assert.assertThrows(DuplicateEntityException::class.java) {
            repository.add(
                Team(
                    name = "FC Barcelona",
                    country = "Spain",
                    league = "La Liga",
                    stadium = "Camp Nou",
                    foundedYear = 1899,
                )
            )
        }

        assertTrue(exception.message!!.contains("team-fc-barcelona"))
    }

    @Test
    fun filter_returnsMatchingItems() {
        val repository = createTeamRepository()

        val filteredTeams = repository.filter { team -> team.league == "Bundesliga" }

        assertEquals(1, filteredTeams.size)
        assertEquals("Bayern Munich", filteredTeams.single().name)
    }

    @Test
    fun findById_returnsNullWhenEntityDoesNotExist() {
        val repository = createTeamRepository()

        assertNull(repository.findById("team-ajax-amsterdam"))
    }
}
