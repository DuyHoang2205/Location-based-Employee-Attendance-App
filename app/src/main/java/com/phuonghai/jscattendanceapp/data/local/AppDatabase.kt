package com.phuonghai.jscattendanceapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord

@Database(
    entities = [AttendanceRecord::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)   // ✅ register converters
abstract class AppDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
}