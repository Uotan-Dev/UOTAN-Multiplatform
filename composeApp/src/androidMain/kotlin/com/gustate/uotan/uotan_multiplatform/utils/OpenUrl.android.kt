package com.gustate.uotan.uotan_multiplatform.utils

import android.content.Intent
import android.net.Uri

/** 通过 Android ACTION_VIEW 打开链接，并为非 Activity Context 添加新任务标记。 */
actual fun openUrl(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    PlatformContext.context.startActivity(intent)
}

/** 通过 Android Sharesheet 分享帖子链接。 */
actual fun shareText(text: String) {
    val intent = Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        },
        null,
    )
    PlatformContext.context.startActivity(intent)
}
