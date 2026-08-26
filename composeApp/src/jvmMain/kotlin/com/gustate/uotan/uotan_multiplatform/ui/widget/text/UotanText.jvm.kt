package com.gustate.uotan.uotan_multiplatform.ui.widget.text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import org.jetbrains.compose.resources.decodeToImageBitmap

@Composable
actual fun rememberSpriteBitmap(): ImageBitmap {
    return remember {
        val input = Thread.currentThread()
            .contextClassLoader
            .getResourceAsStream("sprite_sheet_emojione.png")
            ?: error("Resource not found: sprite_sheet_emojione.png")

        input.use { it.readAllBytes().decodeToImageBitmap() }
    }
}