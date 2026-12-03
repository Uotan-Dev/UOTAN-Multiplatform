package com.gustate.uotan.uotan_multiplatform.ui.widget.dialog

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType

/**
 * Dialog 按钮布局策略。
 * 布局差异是 Dialog 唯一的结构性差异，用枚举承载。
 */
enum class DialogButtonLayout {
    /** Material 3：紧凑排列、尾部对齐的 text button */
    Material,

    /** UOTAN / iOS：整宽的 filled / tonal button，两个一行，第三个独占一行 */
    Uotan,
}

/**
 * 各主题的 Dialog 规格。
 * 新增主题时只需在此补充一份 [DialogSpec]。
 */
val ThemeType.dialogSpec: DialogSpec
    get() = when (this) {
        ThemeType.Uotan -> DialogSpec(
            panelVerticalPadding = 24.dp,
            panelHorizontalPadding = 24.dp,
            cornerRadius = 32.dp,
            primarySpace = 8.dp,
            secondarySpace = 16.dp,
            titleHorizontalPadding = 12.dp,
            titleTopPadding = 0.dp,
            titleFontSize = 18.sp,
            titleFontWeight = FontWeight.Medium,
            titleLineHeight = 26.sp,
            titleTextAlign = TextAlign.Center,
            descriptionHorizontalPadding = 4.dp,
            descriptionFontSize = 16.sp,
            descriptionFontWeight = FontWeight.Normal,
            descriptionLineHeight = 25.5.sp,
            descriptionTextAlign = TextAlign.Justify,
            buttonLayout = DialogButtonLayout.Uotan,
            buttonHeight = 50.dp,
            buttonSpacing = 12.dp,
            buttonCornerRadius = 16.dp,
            buttonFontSize = 17.sp,
            buttonFontWeight = FontWeight.Medium
        )

        ThemeType.Ios -> DialogSpec(
            panelVerticalPadding = 14.dp,
            panelHorizontalPadding = 14.dp,
            cornerRadius = 34.dp,
            primarySpace = 24.dp,
            secondarySpace = 10.dp,
            titleHorizontalPadding = 8.dp,
            titleTopPadding = 8.dp,
            titleFontSize = 17.sp,
            titleFontWeight = FontWeight.SemiBold,
            titleLineHeight = 22.sp,
            titleTextAlign = TextAlign.Justify,
            descriptionHorizontalPadding = 8.dp,
            descriptionFontSize = 17.sp,
            descriptionFontWeight = FontWeight.Normal,
            descriptionLineHeight = 22.sp,
            descriptionTextAlign = TextAlign.Justify,
            buttonLayout = DialogButtonLayout.Uotan,
            buttonHeight = 48.dp,
            buttonSpacing = 8.dp,
            buttonCornerRadius = 99.dp,
            buttonFontSize = 17.sp,
            buttonFontWeight = FontWeight.SemiBold
        )

        ThemeType.Material -> DialogSpec(
            panelVerticalPadding = 24.dp,
            panelHorizontalPadding = 24.dp,
            cornerRadius = 28.dp,
            primarySpace = 24.dp,
            secondarySpace = 16.dp,
            titleHorizontalPadding = 0.dp,
            titleTopPadding = 0.dp,
            titleFontSize = 24.sp,
            titleFontWeight = FontWeight.Normal,
            titleLineHeight = 32.sp,
            titleTextAlign = TextAlign.Justify,
            descriptionHorizontalPadding = 0.dp,
            descriptionFontSize = 14.sp,
            descriptionFontWeight = FontWeight.Normal,
            descriptionLineHeight = 20.sp,
            descriptionTextAlign = TextAlign.Justify,
            buttonLayout = DialogButtonLayout.Material,
            buttonHeight = 40.dp,
            buttonSpacing = 8.dp,
            buttonCornerRadius = 99.dp,
            buttonFontSize = 14.sp,
            buttonFontWeight = FontWeight.Medium
        )
    }

/**
 * Dialog 主题规格
 * 三个主题的 Dialog 结构高度一致，差异仅在于数值以及按钮布局策略
 * 将所有差异归一为一份数据, 以便管理与维护
 */
data class DialogSpec(
    val panelVerticalPadding: Dp,
    val panelHorizontalPadding: Dp,
    val cornerRadius: Dp,
    val primarySpace: Dp,
    val secondarySpace: Dp,
    val titleHorizontalPadding: Dp,
    val titleTopPadding: Dp,
    val titleFontSize: TextUnit,
    val titleFontWeight: FontWeight,
    val titleLineHeight: TextUnit,
    val titleTextAlign: TextAlign,
    val descriptionHorizontalPadding: Dp,
    val descriptionFontSize: TextUnit,
    val descriptionFontWeight: FontWeight,
    val descriptionLineHeight: TextUnit,
    val descriptionTextAlign: TextAlign,
    val buttonLayout: DialogButtonLayout,
    val buttonHeight: Dp,
    val buttonSpacing: Dp,
    val buttonCornerRadius: Dp,
    val buttonFontSize: TextUnit,
    val buttonFontWeight: FontWeight
)
