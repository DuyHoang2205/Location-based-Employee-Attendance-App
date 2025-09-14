package com.phuonghai.jscattendanceapp.ui.screen.attendence

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.Status
import com.phuonghai.jscattendanceapp.ui.navigation.AppScreen
import com.phuonghai.jscattendanceapp.utils.GeofenceService
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.*

@SuppressLint("UnrememberedMutableState")
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AttendanceScreen(
    navController: NavController,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val records by viewModel.records.collectAsState()
    var searchText by remember { mutableStateOf("") }
    val filters = listOf("All", "Synced", "Pending", "Flagged")
    var selectedFilter by remember { mutableStateOf("All") }
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    var isServiceRunning by remember { mutableStateOf(false) }

    // --- Snackbar host ---
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // --- Permissions ---
    val foregroundServiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startGeofenceService(context) { isServiceRunning = true }
            runInitialGeofenceCheck(context, viewModel) // ✅ check immediately
        }
    }

    val backgroundLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                foregroundServiceLauncher.launch(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
            } else {
                startGeofenceService(context) { isServiceRunning = true }
                runInitialGeofenceCheck(context, viewModel)
            }
        }
    }

    val fineLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                foregroundServiceLauncher.launch(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
            } else {
                startGeofenceService(context) { isServiceRunning = true }
                runInitialGeofenceCheck(context, viewModel)
            }
        }
    }

    val coarseLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    // 🔑 Auto-start when screen loads
    LaunchedEffect(Unit) {
        coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        viewModel.syncNow(uid)



        // sync local ↔ remote
    }
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Log.e("AttendanceScreen", "❌ Notifications disabled")
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        val uidNow = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        viewModel.syncNow(uidNow)
    }

    // --- NEW: check last record to decide button ---
    val lastRecord = records
        .filter { it.employeeId == uid }
        .maxByOrNull { it.timestamp }

    val shouldShowCheckIn = lastRecord == null || lastRecord.status == Status.CHECK_OUT
    val shouldShowCheckOut = lastRecord?.status == Status.CHECK_IN

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // --- Geofence status ---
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

        Spacer(modifier = Modifier.height(12.dp))
//        Text("Attendance", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        )

        Spacer(modifier = Modifier.height(5.dp))
        FilterChips(filters = filters, selectedFilter = selectedFilter, onFilterSelected = { selectedFilter = it })

        Spacer(modifier = Modifier.height(12.dp))

        // --- Manual Start/Stop ---
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (!isServiceRunning) coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                else stopGeofenceService(context) { isServiceRunning = false }
            }, modifier = Modifier.weight(1f)) {
                Text(if (isServiceRunning) "Stop Geofence" else "Start Geofence")
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Attendance", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            )

            Spacer(modifier = Modifier.height(5.dp))
            FilterChips(filters = filters, selectedFilter = selectedFilter, onFilterSelected = { selectedFilter = it })

            Spacer(modifier = Modifier.height(12.dp))

            // --- Manual Start/Stop + Face Attendance ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Geofence toggle
                Button(
                    onClick = {
                        if (!isServiceRunning) coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        else stopGeofenceService(context) { isServiceRunning = false }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isServiceRunning) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary,
                        contentColor = if (isServiceRunning) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(if (isServiceRunning) "Stop Geofence" else "Start Geofence")
                }

                // Face Attendance buttons (alternate)
                when {
                    shouldShowCheckIn -> {
                        Button(
                            onClick = {
                                navController.navigate(AppScreen.FaceCheckIn.route)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Face Check-In started ✅")
                                }
                            },
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        ) { Text("Face Check-In") }
                    }
                    shouldShowCheckOut -> {
                        Button(
                            onClick = {
                                navController.navigate(AppScreen.FaceCheckOut.route)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Face Check-Out started ✅")
                                }
                            },
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) { Text("Face Check-Out") }
                    }
                }

                // Clear all
                OutlinedButton(
                    onClick = { viewModel.clearAll() },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Clear All") }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Attendance History", style = MaterialTheme.typography.titleMedium)

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(records, key = { it.localId }) { record ->
                    AttendanceCard(record)
                }
            }
        }
    }
}

