package com.phuonghai.jscattendanceapp.ui.screen.report

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.repository.HRReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AttendanceReportState(
    val loading: Boolean = false,
    val records: List<AttendanceRecord> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class AttendanceReportViewModel @Inject constructor(
    private val repo: HRReportRepository
) : ViewModel() {

    var uiState = mutableStateOf(AttendanceReportState())
        private set

    var selectedDateMillis = mutableStateOf(System.currentTimeMillis())
        private set

    init {
        loadRecords(selectedDateMillis.value)
    }

    fun onPickDate(dateMillis: Long) {
        selectedDateMillis.value = dateMillis
        loadRecords(dateMillis)
    }

    private fun loadRecords(dateMillis: Long) {
        uiState.value = uiState.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val records = repo.getRecordsForDateWithUserNames(dateMillis)
                uiState.value = uiState.value.copy(
                    loading = false,
                    records = records
                )
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    loading = false,
                    error = e.message ?: "Error loading records"
                )
            }
        }
    }
}