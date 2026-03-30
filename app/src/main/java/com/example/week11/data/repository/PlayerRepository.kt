package com.example.week11.data.repository

import com.example.week11.data.provider.DataProvider
import com.example.week11.domain.model.Player

class PlayerRepository(
    provider: DataProvider<Player> = DataProvider.createPlayerProvider(),
) : Repository<Player>(provider.getAll()) {

    fun filterByTeam(team: String): List<Player> {
        val normalizedTeam = team.trim()
        require(normalizedTeam.isNotEmpty()) { "Team must not be blank." }
        return filter { player -> player.team.equals(normalizedTeam, ignoreCase = true) }
    }
}