@Composable
fun AttendanceCard(record: AttendanceRecord) {
    val dateFormatter = remember { SimpleDateFormat("EEE, MMM d • HH:mm", Locale.getDefault()) }
    val firestore = FirebaseFirestore.getInstance()

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    LaunchedEffect(record.employeeId) {
        firestore.collection("users")
            .document(record.employeeId)
            .get()
            .addOnSuccessListener { doc ->
                username = doc.getString("name") ?: "Unknown"
                email = doc.getString("email") ?: ""
            }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Name: $username", style = MaterialTheme.typography.bodyMedium)
            Text("Email: $email", style = MaterialTheme.typography.bodyMedium)
            Text("Employee ID: ${record.employeeId}", style = MaterialTheme.typography.bodyMedium)
            Text("Note: ${record.note}", style = MaterialTheme.typography.bodyMedium)
            Text("Status: ${record.status}")
            Text("Time: ${dateFormatter.format(Date(record.timestamp))}")
        }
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

@Composable
fun FilterChips(filters: List<String>, selectedFilter: String, onFilterSelected: (String) -> Unit) {
    Row(modifier = Modifier.padding(4.dp)) {
        filters.forEach { label ->
            FilterChip(
                modifier = Modifier.padding(end = 4.dp),
                onClick = { onFilterSelected(label) },
                label = { Text(label) },
                selected = label == selectedFilter
            )
        }
    }
}

private fun runInitialGeofenceCheck(context: Context, viewModel: AttendanceViewModel) {
    val fusedClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
    val firestore = FirebaseFirestore.getInstance()

    try {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // 1️⃣ Load saved geofence config from Firestore
            firestore.collection("geofences")
                .document("default") // 👈 change if you use another docId
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val geo = com.phuonghai.jscattendanceapp.data.model.GeofenceModel(
                            lat = doc.getDouble("lat") ?: 0.0,
                            lng = doc.getDouble("lng") ?: 0.0,
                            radius = (doc.getDouble("radius") ?: 100.0).toFloat()
                        )

                        // 2️⃣ Get current location
                        fusedClient.getCurrentLocation(
                            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                            null
                        ).addOnSuccessListener { loc ->
                            loc?.let {
                                val inside = isInsideGeofence(it.latitude, it.longitude, geo)
                                if (inside) {
                                    val record = AttendanceRecord(
                                        employeeId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "unknown",
                                        timestamp = System.currentTimeMillis(),
                                        latitude = it.latitude,
                                        longitude = it.longitude,
                                        status = com.phuonghai.jscattendanceapp.data.model.Status.CHECK_IN,
                                        note = "Auto check-in at startup"
                                    )
                                    viewModel.addAttendance(record)
                                    Log.d("AttendanceScreen", "✅ Auto check-in at startup")
                                } else {
                                    // 🚨 Out of range
                                    android.widget.Toast.makeText(
                                        context,
                                        "You are not within the allowed area for check-in.",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                    Log.w("AttendanceScreen", "❌ User is outside geofence at startup")
                                }
                            }
                        }
                    } else {
                        Log.w("AttendanceScreen", "⚠️ No geofence config found in Firestore")
                    }
                }
        }
    } catch (e: Exception) {
        Log.e("AttendanceScreen", "❌ Failed to get current location", e)
    }
}

private fun isInsideGeofence(lat: Double, lng: Double, geo: com.phuonghai.jscattendanceapp.data.model.GeofenceModel): Boolean {
    val results = FloatArray(1)
    android.location.Location.distanceBetween(lat, lng, geo.lat, geo.lng, results)
    return results[0] <= geo.radius
}
