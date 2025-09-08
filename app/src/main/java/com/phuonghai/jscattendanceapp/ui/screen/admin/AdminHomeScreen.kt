package com.phuonghai.jscattendanceapp.ui.screen.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminHomeScreen(
    onOpenGeofence: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Admin – Geo-Fence", style = MaterialTheme.typography.headlineSmall)

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth().clickable { onOpenGeofence() }
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Manage Geo-Fence Area", style = MaterialTheme.typography.titleMedium)
                    Icon(Icons.Outlined.Place, null)
                }
                Spacer(Modifier.height(8.dp))
                Text("Open the Geo-Fence manager to set office coordinates.")
            }
        }

        AssistChip(onClick = onOpenGeofence, label = { Text("Open Geo-Fence Manager") })
    }
}
