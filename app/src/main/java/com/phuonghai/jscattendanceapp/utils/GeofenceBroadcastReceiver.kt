package com.phuonghai.jscattendanceapp.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.phuonghai.jscattendanceapp.R
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.Status
import com.phuonghai.jscattendanceapp.di.GeofenceReceiverEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) {
            Log.e("GeofenceReceiver", "❌ Geofence error: ${event.errorCode}")
            return
        }

        val transition = event.geofenceTransition
        val requestId = event.triggeringGeofences?.firstOrNull()?.requestId

        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            GeofenceReceiverEntryPoint::class.java
        )
        val attendanceRepo = entryPoint.attendanceRepository()
        val authRepo = entryPoint.authRepository()

        val employeeId = authRepo.getCurrentUserId() ?: "UNKNOWN"

        val record = AttendanceRecord(
            employeeId = employeeId,
            timestamp = System.currentTimeMillis(),
            latitude = event.triggeringLocation?.latitude ?: 0.0,
            longitude = event.triggeringLocation?.longitude ?: 0.0,
            accuracyM = event.triggeringLocation?.accuracy ?: 0f,
            status = when (transition) {
                Geofence.GEOFENCE_TRANSITION_ENTER -> Status.CHECK_IN
                Geofence.GEOFENCE_TRANSITION_EXIT -> Status.CHECK_OUT
                else -> Status.CHECK_IN
            },
            note = if (transition == Geofence.GEOFENCE_TRANSITION_ENTER)
                "Auto via geofence (enter)" else "Auto via geofence (exit)",
            isSynced = false
        )

        CoroutineScope(Dispatchers.IO).launch {
            attendanceRepo.insertRecord(record)
        }

        val message = when (transition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> "✅ Check-in successful!"
            Geofence.GEOFENCE_TRANSITION_EXIT -> "✅ Check-out successful!"
            else -> "⚠️ Unknown geofence transition"
        }

        // 👉 Show feedback to user
        if (AppVisibilityDetector.isAppInForeground()) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        } else {
            showNotification(context, message)
        }

        Log.d("GeofenceReceiver", "📢 $message at $requestId")
    }

    private fun showNotification(context: Context, message: String) {
        val channelId = "attendance_channel"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Attendance Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("Attendance Update")
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}