package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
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

    fun formatTimestamp(timestamp: Long): String {
        return Instant.fromEpochSeconds(timestamp)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .format(formatter)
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
expect fun getDeviceWidth(): Double

@Composable
fun isLargeDevice(): Boolean {
    val deviceWidth = getDeviceWidth()
    val threshold = with(
        receiver = LocalDensity.current
    ) { 600.dp.toPx() }
    return deviceWidth > threshold
}

expect fun getDeviceId(): String

expect fun getDeviceName(): String

expect fun getDeviceOS(): String