package com.phuonghai.jscattendanceapp.ui.screen.faceid

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import com.phuonghai.jscattendanceapp.ml.EmbeddingUtils
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun FaceLoginScreenContent(
    navController: NavController,
    onLoginSuccess: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("Align your face to login") }
    var isProcessing by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        CameraPreview(
            onFaceCaptured = { buffer ->
                if (!isProcessing) {
                    isProcessing = true
                    scope.launch {
                        try {
                            EmbeddingUtils.loadModel(context)
                            val embedding = EmbeddingUtils.getEmbedding(buffer)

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
                                message = "Login success ✅"
                                onLoginSuccess(bestUid)
                            } else {
                                message = "Face not recognized ❌"
                            }
                        } catch (e: Exception) {
                            Log.e("FaceLogin", "Error: ${e.message}", e)
                            message = "Error during login"
                        } finally {
                            isProcessing = false
                        }
                    }
                }
            }
        )

        Text(
            text = message,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
        )
    }
}
