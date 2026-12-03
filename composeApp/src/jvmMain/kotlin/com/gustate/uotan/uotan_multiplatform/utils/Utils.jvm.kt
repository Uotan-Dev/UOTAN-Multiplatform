package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import java.awt.GraphicsEnvironment
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.NetworkInterface
import java.security.MessageDigest

@Composable
actual fun getDeviceWidth(): Double {
    return if (GraphicsEnvironment.isHeadless()) {
        0.0
    } else {
        Toolkit.getDefaultToolkit().screenSize.width.toDouble()
    }
}

@Composable
actual fun getDeviceHeight(): Double {
    return if (GraphicsEnvironment.isHeadless()) {
        0.0
    } else {
        Toolkit.getDefaultToolkit().screenSize.height.toDouble()
    }
}

/** 使用稳定的 JVM 与网卡信息生成仅供本机识别的散列，不暴露原始硬件地址。 */
actual fun getDeviceId(): String {
    val source = buildString {
        append(System.getProperty("user.name").orEmpty())
        append('|')
        append(System.getProperty("os.name").orEmpty())
        append('|')
        append(System.getProperty("os.arch").orEmpty())
        runCatching {
            NetworkInterface.getNetworkInterfaces().toList()
                .firstNotNullOfOrNull { network -> network.hardwareAddress }
        }.getOrNull()?.let { address -> append(address.joinToString(separator = ":")) }
    }
    return MessageDigest.getInstance("SHA-256")
        .digest(source.encodeToByteArray())
        .joinToString(separator = "") { byte -> "%02x".format(byte) }
}

actual fun getDeviceName(): String =
    System.getenv("COMPUTERNAME")
        ?: System.getenv("HOSTNAME")
        ?: System.getProperty("user.name")
        ?: "Desktop"

actual fun getDeviceOS(): String = buildString {
    append(System.getProperty("os.name") ?: "JVM")
    System.getProperty("os.version")?.takeIf(String::isNotBlank)?.let { version ->
        append(' ')
        append(version)
    }
}

/**
 * 写入剪贴板
 * @see String
 */
@OptIn(ExperimentalComposeUiApi::class)
actual fun String.toClipEntry(): ClipEntry =
    ClipEntry(nativeClipEntry = StringSelection(this))