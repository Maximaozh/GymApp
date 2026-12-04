package com.maximaozh.gymapp

import android.app.Application

class GymApp : Application() {

    lateinit var deps: AppDependencies
        private set

    override fun onCreate() {
        super.onCreate()
        deps = AppDependencies(this)
        android.util.Log.d("GymApp", "server=${deps.serverConfig.serverUrl}")
    }
}
