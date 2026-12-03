package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.UIKit.UIScreen

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun getDeviceWidth(): Double {
    return UIScreen.mainScreen.bounds.useContents { size.width }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun getDeviceHeight(): Double {
    return UIScreen.mainScreen.bounds.useContents { size.height }
}

actual fun getDeviceId(): String {
    TODO("Not yet implemented")
}

actual fun getDeviceName(): String {
    TODO("Not yet implemented")
}

actual fun getDeviceOS(): String {
    TODO("Not yet implemented")
}

/**
 * 写入剪贴板
 * @see String
 */
@OptIn(ExperimentalComposeUiApi::class)
actual fun String.toClipEntry(): ClipEntry =
    ClipEntry.withPlainText(this)