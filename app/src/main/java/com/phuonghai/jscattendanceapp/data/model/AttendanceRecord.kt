package com.phuonghai.jscattendanceapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.Exclude

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true)
    @get:Exclude
    var localId: Int = 0, // Room only
    var docId: String? = null,       // Firestore ID
    var employeeId: String = "",
    var timestamp: Long = System.currentTimeMillis(),
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var accuracyM: Float = 0f,
    var status: Status = Status.CHECK_IN,
    var note: String? = null,
    var name: String? = null,      // ✅ for HR report to show employee name

    @get:Exclude
    var isSynced: Boolean = false    // ✅ used for offline sync
)

enum class Status { CHECK_IN, CHECK_OUT }