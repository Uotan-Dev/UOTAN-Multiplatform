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

/**
 * 获取 Dialog 主按钮 (高强调) 的颜色配置
 * @return Dialog Primary Button 的颜色配置
 */
@Composable
fun dialogButtonPrimaryColors() = ButtonColors(
    containerColor = uotanColors.dialogButtonPrimary,
    contentColor = uotanColors.onDialogButtonPrimary,
    disabledContainerColor = uotanColors.disabledDialogButtonPrimary,
    disabledContentColor = uotanColors.disabledOnDialogButtonPrimary
)

/**
 * 获取 Dialog 次按钮 (中强调) 的颜色配置
 * @return Dialog Secondary Button 的颜色配置
 */
@Composable
fun dialogButtonSecondaryColors() = ButtonColors(
    containerColor = uotanColors.dialogButtonSecondary,
    contentColor = uotanColors.onDialogButtonSecondary,
    disabledContainerColor = uotanColors.disabledDialogButtonSecondary,
    disabledContentColor = uotanColors.disabledOnDialogButtonSecondary
)

/**
 * 获取 Dialog 破坏性按钮的颜色配置
 * @return Dialog Destructive Button 的颜色配置
 */
@Composable
fun dialogButtonDestructiveColors() = ButtonColors(
    containerColor = uotanColors.dialogButtonDestructive,
    contentColor = uotanColors.onDialogButtonDestructive,
    disabledContainerColor = uotanColors.disabledDialogButtonDestructive,
    disabledContentColor = uotanColors.disabledOnDialogButtonDestructive
)