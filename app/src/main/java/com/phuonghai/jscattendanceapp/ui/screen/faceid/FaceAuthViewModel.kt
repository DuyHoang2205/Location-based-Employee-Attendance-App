package com.phuonghai.jscattendanceapp.ui.screen.faceid

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.ml.FaceAuthManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import javax.inject.Inject

sealed class FaceAuthState {
    object Idle : FaceAuthState()
    object Processing : FaceAuthState()
    data class Success(val message: String) : FaceAuthState()
    data class Error(val error: String) : FaceAuthState()
}

@HiltViewModel
class FaceAuthViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow<FaceAuthState>(FaceAuthState.Idle)
    val state: StateFlow<FaceAuthState> = _state

    fun registerFace(context: Context, buffer: ByteBuffer) {
        _state.value = FaceAuthState.Processing
        viewModelScope.launch {
            val result = FaceAuthManager.registerFace(context, buffer)
            _state.value = result.fold(
                onSuccess = { FaceAuthState.Success("Face registered ✅") },
                onFailure = { FaceAuthState.Error("Failed: ${it.message}") }
            )
        }
    }

    fun loginWithFace(context: Context, buffer: ByteBuffer) {
        _state.value = FaceAuthState.Processing
        viewModelScope.launch {
            val result = FaceAuthManager.loginWithFace(context, buffer)
            _state.value = result.fold(
                onSuccess = { uid -> FaceAuthState.Success("Login success ✅ (uid=$uid)") },
                onFailure = { FaceAuthState.Error("Face not recognized ❌") }
            )
        }
    }

    fun reset() {
        _state.value = FaceAuthState.Idle
    }
}
