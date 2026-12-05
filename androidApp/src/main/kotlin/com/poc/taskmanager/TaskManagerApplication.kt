package com.poc.taskmanager

import android.app.Application
import com.poc.taskmanager.di.initKoin
import org.koin.android.ext.koin.androidContext

class TaskManagerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@TaskManagerApplication)
        }
    }
}
