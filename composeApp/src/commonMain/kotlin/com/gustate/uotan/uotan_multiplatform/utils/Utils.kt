package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.input.key.Key.Companion.R
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.timestamp_parse_failed
import kotlin.time.Instant

object Utils {
    var baseUrl = "https://www.uotan.cn"
    val baseApiUrl: String
        get() = "$baseUrl/api"
    const val USER_AGENT = "UotanAPP/1.0"
    const val TIMEOUT_MS = 300000
    var userId: UserId = -1
    val isLogin: Boolean
        get() = userId == -1

    val formatter = LocalDateTime.Format {
        year(); char(value = '/')
        monthNumber(); char(value = '/')
        day(); char(value = ' ')
        hour(); char(value = ':')
        minute(); char(value = ':')
        second()
    }

    @Composable
    fun formatTimestamp(timestamp: Long): String {
        return runCatching {
            Instant.fromEpochSeconds(timestamp)
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .format(formatter)
        }.getOrElse {
            stringResource(
                resource = Res.string.timestamp_parse_failed
            )
        }
    }

}

@Composable
fun systemTopInsetPx() = with(
    receiver = LocalDensity.current
) {
    WindowInsets.systemBars.getTop(density = this)
}

@Composable
fun systemTopInsetDp() = with(
    receiver = LocalDensity.current
) {
    systemTopInsetPx().toDp()
}

@Composable
fun isImeVisible(): Boolean {
    val density = LocalDensity.current
    val deviceHeight = getDeviceHeight()
    return WindowInsets.ime.getBottom(density) > deviceHeight * 0.1
}

@Composable
fun isLargeDevice(): Boolean {
    val deviceWidth = getDeviceWidth()
    val threshold = with(
        receiver = LocalDensity.current
    ) { 600.dp.toPx() }
    return deviceWidth > threshold
}

/**
 * 获取设备屏幕宽度 px
 * @return [Double] 设备屏幕高度
 */
@Composable
expect fun getDeviceWidth(): Double

/**
 * 获取设备屏幕高度 px
 * @return [Double] 设备屏幕高度
 */
@Composable
expect fun getDeviceHeight(): Double

/**
 * 获取 Device ID (设备厂商设定名称)
 * @return [String] Device ID
 */
expect fun getDeviceId(): String

/**
 * 获取 Device Name (设备用户设定名称)
 * @return [String] Device Name
 */
expect fun getDeviceName(): String

/**
 * 获取 Device OS
 * @return [String] Device OS
 */
expect fun getDeviceOS(): String

/**
 * 写入剪贴板
 * @see String
 */
expect fun String.toClipEntry(): ClipEntry