package com.gustate.uotan.uotan_multiplatform.utils

/** 使用当前平台默认浏览器打开外部链接。 */
expect fun openUrl(url: String)

/** 使用当前平台原生分享面板分享文本。 */
expect fun shareText(text: String)
