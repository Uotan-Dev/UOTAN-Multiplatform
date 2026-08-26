package com.gustate.uotan.uotan_multiplatform.main.home.net

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Document
import com.gustate.uotan.uotan_multiplatform.main.home.model.Threads
import com.gustate.uotan.uotan_multiplatform.main.home.model.ThreadItem
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

object RecommendParse {

    /*/**
     * 爬取/解析推荐数据
     * @param page 爬取页码
     * @param onSuccess 解析成功回调且附带推荐信息
     * @param onException 解析错误回调且附带错误信息
     */
    suspend fun parseRecommend(
        page: Int,
        onSuccess: (Threads) -> Unit,
        onException: (Exception) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            // 储存结果的变量
            val recommendList = mutableListOf<ThreadItem>()
            // 爬取页面
            val pageUrl = buildPageUrl(page)
            val client = KtorClient()[Utils.userId]
            val response = client.get(urlString = pageUrl)
            val document = Ksoup.parse(html = response.bodyAsText())
            val totalPage = parsePager(document = document)
            val content = document
                .getElementsByClass(className = "block  porta-masonry")
                .first()
            val elements = content
                ?.getElementsByClass(className = "porta-article-item")
            // 逐一爬取内容
            elements?.forEach { element ->
                val urlP = element
                    .getElementsByClass(className = "block-container porta-article-container")
                    .first()!!
                    .attr(attributeKey = "onclick")
                val regex1 = """window\.open\('([^']+)'\)""".toRegex()
                val url = regex1.find(input = urlP)?.groupValues?.get(1) ?: ""
                // 获取文章标题
                val title = element
                    .getElementsByClass(className = "porta-header-text")
                    .first()
                    ?.getElementsByTag(tagName = "span")
                    ?.first()
                    ?.text()
                    ?: ""
                // 获取文章简介
                val describe = element
                    .getElementsByClass(className = "message-body")
                    .first()
                    ?.getElementsByClass(className = "bbWrapper")
                    ?.first()
                    ?.text()
                // 获取文章封面
                val coverStyle = element
                    .getElementsByClass(className = "porta-header-image")
                    .first()
                    ?.attr(attributeKey = "style")
                    ?: ""
                // 定义一个正则表达式，用来匹配 style 属性中的 URL
                val urlPattern = "url\\('(.*?)'\\)".toRegex()
                // 在 style 属性值中查找符合正则表达式的内容
                val coverUrl = urlPattern
                    .find(input = coverStyle)
                    ?.groupValues[1]
                    ?.removeSuffix("/")
                // 获取作者 ID
                val userId = element
                    .getElementsByClass(className = "avatarWrapper")
                    .first()
                    ?.getElementsByClass(className = "avatar avatar--s")
                    ?.first()
                    ?.attr(attributeKey = "data-user-id")
                    ?: ""
                // 获取作者头昵称
                val author = element
                    .getElementsByClass(className = "contentRow-header")
                    .first()
                    ?.getElementsByClass(className = "u-concealed")
                    ?.first()
                    ?.text()
                    ?: ""
                // 获取文章发布时间
                val time = element
                    .getElementsByClass(className = "contentRow-lesser")
                    .first()
                    ?.getElementsByTag(tagName = "time")
                    ?.first()
                    ?.attr(attributeKey = "data-time")
                    ?.toLong()
                    ?:0L
                // 获取话题、浏览量和评论数
                val cellElement = element
                    .getElementsByClass(className = "message-attribution")
                    .first()
                // 获取话题
                val topic = cellElement
                    ?.getElementsByClass(className = "label label--uotan-threads")
                    ?.first()
                    ?.text()
                // 获取浏览量
                val otherCellElement = cellElement
                    ?.getElementsByClass(className = "listInline listInline--bullet")
                    ?.first()
                // 这里只能获取 li 标签, 因为浏览量的没有其他标识
                // 但是浏览量和评论数都是 li 标签, 所以获取到的是 "浏览量 评论数"
                val viewCCount = otherCellElement
                    ?.getElementsByTag(tagName = "li")
                    ?.text()
                // 获取 class 为 before-display-none 的 li 标签, 这个里面包裹着评论数
                val commentCount = otherCellElement
                    ?.getElementsByClass(className = "before-display-none")
                    ?.text()
                    ?: ""
                // 刚刚获得了"浏览量 评论数", 和"评论数", 用 replace() 简单替换一下就可以得到浏览量
                val viewCount = viewCCount
                    ?.replace(oldValue = " $commentCount", newValue = "")
                    ?: ""
                // 在结果中赋值
                recommendList.add(
                    element = ThreadItem(
                        title = title,
                        description = describe,
                        coverUrl = coverUrl,
                        userId = userId,
                        author = author,
                        timestamp = time,
                        topic = topic,
                        viewCount = viewCount,
                        replyCount = commentCount,
                        url = url
                    )
                )
            }
            onSuccess(
                Threads(
                    items = recommendList,
                    totalPage = totalPage
                )
            )
        } catch (e: Exception) {
            onException(e)
        }
    }

    /**
     * 构建完整链接
     * @param page 页码
     */
    private fun buildPageUrl(page: Int) =
        if (page == 1) Utils.baseUrl else "${Utils.baseUrl}/ewr-porta/page-$page"

    /**
     * 解析分页
     * @param document 当前爬取到的内容
     */
    private fun parsePager(document: Document): Int {
        // 解析总页数
        val pageNav = document
            .getElementsByClass(className = "pageNav-main")
            .first()
            ?.getElementsByTag(tagName = "li")
            ?.last()
        val totalPage = pageNav
            ?.getElementsByTag(tagName = "a")
            ?.first()
            ?.text()
            ?.toInt()
            ?: 0
        return totalPage
    }*/

}