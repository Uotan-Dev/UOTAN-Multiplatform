package com.uotan.forum.utils

object PlatformContext {
    lateinit var context: com.uotan.forum.Application
        private set

    fun init(application: com.uotan.forum.Application) {
        this.context = application
    }
}