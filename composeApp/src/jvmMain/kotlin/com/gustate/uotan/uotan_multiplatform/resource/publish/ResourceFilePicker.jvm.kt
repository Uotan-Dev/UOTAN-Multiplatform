package com.gustate.uotan.uotan_multiplatform.resource.publish

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload
import java.awt.FileDialog
import java.awt.Frame

/** Desktop 使用原生 FileDialog，并在用户确认后读取所选文件。 */
@Composable
actual fun rememberResourceFilePicker(onResult: (ResourceUpload?) -> Unit): () -> Unit = remember(onResult) {
    {
        val dialog = FileDialog(null as Frame?, "选择资源附件", FileDialog.LOAD).apply { isVisible = true }
        val file = dialog.file?.let { java.io.File(dialog.directory, it) }
        onResult(file?.takeIf { it.isFile }?.let { ResourceUpload(it.name, it.readBytes()) })
    }
}
