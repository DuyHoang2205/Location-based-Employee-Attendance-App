package com.phuonghai.jscattendanceapp.ml

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmbeddingUtils @Inject constructor(
    private val context: Context
) {
    private var interpreter: Interpreter? = null

    private fun loadModel() {
        if (interpreter != null) return
        val assetFileDescriptor = context.assets.openFd("mobilefacenet.tflite")
        val fileInputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = fileInputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength

        val modelBuffer: ByteBuffer =
            fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)

        interpreter = Interpreter(modelBuffer)
    }

    fun getEmbedding(faceBuffer: ByteBuffer): FloatArray {
        loadModel()
        val embedding = Array(1) { FloatArray(192) } // MobileFaceNet output
        interpreter?.run(faceBuffer, embedding)
        return embedding[0]
    }

    fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        var dot = 0f
        var normA = 0f
        var normB = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        return dot / (Math.sqrt(normA.toDouble()) * Math.sqrt(normB.toDouble())).toFloat()
    }
}
