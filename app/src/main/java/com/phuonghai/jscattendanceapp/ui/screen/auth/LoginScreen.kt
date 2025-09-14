// ui/screen/auth/LoginScreen.kt
package com.phuonghai.jscattendanceapp.ui.screen.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.phuonghai.jscattendanceapp.ui.navigation.AppScreen

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val authState by viewModel.authState.collectAsState()

    var showForgotDialog by remember { mutableStateOf(false) } // dialog state

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(4.dp))

        // --- Forgot password link ---
        TextButton(onClick = { showForgotDialog = true }) {
            Text("Forgot Password?")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { viewModel.login(email, password) }) {
            Text("Login")
        }
        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { navController.navigate("signup") }) {
            Text("Don't have an account? Sign up")
        }

        when (authState) {
            is AuthState.Loading -> Text("Loading...")
            is AuthState.Authenticated -> {
                LaunchedEffect(Unit) {
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            }
            is AuthState.Error -> {
                val errorMsg = (authState as AuthState.Error).message
                Text(errorMsg, color = MaterialTheme.colorScheme.error)
            }

            AuthState.Unauthenticated -> {Unit}
        }
    }

    // --- Forgot Password Dialog ---
    if (showForgotDialog) {
        ForgotPasswordDialog(
            email = email,
            onDismiss = { showForgotDialog = false }
        )
    }
}