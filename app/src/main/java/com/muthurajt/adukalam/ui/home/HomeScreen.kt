package com.muthurajt.adukalam.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.Player
import com.muthurajt.adukalam.ui.home.components.AppSettingsDemoCard
import com.muthurajt.adukalam.ui.home.components.HomeBottomNavigation
import com.muthurajt.adukalam.ui.home.components.HomeTopBar
import com.muthurajt.adukalam.ui.home.components.MatchBannerCard
import com.muthurajt.adukalam.ui.home.components.PlayersRosterCard
import com.muthurajt.adukalam.ui.match.FixtureGenerator
import com.muthurajt.adukalam.ui.match.MatchScoringScreen
import com.muthurajt.adukalam.ui.match.TournamentFixturesScreen
import com.muthurajt.adukalam.ui.match.TournamentSetupScreen
import com.muthurajt.adukalam.ui.players.AddPlayerDialog
import com.muthurajt.adukalam.ui.players.PlayersScreen
import com.muthurajt.adukalam.ui.theme.AdukalamTheme

data class FixtureData(
    val fixtures: List<Fixture>,
    val format: String,
    val tournamentType: String,
    val winPoints: Int,
    val bestOfSets: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    players: List<Player>,
    onAddPlayer: (Player) -> Unit,
    onUpdatePlayer: (Player) -> Unit,
    onTogglePlayerStatus: (String) -> Unit,
    onDeletePlayer: (String) -> Unit,
    onResetWelcomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }
    var showTournamentScreen by remember { mutableStateOf(false) }
    var tournamentSetupStep by remember { mutableIntStateOf(1) }
    var fixtureData by remember { mutableStateOf<FixtureData?>(null) }
    var activeMatchFixture by remember { mutableStateOf<Fixture?>(null) }
    var playerToEdit by remember { mutableStateOf<Player?>(null) }

    val activeCount = players.count { it.isActive }
    val activePlayers = players.filter { it.isActive }

    if (activeMatchFixture != null && fixtureData != null) {
        val fixture = activeMatchFixture!!
        val data = fixtureData!!
        val allTeams = data.fixtures.flatMap { listOf(it.team1, it.team2) }.distinct()
        MatchScoringScreen(
            fixture = fixture,
            winPoints = data.winPoints,
            bestOfSets = data.bestOfSets,
            allTeams = allTeams,
            allFixtures = data.fixtures,
            onBackClick = { activeMatchFixture = null },
            onMatchCompleted = { winner, score ->
                val updatedFixtures = data.fixtures.map { f ->
                    if (f.id == fixture.id) {
                        f.copy(
                            status = com.muthurajt.adukalam.data.model.FixtureStatus.COMPLETED,
                            resultScore = score,
                            winner = winner
                        )
                    } else {
                        f
                    }
                }
                fixtureData = data.copy(fixtures = updatedFixtures)

                // Automatically advance to the next upcoming match in the tournament queue!
                val nextMatch = updatedFixtures.find { it.status == com.muthurajt.adukalam.data.model.FixtureStatus.UPCOMING }
                activeMatchFixture = nextMatch // If null (all matches done), automatically returns to fixtures screen
            },
            modifier = modifier
        )
    } else if (fixtureData != null) {
        val data = fixtureData!!
        TournamentFixturesScreen(
            fixtures = data.fixtures,
            matchFormat = data.format,
            tournamentType = data.tournamentType,
            winPoints = data.winPoints,
            bestOfSets = data.bestOfSets,
            onBackClick = {
                fixtureData = null
                tournamentSetupStep = 2
                showTournamentScreen = true
            },
            onStartMatchClick = { fixture ->
                activeMatchFixture = fixture
            },
            modifier = modifier
        )
    } else if (showTournamentScreen) {
        TournamentSetupScreen(
            activePlayers = activePlayers,
            initialStep = tournamentSetupStep,
            onBackClick = { showTournamentScreen = false },
            onStartMatch = { selectedPlayers, format, winPoints, bestOfSets, teamMode, tournamentType ->
                showTournamentScreen = false
                tournamentSetupStep = 2
                val generated = FixtureGenerator.generateFixtures(selectedPlayers, format, tournamentType)
                fixtureData = FixtureData(
                    fixtures = generated,
                    format = format,
                    tournamentType = tournamentType,
                    winPoints = winPoints,
                    bestOfSets = bestOfSets
                )
            },
            modifier = modifier
        )
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                HomeTopBar(
                    selectedTab = selectedTab,
                    onAddPlayerClick = { showAddPlayerDialog = true },
                    onResetWelcomeClick = onResetWelcomeClick
                )
            },
            bottomBar = {
                HomeBottomNavigation(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onInitializeTournamentClick = {
                        tournamentSetupStep = 1
                        showTournamentScreen = true
                    }
                )
            }
        ) { innerPadding ->
            if (selectedTab == 0) {
                // Home Dashboard
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    MatchBannerCard()

                    PlayersRosterCard(
                        totalPlayers = players.size,
                        activeCount = activeCount,
                        onViewAllClick = { selectedTab = 1 },
                        onAddPlayerClick = { showAddPlayerDialog = true }
                    )

                    AppSettingsDemoCard(
                        onResetWelcomeClick = onResetWelcomeClick
                    )
                }
            } else {
                // Players Screen Tab
                PlayersScreen(
                    players = players,
                    onAddPlayerClick = { showAddPlayerDialog = true },
                    onEditPlayerClick = { playerToEdit = it },
                    onTogglePlayerStatus = onTogglePlayerStatus,
                    onDeletePlayer = onDeletePlayer,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            // Add / Edit Player Dialog
            if (showAddPlayerDialog || playerToEdit != null) {
                AddPlayerDialog(
                    onDismissRequest = {
                        showAddPlayerDialog = false
                        playerToEdit = null
                    },
                    onSavePlayer = { player ->
                        if (playerToEdit != null) {
                            onUpdatePlayer(player)
                        } else {
                            onAddPlayer(player)
                        }
                        showAddPlayerDialog = false
                        playerToEdit = null
                    },
                    playerToEdit = playerToEdit
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AdukalamTheme {
        HomeScreen(
            players = listOf(
                Player(name = "Rahul Sharma", dob = "14/05/1996", isActive = true),
                Player(name = "Vikas Kumar", dob = "20/11/1998", isActive = true)
            ),
            onAddPlayer = {},
            onUpdatePlayer = {},
            onTogglePlayerStatus = {},
            onDeletePlayer = {},
            onResetWelcomeClick = {}
        )
    }
}
