package com.phuonghai.jscattendanceapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.GeofenceModel
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeofenceRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val collection = firestore.collection("geofences")
    private val docId = "office" // single geofence

    suspend fun saveGeofence(geofence: GeofenceModel) {
        collection.document(docId).set(geofence).await()
    }

    suspend fun loadGeofence(): GeofenceModel? {
        val snapshot = collection.document(docId).get().await()
        return if (snapshot.exists()) snapshot.toObject(GeofenceModel::class.java) else null
    }

    suspend fun deleteGeofence() {
        collection.document(docId).delete().await()
    }
}