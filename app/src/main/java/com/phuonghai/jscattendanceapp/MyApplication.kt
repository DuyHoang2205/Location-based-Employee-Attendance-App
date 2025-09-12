package com.phuonghai.jscattendanceapp

import android.app.Application
import com.google.firebase.FirebaseApp
import com.phuonghai.jscattendanceapp.utils.AppVisibilityDetector
import dagger.hilt.android.HiltAndroidApp


@HiltAndroidApp
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        registerActivityLifecycleCallbacks(AppVisibilityDetector)
    }
}