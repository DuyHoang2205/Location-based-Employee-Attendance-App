//package com.phuonghai.jscattendanceapp.ui.screen.faceid
//
//import android.os.Build
//import androidx.annotation.OptIn
//import androidx.annotation.RequiresApi
//import androidx.camera.core.*
//import androidx.camera.lifecycle.ProcessCameraProvider
//import androidx.camera.view.PreviewView
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.viewinterop.AndroidView
//import androidx.core.content.ContextCompat
//import androidx.lifecycle.LifecycleOwner
//import com.google.mlkit.vision.common.InputImage
//import com.google.mlkit.vision.face.FaceDetection
//import java.util.concurrent.Executors
//
//@OptIn(ExperimentalGetImage::class)
//@RequiresApi(Build.VERSION_CODES.O)
//@Composable
//fun FaceRecognitionCamera(
//    modifier: Modifier = Modifier,
//    onFaceDetected: () -> Unit
//) {
//    val context = androidx.compose.ui.platform.LocalContext.current
//    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
//    val previewView = remember { PreviewView(context) }
//
//    AndroidView(factory = { previewView }, modifier = modifier) {
//        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
//        cameraProviderFuture.addListener({
//            val cameraProvider = cameraProviderFuture.get()
//
//            val preview = Preview.Builder().build().also {
//                it.setSurfaceProvider(previewView.surfaceProvider)
//            }
//
//            val imageAnalyzer = ImageAnalysis.Builder()
//                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
//                .build()
//                .also {
//                    val executor = Executors.newSingleThreadExecutor()
//                    it.setAnalyzer(executor) { imageProxy ->
//                        val mediaImage = imageProxy.image
//                        if (mediaImage != null) {
//                            val inputImage = InputImage.fromMediaImage(
//                                mediaImage,
//                                imageProxy.imageInfo.rotationDegrees
//                            )
//
//                            val detector = FaceDetection.getClient()
//                            detector.process(inputImage)
//                                .addOnSuccessListener { faces ->
//                                    if (faces.isNotEmpty()) {
//                                        onFaceDetected()
//                                    }
//                                    imageProxy.close()
//                                }
//                                .addOnFailureListener {
//                                    imageProxy.close()
//                                }
//                        } else {
//                            imageProxy.close()
//                        }
//                    }
//                }
//
//            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
//
//            try {
//                cameraProvider.unbindAll()
//                cameraProvider.bindToLifecycle(
//                    lifecycleOwner as LifecycleOwner,
//                    cameraSelector,
//                    preview,
//                    imageAnalyzer
//                )
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }, ContextCompat.getMainExecutor(context))
//    }
//}
