package com.example.week11.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoccerEntityValidationTest {

    @Test
    fun team_generatesStableIdFromName() {
        val team = Team(
            name = "Paris Saint-Germain",
            country = "France",
            league = "Ligue 1",
            stadium = "Parc des Princes",
            foundedYear = 1970,
        )

        assertEquals("team-paris-saint-germain", team.id)
    }

    @Test
    fun player_rejectsInvalidAge() {
        val exception = org.junit.Assert.assertThrows(InvalidSoccerDataException::class.java) {
            Player(
                name = "Too Young Prospect",
                age = 10,
                nationality = "Spain",
                position = "Forward",
                team = "FC Barcelona",
                jerseyNumber = 9,
            )
        }

        assertTrue(exception.message!!.contains("Age"))
    }

    @Test
    fun match_rejectsSameTeamOnBothSides() {
        val exception = org.junit.Assert.assertThrows(InvalidSoccerDataException::class.java) {
            Match(
                homeTeam = "FC Barcelona",
                awayTeam = "FC Barcelona",
                score = "2-1",
                league = "La Liga",
                date = "2023-04-10",
                venue = "Camp Nou",
            )
        }

        assertTrue(exception.message!!.contains("different"))
    }

    @Test
    fun match_requiresIsoDateFormat() {
        val exception = org.junit.Assert.assertThrows(InvalidSoccerDataException::class.java) {
            Match(
                homeTeam = "FC Barcelona",
                awayTeam = "Real Madrid",
                score = "2-1",
                league = "La Liga",
                date = "10/04/2023",
                venue = "Camp Nou",
            )
        }

        assertTrue(exception.message!!.contains("yyyy-MM-dd"))
    }
}
