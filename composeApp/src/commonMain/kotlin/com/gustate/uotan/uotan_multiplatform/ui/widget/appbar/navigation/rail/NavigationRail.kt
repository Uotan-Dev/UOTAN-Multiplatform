package com.gustate.uotan.uotan_multiplatform.ui.widget.appbar.navigation.rail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.gustate.uotan.uotan_multiplatform.ui.theme.ThemeType
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanThemes
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.capsule.ContinuousRoundedRectangle

/**
 * 根据主题绘制侧边导航。
 *
 * - Material（MD3E）：使用依赖自带的 [WideNavigationRail]，折叠/展开尺寸、布局与动画均遵循
 *   Material 3 Expressive 规范（折叠约 88dp、展开 280dp、3–7 个目的地、药丸形选中指示器）。
 * - iOS：采用 Apple HIG 的 sidebar 指导实现 iPadOS 式侧栏，背景用 Kyant0/AndroidLiquidGlass
 *   的 [drawBackdrop] 叠加 vibrancy/blur/lens 做出 iOS 26 Liquid Glass 质感。Apple 未给出
 *   NavigationRail 的精确尺寸表，宽度 280dp、圆角 24dp、外边距 12dp 属于项目参数而非 Apple token。
 * - Uotan：使用品牌实色卡片，保证对比度。
 *
 * @param modifier 应用于侧栏的 [Modifier]
 * @param expanded 是否展开（仅 Material 折叠/展开有效）
 * @param primaryActionContent 侧栏头部的主要操作内容
 * @param verticalArrangement 侧栏内部导航项的垂直排列方式
 * @param backdrop 供 iOS 液态玻璃采样背景的 [Backdrop]
 * @param content 侧栏内部的导航项内容
 */
@Composable
fun NavigationRail(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    primaryActionContent: @Composable () -> Unit = {},
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    backdrop: Backdrop = rememberLayerBackdrop(),
    content: @Composable () -> Unit
) {
    val safeInsets = WindowInsets.safeDrawing.only(
        sides = WindowInsetsSides.Start + WindowInsetsSides.Vertical
    )
    when (uotanThemes.themeType) {
        ThemeType.Material -> {
            val state = rememberWideNavigationRailState(
                initialValue = if (expanded) WideNavigationRailValue.Expanded
                    else WideNavigationRailValue.Collapsed
            )
            // initialValue 只在首次组合生效，窗口后续变化需更新同一个状态。
            LaunchedEffect(key1 = expanded) {
                if (expanded) state.expand() else state.collapse()
            }
            WideNavigationRail(
                modifier = modifier,
                state = state,
                header = primaryActionContent,
                windowInsets = safeInsets,
                arrangement = verticalArrangement,
                colors = WideNavigationRailDefaults.colors(
                    containerColor = uotanColors.background,
                    contentColor = uotanColors.onBackgroundPrimary
                ),
                content = content
            )
        }
        ThemeType.Ios -> {
            IosLiquidGlassSidebar(
                modifier = modifier,
                safeInsets = safeInsets,
                backdrop = backdrop,
                primaryActionContent = primaryActionContent,
                content = content
            )
        }
        ThemeType.Uotan -> {
            Column(
                modifier = modifier
                    .fillMaxHeight()
                    .windowInsetsPadding(insets = safeInsets)
                    .width(width = SidebarWidth)
                    .padding(all = 12.dp)
                    .clip(shape = ContinuousRoundedRectangle(size = 20.dp))
                    .background(color = uotanColors.card)
                    .verticalScroll(state = rememberScrollState())
                    .padding(all = 12.dp)
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(space = 4.dp)
            ) {
                primaryActionContent()
                content()
            }
        }
    }
}

/**
 * 绘制 iOS 26 Liquid Glass 风格侧栏：悬浮圆角面板叠加液态玻璃背景
 *
 * @param modifier 应用于侧栏的 [Modifier]
 * @param safeInsets 需要避让的系统安全边距
 * @param backdrop 采样背景的 [Backdrop]
 * @param primaryActionContent 侧栏头部的主要操作内容
 * @param content 侧栏内部的导航项内容
 */
@Composable
private fun IosLiquidGlassSidebar(
    modifier: Modifier,
    safeInsets: WindowInsets,
    backdrop: Backdrop,
    primaryActionContent: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    // 在组合作用域提前读取主题色，供非组合的 DrawScope 回调使用
    val containerColor = uotanColors.card.copy(alpha = 0.4f)
    Column(
        modifier = modifier
            .fillMaxHeight()
            .windowInsetsPadding(insets = safeInsets)
            .width(width = SidebarWidth)
            .padding(all = 12.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { ContinuousRoundedRectangle(size = 24.dp) },
                effects = {
                    vibrancy()
                    blur(8f.dp.toPx())
                    lens(24f.dp.toPx(), 24f.dp.toPx())
                },
                onDrawSurface = { drawRect(color = containerColor) }
            )
            .clip(shape = ContinuousRoundedRectangle(size = 24.dp))
            .verticalScroll(state = rememberScrollState())
            .padding(all = 12.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(space = 4.dp)
    ) {
        primaryActionContent()
        content()
    }
}

private val SidebarWidth = 280.dp
