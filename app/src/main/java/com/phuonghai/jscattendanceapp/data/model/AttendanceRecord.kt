package com.phuonghai.jscattendanceapp.data.model

data class AttendanceRecord(
    val id: Int = 0,
    val employeeId: String,
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val accuracyM: Float,
    val status: Status = Status.CHECK_IN,
    val note: String? = null
    //TO DO: TO be decided to fit to the task
)

enum class Status{
    CHECK_IN,
    CHECK_OUT
}