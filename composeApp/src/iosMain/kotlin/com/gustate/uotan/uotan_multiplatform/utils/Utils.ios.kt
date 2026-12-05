package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalWindowInfo
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIDevice

// 设备兜底标识存储 Suite 名称与键名
private const val DEVICE_INFO_SUITE_NAME = "com.gustate.uotan.uotan_multiplatform.device_info"
private const val KEY_FALLBACK_DEVICE_ID = "fallback_device_id"

// 独立 NSUserDefaults 实例, 仅在 identifierForVendor 不可用时持久化兜底设备 ID
private val deviceInfoPrefs: NSUserDefaults by lazy {
    NSUserDefaults(suiteName = DEVICE_INFO_SUITE_NAME)
}

/**
 * 获取当前窗口容器宽度 (单位: px)
 * 使用 [LocalWindowInfo] 以适配屏幕旋转、iPad 分屏及 Retina 像素比例
 * @return [Double] 当前窗口容器宽度 px
 */
@Composable
actual fun getDeviceWidth(): Double =
    LocalWindowInfo.current.containerSize.width.toDouble()

/**
 * 获取当前窗口容器高度 (单位: px)
 * 使用 [LocalWindowInfo] 以适配屏幕旋转、iPad 分屏及 Retina 像素比例
 * @return [Double] 当前窗口容器高度 px
 */
@Composable
actual fun getDeviceHeight(): Double =
    LocalWindowInfo.current.containerSize.height.toDouble()

/**
 * 获取 iOS 设备唯一标识 (用于多端登录会话隔离)
 * 优先返回 [UIDevice.identifierForVendor], 不可用时生成并持久化本地 UUID 作为兜底
 * @return [String] 设备唯一标识
 */
actual fun getDeviceId(): String {
    val vendorId = UIDevice.currentDevice.identifierForVendor?.UUIDString
    if (!vendorId.isNullOrBlank()) {
        return vendorId
    }

    val cached = deviceInfoPrefs.stringForKey(defaultName = KEY_FALLBACK_DEVICE_ID)
    if (!cached.isNullOrBlank()) {
        return cached
    }

    val generated = NSUUID().UUIDString
    deviceInfoPrefs.setObject(value = generated, forKey = KEY_FALLBACK_DEVICE_ID)
    deviceInfoPrefs.synchronize()
    return generated
}

/**
 * 获取 iOS 设备名称
 * 优先读取 [UIDevice.name], 为空时依次回退至 [UIDevice.model] 与默认名称
 * @return [String] 设备名称
 */
actual fun getDeviceName(): String {
    val device = UIDevice.currentDevice
    return device.name.takeIf { it.isNotBlank() }
        ?: device.model.takeIf { it.isNotBlank() }
        ?: "iOS Device"
}

/**
 * 获取 iOS 设备操作系统名称与版本号 (如 "iOS 18.2")
 * @return [String] 设备操作系统信息
 */
actual fun getDeviceOS(): String {
    val device = UIDevice.currentDevice
    val systemName = device.systemName().ifBlank { "iOS" }
    val systemVersion = device.systemVersion
    return if (systemVersion.isNotBlank()) {
        "$systemName $systemVersion"
    } else {
        systemName
    }
}

/**
 * 将字符串包装为 iOS 剪贴板条目 [ClipEntry]
 * @return 包含纯文本内容的 [ClipEntry]
 * @see String
 */
@OptIn(ExperimentalComposeUiApi::class)
actual fun String.toClipEntry(): ClipEntry =
    ClipEntry.withPlainText(this)
