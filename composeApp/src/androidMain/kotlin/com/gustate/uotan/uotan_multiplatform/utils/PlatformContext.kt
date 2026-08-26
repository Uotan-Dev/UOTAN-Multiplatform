package com.gustate.uotan.uotan_multiplatform.utils

import android.app.Application

object PlatformContext {
    lateinit var context: Application
        private set

    fun init(application: Application) {
        this.context = application
    }
}