package com.phuonghai.jscattendanceapp.ui.screen.attendence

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
class AttendanceViewModel @Inject constructor(
    private val repository: AttendanceRepositoryImpl
) : ViewModel() {
    val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    val records = repository.getRecordsForUser(currentUserUid)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

//    val records = repository.getAllRecords()
//        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val weekRange: Pair<Long, Long> = getStartAndEndOfWeek()

    val weekRecords = repository.getSortedRecords(currentUserUid, weekRange.first, weekRange.second)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addAttendance(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.insertRecord(record)
        }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearAll() }
    }

    fun syncNow(uid: String) {
        viewModelScope.launch {
            repository.syncTwoWay(uid)// pull remote
        }
    }

    fun getStartAndEndOfWeek(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()

        // Make sure Monday is treated as the first day of the week
        calendar.firstDayOfWeek = Calendar.MONDAY

        // Move calendar to the start of this week (Monday 00:00:00.000)
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfWeek = calendar.timeInMillis

        // Move to the start of next week, then subtract 1 millisecond
        calendar.add(Calendar.WEEK_OF_YEAR, 1)
        val endOfWeek = calendar.timeInMillis - 1

        return startOfWeek to endOfWeek
    }
}