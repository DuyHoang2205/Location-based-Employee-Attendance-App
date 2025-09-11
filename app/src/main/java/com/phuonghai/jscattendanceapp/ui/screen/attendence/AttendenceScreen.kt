package com.phuonghai.jscattendanceapp.ui.screen.attendence

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.Status
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.utils.GeofenceBroadcastReceiver
import com.phuonghai.jscattendanceapp.utils.GeofenceService
import java.text.SimpleDateFormat
import java.util.*

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val records by viewModel.records.collectAsState()
    var searchText by remember { mutableStateOf("") }
    val filters = listOf("All", "Synced", "Pending", "Flagged", "This week", "Test")
    var selectedFilter by remember { mutableStateOf("All") }
    val context = LocalContext.current

    var isServiceRunning by remember { mutableStateOf(false) }

    // --- Permissions ---
    val foregroundServiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startGeofenceService(context) { isServiceRunning = true }
    }

    val backgroundLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                foregroundServiceLauncher.launch(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
            } else startGeofenceService(context) { isServiceRunning = true }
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
            } else startGeofenceService(context) { isServiceRunning = true }
        }
    }

    val coarseLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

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
        Text("Attendance", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        )

        Spacer(modifier = Modifier.height(5.dp))
        FilterChips(
            filters = filters,
            selectedFilter = selectedFilter,
            onFilterSelected = { filter -> selectedFilter = filter }
        )

        when (selectedFilter) {
            "All" -> Text("Showing all records")
            "Synced" -> Text("Showing synced records")
            "Pending" -> Text("Showing pending records")
            else -> Text("Other filter selected")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Test / Start / Stop / Clear ---
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val testIntent = Intent(context, GeofenceBroadcastReceiver::class.java).apply {
                    action = "com.phuonghai.jscattendanceapp.TEST"
                    putExtra("test", true)
                }
                context.sendBroadcast(testIntent)
            }, modifier = Modifier.weight(1f)) { Text("Test Broadcast") }

            Button(onClick = {
                if (!isServiceRunning) coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                else stopGeofenceService(context) { isServiceRunning = false }
            }, modifier = Modifier.weight(1f)) {
                Text(if (isServiceRunning) "Stop Geofence" else "Start Geofence")
            }

            OutlinedButton(
                onClick = { viewModel.clearAll() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Clear All") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Manual Check-In / Check-Out ---
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val record = AttendanceRecord(
                    employeeId = FirebaseAuth.getInstance().currentUser?.uid ?: "unknown",
                    status = Status.CHECK_IN
                )
                viewModel.addAttendance(record)
            }, modifier = Modifier.weight(1f)) { Text("Check In") }

            Button(onClick = {
                val record = AttendanceRecord(
                    employeeId = FirebaseAuth.getInstance().currentUser?.uid ?: "unknown",
                    status = Status.CHECK_OUT
                )
                viewModel.addAttendance(record)
            }, modifier = Modifier.weight(1f)) { Text("Check Out") }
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

@Composable
fun AttendanceCard(record: AttendanceRecord) {
    val dateFormatter = remember { SimpleDateFormat("EEE, MMM d • HH:mm", Locale.getDefault()) }
    val auth = FirebaseAuth.getInstance()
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