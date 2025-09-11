package com.phuonghai.jscattendanceapp.data.repository

import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.AttendanceSummary
import com.phuonghai.jscattendanceapp.data.remote.HRReportService
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class HRReportRepository @Inject constructor(
    private val service: HRReportService
) {
    // Load summary (existing)
    suspend fun loadSummary(dateMillis: Long): AttendanceSummary {
        val records = service.getAttendanceForDate(dateMillis)

        if (records.isEmpty()) return AttendanceSummary(dateMillis, 0, 100, 0)

        val total = records.size
        val presentRate = (records.count { it.status.name == "CHECK_IN" } * 100) / total
        val absentRate = 100 - presentRate
        val lateRate = (records.count { it.note?.contains("late", true) == true } * 100) / total

        return AttendanceSummary(dateMillis, presentRate, absentRate, lateRate)
    }

    // ✅ Fetch records and attach employee names
    suspend fun getRecordsForDateWithUserNames(dateMillis: Long): List<AttendanceRecord> {
        val records = service.getAttendanceForDate(dateMillis)

        return records.map { record ->
            // Fetch the user document using the service's Firestore instance
            val userDoc = service.firestore.collection("users")
                .document(record.employeeId)
                .get()
                .await()

            val name = userDoc.getString("name") ?: "Unknown"
            record.copy(name = name) // make sure AttendanceRecord has 'name: String?'
        }
    }
}