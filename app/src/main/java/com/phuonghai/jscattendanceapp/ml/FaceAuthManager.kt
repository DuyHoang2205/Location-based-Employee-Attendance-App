package com.phuonghai.jscattendanceapp.ml

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.nio.ByteBuffer

object FaceAuthManager {

    suspend fun registerFace(context: Context, faceBuffer: ByteBuffer): Result<Unit> {
        return try {
            EmbeddingUtils.loadModel(context)
            val embedding = EmbeddingUtils.getEmbedding(faceBuffer)
            val uid = FirebaseAuth.getInstance().currentUser?.uid
                ?: return Result.failure(Exception("Not logged in"))

            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(uid)
                .set(mapOf("faceEmbedding" to embedding.toList()), SetOptions.merge())
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FaceAuthManager", "Register failed", e)
            Result.failure(e)
        }
    }

    suspend fun loginWithFace(context: Context, faceBuffer: ByteBuffer): Result<String> {
        return try {
            EmbeddingUtils.loadModel(context)
            val embedding = EmbeddingUtils.getEmbedding(faceBuffer)

            val db = FirebaseFirestore.getInstance()
            val snapshot = db.collection("users").get().await()

            var bestUid: String? = null
            var bestScore = 0f
            for (doc in snapshot.documents) {
                val saved = doc.get("faceEmbedding") as? List<Double> ?: continue
                val savedArray = saved.map { it.toFloat() }.toFloatArray()
                val sim = EmbeddingUtils.cosineSimilarity(embedding, savedArray)
                if (sim > bestScore) {
                    bestScore = sim
                    bestUid = doc.id
                }
            }

            if (bestUid != null && bestScore > 0.85f) {
                Result.success(bestUid)
            } else {
                Result.failure(Exception("Face not recognized"))
            }
        } catch (e: Exception) {
            Log.e("FaceAuthManager", "Login failed", e)
            Result.failure(e)
        }
    }
}
