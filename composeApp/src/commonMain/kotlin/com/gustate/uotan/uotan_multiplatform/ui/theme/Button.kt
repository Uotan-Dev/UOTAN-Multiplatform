package com.gustate.uotan.uotan_multiplatform.ui.theme

import androidx.compose.material3.ButtonColors
import androidx.compose.runtime.Composable

/**
 * 获取高强调 Filled Button 的颜色配置
 * @return Filled Button 的颜色配置
 */
@Composable
fun filledButtonColors() = ButtonColors(
    containerColor = uotanColors.filledButton,
    contentColor = uotanColors.onFilledButton,
    disabledContainerColor = uotanColors.disabledFilledButton,
    disabledContentColor = uotanColors.disabledOnFilledButton
)

/**
 * 获取中强调 Filled Tonal Button 的颜色配置
 * @return Filled Tonal Button 的颜色配置
 */
@Composable
fun filledTonalButtonColors() = ButtonColors(
    containerColor = uotanColors.filledTonalButton,
    contentColor = uotanColors.onFilledTonalButton,
    disabledContainerColor = uotanColors.disabledFilledTonalButton,
    disabledContentColor = uotanColors.disabledOnFilledTonalButton
)

/**
 * 获取低强调的 Elevated Button 的颜色配置
 * @return Elevated Button 的颜色配置
 */
@Composable
fun elevatedButtonColors() = ButtonColors(
    containerColor = uotanColors.elevatedButton,
    contentColor = uotanColors.onElevatedButton,
    disabledContainerColor = uotanColors.disabledElevatedButton,
    disabledContentColor = uotanColors.disabledOnElevatedButton
)

/**
 * 获取更低强调 Label Button 的颜色配置
 * @return Label Button 的颜色配置
 */
@Composable
fun textButtonColors() = ButtonColors(
    containerColor = uotanColors.textButton,
    contentColor = uotanColors.onTextButton,
    disabledContainerColor = uotanColors.disabledTextButton,
    disabledContentColor = uotanColors.disabledOnTextButton
)