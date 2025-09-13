package com.phuonghai.jscattendanceapp.di

import android.content.Context
import androidx.room.Room
import com.phuonghai.jscattendanceapp.data.local.AppDatabase
import com.phuonghai.jscattendanceapp.data.local.AttendanceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext app: Context): AppDatabase =
        Room.databaseBuilder(
            app,
            AppDatabase::class.java,
            "attendance_db"
        )
            .fallbackToDestructiveMigration() // optional for dev
            .build()

    @Provides
    fun provideAttendanceDao(db: AppDatabase): AttendanceDao =
        db.attendanceDao()
}