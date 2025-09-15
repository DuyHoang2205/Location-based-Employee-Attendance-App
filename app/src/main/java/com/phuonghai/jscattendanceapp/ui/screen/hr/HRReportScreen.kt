package com.phuonghai.jscattendanceapp.ui.screen.hr


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.remote.HRReportService
import com.phuonghai.jscattendanceapp.ui.screen.dashboard.HRDashboardViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HRReportScreen(
    vm: HRDashboardViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    var records by remember { mutableStateOf<List<AttendanceRecord>>(emptyList()) }
    val state by vm.uiState

    Column(Modifier.fillMaxSize().padding(16.dp))
    {
        Text("Full Attendance Report", style = MaterialTheme.typography.headlineSmall)

        Button(onClick = {
            scope.launch {
                state.summary?.dateMillis?.let {
                    records = vm.loadRecords(it)
                }
            }
        }) { Text("Load Records") }

        Spacer(Modifier.height(8.dp))

        LazyColumn {
            items(records) { rec ->
                HRRecordCard(rec)
            }
        }
    }
}

@Composable
fun HRRecordCard(record: AttendanceRecord) {
    val formatter = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())

    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Employee: ${record.employeeId}", style = MaterialTheme.typography.bodyMedium)
            Text("Status: ${record.status}")
            Text("Time: ${formatter.format(Date(record.timestamp))}")
            if (record.note != null) Text("Note: ${record.note}")
        }
    }
}