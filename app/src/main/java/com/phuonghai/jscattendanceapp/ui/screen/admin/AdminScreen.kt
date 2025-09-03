package com.phuonghai.jscattendanceapp.ui.screen.admin


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome, Admin!",
                style = MaterialTheme.typography.headlineMedium
            )

            Button(onClick = { /* Navigate to Manage Employees */ }) {
                Text("Manage Employees")
            }

            Button(onClick = { /* Navigate to Reports */ }) {
                Text("View Reports")
            }

            Button(onClick = { /* Navigate to Settings */ }) {
                Text("Settings")
            }
        }
    }
}