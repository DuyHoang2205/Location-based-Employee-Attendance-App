package com.phuonghai.jscattendanceapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_records")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeId: String,
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val accuracyM: Float,
    val status: String, // e.g. "Synced", "Pending"
    val note: String? = null
    // TO DO: DECIDE NAMES AND VALUES
)