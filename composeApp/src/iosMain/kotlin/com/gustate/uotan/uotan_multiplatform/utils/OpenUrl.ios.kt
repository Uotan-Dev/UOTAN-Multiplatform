package com.gustate.uotan.uotan_multiplatform.utils

import platform.Foundation.NSURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

/** 交给 iOS 系统处理受支持的 URL。 */
actual fun openUrl(url: String) {
    NSURL.URLWithString(URLString = url)?.let { target ->
        UIApplication.sharedApplication.openURL(url = target)
    }
}

/** 使用 iOS 原生分享面板分享帖子链接。 */
actual fun shareText(text: String) {
    val rootController = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
    val activityController = UIActivityViewController(
        activityItems = listOf(text),
        applicationActivities = null,
    )
    rootController.presentViewController(
        viewControllerToPresent = activityController,
        animated = true,
        completion = null,
    )
}
