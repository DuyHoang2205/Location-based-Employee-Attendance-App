package com.phuonghai.jscattendanceapp.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.repository.AttendanceRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("GeofenceReceiver", "Broadcast received!")
        if (context == null || intent == null) return

        val event = GeofencingEvent.fromIntent(intent)
        if (event?.hasError() == true) {
            Log.e("GeofenceReceiver", "Error: ${event.errorCode}")
            return
        }

        val transition = event?.geofenceTransition
        val requestId = event?.triggeringGeofences?.firstOrNull()?.requestId

        // Access AttendanceRepository via Hilt entrypoint
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            GeofenceReceiverEntryPoint::class.java
        )
        val repo = entryPoint.attendanceRepository()

        when (transition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                Log.d("GeofenceReceiver", "Entered geofence: $requestId")
                CoroutineScope(Dispatchers.IO).launch {
                    repo.insertRecord(
                        AttendanceRecord(
                            id = 0,
                            employeeId = "EMP001",
                            timestamp = System.currentTimeMillis(),
                            latitude = event.triggeringLocation?.latitude ?: 0.0,
                            longitude = event.triggeringLocation?.longitude ?: 0.0,
                            accuracyM = event.triggeringLocation?.accuracy ?: 0f,
                            status = "Check-in",
                            note = "Auto via geofence"
                        )
                    )
                }
            }
            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                Log.d("GeofenceReceiver", "Exited geofence: $requestId")
                CoroutineScope(Dispatchers.IO).launch {
                    repo.insertRecord(
                        AttendanceRecord(
                            id = 0,
                            employeeId = "EMP001",
                            timestamp = System.currentTimeMillis(),
                            latitude = event.triggeringLocation?.latitude ?: 0.0,
                            longitude = event.triggeringLocation?.longitude ?: 0.0,
                            accuracyM = event.triggeringLocation?.accuracy ?: 0f,
                            status = "Check-out",
                            note = "Auto via geofence"
                        )
                    )
                }
            }
        }
    }
}
