package com.phuonghai.jscattendanceapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.data.model.User
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun getCurrentUser(): User?
    {
        val currentUser = auth.currentUser ?: return null
        val snapshot = firestore.collection("users")
            .document(currentUser.uid)
            .get()
            .await()
        return snapshot.toObject(User::class.java)
    }

    suspend fun updateCurrentUser(user : User)
    {
        firestore.collection("users")
            .document(user.uid)
            .set(user)
            .await()
    }
}