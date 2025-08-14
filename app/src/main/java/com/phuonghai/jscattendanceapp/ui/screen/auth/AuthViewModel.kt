package com.phuonghai.jscattendanceapp.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<String?>(null)
    val authState = _authState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val result = authRepository.login(email, password)
            _authState.value = result.exceptionOrNull()?.message ?: "Login success"
        }
    }

    fun signup(email: String, password: String) {
        viewModelScope.launch {
            val result = authRepository.signup(email, password)
            _authState.value = result.exceptionOrNull()?.message ?: "Signup success"
        }
    }

    fun logout() {
        authRepository.logout()
        _authState.value = "Logged out"
    }
}