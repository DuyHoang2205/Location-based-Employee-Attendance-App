package com.phuonghai.jscattendanceapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppScreen(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val visibleTo: Set<UserRole>
) {

    data object Home : AppScreen(
        route = "home",
        title = "Home",
        icon = Icons.Outlined.Home,
        visibleTo = setOf(UserRole.EMPLOYEE, UserRole.HR, UserRole.ADMIN)
    )

    data object Profile : AppScreen(
        route = "profile",
        title = "Profile",
        icon = Icons.Outlined.AccountCircle,
        visibleTo = setOf(UserRole.EMPLOYEE, UserRole.HR, UserRole.ADMIN)
    )

    data object Attendance : AppScreen(
        route = "attendance",
        title = "Attendance",
        icon = Icons.Outlined.Event,
        visibleTo = setOf(UserRole.EMPLOYEE, UserRole.HR)
    )
    data object AdminDashboard : AppScreen(
        route = "admin_dashboard",
        title = "Admin Dashboard",
        icon = Icons.Outlined.DashboardCustomize,
        visibleTo = setOf(UserRole.ADMIN)
    )
    data object AdminGeofence : AppScreen(
        route = "admin_geofence",
        title = "Geofence",
        icon = Icons.Outlined.Place,
        visibleTo = setOf(UserRole.ADMIN, UserRole.HR)
    )

    data object Settings : AppScreen(
        route = "settings",
        title = "Settings",
        icon = Icons.Outlined.Settings,
        visibleTo = setOf(UserRole.EMPLOYEE, UserRole.HR, UserRole.ADMIN)
    )

    data object HRDashboard : AppScreen(
        route = "hr_dashboard",
        title = "HR Dashboard",
        icon = Icons.Outlined.DashboardCustomize,
        visibleTo = setOf(UserRole.HR)
    )

    data object Reports : AppScreen(
        route = "hr_reports",
        title = "Reports",
        icon = Icons.Outlined.Assessment,
        visibleTo = setOf(UserRole.HR)
    )

    // ✅ Face features
    data object FaceLogin : AppScreen(
        route = "face_login",
        title = "Face Login",
        icon = Icons.Outlined.Face,
        visibleTo = emptySet() // hidden from drawer
    )

    data object FaceAttendance : AppScreen(
        route = "face_attendance",
        title = "Face Attendance",
        icon = Icons.Outlined.Face,
        visibleTo = emptySet() // only launched from AttendanceScreen
    )

    // ✅ Added: Register Face screen
    data object RegisterFace : AppScreen(
        route = "register_face",
        title = "Register Face",
        icon = Icons.Outlined.Face,
        visibleTo = emptySet() // hidden from drawer, only via Profile/Settings
    )
}

val AllScreens = listOf(
    // Shared
    AppScreen.Home,
    AppScreen.Profile,
    AppScreen.Attendance,
    AppScreen.Settings,

    // HR
    AppScreen.HRDashboard,
    AppScreen.Reports,

    // Admin
    AppScreen.AdminDashboard,
    AppScreen.AdminGeofence,

    // Face features
    AppScreen.FaceLogin,
    AppScreen.FaceAttendance,
    AppScreen.RegisterFace
)
