package com.phuonghai.jscattendanceapp.ui.screen.employee

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.repository.UserRepository
import com.phuonghai.jscattendanceapp.data.model.User
import com.phuonghai.jscattendanceapp.ui.component.employee.screen.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AttendanceHistoryViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    var uiState by mutableStateOf(ProfileUiState())
        private set

    init {
        loadUser()
    }

    fun loadUser()
    {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            try{
                val user = userRepository.getCurrentUser()
                uiState = uiState.copy(user = user, isLoading = false)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }


}