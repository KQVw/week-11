package com.example.week11.data.repository

import com.example.week11.data.provider.DataProvider
import com.example.week11.domain.model.Match

class MatchRepository(
    provider: DataProvider<Match> = DataProvider.createMatchProvider(),
) : Repository<Match>(provider.getAll()) {

    fun filterByTeam(team: String): List<Match> {
        val normalizedTeam = team.trim()
        require(normalizedTeam.isNotEmpty()) { "Team must not be blank." }
        return filter { match ->
            match.homeTeam.equals(normalizedTeam, ignoreCase = true) ||
                match.awayTeam.equals(normalizedTeam, ignoreCase = true)
        }
    }
}
