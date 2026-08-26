package com.gustate.uotan.uotan_multiplatform.thread.content

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gustate.uotan.uotan_multiplatform.thread.content.content.ContentBlock
import com.gustate.uotan.uotan_multiplatform.thread.content.content.ContentParse
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.rememberOverscrollFlingBehavior
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.CodeText
import com.gustate.uotan.uotan_multiplatform.ui.widget.text.SmilieText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun UotanContent(
    modifier: Modifier,
    fontSize: TextUnit,
    htmlString: String,
    contentPadding: PaddingValues
) {
    var blocks by remember { mutableStateOf(emptyList<ContentBlock>()) }
    LaunchedEffect(htmlString) {
        blocks = withContext(Dispatchers.Default) {
            ContentParse.parse(html = htmlString)
        }
    }
    val scrollState = rememberLazyListState()
    LazyColumn(
        modifier = modifier
            .overScrollVertical(),
        state = scrollState,
        flingBehavior = rememberOverscrollFlingBehavior { scrollState },
        contentPadding = contentPadding
    ) {
        items(items = blocks) { block ->
            when (block) {
                is ContentBlock.CodeBlock ->
                    CodeText(
                        language = block.lang ?: "text",
                        code = block.code,
                        codeSize = fontSize
                    )
                is ContentBlock.HeadingBlock ->
                    SmilieText(
                        text = block.text,
                        fontSize =
                            when (block.level) {
                                1 -> 24.sp
                                2 -> 22.sp
                                3 -> 20.sp
                                4 -> 18.sp
                                5 -> 16.sp
                                6 -> 14.sp
                                else -> 14.sp
                            },
                        color = uotanColors.onBackgroundPrimary
                    )
                is ContentBlock.IframeBlock -> TODO()
                is ContentBlock.ImageBlock -> TODO()
                is ContentBlock.QuoteBlock -> TODO()
                is ContentBlock.TableBlock -> TODO()
                is ContentBlock.TableCellBlock -> TODO()
                is ContentBlock.TableListBlock -> TODO()
                is ContentBlock.TableRowBlock -> TODO()
                is ContentBlock.TextBlock ->
                    SmilieText(
                        text = block.html,
                        fontSize = 14.sp,
                        color = uotanColors.onBackgroundPrimary
                    )
            }
            Spacer(
                modifier = Modifier.height(6.dp)
            )
        }
    }
}