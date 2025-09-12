package com.phuonghai.jscattendanceapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// A simple helper object for validation & transformation
object AttendanceValidator {
    fun isValidEmployeeId(id: String): Boolean =
        id.isNotBlank() && id.length >= 3

    fun isValidCoordinates(lat: Double, lng: Double): Boolean =
        lat in -90.0..90.0 && lng in -180.0..180.0

    fun isValidAccuracy(accuracyM: Float): Boolean =
        accuracyM >= 0

    fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        return sdf.format(Date(timestamp))
    }
    fun validateNote(note: String?): Boolean {
        return note == null || note.length <= 100
    }

    fun shouldRetry(attempt: Int): Boolean {
        return attempt < 3
    }
}
