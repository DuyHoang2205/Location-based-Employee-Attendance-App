// di/GeofenceModule.kt
package com.phuonghai.jscattendanceapp.di

import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.remote.GeofenceRemoteService
import com.phuonghai.jscattendanceapp.data.repository.GeofenceRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GeofenceModule {

    @Provides
    @Singleton
    fun provideGeofenceRemoteService(firestore: FirebaseFirestore): GeofenceRemoteService =
        GeofenceRemoteService(firestore)

    @Provides
    @Singleton
    fun provideGeofenceRepository(remote: GeofenceRemoteService): GeofenceRepository =
        GeofenceRepository(remote)
}