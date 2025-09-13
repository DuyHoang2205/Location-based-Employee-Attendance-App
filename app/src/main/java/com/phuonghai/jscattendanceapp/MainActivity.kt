package com.phuonghai.jscattendanceapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.ui.navigation.AppScaffold
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.ui.screen.auth.LoginScreen
import com.phuonghai.jscattendanceapp.ui.screen.faceid.RegisterFaceScreen
import com.phuonghai.jscattendanceapp.ui.screen.auth.SignUpScreen
import com.phuonghai.jscattendanceapp.ui.screen.faceid.FaceAttendanceScreen
import com.phuonghai.jscattendanceapp.ui.screen.faceid.FaceLoginScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyApp() }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MyApp() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()
    val startDestination = if (auth.currentUser != null) "home" else "login"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("register_face") {
            RegisterFaceScreen(onRegistered = { navController.popBackStack() })
        }

        composable("face_login") {
            FaceLoginScreen { uid ->
                // ✅ navigate to home after face login
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            }
        }

        composable("face_attendance") {
            FaceAttendanceScreen(navController = navController)
        }

        composable("login") { LoginScreen(navController) }
        composable("signup") { SignUpScreen(navController) }

        // Host the whole app shell here (kept your "home" route)
        composable("home") {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                var role by remember { mutableStateOf<UserRole?>(null) }
                var tried by remember { mutableStateOf(false) } // guard re-fetching
                val db = FirebaseFirestore.getInstance()

                // Load user role (kept your style; adds a tiny guard + failure fallback)
                LaunchedEffect(currentUser.uid) {
                    if (!tried) {
                        tried = true
                        db.collection("users")
                            .document(currentUser.uid)
                            .get()
                            .addOnSuccessListener { doc ->
                                val roleStr = (doc.getString("role") ?: "EMPLOYEE").uppercase()
                                role = when (roleStr) {
                                    "ADMIN" -> UserRole.ADMIN
                                    "HR" -> UserRole.HR
                                    else -> UserRole.EMPLOYEE
                                }
                            }
                            .addOnFailureListener {
                                role = UserRole.EMPLOYEE // safe fallback
                            }
                    }
                }

                when (val r = role) {
                    null -> LoadingScreen()
                    else -> AppScaffold(
                        role = r,
                        onLogout = {
                            auth.signOut()
                            navController.navigate("login") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    )
                }
            } else {
                // not signed in → go to login
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}
