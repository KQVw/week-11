package com.example.week11.data.repository

import com.example.week11.data.iterator.TeamIterator
import com.example.week11.data.provider.DataProvider
import com.example.week11.domain.model.Team

class TeamRepository(
    provider: DataProvider<Team> = DataProvider.createTeamProvider(),
) : Repository<Team>(provider.getAll()), Iterable<Team> {

    fun filterByLeague(league: String): List<Team> {
        val normalizedLeague = league.trim()
        require(normalizedLeague.isNotEmpty()) { "League must not be blank." }
        return filter { team -> team.league.equals(normalizedLeague, ignoreCase = true) }
    }

    fun teamIterator(): TeamIterator = TeamIterator(getAll())

    override fun iterator(): TeamIterator = teamIterator()
}
