package com.phuonghai.jscattendanceapp.ml

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.nio.ByteBuffer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FaceAuthManager @Inject constructor(
    private val embeddingUtils: EmbeddingUtils
) {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun registerFace(faceBuffer: ByteBuffer): Result<Unit> {
        return try {
            val embedding = embeddingUtils.getEmbedding(faceBuffer)
            val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))

            db.collection("users").document(uid)
                .set(mapOf("faceEmbedding" to embedding.toList()), SetOptions.merge())
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FaceAuthManager", "Register failed", e)
            Result.failure(e)
        }
    }

    suspend fun loginWithFace(faceBuffer: ByteBuffer): Result<String> {
        return try {
            val embedding = embeddingUtils.getEmbedding(faceBuffer)
            val snapshot = db.collection("users").get().await()

            var bestUid: String? = null
            var bestScore = 0f
            for (doc in snapshot.documents) {
                val saved = doc.get("faceEmbedding") as? List<Double> ?: continue
                val savedArray = saved.map { it.toFloat() }.toFloatArray()
                val sim = embeddingUtils.cosineSimilarity(embedding, savedArray)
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
