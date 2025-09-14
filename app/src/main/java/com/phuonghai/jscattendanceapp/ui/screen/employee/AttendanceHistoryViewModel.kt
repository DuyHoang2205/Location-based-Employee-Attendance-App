package com.phuonghai.jscattendanceapp.ui.screen.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.repository.AttendanceRepository
import com.phuonghai.jscattendanceapp.data.repository.AttendanceRepositoryImpl
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class AttendanceHistoryViewModel @Inject constructor(
    private val repository: AttendanceRepositoryImpl
) : ViewModel() {

    private val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // --- All records ---
    val records = repository.getRecordsForUser(currentUserUid)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // --- This week ---
    private val weekRange: Pair<Long, Long> = getStartAndEndOfWeek()
    val weekRecords = repository.getSortedRecords(currentUserUid, weekRange.first, weekRange.second)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // --- This month ---
    private val monthRange: Pair<Long, Long> = getStartAndEndOfMonth()
    val monthRecords = repository.getSortedRecords(currentUserUid, monthRange.first, monthRange.second)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // --- Actions ---
    fun addAttendance(record: AttendanceRecord) {
        viewModelScope.launch { repository.insertRecord(record) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearAll() }
    }

    fun syncNow(uid: String) {
        viewModelScope.launch { repository.syncTwoWay(uid) }
    }

    // --- Helpers ---
    private fun getStartAndEndOfWeek(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY

        // Start of week
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfWeek = calendar.timeInMillis

        // End of week
        calendar.add(Calendar.WEEK_OF_YEAR, 1)
        val endOfWeek = calendar.timeInMillis - 1

        return startOfWeek to endOfWeek
    }

    private fun getStartAndEndOfMonth(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()

        // Start of month
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis

        // End of month
        calendar.add(Calendar.MONTH, 1)
        val endOfMonth = calendar.timeInMillis - 1

        return startOfMonth to endOfMonth
    }
}