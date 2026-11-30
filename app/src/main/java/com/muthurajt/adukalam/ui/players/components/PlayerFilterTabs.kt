package com.muthurajt.adukalam.ui.players.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PlayerFilterTabs(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    totalCount: Int,
    activeCount: Int,
    inactiveCount: Int,
    modifier: Modifier = Modifier
) {
    TabRow(
        selectedTabIndex = selectedTabIndex,
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        indicator = { tabPositions ->
            if (selectedTabIndex < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = Color(0xFF15803D),
                    height = 3.dp
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
    ) {
        Tab(
            selected = selectedTabIndex == 0,
            onClick = { onTabSelected(0) },
            text = {
                Text(
                    text = "All ($totalCount)",
                    fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = if (selectedTabIndex == 0) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )

        Tab(
            selected = selectedTabIndex == 1,
            onClick = { onTabSelected(1) },
            text = {
                Text(
                    text = "Active ($activeCount)",
                    fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = if (selectedTabIndex == 1) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )

        Tab(
            selected = selectedTabIndex == 2,
            onClick = { onTabSelected(2) },
            text = {
                Text(
                    text = "Inactive ($inactiveCount)",
                    fontWeight = if (selectedTabIndex == 2) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = if (selectedTabIndex == 2) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )
    }
}
