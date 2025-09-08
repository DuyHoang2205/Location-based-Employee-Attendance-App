package com.phuonghai.jscattendanceapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.phuonghai.jscattendanceapp.data.model.Status

@Entity(tableName = "attendance_records")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeId: String,
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val accuracyM: Float,
    val status: Status = Status.CHECK_IN,
    val note: String? = null
    // TO DO: DECIDE NAMES AND VALUES
)

class Converters {
    @TypeConverter
    fun fromStatus(value: Status): String = value.name

    @TypeConverter
    fun toStatus(value: String): Status {
        return try {
            Status.valueOf(value)
        } catch (e: IllegalArgumentException) {
            Status.CHECK_IN // or whatever default you want
        }
    }
}