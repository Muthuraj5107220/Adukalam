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
import com.muthurajt.adukalam.data.MatchLog
import com.muthurajt.adukalam.data.SavedTournament
import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.FixtureStatus
import com.muthurajt.adukalam.data.model.Player
import com.muthurajt.adukalam.data.p2p.P2PNetworkState
import com.muthurajt.adukalam.ui.home.components.HomeBottomNavigation
import com.muthurajt.adukalam.ui.home.components.HomeTopBar
import com.muthurajt.adukalam.ui.home.components.MatchBannerCard
import com.muthurajt.adukalam.ui.home.components.OngoingTournamentCard
import com.muthurajt.adukalam.ui.match.FixtureGenerator
import com.muthurajt.adukalam.ui.match.MatchScoringScreen
import com.muthurajt.adukalam.ui.match.TournamentFixturesScreen
import com.muthurajt.adukalam.ui.match.TournamentSetupScreen
import com.muthurajt.adukalam.ui.p2p.OnlineRoomDialog
import com.muthurajt.adukalam.ui.players.AddPlayerDialog
import com.muthurajt.adukalam.ui.players.PlayersScreen
import com.muthurajt.adukalam.ui.settings.SettingsScreen
import com.muthurajt.adukalam.ui.theme.AdukalamTheme
import com.muthurajt.adukalam.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    players: List<Player>,
    activeTournament: SavedTournament?,
    currentTheme: AppTheme,
    p2pNetworkState: P2PNetworkState = P2PNetworkState(),
    onThemeSelected: (AppTheme) -> Unit,
    onAddPlayer: (Player) -> Unit,
    onUpdatePlayer: (Player) -> Unit,
    onTogglePlayerStatus: (String) -> Unit,
    onDeletePlayer: (String) -> Unit,
    onSaveTournament: (format: String, tournamentType: String, winPoints: Int, bestOfSets: Int, selectedPlayerIds: List<String>, fixtures: List<Fixture>) -> Unit,
    onUpdateFixture: (Fixture) -> Unit,
    onClearTournament: () -> Unit,
    onLogPoint: (fixtureId: String, teamName: String, actionType: String, t1Score: Int, t2Score: Int, setNum: Int) -> Unit,
    getFixtureLogs: (fixtureId: String) -> List<MatchLog>,
    onResetWelcomeClick: () -> Unit,
    onCreateOrJoinOnlineRoom: (roomCode: String) -> Unit = {},
    onLeaveOnlineRoom: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }
    var showOnlineRoomDialog by remember { mutableStateOf(false) }
    var showTournamentScreen by remember { mutableStateOf(false) }
    var showFixturesScreen by remember { mutableStateOf(false) }
    var tournamentSetupStep by remember { mutableIntStateOf(1) }
    var activeMatchFixture by remember { mutableStateOf<Fixture?>(null) }
    var playerToEdit by remember { mutableStateOf<Player?>(null) }

    val activePlayers = players.filter { it.isActive }

    if (activeMatchFixture != null && activeTournament != null) {
        val fixture = activeMatchFixture!!
        val tourney = activeTournament
        val allTeams = tourney.fixtures.flatMap { listOf(it.team1, it.team2) }.distinct()
        MatchScoringScreen(
            fixture = fixture,
            winPoints = tourney.winPoints,
            bestOfSets = tourney.bestOfSets,
            allTeams = allTeams,
            allFixtures = tourney.fixtures,
            onBackClick = { activeMatchFixture = null },
            onLogPoint = { teamName, actionType, t1Score, t2Score, setNum ->
                onLogPoint(fixture.id, teamName, actionType, t1Score, t2Score, setNum)
            },
            getFixtureLogs = {
                getFixtureLogs(fixture.id)
            },
            onMatchCompleted = { winner, score ->
                val updatedFixture = fixture.copy(
                    status = FixtureStatus.COMPLETED,
                    resultScore = score,
                    winner = winner
                )
                onUpdateFixture(updatedFixture)

                val currentFixtures = tourney.fixtures.map { if (it.id == updatedFixture.id) updatedFixture else it }
                val nextMatch = currentFixtures.find { it.status == FixtureStatus.UPCOMING }
                activeMatchFixture = nextMatch
                if (nextMatch == null) {
                    showFixturesScreen = true
                }
            },
            modifier = modifier
        )
    } else if (showFixturesScreen && activeTournament != null) {
        TournamentFixturesScreen(
            fixtures = activeTournament.fixtures,
            matchFormat = activeTournament.format,
            tournamentType = activeTournament.tournamentType,
            winPoints = activeTournament.winPoints,
            bestOfSets = activeTournament.bestOfSets,
            onBackClick = {
                showFixturesScreen = false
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
                showFixturesScreen = true
                tournamentSetupStep = 2
                val generated = FixtureGenerator.generateFixtures(selectedPlayers, format, tournamentType)
                onSaveTournament(
                    format,
                    tournamentType,
                    winPoints,
                    bestOfSets,
                    selectedPlayers.map { it.id },
                    generated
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
                    p2pNetworkState = p2pNetworkState,
                    onOnlineRoomClick = { showOnlineRoomDialog = true },
                    onAddPlayerClick = { showAddPlayerDialog = true },
                    onResetWelcomeClick = onResetWelcomeClick
                )
            },
            bottomBar = {
                HomeBottomNavigation(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onInitializeTournamentClick = {
                        if (activeTournament != null) {
                            val currentMatch = activeTournament.fixtures.find { it.status == FixtureStatus.IN_PROGRESS || it.status == FixtureStatus.UPCOMING }
                            if (currentMatch != null) {
                                activeMatchFixture = currentMatch
                            } else {
                                showFixturesScreen = true
                            }
                        } else {
                            tournamentSetupStep = 1
                            showTournamentScreen = true
                        }
                    }
                )
            }
        ) { innerPadding ->
            when (selectedTab) {
                0 -> {
                    // Home Dashboard
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        if (activeTournament != null) {
                            OngoingTournamentCard(
                                tournament = activeTournament,
                                onViewFixtures = {
                                    val currentMatch = activeTournament.fixtures.find { it.status == FixtureStatus.IN_PROGRESS || it.status == FixtureStatus.UPCOMING }
                                    if (currentMatch != null) {
                                        activeMatchFixture = currentMatch
                                    } else {
                                        showFixturesScreen = true
                                    }
                                },
                                onClearTournament = onClearTournament
                            )
                        } else {
                            MatchBannerCard(
                                onStartMatchClick = {
                                    tournamentSetupStep = 1
                                    showTournamentScreen = true
                                }
                            )
                        }
                    }
                }
                1 -> {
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
                2 -> {
                    // Settings Screen Tab
                    SettingsScreen(
                        currentTheme = currentTheme,
                        onThemeSelected = onThemeSelected,
                        onResetWelcomeClick = onResetWelcomeClick,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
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

            // OpenDHT P2P Online Room Dialog
            if (showOnlineRoomDialog) {
                OnlineRoomDialog(
                    networkState = p2pNetworkState,
                    onDismiss = { showOnlineRoomDialog = false },
                    onJoinRoom = { code ->
                        onCreateOrJoinOnlineRoom(code)
                    },
                    onLeaveRoom = {
                        onLeaveOnlineRoom()
                    }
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
            activeTournament = null,
            currentTheme = AppTheme.SYSTEM,
            onThemeSelected = {},
            onAddPlayer = {},
            onUpdatePlayer = {},
            onTogglePlayerStatus = {},
            onDeletePlayer = {},
            onSaveTournament = { _, _, _, _, _, _ -> },
            onUpdateFixture = {},
            onClearTournament = {},
            onLogPoint = { _, _, _, _, _, _ -> },
            getFixtureLogs = { emptyList() },
            onResetWelcomeClick = {}
        )
    }
}
