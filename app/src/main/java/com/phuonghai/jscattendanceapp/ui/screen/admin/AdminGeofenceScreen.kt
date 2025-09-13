package com.phuonghai.jscattendanceapp.ui.screen.admin

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.launch
import android.Manifest
import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.ui.Alignment
import com.google.android.gms.maps.CameraUpdateFactory
import kotlinx.coroutines.tasks.await
import com.google.android.gms.location.Priority


@Composable
fun AdminGeofenceScreen(vm: GeofenceViewModel = hiltViewModel()) {
    val state by vm.state
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showMap by remember { mutableStateOf(true) }

    // Load geofence when screen opens
    LaunchedEffect(Unit) { vm.loadGeofence() }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Manage Geo-Fence", style = MaterialTheme.typography.headlineSmall)

            // Toggle Map/Text Input
            Button(onClick = { showMap = !showMap }) {
                Text(if (showMap) "Use Text Input" else "Pick on Map")
            }

            if (showMap) {
                Box(Modifier.fillMaxWidth().height(300.dp)) {
                    GeofenceMapPicker(vm)
                }
            } else {
                OutlinedTextField(
                    value = state.latitude,
                    onValueChange = vm::onLatChange,
                    label = { Text("Latitude") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.longitude,
                    onValueChange = vm::onLngChange,
                    label = { Text("Longitude") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.radius,
                    onValueChange = vm::onRadiusChange,
                    label = { Text("Radius (m)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        vm.saveGeofence(
                            onSuccess = { scope.launch { snackbarHostState.showSnackbar("✅ Geofence saved!") } },
                            onError = { scope.launch { snackbarHostState.showSnackbar(it) } }
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Save") }

                OutlinedButton(
                    onClick = {
                        vm.deleteGeofence(
                            onSuccess = { scope.launch { snackbarHostState.showSnackbar("🗑 Geofence deleted") } },
                            onError = { scope.launch { snackbarHostState.showSnackbar(it) } }
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Delete") }
            }
        }
    }
}

@Composable
fun GeofenceMapPicker(vm: GeofenceViewModel) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val selected by vm.selectedLatLng
    val cameraPositionState = rememberCameraPositionState()
    val scope = rememberCoroutineScope()

    // Move camera to current location if available
    LaunchedEffect(Unit) {
        try {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
            ) {
                val location = fusedLocationClient.lastLocation.await()
                location?.let {
                    scope.launch {
                        cameraPositionState.animate(
                            com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                                com.google.android.gms.maps.model.LatLng(it.latitude, it.longitude),
                                15f
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("GeofenceMapPicker", "Failed to get current location", e)
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        onMapClick = { latLng -> vm.setLatLng(latLng.latitude, latLng.longitude) },
        properties = MapProperties(isMyLocationEnabled = true)
    ) {
        selected?.let {
            Marker(
                state = MarkerState(com.google.android.gms.maps.model.LatLng(it.first, it.second)),
                title = "Selected Location"
            )
        }
    }
}