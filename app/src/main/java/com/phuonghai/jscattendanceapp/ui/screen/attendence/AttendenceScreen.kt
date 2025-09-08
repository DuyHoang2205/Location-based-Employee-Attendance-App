package com.phuonghai.jscattendanceapp.ui.screen.attendence

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.utils.GeofenceBroadcastReceiver
import com.phuonghai.jscattendanceapp.utils.GeofenceService
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val records by viewModel.records.collectAsState()
    var searchText by remember { mutableStateOf("")}
    val filters = listOf("All", "Synced", "Pending", "Flagged", "This week", "Test")
    var selectedFilter by remember { mutableStateOf("All") }
    val context = LocalContext.current

    // Permission states
    var hasCoarse by remember { mutableStateOf(false) }
    var hasFine by remember { mutableStateOf(false) }
    var hasBackground by remember { mutableStateOf(false) }

    // Track whether service is running
    var isServiceRunning by remember { mutableStateOf(false) }

    // --- Permission Launchers ---
    val backgroundLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasBackground = granted
        if (!granted) {
            Log.e("AttendanceScreen", "Background location denied")
        } else {
            startGeofenceService(context) { isServiceRunning = true }
        }
    }

    val fineLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasFine = granted
        if (!granted) {
            Log.e("AttendanceScreen", "Fine location denied")
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasBackground) {
            backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        } else {
            startGeofenceService(context) { isServiceRunning = true }
        }
    }

    val coarseLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCoarse = granted
        if (!granted) {
            Log.e("AttendanceScreen", "Coarse location denied")
        } else if (!hasFine) {
            fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            startGeofenceService(context) { isServiceRunning = true }
        }
    }
    val foregroundServiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Log.e("AttendanceScreen", "Foreground service permission denied")
        } else {
            startGeofenceService(context) { isServiceRunning = true }
        }
    }


    // --- UI ---
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Attendance History", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = searchText,
            onValueChange = {searchText = it},
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        )

        Spacer(modifier = Modifier.height(5.dp))
        FilterChips(
            filters = filters,
            selectedFilter = selectedFilter,
            onFilterSelected = {
                filter -> selectedFilter = filter
            })

        when (selectedFilter) {
            "All" -> {
                Text("Showing all records")
            }

            "Synced" -> {
                Text("Showing synced records")
            }

            "Pending" -> {
                Text("Showing pending records")
            }

            else -> {
                Text("Other filter selected")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val testIntent = Intent(context, GeofenceBroadcastReceiver::class.java).apply {
                        action = "com.phuonghai.jscattendanceapp.TEST"
                        putExtra("test", true)
                    }
                    context.sendBroadcast(testIntent)
                },
                modifier = Modifier.weight(1f)   // ⬅️ FIXED
            ) {
                Text("Test Broadcast")
            }

            Button(
                onClick = {
                    if (!isServiceRunning) {
                        // permission checks…
                        startGeofenceService(context) { isServiceRunning = true }
                    } else {
                        stopGeofenceService(context) { isServiceRunning = false }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isServiceRunning) "Stop Geofence" else "Start Geofence")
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

//Mock up data for testing purposes
@Composable
fun AttendanceCard(record: AttendanceRecord) {
    // Formatters (remember to cache with remember to avoid recreation)
    val dateFormatter = remember {
        SimpleDateFormat("EEE, MMM d • HH:mm", Locale.getDefault())
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Status: ${record.status}")
            val formatter = java.text.DateFormat.getTimeInstance()
            Text("Time: ${formatter.format(record.timestamp)}")
            Text("Lat: %.5f, Lng: %.5f".format(record.latitude, record.longitude))
            Text("Accuracy: ±${record.accuracyM} m")
        }
    }
}

// --- Helper functions to start/stop service ---
private fun startGeofenceService(context: Context, onStarted: () -> Unit) {
    val serviceIntent = Intent(context, GeofenceService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(serviceIntent)
    } else {
        context.startService(serviceIntent)
    }
    onStarted()
}

private fun stopGeofenceService(context: Context, onStopped: () -> Unit) {
    val serviceIntent = Intent(context, GeofenceService::class.java)
    context.stopService(serviceIntent)
    onStopped()
}
@Composable
fun FilterChips(
    filters: List<String>,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
)
{
    FlowRow(modifier = Modifier.padding(4.dp)) {
        filters.forEach { label ->
            ChipItem(
                text = label,
                selected = (label == selectedFilter),
                onClick = { onFilterSelected(label) })
        }
    }
}

@Composable
fun ChipItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit = {}
) {
    FilterChip(
        modifier = Modifier.padding(end = 4.dp),
        onClick = onClick,
        label = {
            Text(text)
        },
        selected = selected
    )
}