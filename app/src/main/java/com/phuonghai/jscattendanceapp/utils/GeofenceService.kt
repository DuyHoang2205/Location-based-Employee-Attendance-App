// data/service/GeofenceService.kt
package com.phuonghai.jscattendanceapp.utils

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.phuonghai.jscattendanceapp.R
import com.phuonghai.jscattendanceapp.data.repository.GeofenceRepository
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.content.Context
import android.graphics.BitmapFactory
import com.phuonghai.jscattendanceapp.di.GeofenceServiceEntryPoint

class GeofenceService : Service() {

    companion object {
        const val CHANNEL_ID = "GeofenceChannel"
        const val NOTIFICATION_ID = 1001
        const val OUTSIDE_NOTIFICATION_ID = 2001

        const val CHECKIN_NOTIFICATION_ID = 3001

        const val CHECKOUT_NOTIFICATION_ID = 3002
        private const val TAG = "GeofenceService"
    }
    private var wasOutside = false


    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        // Start foreground so system is less likely to kill the service.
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

        // Frequent small updates — tune intervals for battery vs responsiveness.
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000L)
            .setMinUpdateIntervalMillis(2_000L)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { loc ->
                    Log.d(TAG, "Location update: ${loc.latitude}, ${loc.longitude} (accuracy=${loc.accuracy})")

                    // Do geofence distance checks off the main thread
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val entryPoint = EntryPointAccessors.fromApplication(
                                applicationContext,
                                GeofenceServiceEntryPoint::class.java
                            )
                            val repo: GeofenceRepository = entryPoint.geofenceRepository()
                            val geo = repo.loadGeofence()

                            if (geo == null) {
                                Log.w(TAG, "No geofence configured")
                                return@launch
                            }

                            val distance = distanceInMeters(loc.latitude, loc.longitude, geo.lat, geo.lng)
                            Log.d(TAG, "Distance to geofence center: $distance m (radius=${geo.radius} m)")

                            val notificationManager = getSystemService(NotificationManager::class.java)

                            if (distance > geo.radius) {
                                if (!wasOutside) {
                                    // Transition: Inside ➝ Outside (Check-out)
                                    Log.w(TAG, "🚨 Transition: Check-out")

                                    // Cancel "Check-in" notification if still showing
                                    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                                    manager.cancel(CHECKIN_NOTIFICATION_ID)

                                    showTopBarNotification(
                                        this@GeofenceService,
                                        "✅ Check-out",
                                        "You have successfully checked out"
                                    )

                                    CoroutineScope(Dispatchers.Main).launch {
                                        Toast.makeText(
                                            applicationContext,
                                            "You have checked out",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }

                                    wasOutside = true
                                }
                            } else {
                                if (wasOutside) {
                                    // Transition: Outside ➝ Inside (Check-in)
                                    Log.d(TAG, "✅ Transition: Check-in")

                                    // Cancel "Check-out" notification if still showing
                                    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                                    manager.cancel(CHECKOUT_NOTIFICATION_ID)

                                    showTopBarNotification(
                                        this@GeofenceService,
                                        "✅ Check-in",
                                        "You have successfully checked in"
                                    )

                                    CoroutineScope(Dispatchers.Main).launch {
                                        Toast.makeText(
                                            applicationContext,
                                            "You have checked in",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }

                                    wasOutside = false
                                }
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error during location->geofence check", e)
                        }
                    }
                }
            }
        }

        // Request updates (make sure permissions are granted by the caller)
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
        } else {
            Log.e(TAG, "Missing location permission when starting updates")
        }

        // Also try to register geofence objects with the GeofencingClient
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
                                Log.d(TAG, "✅ Geofence registered")
                            }
                            .addOnFailureListener { e ->
                                Log.e(TAG, "❌ Failed to add geofence", e)
                            }
                    } else {
                        Log.e(TAG, "❌ Missing ACCESS_FINE_LOCATION permission for geofence")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Exception while registering", e)
            }
        }
    }

    /** Simple helper - distance in meters between two lat/lng pairs */
    private fun distanceInMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0]
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            fusedClient.removeLocationUpdates(locationCallback)
            GeofenceUtils.getClient(this).removeGeofences(GeofenceUtils.getPendingIntent(this))
        } catch (t: Throwable) {
            // ignore
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(content: String): Notification {
        //val largeIcon = BitmapFactory.decodeResource(resources, R.drawable.ic_stat_name)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Attendance Tracking")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_stat_name) // white-only small icon
            //.setLargeIcon(largeIcon) // colorful large icon
            .setAutoCancel(true)
            .setOngoing(false)
            .build()
    }
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(CHANNEL_ID, "Geofence Tracking", NotificationManager.IMPORTANCE_DEFAULT)
            manager?.createNotificationChannel(channel)
        }
    }
}

private fun showTopBarNotification(context: Context, title: String, message: String) {
    val channelId = "attendance_channel"
    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // Create channel for Android O+
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Attendance Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for attendance and geofence events"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_stat_name) // replace with your app’s icon
        .setContentTitle(title)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)

    // Use unique ID so each notification shows
    notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
}