package com.phuonghai.jscattendanceapp.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.repository.AuthRepository
import com.phuonghai.jscattendanceapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForgotPasswordUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState

    fun sendResetEmail(email: String) {
        _uiState.value = ForgotPasswordUiState(isLoading = true)
        viewModelScope.launch {
            when (val result = authRepo.sendPasswordResetEmail(email)) {
                is Resource.Success -> _uiState.value =
                    ForgotPasswordUiState(success = true, message = "Reset email sent to $email")
                is Resource.Error -> _uiState.value =
                    ForgotPasswordUiState(message = result.message ?: "Failed to send reset email")

                Resource.Loading -> {}
            }
        }
    }

    fun resetMessage() {
        _uiState.value = _uiState.value.copy(message = null, success = false)
    }
}