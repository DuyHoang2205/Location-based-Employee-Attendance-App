package com.phuonghai.jscattendanceapp.di

import com.phuonghai.jscattendanceapp.data.repository.AttendanceRepository
import com.phuonghai.jscattendanceapp.data.repository.AttendanceRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAttendanceRepository(
        impl: AttendanceRepositoryImpl
    ): AttendanceRepository
}