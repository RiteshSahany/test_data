package com.cloverproject.wallpaperapp

import android.app.Application

class WallpaperApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Simple initialization without external libraries
        initializeApp()
    }

    private fun initializeApp() {
        // Add any app initialization logic here
        // For example: initialize database, set up crash reporting, etc.
    }
}
