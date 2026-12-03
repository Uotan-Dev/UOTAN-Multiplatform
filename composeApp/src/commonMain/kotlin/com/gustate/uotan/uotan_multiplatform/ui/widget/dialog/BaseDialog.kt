package com.gustate.uotan.uotan_multiplatform.ui.widget.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.ShadingContext
import com.gustate.uotan.uotan_multiplatform.ui.theme.shading.model.shading
import com.gustate.uotan.uotan_multiplatform.ui.theme.textButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.elevatedButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanShadingStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.kyant.capsule.ContinuousRoundedRectangle
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.title

private const val MaxDialogButtons = 3

/**
 * 基础 Dialog 实现。所有主题最多支持三个操作按钮。
 * 三个主题的 Dialog 结构一致，主题差异（间距 / 圆角 / 字号 / 布局策略等）
 * 由 [ThemeType.dialogSpec] 统一提供。
 * @param title Dialog 标题
 * @param description Dialog 描述文本
 * @param buttons Dialog 操作按钮，最多三个
 * @param shadingContext Dialog 背景光影采样上下文
 * @param onDismissRequest Dialog 被关闭时行为的回调
 * @param forceVerticalButton 是否强制纵向排列按钮, 主题为 Material 时不可用
 * @param content Dialog 自定义内容
 */
@Composable
fun BaseDialog(
    title: String = stringResource(resource = Res.string.title),
    description: String? = null,
    buttons: List<DialogButtonConfig>,
    shadingContext: ShadingContext,
    onDismissRequest: () -> Unit = {},
    forceVerticalButton: Boolean = false,
    content: (@Composable () -> Unit)? = null
) {
    require(value = buttons.size <= MaxDialogButtons) {
        "BaseDialog supports at most $MaxDialogButtons buttons"
    }

    // 主题差异统一来自规格表
    val spec = uotanThemes.themeType.dialogSpec

    Popup(
        popupPositionProvider = FullScreenPositionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            clippingEnabled = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = onDismissRequest
                )
                .drawWithContent {
                    drawRect(color = Color.Black.copy(alpha = 0.32f))
                    drawContent()
                }
        ) {
            Card(
                modifier = Modifier
                    .align(alignment = Alignment.Center)
                    .padding(horizontal = 48.dp)
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClick = {}
                    )
                    .shading(
                        style = uotanShadingStyles.dialogShading(
                            context = shadingContext
                        ),
                        shape = ContinuousRoundedRectangle(
                            size = spec.cornerRadius
                        )
                    )
                    .fillMaxWidth()
                    .padding(
                        vertical = spec.panelVerticalPadding,
                        horizontal = spec.panelHorizontalPadding
                    ),
                colors = CardColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    disabledContentColor = Color.Transparent
                )
            ) {
                Text(
                    modifier = Modifier
                        .padding(horizontal = spec.titleHorizontalPadding)
                        .padding(top = spec.titleTopPadding)
                        .fillMaxWidth(),
                    text = title,
                    color = uotanColors.onDialogPrimary,
                    textAlign = spec.titleTextAlign,
                    fontSize = spec.titleFontSize,
                    fontWeight = spec.titleFontWeight,
                    lineHeight = spec.titleLineHeight
                )
                description?.let { description ->
                    Text(
                        modifier = Modifier
                            .padding(top = spec.secondarySpace)
                            .padding(horizontal = spec.descriptionHorizontalPadding)
                            .fillMaxWidth(),
                        text = description,
                        color = uotanColors.onBackgroundSecondary,
                        textAlign = spec.descriptionTextAlign,
                        fontSize = spec.descriptionFontSize,
                        fontWeight = spec.descriptionFontWeight,
                        lineHeight = spec.descriptionLineHeight
                    )
                }
                content?.let { content ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = spec.secondarySpace),
                    ) {
                        content()
                    }
                }
                DialogButtons(
                    spec = spec,
                    buttons = buttons,
                    layout = spec.buttonLayout,
                    forceVertical = forceVerticalButton
                )
            }
        }
    }
}

/**
 * 铺满全屏的 [PopupPositionProvider]
 * Popup 默认定位到父组件, 这里固定 offset = (0, 0) 让遮罩层覆盖整个窗口
 * @see PopupPositionProvider
 */
private object FullScreenPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset = IntOffset.Zero
}

/**
 * 按钮布局分发入口
 * 这是 Dialog 唯一必要的结构分叉, 由 [DialogButtonLayout] 驱动
 */
@Composable
private fun DialogButtons(
    spec: DialogSpec,
    buttons: List<DialogButtonConfig>,
    layout: DialogButtonLayout,
    forceVertical: Boolean
) {
    when (layout) {
        DialogButtonLayout.Material -> MaterialDialogButtons(
            spec = spec,
            buttons = buttons
        )
        DialogButtonLayout.Uotan -> UotanDialogButtons(
            spec = spec,
            buttons = buttons,
            forceVertical = forceVertical
        )
    }
}

