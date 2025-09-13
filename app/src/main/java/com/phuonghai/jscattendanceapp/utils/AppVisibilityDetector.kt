package com.phuonghai.jscattendanceapp.utils


import android.app.Activity
import android.app.Application
import android.os.Bundle

object AppVisibilityDetector : Application.ActivityLifecycleCallbacks {
    private var activityCount = 0

    override fun onActivityStarted(activity: Activity) {
        activityCount++
    }

    override fun onActivityStopped(activity: Activity) {
        activityCount--
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}

    fun isAppInForeground(): Boolean = activityCount > 0
}