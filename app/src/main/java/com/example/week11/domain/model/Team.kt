package com.example.week11.domain.model

import java.time.Year

data class Team(
    override val name: String,
    val country: String,
    val league: String,
    val stadium: String,
    val foundedYear: Int,
) : SoccerEntity {

    override val id: String = createEntityId("team", name)

    init {
        name.requireField("Team name")
        country.requireField("Country")
        league.requireField("League")
        stadium.requireField("Stadium")
        foundedYear.requireInRange("Founded year", 1850..Year.now().value)
    }
}
