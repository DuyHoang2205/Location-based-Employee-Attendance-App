package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class DashboardUiState(
    val loading: Boolean = true,
    val summary: AttendanceSummary? = null,
    val error: String? = null
)

class DashboardViewModel(
    private val repo: AttendanceRepository = FakeAttendanceRepository()
) : ViewModel() {

    var uiState = mutableStateOf(DashboardUiState())
        private set

    private var selectedDateMillis: Long = System.currentTimeMillis()

    init { load(selectedDateMillis) }

    fun onDateSelected(millis: Long) {
        selectedDateMillis = millis
        load(selectedDateMillis)
    }

    private fun load(dateMillis: Long) {
        uiState.value = DashboardUiState(loading = true)
        viewModelScope.launch {
            try {
                val s = repo.fetchSummary(dateMillis)
                uiState.value = DashboardUiState(loading = false, summary = s)
            } catch (t: Throwable) {
                uiState.value = DashboardUiState(loading = false, error = t.message ?: "Error")
            }
        }
    }
}
