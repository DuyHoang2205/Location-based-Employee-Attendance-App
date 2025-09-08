package com.phuonghai.jscattendanceapp.data.repository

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

            // Default role = EMPLOYEE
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

    /** Returns the user's role (ADMIN/EMPLOYEE/HR) on success */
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

    fun logout() = auth.signOut()
}