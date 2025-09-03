package com.phuonghai.jscattendanceapp.ui.screen.auth

sealed class AuthState {
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Authenticated(val uid: String, val role: String) : AuthState()
    data class Error(val message: String) : AuthState()
}