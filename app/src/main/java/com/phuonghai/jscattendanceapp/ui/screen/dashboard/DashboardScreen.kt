package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onViewReport: () -> Unit,
    onGenerateReport: () -> Unit,
    vm: DashboardViewModel = viewModel()
) {
    val state by vm.uiState
    var showPicker by remember { mutableStateOf(false) }

    // Date picker dialog
    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.summary?.dateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val picked = pickerState.selectedDateMillis
                    if (picked != null) vm.onDateSelected(picked)
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        AttendanceSummaryCard(
            loading = state.loading,
            summary = state.summary,
            onDateClick = { showPicker = true },
            onView = onViewReport,
            onGenerate = onGenerateReport
        )
    }
}

@Composable
private fun AttendanceSummaryCard(
    loading: Boolean,
    summary: AttendanceSummary?,
    onDateClick: () -> Unit,
    onView: () -> Unit,
    onGenerate: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dateText = summary?.let { sdf.format(Date(it.dateMillis)) } ?: ""

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Attendance Reports", style = MaterialTheme.typography.titleLarge)

                // Clickable date
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .clickable(onClick = onDateClick)
                        .padding(4.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            when {
                loading -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text("Loading…", style = MaterialTheme.typography.bodyMedium)
                }
                summary != null -> {
                    Text("Present rate: ${summary.presentRate}%", style = MaterialTheme.typography.bodyMedium)
                    Text("Absent: ${summary.absentRate}%", style = MaterialTheme.typography.bodyMedium)
                    Text("Late: ${summary.lateRate}%", style = MaterialTheme.typography.bodyMedium)

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)
                    ) {
                        TextButton(onClick = onView) { Text("View") }
                        TextButton(onClick = onGenerate) { Text("Generate Report") }
                    }
                }
                else -> {
                    Text("No data", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
