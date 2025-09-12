package com.phuonghai.jscattendanceapp.data.repository

import com.phuonghai.jscattendanceapp.data.model.GeofenceModel
import com.phuonghai.jscattendanceapp.data.remote.GeofenceRemoteService
import javax.inject.Inject

class GeofenceRepository @Inject constructor(
    private val remote: GeofenceRemoteService
) {
    suspend fun getGeofence(): GeofenceModel? = remote.getGeofence()
    suspend fun loadGeofence(): GeofenceModel? {
        val geo = remote.getGeofence()
        return geo
    }
    suspend fun saveGeofence(geo: GeofenceModel) = remote.saveGeofence(geo)
    suspend fun deleteGeofence() = remote.deleteGeofence()
}