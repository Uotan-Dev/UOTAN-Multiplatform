package com.gustate.uotan.uotan_multiplatform

/** Desktop 从生成包的 Manifest 读取版本；IDE 运行无元数据时返回 null。 */
actual fun getAppBuildInfo(): AppBuildInfo {
    val packageInfo = object {}.javaClass.`package`
    return AppBuildInfo(
        versionName = packageInfo.implementationVersion,
        versionCode = packageInfo.specificationVersion,
    )
}
