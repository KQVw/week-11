package com.example.week11.data.iterator

import com.example.week11.data.provider.DataProvider
import com.example.week11.data.repository.TeamRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TeamIteratorTest {

    @Test
    fun iterator_traversesAllTeamsInOrder() {
        val repository = TeamRepository(DataProvider.createTeamProvider())
        val iterator = repository.teamIterator()

        val visitedTeams = mutableListOf<String>()
        while (iterator.hasNext()) {
            visitedTeams += iterator.next().name
        }

        assertEquals(
            listOf(
                "FC Barcelona",
                "Manchester United",
                "Bayern Munich",
                "Juventus",
                "Paris Saint-Germain",
                "Ajax Amsterdam",
                "River Plate",
                "Flamengo",
            ),
            visitedTeams
        )
    }

    @Test
    fun iterator_throwsWhenAdvancedPastEnd() {
        val iterator = TeamRepository(DataProvider.createTeamProvider()).teamIterator()

        while (iterator.hasNext()) {
            iterator.next()
        }

        assertThrows(NoSuchElementException::class.java) {
            iterator.next()
        }
    }
}
