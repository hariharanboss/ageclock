package com.example.ageinmotionv2

import android.app.Application
import androidx.work.Configuration
import androidx.work.WorkManager

class AgeInMotionApplication : Application(), Configuration.Provider {

    override fun onCreate() {
        super.onCreate()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()
}
