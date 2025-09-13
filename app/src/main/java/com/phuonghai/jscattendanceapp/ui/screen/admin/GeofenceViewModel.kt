// ui/screen/admin/GeofenceViewModel.kt
package com.phuonghai.jscattendanceapp.ui.screen.admin

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phuonghai.jscattendanceapp.data.model.GeofenceModel
import com.phuonghai.jscattendanceapp.data.repository.GeofenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.runtime.State
data class GeofenceUiState(
    val latitude: String = "",
    val longitude: String = "",
    val radius: String = "100", // default 100m
    val error: String? = null
)

@HiltViewModel
class GeofenceViewModel @Inject constructor(
    private val repo: GeofenceRepository
) : ViewModel() {

    private val _state = mutableStateOf(GeofenceUiState())
    val state: State<GeofenceUiState> = _state

    private val _selectedLatLng = mutableStateOf<Pair<Double, Double>?>(null)
    val selectedLatLng: State<Pair<Double, Double>?> = _selectedLatLng

    fun onLatChange(value: String) {
        _state.value = _state.value.copy(latitude = value, error = null)
    }

    fun onLngChange(value: String) {
        _state.value = _state.value.copy(longitude = value, error = null)
    }

    fun onRadiusChange(value: String) {
        _state.value = _state.value.copy(radius = value, error = null)
    }

    fun setLatLng(lat: Double, lng: Double) {
        _selectedLatLng.value = lat to lng
        _state.value = _state.value.copy(latitude = lat.toString(), longitude = lng.toString())
    }

    fun loadGeofence() {
        viewModelScope.launch {
            try {
                val geo = repo.getGeofence()
                geo?.let {
                    _state.value = _state.value.copy(
                        latitude = it.lat.toString(),
                        longitude = it.lng.toString(),
                        radius = it.radius.toString()
                    )
                    _selectedLatLng.value = it.lat to it.lng
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun saveGeofence(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val lat = _state.value.latitude.toDoubleOrNull()
        val lng = _state.value.longitude.toDoubleOrNull()
        val radius = _state.value.radius.toFloatOrNull() ?: 100f

        if (lat == null || lng == null) {
            onError("Invalid coordinates")
            return
        }

        viewModelScope.launch {
            try {
                repo.saveGeofence(
                    GeofenceModel(
                        lat = lat,
                        lng = lng,
                        radius = radius
                    )
                )
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to save geofence")
            }
        }
    }

    fun deleteGeofence(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repo.deleteGeofence()
                _state.value = GeofenceUiState()
                _selectedLatLng.value = null
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to delete geofence")
            }
        }
    }
}