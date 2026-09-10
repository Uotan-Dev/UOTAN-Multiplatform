package com.gustate.uotan.uotan_multiplatform.resource.publish

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload

/** iOS 当前保留安全可调用入口；未接入 UIDocumentPicker 时明确返回取消。 */
@Composable
actual fun rememberResourceFilePicker(onResult: (ResourceUpload?) -> Unit): () -> Unit = remember(onResult) { { onResult(null) } }
