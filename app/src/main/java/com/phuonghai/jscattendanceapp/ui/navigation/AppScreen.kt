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
        visibleTo = setOf(UserRole.EMPLOYEE)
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
//    data object Notifications : AppScreen(
//        route = "notifications",
//        title = "Notifications",
//        icon = Icons.Outlined.Notifications,
//        visibleTo = setOf(UserRole.EMPLOYEE, UserRole.HR, UserRole.ADMIN)
//    )

    data object AttendanceHistory : AppScreen(
        route = "attendance_history",
        title = "Attendance History",
        icon = Icons.Outlined.ChecklistRtl,
        visibleTo = setOf(UserRole.EMPLOYEE)
    )
    // ✅ Face features
//    data object FaceLogin : AppScreen(
//        route = "face_login",
//        title = "Face Login",
//        icon = Icons.Outlined.Face,
//        visibleTo = emptySet() // hidden from drawer
//    )

    data object FaceCheckIn : AppScreen(
        route = "face_checkin",
        title = "Face Check-In",
        icon = Icons.Outlined.Face,
        visibleTo = emptySet() // hidden from drawer, only launched from Attendance
    )

    data object FaceCheckOut : AppScreen(
        route = "face_checkout",
        title = "Face Check-Out",
        icon = Icons.Outlined.Face,
        visibleTo = emptySet()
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
    AppScreen.AdminDashboard,
    AppScreen.HRDashboard,
    AppScreen.AdminGeofence,
    AppScreen.Attendance,
    AppScreen.Reports,
    AppScreen.AttendanceHistory,
    AppScreen.Profile,
//    AppScreen.Notifications,
    AppScreen.Settings,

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
    AppScreen.FaceCheckIn,
    AppScreen.FaceCheckOut,
    AppScreen.RegisterFace
)
