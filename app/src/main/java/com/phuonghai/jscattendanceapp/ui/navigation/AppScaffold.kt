package com.phuonghai.jscattendanceapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.phuonghai.jscattendanceapp.ui.component.employee.screen.ProfileScreen
import com.phuonghai.jscattendanceapp.ui.component.employee.screen.SettingScreen
import com.phuonghai.jscattendanceapp.ui.screen.attendence.AttendanceScreen
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import com.phuonghai.jscattendanceapp.ui.screen.dashboard.DashboardScreen
import com.phuonghai.jscattendanceapp.ui.screen.report.AttendanceReportScreen
import com.phuonghai.jscattendanceapp.ui.screen.admin.AdminDashboardScreen
import com.phuonghai.jscattendanceapp.ui.screen.admin.AdminGeofenceScreen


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
    val startDest = when (role) {
        UserRole.ADMIN -> AppScreen.AdminDashboard.route
        UserRole.HR    -> AppScreen.HRDashboard.route
        else           -> AppScreen.Home.route
    }


    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                role = role,
                currentRoute = currentRoute,
                onItemClick = { screen ->
                    scope.launch { drawerState.close() }
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            launchSingleTop = true
                            popUpTo(navController.graph.startDestinationId) { inclusive = false }

                        }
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
                    actions = {
                        TextButton(onClick = onLogout) { Text("Logout") }
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDest,
                modifier = Modifier.padding(innerPadding)
            ) {
                // shared/employee
                composable(AppScreen.Home.route) { HomeContent() }
                composable(AppScreen.Profile.route) { ProfileScreen() }
                composable(AppScreen.Attendance.route) { AttendanceScreen() }
                composable(AppScreen.Settings.route) { SettingScreen() }

                // HR
                composable(AppScreen.HRDashboard.route) {
                    DashboardScreen(
                        onViewReport = { navController.navigate(AppScreen.Reports.route) },
                        onGenerateReport = { navController.navigate(AppScreen.Reports.route) }
                    )
                }
                composable(AppScreen.Reports.route) { AttendanceReportScreen() }

                // ADMIN
                composable(AppScreen.AdminDashboard.route) {
                    AdminDashboardScreen(
                        onManageGeofence = { navController.navigate(AppScreen.AdminGeofence.route) }
                    )
                }
                composable(AppScreen.AdminGeofence.route) { AdminGeofenceScreen() }
            }

        }

    }
}



@Composable
private fun titleForRoute(route: String?, role: UserRole): String {
    val visible = AllScreens.filter { role in it.visibleTo }
    return visible.firstOrNull { it.route == route }?.title
        ?: when (role) {
            UserRole.ADMIN -> "System Admin"
            UserRole.HR    -> "HR"
            else           -> "Employee"
        }
}


@Composable private fun HomeContent() {
    Text("Home", modifier = Modifier.padding(16.dp))
}

@Composable private fun HRDashboardContent() {
    Text("HR Dashboard", modifier = Modifier.padding(16.dp))
}

@Composable private fun HRReportsContent() {
    Text("HR Reports", modifier = Modifier.padding(16.dp))
}

