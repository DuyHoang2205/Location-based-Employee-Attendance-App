package com.phuonghai.jscattendanceapp.utils

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.provider.Settings

fun ensureGpsEnabled(activity: Activity, onEnabled: () -> Unit) {
    val lm = activity.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
        onEnabled()
    } else {
        AlertDialog.Builder(activity)
            .setTitle("Enable Location")
            .setMessage("GPS is required for attendance tracking. Please enable it.")
            .setPositiveButton("Open Settings") { _, _ ->
                activity.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

fun isInsideGeofence(
    userLat: Double,
    userLng: Double,
    fenceLat: Double,
    fenceLng: Double,
    radiusM: Float
): Boolean {
    val results = FloatArray(1)
    Location.distanceBetween(userLat, userLng, fenceLat, fenceLng, results)
    return results[0] <= radiusM
}