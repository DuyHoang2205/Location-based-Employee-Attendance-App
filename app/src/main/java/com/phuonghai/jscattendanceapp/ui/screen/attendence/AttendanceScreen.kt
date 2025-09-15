package com.phuonghai.jscattendanceapp.ui.screen.attendence

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.phuonghai.jscattendanceapp.data.model.Status
import com.phuonghai.jscattendanceapp.ui.navigation.AppScreen
import com.phuonghai.jscattendanceapp.utils.GeofenceService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AttendanceScreen(
    navController: NavController,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    var isServiceRunning by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // --- Permissions ---
    val foregroundServiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startGeofenceService(context) { isServiceRunning = true }
    }
    val coarseLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) foregroundServiceLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    // Auto-start sync on launch
    LaunchedEffect(Unit) {
        coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        uid.takeIf { it.isNotBlank() }?.let { viewModel.syncNow(it) }
    }

    // Check last record
    val records by viewModel.records.collectAsState()
    val lastRecord = records.filter { it.employeeId == uid }.maxByOrNull { it.timestamp }
    val shouldShowCheckIn = lastRecord == null || lastRecord.status == Status.CHECK_OUT
    val shouldShowCheckOut = lastRecord?.status == Status.CHECK_IN

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Geofence status row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Geofencing: ${if (isServiceRunning) "Active ✅" else "Inactive ❌"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isServiceRunning) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error
                        )
                        AssistChip(
                            onClick = {},
                            label = { Text(if (isServiceRunning) "Running" else "Stopped") },
                            enabled = false
                        )
                    }

                    // Action buttons
                    Button(
                        onClick = {
                            if (!isServiceRunning) {
                                coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            } else {
                                stopGeofenceService(context) { isServiceRunning = false }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isServiceRunning) "Stop Geofence" else "Start Geofence")
                    }

                    if (shouldShowCheckIn) {
                        Button(
                            onClick = {
                                handleAttendanceAction(
                                    context, viewModel, uid, Status.CHECK_IN,
                                    navController, snackbarHostState, coroutineScope
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) { Text("Face Check-In") }
                    }

                    if (shouldShowCheckOut) {
                        Button(
                            onClick = {
                                handleAttendanceAction(
                                    context, viewModel, uid, Status.CHECK_OUT,
                                    navController, snackbarHostState, coroutineScope
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) { Text("Face Check-Out") }
                    }
                }
            }
        }
    }
}

// --- Shared helpers ---
private fun handleAttendanceAction(
    context: Context,
    viewModel: AttendanceViewModel,
    uid: String,
    status: Status,
    navController: NavController,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope
) {
    startGeofenceService(context) {}
    val route = if (status == Status.CHECK_IN) AppScreen.FaceCheckIn.route else AppScreen.FaceCheckOut.route
    navController.navigate(route)

    val record = com.phuonghai.jscattendanceapp.data.model.AttendanceRecord(
        employeeId = uid,
        timestamp = System.currentTimeMillis(),
        latitude = 0.0,
        longitude = 0.0,
        status = status,
        note = "Face ${status.name.replace("_", " ")} started"
    )
    viewModel.addAttendance(record)

    coroutineScope.launch {
        snackbarHostState.showSnackbar("Face ${status.name.replace("_", " ")} started ✅")
    }
}

private fun startGeofenceService(context: Context, onStarted: () -> Unit) {
    val serviceIntent = Intent(context, GeofenceService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(serviceIntent)
    else context.startService(serviceIntent)
    onStarted()
}

private fun stopGeofenceService(context: Context, onStopped: () -> Unit) {
    val serviceIntent = Intent(context, GeofenceService::class.java)
    context.stopService(serviceIntent)
    onStopped()
}
