package com.gustate.uotan.uotan_multiplatform

/** 各平台从安装包或进程清单读取的真实构建元数据。 */
data class AppBuildInfo(
    val versionName: String?,
    val versionCode: String?,
)

/** 不在共享代码硬编码版本，各平台直接读取自身构建产物元数据。 */
expect fun getAppBuildInfo(): AppBuildInfo
