package com.phuonghai.jscattendanceapp.ui.screen.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminDashboardScreen(
    onManageGeofence: () -> Unit = {},
    onUsers: () -> Unit = {},
    onAdminSettings: () -> Unit = {}
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Admin Dashboard", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))


        AdminActionCard(
            title = "Manage Geo-Fence Area",
            subtitle = "Search a location and set the radius",
            icon = Icons.Outlined.Place,
            onClick = onManageGeofence
        )

        Spacer(Modifier.height(12.dp))


        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AdminActionMini(
                title = "Users",
                icon = Icons.Outlined.People,
                onClick = onUsers,
                modifier = Modifier.weight(1f)
            )
            AdminActionMini(
                title = "Admin Settings",
                icon = Icons.Outlined.Settings,
                onClick = onAdminSettings,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AdminActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Icon(icon, null)
            }
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AdminActionMini(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null)
            Text(title, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
