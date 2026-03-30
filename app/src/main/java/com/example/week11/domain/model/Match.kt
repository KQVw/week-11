package com.example.week11.domain.model

data class Match(
    val homeTeam: String,
    val awayTeam: String,
    val score: String,
    val league: String,
    val date: String,
    val venue: String,
) : SoccerEntity {

    override val name: String = "${homeTeam.requireField("Home team")} vs ${awayTeam.requireField("Away team")}"
    override val id: String = createEntityId("match", homeTeam, awayTeam, date)

    init {
        val validatedHomeTeam = homeTeam.requireField("Home team")
        val validatedAwayTeam = awayTeam.requireField("Away team")

        if (validatedHomeTeam.equals(validatedAwayTeam, ignoreCase = true)) {
            throw InvalidSoccerDataException("Home team and away team must be different.")
        }

        score.requireScore("Score")
        league.requireField("League")
        date.requireIsoDate("Date")
        venue.requireField("Venue")
    }
}
