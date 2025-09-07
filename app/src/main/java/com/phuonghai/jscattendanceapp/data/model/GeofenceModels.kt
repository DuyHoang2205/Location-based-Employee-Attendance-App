package com.phuonghai.jscattendanceapp.data.model

import kotlin.math.*

/** Simple LatLng usable in pure Kotlin (no Android dependency). */
data class LatLng(val lat: Double, val lng: Double) {
    init {
        require(abs(lat) <= 90) { "Latitude must be between -90..90" }
        require(abs(lng) <= 180) { "Longitude must be between -180..180" }
    }
}

/** Single circular geofence (office/site). HR reads, Admin updates. */
data class GeofenceArea(
    val id: String = "default",
    val name: String = "Office",
    val center: LatLng,
    val radiusMeters: Float = 100f,
    val active: Boolean = true,
    val updatedBy: String? = null,              // uid/email of last updater
    val updatedAt: Long = System.currentTimeMillis()
)

/** Haversine distance in meters. */
fun distanceMeters(a: LatLng, b: LatLng): Float {
    val R = 6371000.0 // meters
    val dLat = Math.toRadians(b.lat - a.lat)
    val dLng = Math.toRadians(b.lng - a.lng)
    val s = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) *
            sin(dLng / 2).pow(2.0)
    val c = 2 * atan2(sqrt(s), sqrt(1 - s))
    return (R * c).toFloat()
}

/** Check if a point lies inside this geofence circle. */
fun GeofenceArea.contains(point: LatLng): Boolean =
    active && distanceMeters(center, point) <= radiusMeters

/** Parse "lat, lng" into LatLng (matches your AdminGeofence input style). */
fun String.toLatLngOrNull(): LatLng? {
    val parts = trim().replace("\\s".toRegex(), "").split(",", limit = 2)
    if (parts.size != 2) return null
    val la = parts[0].toDoubleOrNull()
    val lo = parts[1].toDoubleOrNull()
    return if (la != null && lo != null && abs(la) <= 90 && abs(lo) <= 180) LatLng(la, lo) else null
}

/* ---------- Optional map helpers (useful if you store to Firestore) ---------- */

fun GeofenceArea.toMap(): Map<String, Any?> = mapOf(
    "id" to id,
    "name" to name,
    "centerLat" to center.lat,
    "centerLng" to center.lng,
    "radiusMeters" to radiusMeters,
    "active" to active,
    "updatedBy" to updatedBy,
    "updatedAt" to updatedAt
)

fun geofenceFromMap(map: Map<String, Any?>): GeofenceArea {
    val id = (map["id"] as? String) ?: "default"
    val name = (map["name"] as? String) ?: "Office"
    val lat = (map["centerLat"] as? Number)?.toDouble() ?: 0.0
    val lng = (map["centerLng"] as? Number)?.toDouble() ?: 0.0
    val radius = (map["radiusMeters"] as? Number)?.toFloat() ?: 100f
    val active = (map["active"] as? Boolean) ?: true
    val updatedBy = map["updatedBy"] as? String
    val updatedAt = (map["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
    return GeofenceArea(
        id = id,
        name = name,
        center = LatLng(lat, lng),
        radiusMeters = radius,
        active = active,
        updatedBy = updatedBy,
        updatedAt = updatedAt
    )
}
