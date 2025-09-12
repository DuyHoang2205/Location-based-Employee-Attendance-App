package com.phuonghai.jscattendanceapp.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.remote.HRReportService
import com.phuonghai.jscattendanceapp.data.repository.GeofenceRepository
import com.phuonghai.jscattendanceapp.data.repository.HRReportRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // --- Firebase core ---
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    // --- HR Reports ---
    @Provides
    @Singleton
    fun provideHRReportService(firestore: FirebaseFirestore): HRReportService =
        HRReportService(firestore)

    @Provides
    @Singleton
    fun provideHRReportRepository(service: HRReportService): HRReportRepository =
        HRReportRepository(service)
}