package com.gustate.uotan.uotan_multiplatform.thread.content.content

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Document
import com.fleeksoft.ksoup.nodes.Element
import com.fleeksoft.ksoup.nodes.Node
import com.fleeksoft.ksoup.nodes.TextNode

object ContentParse {

    private var currentText = ""

    fun parse(html: String): MutableList<ContentBlock> {
        val doc: Document = Ksoup.parse(html)
        val body = doc.body()
        return parseNodes(nodes = body.childNodes())
    }

    private fun parseNodes(
        nodes: List<Node>,
        allowTable: Boolean = true
    ): MutableList<ContentBlock> {

        val blocks = mutableListOf<ContentBlock>()

        for (node in nodes) {
            when (node) {
                is Element -> {
                    when (node.tagName()) {
                        "a" -> {
                            handleLink(
                                element = node,
                                blocks = blocks
                            )
                        }
                        "img" -> {
                            // 处理累积文本
                            flushText(blocks = blocks)
                            handleImage(
                                element = node,
                                blocks = blocks
                            )
                        }
                        "span" -> {
                            // 处理累积文本
                            flushText(blocks = blocks)
                            handleMediaEmbed(element = node, blocks = blocks)
                        }
                        "iframe" -> {
                            // 处理累积文本
                            flushText(blocks)
                            handleIframe(element = node, blocks = blocks)
                        }
                        "br" -> {
                            // 处理累积文本
                            flushText(blocks)
                        }
                        "div", "p" -> {
                            // 处理累积文本
                            flushText(blocks)
                            // 处理代码块
                            if (node.className() == "bbCodeBlock bbCodeBlock--screenLimited bbCodeBlock--code")
                                handleCode(
                                    element = node,
                                    blocks = blocks
                                )
                            // 递归处理容器
                            blocks.addAll(
                                elements = parseNodes(
                                    nodes = node.childNodes()
                                )
                            )
                        }
                        "ul" -> {
                            // 处理累积文本
                            flushText(blocks)
                            // 处理无序列表
                            val listItems = node.getElementsByTag("li")
                            for (item in listItems) {
                                val itemBlocks = parseNodes(nodes = item.childNodes())
                                val textContent = itemBlocks.joinToString(separator = " ") {
                                    when(it) {
                                        is ContentBlock.TextBlock -> it.html
                                        else -> "<br>此内容嵌套层数过多，请前往网页端查看"
                                    }
                                }
                                blocks.add(ContentBlock.TextBlock(html = "· $textContent")) // 无序列表项加圆点前缀
                            }
                        }
                        "ol" -> {
                            // 处理累积文本
                            flushText(blocks)
                            // 处理有序列表
                            val listItems = node.getElementsByTag(tagName = "li")
                            var counter = 1
                            for (item in listItems) {
                                val itemBlocks = parseNodes(nodes = item.childNodes(), allowTable = false)
                                val textContent = itemBlocks.joinToString(separator = "") {
                                    when(it) {
                                        is ContentBlock.TextBlock -> it.html
                                        else -> "<br>此内容嵌套层数过多，请前往网页端查看"
                                    }
                                }
                                // 有序列表项加数字前缀
                                blocks.add(
                                    ContentBlock.TextBlock(
                                        html = "${counter}. $textContent"
                                    )
                                )
                                counter++
                            }
                        }
                        "li" -> {
                            // 直接处理孤立的 li 标签
                            flushText(blocks)
                            blocks.addAll(
                                elements = parseNodes(
                                    nodes = node.childNodes(),
                                    allowTable = false
                                )
                            )
                        }
                        "h1", "h2", "h3", "h4", "h5", "h6" -> {
                            // 处理累积文本
                            flushText(blocks)
                            handleHeading(node, blocks)
                        }
                        "table" -> {
                            // 处理累积文本
                            flushText(blocks)
                            if (allowTable) handleTable(node, blocks)
                            else node.html()
                        }
                        "tr" -> {
                            // 处理累积文本
                            flushText(blocks)
                            if (allowTable) handleTableRow(node, blocks)
                            else node.html()
                        }
                        "td", "th" -> {
                            // 处理累积文本
                            flushText(blocks)
                            if (allowTable) handleTableCell(node, blocks)
                            else node.html()
                        }
                        else -> {
                            // 对于其他标签，提取其文本内容，并且此分支不处理累积文本，直到遇到软件可处理的元素标签
                            val text = node.outerHtml()
                            if (text.isNotEmpty()) {
                                currentText += text
                            }
                        }
                    }
                }
                is TextNode -> {
                    val text = node.text().trim()
                    if (text.isNotEmpty()) {
                        // 累积文本节点，直到遇到元素标签
                        if (currentText.isNotEmpty()) currentText += " "
                        currentText += text
                    }
                }
            }
        }
        flushText(blocks) // 处理最后剩余的文本
        return blocks
    }

