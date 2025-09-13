package com.phuonghai.jscattendanceapp.data.model


data class GeofenceModel (
    val GEOFENCE_ID: String = "office",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val radius: Float = 100f
)