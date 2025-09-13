package com.phuonghai.jscattendanceapp.ui.screen.faceid

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.Status
import com.phuonghai.jscattendanceapp.ui.screen.attendence.AttendanceViewModel
import com.phuonghai.jscattendanceapp.ui.screen.faceid.CameraPreview
import com.phuonghai.jscattendanceapp.ui.screen.faceid.RequireCameraPermission
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FaceAttendanceScreen(
    navController: NavController,
    faceViewModel: FaceAuthViewModel = hiltViewModel(),
    attendanceViewModel: AttendanceViewModel = hiltViewModel()
) {
    val state by faceViewModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    RequireCameraPermission {
        Box(Modifier.fillMaxSize()) {
            CameraPreview { buffer ->
                if (state !is FaceAuthState.Processing) {
                    faceViewModel.loginWithFace(buffer)
                }
            }

            Text(
                text = when (state) {
                    is FaceAuthState.Idle -> "Align your face to check in"
                    is FaceAuthState.Processing -> "Processing..."
                    is FaceAuthState.Success -> {
                        val uid = (state as FaceAuthState.Success).msg
                        scope.launch {
                            val record = AttendanceRecord(
                                employeeId = uid,
                                timestamp = System.currentTimeMillis(),
                                latitude = 0.0,
                                longitude = 0.0,
                                status = Status.CHECK_IN,
                                note = "Checked in with Face"
                            )
                            attendanceViewModel.addAttendance(record)
                        }
                        navController.popBackStack()
                        "Attendance marked ✅"
                    }
                    is FaceAuthState.Error -> (state as FaceAuthState.Error).msg
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            )
        }
    }
}
