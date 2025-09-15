package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRDashboardScreen(
    vm: HRDashboardViewModel = hiltViewModel(),
    onViewReport: (Long) -> Unit = {},
    onManageGeofence: () -> Unit = {}
) {
    val state = vm.uiState.value
    val context = LocalContext.current
    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = state.summary?.dateMillis ?: System.currentTimeMillis()
        }

        DatePickerDialog(
            context,
            { _, year: Int, month: Int, dayOfMonth: Int ->
                val cal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                }
                vm.onDateSelected(cal.timeInMillis)
                showPicker = false
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),


        ) {
//        Text("HR Dashboard", style = MaterialTheme.typography.headlineSmall)

        // --- Attendance summary card ---
        AttendanceSummaryCardHR(
            state = state,
            vm = vm,
            onDateClick = { showPicker = true },

            onViewReport = { state.summary?.dateMillis?.let { onViewReport(it) } }
        )

        // --- Quick actions ---
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Attendance Reports",
                subtitle = "Open daily details",
                onClick = { state.summary?.dateMillis?.let { onViewReport(it) } },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                title = "Manage Geo-Fence",
                subtitle = "Configure office coordinates",
                onClick = onManageGeofence,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun AttendanceSummaryCardHR(
    state: HRDashboardState,
    vm: HRDashboardViewModel,
    onDateClick: () -> Unit,
    onViewReport: () -> Unit
) {
    val context = LocalContext.current
    val sdf = remember { SimpleDateFormat("MMM yyyy", Locale.getDefault()) }
    val dateText = state.summary?.let { sdf.format(Date(it.dateMillis)) } ?: ""

    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer )

    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Attendance Summary", style = MaterialTheme.typography.titleLarge)
                Text(dateText, modifier = Modifier.clickable { onDateClick() }.padding(4.dp))
            }

            Spacer(Modifier.height(12.dp))

            when {
                state.isLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error != null -> Text("Error: ${state.error}", color = MaterialTheme.colorScheme.error)
                state.summary != null -> {
                    Text("Present: ${state.summary.presentRate}%")
                    Text("Absent: ${state.summary.absentRate}%")
                    Text("Late: ${state.summary.lateRate}%")

                    Spacer(Modifier.height(16.dp))

                    // --- Buttons Group ---
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onViewReport,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("View Report")
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    vm.viewModelScope.launch {
                                        val records = vm.loadRecords(state.summary.dateMillis)
                                        if (records.isEmpty()) {
                                            Toast.makeText(context, "No attendance records found.", Toast.LENGTH_SHORT).show()
                                            return@launch
                                        }

                                        val cal = Calendar.getInstance().apply { timeInMillis = state.summary.dateMillis }
                                        val month = cal.get(Calendar.MONTH)
                                        val year = cal.get(Calendar.YEAR)

                                        val file = generateMonthlyAttendancePdf(context, records, month, year)
                                        if (file != null) {
                                            previewMonthlyAttendancePdf(context, file)
                                        } else {
                                            Toast.makeText(context, "PDF generation failed. Please try again.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Preview PDF")
                            }

                            Button(
                                onClick = {
                                    vm.viewModelScope.launch {
                                        val records = vm.loadRecords(state.summary.dateMillis)
                                        if (records.isEmpty()) {
                                            Toast.makeText(context, "No attendance records found.", Toast.LENGTH_SHORT).show()
                                            return@launch
                                        }

                                        val cal = Calendar.getInstance().apply { timeInMillis = state.summary.dateMillis }
                                        val month = cal.get(Calendar.MONTH)
                                        val year = cal.get(Calendar.YEAR)

                                        try {
                                            generateMonthlyAttendancePdf(context, records, month, year)
                                            Toast.makeText(context, "PDF generated successfully.", Toast.LENGTH_LONG).show()
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "PDF generation failed. Please try again.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Generate Monthly PDF")
                            }
                        }
                    }
                }
                else -> Text("No data available")
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.clickable { onClick() }) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}