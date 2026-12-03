/*
 * Copyright 2025 Kyant
 * Copyright 2026 Uotan-Dev And Gurtal
 *
 * Modified by Uotan-Dev And Gurtal.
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

package com.gustate.uotan.uotan_multiplatform.ui.theme.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.util.fastCoerceIn
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.asComposeShader
import com.kyant.backdrop.isRuntimeShaderSupported
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class InteractiveHighlight(
    val animationScope: CoroutineScope,
    val position: (size: Size, offset: Offset) -> Offset = { _, offset -> offset }
) {

    private val pressProgressAnimationSpec = spring(
        dampingRatio = 0.5f,
        stiffness = 300f,
        visibilityThreshold = 0.001f
    )
    private val positionAnimationSpec = spring(
        dampingRatio = 0.5f,
        stiffness = 300f,
        visibilityThreshold = Offset.VisibilityThreshold
    )

    private val pressProgressAnimation = Animatable(
        initialValue = 0f,
        visibilityThreshold = 0.001f
    )
    private val positionAnimation = Animatable(
        initialValue = Offset.Zero,
        typeConverter = Offset.VectorConverter,
        visibilityThreshold = Offset.VisibilityThreshold
    )

    private var startPosition = Offset.Zero
    val pressProgress: Float get() = pressProgressAnimation.value
    val offset: Offset get() = positionAnimation.value - startPosition

    private val shader =
        if (isRuntimeShaderSupported()) {
            RuntimeShader(
                shaderString = """
                    uniform float2 size;
                    layout(color) uniform half4 color;
                    uniform float radius;
                    uniform float2 position;

                    half4 main(float2 coord) {
                        float dist = distance(coord, position);
                        float intensity = smoothstep(radius, radius * 0.5, dist);
                        return color * intensity;
                    }
                """
            )
        } else null

    val modifier: Modifier =
        Modifier.drawWithContent {
            val progress = pressProgressAnimation.value
            if (progress > 0f) {
                if (shader != null) {
                    drawRect(
                        color = Color.White.copy(
                            alpha = 0.08f * progress
                        ),
                        blendMode = BlendMode.Plus
                    )
                    shader.apply {
                        val position = position(size, positionAnimation.value)
                        setFloatUniform("size", size.width, size.height)
                        setColorUniform("color", Color.White.copy(0.15f * progress))
                        setFloatUniform("radius", size.minDimension * 1.5f)
                        setFloatUniform(
                            "position",
                            position.x.fastCoerceIn(0f, size.width),
                            position.y.fastCoerceIn(0f, size.height)
                        )
                    }
                    drawRect(
                        brush = ShaderBrush(shader.asComposeShader()),
                        blendMode = BlendMode.Plus
                    )
                } else {
                    drawRect(
                        Color.White.copy(alpha = 0.25f * progress),
                        blendMode = BlendMode.Plus
                    )
                }
            }
            drawContent()
        }

    val gestureModifier: Modifier =
        Modifier.pointerInput(key1 = Unit) {
            inspectDragGestures(
                onDragStart = { down ->
                    startPosition = down.position
                    animationScope.launch {
                        launch {
                            pressProgressAnimation.animateTo(
                                targetValue = 1f,
                                animationSpec = pressProgressAnimationSpec
                            )
                        }
                        launch {
                            positionAnimation.snapTo(
                                targetValue = startPosition
                            )
                        }
                    }
                },
                onDragEnd = {
                    animationScope.launch {
                        launch {
                            pressProgressAnimation.animateTo(
                                targetValue = 0f,
                                animationSpec = pressProgressAnimationSpec
                            )
                        }
                        launch {
                            positionAnimation.animateTo(
                                targetValue = startPosition,
                                animationSpec = positionAnimationSpec
                            )
                        }
                    }
                },
                onDragCancel = {
                    animationScope.launch {
                        launch {
                            pressProgressAnimation.animateTo(
                                targetValue = 0f,
                                animationSpec = pressProgressAnimationSpec
                            )
                        }
                        launch {
                            positionAnimation.animateTo(
                                targetValue = startPosition,
                                animationSpec = positionAnimationSpec
                            )
                        }
                    }
                }
            ) { change, _ ->
                animationScope.launch {
                    positionAnimation.snapTo(
                        targetValue = change.position
                    )
                }
            }
        }
}
