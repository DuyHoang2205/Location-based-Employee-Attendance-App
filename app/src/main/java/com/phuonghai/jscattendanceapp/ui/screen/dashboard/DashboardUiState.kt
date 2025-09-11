package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import com.phuonghai.jscattendanceapp.data.model.AttendanceSummary

data class DashboardUiState(
    val isLoading: Boolean = false,
    val summary: AttendanceSummary? = null,
    val error: String? = null
)