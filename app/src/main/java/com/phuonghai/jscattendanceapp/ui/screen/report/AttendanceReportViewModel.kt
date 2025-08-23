package com.phuonghai.jscattendanceapp.ui.screen.report

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

data class ReportUiState(
    val loading: Boolean = false,
    val report: AttendanceDailyReport? = null,
    val error: String? = null
)

class AttendanceReportViewModel : ViewModel() {

    var selectedDateMillis = mutableStateOf(System.currentTimeMillis())
        private set

    var uiState = mutableStateOf(ReportUiState())
        private set

    fun onPickDate(millis: Long) {
        selectedDateMillis.value = millis
    }

    fun setLoading() {
        uiState.value = uiState.value.copy(loading = true, error = null)
    }

    fun setReport(report: AttendanceDailyReport?) {
        uiState.value = uiState.value.copy(loading = false, report = report, error = null)
    }

    fun setError(message: String) {
        uiState.value = uiState.value.copy(loading = false, error = message)
    }
}
