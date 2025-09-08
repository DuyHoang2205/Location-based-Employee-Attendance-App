package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.User
import com.phuonghai.jscattendanceapp.data.repository.UserRepository
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.ui.screen.dashboard.AttendanceSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ProfileViewModel @Inject constructor(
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
    fun updateUserName(newName: String) {
        uiState = uiState.copy(
            user = uiState.user?.copy(name = newName)
        )
    }

    fun updateUserEmail(newEmail: String) {
        uiState = uiState.copy(
            user = uiState.user?.copy(email = newEmail)
        )
    }

    fun saveUserChanges()
    {

    }
}

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)