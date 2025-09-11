package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.ui.screen.attendence.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AttendanceHistoryScreen(
    vm: AttendanceViewModel = hiltViewModel()
) {
    val records by vm.records.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Attendance History", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        LazyColumn {
            items(records) { record ->
                AttendanceCard(record)
            }
        }
    }
}

@Composable
fun AttendanceCard(record: AttendanceRecord) {
    val formatter = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("Employee ID: ${record.employeeId}", style = MaterialTheme.typography.bodyMedium)
            Text("Status: ${record.status}")
            Text("Time: ${formatter.format(Date(record.timestamp))}")
            if (record.note != null) Text("Note: ${record.note}")
            Text("Synced: ${record.isSynced}")
        }
    }
}