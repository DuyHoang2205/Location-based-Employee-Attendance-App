package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.data.model.AttendanceSummary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onViewReport: () -> Unit,
    onGenerateReport: () -> Unit
) {
    val state by viewModel.uiState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Employee Dashboard", style = MaterialTheme.typography.headlineSmall)

        // Date Picker
        DatePickerRow(
            selectedDate = state.summary?.dateMillis ?: System.currentTimeMillis(),
            onDateSelected = { millis -> viewModel.onDateSelected(millis) }
        )

        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.error != null -> {
                Text(
                    text = state.error ?: "Unknown error",
                    color = MaterialTheme.colorScheme.error
                )
            }
            state.summary != null -> {
                AttendanceSummaryCard(
                    summary = state.summary!!,
                    onViewReport = onViewReport,
                    onGenerateReport = onGenerateReport
                )
            }
        }
    }
}

@Composable
fun DatePickerRow(
    selectedDate: Long,
    onDateSelected: (Long) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }
    val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    OutlinedButton(onClick = {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                }
                onDateSelected(cal.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }) {
        Text(text = dateFormatter.format(Date(selectedDate)))
    }
}

@Composable
fun AttendanceSummaryCard(
    summary: AttendanceSummary,
    onViewReport: () -> Unit,
    onGenerateReport: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Attendance Summary", style = MaterialTheme.typography.titleMedium)
            Text("Present: ${summary.presentRate}%")
            Text("Absent: ${summary.absentRate}%")
            Text("Late: ${summary.lateRate}%")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(onClick = onViewReport) {
                    Text("View Report")
                }
                Button(onClick = onGenerateReport) {
                    Text("Generate Report")
                }
            }
        }
    }
}