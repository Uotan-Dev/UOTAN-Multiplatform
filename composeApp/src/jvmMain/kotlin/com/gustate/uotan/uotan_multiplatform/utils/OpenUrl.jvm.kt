package com.gustate.uotan.uotan_multiplatform.utils

import java.awt.Desktop
import java.net.URI

/** 使用桌面系统默认浏览器打开链接；不支持浏览时保持无副作用。 */
actual fun openUrl(url: String) {
    if (Desktop.isDesktopSupported()) {
        Desktop.getDesktop().browse(URI(url))
    }
}

/** 将分享文本写入桌面系统剪贴板。 */
actual fun shareText(text: String) {
    if (!java.awt.GraphicsEnvironment.isHeadless()) {
        java.awt.Toolkit.getDefaultToolkit().systemClipboard.setContents(
            java.awt.datatransfer.StringSelection(text),
            null,
        )
    }
}
