package com.phuonghai.jscattendanceapp.ui.screen.report

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceReportScreen(
    vm: AttendanceReportViewModel = hiltViewModel()
) {
    val state by vm.uiState
    var showPicker by remember { mutableStateOf(false) }
    val sdf = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    // Date picker
    if (showPicker) {
        val calendar = Calendar.getInstance().apply { timeInMillis = vm.selectedDateMillis.value }
        DatePickerDialog(
            LocalContext.current,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance().apply { set(year, month, dayOfMonth, 0, 0, 0) }
                vm.onPickDate(cal.timeInMillis)
                showPicker = false
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("HR Attendance Report", style = MaterialTheme.typography.headlineSmall)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showPicker = true },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(sdf.format(Date(vm.selectedDateMillis.value)))
            TextButton(onClick = { showPicker = true }) { Text("Change Date") }
        }

        if (state.loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.records, key = { it.docId ?: it.localId.toString() }) { record ->
                EmployeeAttendanceRow(record)
            }

            item {
                AttendanceSummaryBlock(state.records)
            }
        }
    }
}

@Composable
fun EmployeeAttendanceRow(record: AttendanceRecord) {
    var name by remember { mutableStateOf(record.name ?: "Loading...") }

    // Fetch employee name from Firestore if null
    LaunchedEffect(record.employeeId) {
        if (record.name.isNullOrEmpty()) {
            try {
                val userDoc = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(record.employeeId)
                    .get()
                    .await()
                name = userDoc.getString("name") ?: "Unknown"
            } catch (_: Exception) {
                name = "Unknown"
            }
        }
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                modifier = Modifier.size(36.dp).clip(CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Name: $name", style = MaterialTheme.typography.titleSmall)
                Text("Status: ${record.status.name}", style = MaterialTheme.typography.bodySmall)
                Text(
                    "Time: ${SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(Date(record.timestamp))}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("Synced: ${record.isSynced}", style = MaterialTheme.typography.bodySmall)
                record.note?.let { Text("Note: $it", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

@Composable
fun AttendanceSummaryBlock(records: List<AttendanceRecord>) {
    val total = records.size.takeIf { it > 0 } ?: 1
    val present = (records.count { it.status.name == "CHECK_IN" } * 100) / total
    val absent = (records.count { it.status.name == "CHECK_OUT" } * 100) / total
    val late = (records.count { it.note?.contains("late", true) == true } * 100) / total

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("Summary", style = MaterialTheme.typography.titleMedium)
            Text("Total: $total")
            Text("Present: $present%")
            Text("Absent: $absent%")
            Text("Late: $late%")
        }
    }
}