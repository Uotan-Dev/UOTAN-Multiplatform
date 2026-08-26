package com.uotan.forum

import android.app.Application
import com.gustate.uotan.uotan_multiplatform.utils.PlatformContext

class Application : Application() {
    override fun onCreate() {
        super.onCreate()

        // 必须优先获取 Android 端的 context
        PlatformContext.init(application = this)

    }
}