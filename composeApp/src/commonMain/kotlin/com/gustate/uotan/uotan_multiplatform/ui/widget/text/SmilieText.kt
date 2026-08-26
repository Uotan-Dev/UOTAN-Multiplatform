package com.gustate.uotan.uotan_multiplatform.ui.widget.text

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import be.digitalia.compose.htmlconverter.htmlToAnnotatedString
import com.gustate.uotan.uotan_multiplatform.thread.content.smilie.Smilie
import kotlin.math.abs

/**
 * 获取表情 Bitmap 如下述代码我们需要获取表情的 Bitmap
 * 可 KMP 没有提供一个从 commonMain 获取 Bitmap
 * @return ImageBitmap [Smilie]
 */
@Composable
expect fun rememberSpriteBitmap(): ImageBitmap

/**
 * 渲染 (位移和裁切) 表情
 * @param modifier 请参考 [Modifier] 说明
 * @param sprite 用 [com.uotan.forum.ui.widget.text.rememberSpriteBitmap] 获取雪碧图
 * @param smilie 雪碧图中单独的表情 定义在 [Smilie] 数据类
 * @param fontSize 后面转为 dp [TextUnit] 来确定实际宽高
 */
@Composable
private fun SmilieSprite(
    modifier: Modifier = Modifier,
    sprite: ImageBitmap,
    smilie: Smilie,
    fontSize: TextUnit
) {
    Canvas(
        modifier = modifier.size(
            width = fontSize.value.dp,
            height = fontSize.value.dp
        )
    ) {
        // 计算实际绘制大小
        val canvasWidth = size.width
        val canvasHeight = size.height
        // 保持表情的宽高比
        val scale = minOf(
            a = canvasWidth / smilie.w,
            b = canvasHeight / smilie.h
        )
        // 等比绘制大小
        val drawWidth = smilie.w * scale
        val drawHeight = smilie.h * scale
        // 居中绘制
        val left = (canvasWidth - drawWidth) / 2
        val top = (canvasHeight - drawHeight) / 2
        // 这里从 xenforo 中导出的 y 要取绝对值
        drawImage(
            image = sprite,
            srcOffset = IntOffset(x = smilie.x, y = abs(n = smilie.y)),
            srcSize = IntSize(width = smilie.w, height = smilie.h),
            dstOffset = IntOffset(x = left.toInt(), y = top.toInt()),
            dstSize = IntSize(width = drawWidth.toInt(), height = drawHeight.toInt())
        )
    }
}

/**
 * 将纯文本 (不含 html 标签的内容) 循环替换表情关键词至内联标签图片
 * @param text 原始输入文本 (纯文本) [String] (可能包含如 ":)"、":D" 等触发词)
 * @param fontSize 表情图标的显示尺寸 [TextUnit] (通常与文字字号一致)
 * @param smilies 雪碧图表情位置映射表 [List]<[Smilie]>, 默认表情集合 [Smilie.smilieList]
 * @param inlineMap 缓存内联内容位 [Map] 成对 <[String], [InlineTextContent]> (避免重复创建)
 * @param sprite 用 [com.uotan.forum.ui.widget.text.rememberSpriteBitmap] 获取雪碧图
 * @return [AnnotatedString] 可直接被 [Text] 使用的富文本
 */
@Suppress("unused")
@Deprecated(message = "Not Save Original Annotated String")
private fun buildSmilieAnnotatedString(
    text: String,
    fontSize: TextUnit,
    smilies: List<Smilie> = Smilie.smilieList,
    inlineMap: MutableMap<String, InlineTextContent>,
    sprite: ImageBitmap
): AnnotatedString {
    // 实例化 builder 并使 text 参数可变
    val builder = AnnotatedString.Builder()
    var rest = text
    // 将所有表情的触发词 (如 ":)") 展开为 (smilie, trigger) 对，
    // 并按触发词长度降序排序，确保长匹配优先 (如 ":D" 优先于 ":")
    val triggers = smilies
        .flatMap { s -> s.triggers.map { t -> s to t } }
        .sortedByDescending { it.second.length }
    // 循环处理文本，直到全部解析完毕
    while (rest.isNotEmpty()) {
        // 在当前剩余文本中查找最早出现的 (位置最小的) 有效表情触发词
        val match = triggers
            .mapNotNull { (s, t) ->
                val idx = rest.indexOf(string = t)
                if (idx >= 0) Triple(first = s, second = t, third = idx)
                else null
            }
            .minByOrNull { it.third }
        // 如果没有找到任何匹配项 说明剩余部分全是普通文本 break
        if (match == null) {
            builder.append(rest)
            break
        }
        // 解构匹配结果: smilie (表情配置)、trigger (匹配到的触发词)、idx (位置)
        val (smilie, trigger, idx) = match
        // 将匹配位置前的普通文本追加到 builder 中
        builder.append(rest.take(n = idx))
        // 生成唯一 ID，格式如 "smilie_wink_12"，结合表情名和当前位置，确保唯一性
        val id = "smilie_${smilie.title}_${builder.length}"
        // 如果 inlineMap 中还没有这个 ID 对应的内联内容，则创建并缓存
        if (!inlineMap.containsKey(id)) {
            inlineMap[id] = InlineTextContent(
                // 定义占位符尺寸 (与字体大小一致, 居中对齐)
                Placeholder(
                    width = fontSize,
                    height = fontSize,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                )
            ) {
                // 渲染雪碧图中单个表情
                SmilieSprite(
                    sprite = sprite,
                    smilie = smilie,
                    fontSize = fontSize
                )
            }
        }
        // 在 builder 中插入内联内容占位符 (通过唯一 ID 引用)
        builder.appendInlineContent(id = id)
        // 删除已处理的触发词部分
        rest = rest.substring(startIndex = idx + trigger.length)
    }
    return builder.toAnnotatedString()
}

