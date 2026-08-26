package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.runtime.Composable
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.UIKit.UIScreen

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun getDeviceWidth(): Double {
    return UIScreen.mainScreen.bounds.useContents { size.width }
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