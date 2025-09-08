package com.phuonghai.jscattendanceapp.utils

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.phuonghai.jscattendanceapp.R

class GeofenceService : Service() {

    companion object {
        const val CHANNEL_ID = "GeofenceChannel"
        const val NOTIFICATION_ID = 1001
    }

    private var fusedClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null
    private var geofencingClient: GeofencingClient? = null

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onCreate() {
        super.onCreate()

        // ✅ Foreground service permission check (Android 14+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            if (checkSelfPermission(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
            ) {
                Log.e("GeofenceService", "Missing FOREGROUND_SERVICE_LOCATION permission!")
                stopSelf()
                return
            }
        }

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Geofence monitoring active"))

        // Init clients
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        geofencingClient = LocationServices.getGeofencingClient(this)

        // 🔹 Register geofence
        registerGeofence()

        // 🔹 Start continuous location updates (keeps GPS alive)
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10_000L // every 10s
        ).setMinUpdateIntervalMillis(5_000L).build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation
                if (loc != null) {
                    Log.d("GeofenceService", "Location: ${loc.latitude}, ${loc.longitude}")
                }
            }
        }

        fusedClient?.requestLocationUpdates(request, locationCallback!!, Looper.getMainLooper())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val status = intent?.getStringExtra("status")
        if (status != null) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.notify(NOTIFICATION_ID, buildNotification(status))
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop location updates
        locationCallback?.let { fusedClient?.removeLocationUpdates(it) }
        locationCallback = null
        fusedClient = null

        // Remove geofences when service stops
        geofencingClient?.removeGeofences(GeofenceUtils.getPendingIntent(this))
            ?.addOnSuccessListener {
                Log.d("GeofenceService", "✅ Geofence removed on service stop")
            }
            ?.addOnFailureListener { e ->
                Log.e("GeofenceService", "❌ Failed to remove geofence: ${e.message}", e)
            }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // --- Helpers ---
    private fun registerGeofence() {
        try {
            val geofence = GeofenceUtils.buildGeofence(
                id = "office",
                lat = 10.777619,
                lng = 106.6228915,
                radius = 600f
            )
            val request = GeofenceUtils.buildRequest(geofence)

            geofencingClient?.addGeofences(request, GeofenceUtils.getPendingIntent(this))
                ?.addOnSuccessListener {
                    Log.d("GeofenceService", "✅ Geofence registered from Service")
                }
                ?.addOnFailureListener { e ->
                    Log.e("GeofenceService", "❌ Geofence registration failed: ${e.message}", e)
                }
        } catch (se: SecurityException) {
            Log.e("GeofenceService", "Missing location permission", se)
            stopSelf()
        }
    }

    private fun buildNotification(content: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Attendance Tracking Active")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Geofence Tracking",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
