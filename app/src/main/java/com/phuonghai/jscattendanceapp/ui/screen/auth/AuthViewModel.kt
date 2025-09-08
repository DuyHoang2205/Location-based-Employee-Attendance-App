package com.phuonghai.jscattendanceapp.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.User
import com.phuonghai.jscattendanceapp.data.repository.AuthRepository
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState

    init {
        // Check if already logged in
        firebaseAuth.currentUser?.let { user ->
            loadUserRole(user.uid)
        }
    }

    fun login(email: String, password: String) {
        _authState.value = AuthState.Loading
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                loadUserRole(uid)
            }
            .addOnFailureListener {
                _authState.value = AuthState.Error(it.message ?: "Login failed")
            }
    }

    fun signup(email: String, password: String, name: String) {
        _authState.value = AuthState.Loading
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                val user = User(
                    uid = uid,                 // ✅ fixed
                    email = email,
                    name = name,
                    role = UserRole.EMPLOYEE   // ✅ fixed
                )
                firestore.collection("users").document(uid)
                    .set(user)
                    .addOnSuccessListener {
                        _authState.value = AuthState.Authenticated(uid, UserRole.EMPLOYEE.name)
                    }
                    .addOnFailureListener {
                        _authState.value = AuthState.Error("Failed to save user")
                    }
            }
            .addOnFailureListener {
                _authState.value = AuthState.Error(it.message ?: "Signup failed")
            }
    }

    private fun loadUserRole(uid: String) {
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val roleStr = doc.getString("role") ?: UserRole.EMPLOYEE.name
                _authState.value = AuthState.Authenticated(uid, roleStr)
            }
            .addOnFailureListener {
                _authState.value = AuthState.Error("Failed to load user role")
            }
    }

    fun logout() {
        firebaseAuth.signOut()
        _authState.value = AuthState.Unauthenticated
    }
}