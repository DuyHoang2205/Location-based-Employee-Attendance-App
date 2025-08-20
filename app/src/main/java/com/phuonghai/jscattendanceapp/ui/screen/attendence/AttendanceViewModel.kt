package com.phuonghai.jscattendanceapp.ui.screen.attendence

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.repository.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val repository: AttendanceRepository
) : ViewModel() {

    // StateFlow exposing list of AttendanceRecords to UI
    val records = repository.getAllRecords()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Insert a new record
    fun addAttendance(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.insertRecord(record)
        }
    }

    // Clear all records
    fun clearAll() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}
