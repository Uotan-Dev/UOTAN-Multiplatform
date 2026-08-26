package com.gustate.uotan.uotan_multiplatform.ui.theme.color

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

fun uotanLightColorScheme(
    bkg: Color = background,
    onBkgPrimary: Color = onBackgroundPrimary,
    onBkgSecondary: Color = onBackgroundSecondary,
    onBkgSubtitle: Color = onBackgroundSubtitle,
    filledBtn: Color = filledButton,
    onFilledBtn: Color = onFilledButton,
    filledTonalBtn: Color = filledTonalButton,
    onFilledTonalBtn: Color = onFilledTonalButton,
    cd: Color = card,
    onCdPrimary: Color = onCardPrimary,
    onCdSecondary: Color = onCardSecondary,
    errorCd: Color = errorCard,
    onErrorCd: Color = onErrorCard,
    dlg: Color = dialog,
    onDlgPrimary: Color = onDialogPrimary,
    onDlgSecondary: Color = onDialogSecondary,
    stcTrackUnchecked: Color = switchTrackUnchecked,
    stcTrackChecked: Color = switchTrackChecked,
    stcThumbUnchecked: Color = switchThumbUnchecked,
    stcThumbChecked: Color = switchThumbChecked
): ColorScheme =
    ColorScheme(
        background = bkg,
        onBackgroundPrimary = onBkgPrimary,
        onBackgroundSecondary = onBkgSecondary,
        onBackgroundSubtitle = onBkgSubtitle,
        filledButton = filledBtn,
        onFilledButton = onFilledBtn,
        filledTonalButton = filledTonalBtn,
        onFilledTonalButton = onFilledTonalBtn,
        card = cd,
        onCardPrimary = onCdPrimary,
        onCardSecondary = onCdSecondary,
        errorCard = errorCd,
        onErrorCard = onErrorCd,
        dialog = dlg,
        onDialogPrimary = onDlgPrimary,
        onDialogSecondary = onDlgSecondary,
        switchTrackUnchecked = stcTrackUnchecked,
        switchTrackChecked = stcTrackChecked,
        switchThumbUnchecked = stcThumbUnchecked,
        switchThumbChecked = stcThumbChecked
    )

fun uotanDarkColorScheme(
    bkg: Color = backgroundDark,
    onBkgPrimary: Color = onBackgroundPrimaryDark,
    onBkgSecondary: Color = onBackgroundSecondaryDark,
    onBkgSubtitle: Color = onBackgroundSubtitleDark,
    filledBtn: Color = filledButtonDark,
    onFilledBtn: Color = onFilledButtonDark,
    filledTonalBtn: Color = filledTonalButtonDark,
    onFilledTonalBtn: Color = onFilledTonalButtonDark,
    cd: Color = cardDark,
    onCdPrimary: Color = onCardPrimaryDark,
    onCdSecondary: Color = onCardSecondaryDark,
    errorCd: Color = errorCardDark,
    onErrorCd: Color = onErrorCardDark,
    dlg: Color = dialogDark,
    onDlgPrimary: Color = onDialogPrimaryDark,
    onDlgSecondary: Color = onDialogSecondaryDark,
    stcTrackUnchecked: Color = switchTrackUncheckedDark,
    stcTrackChecked: Color = switchTrackCheckedDark,
    stcThumbUnchecked: Color = switchThumbUncheckedDark,
    stcThumbChecked: Color = switchThumbCheckedDark
): ColorScheme =
    ColorScheme(
        background = bkg,
        onBackgroundPrimary = onBkgPrimary,
        onBackgroundSecondary = onBkgSecondary,
        onBackgroundSubtitle = onBkgSubtitle,
        filledButton = filledBtn,
        onFilledButton = onFilledBtn,
        filledTonalButton = filledTonalBtn,
        onFilledTonalButton = onFilledTonalBtn,
        card = cd,
        onCardPrimary = onCdPrimary,
        onCardSecondary = onCdSecondary,
        errorCard = errorCd,
        onErrorCard = onErrorCd,
        dialog = dlg,
        onDialogPrimary = onDlgPrimary,
        onDialogSecondary = onDlgSecondary,
        switchTrackUnchecked = stcTrackUnchecked,
        switchTrackChecked = stcTrackChecked,
        switchThumbUnchecked = stcThumbUnchecked,
        switchThumbChecked = stcThumbChecked
    )

@Composable
fun rememberAnimatedColorScheme(target: ColorScheme): ColorScheme {
    val transition = updateTransition(targetState = target, label = "ColorScheme")

    @Composable
    fun anim(label: String, get: (ColorScheme) -> Color): Color {
        return transition.animateColor(
            label = label,
            transitionSpec = {
                tween(durationMillis = 600, easing = FastOutSlowInEasing)
            }
        ) { state ->
            get(state)
        }.value
    }

    return ColorScheme(
        background = anim(label = "background") { it.background },
        onBackgroundPrimary = anim(label = "onBackgroundPrimary") { it.onBackgroundPrimary },
        onBackgroundSecondary = anim(label = "onBackgroundSecondary") { it.onBackgroundSecondary },
        onBackgroundSubtitle = anim(label = "onBackgroundSubtitle") { it.onBackgroundSubtitle },
        filledButton = anim(label = "filledButton") { it.filledButton },
        onFilledButton = anim(label = "onFilledButton") { it.onFilledButton },
        filledTonalButton = anim(label = "filledTonalButton") { it.filledTonalButton },
        onFilledTonalButton = anim(label = "onFilledTonalButton") { it.onFilledTonalButton },
        card = anim(label = "card") { it.card },
        onCardPrimary = anim(label = "onCardPrimary") { it.onCardPrimary },
        onCardSecondary = anim(label = "onCardSecondary") { it.onCardSecondary },
        errorCard = anim(label = "errorCard") { it.errorCard },
        onErrorCard = anim(label = "onErrorCard") { it.onErrorCard },
        dialog = anim(label = "dialog") { it.dialog },
        onDialogPrimary = anim(label = "onDialogPrimary") { it.onDialogPrimary },
        onDialogSecondary = anim(label = "onDialogSecondary") { it.onDialogSecondary },
        switchTrackUnchecked = anim(label = "switchTrackUnchecked") { it.switchTrackUnchecked },
        switchTrackChecked = anim(label = "switchTrackChecked") { it.switchTrackChecked },
        switchThumbUnchecked = anim(label = "switchThumbUnchecked") { it.switchThumbUnchecked },
        switchThumbChecked = anim(label = "switchThumbChecked") { it.switchThumbChecked }
    )
}

data class ColorScheme(
    val background: Color,
    val onBackgroundPrimary: Color,
    val onBackgroundSecondary: Color,
    val onBackgroundSubtitle: Color,
    val filledButton: Color,
    val onFilledButton: Color,
    val filledTonalButton: Color,
    val onFilledTonalButton: Color,
    val card: Color,
    val onCardPrimary: Color,
    val onCardSecondary: Color,
    val errorCard: Color,
    val onErrorCard: Color,
    val dialog: Color,
    val onDialogPrimary: Color,
    val onDialogSecondary: Color,
    val switchTrackUnchecked: Color,
    val switchTrackChecked: Color,
    val switchThumbUnchecked: Color,
    val switchThumbChecked: Color
)