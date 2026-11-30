package com.muthurajt.adukalam.ui.match

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muthurajt.adukalam.data.model.Player

@Composable
fun TournamentSetupDialog(
    activePlayers: List<Player>,
    onDismissRequest: () -> Unit,
    onStartMatch: (selectedPlayers: List<Player>, format: String, winPoints: Int, bestOfSets: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPlayerIds by remember { mutableStateOf(setOf<String>()) }
    var matchFormat by remember { mutableStateOf("Singles (1v1)") } // "Singles (1v1)", "Doubles (2v2)"
    var winningPoints by remember { mutableStateOf(21) } // 11, 21, 30
    var bestOfSets by remember { mutableStateOf(3) } // 1, 3
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val requiredCount = if (matchFormat.contains("Singles")) 2 else 4

    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF15803D).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Initialize Tournament",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Match Format Selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "1. Match Format",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FormatChip(
                            label = "Singles (1v1)",
                            selected = matchFormat == "Singles (1v1)",
                            onClick = {
                                matchFormat = "Singles (1v1)"
                                if (selectedPlayerIds.size > 2) {
                                    selectedPlayerIds = selectedPlayerIds.take(2).toSet()
                                }
                            },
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

                // Select Active Players (Checklist)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2. Select Active Players (${selectedPlayerIds.size}/$requiredCount)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (activePlayers.isNotEmpty()) {
                            Text(
                                text = if (selectedPlayerIds.size == requiredCount) "Ready" else "Select $requiredCount",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedPlayerIds.size == requiredCount) Color(0xFF16A34A) else Color(0xFFDC2626)
                            )
                        }
                    }

                    if (activePlayers.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                        ) {
                            Text(
                                text = "No active players available. Please mark players as active in the Players tab.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 160.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                activePlayers.forEach { player ->
                                    val isChecked = selectedPlayerIds.contains(player.id)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                selectedPlayerIds = if (isChecked) {
                                                    selectedPlayerIds - player.id
                                                } else {
                                                    if (selectedPlayerIds.size < requiredCount) {
                                                        selectedPlayerIds + player.id
                                                    } else {
                                                        selectedPlayerIds
                                                    }
                                                }
                                                errorMessage = null
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                selectedPlayerIds = if (checked) {
                                                    if (selectedPlayerIds.size < requiredCount) {
                                                        selectedPlayerIds + player.id
                                                    } else {
                                                        selectedPlayerIds
                                                    }
                                                } else {
                                                    selectedPlayerIds - player.id
                                                }
                                                errorMessage = null
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Color(0xFF15803D)
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = player.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Active",
                                            fontSize = 11.sp,
                                            color = Color(0xFF166534),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Match Settings: Winning Points & Sets
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "3. Match Settings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Winning Points
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Win Points:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        Text(text = "Sets:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (activePlayers.isEmpty()) {
                        errorMessage = "Please add and activate players first."
                    } else {
                        val selectedList = activePlayers.filter { selectedPlayerIds.contains(it.id) }
                        if (selectedList.size != requiredCount) {
                            errorMessage = "Please select exactly $requiredCount players for $matchFormat."
                        } else {
                            onStartMatch(selectedList, matchFormat, winningPoints, bestOfSets)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF15803D)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Start Tournament",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismissRequest,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Cancel")
            }
        }
    )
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
        shape = RoundedCornerShape(10.dp),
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
        label = { Text(text = label, fontSize = 12.sp) },
        shape = RoundedCornerShape(8.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF15803D),
            selectedLabelColor = Color.White
        )
    )
}
