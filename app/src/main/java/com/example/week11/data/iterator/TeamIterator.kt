package com.example.week11.data.iterator

import com.example.week11.domain.model.Team

class TeamIterator(
    private val teams: List<Team>,
) : CustomIterator<Team>, Iterator<Team> {

    private var currentIndex = 0

    override fun hasNext(): Boolean = currentIndex < teams.size

    override fun next(): Team {
        if (!hasNext()) {
            throw NoSuchElementException("No more teams are available in the iterator.")
        }
        return teams[currentIndex++]
    }
}
