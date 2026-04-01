package com.gustate.uotan.uotan_multiplatform.ui.theme.blur

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect

abstract class BaseBlurStyle {

    @Composable
    @ReadOnlyComposable
    protected fun rememberBaseBlurStyle(
        blurRadius: Dp = 24.dp,
        containerColor: Color =
            uotanColors.background,
        lightAlpha: Float= 0.36f,
        darkAlpha: Float = 0.48f,
    ) = HazeBlurStyle(
        blurRadius = blurRadius,
        backgroundColor = containerColor,
        colorEffect = HazeColorEffect.tint(
            color = containerColor.copy(
                alpha =
                    if (isSystemInDarkTheme()) lightAlpha
                    else darkAlpha
            )
        )
    )

}