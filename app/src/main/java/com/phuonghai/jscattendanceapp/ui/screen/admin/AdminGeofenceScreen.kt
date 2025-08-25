package com.phuonghai.jscattendanceapp.ui.screen.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun AdminGeofenceScreen(
    vm: GeofenceViewModel = viewModel()
) {
    val state by vm.state
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { inner ->
        Column(
            Modifier.fillMaxSize().padding(inner).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Manage Geo-Fence", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                label = { Text("Search (paste: lat, lon)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { vm.find() }) { Text("Find") }
                OutlinedButton(onClick = {
                    scope.launch { snackbar.showSnackbar("Saved (placeholder)") }
                }) { Text("Save") }
            }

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

            if (state.error != null) {
                Text(state.error!!, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
