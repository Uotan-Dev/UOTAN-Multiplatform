package com.gustate.uotan.uotan_multiplatform.utils

import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter

/**
 * 创建一个包装后的 [Painter]
 * 可覆盖原 Painter 的 [alpha]、[colorFilter] 或绘制逻辑 [onDraw]
 * 常用于 Coil 的 [coil3.compose.AsyncImage] / [coil3.compose.AsyncImagePainter] 中
 *
 * 对 placeholder、error、fallback 进行着色、调整透明度或自定义绘制
 *
 * 来源: [Coil 官方](https://gist.github.com/colinrtwhite/c2966e0b8584b4cdf0a5b05786b20ae1)
 *
 * @param painter 被包装的原始 Painter
 * @param alpha 透明度 默认 [DefaultAlpha]
 * @param colorFilter 颜色过滤器 用于着色 例如 [ColorFilter.tint]
 * @param onDraw 自定义绘制逻辑，默认直接绘制被包装的 Painter
 * @return 包装后的新 Painter
 */
fun forwardingPainter(
    painter: Painter,
    alpha: Float = DefaultAlpha,
    colorFilter: ColorFilter? = null,
    onDraw: DrawScope.(ForwardingDrawInfo) -> Unit = DefaultOnDraw,
): Painter = ForwardingPainter(painter, alpha, colorFilter, onDraw)

/**
 * 自定义绘制信息
 *
 * @property painter 被包装的原始 Painter
 * @property alpha 当前透明度
 * @property colorFilter 当前颜色过滤器
 */
data class ForwardingDrawInfo(
    val painter: Painter,
    val alpha: Float,
    val colorFilter: ColorFilter?,
)

/**
 * 内部实现: 包装另一个 Painter
 * 并允许覆盖其 alpha、colorFilter 以及绘制行为
 *
 * @property painter 被包装的原始 Painter
 * @property alpha 透明度
 * @property colorFilter 颜色过滤器 用于着色 例如 [ColorFilter.tint]
 * @property onDraw 自定义绘制逻辑，默认直接绘制被包装的 Painter
 * @return 包装后的新 Painter
 */
private class ForwardingPainter(
    private val painter: Painter,
    private var alpha: Float,
    private var colorFilter: ColorFilter?,
    private val onDraw: DrawScope.(ForwardingDrawInfo) -> Unit,
) : Painter() {

    private var info = newInfo()

    override val intrinsicSize get() = painter.intrinsicSize

    override fun applyAlpha(alpha: Float): Boolean {
        if (alpha != DefaultAlpha) {
            this.alpha = alpha
            this.info = newInfo()
        }
        return true
    }

    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean {
        if (colorFilter != null) {
            this.colorFilter = colorFilter
            this.info = newInfo()
        }
        return true
    }

    override fun DrawScope.onDraw() = onDraw(info)

    private fun newInfo() = ForwardingDrawInfo(
        painter = painter,
        alpha = alpha,
        colorFilter = colorFilter
    )
}

/**
 * 默认绘制逻辑
 * 直接使用当前 alpha 和 colorFilter 绘制被包装的 Painter
 */
private val DefaultOnDraw: DrawScope.(ForwardingDrawInfo) -> Unit = { info ->
    with(receiver = info.painter) {
        draw(
            size = size,
            alpha = info.alpha,
            colorFilter = info.colorFilter
        )
    }
}