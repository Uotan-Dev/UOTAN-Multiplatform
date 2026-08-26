package com.gustate.uotan.uotan_multiplatform.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.gustate.uotan.uotan_multiplatform.ui.theme.blur.BaseBlurStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.blur.BlurStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.blur.IosBlurStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.blur.MaterialBlurStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.blur.UotanBlurStyles
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.ColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.rememberAnimatedColorScheme
import com.gustate.uotan.uotan_multiplatform.ui.theme.color.uotanLightColorScheme

// 创建 CompositionLocal 用于提供自定义 ColorScheme
private val LocalUotanColors = staticCompositionLocalOf { uotanLightColorScheme() }
// 创建 CompositionLocal 用于提供主题配置
private val LocalUotanThemes = staticCompositionLocalOf { UotanThemeConfig() }
// 创建 CompositionLocal 用于提供自定义 BlurStyle
private val LocalUotanBlurStyles = staticCompositionLocalOf<BaseBlurStyles> { UotanBlurStyles() }

/**
 * UOTAN Theme
 * @param themeType 强制设置主体类型
 * @param dynamicColorForce 强制设置莫奈取色
 * @param darkTheme 强制设置为深色模式
 * @param content Composable
 */
@Composable
fun UotanTheme(
    themeType: ThemeType = ThemeType.Uotan,
    dynamicColorForce: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    val colorScheme = rememberColorScheme(
        darkTheme = darkTheme,
        dynamicColorForce = dynamicColorForce
    )
    val themeConfig = UotanThemeConfig(
        isDark = darkTheme,
        isDynamicColor = dynamicColorForce,
        themeType = themeType
    )
    val blurStyles = when (themeType) {
        ThemeType.Uotan -> UotanBlurStyles()
        ThemeType.Material -> MaterialBlurStyles()
        ThemeType.Ios -> IosBlurStyles()
    }

    // 在这里主题颜色应用动画 将 targetColorScheme 转换为 animatedColorScheme
    val animatedColorScheme = rememberAnimatedColorScheme(target = colorScheme)

    CompositionLocalProvider(
        LocalUotanColors provides animatedColorScheme,
        LocalUotanThemes provides themeConfig,
        LocalUotanBlurStyles provides blurStyles
    ) {

        MaterialTheme(
            content = content
        )

    }

}

/**
 * 跨平台选择主题颜色
 * @param darkTheme 是否开启深色模式
 * @param dynamicColorForce 是否开启动态去色 (仅安卓)
 */
@Composable
expect fun rememberColorScheme(
    darkTheme: Boolean,
    dynamicColorForce: Boolean?
): ColorScheme

/**
 * 基础主题配置
 * @param isDark 是否启用深色模式
 * @param themeType 主体类型
 */
data class UotanThemeConfig(
    val isDark: Boolean = false,
    val isDynamicColor: Boolean = false,
    val themeType: ThemeType = ThemeType.Uotan
)

/**
 * 主题接口
 */
sealed interface ThemeType {

    // 主体代码
    val themeCode: Int
    val themeName: String

    // 主题实现
    object Uotan : ThemeType {
        override val themeCode = 0
        override val themeName = "Uotan"
    }
    object Material : ThemeType {
        override val themeCode = 1
        override val themeName = "Material"
    }
    object Ios : ThemeType {
        override val themeCode = 2
        override val themeName = "iOS"
    }

    /**
     * 从主题代码反序列化到主题
     */
    companion object {
        val entries = listOf(Uotan, Material, Ios)
        fun fromThemeCode(code: Int): ThemeType =
            when (code) {
                0 -> Uotan
                1 -> Material
                2 -> Ios
                else -> Uotan
            }
    }

}

// 供外部读取颜色值
val uotanColors: ColorScheme
    @Composable
    @ReadOnlyComposable
    get() = LocalUotanColors.current

// 供外部读取主题状态
val uotanThemes: UotanThemeConfig
    @Composable
    @ReadOnlyComposable
    get() = LocalUotanThemes.current

// 供外部读取模糊样式
val uotanBlurStyles: BlurStyles
    @Composable
    @ReadOnlyComposable
    get() = LocalUotanBlurStyles.current

// 供外部读取是否使用 MD3E 主题
val isMaterialTheme: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalUotanThemes.current.themeType == ThemeType.Material