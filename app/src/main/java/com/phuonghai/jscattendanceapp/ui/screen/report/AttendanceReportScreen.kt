package com.phuonghai.jscattendanceapp.ui.screen.report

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceReportScreen(
    vm: AttendanceReportViewModel = viewModel()
) {
    val state by vm.uiState
    var showPicker by remember { mutableStateOf(false) }
    val sdf = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = vm.selectedDateMillis.value
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { vm.onPickDate(it) }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }

    // Always have content to show: if there's no real report, use a static demo report.
    val reportToShow = state.report ?: remember(vm.selectedDateMillis.value) {
        demoReportFor(vm.selectedDateMillis.value)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Attendance Reports", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.padding(16.dp)) {

                Text("Date", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPicker = true }
                        .padding(top = 6.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        sdf.format(Date(vm.selectedDateMillis.value)),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    AssistChip(onClick = { showPicker = true }, label = { Text("Change") })
                }

                if (state.loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = true),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(reportToShow.employees, key = { it.id }) { emp ->
                        EmployeeRow(emp)
                    }
                    item {
                        SummaryBlock(
                            summary = reportToShow.summary,
                            onGenerate = { /* TODO hook export later */ }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmployeeRow(emp: EmployeeAttendance) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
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
                Text(
                    text = "Name: ${emp.name}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Present: ${emp.presentPercent}% | Absent: ${emp.absentPercent}% | Late: ${emp.latePercent}% | Overtime: ${emp.overtimeHours} hours",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SummaryBlock(
    summary: ReportSummary,
    onGenerate: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("Summary:", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Text("Total employees: ${summary.totalEmployees}", style = MaterialTheme.typography.bodySmall)
            Text("Present: ${summary.presentAvg}%", style = MaterialTheme.typography.bodySmall)
            Text("Absent: ${summary.absentAvg}%", style = MaterialTheme.typography.bodySmall)
            Text("Late: ${summary.lateAvg}%", style = MaterialTheme.typography.bodySmall)
            Text("Overtime: ${summary.overtimeTotalHours} hours", style = MaterialTheme.typography.bodySmall)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onGenerate) { Text("Generate Report") }
            }
        }
    }
}


private fun demoReportFor(dateMillis: Long): AttendanceDailyReport {

    val entries = listOf(
        EmployeeAttendance(1, "Yuumi", 91, 1, 1, 2),
        EmployeeAttendance(2, "Yuumi", 91, 1, 1, 2),
        EmployeeAttendance(3, "Yuumi", 91, 1, 1, 2),
        EmployeeAttendance(4, "Yuumi", 91, 1, 1, 2),
        EmployeeAttendance(5, "Yuumi", 91, 1, 1, 2),
        EmployeeAttendance(6, "Yuumi", 91, 1, 1, 2)
    )
    val summary = ReportSummary(
        totalEmployees = entries.size,
        presentAvg = 91,
        absentAvg = 1,
        lateAvg = 1,
        overtimeTotalHours = entries.sumOf { it.overtimeHours }
    )
    return AttendanceDailyReport(
        dateMillis = dateMillis,
        employees = entries,
        summary = summary
    )
}
