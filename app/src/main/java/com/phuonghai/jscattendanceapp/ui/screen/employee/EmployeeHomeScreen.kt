package com.phuonghai.jscattendanceapp.ui.screen.employee

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EmployeeHomeScreen(
    onViewProfile: () -> Unit,
    onViewAttendance: () -> Unit,
    onViewSettings: () -> Unit,
    onViewHistory: () -> Unit
) {
    Surface( // ✅ background adapts to theme
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Home", style = MaterialTheme.typography.headlineSmall)

            // View Profile
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewProfile() }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("My Profile", style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Outlined.AccountCircle, contentDescription = null)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("View my profile.", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // View Geofence
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewAttendance() }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Geofence", style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Outlined.Place, contentDescription = null)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Log in my attendance.", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // View Settings
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewSettings() }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Settings", style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Outlined.Settings, contentDescription = null)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Adjust my settings.", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // View Attendance History
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewHistory() }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Attendance History", style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Outlined.Assessment, contentDescription = null)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("View my attendance history.", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
