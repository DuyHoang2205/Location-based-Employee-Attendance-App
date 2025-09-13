package com.phuonghai.jscattendanceapp.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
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
import com.phuonghai.jscattendanceapp.ui.screen.admin.AdminHomeScreen
import com.phuonghai.jscattendanceapp.ui.screen.attendence.AttendanceScreen
import com.phuonghai.jscattendanceapp.ui.screen.dashboard.HRDashboardScreen
import com.phuonghai.jscattendanceapp.ui.screen.faceid.FaceAttendanceScreen
import com.phuonghai.jscattendanceapp.ui.screen.faceid.FaceLoginScreen
import com.phuonghai.jscattendanceapp.ui.screen.hr.HRHomeScreen
import com.phuonghai.jscattendanceapp.ui.screen.faceid.RegisterFaceScreen
import com.phuonghai.jscattendanceapp.ui.screen.report.AttendanceReportScreen
import kotlinx.coroutines.launch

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

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                role = role,
                currentRoute = currentRoute,
                onItemClick = { screen ->
                    scope.launch { drawerState.close() }

                    if (currentRoute == screen.route) return@AppDrawer

                    if (screen == AppScreen.Home) {
                        // Reset stack to Home
                        navController.navigate(AppScreen.Home.route) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                            restoreState = false
                        }
                    } else {
                        // Navigate without restoring prior stack
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = false }
                            launchSingleTop = true
                            restoreState = false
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
                    actions = { TextButton(onClick = onLogout) { Text("Logout") } }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = AppScreen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                // HOME: per-role landing
                composable(AppScreen.Home.route) {
                    when (role) {
                        UserRole.ADMIN -> AdminHomeScreen(
                            onOpenGeofence = { navController.navigate(AppScreen.AdminGeofence.route) }
                        )
                        UserRole.HR -> HRHomeScreen(
                            onViewReport = { navController.navigate(AppScreen.Reports.route) },
                            onManageGeofence = { navController.navigate(AppScreen.AdminGeofence.route) }
                        )
                        else -> HomeContent()
                    }
                }

                // Common / existing
                composable(AppScreen.Profile.route) { ProfileScreen() }
                composable(AppScreen.Attendance.route) { AttendanceScreen(navController = navController) }
                composable(AppScreen.Settings.route) { SettingScreen(navController = navController) }

                // HR routes
                //composable(AppScreen.HRDashboard.route) { HRDashboardContent() }
                composable(AppScreen.Reports.route) { AttendanceReportScreen() } // <— show your report screen

                // Admin / shared with HR
                composable(AppScreen.AdminDashboard.route) {
                    AdminDashboardScreen(
                        onManageGeofence = {navController.navigate(AppScreen.AdminGeofence.route)}
                    ) }
                composable(AppScreen.AdminGeofence.route) { AdminGeofenceScreen() } // visible to ADMIN + HR
                composable(AppScreen.HRDashboard.route) {
                    HRDashboardScreen(
                        onViewReport = { navController.navigate(AppScreen.Reports.route) },
                        onManageGeofence = { navController.navigate(AppScreen.AdminGeofence.route) },
                       // onGenerateReport = {  navController.navigate (AppScreen.Reports.route) }
                    )
                }

                //Face ID Attendance
                composable(AppScreen.FaceLogin.route) {
                    FaceLoginScreen(
                        onLoginSuccess = { uid ->
                            // ✅ After login, go straight to Home
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }

                composable("face_attendance") { FaceAttendanceScreen(navController) }
                composable("register_face") {
                    RegisterFaceScreen(
                        onRegistered = {
                            // After successful registration, go back to Settings/Profile
                            navController.popBackStack(AppScreen.Settings.route, false)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun titleForRoute(route: String?, role: UserRole): String {
    val visible = AllScreens.filter { role in it.visibleTo }
    return visible.firstOrNull { it.route == route }?.title
        ?: when (role) {
            UserRole.HR -> "HR"
            UserRole.ADMIN -> "Admin"
            UserRole.EMPLOYEE -> "Employee"
        }
}

@Composable private fun HomeContent() {
    Text("Home", modifier = Modifier.padding(16.dp))
}

@Composable private fun HRDashboardContent() {
    Text("HR Dashboard", modifier = Modifier.padding(16.dp))
}

@Composable private fun HRStaffContent() {
    Text("HR Staff", modifier = Modifier.padding(16.dp))
}

@Composable private fun HRReportsContent() {
    Text("HR Reports", modifier = Modifier.padding(16.dp))
}
