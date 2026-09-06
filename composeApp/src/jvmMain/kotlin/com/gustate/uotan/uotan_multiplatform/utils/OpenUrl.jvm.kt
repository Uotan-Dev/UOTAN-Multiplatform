package com.gustate.uotan.uotan_multiplatform.utils

import java.awt.Desktop
import java.net.URI

/** 使用桌面系统默认浏览器打开链接；不支持浏览时保持无副作用。 */
actual fun openUrl(url: String) {
    if (Desktop.isDesktopSupported()) {
        Desktop.getDesktop().browse(URI(url))
    }
}
