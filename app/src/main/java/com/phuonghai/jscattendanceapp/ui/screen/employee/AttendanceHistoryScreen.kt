package com.phuonghai.jscattendanceapp.ui.screen.employee

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.layout.*

enum class RecordFilter { ALL, WEEK, MONTH, CLEAR }

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AttendanceHistoryScreen(
    viewModel: AttendanceHistoryViewModel = hiltViewModel()
) {
    val records by viewModel.records.collectAsState()
    val weekRecords by viewModel.weekRecords.collectAsState()
    val monthRecords by viewModel.monthRecords.collectAsState()

    var selectedFilter by remember { mutableStateOf(RecordFilter.ALL) }

    val shownRecords = when (selectedFilter) {
        RecordFilter.ALL -> records
        RecordFilter.WEEK -> weekRecords
        RecordFilter.MONTH -> monthRecords
        RecordFilter.CLEAR -> emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Filter buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SortButton("Show All") { selectedFilter = RecordFilter.ALL }
            SortButton("This Week") { selectedFilter = RecordFilter.WEEK }
            SortButton("This Month") { selectedFilter = RecordFilter.MONTH }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(shownRecords, key = { it.localId }) { record ->
                SortedAttendanceCard(record)
            }
        }
    }
}

@Composable
fun SortedAttendanceCard(record: AttendanceRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Date: ${formatDate(record.timestamp)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Status: ${record.status}",
                style = MaterialTheme.typography.bodyMedium
            )
            record.note?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Note: $it", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun RowScope.SortButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Text(text)
    }
}
