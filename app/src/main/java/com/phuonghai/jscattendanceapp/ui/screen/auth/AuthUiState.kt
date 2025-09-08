package com.phuonghai.jscattendanceapp.ui.screen.auth

import com.phuonghai.jscattendanceapp.ui.navigation.UserRole


sealed class AuthUiState {
    data object Idle: AuthUiState()
    data object Loading: AuthUiState()
    data class SignupSuccess(val message: String = "Signup success"): AuthUiState()
    data class LoggedOut(val message: String = "Logged out"): AuthUiState()
    data class LoginSuccess(val role: UserRole): AuthUiState()
    data class Error(val message: String): AuthUiState()
}