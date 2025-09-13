// data/service/GeofenceService.kt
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
import com.phuonghai.jscattendanceapp.R
import com.phuonghai.jscattendanceapp.data.repository.GeofenceRepository
import com.phuonghai.jscattendanceapp.utils.GeofenceUtils
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.phuonghai.jscattendanceapp.di.GeofenceServiceEntryPoint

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
        createNotificationChannel()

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

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10_000L)
            .setMinUpdateIntervalMillis(5_000L)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { loc ->
                    Log.d("GeofenceService", "📍 ${loc.latitude}, ${loc.longitude}")
                }
            }
        }
        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())

        registerGeofence()
    }

    private fun registerGeofence() {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            GeofenceServiceEntryPoint::class.java
        )
        val repo: GeofenceRepository = entryPoint.geofenceRepository()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val geo = repo.loadGeofence()
                if (geo != null) {
                    val geofence = GeofenceUtils.buildGeofence(
                        geo.GEOFENCE_ID,
                        geo.lat,
                        geo.lng,
                        geo.radius
                    )
                    val request = GeofenceUtils.buildRequest(geofence)
                    val client = GeofenceUtils.getClient(this@GeofenceService)
                    val pendingIntent = GeofenceUtils.getPendingIntent(this@GeofenceService)

                    if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        client.addGeofences(request, pendingIntent)
                            .addOnSuccessListener {
                                Log.d("GeofenceService", "✅ Geofence registered")
                            }
                            .addOnFailureListener { e ->
                                Log.e("GeofenceService", "❌ Failed to add geofence", e)
                            }
                    } else {
                        Log.e("GeofenceService", "❌ Missing ACCESS_FINE_LOCATION permission")
                    }
                }
            } catch (e: Exception) {
                Log.e("GeofenceService", "❌ Exception while registering", e)
            }
        }
    }

    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10_000L)
            .setMinUpdateIntervalMillis(5_000L)
            .build()

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            fusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
        } else {
            Log.e("GeofenceService", "❌ Missing location permissions for location updates")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        fusedClient.removeLocationUpdates(locationCallback)
        GeofenceUtils.getClient(this).removeGeofences(GeofenceUtils.getPendingIntent(this))
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(content: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Attendance Tracking Active")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Geofence Tracking", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}