package com.phuonghai.jscattendanceapp.data.repository

import com.phuonghai.jscattendanceapp.data.local.AttendanceDao
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.remote.FirebaseAttendanceService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AttendanceRepositoryImpl @Inject constructor(
    private val dao: AttendanceDao,
    private val remote: FirebaseAttendanceService
) : AttendanceRepository {

    override suspend fun insertRecord(record: AttendanceRecord) {
        // Insert locally as unsynced → get localId back
        val localId = dao.insertRecord(record.copy(isSynced = false)).toInt()

        // Try syncing to Firestore
        try {
            remote.saveAttendance(record)
            dao.updateRecordSynced(localId) // 🔥 just update, not insert again
        } catch (e: Exception) {
            // stays unsynced, will retry later
        }
    }

    override fun getAllRecords(): Flow<List<AttendanceRecord>> = dao.getAllRecords()

    override suspend fun clearAll() = dao.clearAll()

    suspend fun syncUnsyncedRecords() {
        val unsynced = dao.getUnsyncedRecords()
        unsynced.forEach { record ->
            try {
                remote.saveAttendance(record)
                dao.updateRecordSynced(record.localId) // 🔥 update instead of re-insert
            } catch (_: Exception) { }
        }
    }
}