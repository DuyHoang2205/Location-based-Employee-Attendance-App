package com.phuonghai.jscattendanceapp.data.repository

import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow

interface AttendanceRepository {
    suspend fun insertRecord(record: AttendanceRecord)
    fun getAllRecords(): Flow<List<AttendanceRecord>>
    suspend fun clearAll()
}
