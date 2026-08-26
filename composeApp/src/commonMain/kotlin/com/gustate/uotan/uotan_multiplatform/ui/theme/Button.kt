package com.gustate.uotan.uotan_multiplatform.ui.theme

import androidx.compose.material3.ButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun basicButtonColors() = ButtonColors(
    containerColor = uotanColors.card.copy(alpha = 0.6f),
    contentColor = uotanColors.onCardPrimary,
    disabledContainerColor = uotanColors.card.copy(alpha = 0.2f),
    disabledContentColor = uotanColors.onCardPrimary.copy(alpha = 0.2f)
)

@Composable
fun filledButtonColors() = ButtonColors(
    containerColor = uotanColors.filledButton,
    contentColor = uotanColors.onFilledButton,
    disabledContainerColor = uotanColors.filledButton.copy(alpha = 0.4f),
    disabledContentColor = uotanColors.onFilledButton.copy(alpha = 0.4f)
)

@Composable
fun filledTonalButtonColors() = ButtonColors(
    containerColor = uotanColors.filledTonalButton,
    contentColor = uotanColors.onFilledTonalButton,
    disabledContainerColor = uotanColors.filledTonalButton.copy(alpha = 0.4f),
    disabledContentColor = uotanColors.onFilledTonalButton.copy(alpha = 0.4f)
)

@Composable
fun textButtonColors() = ButtonColors(
    containerColor = Color.Transparent,
    contentColor = uotanColors.onFilledTonalButton,
    disabledContainerColor = Color.Transparent,
    disabledContentColor = uotanColors.onFilledTonalButton.copy(alpha = 0.4f)
)