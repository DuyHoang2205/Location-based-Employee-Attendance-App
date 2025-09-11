package com.phuonghai.jscattendanceapp.utils

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.R
import com.phuonghai.jscattendanceapp.data.model.GeofenceModel

class GeofenceService : Service() {

    companion object {
        const val CHANNEL_ID = "GeofenceChannel"
        const val NOTIFICATION_ID = 1001
    }

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onCreate() {
        super.onCreate()

        logPermissionState()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            if (checkSelfPermission(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
            ) {
                Log.e("GeofenceService", "❌ Missing FOREGROUND_SERVICE_LOCATION permission!")
                stopSelf()
                return
            }
        }

        createNotificationChannel()

        // ✅ Android 10+ requires passing the service type
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                buildNotification("Geofence monitoring active"),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, buildNotification("Geofence monitoring active"))
        }

        fusedClient = LocationServices.getFusedLocationProviderClient(this)

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10_000L
        )
            .setMinUpdateIntervalMillis(5_000L)
            .setWaitForAccurateLocation(false)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation
                if (loc != null) {
                    Log.d("GeofenceService", "📍 Location: ${loc.latitude}, ${loc.longitude}")
                }
            }
        }
        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())

        // ✅ Register geofence here
        registerGeofence()
    }

    @RequiresPermission(Manifest.permission.ACCESS_FINE_LOCATION)
    private fun registerGeofence() {
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection("geofences")
            .document("office") // ID used in AdminGeofenceScreen
            .get()
            .addOnSuccessListener { doc ->
                val lat = doc.getDouble("lat") ?: 0.0
                val lng = doc.getDouble("lng") ?: 0.0
                val radius = doc.getDouble("radius")?.toFloat() ?: 100f

                val geofence = GeofenceUtils.buildGeofence("office", lat, lng, radius)
                val request = GeofenceUtils.buildRequest(geofence)
                val client = GeofenceUtils.getClient(this)
                val pendingIntent = GeofenceUtils.getPendingIntent(this)

                client.addGeofences(request, pendingIntent)
                    .addOnSuccessListener { Log.d("GeofenceService", "✅ Geofence registered") }
                    .addOnFailureListener { e -> Log.e("GeofenceService", "❌ addGeofences failed", e) }
            }
            .addOnFailureListener { e ->
                Log.e("GeofenceService", "❌ Failed to fetch geofence from Firebase", e)
            }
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
        fusedClient.removeLocationUpdates(locationCallback)

        GeofenceUtils.getClient(this).removeGeofences(GeofenceUtils.getPendingIntent(this))
            .addOnSuccessListener {
                Log.d("GeofenceService", "✅ Geofence removed on service stop")
            }
            .addOnFailureListener { e ->
                Log.e("GeofenceService", "❌ Failed to remove geofence", e)
            }
    }

    override fun onBind(intent: Intent?): IBinder? = null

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

    private fun logPermissionState() {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION,
            Manifest.permission.FOREGROUND_SERVICE,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            perms.add(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
        }

        for (perm in perms) {
            val granted = checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED
            Log.d("GeofenceService", "Permission $perm = ${if (granted) "GRANTED" else "DENIED"}")
        }
    }
}