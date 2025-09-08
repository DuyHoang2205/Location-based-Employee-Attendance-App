package com.phuonghai.jscattendanceapp.utils

import com.phuonghai.jscattendanceapp.data.repository.AttendanceRepository
import com.phuonghai.jscattendanceapp.data.repository.AuthRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface GeofenceReceiverEntryPoint {
    fun attendanceRepository(): AttendanceRepository
    fun authRepository(): AuthRepository
}
