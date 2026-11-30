package com.muthurajt.adukalam.ui.match

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.FixtureStatus

@Composable
fun TournamentPointsTableDialog(
    teams: List<String>,
    fixtures: List<Fixture>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Calculate standings dynamically from completed fixtures
    val standings = teams.map { team ->
        var played = 0
        var won = 0
        var lost = 0

        for (f in fixtures) {
            if (f.status == FixtureStatus.COMPLETED && (f.team1 == team || f.team2 == team)) {
                played++
                if (f.winner == team) {
                    won++
                } else if (f.winner != null) {
                    lost++
                }
            }
        }
        val points = won * 2
        StandingRow(
            teamName = team,
            played = played,
            won = won,
            lost = lost,
            points = points
        )
    }.sortedWith(compareByDescending<StandingRow> { it.points }.thenByDescending { it.won })
     .mapIndexed { index, row -> row.copy(rank = index + 1) }

    val leader = standings.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Tournament Standings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Leader Banner if standings exist
                if (leader != null && leader.played > 0) {
                    Surface(
                        color = Color(0xFF15803D).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Leader: ${leader.teamName} (${leader.points} Pts)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Table Column Header
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "#", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                        Text(text = "Team", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(text = "P", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                        Text(text = "W", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                        Text(text = "L", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                        Text(text = "Pts", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp), textAlign = TextAlign.End)
                    }
                }

                // Table Rows
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(standings) { _, row ->
                        val isRank1 = row.rank == 1 && row.played > 0
                        val isRank2 = row.rank == 2 && row.played > 0
                        val isRank3 = row.rank == 3 && row.played > 0

                        val rowBgColor = when {
                            isRank1 -> Color(0xFF15803D).copy(alpha = 0.12f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        }

                        Surface(
                            color = rowBgColor,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isRank1) Modifier.border(1.dp, Color(0xFF15803D), RoundedCornerShape(10.dp))
                                    else Modifier
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Rank Medal / Badge
                                Box(
                                    modifier = Modifier.width(24.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (isRank1) {
                                        Text(text = "🥇", fontSize = 12.sp)
                                    } else if (isRank2) {
                                        Text(text = "🥈", fontSize = 12.sp)
                                    } else if (isRank3) {
                                        Text(text = "🥉", fontSize = 12.sp)
                                    } else {
                                        Text(
                                            text = "${row.rank}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = row.teamName,
                                    fontSize = 13.sp,
                                    fontWeight = if (isRank1) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isRank1) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1
                                )
                                Text(
                                    text = "${row.played}",
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(22.dp),
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${row.won}",
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(22.dp),
                                    textAlign = TextAlign.Center,
                                    color = Color(0xFF166534),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${row.lost}",
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(22.dp),
                                    textAlign = TextAlign.Center,
                                    color = Color(0xFFDC2626),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${row.points}",
                                    fontSize = 13.sp,
                                    modifier = Modifier.width(30.dp),
                                    textAlign = TextAlign.End,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRank1) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismissRequest,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF15803D)
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = "Close", fontWeight = FontWeight.Bold)
            }
        }
    )
}

data class StandingRow(
    val rank: Int = 0,
    val teamName: String,
    val played: Int,
    val won: Int,
    val lost: Int,
    val points: Int
)
