package com.phuonghai.jscattendanceapp.ui.navigation

enum class UserRole { EMPLOYEE, HR, ADMIN }
fun String.toUserRoleOrNull(): UserRole? = runCatching {
    UserRole.valueOf(this.uppercase())
}.getOrNull()