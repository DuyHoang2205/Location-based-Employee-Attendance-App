package com.phuonghai.jscattendanceapp.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.GeofenceModel
import kotlinx.coroutines.tasks.await

class GeofenceRemoteService(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("geofences")
    private val docId = "office"

    suspend fun getGeofence(): GeofenceModel? {
        val snap = collection.document(docId).get().await()
        return if (snap.exists()) {
            snap.toObject(GeofenceModel::class.java)
        } else {
            null
        }
    }

    suspend fun saveGeofence(geo: GeofenceModel) {
        collection.document(docId).set(geo).await()
    }

    suspend fun deleteGeofence() {
        collection.document(docId).delete().await()
    }
}