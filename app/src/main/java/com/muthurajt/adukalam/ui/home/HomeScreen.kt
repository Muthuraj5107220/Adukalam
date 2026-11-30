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
import com.muthurajt.adukalam.data.model.Player
import com.muthurajt.adukalam.ui.home.components.AppSettingsDemoCard
import com.muthurajt.adukalam.ui.home.components.HomeBottomNavigation
import com.muthurajt.adukalam.ui.home.components.HomeTopBar
import com.muthurajt.adukalam.ui.home.components.MatchBannerCard
import com.muthurajt.adukalam.ui.home.components.PlayersRosterCard
import com.muthurajt.adukalam.ui.players.AddPlayerDialog
import com.muthurajt.adukalam.ui.players.PlayersScreen
import com.muthurajt.adukalam.ui.theme.AdukalamTheme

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
    var playerToEdit by remember { mutableStateOf<Player?>(null) }

    val activeCount = players.count { it.isActive }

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
                onTabSelected = { selectedTab = it }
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
