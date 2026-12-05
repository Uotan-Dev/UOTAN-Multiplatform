package com.gustate.uotan.uotan_multiplatform.ui.widget.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import org.jetbrains.compose.resources.imageResource
import uotan_multiplatform.composeapp.generated.resources.Res
import uotan_multiplatform.composeapp.generated.resources.sprite_sheet_emojione

/**
 * 获取 iOS 平台下的表情雪碧图 [ImageBitmap]
 * 直接通过 Compose Multiplatform Resources 加载并缓存公共 drawable 资源
 * @return 表情雪碧图 [ImageBitmap]
 */
@Composable
actual fun rememberSpriteBitmap(): ImageBitmap =
    imageResource(resource = Res.drawable.sprite_sheet_emojione)
