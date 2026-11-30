package com.muthurajt.adukalam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import com.muthurajt.adukalam.ui.home.HomeScreen
import com.muthurajt.adukalam.ui.theme.AdukalamTheme
import com.muthurajt.adukalam.ui.welcome.WelcomeScreen

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appTheme by viewModel.appTheme.collectAsState()

            AdukalamTheme(appTheme = appTheme) {
                val isWelcomeCompleted by viewModel.isWelcomeCompleted.collectAsState()
                val players by viewModel.players.collectAsState()
                val activeTournament by viewModel.activeTournament.collectAsState()
                val p2pNetworkState by viewModel.p2pNetworkState.collectAsState()

                if (isWelcomeCompleted) {
                    HomeScreen(
                        players = players,
                        activeTournament = activeTournament,
                        currentTheme = appTheme,
                        p2pNetworkState = p2pNetworkState,
                        onThemeSelected = { viewModel.setAppTheme(it) },
                        onAddPlayer = { viewModel.addPlayer(it) },
                        onUpdatePlayer = { viewModel.updatePlayer(it) },
                        onTogglePlayerStatus = { viewModel.togglePlayerStatus(it) },
                        onDeletePlayer = { viewModel.deletePlayer(it) },
                        onSaveTournament = { format, type, winPoints, bestOfSets, selectedPlayerIds, fixtures ->
                            viewModel.saveAndStartTournament(format, type, winPoints, bestOfSets, selectedPlayerIds, fixtures)
                        },
                        onUpdateFixture = { fixture ->
                            viewModel.updateFixtureInActiveTournament(fixture)
                        },
                        onClearTournament = {
                            viewModel.clearActiveTournament()
                        },
                        onLogPoint = { fixtureId, teamName, actionType, t1Score, t2Score, setNum ->
                            viewModel.logPoint(fixtureId, teamName, actionType, t1Score, t2Score, setNum)
                        },
                        getFixtureLogs = { fixtureId ->
                            viewModel.getLogsForFixture(fixtureId)
                        },
                        onResetWelcomeClick = { viewModel.resetWelcome() },
                        onCreateOrJoinOnlineRoom = { roomCode ->
                            viewModel.createOrJoinOnlineRoom(roomCode)
                        },
                        onLeaveOnlineRoom = {
                            viewModel.leaveOnlineRoom()
                        }
                    )
                } else {
                    WelcomeScreen(
                        onGetStartedClick = { viewModel.completeWelcome() }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    AdukalamTheme {
        WelcomeScreen(onGetStartedClick = {})
    }
}
