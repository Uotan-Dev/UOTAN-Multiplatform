package com.gustate.uotan.uotan_multiplatform.main.home.net

import com.fleeksoft.ksoup.Ksoup
import com.gustate.uotan.uotan_multiplatform.main.home.model.ThreadItem
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

object LatestParse {

    /*/**
     * 爬取/解析最新帖子
     * @param onSuccess 爬取成功时回调并附带结果
     * @param onException 爬取失败时回调并附带错误信息
     */
    suspend fun parseLatest(
        onSuccess: (List<ThreadItem>) -> Unit,
        onException: (Exception) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            // 储存结果的变量
            val latestList = mutableListOf<ThreadItem>()
            val client = KtorClient()[Utils.userId]
            // 解析网页
            val response = client.get(urlString = "${Utils.baseUrl}/whats-new/")
            val document = Ksoup.parse(html = response.bodyAsText())
            // 获取全部帖子元素
            val elements = document
                .getElementsByClass(className = "structItemContainer")
                .first()
                ?.select(cssQuery = "> div")
            // 逐一解析元素
            elements?.forEach { element ->
                // 解析封面
                val coverElement = element
                    .getElementsByClass(className = "structItem-cell structItem-cell--icon")
                    .first()
                val coverUrl = if (
                    coverElement!!
                        .getElementsByTag(tagName = "img")
                        .attr(attributeKey = "src")
                    != "/img/forums/%E5%B8%96%E5%AD%90.png"
                    && coverElement.getElementsByTag(tagName = "img").attr(attributeKey = "src")
                    != ""
                    && coverElement.getElementsByTag(tagName = "img").attr(attributeKey = "src")
                    != "${Utils.baseUrl}/img/forums/%E5%B8%96%E5%AD%90.png"
                ) Utils.baseUrl + coverElement.getElementsByTag(tagName = "img").attr(attributeKey = "src") else null
                // 解析帖子信息
                val titleCell = element
                    .getElementsByClass(className = "structItem-title")
                    .first()
                val url = titleCell
                    ?.attr(attributeKey = "uix-href")
                    ?.replace(oldValue = "/unread", newValue = "/")
                    ?: ""
                val title = titleCell
                    ?.getElementsByTag(tagName = "a")
                    ?.first()
                    ?.text()
                    ?: ""
                val topic = if (titleCell?.getElementsByTag(tagName = "span")?.first() != null) {
                    titleCell
                        .getElementsByTag(tagName = "span")
                        .first()
                        ?.text()
                        ?: ""
                } else null
                // 解析作者信息
                val minorCell = element
                    .getElementsByClass(className = "structItem-minor")
                    .first()
                val author = minorCell
                    ?.getElementsByClass(className = "username ")
                    ?.first()
                    ?.text()
                    ?: ""
                val userId = minorCell
                    ?.getElementsByClass(className = "username ")
                    ?.first()
                    ?.attr(attributeKey = "data-user-id")
                    ?: ""
                // 解析其他信息
                val time = minorCell
                    ?.getElementsByClass(className = "u-dt")
                    ?.first()
                    ?.attr(attributeKey = "data-time")
                    ?.toLong()
                    ?:0L
                val commentCountElement = element
                    .getElementsByClass(className = "pairs pairs--justified")
                    .first()
                val commentCount = commentCountElement
                    ?.getElementsByTag(tagName = "dd")
                    ?.text()
                    ?: ""
                val viewCountElement = element
                    .getElementsByClass(className = "pairs pairs--justified structItem-minor")
                    .first()
                val viewCount = viewCountElement
                    ?.getElementsByTag(tagName = "dd")
                    ?.text()
                    ?: ""
                latestList.add(
                    element = ThreadItem(
                        title = title,
                        description = null,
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
            onSuccess(latestList)
        } catch (e: Exception) {
            onException(e)
        }
    }*/

}