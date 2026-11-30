package com.muthurajt.adukalam.ui.match

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muthurajt.adukalam.data.MatchLog
import com.muthurajt.adukalam.data.model.Fixture
import com.muthurajt.adukalam.data.model.FixtureStatus
import com.muthurajt.adukalam.ui.theme.AdukalamTheme
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchScoringScreen(
    fixture: Fixture,
    winPoints: Int,
    bestOfSets: Int,
    allTeams: List<String>,
    allFixtures: List<Fixture>,
    onBackClick: () -> Unit,
    onMatchCompleted: (winner: String, score: String) -> Unit,
    modifier: Modifier = Modifier,
    onLogPoint: (teamName: String, actionType: String, t1Score: Int, t2Score: Int, setNum: Int) -> Unit = { _, _, _, _, _ -> },
    getFixtureLogs: () -> List<MatchLog> = { emptyList() }
) {
    var team1Score by remember { mutableIntStateOf(0) }
    var team2Score by remember { mutableIntStateOf(0) }
    var currentSet by remember { mutableIntStateOf(1) }
    var servingTeam by remember { mutableStateOf(fixture.team1) }
    var isTeam1Left by remember { mutableStateOf(true) }

    var showPointsTableDialog by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showMatchLogDialog by remember { mutableStateOf(false) }
    var showTossDialog by remember { mutableStateOf(false) }
    var winningTeamCandidate by remember { mutableStateOf("") }

    LaunchedEffect(fixture.id) {
        val logs = getFixtureLogs()
        if (logs.isNotEmpty()) {
            val lastLog = logs.last()
            team1Score = lastLog.team1Score
            team2Score = lastLog.team2Score
            currentSet = lastLog.setNumber
            showTossDialog = false
        } else if (!fixture.resultScore.isNullOrBlank()) {
            try {
                val parts = fixture.resultScore.split("-").map { it.trim().toInt() }
                if (parts.size >= 2) {
                    team1Score = parts[0]
                    team2Score = parts[1]
                }
            } catch (_: Exception) {
                team1Score = 0
                team2Score = 0
            }
            showTossDialog = false
        } else {
            team1Score = 0
            team2Score = 0
            currentSet = 1
            showTossDialog = true
        }
        showFinishDialog = false
        showPointsTableDialog = false
        showMatchLogDialog = false
        winningTeamCandidate = ""
    }

    val historyFixtures = allFixtures

    val leftTeamName = if (isTeam1Left) fixture.team1 else fixture.team2
    val leftScore = if (isTeam1Left) team1Score else team2Score
    val leftIsServing = leftTeamName == servingTeam

    val rightTeamName = if (!isTeam1Left) fixture.team1 else fixture.team2
    val rightScore = if (!isTeam1Left) team1Score else team2Score
    val rightIsServing = rightTeamName == servingTeam

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${fixture.team1} vs ${fixture.team2}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "${fixture.roundName} • Set $currentSet of $bestOfSets • Target: $winPoints Pts",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    // Swap Courts Button
                    IconButton(onClick = { isTeam1Left = !isTeam1Left }) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Swap Courts / Positions",
                            tint = Color(0xFF15803D)
                        )
                    }
                    // Match Log History Button
                    IconButton(onClick = { showMatchLogDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = "Match Point Logs",
                            tint = Color(0xFF15803D)
                        )
                    }
                    // Points Table Button at top right
                    IconButton(onClick = { showPointsTableDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = "Tournament Points Table",
                            tint = Color(0xFF15803D)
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
                    Button(
                        onClick = {
                            winningTeamComponent(team1Score, team2Score, fixture.team1, fixture.team2)?.let { winner ->
                                winningTeamCandidate = winner
                            } ?: run {
                                winningTeamCandidate = if (team1Score >= team2Score) fixture.team1 else fixture.team2
                            }
                            showFinishDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF15803D)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Finish Set / Match",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live Scoreboard Cards (Left vs Right Positioned)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TeamScoreCard(
                    teamName = leftTeamName,
                    score = leftScore,
                    isServing = leftIsServing,
                    onToggleServe = {
                        servingTeam = leftTeamName
                        onLogPoint(leftTeamName, "Serve Given", team1Score, team2Score, currentSet)
                    },
                    onIncrement = {
                        if (isTeam1Left) {
                            team1Score++
                            servingTeam = fixture.team1
                            onLogPoint(fixture.team1, "+1 Point", team1Score, team2Score, currentSet)
                            if ((team1Score >= winPoints || team2Score >= winPoints) && abs(team1Score - team2Score) >= 2) {
                                winningTeamCandidate = fixture.team1
                                showFinishDialog = true
                            }
                        } else {
                            team2Score++
                            servingTeam = fixture.team2
                            onLogPoint(fixture.team2, "+1 Point", team1Score, team2Score, currentSet)
                            if ((team1Score >= winPoints || team2Score >= winPoints) && abs(team1Score - team2Score) >= 2) {
                                winningTeamCandidate = fixture.team2
                                showFinishDialog = true
                            }
                        }
                    },
                    onDecrement = {
                        if (isTeam1Left && team1Score > 0) {
                            team1Score--
                            onLogPoint(fixture.team1, "-1 Point", team1Score, team2Score, currentSet)
                        } else if (!isTeam1Left && team2Score > 0) {
                            team2Score--
                            onLogPoint(fixture.team2, "-1 Point", team1Score, team2Score, currentSet)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                TeamScoreCard(
                    teamName = rightTeamName,
                    score = rightScore,
                    isServing = rightIsServing,
                    onToggleServe = {
                        servingTeam = rightTeamName
                        onLogPoint(rightTeamName, "Serve Given", team1Score, team2Score, currentSet)
                    },
                    onIncrement = {
                        if (!isTeam1Left) {
                            team1Score++
                            servingTeam = fixture.team1
                            onLogPoint(fixture.team1, "+1 Point", team1Score, team2Score, currentSet)
                            if ((team1Score >= winPoints || team2Score >= winPoints) && abs(team1Score - team2Score) >= 2) {
                                winningTeamCandidate = fixture.team1
                                showFinishDialog = true
                            }
                        } else {
                            team2Score++
                            servingTeam = fixture.team2
                            onLogPoint(fixture.team2, "+1 Point", team1Score, team2Score, currentSet)
                            if ((team1Score >= winPoints || team2Score >= winPoints) && abs(team1Score - team2Score) >= 2) {
                                winningTeamCandidate = fixture.team2
                                showFinishDialog = true
                            }
                        }
                    },
                    onDecrement = {
                        if (!isTeam1Left && team1Score > 0) {
                            team1Score--
                            onLogPoint(fixture.team1, "-1 Point", team1Score, team2Score, currentSet)
                        } else if (isTeam1Left && team2Score > 0) {
                            team2Score--
                            onLogPoint(fixture.team2, "-1 Point", team1Score, team2Score, currentSet)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Redesigned Match History Section
            if (historyFixtures.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Tournament Match History (${historyFixtures.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        )
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(historyFixtures, key = { it.id }) { histFixture ->
                                val isCurrent = histFixture.id == fixture.id
                                val isCompleted = histFixture.status == FixtureStatus.COMPLETED

                                Surface(
                                    color = if (isCurrent) Color(0xFF15803D).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (isCurrent) Modifier.border(1.5.dp, Color(0xFF15803D), RoundedCornerShape(12.dp))
                                            else Modifier
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // Top row: Round Badge & Status Badge
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = Color(0xFF15803D).copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = histFixture.roundName,
                                                    color = Color(0xFF15803D),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }

                                            Surface(
                                                color = when {
                                                    isCurrent -> Color(0xFF15803D)
                                                    isCompleted -> Color(0xFFDCFCE7)
                                                    else -> Color(0xFFFEF9C3)
                                                },
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = when {
                                                            isCurrent -> Icons.Default.PlayArrow
                                                            isCompleted -> Icons.Default.CheckCircle
                                                            else -> Icons.Default.Schedule
                                                        },
                                                        contentDescription = null,
                                                        tint = if (isCurrent) Color.White else if (isCompleted) Color(0xFF166534) else Color(0xFF854D0E),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = when {
                                                            isCurrent -> "In Progress"
                                                            isCompleted -> "Winner: ${histFixture.winner ?: "Ended"}"
                                                            else -> "Upcoming"
                                                        },
                                                        color = if (isCurrent) Color.White else if (isCompleted) Color(0xFF166534) else Color(0xFF854D0E),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        // Matchup row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = histFixture.team1,
                                                fontSize = 14.sp,
                                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold,
                                                color = if (isCurrent) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "vs",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.padding(horizontal = 8.dp)
                                            )
                                            Text(
                                                text = histFixture.team2,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f),
                                                textAlign = TextAlign.End
                                            )
                                        }

                                        // Score if completed
                                        if (isCompleted && histFixture.resultScore != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                Text(
                                                    text = "Final Score: ${histFixture.resultScore}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF166534)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Toss & Serve Dialog at match start
        if (showTossDialog) {
            AlertDialog(
                onDismissRequest = { showTossDialog = false },
                shape = RoundedCornerShape(20.dp),
                title = { Text("Match Toss & Serve", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Who won the toss and will serve first?", fontSize = 14.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    servingTeam = fixture.team1
                                    showTossDialog = false
                                    onLogPoint(fixture.team1, "Toss Won / Serving First", team1Score, team2Score, currentSet)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(fixture.team1, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    servingTeam = fixture.team2
                                    showTossDialog = false
                                    onLogPoint(fixture.team2, "Toss Won / Serving First", team1Score, team2Score, currentSet)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(fixture.team2, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }

        // Tournament Points Table Dialog
        if (showPointsTableDialog) {
            TournamentPointsTableDialog(
                teams = allTeams,
                fixtures = allFixtures,
                onDismissRequest = { showPointsTableDialog = false }
            )
        }

        // Match Point Logs Dialog
        if (showMatchLogDialog) {
            val logs = getFixtureLogs()
            AlertDialog(
                onDismissRequest = { showMatchLogDialog = false },
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                        text = "Match Point Logs",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                text = {
                    if (logs.isEmpty()) {
                        Text(
                            text = "No point logs recorded yet for this match.",
                            fontSize = 14.sp
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(logs) { log ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "${log.teamName} (${log.actionType})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Set ${log.setNumber} • Score: ${log.team1Score} - ${log.team2Score}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(log.timestamp)),
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showMatchLogDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Close", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Match Point Reached Confirmation Dialog
        if (showFinishDialog) {
            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                        text = "Finish Match?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Text(
                        text = "Winner: $winningTeamCandidate ($team1Score - $team2Score)\n\nDo you want to end this match and record the result in the points table?",
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showFinishDialog = false
                            onMatchCompleted(winningTeamCandidate, "$team1Score - $team2Score")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Yes, End Match", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showFinishDialog = false },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Continue Playing")
                    }
                }
            )
        }
    }
}

private fun winningTeamComponent(t1: Int, t2: Int, name1: String, name2: String): String? {
    if (t1 > t2) return name1
    if (t2 > t1) return name2
    return null
}

@Composable
private fun TeamScoreCard(
    teamName: String,
    score: Int,
    isServing: Boolean,
    onToggleServe: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeServerIndex by remember { mutableIntStateOf(0) }
    val isDoubles = teamName.contains("&")
    val players = if (isDoubles) teamName.split("&").map { it.trim() } else emptyList()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Serve Indicator & Team Name
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (isServing && isDoubles && players.isNotEmpty()) {
                            activeServerIndex = (activeServerIndex + 1) % players.size
                        }
                        onToggleServe()
                    }
                    .padding(vertical = 2.dp)
            ) {
                if (isServing) {
                    val activeServerName = if (players.size >= 2) players[activeServerIndex % players.size] else teamName
                    val courtPosition = if (score % 2 == 0) "Right Court (Even)" else "Left Court (Odd)"

                    Surface(
                        color = Color(0xFF15803D).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sports,
                                    contentDescription = "Serving",
                                    tint = Color(0xFF15803D),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isDoubles) "Serving: $activeServerName" else "Serving",
                                    color = Color(0xFF15803D),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = courtPosition,
                                color = Color(0xFF166534),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(28.dp))
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = teamName,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = if (isDoubles) "(Tap to switch server/court)" else "(Tap to switch serve)",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF15803D).copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = score,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInVertically { height -> height } + fadeIn())
                                .togetherWith(slideOutVertically { height -> -height } + fadeOut())
                        } else {
                            (slideInVertically { height -> -height } + fadeIn())
                                .togetherWith(slideOutVertically { height -> height } + fadeOut())
                        }
                    },
                    label = "ScoreAnimation"
                ) { targetScore ->
                    Text(
                        text = "$targetScore",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF15803D)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDecrement,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease")
                }

                Button(
                    onClick = onIncrement,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF15803D),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Increase")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MatchScoringScreenPreview() {
    AdukalamTheme {
        MatchScoringScreen(
            fixture = Fixture(roundName = "Round 1", team1 = "Rahul Sharma", team2 = "Vikas Kumar"),
            winPoints = 21,
            bestOfSets = 3,
            allTeams = listOf("Rahul Sharma", "Vikas Kumar", "Ankit Verma", "Priya Singh"),
            allFixtures = listOf(
                Fixture(roundName = "Round 1", team1 = "Rahul Sharma", team2 = "Vikas Kumar"),
                Fixture(roundName = "Round 1", team1 = "Ankit Verma", team2 = "Priya Singh", status = FixtureStatus.COMPLETED, resultScore = "21 - 15", winner = "Ankit Verma")
            ),
            onBackClick = {},
            onMatchCompleted = { _, _ -> }
        )
    }
}
