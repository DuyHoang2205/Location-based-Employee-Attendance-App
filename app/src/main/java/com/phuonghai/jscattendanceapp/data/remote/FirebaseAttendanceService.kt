package com.phuonghai.jscattendanceapp.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAttendanceService @Inject constructor(
    private val db: FirebaseFirestore
) {
    private val attendanceCol get() = db.collection("attendance")

    suspend fun saveAttendance(record: AttendanceRecord) {
        val docId = "${record.employeeId}_${record.timestamp}"
        record.docId = docId
        attendanceCol.document(docId).set(record).await()
    }

    suspend fun getAttendanceByUser(uid: String): List<AttendanceRecord> {
        val snap = attendanceCol
            .whereEqualTo("employeeId", uid)
            .orderBy("timestamp")
            .get()
            .await()
        return snap.toObjects(AttendanceRecord::class.java)
    }

    suspend fun getAllAttendance(): List<AttendanceRecord> {
        val snap = attendanceCol
            .orderBy("timestamp")
            .get()
            .await()
        return snap.toObjects(AttendanceRecord::class.java)
    }
}