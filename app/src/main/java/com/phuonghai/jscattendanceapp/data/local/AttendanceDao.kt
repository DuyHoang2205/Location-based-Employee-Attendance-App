package com.phuonghai.jscattendanceapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Insert
    suspend fun insertRecord(record: AttendanceEntity)

    @Query("SELECT * FROM attendance_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<AttendanceEntity>>

    @Query("DELETE FROM attendance_records")
    suspend fun clearAll()
    //TO DO: DECIDE functions
}