/**
 * Material 3 Dialog 按钮布局: 按钮紧凑排列并在尾部对齐
 * 从设计原则上讲他天然不支持完全纵向排列
 * @param buttons Dialog 操作按钮
 */
@Composable
private fun MaterialDialogButtons(
    spec: DialogSpec,
    buttons: List<DialogButtonConfig>
) {
    val modifier = Modifier
        .padding(top = spec.primarySpace)
        .fillMaxWidth()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.End
    ) {
        buttons.forEachIndexed { index, button ->
            DialogButton(
                text = button.text,
                icon = button.icon,
                isTintIcon = button.isTintIcon,
                spec = spec,
                colors = textButtonColors(),
                onClick = button.onClick
            )
            if (index < buttons.lastIndex)
                Spacer(Modifier.width(8.dp))
        }
    }
}

/**
 * UOTAN iOS 按钮布局
 * 两个按钮一行, 第三个按钮单独占一行
 * @param buttons Dialog 操作按钮
 * @param forceVertical 是否强制纵向排列按钮
 */
@Composable
private fun UotanDialogButtons(
    spec: DialogSpec,
    buttons: List<DialogButtonConfig>,
    forceVertical: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .padding(top = spec.primarySpace)
            .fillMaxWidth()
    ) {
        if (forceVertical) {
            items(count = buttons.size) { index ->
                DialogButton(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = buttons[index].text,
                    icon = buttons[index].icon,
                    isTintIcon = buttons[index].isTintIcon,
                    spec = spec,
                    colors = buttons[index].colors ?: elevatedButtonColors(),
                    onClick = buttons[index].onClick
                )
                if (index < buttons.lastIndex)
                    Spacer(
                        modifier = Modifier
                            .height(height = 8.dp)
                    )
            }
        } else {
            items(count = (buttons.size + 1) / 2) { rowIndex ->
                val firstIndex = rowIndex * 2
                val secondIndex = firstIndex + 1
                val hasSecondButton = secondIndex < buttons.size
                Row(Modifier.fillMaxWidth()) {
                    DialogButton(
                        modifier = if (hasSecondButton) {
                            Modifier
                                .weight(weight = 1f)
                        } else Modifier.fillMaxWidth(),
                        text = buttons[firstIndex].text,
                        icon = buttons[firstIndex].icon,
                        isTintIcon = buttons[firstIndex].isTintIcon,
                        spec = spec,
                        colors = buttons[firstIndex].colors ?: elevatedButtonColors(),
                        onClick = buttons[firstIndex].onClick
                    )
                    if (hasSecondButton) {
                        Spacer(Modifier.width(8.dp))
                        DialogButton(
                            modifier = Modifier
                                .weight(weight = 1f),
                            text = buttons[secondIndex].text,
                            icon = buttons[secondIndex].icon,
                            isTintIcon = buttons[secondIndex].isTintIcon,
                            spec = spec,
                            colors = buttons[secondIndex].colors ?: elevatedButtonColors(),
                            onClick = buttons[secondIndex].onClick
                        )
                    }
                }
                if (rowIndex < (buttons.size + 1) / 2 - 1)
                    Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/**
 * Dialog 按钮实现
 * @param modifier 样式配置
 * @param text 按钮文本
 * @param icon 按钮图标，可为空
 * @param isTintIcon 是否对图标进行着色
 * @param colors 按钮颜色配置 [ButtonColors] 实例
 * @param onClick 按钮点击时行为的回调
 */
@Composable
private fun DialogButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: Painter? = null,
    isTintIcon: Boolean = true,
    spec: DialogSpec,
    colors: ButtonColors,
    onClick: () -> Unit = {},
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(height = spec.buttonHeight),
        colors = colors,
        shape = ContinuousRoundedRectangle(
            size = spec.buttonCornerRadius
        )
    ) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = if (isTintIcon) LocalContentColor.current else Color.Unspecified,
                modifier = Modifier.size(18.dp)
            )
            Spacer(
                modifier = Modifier
                    .width(width = 6.dp)
            )
        }
        Text(
            text = text,
            fontSize = spec.buttonFontSize,
            fontWeight = spec.buttonFontWeight
        )
    }
}

/**
 * Dialog 按钮配置信息
 * @param text 按钮文本
 * @param icon 按钮图标，可为空
 * @param isTintIcon 是否对图标进行着色
 * @param onClick 按钮点击时行为的回调
 */
data class DialogButtonConfig(
    val text: String,
    val colors: ButtonColors? = null,
    val icon: Painter? = null,
    val isTintIcon: Boolean = true,
    val onClick: () -> Unit = {}
)
