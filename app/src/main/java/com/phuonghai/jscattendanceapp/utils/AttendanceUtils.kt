package com.phuonghai.jscattendanceapp.utils

object AttendanceUtils {

    fun formatStatus(status: String): String {
        return when (status) {
            "CHECK_IN" -> "Checked In"
            "CHECK_OUT" -> "Checked Out"
            else -> "Unknown"
        }
    }

    fun calculateWorkDuration(checkIn: Long, checkOut: Long): Long {
        return if (checkOut > checkIn) checkOut - checkIn else 0
    }
}
