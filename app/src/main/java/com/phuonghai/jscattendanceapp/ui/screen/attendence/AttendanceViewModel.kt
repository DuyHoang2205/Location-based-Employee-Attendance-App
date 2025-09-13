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
}