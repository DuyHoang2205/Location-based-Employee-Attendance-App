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
    data object Notifications : AppScreen(
        route = "notifications",
        title = "Notifications",
        icon = Icons.Outlined.Notifications,
        visibleTo = setOf(UserRole.EMPLOYEE, UserRole.HR, UserRole.ADMIN)
    )




    data object AttendanceHistory : AppScreen(
        route = "attendance_history",
        title = "Attendance History",
        icon = Icons.Outlined.ChecklistRtl,
        visibleTo = setOf(UserRole.EMPLOYEE)
    )
}

val AllScreens = listOf(
    //share
    AppScreen.Home,
    AppScreen.AdminDashboard,
    AppScreen.HRDashboard,
    AppScreen.AdminGeofence,
    AppScreen.Attendance,
    AppScreen.Reports,
    AppScreen.Profile,
    AppScreen.Notifications,
    AppScreen.Settings,

    //Admin
    AppScreen.AdminDashboard,
    AppScreen.AdminGeofence,
    //Employee
    AppScreen.AttendanceHistory
)
