package com.phuonghai.jscattendanceapp.data.repository

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.User
import com.phuonghai.jscattendanceapp.ui.navigation.UserRole
import com.phuonghai.jscattendanceapp.ui.navigation.toUserRoleOrNull
import com.phuonghai.jscattendanceapp.utils.Resource
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    private val usersCol get() = db.collection("users")

    suspend fun signup(email: String, password: String, name: String = ""): Resource<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: return Resource.Error("No UID after signup")

            val user = User(
                uid = uid,
                email = email,
                name = name,
                role = UserRole.EMPLOYEE
            )
            usersCol.document(uid).set(user).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Signup failed", e)
        }
    }

    suspend fun login(email: String, password: String): Resource<UserRole> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: return Resource.Error("No UID after login")

            val snap = usersCol.document(uid).get().await()
            if (!snap.exists()) return Resource.Error("User profile not found")

            val roleString = snap.getString("role") ?: "EMPLOYEE"
            val role = roleString.toUserRoleOrNull() ?: UserRole.EMPLOYEE
            Resource.Success(role)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Login failed", e)
        }
    }

    suspend fun getCurrentUser(): Resource<User> {
        val firebaseUser = auth.currentUser
        if (firebaseUser == null) return Resource.Error("No user logged in")
        return getUserData(firebaseUser.uid)
    }

    private suspend fun getUserData(uid: String): Resource<User> {
        return try {
            val snap = usersCol.document(uid).get().await()
            if (!snap.exists()) return Resource.Error("User profile not found")

            val user = snap.toObject(User::class.java)
                ?: return Resource.Error("Failed to parse user data")
            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load user data", e)
        }
    }

    fun logout() = auth.signOut()

    /** 🔑 Simple helper to get logged-in UID */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
    suspend fun changePassword(currentPassword: String, newPassword: String): Resource<Unit> {
        val user = auth.currentUser ?: return Resource.Error("No user logged in")
        val email = user.email ?: return Resource.Error("Email not found")

        return try {
            // Reauthenticate first
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()

            // Update password
            user.updatePassword(newPassword).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Password change failed", e)
        }
    }
    fun getCurrentUserEmail(): String? {
        return auth.currentUser?.email
    }
    suspend fun sendPasswordResetEmail(email: String): Resource<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to send reset email", e)
        }
    }

    suspend fun updateUserName(newName: String): Resource<Unit> {
        val uid = auth.currentUser?.uid ?: return Resource.Error("No user logged in")
        return try {
            usersCol.document(uid).update("name", newName).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update name", e)
        }
    }

}