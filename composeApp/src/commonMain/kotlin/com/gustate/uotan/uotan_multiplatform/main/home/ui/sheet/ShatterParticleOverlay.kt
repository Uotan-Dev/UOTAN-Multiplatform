/**
 * Copyright 2026 Gurtal(Zhuangzhi Meng) And Uotan-Dev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.gustate.uotan.uotan_multiplatform.main.home.ui.sheet

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * 单个碎裂小球粒子的物理快照与参数
 * @property startX 出生点 X 坐标 (px)
 * @property startY 出生点 Y 坐标 (px)
 * @property vx 初始水平扩散速度 (px/s)
 * @property vy 初始垂直扩散速度 (px/s)
 * @property drag 空气阻尼系数 (决定先快后慢的散开手感)
 * @property gravity 轻度重力加速度 (px/s^2)
 * @property baseRadius 基础球体半径 (px)
 * @property color 球体主色
 * @property highlightAlpha 球面微高光透明度
 * @property lifetimeSeconds 总生命周期 (秒)
 */
internal class ShatterSphere(
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val drag: Float,
    val gravity: Float,
    val baseRadius: Float,
    val color: Color,
    val highlightAlpha: Float,
    val lifetimeSeconds: Float
) {
    // 粒子已经过的时间 (秒)
    var elapsedSeconds: Float = 0f
}

/**
 * MIUI 应用卸载风格的碎裂小球粒子控制器
 * 支持在任意矩形区域触发一组向外扩散消散的小球特效, 并允许多个删除粒子同时并发播放
 */
@Stable
class ShatterParticleController {

    private val activeSpheres = mutableListOf<ShatterSphere>()

    /** 当前是否存在活跃粒子 (用于按需启停帧循环, 空闲时零开销) */
    internal var hasActiveSpheres by mutableStateOf(value = false)
        private set

    /** 每帧递增的绘制触发器, 仅在 Canvas 绘制阶段读取, 不引发 Composable 重组 */
    internal var frameTick by mutableLongStateOf(value = 0L)
        private set

    /**
     * 在指定矩形边界处生成一组碎裂小球并向外放射扩散
     * @param bounds 被删除版块在浮层坐标系下的矩形区域 (px)
     * @param palette 小球调色板 (将随机采样并辅以柔和亮度变化)
     * @param density 当前屏幕密度, 用于换算粒子半径与扩散速度
     */
    fun trigger(
        bounds: Rect,
        palette: List<Color>,
        density: Density
    ) {
        if (bounds.isEmpty || palette.isEmpty()) return

        val cols = 9
        val rows = 4
        val cellWidth = bounds.width / cols
        val cellHeight = bounds.height / rows
        val center = bounds.center
        val maxDist = hypot(bounds.width * 0.5f, bounds.height * 0.5f).coerceAtLeast(1f)

        val minRadiusPx = with(receiver = density) { 2.1.dp.toPx() }
        val maxRadiusPx = with(receiver = density) { 5.4.dp.toPx() }
        val minSpeedPx = with(receiver = density) { 95.dp.toPx() }
        val maxSpeedPx = with(receiver = density) { 275.dp.toPx() }
        val gravityPx = with(receiver = density) { 140.dp.toPx() }

        // 按网格加随机抖动布点, 让整块芯片均匀碎裂为小球云
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val jitterX = (Random.nextFloat() - 0.5f) * cellWidth * 0.85f
                val jitterY = (Random.nextFloat() - 0.5f) * cellHeight * 0.85f
                val px = bounds.left + (col + 0.5f) * cellWidth + jitterX
                val py = bounds.top + (row + 0.5f) * cellHeight + jitterY

                val dx = px - center.x
                val dy = py - center.y
                val distRatio = (hypot(dx, dy) / maxDist).coerceIn(0f, 1f)

                // 外圈粒子以更快初速度向外炸散, 中心粒子附带随机角度扩散与轻微上浮
                val baseAngle = if (hypot(dx, dy) > 1f) {
                    atan2(dy, dx).toDouble()
                } else {
                    Random.nextDouble(0.0, 2.0 * PI)
                }
                val angle = baseAngle + Random.nextDouble(-0.42, 0.42)
                val speed = (minSpeedPx + (maxSpeedPx - minSpeedPx) * (0.35f + 0.65f * distRatio)) *
                    (0.78f + Random.nextFloat() * 0.44f)
                val upwardKick = with(receiver = density) { -28.dp.toPx() } *
                    (0.4f + Random.nextFloat() * 0.6f)

                val radius = minRadiusPx + (maxRadiusPx - minRadiusPx) *
                    (0.25f + Random.nextFloat() * 0.75f)
                val baseColor = palette[Random.nextInt(palette.size)]
                val drag = 3.2f + Random.nextFloat() * 1.8f
                val lifetime = 0.46f + Random.nextFloat() * 0.24f

                activeSpheres.add(
                    element = ShatterSphere(
                        startX = px,
                        startY = py,
                        vx = (cos(angle) * speed).toFloat(),
                        vy = (sin(angle) * speed).toFloat() + upwardKick,
                        drag = drag,
                        gravity = gravityPx * (0.65f + Random.nextFloat() * 0.7f),
                        baseRadius = radius,
                        color = baseColor,
                        highlightAlpha = if (radius > (minRadiusPx + maxRadiusPx) * 0.5f) 0.45f else 0.22f,
                        lifetimeSeconds = lifetime
                    )
                )
            }
        }

        hasActiveSpheres = activeSpheres.isNotEmpty()
        frameTick++
    }

    /**
     * 推进所有活跃小球粒子一帧并清理生命周期结束的粒子
     * @param deltaSeconds 与上一帧的时间间隔 (秒)
     */
    internal fun step(deltaSeconds: Float) {
        if (activeSpheres.isEmpty()) {
            hasActiveSpheres = false
            return
        }
        val dt = deltaSeconds.coerceIn(0f, 0.05f)
        val iterator = activeSpheres.iterator()
        while (iterator.hasNext()) {
            val sphere = iterator.next()
            sphere.elapsedSeconds += dt
            if (sphere.elapsedSeconds >= sphere.lifetimeSeconds) {
                iterator.remove()
            }
        }
        hasActiveSpheres = activeSpheres.isNotEmpty()
        frameTick++
    }

    /**
     * 遍历当前存活的所有小球粒子
     * @param block 粒子渲染回调
     */
    internal fun forEachSphere(block: (ShatterSphere) -> Unit) {
        for (i in activeSpheres.indices) {
            block(activeSpheres[i])
        }
    }
}

