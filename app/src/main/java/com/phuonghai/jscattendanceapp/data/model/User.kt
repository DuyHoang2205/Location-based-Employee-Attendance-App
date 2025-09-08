package com.phuonghai.jscattendanceapp.data.model

import com.phuonghai.jscattendanceapp.ui.navigation.UserRole

data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val role: UserRole = UserRole.EMPLOYEE, // default role
    val createdAt: Long = System.currentTimeMillis()
)
