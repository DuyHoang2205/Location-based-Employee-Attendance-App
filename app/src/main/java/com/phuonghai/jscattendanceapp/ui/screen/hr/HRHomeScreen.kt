package com.phuonghai.jscattendanceapp.ui.screen.hr

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HRHomeScreen(
    onViewReport: () -> Unit,
    onManageGeofence: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("HR – Home", style = MaterialTheme.typography.headlineSmall)

        // Attendance Report action
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onViewReport() }
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Attendance Reports", style = MaterialTheme.typography.titleMedium)
                    Icon(Icons.Outlined.Assessment, contentDescription = null)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "View daily employee attendance details and summary.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Geofence action
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onManageGeofence() }
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Manage Geo-Fence", style = MaterialTheme.typography.titleMedium)
                    Icon(Icons.Outlined.Place, contentDescription = null)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Search a location and configure office coordinates.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Quick chips
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AssistChip(onClick = onViewReport, label = { Text("Open Reports") })
            AssistChip(onClick = onManageGeofence, label = { Text("Open Geo-Fence") })
        }
    }
}
