package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.repository.AuthRepository
import com.phuonghai.jscattendanceapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val success: Boolean = false
)

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val authRepo: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingUiState())
    val uiState: StateFlow<SettingUiState> = _uiState

    fun changePassword(current: String, new: String) {
        _uiState.value = SettingUiState(isLoading = true)
        viewModelScope.launch {
            when (val result = authRepo.changePassword(current, new)) {
                is Resource.Success -> _uiState.value = SettingUiState(
                    success = true,
                    message = "Password changed successfully"
                )
                is Resource.Error -> _uiState.value = SettingUiState(
                    message = result.message
                )
                is Resource.Loading -> _uiState.value = SettingUiState(isLoading = true)
            }
        }
    }

    fun resetMessage() {
        _uiState.value = _uiState.value.copy(message = null, success = false)
    }
}