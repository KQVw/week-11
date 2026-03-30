package com.example.week11.domain.model

data class Player(
    override val name: String,
    val age: Int,
    val nationality: String,
    val position: String,
    val team: String,
    val jerseyNumber: Int,
) : SoccerEntity {

    override val id: String = createEntityId("player", name, team, jerseyNumber.toString())

    init {
        name.requireField("Player name")
        age.requireInRange("Age", 15..60)
        nationality.requireField("Nationality")
        position.requireField("Position")
        team.requireField("Team")
        jerseyNumber.requireInRange("Jersey number", 1..99)
    }
}
