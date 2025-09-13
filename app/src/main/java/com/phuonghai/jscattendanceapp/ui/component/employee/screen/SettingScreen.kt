package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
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

    var name by rememberSaveable { mutableStateOf("YUUMI") }
    var email by rememberSaveable { mutableStateOf("yuumi@example.com") }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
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
