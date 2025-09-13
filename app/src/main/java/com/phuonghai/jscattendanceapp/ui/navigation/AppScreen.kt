package com.phuonghai.jscattendanceapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.outlined.Place
sealed class AppScreen(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val visibleTo: Set<UserRole>
) {

    data object Home : AppScreen(
        route = "home_inner",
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
        route = "AdminDashboard",
        title = "AdminDashboard",
        icon = Icons.Outlined.Event,
        visibleTo = setOf(UserRole.ADMIN)
    )
    data object AdminGeofence : AppScreen(
        route = "AdminGeofence",
        title = "Geofence",
        icon = Icons.Outlined.Event,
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

    data object FaceLogin : AppScreen(
        route = "face_login",
        title = "Face Login",
        icon = Icons.Outlined.Face, // requires material-icons-extended
        visibleTo = emptySet() // not shown in drawer
    )

    data object FaceAttendance : AppScreen(
        route = "face_attendance",
        title = "Face Attendance",
        icon = Icons.Outlined.Face,
        visibleTo = emptySet() // only launched via AttendanceScreen button
    )
}

val AllScreens = listOf(
    //share
    AppScreen.Home,
    AppScreen.Profile,
    AppScreen.Attendance,
    AppScreen.Settings,
    //HR
    AppScreen.HRDashboard,
    AppScreen.Reports,
    //Admin
    AppScreen.AdminDashboard,
    AppScreen.AdminGeofence,
    //Face features
    AppScreen.FaceLogin,
    AppScreen.FaceAttendance
)
