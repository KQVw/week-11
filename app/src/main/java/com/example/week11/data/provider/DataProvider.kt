package com.example.week11.data.provider

import com.example.week11.domain.model.Match
import com.example.week11.domain.model.Player
import com.example.week11.domain.model.SoccerEntity
import com.example.week11.domain.model.Team

class DataProvider<T : SoccerEntity>(
    private val itemsFactory: () -> List<T>,
) {

    fun getAll(): List<T> = itemsFactory().toList()

    fun getById(id: String): T? {
        val normalizedId = id.trim()
        require(normalizedId.isNotEmpty()) { "Entity id must not be blank." }
        return getAll().firstOrNull { item -> item.id == normalizedId }
    }

    fun filter(predicate: (T) -> Boolean): List<T> = getAll().filter(predicate)

    companion object {
        fun createTeamProvider(): DataProvider<Team> = DataProvider(::createSampleTeams)

        fun createPlayerProvider(): DataProvider<Player> = DataProvider(::createSamplePlayers)

        fun createMatchProvider(): DataProvider<Match> = DataProvider(::createSampleMatches)

        fun createSampleTeams(): List<Team> = listOf(
            Team("FC Barcelona", "Spain", "La Liga", "Camp Nou", 1899),
            Team("Manchester United", "England", "Premier League", "Old Trafford", 1878),
            Team("Bayern Munich", "Germany", "Bundesliga", "Allianz Arena", 1900),
            Team("Juventus", "Italy", "Serie A", "Allianz Stadium", 1897),
            Team("Paris Saint-Germain", "France", "Ligue 1", "Parc des Princes", 1970),
            Team("Ajax Amsterdam", "Netherlands", "Eredivisie", "Johan Cruyff Arena", 1900),
            Team("River Plate", "Argentina", "Primera Division", "El Monumental", 1901),
            Team("Flamengo", "Brazil", "Brasileirao", "Maracana", 1895),
        )

        fun createSamplePlayers(): List<Player> = listOf(
            Player("Lionel Messi", 34, "Argentina", "Forward", "FC Barcelona", 10),
            Player("Cristiano Ronaldo", 36, "Portugal", "Forward", "Juventus", 7),
            Player("Robert Lewandowski", 32, "Poland", "Forward", "Bayern Munich", 9),
            Player("Kevin De Bruyne", 29, "Belgium", "Midfielder", "Manchester City", 17),
            Player("Virgil van Dijk", 30, "Netherlands", "Defender", "Liverpool", 4),
            Player("Manuel Neuer", 35, "Germany", "Goalkeeper", "Bayern Munich", 1),
            Player("Kylian Mbappe", 22, "France", "Forward", "Paris Saint-Germain", 7),
            Player("Erling Haaland", 20, "Norway", "Forward", "Borussia Dortmund", 9),
            Player("Bruno Fernandes", 26, "Portugal", "Midfielder", "Manchester United", 18),
            Player("Joshua Kimmich", 26, "Germany", "Midfielder", "Bayern Munich", 6),
            Player("Jan Oblak", 28, "Slovenia", "Goalkeeper", "Atletico Madrid", 13),
            Player("Neymar Jr.", 29, "Brazil", "Forward", "Paris Saint-Germain", 10),
        )

        fun createSampleMatches(): List<Match> = listOf(
            Match("FC Barcelona", "Real Madrid", "2-1", "La Liga", "2023-04-10", "Camp Nou"),
            Match("Manchester United", "Liverpool", "0-3", "Premier League", "2023-03-15", "Old Trafford"),
            Match("Bayern Munich", "Borussia Dortmund", "4-2", "Bundesliga", "2023-04-01", "Allianz Arena"),
            Match("Juventus", "AC Milan", "1-1", "Serie A", "2023-03-20", "Allianz Stadium"),
            Match("Paris Saint-Germain", "Lyon", "3-0", "Ligue 1", "2023-04-05", "Parc des Princes"),
            Match("FC Barcelona", "Bayern Munich", "0-3", "Champions League", "2023-02-28", "Camp Nou"),
            Match("Manchester City", "Paris Saint-Germain", "2-1", "Champions League", "2023-03-08", "Etihad Stadium"),
            Match("Liverpool", "Ajax Amsterdam", "1-0", "Champions League", "2023-03-01", "Anfield"),
        )
    }
}
