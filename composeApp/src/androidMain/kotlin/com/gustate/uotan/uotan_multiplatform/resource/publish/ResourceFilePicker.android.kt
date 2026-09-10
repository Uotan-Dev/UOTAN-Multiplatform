package com.gustate.uotan.uotan_multiplatform.resource.publish

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload
import com.gustate.uotan.uotan_multiplatform.utils.PlatformContext

/** Android 使用系统文档选择器，将授权 URI 立即复制为受控内存字节。 */
@Composable
actual fun rememberResourceFilePicker(onResult: (ResourceUpload?) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult onResult(null)
        val resolver = PlatformContext.context.contentResolver
        val bytes = runCatching { resolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
        val name = uri.lastPathSegment?.substringAfterLast('/') ?: "attachment"
        onResult(bytes?.let { ResourceUpload(name, it, resolver.getType(uri) ?: "application/octet-stream") })
    }
    return { launcher.launch(arrayOf("*/*")) }
}