/**
 * 记住并创建一个 [ShatterParticleController] 实例
 * @return 跨重组稳定的粒子控制器
 */
@Composable
fun rememberShatterParticleController(): ShatterParticleController =
    remember { ShatterParticleController() }

/**
 * 渲染碎裂小球扩散特效的顶层无交互画布
 * 仅在存在活跃粒子时运行 [withFrameNanos] 帧驱动循环, 空闲时零渲染消耗
 * @param controller 粒子控制器
 * @param modifier 作用于画布的修饰符
 */
@Composable
fun ShatterParticleOverlay(
    controller: ShatterParticleController,
    modifier: Modifier = Modifier
) {
    val active = controller.hasActiveSpheres

    LaunchedEffect(key1 = active) {
        if (!active) return@LaunchedEffect
        var lastFrameNanos = 0L
        while (controller.hasActiveSpheres) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSeconds = (frameNanos - lastFrameNanos) / 1_000_000_000f
                    controller.step(deltaSeconds = deltaSeconds)
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    if (!active) return

    Canvas(modifier = modifier.fillMaxSize()) {
        // 读取 frameTick 以订阅每帧重绘 (不触发 Composable 重组)
        @Suppress("UNUSED_VARIABLE")
        val tick = controller.frameTick

        controller.forEachSphere { sphere ->
            val t = sphere.elapsedSeconds
            val progress = (t / sphere.lifetimeSeconds).coerceIn(0f, 1f)

            // 指数空气阻尼解析积分位移: x(t) = x0 + vx * (1 - e^(-k*t)) / k
            val dragFactor = (1f - exp(-sphere.drag * t)) / sphere.drag
            val cx = sphere.startX + sphere.vx * dragFactor
            val cy = sphere.startY + sphere.vy * dragFactor + 0.5f * sphere.gravity * t * t

            // 前 14% 轻微弹胀, 后段丝滑收缩至 0 模拟 MIUI 碎裂球消散
            val scale = if (progress < 0.14f) {
                1f + 0.18f * (progress / 0.14f)
            } else {
                val shrink = (progress - 0.14f) / 0.86f
                (1.18f * (1f - shrink * shrink)).coerceAtLeast(0f)
            }
            val alpha = if (progress < 0.25f) {
                1f
            } else {
                val fade = (progress - 0.25f) / 0.75f
                (1f - fade * fade).coerceIn(0f, 1f)
            }

            val radius = sphere.baseRadius * scale
            if (radius > 0.3f && alpha > 0.01f) {
                val center = Offset(x = cx, y = cy)
                drawCircle(
                    color = sphere.color.copy(alpha = sphere.color.alpha * alpha),
                    radius = radius,
                    center = center
                )
                // 左上方微弱镜面高光点, 强化立体小球质感
                drawCircle(
                    color = Color.White.copy(alpha = sphere.highlightAlpha * alpha),
                    radius = radius * 0.34f,
                    center = Offset(
                        x = cx - radius * 0.28f,
                        y = cy - radius * 0.28f
                    )
                )
            }
        }
    }
}
