package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.runtime.Composable
import com.gustate.uotan.uotan_multiplatform.utils.net.UserId
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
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

    @OptIn(ExperimentalTime::class)
    fun formatTimestamp(timestamp: Long): String {
        return Instant.fromEpochSeconds(timestamp)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .format(formatter)
    }

}

@Composable
expect fun getDeviceWidth(): Double

expect fun getDeviceId(): String

expect fun getDeviceName(): String

expect fun getDeviceOS(): String