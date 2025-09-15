package com.phuonghai.jscattendanceapp.ui.screen.employee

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
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.utils.GeofenceBroadcastReceiver
import com.phuonghai.jscattendanceapp.utils.GeofenceService
import java.text.SimpleDateFormat
import java.util.*

enum class RecordFilter { ALL, WEEK, MONTH, CLEAR }
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AttendanceHistoryScreen(
    viewModel: AttendanceHistoryViewModel = hiltViewModel()
) {
    val records by viewModel.records.collectAsState()
    val weekRecords by viewModel.weekRecords.collectAsState()
    val monthRecords by viewModel.monthRecords.collectAsState()

    // keep track of current filter
    var selectedFilter by remember { mutableStateOf(RecordFilter.ALL) }

    // choose which records to show
    val shownRecords = when (selectedFilter) {
        RecordFilter.ALL -> records
        RecordFilter.WEEK -> weekRecords
        RecordFilter.MONTH -> monthRecords
        RecordFilter.CLEAR -> emptyList()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("Sort Options ", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SortButton ("Show All") { selectedFilter = RecordFilter.ALL }
            SortButton("Sort by This Week") { selectedFilter = RecordFilter.WEEK }
            SortButton("Sort by This Month") { selectedFilter = RecordFilter.MONTH }
            SortButton("CLEAR") { selectedFilter = RecordFilter.CLEAR }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Attendance History", style = MaterialTheme.typography.titleMedium)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(shownRecords, key = { it.localId }) { record ->
                SortedAttendanceCard(record)
            }
        }
    }
}
@Composable
fun SortedAttendanceCard(record: AttendanceRecord) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Date: ${formatDate(record.timestamp)}",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Status: ${record.status}", // e.g., Present, Absent, Late
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
@Composable
fun SortButton(
    text: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Text(text)
    }
}