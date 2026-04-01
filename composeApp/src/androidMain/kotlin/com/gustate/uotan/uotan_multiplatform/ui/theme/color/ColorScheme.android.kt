package com.uotan.forum.ui.theme.color

import android.content.Context
import androidx.annotation.RequiresApi

@RequiresApi(value = 31)
fun dynamicLightColorScheme(context: Context): com.gustate.uotan.uotan_multiplatform.ui.theme.color.ColorScheme {
    val scheme = androidx.compose.material3.dynamicLightColorScheme(context)
    return _root_ide_package_.com.gustate.uotan.uotan_multiplatform.ui.theme.color.uotanLightColorScheme(
        bkg = scheme.background,
        onBkgPrimary = scheme.onBackground,
        onBkgSecondary = scheme.onBackground.copy(alpha = 0.8f),
        onBkgSubtitle = scheme.onBackground.copy(alpha = 0.6f),
        filledBtn = scheme.primary,
        onFilledBtn = scheme.onPrimary,
        filledTonalBtn = scheme.primaryContainer.copy(alpha = 0.6f),
        onFilledTonalBtn = scheme.onPrimaryContainer,
        cd = scheme.surfaceContainer,
        onCdPrimary = scheme.onSurface,
        onCdSecondary = scheme.onSurface.copy(alpha = 0.8f),
        errorCd = scheme.errorContainer,
        onErrorCd = scheme.onErrorContainer,
        dlg = scheme.surfaceContainer,
        onDlgPrimary = scheme.onSurface,
        onDlgSecondary = scheme.onSurface.copy(alpha = 0.8f),
        stcTrackUnchecked = scheme.surfaceContainerHighest,
        stcTrackChecked = scheme.primary,
        stcThumbUnchecked = scheme.outline,
        stcThumbChecked = scheme.onPrimary
    )
}

@RequiresApi(value = 31)
fun dynamicDarkColorScheme(context: Context): com.gustate.uotan.uotan_multiplatform.ui.theme.color.ColorScheme {
    val scheme = androidx.compose.material3.dynamicDarkColorScheme(context)
    return _root_ide_package_.com.gustate.uotan.uotan_multiplatform.ui.theme.color.uotanDarkColorScheme(
        bkg = scheme.background,
        onBkgPrimary = scheme.onBackground,
        onBkgSecondary = scheme.onBackground.copy(alpha = 0.8f),
        onBkgSubtitle = scheme.onBackground.copy(alpha = 0.6f),
        filledBtn = scheme.primary,
        onFilledBtn = scheme.onPrimary,
        filledTonalBtn = scheme.primaryContainer.copy(alpha = 0.6f),
        onFilledTonalBtn = scheme.onPrimaryContainer,
        cd = scheme.surfaceContainer,
        onCdPrimary = scheme.onSurface,
        onCdSecondary = scheme.onSurface.copy(alpha = 0.8f),
        errorCd = scheme.errorContainer,
        onErrorCd = scheme.onErrorContainer,
        dlg = scheme.surfaceContainer,
        onDlgPrimary = scheme.onSurface,
        onDlgSecondary = scheme.onSurface.copy(alpha = 0.8f),
        stcTrackUnchecked = scheme.surfaceContainerHighest,
        stcTrackChecked = scheme.primary,
        stcThumbUnchecked = scheme.outline,
        stcThumbChecked = scheme.onPrimary
    )
}

