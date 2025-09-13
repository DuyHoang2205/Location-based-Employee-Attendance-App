package com.phuonghai.jscattendanceapp.ui.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordDialog(
    email: String,
    vm: ForgotPasswordViewModel = hiltViewModel(),
    onDismiss: () -> Unit
) {
    var inputEmail by remember { mutableStateOf(email) }
    val state by vm.uiState.collectAsState()

    // 🔹 Local state to show success popup
    var showSuccess by remember { mutableStateOf(false) }

    // 🔹 Main dialog
    if (!showSuccess) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Reset Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter your email to receive a password reset link.")
                    OutlinedTextField(
                        value = inputEmail,
                        onValueChange = { inputEmail = it },
                        label = { Text("Email") },
                        singleLine = true
                    )

                    if (state.isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (inputEmail.isNotBlank()) {
                        vm.sendResetEmail(inputEmail)
                    }
                }) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }

    // 🔹 Success dialog
    if (showSuccess) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Email Sent") },
            text = {
                Text(
                    "We’ve sent a password reset link to $inputEmail.\n\n" +
                            "⚠️ Please check your inbox and spam/junk folder."
                )
            },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text("OK") }
            }
        )
    }

    // 🔹 Handle messages from ViewModel
    LaunchedEffect(state.message, state.success) {
        if (state.success) {
            showSuccess = true
            vm.resetMessage()
        } else if (state.message != null) {
            // error – you can show a Toast or Snackbar
            showSuccess = false
            vm.resetMessage()
        }
    }
}