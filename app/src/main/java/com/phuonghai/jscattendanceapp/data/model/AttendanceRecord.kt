package com.phuonghai.jscattendanceapp.data.model

data class AttendanceRecord(
    val id: Int = 0,
    val employeeId: String,
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val accuracyM: Float,
    val status: String,
    val note: String? = null
    //TO DO: TO be decided to fit to the task
)