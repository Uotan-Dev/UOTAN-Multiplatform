package com.gustate.uotan.uotan_multiplatform.thread.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import be.digitalia.compose.htmlconverter.htmlToAnnotatedString
import com.gustate.uotan.uotan_multiplatform.thread.content.content.ContentBlock
import com.gustate.uotan.uotan_multiplatform.thread.content.content.ContentParse
import com.gustate.uotan.uotan_multiplatform.ui.theme.uotanColors
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.overScrollVertical
import com.gustate.uotan.uotan_multiplatform.ui.widget.modifier.rememberOverscrollFlingBehavior
import com.gustate.uotan.uotan_multiplatform.utils.openUrl
import com.kyant.capsule.ContinuousRoundedRectangle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val contentParseMutex = Mutex()

@Composable
fun UotanContent(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.sp,
    htmlString: String,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    scrollable: Boolean = true,
) {
    var blocks by remember(htmlString) { mutableStateOf(emptyList<ContentBlock>()) }
    LaunchedEffect(htmlString) {
        blocks = withContext(Dispatchers.Default) {
            contentParseMutex.withLock {
                runCatching { ContentParse.parse(html = htmlString) }
                    .getOrElse { mutableListOf(ContentBlock.TextBlock(html = htmlString)) }
            }
        }
    }

    if (scrollable) {
        val scrollState = rememberLazyListState()
        LazyColumn(
            modifier = modifier
                .overScrollVertical(),
            state = scrollState,
            flingBehavior = rememberOverscrollFlingBehavior { scrollState },
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(space = 6.dp),
        ) {
            items(items = blocks) { block ->
                ContentBlockItem(block = block, fontSize = fontSize)
            }
        }
    } else {
        Column(
            modifier = modifier.padding(paddingValues = contentPadding),
            verticalArrangement = Arrangement.spacedBy(space = 6.dp),
        ) {
            blocks.forEach { block ->
                ContentBlockItem(block = block, fontSize = fontSize)
            }
        }
    }
}

@Composable
private fun ContentBlockItem(
    block: ContentBlock,
    fontSize: TextUnit,
) {
    when (block) {
        is ContentBlock.CodeBlock -> ContentCodeBlock(block = block, fontSize = fontSize)
        is ContentBlock.HeadingBlock -> ContentHtmlText(
            text = block.text,
            fontSize = when (block.level) {
                1 -> 24.sp
                2 -> 22.sp
                3 -> 20.sp
                4 -> 18.sp
                5 -> 16.sp
                6 -> 14.sp
                else -> 14.sp
            },
            color = uotanColors.onBackgroundPrimary,
        )
        is ContentBlock.IframeBlock -> ContentIframeBlock(block = block)
        is ContentBlock.ImageBlock -> ContentImageBlock(block = block)
        is ContentBlock.QuoteBlock -> ContentQuoteBlock(block = block, fontSize = fontSize)
        is ContentBlock.TableBlock -> ContentTableBlock(block = block, fontSize = fontSize)
        is ContentBlock.TableCellBlock -> ContentBlocks(
            blocks = block.blocks,
            fontSize = fontSize,
            modifier = Modifier.fillMaxWidth(),
        )
        is ContentBlock.TableListBlock -> ContentTableListBlock(block = block, fontSize = fontSize)
        is ContentBlock.TableRowBlock -> ContentTableRow(row = block, fontSize = fontSize)
        is ContentBlock.TextBlock -> ContentHtmlText(
            text = block.html,
            fontSize = fontSize,
            color = uotanColors.onBackgroundPrimary,
        )
    }
}

@Composable
private fun ContentBlocks(
    blocks: List<ContentBlock>,
    fontSize: TextUnit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = 6.dp),
    ) {
        blocks.forEach { block ->
            ContentBlockItem(block = block, fontSize = fontSize)
        }
    }
}

@Composable
private fun ContentCodeBlock(
    block: ContentBlock.CodeBlock,
    fontSize: TextUnit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = ContinuousRoundedRectangle(size = 12.dp))
            .background(color = uotanColors.card)
            .padding(all = 12.dp),
        verticalArrangement = Arrangement.spacedBy(space = 6.dp),
    ) {
        ContentHtmlText(
            text = block.lang ?: "text",
            fontSize = 12.sp,
            color = uotanColors.onCardSecondary,
        )
        Text(
            text = block.code,
            color = uotanColors.onCardPrimary,
            fontFamily = FontFamily.Monospace,
            fontSize = fontSize,
        )
    }
}

@Composable
private fun ContentHtmlText(
    text: String,
    fontSize: TextUnit,
    color: Color,
) {
    val annotated = remember(text) {
        htmlToAnnotatedString(html = text)
    }
    Text(
        text = annotated,
        fontSize = fontSize,
        color = color,
    )
}

@Composable
private fun ContentImageBlock(
    block: ContentBlock.ImageBlock,
) {
    AsyncImage(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp, max = 520.dp)
            .clip(shape = ContinuousRoundedRectangle(size = 12.dp))
            .background(color = uotanColors.card)
            .clickable { openContentUrl(block.src) },
        model = block.src,
        contentDescription = block.alt.ifBlank { "帖子图片" },
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun ContentIframeBlock(
    block: ContentBlock.IframeBlock,
) {
    TextButton(onClick = { openContentUrl(block.url) }) {
        Text(text = "打开嵌入内容")
    }
}

@Composable
private fun ContentQuoteBlock(
    block: ContentBlock.QuoteBlock,
    fontSize: TextUnit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = ContinuousRoundedRectangle(size = 12.dp))
            .background(color = uotanColors.card)
            .padding(all = 12.dp),
    ) {
        ContentBlocks(
            blocks = block.nestedBlocks,
            fontSize = fontSize,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ContentTableBlock(
    block: ContentBlock.TableBlock,
    fontSize: TextUnit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = ContinuousRoundedRectangle(size = 12.dp))
            .background(color = uotanColors.card),
    ) {
        Column(
            modifier = Modifier
                .horizontalScroll(state = rememberScrollState())
                .widthIn(min = 240.dp),
        ) {
            block.rows.forEachIndexed { index, row ->
                ContentTableRow(row = row, fontSize = fontSize)
                if (index != block.rows.lastIndex) {
                    HorizontalDivider(color = uotanColors.onCardSecondary.copy(alpha = 0.15f))
                }
            }
        }
    }
}

@Composable
private fun ContentTableRow(
    row: ContentBlock.TableRowBlock,
    fontSize: TextUnit,
) {
    Row(modifier = Modifier.widthIn(min = 240.dp)) {
        row.cells.forEach { cell ->
            Box(
                modifier = Modifier
                    .widthIn(min = 120.dp, max = 240.dp)
                    .padding(all = 8.dp),
            ) {
                ContentBlocks(
                    blocks = cell.blocks,
                    fontSize = fontSize,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun openContentUrl(url: String) {
    val trimmed = url.trim()
    if (!trimmed.startsWith("https://", ignoreCase = true) && !trimmed.startsWith("http://", ignoreCase = true)) {
        return
    }
    runCatching { openUrl(trimmed) }
}

@Composable
private fun ContentTableListBlock(
    block: ContentBlock.TableListBlock,
    fontSize: TextUnit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 4.dp),
    ) {
        block.rows.forEach { row ->
            ContentHtmlText(
                text = row.joinToString(separator = " | "),
                fontSize = fontSize,
                color = uotanColors.onBackgroundPrimary,
            )
        }
    }
}
