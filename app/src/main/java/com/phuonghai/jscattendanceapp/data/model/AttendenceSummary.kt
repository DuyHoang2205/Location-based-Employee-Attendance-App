package com.phuonghai.jscattendanceapp.data.model

data class AttendanceSummary(
    val dateMillis: Long,
    val presentRate: Int,
    val absentRate: Int,
    val lateRate: Int
)