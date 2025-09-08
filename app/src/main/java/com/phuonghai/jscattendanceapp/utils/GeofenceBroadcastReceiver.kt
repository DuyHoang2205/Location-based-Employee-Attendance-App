package com.phuonghai.jscattendanceapp.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.Status
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {

        Log.d("GeofenceReceiver", "📩 onReceive called")

        if (context == null || intent == null) {
            Log.e("GeofenceReceiver", "❌ Context or Intent was null")
            return
        }

        // Dump all extras for debugging
        val extras = intent.extras
        if (extras != null) {
            for (key in extras.keySet()) {
                Log.d("GeofenceReceiver", "   extra[$key] = ${extras.get(key)}")
            }
        } else {
            Log.d("GeofenceReceiver", "   (no extras in intent)")
        }

        val event = GeofencingEvent.fromIntent(intent)
        if (event == null) {
            Log.e("GeofenceReceiver", "❌ GeofencingEvent was null")
            return
        }
        if (event.hasError()) {
            Log.e("GeofenceReceiver", "❌ Geofence error: ${event.errorCode}")
            return
        }

        val transition = event.geofenceTransition
        val requestId = event.triggeringGeofences?.firstOrNull()?.requestId

        // Access repositories via Hilt
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            GeofenceReceiverEntryPoint::class.java
        )
        val attendanceRepo = entryPoint.attendanceRepository()
        val authRepo = entryPoint.authRepository()

        // ✅ Get current userId from FirebaseAuth
        val employeeId = authRepo.getCurrentUserId() ?: "UNKNOWN"

        when (transition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                Log.d("GeofenceReceiver", "🚶 Entered geofence: $requestId")
                CoroutineScope(Dispatchers.IO).launch {
                    attendanceRepo.insertRecord(
                        AttendanceRecord(
                            id = 0,
                            employeeId = employeeId,
                            timestamp = System.currentTimeMillis(),
                            latitude = event.triggeringLocation?.latitude ?: 0.0,
                            longitude = event.triggeringLocation?.longitude ?: 0.0,
                            accuracyM = event.triggeringLocation?.accuracy ?: 0f,
                            status = Status.CHECK_IN,
                            note = "Auto via geofence"
                        )
                    )
                }
            }
            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                Log.d("GeofenceReceiver", "🏃 Exited geofence: $requestId")
                CoroutineScope(Dispatchers.IO).launch {
                    attendanceRepo.insertRecord(
                        AttendanceRecord(
                            id = 0,
                            employeeId = employeeId,
                            timestamp = System.currentTimeMillis(),
                            latitude = event.triggeringLocation?.latitude ?: 0.0,
                            longitude = event.triggeringLocation?.longitude ?: 0.0,
                            accuracyM = event.triggeringLocation?.accuracy ?: 0f,
                            status = Status.CHECK_OUT,
                            note = "Auto via geofence"
                        )
                    )
                }
            }
            else -> {
                Log.d("GeofenceReceiver", "⚠️ Unknown geofence transition: $transition for $requestId")
            }
        }
    }
}