    /**
     * 处理代码块
     * @param element 被筛选出 class 为 bbCodeBlock... 的
     * @param blocks 要增加的全部格式
     * 再 UOTAN 的文章中, 代码格式如下
     * <div class="bbCodeBlock bbCodeBlock--screenLimited bbCodeBlock--code">
     *     <div class="bbCodeBlock-title">PHP:</div>
     *     <div class="bbCodeBlock-content" dir="ltr">
     *         <pre class="bbCodeCode" dir="ltr" data-xf-init="code-block" data-lang="php">
     *             <code>echo $hello . ' world';</code>
     *         </pre>
     *     </div>
     * </div>
     */
    private fun handleCode(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        val language = element
            .getElementsByClass(className = "bbCodeBlock-title")
            .first()
            ?.text()
            ?.replace(oldValue = ":", newValue = "")
            ?: "Text"
        val code = element
            .getElementsByClass(className = "bbCodeBlock-content")
            .first()
            ?.text()
            ?: "他真的写代码了嘛？"
        blocks.add(
            ContentBlock.CodeBlock(
                lang = language,
                code = code
            )
        )
    }

    private fun handleHeading(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        val level = when (
            element.tagName().lowercase()
        ) {
            "h1" -> 1
            "h2" -> 2
            "h3" -> 3
            "h4" -> 4
            "h5" -> 5
            "h6" -> 6
            else -> 1 // 默认为h1
        }
        val text = element.text().trim()
        if (text.isNotEmpty()) {
            blocks.add(ContentBlock.HeadingBlock(level, text))
        }
    }

    private fun handleLink(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        // 处理包含图片的链接
        val images = element.select(cssQuery = "img")
        if (images.isNotEmpty()) {
            flushText(blocks = blocks)
            images.forEach { img ->
                val src = img.attr(attributeKey = "src")
                val alt = img.attr(attributeKey = "alt")
                if (src.isNotBlank()) {
                    blocks.add(ContentBlock.ImageBlock(src, alt))
                }
            }
        } else {
            val text = element.outerHtml()
            if (text.isNotEmpty()) {
                currentText += text
            }
        }
    }

    private fun handleImage(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        val src = element.attr(attributeKey = "src")
        val alt = element.attr(attributeKey = "alt")
        if (src.isNotBlank()) {
            blocks.add(
                ContentBlock.ImageBlock(
                    src = src,
                    alt = alt
                )
            )
        }
    }

    private fun handleMediaEmbed(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        // 处理自定义媒体嵌入 (如 BiliBili 视频)
        val mediaType = element
            .attr(attributeKey = "data-guineapigclub-mediaembed")
        if (mediaType.isNotBlank()) {
            val iframe = element.select(cssQuery = "iframe").first()
            if (iframe != null) {
                val src = iframe.attr(attributeKey = "src")
                if (src.isNotBlank()) {
                    blocks.add(ContentBlock.IframeBlock(url = src))
                }
            }
        } else {
            // 普通span当作文本处理
            val text = element.text().trim()
            if (text.isNotEmpty()) {
                blocks.add(ContentBlock.TextBlock(html = text))
            }
        }
    }

    private fun handleIframe(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        val src = element.attr(attributeKey = "src")
        if (src.isNotBlank()) {
            blocks.add(ContentBlock.IframeBlock(url = src))
        }
    }

    private fun handleTable(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        val table = ContentBlock.TableBlock(rows = mutableListOf())
        element.select(cssQuery = "tr").forEach { tr ->
            val row = ContentBlock.TableRowBlock(cells = mutableListOf())
            tr.select(cssQuery = "td, th").forEach { cell ->
                val cellBlocks = parseNodes(
                    nodes = cell.childNodes(),
                    allowTable = false
                )
                row.cells.add(ContentBlock.TableCellBlock(cellBlocks))
            }
            table.rows.add(row)
        }
        blocks.add(table)
    }

    private fun handleTableRow(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        // 单独行处理 (用于非 table 包裹的 tr)
        val row = ContentBlock.TableRowBlock(cells = mutableListOf())
        element.select(cssQuery = "td, th").forEach { cell ->
            val cellBlocks = parseNodes(
                nodes = cell.childNodes(),
                allowTable = false
            )
            row.cells.add(ContentBlock.TableCellBlock(cellBlocks))
        }
        blocks.add(row)
    }

    private fun handleTableCell(
        element: Element,
        blocks: MutableList<ContentBlock>
    ) {
        // 单独的单元格处理（用于非tr包裹的td/th）
        val cellBlocks = parseNodes(
            nodes = element.childNodes(),
            allowTable = false
        )
        blocks.add(
            ContentBlock.TableCellBlock(
                blocks = cellBlocks
            )
        )
    }

    private fun flushText(
        blocks: MutableList<ContentBlock>
    ) {
        if (currentText.isNotEmpty()) {
            blocks.add(
                ContentBlock.TextBlock(
                    html = currentText
                )
            )
            currentText = ""
        }
    }

}