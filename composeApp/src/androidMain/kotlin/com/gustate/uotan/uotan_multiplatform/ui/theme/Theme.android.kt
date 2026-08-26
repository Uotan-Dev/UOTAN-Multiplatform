package com.gustate.uotan.uotan_multiplatform.ui.theme

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.ColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.dynamicDarkColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.dynamicLightColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.uotanDarkColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.uotanLightColorScheme

@Composable
actual fun rememberColorScheme(
    darkTheme: Boolean,
    dynamicColorForce: Boolean?
): ColorScheme {
    val context = LocalContext.current
    print(darkTheme)
    return remember(key1 = darkTheme, key2 = dynamicColorForce) {
        val useDynamic = (dynamicColorForce == true) ||
                (dynamicColorForce == null && Build.VERSION.SDK_INT >= 31)
        if (useDynamic && Build.VERSION.SDK_INT >= 31) {
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) uotanDarkColorScheme()
            else uotanLightColorScheme()
        }
    }
}