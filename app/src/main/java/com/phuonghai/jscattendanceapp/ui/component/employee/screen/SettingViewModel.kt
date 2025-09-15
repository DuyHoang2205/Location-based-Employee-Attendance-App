package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.repository.AuthRepository
import com.phuonghai.jscattendanceapp.ui.theme.ThemePreferences
import com.phuonghai.jscattendanceapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class SettingUiState(
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingUiState())
    val uiState: StateFlow<SettingUiState> = _uiState

    val currentUserEmail: String? = authRepo.getCurrentUserEmail()

    /** Flow for dark mode state */
    fun darkModeState(context: Context): Flow<Boolean> = ThemePreferences.getDarkMode(context)

    /** Set dark mode preference */
    fun setDarkMode(context: Context, enabled: Boolean) {
        viewModelScope.launch { ThemePreferences.setDarkMode(context, enabled) }
    }

    /** Change user password */
    fun changePassword(currentPassword: String, newPassword: String) {
        _uiState.value = SettingUiState(isLoading = true)
        viewModelScope.launch {
            when (val result = authRepo.changePassword(currentPassword, newPassword)) {
                is Resource.Success -> {
                    _uiState.value = SettingUiState(
                        isLoading = false,
                        success = true,
                        message = "Password updated successfully"
                    )
                }
                is Resource.Error -> {
                    _uiState.value = SettingUiState(
                        isLoading = false,
                        success = false,
                        message = result.message ?: "Failed to change password"
                    )
                }
                is Resource.Loading -> {
                    _uiState.value = SettingUiState(isLoading = true)
                }
            }
        }
    }

    /** Update user display name */
    fun updateUserName(newName: String) {
        _uiState.value = SettingUiState(isLoading = true)
        viewModelScope.launch {
            when (val result = authRepo.updateUserName(newName)) {
                is Resource.Success -> {
                    _uiState.value = SettingUiState(
                        isLoading = false,
                        success = true,
                        message = "Name updated successfully"
                    )
                }
                is Resource.Error -> {
                    _uiState.value = SettingUiState(
                        isLoading = false,
                        success = false,
                        message = result.message ?: "Failed to update name"
                    )
                }
                is Resource.Loading -> {
                    _uiState.value = SettingUiState(isLoading = true)
                }
            }
        }
    }

    /** Reset UI message */
    fun resetMessage() {
        _uiState.value = _uiState.value.copy(message = null, success = false)
    }
}
