package com.gustate.uotan.uotan_multiplatform.resource.publish

import androidx.compose.runtime.Composable
import com.gustate.uotan.uotan_multiplatform.resource.data.ResourceUpload

/** 平台文件选择入口；平台拒绝或取消时回调 null，不暴露本地文件路径。 */
@Composable
expect fun rememberResourceFilePicker(onResult: (ResourceUpload?) -> Unit): () -> Unit
