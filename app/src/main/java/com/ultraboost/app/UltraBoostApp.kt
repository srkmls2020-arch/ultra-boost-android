package com.ultraboost.app

import android.app.Application
import com.ultraboost.app.core.data.LogRepository

class UltraBoostApp : Application() {
    lateinit var logRepository: LogRepository
        private set

    override fun onCreate() {
        super.onCreate()
        logRepository = LogRepository(this)
    }
}
