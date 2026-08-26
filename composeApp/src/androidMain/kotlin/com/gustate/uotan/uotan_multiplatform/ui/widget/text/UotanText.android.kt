package com.gustate.uotan.uotan_multiplatform.ui.widget.text

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.gustate.uotan.uotan_multiplatform.R

@SuppressLint("LocalContextResourcesRead")
@Composable
actual fun rememberSpriteBitmap(): ImageBitmap {
    val context = LocalContext.current
    return remember {
        context.resources.openRawResource(R.raw.sprite_sheet_emojione).use { input ->
            BitmapFactory.decodeStream(input).asImageBitmap()
        }
    }
}