package com.phuonghai.jscattendanceapp.ui.screen.admin

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.model.GeofenceModel
import com.phuonghai.jscattendanceapp.data.repository.GeofenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GeofenceUiState(
    val latitude: String = "",
    val longitude: String = "",
    val error: String? = null
)

@HiltViewModel
class GeofenceViewModel @Inject constructor(
    private val repo: GeofenceRepository
) : ViewModel() {

    // UI state for text fields and error
    var state = mutableStateOf(GeofenceUiState())
        private set

    // Selected location from map picker
    var selectedLatLng = mutableStateOf<Pair<Double, Double>?>(null)
        private set

    // --- Text field changes ---
    fun onLatChange(v: String) {
        state.value = state.value.copy(latitude = v, error = null)
        val lat = v.toDoubleOrNull()
        val lng = state.value.longitude.toDoubleOrNull()
        if (lat != null && lng != null) selectedLatLng.value = lat to lng
    }

    fun onLngChange(v: String) {
        state.value = state.value.copy(longitude = v, error = null)
        val lat = state.value.latitude.toDoubleOrNull()
        val lng = v.toDoubleOrNull()
        if (lat != null && lng != null) selectedLatLng.value = lat to lng
    }

    // --- Map picker selection ---
    fun setLatLng(lat: Double, lng: Double) {
        selectedLatLng.value = lat to lng
        state.value = state.value.copy(
            latitude = lat.toString(),
            longitude = lng.toString(),
            error = null
        )
    }

    // --- Load existing geofence from repository ---
    fun loadGeofence() {
        viewModelScope.launch {
            try {
                val geo = repo.loadGeofence() ?: GeofenceModel()
                state.value = state.value.copy(
                    latitude = geo.lat.toString(),
                    longitude = geo.lng.toString(),
                    error = null
                )
                selectedLatLng.value = geo.lat to geo.lng
            } catch (e: Exception) {
                state.value = state.value.copy(error = "Failed to load geofence")
            }
        }
    }

    // --- Save geofence to repository ---
    fun saveGeofence(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val lat = state.value.latitude.toDoubleOrNull()
        val lng = state.value.longitude.toDoubleOrNull()

        if (lat == null || lng == null) {
            onError("Invalid coordinates")
            return
        }

        viewModelScope.launch {
            try {
                repo.saveGeofence(GeofenceModel(lat = lat, lng = lng))
                selectedLatLng.value = lat to lng
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to save geofence")
            }
        }
    }

    // --- Delete geofence ---
    fun deleteGeofence(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repo.deleteGeofence()
                state.value = GeofenceUiState() // reset UI fields
                selectedLatLng.value = null
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to delete geofence")
            }
        }
    }
}