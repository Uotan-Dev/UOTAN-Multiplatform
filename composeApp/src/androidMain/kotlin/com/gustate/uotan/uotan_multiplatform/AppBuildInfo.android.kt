package com.gustate.uotan.uotan_multiplatform

import androidx.core.content.pm.PackageInfoCompat
import com.gustate.uotan.uotan_multiplatform.utils.PlatformContext

/** Android 直接读取当前已安装 APK 的 PackageInfo。 */
actual fun getAppBuildInfo(): AppBuildInfo {
    val context = PlatformContext.context
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    return AppBuildInfo(
        versionName = info.versionName,
        versionCode = PackageInfoCompat.getLongVersionCode(info).toString(),
    )
}
