//package com.phuonghai.jscattendanceapp.ui.screen.auth
//
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.padding
//import androidx.compose.material3.Button
//import androidx.compose.material3.LinearProgressIndicator
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.SnackbarHost
//import androidx.compose.material3.SnackbarHostState
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.runtime.saveable.rememberSaveable
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import androidx.hilt.navigation.compose.hiltViewModel
//import kotlinx.coroutines.launch
//
//@Composable
//fun ForgotPasswordScreen(
//    vm: ForgotPasswordViewModel = hiltViewModel()
//) {
//    val state by vm.uiState.collectAsState()
//    val scope = rememberCoroutineScope()
//
//    var email by rememberSaveable { mutableStateOf("") }
//    val snackbarHostState = remember { SnackbarHostState() }
//
//    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//        ) {
//            Text("Forgot Password", style = MaterialTheme.typography.headlineSmall)
//
//            OutlinedTextField(
//                value = email,
//                onValueChange = { email = it },
//                label = { Text("Email") },
//                singleLine = true,
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            if (state.isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
//
//            Button(
//                onClick = {
//                    if (email.isBlank()) {
//                        scope.launch { snackbarHostState.showSnackbar("Please enter email") }
//                    } else {
//                        vm.sendResetEmail(email)
//                    }
//                },
//                modifier = Modifier.fillMaxWidth()
//            ) { Text("Send Reset Email") }
//        }
//    }
//
//    // Show error in Snackbar
//    LaunchedEffect(state.message, state.success) {
//        state.message?.let {
//            scope.launch { snackbarHostState.showSnackbar(it) }
//            if (state.success) {
//                email = "" // clear input
//            }
//            vm.resetMessage()
//        }
//    }
//}