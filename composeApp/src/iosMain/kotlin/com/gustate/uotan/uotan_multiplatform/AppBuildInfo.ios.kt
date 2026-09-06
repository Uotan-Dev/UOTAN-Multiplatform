package com.gustate.uotan.uotan_multiplatform

import platform.Foundation.NSBundle

/** iOS 从当前应用 Bundle 的 Info.plist 读取营销版本与构建号。 */
actual fun getAppBuildInfo(): AppBuildInfo {
    val bundle = NSBundle.mainBundle
    return AppBuildInfo(
        versionName = bundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String,
        versionCode = bundle.objectForInfoDictionaryKey("CFBundleVersion") as? String,
    )
}
