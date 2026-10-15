package com.example.kirvana

import android.app.Application
import com.example.kirvana.di.AppContainer

class KirvanaApp : Application() {
    /** Public setter so instrumented tests can swap in a container with fakes. */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
