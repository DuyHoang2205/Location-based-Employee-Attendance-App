package com.phuonghai.jscattendanceapp.ui.screen.faceid

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.Status
import com.phuonghai.jscattendanceapp.ui.screen.attendence.AttendanceViewModel
import com.phuonghai.jscattendanceapp.ml.FaceAuthManager
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FaceAttendanceScreen(
    navController: NavController,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    RequireCameraPermission {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var message by remember { mutableStateOf("Align your face to check in") }
        var isProcessing by remember { mutableStateOf(false) }

        Box(Modifier.fillMaxSize()) {
            CameraPreview(onFaceCaptured = { buffer ->
                if (!isProcessing) {
                    isProcessing = true
                    scope.launch {
                        val result = FaceAuthManager.loginWithFace(context, buffer)
                        message = result.fold(
                            onSuccess = { uid ->
                                val record = AttendanceRecord(
                                    employeeId = uid,
                                    timestamp = System.currentTimeMillis(),
                                    latitude = 0.0,
                                    longitude = 0.0,
                                    status = Status.CHECK_IN,
                                    note = "Checked in with Face"
                                )
                                viewModel.addAttendance(record)
                                navController.popBackStack()
                                "Attendance marked ✅"
                            },
                            onFailure = { "Face not recognized ❌" }
                        )
                        isProcessing = false
                    }
                }
            })

            Text(
                text = message,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            )
        }
    }
}
