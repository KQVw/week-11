package com.example.week11.ui.soccer

import com.example.week11.data.repository.MatchRepository
import com.example.week11.data.repository.PlayerRepository
import com.example.week11.data.repository.TeamRepository
import com.example.week11.domain.model.Match
import com.example.week11.domain.model.Player
import com.example.week11.domain.model.Team
import java.time.LocalDate

const val ALL_FILTER = "All"

enum class SoccerTab(
    val title: String,
    val queryHint: String,
    val filterTitle: String,
    val emptyMessage: String,
) {
    TEAMS(
        title = "Teams",
        queryHint = "Search clubs, countries, or leagues",
        filterTitle = "League focus",
        emptyMessage = "No teams match the current filters.",
    ),
    PLAYERS(
        title = "Players",
        queryHint = "Search players, positions, or clubs",
        filterTitle = "Club focus",
        emptyMessage = "No players match the current filters.",
    ),
    MATCHES(
        title = "Matches",
        queryHint = "Search fixtures, leagues, or venues",
        filterTitle = "Team focus",
        emptyMessage = "No matches match the current filters.",
    ),
}

enum class TeamSortOption(val label: String) {
    NAME("Name"),
    COUNTRY("Country"),
    FOUNDED_YEAR("Founded year"),
}

enum class PlayerSortOption(val label: String) {
    NAME("Name"),
    AGE("Age"),
    JERSEY_NUMBER("Jersey number"),
}

enum class MatchSortOption(val label: String) {
    DATE("Date"),
    LEAGUE("League"),
    HOME_TEAM("Home team"),
}

fun defaultSortKey(tab: SoccerTab): String {
    return when (tab) {
        SoccerTab.TEAMS -> TeamSortOption.NAME.name
        SoccerTab.PLAYERS -> PlayerSortOption.NAME.name
        SoccerTab.MATCHES -> MatchSortOption.DATE.name
    }
}

fun isControlStateDefault(
    tab: SoccerTab,
    query: String,
    selectedFilter: String,
    sortKey: String,
): Boolean {
    return query.trim().isEmpty() && selectedFilter == ALL_FILTER && sortKey == defaultSortKey(tab)
}

fun buildActiveSummary(
    tab: SoccerTab,
    query: String,
    selectedFilter: String,
    sortLabel: String,
): String {
    val parts = mutableListOf<String>()
    if (selectedFilter != ALL_FILTER) {
        parts += "${tab.filterTitle}: $selectedFilter"
    }
    if (query.trim().isNotEmpty()) {
        parts += "Search: ${query.trim()}"
    }
    parts += "Sort: $sortLabel"
    return parts.joinToString(separator = "  |  ")
}

fun collectTeamsWithIterator(repository: TeamRepository): List<Team> {
    val iterator = repository.teamIterator()
    return buildList {
        while (iterator.hasNext()) {
            add(iterator.next())
        }
    }
}

fun teamFilterOptions(repository: TeamRepository): List<String> {
    return listOf(ALL_FILTER) + collectTeamsWithIterator(repository)
        .map { team -> team.league }
        .distinct()
        .sorted()
}

fun playerFilterOptions(repository: PlayerRepository): List<String> {
    return listOf(ALL_FILTER) + repository.getAll()
        .map { player -> player.team }
        .distinct()
        .sorted()
}

fun matchFilterOptions(repository: MatchRepository): List<String> {
    return listOf(ALL_FILTER) + repository.getAll()
        .flatMap { match -> listOf(match.homeTeam, match.awayTeam) }
        .distinct()
        .sorted()
}

fun buildTeamResults(
    repository: TeamRepository,
    query: String,
    selectedLeague: String,
    sortOption: TeamSortOption,
): List<Team> {
    val baseTeams = if (selectedLeague == ALL_FILTER) {
        collectTeamsWithIterator(repository)
    } else {
        repository.filterByLeague(selectedLeague)
    }

    return baseTeams
        .searchBy(query) { team ->
            listOf(team.name, team.country, team.league, team.stadium, team.foundedYear.toString())
        }
        .sortedWith(teamComparator(sortOption))
}

fun buildPlayerResults(
    repository: PlayerRepository,
    query: String,
    selectedTeam: String,
    sortOption: PlayerSortOption,
): List<Player> {
    val basePlayers = if (selectedTeam == ALL_FILTER) {
        repository.getAll()
    } else {
        repository.filterByTeam(selectedTeam)
    }

    return basePlayers
        .searchBy(query) { player ->
            listOf(
                player.name,
                player.team,
                player.position,
                player.nationality,
                player.age.toString(),
                player.jerseyNumber.toString(),
            )
        }
        .sortedWith(playerComparator(sortOption))
}

fun buildMatchResults(
    repository: MatchRepository,
    query: String,
    selectedTeam: String,
    sortOption: MatchSortOption,
): List<Match> {
    val baseMatches = if (selectedTeam == ALL_FILTER) {
        repository.getAll()
    } else {
        repository.filterByTeam(selectedTeam)
    }

    return baseMatches
        .searchBy(query) { match ->
            listOf(match.homeTeam, match.awayTeam, match.league, match.score, match.date, match.venue)
        }
        .sortedWith(matchComparator(sortOption))
}

private fun teamComparator(sortOption: TeamSortOption): Comparator<Team> {
    return when (sortOption) {
        TeamSortOption.NAME -> compareBy<Team> { it.name.lowercase() }
        TeamSortOption.COUNTRY -> compareBy<Team>({ it.country.lowercase() }, { it.name.lowercase() })
        TeamSortOption.FOUNDED_YEAR -> compareBy<Team>({ it.foundedYear }, { it.name.lowercase() })
    }
}

private fun playerComparator(sortOption: PlayerSortOption): Comparator<Player> {
    return when (sortOption) {
        PlayerSortOption.NAME -> compareBy<Player> { it.name.lowercase() }
        PlayerSortOption.AGE -> compareByDescending<Player> { it.age }.thenBy { it.name.lowercase() }
        PlayerSortOption.JERSEY_NUMBER -> compareBy<Player>({ it.jerseyNumber }, { it.name.lowercase() })
    }
}

private fun matchComparator(sortOption: MatchSortOption): Comparator<Match> {
    return when (sortOption) {
        MatchSortOption.DATE -> compareByDescending<Match> { LocalDate.parse(it.date) }
            .thenBy { it.homeTeam.lowercase() }
        MatchSortOption.LEAGUE -> compareBy<Match>({ it.league.lowercase() }, { it.homeTeam.lowercase() })
        MatchSortOption.HOME_TEAM -> compareBy<Match>({ it.homeTeam.lowercase() }, { it.date })
    }
}

private fun <T> List<T>.searchBy(
    query: String,
    searchableFields: (T) -> List<String>,
): List<T> {
    val normalizedQuery = query.trim()
    if (normalizedQuery.isEmpty()) {
        return this
    }

    return filter { item ->
        searchableFields(item).any { field ->
            field.contains(normalizedQuery, ignoreCase = true)
        }
    }
}
