package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.runtime.Composable
import java.awt.Toolkit

@Composable
actual fun getDeviceWidth(): Double {
    return Toolkit.getDefaultToolkit().screenSize.width.toDouble()
}