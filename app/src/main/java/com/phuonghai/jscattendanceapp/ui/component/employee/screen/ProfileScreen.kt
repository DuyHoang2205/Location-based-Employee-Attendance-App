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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.ui.screen.faceid.CameraPreview
import com.phuonghai.jscattendanceapp.ml.FaceAuthManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    var registering by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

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

            // ✅ Register Face Button
            Button(onClick = { registering = true }) {
                Text("Register Face")
            }

            if (registering) {
                CameraPreview { buffer ->
                    scope.launch {
                        val result = FaceAuthManager.registerFace(context, buffer)
                        message = result.fold(
                            onSuccess = { "Face registered ✅" },
                            onFailure = { "Failed: ${it.message}" }
                        )
                        registering = false
                    }
                }
            }

            if (message.isNotEmpty()) {
                Text(message, color = MaterialTheme.colorScheme.primary)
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
                text = "Work location is detected, would like to check in?",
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
fun Avatar() {
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf<UserRole?>(null) }
    var loading by remember { mutableStateOf(true) }

    // Load user info
    LaunchedEffect(Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            email = currentUser.email ?: ""
            firestore.collection("users")
                .document(currentUser.uid)
                .get()
                .addOnSuccessListener { doc ->
                    username = doc.getString("name") ?: ""
                    role = doc.getString("role")?.let { UserRole.valueOf(it) }
                    loading = false
                }
                .addOnFailureListener { loading = false }
        } else {
            loading = false
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(
            model = "https://static.wikia.nocookie.net/dexter/images/7/7b/DoakesFace.jpg",
            contentDescription = "Profile Avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier.clip(CircleShape).size(100.dp)
        )

        Spacer(Modifier.height(16.dp))

        if (loading) {
            CircularProgressIndicator()
        } else {
            Text("Username: $username", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
            Text("Email: $email", style = MaterialTheme.typography.bodyLarge)
            Text("Role: ${role?.name ?: "Unknown"}", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
