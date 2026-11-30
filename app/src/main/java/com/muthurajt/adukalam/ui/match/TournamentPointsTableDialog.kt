package com.muthurajt.adukalam.ui.match

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
                    text = "Tournament Standings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Table Header
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Rk", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                        Text(text = "Team / Player", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(text = "P", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                        Text(text = "W", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                        Text(text = "L", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                        Text(text = "Pts", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp), textAlign = TextAlign.End)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                // Table Rows
                standings.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${row.rank}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (row.rank == 1) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(28.dp)
                        )
                        Text(
                            text = row.teamName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(text = "${row.played}", fontSize = 13.sp, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "${row.won}", fontSize = 13.sp, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                        Text(text = "${row.lost}", fontSize = 13.sp, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                        Text(text = "${row.points}", fontSize = 13.sp, modifier = Modifier.width(32.dp), textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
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
                shape = RoundedCornerShape(12.dp)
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
