package com.phuonghai.jscattendanceapp.ui.screen.faceid

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@Composable
fun RegisterFaceScreen(navController: NavController) {
    RequireCameraPermission {
        RegisterFaceContent(navController)
    }
}

@Composable
private fun RegisterFaceContent(navController: NavController) {
    val viewModel: FaceAuthViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    var isProcessing by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        CameraPreview { buffer ->
            if (!isProcessing) {
                isProcessing = true
                viewModel.registerFace(buffer)
            }
        }

        Text(
            text = when (state) {
                is FaceAuthState.Idle -> "Align your face to register"
                is FaceAuthState.Processing -> "Registering..."
                is FaceAuthState.Success -> {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                    "Face registered ✅"
                }
                is FaceAuthState.Error -> (state as FaceAuthState.Error).msg
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
        )

        LaunchedEffect(state) { isProcessing = false }
    }
}
