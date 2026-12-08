package com.example.ternakku

import android.app.Application
import com.example.ternakku.repository.AppContainer
import com.example.ternakku.repository.DefaultAppContainer

class TernakApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}