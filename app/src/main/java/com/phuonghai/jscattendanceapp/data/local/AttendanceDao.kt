package com.phuonghai.jscattendanceapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: AttendanceRecord): Long

    @Query("SELECT * FROM attendance_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE employeeId = :uid ORDER BY timestamp DESC")
    fun getRecordsForUser(uid: String): Flow<List<AttendanceRecord>>

    @Query("DELETE FROM attendance_records")
    suspend fun clearAll()

    @Query("SELECT * FROM attendance_records WHERE isSynced = 0")
    suspend fun getUnsyncedRecords(): List<AttendanceRecord>

    @Query("UPDATE attendance_records SET isSynced = 1 WHERE docId = :id")
    suspend fun updateRecordSynced(id: Int)

    @Query("UPDATE attendance_records SET isSynced = 1 WHERE docId = :docId")
    suspend fun updateRecordSyncedByDocId(docId: String)
    @Query("SELECT * FROM attendance_records WHERE employeeId = :employeeId AND timestamp >= :startOfDay AND timestamp <= :endOfDay ORDER BY timestamp DESC")
    fun getRecordsForEmployeeBetween(employeeId: String, startOfDay: Long, endOfDay: Long):
            Flow<List<AttendanceRecord>>

//    @Query("SELECT * FROM attendance_records WHERE timestamp BETWEEN :startMillis AND :endMillis ORDER BY timestamp ASC")
//    suspend fun getRecordsBetween(startMillis: Long, endMillis: Long): List<AttendanceRecord>

    @Query("SELECT * FROM attendance_records WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp ASC")
    suspend fun getRecordsBetween(start: Long, end: Long): List<AttendanceRecord>

}