package com.phuonghai.jscattendanceapp.ui.screen.faceid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.phuonghai.jscattendanceapp.ml.FaceAuthManager
import kotlinx.coroutines.launch
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun FaceLoginScreen(
    onLoginSuccess: (String) -> Unit,
    viewModel: FaceAuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    Box(Modifier.fillMaxSize()) {
        RequireCameraPermission {
            CameraPreview { buffer ->
                if (state !is FaceAuthState.Processing) {
                    viewModel.loginWithFace(context, buffer)
                }
            }
        }

        Text(
            text = when (state) {
                is FaceAuthState.Idle -> "Align your face to login"
                is FaceAuthState.Processing -> "Processing..."
                is FaceAuthState.Success -> {
                    val msg = (state as FaceAuthState.Success).message
                    // Extract UID from message
                    val uid = msg.substringAfter("uid=", "")
                    if (uid.isNotEmpty()) onLoginSuccess(uid)
                    msg
                }
                is FaceAuthState.Error -> (state as FaceAuthState.Error).error
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
        )
    }
}
