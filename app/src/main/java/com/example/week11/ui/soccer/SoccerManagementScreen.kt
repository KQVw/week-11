package com.example.week11.ui.soccer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.week11.data.repository.MatchRepository
import com.example.week11.data.repository.PlayerRepository
import com.example.week11.data.repository.TeamRepository
import com.example.week11.domain.model.Match
import com.example.week11.domain.model.Player
import com.example.week11.domain.model.Team

@Composable
fun SoccerManagementScreen(
    modifier: Modifier = Modifier,
) {
    val teamRepository = remember { TeamRepository() }
    val playerRepository = remember { PlayerRepository() }
    val matchRepository = remember { MatchRepository() }

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var teamQuery by rememberSaveable { mutableStateOf("") }
    var playerQuery by rememberSaveable { mutableStateOf("") }
    var matchQuery by rememberSaveable { mutableStateOf("") }
    var teamSort by rememberSaveable { mutableStateOf(TeamSortOption.NAME.name) }
    var playerSort by rememberSaveable { mutableStateOf(PlayerSortOption.NAME.name) }
    var matchSort by rememberSaveable { mutableStateOf(MatchSortOption.DATE.name) }
    var teamFilter by rememberSaveable { mutableStateOf(ALL_FILTER) }
    var playerFilter by rememberSaveable { mutableStateOf(ALL_FILTER) }
    var matchFilter by rememberSaveable { mutableStateOf(ALL_FILTER) }

    val selectedTab = SoccerTab.entries[selectedTabIndex]
    val iteratedTeams = remember(teamRepository) { collectTeamsWithIterator(teamRepository) }
    val teamFilters = remember(teamRepository) { teamFilterOptions(teamRepository) }
    val playerFilters = remember(playerRepository) { playerFilterOptions(playerRepository) }
    val matchFilters = remember(matchRepository) { matchFilterOptions(matchRepository) }

    val teamResults by remember(teamQuery, teamSort, teamFilter, teamRepository) {
        derivedStateOf {
            buildTeamResults(
                repository = teamRepository,
                query = teamQuery,
                selectedLeague = teamFilter,
                sortOption = TeamSortOption.valueOf(teamSort),
            )
        }
    }
    val playerResults by remember(playerQuery, playerSort, playerFilter, playerRepository) {
        derivedStateOf {
            buildPlayerResults(
                repository = playerRepository,
                query = playerQuery,
                selectedTeam = playerFilter,
                sortOption = PlayerSortOption.valueOf(playerSort),
            )
        }
    }
    val matchResults by remember(matchQuery, matchSort, matchFilter, matchRepository) {
        derivedStateOf {
            buildMatchResults(
                repository = matchRepository,
                query = matchQuery,
                selectedTeam = matchFilter,
                sortOption = MatchSortOption.valueOf(matchSort),
            )
        }
    }

    val activeQuery = when (selectedTab) {
        SoccerTab.TEAMS -> teamQuery
        SoccerTab.PLAYERS -> playerQuery
        SoccerTab.MATCHES -> matchQuery
    }
    val activeFilter = when (selectedTab) {
        SoccerTab.TEAMS -> teamFilter
        SoccerTab.PLAYERS -> playerFilter
        SoccerTab.MATCHES -> matchFilter
    }
    val activeFilters = when (selectedTab) {
        SoccerTab.TEAMS -> teamFilters
        SoccerTab.PLAYERS -> playerFilters
        SoccerTab.MATCHES -> matchFilters
    }
    val activeSortChoices = when (selectedTab) {
        SoccerTab.TEAMS -> TeamSortOption.entries.map { option -> option.name to option.label }
        SoccerTab.PLAYERS -> PlayerSortOption.entries.map { option -> option.name to option.label }
        SoccerTab.MATCHES -> MatchSortOption.entries.map { option -> option.name to option.label }
    }
    val activeSortKey = when (selectedTab) {
        SoccerTab.TEAMS -> teamSort
        SoccerTab.PLAYERS -> playerSort
        SoccerTab.MATCHES -> matchSort
    }
    val activeSortLabel = activeSortChoices.first { option -> option.first == activeSortKey }.second
    val activeResultCount = when (selectedTab) {
        SoccerTab.TEAMS -> teamResults.size
        SoccerTab.PLAYERS -> playerResults.size
        SoccerTab.MATCHES -> matchResults.size
    }
    val canResetControls = !isControlStateDefault(
        tab = selectedTab,
        query = activeQuery,
        selectedFilter = activeFilter,
        sortKey = activeSortKey,
    )
    val activeSummary = buildActiveSummary(
        tab = selectedTab,
        query = activeQuery,
        selectedFilter = activeFilter,
        sortLabel = activeSortLabel,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                            MaterialTheme.colorScheme.background,
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                OverviewHero(
                    totalTeams = iteratedTeams.size,
                    totalPlayers = playerRepository.size(),
                    totalMatches = matchRepository.size(),
                    selectedTab = selectedTab,
                )
                Spacer(modifier = Modifier.height(16.dp))
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                ) {
                    SoccerTab.entries.forEachIndexed { index, tab ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = { Text(tab.title) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                SearchAndFilterPanel(
                    selectedTab = selectedTab,
                    query = activeQuery,
                    onQueryChange = { newValue ->
                        when (selectedTab) {
                            SoccerTab.TEAMS -> teamQuery = newValue
                            SoccerTab.PLAYERS -> playerQuery = newValue
                            SoccerTab.MATCHES -> matchQuery = newValue
                        }
                    },
                    filterOptions = activeFilters,
                    selectedFilter = activeFilter,
                    onFilterSelected = { selectedValue ->
                        when (selectedTab) {
                            SoccerTab.TEAMS -> teamFilter = selectedValue
                            SoccerTab.PLAYERS -> playerFilter = selectedValue
                            SoccerTab.MATCHES -> matchFilter = selectedValue
                        }
                    },
                    sortLabel = activeSortLabel,
                    sortChoices = activeSortChoices,
                    onSortSelected = { selectedValue ->
                        when (selectedTab) {
                            SoccerTab.TEAMS -> teamSort = selectedValue
                            SoccerTab.PLAYERS -> playerSort = selectedValue
                            SoccerTab.MATCHES -> matchSort = selectedValue
                        }
                    },
                    summaryText = activeSummary,
                    canReset = canResetControls,
                    onReset = {
                        when (selectedTab) {
                            SoccerTab.TEAMS -> {
                                teamQuery = ""
                                teamFilter = ALL_FILTER
                                teamSort = defaultSortKey(SoccerTab.TEAMS)
                            }
                            SoccerTab.PLAYERS -> {
                                playerQuery = ""
                                playerFilter = ALL_FILTER
                                playerSort = defaultSortKey(SoccerTab.PLAYERS)
                            }
                            SoccerTab.MATCHES -> {
                                matchQuery = ""
                                matchFilter = ALL_FILTER
                                matchSort = defaultSortKey(SoccerTab.MATCHES)
                            }
                        }
                    },
                )
                Spacer(modifier = Modifier.height(12.dp))
                SectionStatus(
                    selectedTab = selectedTab,
                    resultCount = activeResultCount,
                    iteratorCount = iteratedTeams.size,
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    when (selectedTab) {
                        SoccerTab.TEAMS -> {
                            if (teamResults.isEmpty()) {
                                item {
                                    EmptyStateCard(message = selectedTab.emptyMessage)
                                }
                            } else {
                                items(teamResults, key = { team -> team.id }) { team ->
                                    TeamCard(team = team)
                                }
                            }
                        }

                        SoccerTab.PLAYERS -> {
                            if (playerResults.isEmpty()) {
                                item {
                                    EmptyStateCard(message = selectedTab.emptyMessage)
                                }
                            } else {
                                items(playerResults, key = { player -> player.id }) { player ->
                                    PlayerCard(player = player)
                                }
                            }
                        }

                        SoccerTab.MATCHES -> {
                            if (matchResults.isEmpty()) {
                                item {
                                    EmptyStateCard(message = selectedTab.emptyMessage)
                                }
                            } else {
                                items(matchResults, key = { match -> match.id }) { match ->
                                    MatchCard(match = match)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewHero(
    totalTeams: Int,
    totalPlayers: Int,
    totalMatches: Int,
    selectedTab: SoccerTab,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                    )
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Soccer Hub",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Repository-backed browsing with lambda search, custom sorting, and tabbed views for clubs, players, and fixtures.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item { StatPill(label = "Teams", value = totalTeams.toString()) }
                item { StatPill(label = "Players", value = totalPlayers.toString()) }
                item { StatPill(label = "Matches", value = totalMatches.toString()) }
                item { StatPill(label = "Live view", value = selectedTab.title) }
            }
        }
    }
}

@Composable
private fun SearchAndFilterPanel(
    selectedTab: SoccerTab,
    query: String,
    onQueryChange: (String) -> Unit,
    filterOptions: List<String>,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    sortLabel: String,
    sortChoices: List<Pair<String, String>>,
    onSortSelected: (String) -> Unit,
    summaryText: String,
    canReset: Boolean,
    onReset: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(selectedTab.queryHint) },
                singleLine = true,
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedTab.filterTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Selected: $selectedFilter",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    SortMenu(
                        selectedLabel = sortLabel,
                        sortChoices = sortChoices,
                        onSortSelected = onSortSelected,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = summaryText,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TextButton(
                        enabled = canReset,
                        onClick = onReset,
                    ) {
                        Text("Reset")
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filterOptions) { option ->
                    FilterChip(
                        selected = option == selectedFilter,
                        onClick = { onFilterSelected(option) },
                        label = {
                            Text(
                                text = option,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SortMenu(
    selectedLabel: String,
    sortChoices: List<Pair<String, String>>,
    onSortSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        TextButton(onClick = { expanded = true }) {
            Text(text = "Sort: $selectedLabel")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            sortChoices.forEach { (key, label) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        onSortSelected(key)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SectionStatus(
    selectedTab: SoccerTab,
    resultCount: Int,
    iteratorCount: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = selectedTab.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "$resultCount results ready",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = "TeamIterator traversed $iteratorCount clubs",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun TeamCard(team: Team) {
    DetailCard(
        title = team.name,
        subtitle = "${team.country} | ${team.league}",
        details = listOf(
            "Stadium" to team.stadium,
            "Founded" to team.foundedYear.toString(),
        ),
    )
}

@Composable
private fun PlayerCard(player: Player) {
    DetailCard(
        title = player.name,
        subtitle = "${player.position} | ${player.team}",
        details = listOf(
            "Nationality" to player.nationality,
            "Age" to player.age.toString(),
            "Jersey" to "#${player.jerseyNumber}",
        ),
    )
}

@Composable
private fun MatchCard(match: Match) {
    DetailCard(
        title = "${match.homeTeam} vs ${match.awayTeam}",
        subtitle = "${match.score} | ${match.league}",
        details = listOf(
            "Date" to match.date,
            "Venue" to match.venue,
        ),
    )
}

@Composable
private fun DetailCard(
    title: String,
    subtitle: String,
    details: List<Pair<String, String>>,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            details.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(message: String) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Nothing to show yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatPill(label: String, value: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

