package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.repository.HRReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repo: HRReportRepository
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
        uiState.value = DashboardUiState(isLoading = true)
        viewModelScope.launch {
            try {
                val summary = repo.loadSummary(dateMillis) // ✅ use HRReportRepository
                uiState.value = DashboardUiState(isLoading = false, summary = summary)
            } catch (t: Throwable) {
                uiState.value = DashboardUiState(
                    isLoading = false,
                    error = t.message ?: "Error loading summary"
                )
            }
        }
    }
}