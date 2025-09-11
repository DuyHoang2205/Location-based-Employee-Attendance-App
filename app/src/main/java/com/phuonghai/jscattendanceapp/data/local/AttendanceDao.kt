package com.phuonghai.jscattendanceapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Insert
    suspend fun insertRecord(record: AttendanceRecord): Long  // return rowId

    @Query("SELECT * FROM attendance_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<AttendanceRecord>>

    @Query("DELETE FROM attendance_records")
    suspend fun clearAll()

    @Query("SELECT * FROM attendance_records WHERE isSynced = 0")
    suspend fun getUnsyncedRecords(): List<AttendanceRecord>

    @Query("UPDATE attendance_records SET isSynced = 1 WHERE localId = :id")
    suspend fun updateRecordSynced(id: Int)  // 🔥 new function
}