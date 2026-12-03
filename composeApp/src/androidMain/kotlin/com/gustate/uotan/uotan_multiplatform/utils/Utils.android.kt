package com.gustate.uotan.uotan_multiplatform.utils

import android.bluetooth.BluetoothAdapter
import android.content.ClipData
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.unit.dp

/**
 * 获取设备屏幕宽度 px
 * @return [Double] 设备屏幕高度
 */
@Composable
actual fun getDeviceWidth(): Double {
    val density = LocalDensity.current
    val deviceWidthDp = LocalConfiguration.current.screenWidthDp
    return with(receiver = density) {
        deviceWidthDp.dp.toPx().toDouble()
    }
}

/**
 * 获取设备屏幕宽度 px
 * @return [Double] 设备屏幕高度
 */
@Composable
actual fun getDeviceHeight(): Double {
    val density = LocalDensity.current
    val deviceWidthDp = LocalConfiguration.current.screenHeightDp
    return with(receiver = density) {
        deviceWidthDp.dp.toPx().toDouble()
    }
}

/**
 * 获取 Device ID (设备厂商设定名称)
 * @return [String] Device ID
 */
actual fun getDeviceId() = Build.MODEL

/**
 * 获取 Device Name (设备用户设定名称)
 * @return [String] Device Name
 */
actual fun getDeviceName(): String {
    val context = PlatformContext.context
    // 从系统全局设置中读取用户自定义名称
    return Settings.Global.getString(
        context.contentResolver,
        Settings.Global.DEVICE_NAME
    ) ?: getDeviceId()
}

/**
 * 获取 Device OS
 * @return [String] Device OS
 */
actual fun getDeviceOS(): String = "Android ${Build.VERSION.RELEASE}"

/**
 * 写入剪贴板
 * @see String
 */
actual fun String.toClipEntry(): ClipEntry =
    ClipData.newPlainText(this, this).toClipEntry()