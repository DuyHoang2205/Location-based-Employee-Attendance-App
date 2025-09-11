package com.phuonghai.jscattendanceapp.ui.screen.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.launch

@Composable
fun AdminGeofenceScreen(vm: GeofenceViewModel = hiltViewModel()) {
    val state by vm.state
    val selectedLatLng by vm.selectedLatLng
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showMap by remember { mutableStateOf(true) }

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

            // Toggle between map and text input
            Button(onClick = { showMap = !showMap }) {
                Text(if (showMap) "Use Text Input" else "Pick on Map")
            }

            if (showMap) {
                // --- Map Picker ---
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
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        vm.saveGeofence(
                            onSuccess = { scope.launch { snackbarHostState.showSnackbar("Geofence saved!") } },
                            onError = { scope.launch { snackbarHostState.showSnackbar(it) } }
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Save") }

                OutlinedButton(
                    onClick = {
                        vm.deleteGeofence(
                            onSuccess = { scope.launch { snackbarHostState.showSnackbar("Geofence deleted") } },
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
    val selected by vm.selectedLatLng
    val initialLatLng = selected?.let { LatLng(it.first, it.second) } ?: LatLng(10.7777626, 106.6253329)

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(initialLatLng, 15f)
        },
        onMapClick = { latLng ->
            vm.setLatLng(latLng.latitude, latLng.longitude)
        }
    ) {
        selected?.let {
            Marker(
                state = MarkerState(position = LatLng(it.first, it.second)),
                title = "Selected Location"
            )
        }
    }
}