package com.phuonghai.jscattendanceapp.ui.screen.faceid

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.Status
import com.phuonghai.jscattendanceapp.ui.screen.attendence.AttendanceViewModel
import kotlinx.coroutines.launch

@Composable
fun FaceAttendanceScreen(
    navController: NavController,
    isCheckIn: Boolean,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val faceVM: FaceAuthViewModel = hiltViewModel()
    val state by faceVM.state.collectAsState()
    var isProcessing by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            CameraPreview { buffer ->
                if (!isProcessing) {
                    isProcessing = true
                    Log.d("FaceAttendance", "📷 Captured face buffer, starting loginWithFace...")
                    faceVM.loginWithFace(buffer)
                }
            }

            Text(
                text = when (state) {
                    is FaceAuthState.Idle -> if (isCheckIn) "Align your face to check-in" else "Align your face to check-out"
                    is FaceAuthState.Processing -> "Checking..."
                    is FaceAuthState.Success -> {
                        val msg = (state as FaceAuthState.Success).msg
                        val parts = msg.split(";")
                        val uid = parts[0].substringAfter("uid=")
                        val email = parts.getOrNull(1)?.substringAfter("email=") ?: ""
                        val auth = FirebaseAuth.getInstance()
                        val currentAuthUid = auth.currentUser?.uid

                        LaunchedEffect(uid) {
                            Log.d("FaceAttendance", "✅ Face recognized. uid=$uid, email=$email, authUid=$currentAuthUid")

                            if (currentAuthUid != null && currentAuthUid == uid) {
                                val record = AttendanceRecord(
                                    employeeId = uid,
                                    status = if (isCheckIn) Status.CHECK_IN else Status.CHECK_OUT,
                                    note = if (isCheckIn) "Face check-in" else "Face check-out"
                                )
                                viewModel.addAttendance(record)

                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isCheckIn) "✅ Face Check-In Successful" else "✅ Face Check-Out Successful"
                                    )
                                }

                                navController.popBackStack()
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("❌ Auth mismatch, cannot save record")
                                }
                            }
                        }

                        if (isCheckIn) "Face recognized ✅ Checking in..." else "Face recognized ✅ Checking out..."
                    }
                    is FaceAuthState.Error -> {
                        val err = (state as FaceAuthState.Error).msg
                        Log.e("FaceAttendance", "❌ Face check-in/out failed: $err")

                        LaunchedEffect(err) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("❌ $err")
                            }
                        }

                        err
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            )

            LaunchedEffect(state) { isProcessing = false }
        }
    }
}
