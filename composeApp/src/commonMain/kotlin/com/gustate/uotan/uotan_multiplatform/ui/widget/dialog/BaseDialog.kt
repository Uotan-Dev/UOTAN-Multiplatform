package com.gustate.uotan.uotan_multiplatform.ui.widget.dialog

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.filledTonalButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.isMaterialTheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.textButtonColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanBlurStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.kyant.capsule.ContinuousRoundedRectangle
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import org.jetbrains.compose.resources.stringResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.title

// 背景圆角半径
val bkgCornerRadius = 36.dp
// 按钮圆角半径
val btnCornerRadius = 99.dp
private const val MaxDialogButtons = 3

/**
 * 基础 Dialog 实现。所有主题最多支持三个操作按钮。
 * @param title Dialog 标题
 * @param description Dialog 描述文本
 * @param buttons Dialog 操作按钮，最多三个
 * @param hazeState Dialog 背景模糊状态
 * @param onDismissRequest Dialog 被关闭时行为的回调
 * @param forceVerticalButton 是否强制纵向排列按钮
 * @param content Dialog 自定义内容
 */
@Composable
fun BaseDialog(
    title: String = stringResource(resource = Res.string.title),
    description: String? = null,
    buttons: List<DialogButtonConfig>,
    hazeState: HazeState,
    onDismissRequest: () -> Unit = {},
    forceVerticalButton: Boolean = false,
    content: (@Composable () -> Unit)? = null
) {
    require(value = buttons.size <= MaxDialogButtons) {
        "BaseDialog supports at most $MaxDialogButtons buttons"
    }
    Dialog(
        onDismissRequest = onDismissRequest
    ) {
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .clip(shape = ContinuousRoundedRectangle(size = bkgCornerRadius))
                .border(
                    width = 0.8.dp,
                    color = uotanColors.dialog.copy(alpha = 0.8f),
                    shape = ContinuousRoundedRectangle(size = bkgCornerRadius)
                )
                .hazeBlur(
                    input = HazeInput.Sources(state = hazeState),
                    style = uotanBlurStyles.dialogBlurStyle()
                )
                .fillMaxWidth(),
            colors = CardColors(
                containerColor = Color.Transparent,
                contentColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = Color.Transparent
            )
        ) {
            Text(
                text = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 26.dp, end = 26.dp, top = 24.dp),
                color = uotanColors.onBackgroundPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.W600
            )
            description?.let { description ->
                Text(
                    text = description,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 26.dp, end = 26.dp, top = 10.dp),
                    color = uotanColors.onBackgroundSecondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W400
                )
            }
            content?.let { content ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 26.dp, end = 26.dp, top = 10.dp),
                ) {
                    content()
                }
            }
            if (isMaterialTheme) {
                MaterialDialogButtons(
                    buttons = buttons,
                    forceVertical = forceVerticalButton
                )
            } else {
                UotanDialogButtons(
                    buttons = buttons,
                    forceVertical = forceVerticalButton
                )
            }
        }
    }
}

/**
 * Material 3 Dialog 按钮布局：按钮紧凑排列并在尾部对齐。
 * @param buttons Dialog 操作按钮
 * @param forceVertical 是否强制纵向排列按钮
 */
@Composable
private fun MaterialDialogButtons(
    buttons: List<DialogButtonConfig>,
    forceVertical: Boolean
) {
    val modifier = Modifier
        .fillMaxWidth()
        .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 16.dp)
    if (forceVertical) {
        Column(modifier = modifier, horizontalAlignment = Alignment.End) {
            buttons.forEachIndexed { index, button ->
                DialogButton(
                    text = button.text,
                    colors = textButtonColors(),
                    onClick = button.onClick
                )
                if (index < buttons.lastIndex)
                    Spacer(Modifier.height(8.dp))
            }
        }
    } else {
        Row(modifier = modifier, horizontalArrangement = Arrangement.End) {
            buttons.forEachIndexed { index, button ->
                DialogButton(
                    text = button.text,
                    colors = textButtonColors(),
                    onClick = button.onClick
                )
                if (index < buttons.lastIndex)
                    Spacer(Modifier.width(8.dp))
            }
        }
    }
}

/**
 * UOTAN iOS 按钮布局
 * 两个按钮一行，第三个按钮单独占一行。
 * @param buttons Dialog 操作按钮
 * @param forceVertical 是否强制纵向排列按钮
 */
@Composable
private fun UotanDialogButtons(
    buttons: List<DialogButtonConfig>,
    forceVertical: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 16.dp)
    ) {
        if (forceVertical) {
            items(count = buttons.size) { index ->
                DialogButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = buttons[index].text,
                    colors = if (index == buttons.lastIndex) {
                        filledButtonColors()
                    } else filledTonalButtonColors(),
                    onClick = buttons[index].onClick
                )
                if (index < buttons.lastIndex)
                    Spacer(Modifier.height(8.dp))
            }
        } else {
            items(count = (buttons.size + 1) / 2) { rowIndex ->
                val firstIndex = rowIndex * 2
                val secondIndex = firstIndex + 1
                val hasSecondButton = secondIndex < buttons.size
                Row(Modifier.fillMaxWidth()) {
                    DialogButton(
                        modifier = if (hasSecondButton) {
                            Modifier.weight(1f)
                        } else Modifier.fillMaxWidth(),
                        text = buttons[firstIndex].text,
                        colors = if (firstIndex == buttons.lastIndex) {
                            filledButtonColors()
                        } else filledTonalButtonColors(),
                        onClick = buttons[firstIndex].onClick
                    )
                    if (hasSecondButton) {
                        Spacer(Modifier.width(8.dp))
                        DialogButton(
                            modifier = Modifier.weight(1f),
                            text = buttons[secondIndex].text,
                            colors = if (secondIndex == buttons.lastIndex) {
                                filledButtonColors()
                            } else filledTonalButtonColors(),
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
 * @param icon 按钮图标
 * @param colors 按钮颜色配置 [ButtonColors] 实例
 * @param isTintIcon 是否对图标进行着色
 * @param onClick 按钮点击时行为的回调
 */
@Composable
private fun DialogButton(
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    text: String,
    colors: ButtonColors,
    isTintIcon: Boolean = true,
    onClick: () -> Unit = {},
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = colors,
        shape = ContinuousRoundedRectangle(
            size = btnCornerRadius
        )
    ) {
        Text(
            text = text,
            fontSize = 14.sp
        )
    }
}

/**
 * Dialog 按钮配置信息
 * @param text 按钮文本
 * @param icon 按钮图标
 * @param isTintIcon 是否对图标进行着色
 * @param onClick 按钮点击时行为的回调
 */
data class DialogButtonConfig(
    val text: String,
    val icon: Painter? = null,
    val isTintIcon: Boolean = true,
    val onClick: () -> Unit = {}
)