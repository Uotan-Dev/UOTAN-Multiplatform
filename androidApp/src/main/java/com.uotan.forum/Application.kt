package com.gustate.uotan.uotan_multiplatform

import android.app.Application
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingStorage
import com.gustate.uotan.uotan_multiplatform.setting.data.SettingsManager
import com.gustate.uotan.uotan_multiplatform.utils.PlatformContext
import com.gustate.uotan.uotan_multiplatform.utils.net.UserCookieStore

class Application : Application() {
    override fun onCreate() {
        super.onCreate()

        // 必须优先获取 Android 端的 context
        PlatformContext.init(application = this)

        // 基本用户数据管理
        UserCookieStore.init(application = this)

    }
}