package com.gustate.uotan.uotan_multiplatform.utils

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

/** 交给 iOS 系统处理受支持的 URL。 */
actual fun openUrl(url: String) {
    NSURL.URLWithString(URLString = url)?.let { target ->
        UIApplication.sharedApplication.openURL(url = target)
    }
}
