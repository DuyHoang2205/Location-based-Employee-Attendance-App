package com.phuonghai.jscattendanceapp.utils

import android.graphics.Bitmap
import java.nio.ByteBuffer
import java.nio.ByteOrder

object BitmapUtils {
    fun preprocess(bitmap: Bitmap): ByteBuffer {
        val inputSize = 112
        val buffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4)
        buffer.order(ByteOrder.nativeOrder())

        val scaled = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val pixels = IntArray(inputSize * inputSize)
        scaled.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

        for (pixel in pixels) {
            val r = ((pixel shr 16) and 0xFF) - 127.5f
            val g = ((pixel shr 8) and 0xFF) - 127.5f
            val b = (pixel and 0xFF) - 127.5f
            buffer.putFloat(r / 128.0f)
            buffer.putFloat(g / 128.0f)
            buffer.putFloat(b / 128.0f)
        }
        buffer.rewind()
        return buffer
    }
}
