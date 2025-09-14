package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.phuonghai.jscattendanceapp.data.model.User
import com.phuonghai.jscattendanceapp.ui.screen.faceid.FaceAuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel(),
    faceAuthViewModel: FaceAuthViewModel = hiltViewModel()
) {
    val state = viewModel.uiState

    Scaffold(
        topBar = { TopAppBar(title = { Text("Profile") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Avatar()

            Spacer(Modifier.height(16.dp))

            ProfileCard(user = state.user)

            Spacer(Modifier.height(16.dp))

            // Register Face ID button
            Button(
                onClick = { navController.navigate("register_face") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Register Face ID")
            }
        }
    }
}

@Composable
fun Avatar() {
    AsyncImage(
        model = "https://static.wikia.nocookie.net/dexter/images/7/7b/DoakesFace.jpg/revision/latest?cb=20211112004439",
        contentDescription = "Profile avatar",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .clip(CircleShape)
            .size(100.dp)
    )
}

@Composable
fun ProfileCard(user: User?) {
    if (user == null) {
        Text("No user data")
        return
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Name:", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
            Text(user.name, style = MaterialTheme.typography.bodyLarge)

            Text("Email:", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
            Text(user.email, style = MaterialTheme.typography.bodyLarge)

            Text("Role:", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
            Text(user.role.name, style = MaterialTheme.typography.bodyLarge)
        }
    }
}