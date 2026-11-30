package com.muthurajt.adukalam.ui.match

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muthurajt.adukalam.data.model.Player
import com.muthurajt.adukalam.ui.theme.AdukalamTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentSetupScreen(
    activePlayers: List<Player>,
    onBackClick: () -> Unit,
    onStartMatch: (selectedPlayers: List<Player>, format: String, winPoints: Int, bestOfSets: Int, teamMode: String, tournamentType: String) -> Unit,
    modifier: Modifier = Modifier,
    initialStep: Int = 1
) {
    var currentStep by remember { mutableIntStateOf(initialStep) } // Step 1: Select Players, Step 2: Match & Tournament Settings
    var selectedPlayerIds by remember { mutableStateOf(setOf<String>()) }
    var matchFormat by remember { mutableStateOf("Singles (1v1)") } // "Singles (1v1)", "Doubles (2v2)"
    var winningPoints by remember { mutableStateOf(21) } // 11, 21, 30
    var bestOfSets by remember { mutableStateOf(3) } // 1, 3
    var teamMode by remember { mutableStateOf("Automatic") } // "Automatic", "Manual"
    var tournamentType by remember { mutableStateOf("Round Robin") } // "Round Robin", "Knockout"
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (currentStep == 1) "Select Tournament Players" else "Tournament & Fixture Settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Step $currentStep of 2",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentStep == 2) {
                            currentStep = 1
                            errorMessage = null
                        } else {
                            onBackClick()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (currentStep == 2) {
                            OutlinedButton(
                                onClick = {
                                    currentStep = 1
                                    errorMessage = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(text = "Back", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                if (currentStep == 1) {
                                    if (selectedPlayerIds.size < 2) {
                                        errorMessage = "Please select at least 2 players for the tournament."
                                    } else {
                                        errorMessage = null
                                        currentStep = 2
                                    }
                                } else {
                                    val selectedList = activePlayers.filter { selectedPlayerIds.contains(it.id) }
                                    if (matchFormat.contains("Doubles") && selectedList.size < 4) {
                                        errorMessage = "Doubles format requires at least 4 players."
                                    } else {
                                        onStartMatch(selectedList, matchFormat, winningPoints, bestOfSets, teamMode, tournamentType)
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF15803D)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (currentStep == 1) "Next: Settings" else "Generate Fixtures",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (currentStep == 1) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (currentStep == 1) {
                // Step 1: Select All Participating Players
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF15803D).copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF15803D)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Select Tournament Roster",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Select all active players participating in this tournament. Fixtures will be generated automatically.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Active Players (${selectedPlayerIds.size} Selected)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Select All / Deselect All
                        Text(
                            text = if (selectedPlayerIds.size == activePlayers.size) "Deselect All" else "Select All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D),
                            modifier = Modifier.clickable {
                                selectedPlayerIds = if (selectedPlayerIds.size == activePlayers.size) {
                                    emptySet()
                                } else {
                                    activePlayers.map { it.id }.toSet()
                                }
                                errorMessage = null
                            }
                        )
                    }

                    if (activePlayers.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                        ) {
                            Text(
                                text = "No active players available. Please mark players as active in the Players tab first.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 350.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                activePlayers.forEach { player ->
                                    val isChecked = selectedPlayerIds.contains(player.id)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                selectedPlayerIds = if (isChecked) {
                                                    selectedPlayerIds - player.id
                                                } else {
                                                    selectedPlayerIds + player.id
                                                }
                                                errorMessage = null
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                selectedPlayerIds = if (checked) {
                                                    selectedPlayerIds + player.id
                                                } else {
                                                    selectedPlayerIds - player.id
                                                }
                                                errorMessage = null
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Color(0xFF15803D)
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = player.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Active",
                                            fontSize = 12.sp,
                                            color = Color(0xFF166534),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Step 2: Match Settings & Fixture Rules
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF15803D).copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF15803D)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Tournament Setup (${selectedPlayerIds.size} Players)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Configure format, team assignment, fixture system, and scoring rules.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 1. Match Format Selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. Match Format",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FormatChip(
                            label = "Singles (1v1)",
                            selected = matchFormat == "Singles (1v1)",
                            onClick = { matchFormat = "Singles (1v1)" },
                            modifier = Modifier.weight(1f)
                        )
                        FormatChip(
                            label = "Doubles (2v2)",
                            selected = matchFormat == "Doubles (2v2)",
                            onClick = { matchFormat = "Doubles (2v2)" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Team Assignment Mode (Manual vs Automatic)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "2. Team Assignment",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FormatChip(
                            label = "Automatic Assign",
                            selected = teamMode == "Automatic",
                            onClick = { teamMode = "Automatic" },
                            modifier = Modifier.weight(1f)
                        )
                        FormatChip(
                            label = "Manual Teams",
                            selected = teamMode == "Manual",
                            onClick = { teamMode = "Manual" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 3. Tournament Fixture System (Round Robin vs Knockout)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "3. Fixture System",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FormatChip(
                            label = "Round Robin",
                            selected = tournamentType == "Round Robin",
                            onClick = { tournamentType = "Round Robin" },
                            modifier = Modifier.weight(1f)
                        )
                        FormatChip(
                            label = "Knockout",
                            selected = tournamentType == "Knockout",
                            onClick = { tournamentType = "Knockout" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 4. Match Scoring Rules
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "4. Scoring Rules & Sets",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Winning Points
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Win Points:", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(11, 21, 30).forEach { points ->
                                SettingChip(
                                    label = "$points Pts",
                                    selected = winningPoints == points,
                                    onClick = { winningPoints = points }
                                )
                            }
                        }
                    }

                    // Sets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Sets:", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 3).forEach { sets ->
                                SettingChip(
                                    label = if (sets == 1) "Single Set" else "Best of 3",
                                    selected = bestOfSets == sets,
                                    onClick = { bestOfSets = sets }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormatChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF15803D),
            selectedLabelColor = Color.White
        ),
        modifier = modifier
    )
}

@Composable
private fun SettingChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, fontSize = 13.sp) },
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF15803D),
            selectedLabelColor = Color.White
        )
    )
}

@Preview(showBackground = true)
@Composable
fun TournamentSetupScreenPreview() {
    AdukalamTheme {
        TournamentSetupScreen(
            activePlayers = listOf(
                Player(name = "Rahul Sharma", dob = "14/05/1996", isActive = true),
                Player(name = "Vikas Kumar", dob = "20/11/1998", isActive = true),
                Player(name = "Ankit Verma", dob = "10/01/1997", isActive = true),
                Player(name = "Priya Singh", dob = "05/07/1999", isActive = true)
            ),
            onBackClick = {},
            onStartMatch = { _, _, _, _, _, _ -> }
        )
    }
}
