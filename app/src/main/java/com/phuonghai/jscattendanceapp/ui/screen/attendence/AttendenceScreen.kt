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
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val records by viewModel.records.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Attendance History", style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    // Insert dummy record
                    viewModel.addAttendance(
                        AttendanceRecord(
                            employeeId = "EMP001",
                            timestamp = System.currentTimeMillis(),
                            latitude = 10.7626,
                            longitude = 106.6601,
                            accuracyM = 5f,
                            status = "Synced",
                            note = "Test check-in"
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Add Dummy")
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
            Text(text = "Employee: ${record.employeeId}", style = MaterialTheme.typography.bodyLarge)
            Text(text = "Status: ${record.status}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Note: ${record.note ?: "—"}", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Time: ${dateFormatter.format(Date(record.timestamp))}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
