//package com.phuonghai.jscattendanceapp.ui.screen.admin
//
//import androidx.compose.runtime.mutableStateOf
//import androidx.lifecycle.ViewModel
//import kotlin.math.abs
//
//data class GeofenceUiState(
//    val query: String = "",
//    val latitude: String = "",
//    val longitude: String = "",
//    val error: String? = null
//)
//
//class GeofenceViewModel : ViewModel() {
//    var state = mutableStateOf(GeofenceUiState())
//        private set
//
//    fun onQueryChange(v: String) { state.value = state.value.copy(query = v, error = null) }
//    fun onLatChange(v: String)   { state.value = state.value.copy(latitude = v, error = null) }
//    fun onLngChange(v: String)   { state.value = state.value.copy(longitude = v, error = null) }
//
//
//    fun find() {
//        val parts = state.value.query.replace("\\s".toRegex(), "").split(",", limit = 2)
//        if (parts.size == 2) {
//            val lat = parts[0].toDoubleOrNull()
//            val lng = parts[1].toDoubleOrNull()
//            if (lat != null && lng != null && abs(lat) <= 90 && abs(lng) <= 180) {
//                state.value = state.value.copy(
//                    latitude = lat.toString(), longitude = lng.toString(), error = null
//                )
//                return
//            }
//        }
//        state.value = state.value.copy(error = "Enter coordinates like: 10.8231, 106.6297")
//    }
//}
