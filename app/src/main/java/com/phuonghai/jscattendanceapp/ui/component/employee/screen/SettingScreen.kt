package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.phuonghai.jscattendanceapp.ui.navigation.AppScreen
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import kotlinx.coroutines.launch

@Composable
fun SettingScreen(
    navController: NavController,
    role: UserRole = UserRole.ADMIN,
    onOpenGeofence: () -> Unit = {},
    onOpenChangePassword: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val state by vm.uiState.collectAsState()

    // --- Password fields ---
    var currentPass by rememberSaveable { mutableStateOf("") }
    var newPass by rememberSaveable { mutableStateOf("") }
    var confirmPass by rememberSaveable { mutableStateOf("") }

    var currentVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    // --- Dark mode toggle ---
    var darkModeEnabled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        vm.darkModeState(context).collectLatest { darkModeEnabled = it }
    }

    // --- Forgot password dialog ---
    var showForgotDialog by remember { mutableStateOf(false) }
    val currentUserEmail = vm.currentUserEmail ?: ""

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Dark Mode ---
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode", Modifier.weight(1f))
                    Switch(
                        checked = darkModeEnabled,
                        onCheckedChange = {
                            darkModeEnabled = it
                            vm.setDarkMode(context, it)
                        }
            Text("Settings", style = MaterialTheme.typography.headlineSmall)

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // --- Change Password ---
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Change Password", style = MaterialTheme.typography.titleMedium)

                    PasswordTextField("Current Password", currentPass, onValueChange = { currentPass = it }, visible = currentVisible, onVisibilityChange = { currentVisible = it })
                    PasswordTextField("New Password", newPass, onValueChange = { newPass = it }, visible = newVisible, onVisibilityChange = { newVisible = it })
                    PasswordTextField("Confirm Password", confirmPass, onValueChange = { confirmPass = it }, visible = confirmVisible, onVisibilityChange = { confirmVisible = it })

                    if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())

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

            // --- Forgot Password ---
            Button(onClick = { showForgotDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Forgot Password?")
            }

            if (showForgotDialog) {
                ForgotPasswordDialog(email = currentUserEmail, onDismiss = { showForgotDialog = false })
            }
        }
    }

    // --- Error snackbar ---
    LaunchedEffect(state.message, state.success) {
        if (state.message != null && !state.success) {
            scope.launch { snackbarHostState.showSnackbar(state.message!!) }
            vm.resetMessage()
        }
    }

    // --- Success dialog ---
    if (state.success && state.message != null) {
        AlertDialog(
            onDismissRequest = { vm.resetMessage() },
            confirmButton = {
                TextButton(onClick = {
                    currentPass = ""
                    newPass = ""
                    confirmPass = ""
                    currentVisible = false
                    newVisible = false
                    confirmVisible = false
                    vm.resetMessage()
                }) { Text("OK") }
            },
            title = { Text("Success") },
            text = { Text(state.message ?: "Password changed successfully") }
        )
    }
}

@Composable
private fun PasswordTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onVisibilityChange: (Boolean) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { onVisibilityChange(!visible) }) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = "Toggle visibility"
                )
            }
        }
    )
}
                            scope.launch { snackbar.showSnackbar("Saved") }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save") }

                    Button(
                        onClick = { navController.navigate(AppScreen.RegisterFace.route) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Register Face ID")
                    }
                }
            }
        }
    }
}
