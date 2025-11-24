package com.tanuh.phq9

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class Phq9Application : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase removed - using REST API
    }
}
