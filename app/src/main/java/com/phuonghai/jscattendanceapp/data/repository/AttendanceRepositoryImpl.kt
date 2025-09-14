package com.phuonghai.jscattendanceapp.data.repository

import android.util.Log
import com.phuonghai.jscattendanceapp.data.local.AttendanceDao
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.remote.FirebaseAttendanceService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AttendanceRepositoryImpl @Inject constructor(
    private val dao: AttendanceDao,
    private val remote: FirebaseAttendanceService
) : AttendanceRepository {

    // Insert a new record and try syncing immediately
    override suspend fun insertRecord(record: AttendanceRecord) {
        if (record.docId.isNullOrEmpty()) {
            record.docId = "${record.employeeId}_${record.timestamp}"
        }

        val localId = dao.insertRecord(record.copy(isSynced = false)).toInt()

        try {
            remote.saveAttendance(record)
            // Update by docId to ensure correct match
            dao.updateRecordSyncedByDocId(record.docId!!)
            Log.d("AttendanceRepo", "Record synced: ${record.docId}")
        } catch (e: Exception) {
            Log.e("AttendanceRepo", "Failed to sync record ${record.localId}", e)
        }
    }

    // Get all records from local Room DB
    override fun getAllRecords(): Flow<List<AttendanceRecord>> = dao.getAllRecords()
    fun getRecordsForUser(uid: String): Flow<List<AttendanceRecord>> = dao.getRecordsForUser(uid)

    override suspend fun clearAll() = dao.clearAll()

    // Push all unsynced records to Firebase
    suspend fun syncUnsyncedRecords() {
        val unsynced = dao.getUnsyncedRecords()
        unsynced.forEach { record ->
            try {
                remote.saveAttendance(record)
                dao.updateRecordSynced(record.localId)
                Log.d("AttendanceRepo", "Unsynced record pushed: ${record.docId}")
            } catch (e: Exception) {
                Log.e("AttendanceRepo", "Failed to push unsynced record ${record.localId}", e)
            }
        }
    }

    // Pull user-specific records from Firebase and save to Room
    suspend fun syncFromFirebase(uid: String) {
        try {
            val remoteRecords = remote.getAttendanceByUser(uid)
            remoteRecords.forEach {
                dao.insertRecord(it.copy(isSynced = true)) // mark as synced in local DB
            }
            Log.d("AttendanceRepo", "Pulled ${remoteRecords.size} records from Firebase for $uid")
        } catch (e: Exception) {
            Log.e("AttendanceRepo", "Failed to pull records from Firebase for $uid", e)
        }
    }

    // Combined two-way sync: push local unsynced → Firebase, then pull latest from Firebase
    suspend fun syncTwoWay(uid: String) {
        syncUnsyncedRecords() // push local → Firebase
        syncFromFirebase(uid)  // pull Firebase → Room
    }

    fun getSortedRecords(uid: String, startOfDay: Long, endOfDay: Long
    ): Flow<List<AttendanceRecord>>
    {
        return dao.getRecordsForEmployeeBetween(uid, startOfDay, endOfDay)
    }
}