/**
 * 将富文本循环替换并保留富文本格式表情关键词至内联标签图片
 * @param annotated 原始输入文本 [AnnotatedString] (可能包含如 ":)"、":D" 等触发词，并带有样式)
 * @param fontSize 表情图标的显示尺寸 [TextUnit]
 * @param smilies 雪碧图表情位置映射表
 * @param inlineMap 缓存内联内容位
 * @param sprite 用 [com.uotan.forum.ui.widget.text.rememberSpriteBitmap] 获取雪碧图
 * @return [AnnotatedString] 保留原有样式并解析表情
 */
private fun buildSmilieAnnotatedString(
    annotated: AnnotatedString,
    fontSize: TextUnit,
    smilies: List<Smilie> = Smilie.smilieList,
    inlineMap: MutableMap<String, InlineTextContent>,
    sprite: ImageBitmap
): AnnotatedString {
    val builder = AnnotatedString.Builder()
    // 将所有表情的触发词 (如 ":)") 展开为 (smilie, trigger) 对，
    // 并按触发词长度降序排序，确保长匹配优先 (如 ":D" 优先于 ":")
    val triggers = smilies
        .flatMap { s -> s.triggers.map { t -> s to t } }
        .sortedByDescending { it.second.length }
    var currentIndex = 0
    for (styleRange in annotated.spanStyles) {
        // 样式区间前的普通文本
        if (styleRange.start > currentIndex) {
            val plainSegment = annotated.text.substring(currentIndex, styleRange.start)
            appendWithSmilies(builder, plainSegment, fontSize, triggers, inlineMap, sprite)
        }
        // 样式区间内 pushStyle，逐段解析
        builder.pushStyle(styleRange.item)
        val styledSegment = annotated.text.substring(styleRange.start, styleRange.end)
        appendWithSmilies(builder, styledSegment, fontSize, triggers, inlineMap, sprite)
        builder.pop()
        currentIndex = styleRange.end
    }
    // 最后剩余的普通文本
    if (currentIndex < annotated.text.length) {
        val plainSegment = annotated.text.substring(startIndex = currentIndex)
        appendWithSmilies(builder, plainSegment, fontSize, triggers, inlineMap, sprite)
    }
    return builder.toAnnotatedString()
}

/**
 * 保证索引同步，避免 :) 两字符替换为一个占位符时错位
 * @param builder [AnnotatedString.Builder] 直接传入构造器
 * @param segment 所传入的纯 [String]
 * @param fontSize 表情图标的显示尺寸 [TextUnit]
 * @param triggers 表情与 ID 映射表
 * @param inlineMap 缓存内联内容位
 * @param sprite 用 [com.uotan.forum.ui.widget.text.rememberSpriteBitmap] 获取雪碧图
 * @return [AnnotatedString] 保留原有样式并解析表情
 */
private fun appendWithSmilies(
    builder: AnnotatedString.Builder,
    segment: String,
    fontSize: TextUnit,
    triggers: List<Pair<Smilie, String>>,
    inlineMap: MutableMap<String, InlineTextContent>,
    sprite: ImageBitmap
) {
    var rest = segment
    while (rest.isNotEmpty()) {
        val match = triggers
            .mapNotNull { (s, t) ->
                val idx = rest.indexOf(string = t)
                if (idx >= 0) Triple(first = s, second = t, third = idx) else null
            }
            .minByOrNull { it.third }
        if (match == null) {
            builder.append(rest)
            break
        }
        val (smilie, trigger, idx) = match
        builder.append(rest.take(n = idx))
        val id = "smilie_${smilie.title}_${builder.length}"
        if (!inlineMap.containsKey(id)) {
            inlineMap[id] = InlineTextContent(
                Placeholder(
                    width = fontSize,
                    height = fontSize,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                )
            ) {
                SmilieSprite(
                    sprite = sprite,
                    smilie = smilie,
                    fontSize = fontSize
                )
            }
        }
        builder.appendInlineContent(id)
        rest = rest.substring(startIndex = idx + trigger.length)
    }
}

/**
 * 可以内联表情的 Text 可组函数
 * @param text 原始输入文本 [String] (可能包含如 ":)"、":D" 等触发词)
 * @param smilies 雪碧图表情位置映射表 [List]<[Smilie]>, 默认表情集合 [Smilie.smilieList]
 * @param fontSize 表情图标的显示尺寸 [TextUnit] (通常与文字字号一致)
 * @param color 字体颜色 [Color] (不会 tint 表情)
 */
@Composable
fun SmilieText(
    text: String,
    smilies: List<Smilie> = Smilie.smilieList,
    fontSize: TextUnit,
    color: Color
) {
    // 获取表情 Bitmap
    val sprite = rememberSpriteBitmap()
    // 缓存内联内容位 Map
    val inlineMap = remember {
        mutableMapOf<String, InlineTextContent>()
    }
    // 解析基本 HTML 富文本
    val htmlAnnotatedString = remember(key1 = text) {
        htmlToAnnotatedString(html = text)
    }
    // 生成带表情的富文本
    val annotated = remember(key1 = text) {
        buildSmilieAnnotatedString(
            annotated = htmlAnnotatedString,
            fontSize = fontSize,
            smilies = smilies,
            inlineMap = inlineMap,
            sprite = sprite
        )
    }
    // 终于能放 Composable 了
    // 这个过程太艰辛 比我找了个男朋友结果都是 0
    // 最后我来做 1 还艰辛`(*>﹏<*)′
    Text(
        text = annotated,
        inlineContent = inlineMap,
        fontSize = fontSize,
        color = color
    )
}