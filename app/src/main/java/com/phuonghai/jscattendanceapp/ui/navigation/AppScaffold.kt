package com.phuonghai.jscattendanceapp.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.phuonghai.jscattendanceapp.ui.component.employee.screen.ProfileScreen
import com.phuonghai.jscattendanceapp.ui.component.employee.screen.SettingScreen
import com.phuonghai.jscattendanceapp.ui.screen.admin.AdminDashboardScreen
import com.phuonghai.jscattendanceapp.ui.screen.admin.AdminGeofenceScreen
import com.phuonghai.jscattendanceapp.ui.screen.attendence.AttendanceScreen
import com.phuonghai.jscattendanceapp.ui.screen.dashboard.HRDashboardScreen
import com.phuonghai.jscattendanceapp.ui.screen.report.AttendanceReportScreen
import kotlinx.coroutines.launch
import com.phuonghai.jscattendanceapp.ui.screen.notifications.NotificationsScreen
@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    role: UserRole,
    onLogout: () -> Unit = {}
) {
    val navController: NavHostController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    // ✅ Start destinations by role
    val startDestination = when (role) {
        UserRole.HR -> AppScreen.HRDashboard.route
        UserRole.ADMIN -> AppScreen.AdminDashboard.route
        UserRole.EMPLOYEE -> AppScreen.Home.route
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                role = role,
                currentRoute = currentRoute,
                onItemClick = { screen ->
                    scope.launch { drawerState.close() }
                    if (currentRoute == screen.route) return@AppDrawer
                    navController.navigate(screen.route) {
                        popUpTo(startDestination) { inclusive = false }
                        launchSingleTop = true
                        restoreState = false
                    }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    title = { Text(titleForRoute(currentRoute, role)) },
                    actions = { TextButton(onClick = onLogout) { Text("Logout") } }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {
                // Employee Home (only reachable/visible for EMPLOYEE)
                composable(AppScreen.Home.route) {
                    if (role == UserRole.EMPLOYEE) {
                        Text("Home", modifier = Modifier.padding(16.dp))
                    }
                }

                // Common
                composable(AppScreen.Profile.route) { ProfileScreen() }
                composable(AppScreen.Attendance.route) { AttendanceScreen() }
                composable(AppScreen.Settings.route) { SettingScreen() }
                composable(AppScreen.Notifications.route) { NotificationsScreen() }

                // HR
                composable(AppScreen.HRDashboard.route) {
                    if (role == UserRole.HR) {
                        HRDashboardScreen(
                            onViewReport = { navController.navigate(AppScreen.Reports.route) },
                            onManageGeofence = { navController.navigate(AppScreen.AdminGeofence.route) }
                        )

                    }
                }
                composable(AppScreen.Reports.route) {
                    if (role == UserRole.HR) AttendanceReportScreen()
                }


                // Admin (and shared)
                composable(AppScreen.AdminDashboard.route) {
                    if (role == UserRole.ADMIN) {
                        AdminDashboardScreen(
                            onManageGeofence = { navController.navigate(AppScreen.AdminGeofence.route) },
                            onAdminSettings = { navController.navigate(AppScreen.Settings.route) },
                        )
                    }
                }
                composable(AppScreen.AdminGeofence.route) { AdminGeofenceScreen() }

            }
        }
    }
}

@Composable
private fun titleForRoute(route: String?, role: UserRole): String {
    val visible = AllScreens.filter { role in it.visibleTo }.distinctBy { it.route }
    return visible.firstOrNull { it.route == route }?.title
        ?: when (role) {
            UserRole.HR -> "HR"
            UserRole.ADMIN -> "Admin"
            UserRole.EMPLOYEE -> "Employee"
        }
}
