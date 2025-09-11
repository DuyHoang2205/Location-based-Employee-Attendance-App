package com.phuonghai.jscattendanceapp.data.local

import androidx.room.TypeConverter
import com.phuonghai.jscattendanceapp.data.model.Status

class Converters {

    @TypeConverter
    fun fromStatus(value: Status): String = value.name

    @TypeConverter
    fun toStatus(value: String): Status = Status.valueOf(value)
}