package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import kotlinx.coroutines.launch

@Composable
fun SettingScreen(
    role: UserRole = UserRole.ADMIN,
    onOpenGeofence: () -> Unit = {},
    onLogout: () -> Unit = {},
    vm: SettingViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val state by vm.uiState.collectAsState()

    var currentPass by rememberSaveable { mutableStateOf("") }
    var newPass by rememberSaveable { mutableStateOf("") }
    var confirmPass by rememberSaveable { mutableStateOf("") }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineSmall)

            // --- Change Password Block ---
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Change Password", style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it },
                        label = { Text("Current Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.isLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    Button(
                        onClick = {
                            if (newPass != confirmPass) {
                                scope.launch { snackbarHostState.showSnackbar("Passwords do not match") }
                            } else {
                                vm.changePassword(currentPass, newPass)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Update Password") }
                }
            }

            // --- Other settings (your existing Name, Email, etc.) ---
            // ...
        }
    }

    // Handle success/error messages
    LaunchedEffect(state.message, state.success) {
        state.message?.let {
            scope.launch { snackbarHostState.showSnackbar(it) }
            if (state.success) {
                currentPass = ""
                newPass = ""
                confirmPass = ""
            }
            vm.resetMessage()
        }
    }
}