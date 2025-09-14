package com.phuonghai.jscattendanceapp.ui.screen.faceid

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
    data class Success(val msg: String) : FaceAuthState()
    data class Error(val msg: String) : FaceAuthState()
}

@HiltViewModel
class FaceAuthViewModel @Inject constructor(
    private val faceAuthManager: FaceAuthManager
) : ViewModel() {

    private val _state = MutableStateFlow<FaceAuthState>(FaceAuthState.Idle)
    val state: StateFlow<FaceAuthState> = _state

    fun registerFace(buffer: ByteBuffer) {
        _state.value = FaceAuthState.Processing
        viewModelScope.launch {
            val result = faceAuthManager.registerFace(buffer)
            _state.value = result.fold(
                onSuccess = { FaceAuthState.Success("Face registered ✅") },
                onFailure = { FaceAuthState.Error("Failed: ${it.message}") }
            )
        }
    }

    fun loginWithFace(buffer: ByteBuffer) {
        _state.value = FaceAuthState.Processing
        viewModelScope.launch {
            val result = faceAuthManager.loginWithFace(buffer)
            _state.value = result.fold(
                onSuccess = { (uid, email) ->
                    FaceAuthState.Success("Login success ✅ uid=$uid;email=$email")
                },
                onFailure = { FaceAuthState.Error("Face not recognized ❌") }
            )
        }
    }
}