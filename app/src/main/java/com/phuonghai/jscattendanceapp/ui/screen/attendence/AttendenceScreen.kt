package com.phuonghai.jscattendanceapp.ui.screen.attendence

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.Geofence
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.utils.GeofenceService
import com.phuonghai.jscattendanceapp.utils.GeofenceUtils

@RequiresApi(Build.VERSION_CODES.Q)
@SuppressLint("MissingPermission")
@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val records by viewModel.records.collectAsState()
    val context = LocalContext.current

    var hasCoarseLocation by remember { mutableStateOf(false) }
    var hasFineLocation by remember { mutableStateOf(false) }
    var hasBackgroundLocation by remember { mutableStateOf(false) }

// Launcher for background location
    val backgroundLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasBackgroundLocation = granted
        if (!granted) {
            Log.e("AttendanceScreen", "Background location permission denied")
        }
    }
// Launcher for fine location
    val fineLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasFineLocation = granted
        if (!granted) {
            Log.e("AttendanceScreen", "Fine location permission denied")
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasBackgroundLocation) {
            backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
    }

// Launcher for coarse location
    val coarseLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCoarseLocation = granted
        if (!granted) {
            Log.e("AttendanceScreen", "Coarse location permission denied")
        } else if (!hasFineLocation) {
            fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }


    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    when {
                        !hasCoarseLocation -> {
                            coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                        !hasFineLocation -> {
                            fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasBackgroundLocation -> {
                            backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        }
                        else -> {
                            try {
                                // ✅ Permissions are granted → safe to add geofence
                                val geofence = GeofenceUtils.buildGeofence(
                                    id = "office",
                                    lat = 10.796069,
                                    lng = 106.6830349,
                                    radius = 300f
                                )
                                val request = GeofenceUtils.buildRequest(geofence)
                                val client = GeofenceUtils.getClient(context)

                                client.addGeofences(
                                    request,
                                    GeofenceUtils.getPendingIntent(context)
                                )
                                    .addOnSuccessListener {
                                        Log.d("AttendanceScreen", "Geofence added successfully")
                                    }
                                    .addOnFailureListener { e ->
                                        Log.e("AttendanceScreen", "Failed to add geofence: ${e.message}", e)
                                    }
                            } catch (se: SecurityException) {
                                Log.e("AttendanceScreen", "Location permission missing", se)
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Enable Geofence")
            }


            OutlinedButton(
                onClick = { viewModel.clearAll() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Clear All")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Attendance History", style = MaterialTheme.typography.titleMedium)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(records) { record ->
                AttendanceCard(record)
            }
        }
    }
}

    @Composable
    fun AttendanceCard(record: AttendanceRecord) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Status
                Text("Status: ${record.status}")

                // Timestamp
                val formatter = java.text.DateFormat.getTimeInstance()
                Text("Time: ${formatter.format(record.timestamp)}")

                // Coordinates
                Text("Lat: %.5f, Lng: %.5f".format(record.latitude, record.longitude))

                // Accuracy
                Text("Accuracy: ±${record.accuracyM} m")
            }
        }
    }