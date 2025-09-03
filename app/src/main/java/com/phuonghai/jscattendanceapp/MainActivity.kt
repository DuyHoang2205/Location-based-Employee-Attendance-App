package com.phuonghai.jscattendanceapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.ui.navigation.AppScaffold
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.ui.screen.auth.LoginScreen
import com.phuonghai.jscattendanceapp.ui.screen.auth.SignUpScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApp()
        }
    }
}

@Composable
fun MyApp() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    val startDestination = if (auth.currentUser != null) "home" else "login"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") { LoginScreen(navController) }
        composable("signup") { SignUpScreen(navController) }
        composable("home") {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                var role by remember { mutableStateOf<UserRole?>(null) }
                val db = FirebaseFirestore.getInstance()

                // Load user role only once
                LaunchedEffect(currentUser.uid) {
                    db.collection("users")
                        .document(currentUser.uid)
                        .get()
                        .addOnSuccessListener { doc ->
                            val roleStr = doc.getString("role") ?: "EMPLOYEE"
                            role = when (roleStr.uppercase()) {
                                "HR" -> UserRole.HR
                                "EMPLOYEE" -> UserRole.EMPLOYEE
                                "ADMIN" -> UserRole.ADMIN
                                else -> UserRole.EMPLOYEE
                            }
                        }
                }

                if (role != null) {
                    AppScaffold(
                        role = role!!,
                        onLogout = {
                            auth.signOut()
                            navController.navigate("login") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    )
                }
                // else you could show a Loading UI here
            }
        }
    }
}