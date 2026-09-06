package com.gustate.uotan.uotan_multiplatform.ui.theme.color

import android.content.Context
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.elevatedButtonDark

@RequiresApi(value = 31)
fun dynamicLightColorScheme(context: Context): ColorScheme {
    val scheme = androidx.compose.material3.dynamicLightColorScheme(context)
    return uotanLightColorScheme(
        bkg = scheme.background,
        onBkgPrimary = scheme.onBackground,
        onBkgSecondary = scheme.onBackground.copy(alpha = 0.8f),
        onBkgSubtitle = scheme.onBackground.copy(alpha = 0.6f),
        filledBtn = scheme.primary,
        onFilledBtn = scheme.onPrimary,
        disabledFilledBtn = scheme.onSurface.copy(alpha = 0.1f),
        disabledOnFilledBtn = scheme.onSurface.copy(alpha = 0.38f),
        filledTonalBtn = scheme.secondaryContainer,
        onFilledTonalBtn = scheme.onSecondaryContainer,
        disabledFilledTonalBtn = scheme.onSurface.copy(alpha = 0.1f),
        disabledOnFilledTonalBtn = scheme.onSurface.copy(alpha = 0.38f),
        elevatedBtn = scheme.surfaceContainerLow,
        onElevatedBtn = scheme.primary,
        disabledElevatedBtn = scheme.onSurface.copy(alpha = 0.1f),
        disabledOnElevatedBtn = scheme.onSurface.copy(alpha = 0.38f),
        textBtn = Color.Transparent,
        onTextBtn = scheme.primary,
        disabledTextBtn = Color.Transparent,
        disabledOnTextBtn = scheme.tertiary,
        cd = scheme.surfaceContainer,
        onCdPrimary = scheme.onSurface,
        onCdSecondary = scheme.onSurface.copy(alpha = 0.8f),
        errorCd = scheme.errorContainer,
        onErrorCd = scheme.onErrorContainer,
        dlg = scheme.surfaceContainer,
        dlgIcon = scheme.secondary,
        onDlgPrimary = scheme.onSurface,
        onDlgSecondary = scheme.onSurface.copy(alpha = 0.8f),
        stcTrackUnchecked = scheme.surfaceContainerHighest,
        stcTrackChecked = scheme.primary,
        stcThumbUnchecked = scheme.outline,
        stcThumbChecked = scheme.onPrimary
    )
}

@RequiresApi(value = 31)
fun dynamicDarkColorScheme(context: Context): ColorScheme {
    val scheme = androidx.compose.material3.dynamicDarkColorScheme(context)
    return uotanDarkColorScheme(
        bkg = scheme.background,
        onBkgPrimary = scheme.onBackground,
        onBkgSecondary = scheme.onBackground.copy(alpha = 0.8f),
        onBkgSubtitle = scheme.onBackground.copy(alpha = 0.6f),
        filledBtn = scheme.primary,
        onFilledBtn = scheme.onPrimary,
        disabledFilledBtn = scheme.onSurface.copy(alpha = 0.1f),
        disabledOnFilledBtn = scheme.onSurface.copy(alpha = 0.38f),
        filledTonalBtn = scheme.secondaryContainer,
        onFilledTonalBtn = scheme.onSecondaryContainer,
        disabledFilledTonalBtn = scheme.onSurface.copy(alpha = 0.1f),
        disabledOnFilledTonalBtn = scheme.onSurface.copy(alpha = 0.38f),
        elevatedBtn = scheme.surfaceContainerLow,
        onElevatedBtn = scheme.primary,
        disabledElevatedBtn = scheme.onSurface.copy(alpha = 0.1f),
        disabledOnElevatedBtn = scheme.onSurface.copy(alpha = 0.38f),
        textBtn = Color.Transparent,
        onTextBtn = scheme.primary,
        disabledTextBtn = Color.Transparent,
        disabledOnTextBtn = scheme.tertiary,
        cd = scheme.surfaceContainer,
        onCdPrimary = scheme.onSurface,
        onCdSecondary = scheme.onSurface.copy(alpha = 0.8f),
        errorCd = scheme.errorContainer,
        onErrorCd = scheme.onErrorContainer,
        dlg = scheme.surfaceContainer,
        dlgIcon = scheme.secondary,
        onDlgPrimary = scheme.onSurface,
        onDlgSecondary = scheme.onSurface.copy(alpha = 0.8f),
        stcTrackUnchecked = scheme.surfaceContainerHighest,
        stcTrackChecked = scheme.primary,
        stcThumbUnchecked = scheme.outline,
        stcThumbChecked = scheme.onPrimary
    )
}

