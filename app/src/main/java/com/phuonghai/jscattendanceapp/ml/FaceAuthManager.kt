package com.phuonghai.jscattendanceapp.ml

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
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

    companion object {
        // ✅ Adjust this number based on your logs
        private const val SIMILARITY_THRESHOLD = 0.5f
    }

    suspend fun registerFace(faceBuffer: ByteBuffer): Result<Unit> {
        return try {
            val embedding = embeddingUtils.getEmbedding(faceBuffer).toList()
            val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))

            val newEmbedding = mapOf("v" to embedding)

            db.collection("users").document(uid)
                .update("faceEmbeddings", FieldValue.arrayUnion(newEmbedding))
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            // If "faceEmbeddings" doesn’t exist yet, create it
            return try {
                val embedding = embeddingUtils.getEmbedding(faceBuffer).toList()
                val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Not logged in"))

                val newEmbedding = mapOf("v" to embedding)

                db.collection("users").document(uid)
                    .set(mapOf("faceEmbeddings" to listOf(newEmbedding)), SetOptions.merge())
                    .await()

                Result.success(Unit)
            } catch (inner: Exception) {
                Log.e("FaceAuthManager", "Register failed", inner)
                Result.failure(inner)
            }
        }
    }

    suspend fun loginWithFace(faceBuffer: ByteBuffer): Result<Pair<String, String>> {
        return try {
            val embedding = embeddingUtils.getEmbedding(faceBuffer)
            val snapshot = db.collection("users").get().await()

            var bestUid: String? = null
            var bestEmail: String? = null
            var bestScore = 0f

            for (doc in snapshot.documents) {
                val savedList = doc.get("faceEmbeddings") as? List<Map<String, Any>> ?: continue
                for (saved in savedList) {
                    val arr = saved["v"] as? List<Double> ?: continue
                    val savedArray = arr.map { it.toFloat() }.toFloatArray()
                    val sim = embeddingUtils.cosineSimilarity(embedding, savedArray)

                    // 🔍 Log every similarity for debugging
                    Log.d("FaceAuthManager", "Comparing with user=${doc.id}, sim=$sim")

                    if (sim > bestScore) {
                        bestScore = sim
                        bestUid = doc.id
                        bestEmail = doc.getString("email")
                    }
                }
            }

            Log.d("FaceAuthManager", "Best match = $bestUid, score=$bestScore")

            if (bestUid != null && bestScore > SIMILARITY_THRESHOLD) {
                Result.success(bestUid to (bestEmail ?: ""))
            } else {
                Result.failure(Exception("Face not recognized (bestScore=$bestScore)"))
            }
        } catch (e: Exception) {
            Log.e("FaceAuthManager", "Login failed", e)
            Result.failure(e)
        }
    }
}
