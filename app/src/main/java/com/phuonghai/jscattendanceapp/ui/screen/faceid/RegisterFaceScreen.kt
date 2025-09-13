package com.phuonghai.jscattendanceapp.ui.screen.faceid

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.ml.FaceAuthManager
import kotlinx.coroutines.launch

@Composable
fun RegisterFaceScreen(
    viewModel: FaceAuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    Box(Modifier.fillMaxSize()) {
        RequireCameraPermission {
            CameraPreview { buffer ->
                if (state !is FaceAuthState.Processing) {
                    viewModel.registerFace(context, buffer)
                }
            }
        }

        Text(
            text = when (state) {
                is FaceAuthState.Idle -> "Align your face to register"
                is FaceAuthState.Processing -> "Processing..."
                is FaceAuthState.Success -> (state as FaceAuthState.Success).message
                is FaceAuthState.Error -> (state as FaceAuthState.Error).error
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
        )
    }
}
