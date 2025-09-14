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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController
) {
    val faceAuthViewModel: com.phuonghai.jscattendanceapp.ui.screen.faceid.FaceAuthViewModel = hiltViewModel()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Profile") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Avatar()

            Spacer(Modifier.height(16.dp))
            CheckInCard()
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { navController.navigate("register_face") }
            ) {
                Text("Register Face")
            }
        }
    }
}

@Composable
fun CheckInCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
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
            Text(
                text = "Work Location Detected",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Work location is detected, would you like to check in?",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 5.dp, bottom = 20.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {}) { Text("Confirm") }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = {}) { Text("Cancel") }
            }
        }
    }
}

@Composable
fun Avatar()
{
    AsyncImage(
        model = "https://static.wikia.nocookie.net/dexter/images/7/7b/DoakesFace.jpg/revision/latest?cb=20211112004439",
        contentDescription = "Translated description of what the image contains",
        contentScale = ContentScale.Crop,
        modifier = Modifier.clip(CircleShape).size(100.dp)
    )
}

@Composable
fun ProfileCard(
    user: User?
)
{
    if (user == null)
    {
        Text("No user data")
        return
    }
    Card(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    )
    {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Name:",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = user.name,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Email:",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Role:",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = user.role.name,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
