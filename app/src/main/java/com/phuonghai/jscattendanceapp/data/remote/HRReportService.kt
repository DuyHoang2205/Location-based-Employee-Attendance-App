package com.phuonghai.jscattendanceapp.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import kotlinx.coroutines.tasks.await
import java.util.*
import javax.inject.Inject

class HRReportService @Inject constructor(
    val firestore: FirebaseFirestore
) {
    suspend fun getAttendanceForDate(dateMillis: Long): List<AttendanceRecord> {
        // Normalize to midnight
        val cal = Calendar.getInstance().apply {
            timeInMillis = dateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = cal.timeInMillis
        val endOfDay = startOfDay + 86_400_000 // next day

        return firestore.collection("attendance")
            .whereGreaterThanOrEqualTo("timestamp", startOfDay)
            .whereLessThan("timestamp", endOfDay)
            .get()
            .await()
            .toObjects(AttendanceRecord::class.java)
    }
}