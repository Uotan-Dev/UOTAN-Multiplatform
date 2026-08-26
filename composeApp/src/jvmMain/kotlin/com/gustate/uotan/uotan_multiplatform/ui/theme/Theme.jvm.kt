package com.gustate.uotan.uotan_multiplatform.ui.theme

import androidx.compose.runtime.Composable
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.ColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.uotanDarkColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.uotanLightColorScheme

@Composable
actual fun rememberColorScheme(
    darkTheme: Boolean,
    dynamicColorForce: Boolean?
) = if (darkTheme) uotanDarkColorScheme() else uotanLightColorScheme()