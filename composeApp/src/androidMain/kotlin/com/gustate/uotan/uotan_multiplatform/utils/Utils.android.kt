package com.gustate.uotan.uotan_multiplatform.utils

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
actual fun getDeviceWidth(): Double {
    val density = LocalDensity.current
    val deviceWidthDp = LocalConfiguration.current.screenWidthDp
    return with(receiver = density) {
        deviceWidthDp.dp.toPx().toDouble()
    }
}