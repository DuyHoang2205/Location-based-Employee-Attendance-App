package com.phuonghai.jscattendanceapp.utils

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.*
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("GeofenceReceiver", "Broadcast received! intent=$intent")
        if (context == null || intent == null) return

        if (intent.action != "com.phuonghai.jscattendanceapp.ACTION_GEOFENCE_EVENT") {
            Log.w("GeofenceReceiver", "Ignored broadcast with unexpected action: ${intent.action}")
            return
        }

        val event = GeofencingEvent.fromIntent(intent)
        if (event == null) {
            Log.e("GeofenceReceiver", "GeofencingEvent.fromIntent returned null!")

            // 🔹 fallback: fetch last known location
            val fused = LocationServices.getFusedLocationProviderClient(context)
            fused.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    Log.w("GeofenceReceiver", "Fallback last known location: ${loc.latitude}, ${loc.longitude}")
                    insertRecord(context, "Unknown transition (fallback)", loc.latitude, loc.longitude, loc.accuracy)
                    Toast.makeText(context, "Fallback location saved", Toast.LENGTH_SHORT).show()
                } else {
                    Log.e("GeofenceReceiver", "No last known location available")
                }
            }
            return
        }

        if (event.hasError()) {
            Log.e("GeofenceReceiver", "Geofence error code: ${event.errorCode}")
            return
        }

        val transition = event.geofenceTransition
        val requestId = event.triggeringGeofences?.firstOrNull()?.requestId
        val loc = event.triggeringLocation

        Log.d("GeofenceReceiver", "Raw transition=$transition, reqId=$requestId, loc=$loc")

        when (transition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                Toast.makeText(context, "Entered geofence: $requestId", Toast.LENGTH_SHORT).show()
                insertRecord(context, "Check-in", loc?.latitude, loc?.longitude, loc?.accuracy)
            }

            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                Toast.makeText(context, "Exited geofence: $requestId", Toast.LENGTH_SHORT).show()
                insertRecord(context, "Check-out", loc?.latitude, loc?.longitude, loc?.accuracy)
            }

            Geofence.GEOFENCE_TRANSITION_DWELL -> {
                Toast.makeText(context, "Dwelling in geofence: $requestId", Toast.LENGTH_SHORT).show()
                insertRecord(context, "Still inside", loc?.latitude, loc?.longitude, loc?.accuracy)
            }

            else -> {
                Log.w("GeofenceReceiver", "Unknown transition=$transition for geofence=$requestId")
                insertRecord(context, "Unknown", loc?.latitude, loc?.longitude, loc?.accuracy)
            }
        }
    }

    private fun insertRecord(context: Context, status: String, lat: Double?, lng: Double?, acc: Float?) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            GeofenceReceiverEntryPoint::class.java
        )
        val repo = entryPoint.attendanceRepository()

        CoroutineScope(Dispatchers.IO).launch {
            repo.insertRecord(
                AttendanceRecord(
                    id = 0,
                    employeeId = "EMP001",
                    timestamp = System.currentTimeMillis(),
                    latitude = lat ?: 0.0,
                    longitude = lng ?: 0.0,
                    accuracyM = acc ?: 0f,
                    status = status,
                    note = "Auto via geofence (fallback possible)"
                )
            )
        }
    }
}
