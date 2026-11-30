package com.muthurajt.adukalam.ui.players

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.muthurajt.adukalam.data.model.Player
import com.muthurajt.adukalam.ui.players.components.PlayerCard
import com.muthurajt.adukalam.ui.players.components.PlayerEmptyState
import com.muthurajt.adukalam.ui.players.components.PlayerFilterTabs
import com.muthurajt.adukalam.ui.players.components.PlayerSearchBar
import com.muthurajt.adukalam.ui.theme.AdukalamTheme

@Composable
fun PlayersScreen(
    players: List<Player>,
    onAddPlayerClick: () -> Unit,
    onEditPlayerClick: (Player) -> Unit,
    onTogglePlayerStatus: (String) -> Unit,
    onDeletePlayer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: All, 1: Active, 2: Inactive

    val activePlayers = players.filter { it.isActive }
    val inactivePlayers = players.filter { !it.isActive }

    val currentTabList = when (selectedTabIndex) {
        1 -> activePlayers
        2 -> inactivePlayers
        else -> players
    }

    val filteredPlayers = currentTabList.filter { player ->
        player.name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddPlayerClick,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Player"
                    )
                },
                text = {
                    Text(
                        text = "Add Player",
                        fontWeight = FontWeight.Bold
                    )
                },
                containerColor = Color(0xFF15803D),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            PlayerSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )

            Spacer(modifier = Modifier.height(14.dp))

            PlayerFilterTabs(
                selectedTabIndex = selectedTabIndex,
                onTabSelected = { selectedTabIndex = it },
                totalCount = players.size,
                activeCount = activePlayers.size,
                inactiveCount = inactivePlayers.size
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredPlayers.isEmpty()) {
                PlayerEmptyState(
                    searchQuery = searchQuery,
                    selectedTabIndex = selectedTabIndex
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredPlayers, key = { it.id }) { player ->
                        PlayerCard(
                            player = player,
                            onToggleStatus = { onTogglePlayerStatus(player.id) },
                            onEdit = { onEditPlayerClick(player) },
                            onDelete = { onDeletePlayer(player.id) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlayersScreenPreview() {
    AdukalamTheme {
        PlayersScreen(
            players = listOf(
                Player(name = "Rahul Sharma", dob = "14/05/1996", isActive = true),
                Player(name = "Vikas Kumar", dob = "20/11/1998", isActive = false)
            ),
            onAddPlayerClick = {},
            onEditPlayerClick = {},
            onTogglePlayerStatus = {},
            onDeletePlayer = {}
        )
    }
}
