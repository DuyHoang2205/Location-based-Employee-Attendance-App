package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.AttendanceSummary
import com.phuonghai.jscattendanceapp.data.repository.HRReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class HRDashboardState(
    val isLoading: Boolean = false,
    val summary: AttendanceSummary? = null,
    val error: String? = null
)

@HiltViewModel
class HRDashboardViewModel @Inject constructor(
    private val repo: HRReportRepository
) : ViewModel() {

    var uiState = mutableStateOf(HRDashboardState())
        private set

    init {
        onDateSelected(System.currentTimeMillis())
    }

    fun onDateSelected(dateMillis: Long) {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true, error = null)
            try {
                val summary = repo.loadSummary(dateMillis)
                uiState.value = HRDashboardState(isLoading = false, summary = summary)
            } catch (e: Exception) {
                uiState.value = HRDashboardState(isLoading = false, error = e.message ?: "Unknown error")
            }
        }
    }

    suspend fun loadRecords(dateMillis: Long): List<AttendanceRecord> {
        return try {
            withContext(Dispatchers.IO) { repo.getRecordsForDateWithUserNames(dateMillis) }
        } catch (e: Exception) {
            emptyList()
        }
    }
}