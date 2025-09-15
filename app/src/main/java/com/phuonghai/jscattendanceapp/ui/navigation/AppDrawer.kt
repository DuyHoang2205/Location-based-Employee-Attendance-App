package com.phuonghai.jscattendanceapp.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun AppDrawer(
    role: UserRole,
    currentRoute: String?,
    onItemClick: (AppScreen) -> Unit,
) {
    // Desired orders per role
    val hrOrder = listOf(
        AppScreen.HRDashboard.route,
        AppScreen.Attendance.route,
        AppScreen.Reports.route,
        AppScreen.AdminGeofence.route,
        AppScreen.Profile.route,
//        AppScreen.Notifications.route,
        AppScreen.Settings.route
    )
    val adminOrder = listOf(
        AppScreen.AdminDashboard.route,
        AppScreen.AdminGeofence.route,
        AppScreen.Profile.route,
//        AppScreen.Notifications.route,
        AppScreen.Settings.route,
    )
    val employeeOrder = listOf(
        AppScreen.Home.route,
        AppScreen.Attendance.route,
        AppScreen.Profile.route,
//        AppScreen.Notifications.route,
        AppScreen.Settings.route
    )

    val order = when (role) {
        UserRole.HR -> hrOrder
        UserRole.ADMIN -> adminOrder
        UserRole.EMPLOYEE -> employeeOrder
    }

    val drawerItems = AllScreens
        .filter { role in it.visibleTo }
        .distinctBy { it.route } // in case of duplicates in AllScreens
        .sortedBy { order.indexOf(it.route).let { idx -> if (idx >= 0) idx else Int.MAX_VALUE } }

    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            val title = when (role) {
                UserRole.HR -> "HR Menu"
                UserRole.ADMIN -> "Admin Menu"
                UserRole.EMPLOYEE -> "Employee Menu"
            }
            Text(title, style = MaterialTheme.typography.titleMedium)
        }

        drawerItems.forEach { screen ->
            NavigationDrawerItem(
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = { onItemClick(screen) },
                icon = { Icon(screen.icon, contentDescription = null) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}
