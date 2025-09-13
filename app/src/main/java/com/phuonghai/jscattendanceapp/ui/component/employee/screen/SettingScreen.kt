package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.phuonghai.jscattendanceapp.ui.screen.auth.ForgotPasswordDialog
import kotlinx.coroutines.launch

@Composable
fun SettingScreen(
    vm: SettingViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val state by vm.uiState.collectAsState()

    // password state
    var currentPass by rememberSaveable { mutableStateOf("") }
    var newPass by rememberSaveable { mutableStateOf("") }
    var confirmPass by rememberSaveable { mutableStateOf("") }

    // visibility toggles
    var currentVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    // --- Forgot password dialog state ---
    var showForgotDialog by remember { mutableStateOf(false) }
    val currentUserEmail = vm.currentUserEmail // from ViewModel (or pass via param)

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineSmall)

            // --- Change Password Block ---
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Change Password", style = MaterialTheme.typography.titleMedium)

                    // Current password
                    OutlinedTextField(
                        value = currentPass,
                        onValueChange = { currentPass = it },
                        label = { Text("Current Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (currentVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { currentVisible = !currentVisible }) {
                                Icon(
                                    imageVector = if (currentVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (currentVisible) "Hide password" else "Show password"
                                )
                            }
                        }
                    )

                    // New password
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (newVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { newVisible = !newVisible }) {
                                Icon(
                                    imageVector = if (newVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (newVisible) "Hide password" else "Show password"
                                )
                            }
                        }
                    )

                    // Confirm new password
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { confirmVisible = !confirmVisible }) {
                                Icon(
                                    imageVector = if (confirmVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (confirmVisible) "Hide password" else "Show password"
                                )
                            }
                        }
                    )

                    if (state.isLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    Button(
                        onClick = {
                            if (newPass != confirmPass) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Passwords do not match")
                                }
                            } else {
                                vm.changePassword(currentPass, newPass)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Update Password")
                    }
                }
            }

            // --- Forgot Password ---
            Button(
                onClick = { showForgotDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Forgot Password?")
            }

            if (showForgotDialog) {
                ForgotPasswordDialog(
                    email = currentUserEmail ?: "",
                    onDismiss = { showForgotDialog = false }
                )
            }
        }
    }

    // --- Error snackbar ---
    LaunchedEffect(state.message, state.success) {
        if (state.message != null && !state.success) {
            scope.launch {
                snackbarHostState.showSnackbar(state.message!!)
            }
            vm.resetMessage()
        }
    }

    // --- Success dialog ---
    if (state.success && state.message != null) {
        AlertDialog(
            onDismissRequest = { vm.resetMessage() },
            confirmButton = {
                TextButton(onClick = {
                    // clear fields & hide dialog
                    currentPass = ""
                    newPass = ""
                    confirmPass = ""
                    currentVisible = false
                    newVisible = false
                    confirmVisible = false
                    vm.resetMessage()
                }) {
                    Text("OK")
                }
            },
            title = { Text("Success") },
            text = { Text(state.message ?: "Password changed successfully") }
        )
    }
}