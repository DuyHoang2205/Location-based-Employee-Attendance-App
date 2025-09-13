package com.phuonghai.jscattendanceapp.ui.component.employee.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state = viewModel.uiState

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Avatar()
        ProfileCard(
            user = state.user,
            {viewModel.updateUserName(it)},
            {viewModel.updateUserEmail(it)}
        )
        SaveChangesButton(
            onSave = {}
        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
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
    user: User?,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit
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
                text = "Username:",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            OutlinedTextField(
                value = user.name,
                onValueChange = onNameChange,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Name:",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            OutlinedTextField(
                value = user.email,
                onValueChange = onEmailChange,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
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

@Composable
fun SaveChangesButton(
    onSave: () -> Unit
)
{
    Button(onClick = onSave) {
        Text("Save Changes")
    }
}