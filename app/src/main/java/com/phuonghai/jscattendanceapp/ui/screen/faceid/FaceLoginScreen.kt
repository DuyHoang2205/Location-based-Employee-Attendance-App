//package com.phuonghai.jscattendanceapp.ui.screen.faceid
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.navigation.NavController
//import com.google.firebase.auth.FirebaseAuth
//import kotlinx.coroutines.delay
//import kotlinx.coroutines.tasks.await
//
//@Composable
//fun FaceLoginScreen(
//    navController: NavController
//) {
//    val viewModel: FaceAuthViewModel = hiltViewModel()
//    val state by viewModel.state.collectAsState()
//    var isProcessing by remember { mutableStateOf(false) }
//    val auth = FirebaseAuth.getInstance()
//
//    Box(Modifier.fillMaxSize()) {
//        CameraPreview { buffer ->
//            if (!isProcessing) {
//                isProcessing = true
//                viewModel.loginWithFace(buffer)
//            }
//        }
//
//        Text(
//            text = when (state) {
//                is FaceAuthState.Idle -> "Align your face to login"
//                is FaceAuthState.Processing -> "Processing..."
//                is FaceAuthState.Success -> {
//                    val msg = (state as FaceAuthState.Success).msg
//                    val parts = msg.split(";")
//                    val uid = parts[0].substringAfter("uid=")
//                    val email = parts.getOrNull(1)?.substringAfter("email=") ?: ""
//
//                    LaunchedEffect(email) {
//                        if (email.isNotBlank()) {
//                            val defaultPassword = "Linhga1234!" // must match signup
//
//                            try {
//                                auth.signInWithEmailAndPassword(email, defaultPassword).await()
//
//                                // ✅ Double-check user is logged in
//                                val currentUser = auth.currentUser
//                                if (currentUser != null && currentUser.uid == uid) {
//                                    // Small delay to ensure state propagation
//                                    delay(300)
//                                    navController.navigate("home") {
//                                        popUpTo("login") { inclusive = true }
//                                    }
//                                } else {
//                                    // fallback if uid mismatch
//                                }
//                            } catch (e: Exception) {
//                                // show error to user
//                            }
//                        }
//                    }
//                    "Login success ✅"
//                }
//                is FaceAuthState.Error -> (state as FaceAuthState.Error).msg
//            },
//            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
//        )
//
//        // Reset guard after state change
//        LaunchedEffect(state) { isProcessing = false }
//    }
//}
