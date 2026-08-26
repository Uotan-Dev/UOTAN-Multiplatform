package com.gustate.uotan.uotan_multiplatform.section.net

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.select.Elements
import com.gustate.uotan.uotan_multiplatform.utils.Utils
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/*object CategoriesParse {

    /*/**
     * 爬取并解析第一次为用户展示的版块列表（位于 首页->版块）
     * @param onSuccess 加载成功时的回调
     * @param onException 加载失败时的回调且包含所抛出的异常
     */
    suspend fun parseCollapseSectionItemList(
        onSuccess: (List<Categories>) -> Unit,
        onException: (Exception) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            // 获取版块页面 Document
            val client = KtorClient()[Utils.userId]
            val response = client.get(urlString = "${Utils.baseUrl}/forums")
            val document = Ksoup.parse(html = response.bodyAsText())
            // 爬取并选择每一个版块大类（例：小米手机（类名）包含小米15（子板块名））
            val categoryList = document
                .select(cssQuery = "div.block.block--category.block--category")
            // 创建一个存放版块大类的可变列表
            val sectionCollapseList = mutableListOf<Categories>()
            // 逐一解析版块大类
            categoryList.forEach { category ->
                val categoryTitle = category
                    .getElementsByClass(className = "uix_categoryTitle")
                    .first()
                    ?.text()
                    ?: "UNKNOWN"
                val forumList = category.select(cssQuery = "div[class*=\"node--id\"]")
                val sectionItemList = parseForumList(forumList)
                // 添加到可变列表中
                sectionCollapseList.add(Categories(categoryTitle, sectionItemList))
            }
            // 成功回调
            onSuccess(sectionCollapseList)
        } catch (e: Exception) {
            onException(e)
        }
    }

    /**
     * 解析版块类别（第一次）的版块列表
     * @param forumList 版块大类的 Elements 列表
     *        例：小米手机（类名）包含小米15（子板块名）
     * @see SectionItem 返回版块项
     */
    private fun parseForumList(forumList: Elements?): MutableList<SectionItem> {
        // 创建一个存放子板块项的可变列表
        val sectionItemList = mutableListOf<SectionItem>()
        // 逐一解析子板块项
        forumList?.forEach { forum ->
            val icon = forum
                .getElementsByTag(tagName = "img")
                .first()
                ?.attr(attributeKey = "src")
                ?: ""
            val title = forum
                .getElementsByTag(tagName = "a")[1]
                .text()
            val link = forum
                .getElementsByTag(tagName = "a")[1]
                .attr(attributeKey = "href")
            // 添加到可变列表中
            sectionItemList.add(
                element = SectionItem(
                    cover = icon,
                    title = title,
                    link = link
                )
            )
        }
        return sectionItemList
    }

    /**
     * 解析一个版块类下的子版块项（即二级版块类）
     * @param section 链接后缀
     * @param onSuccess 解析成功后的回调 包含该类别下的版块项
     */
    suspend fun parseCategoriesSectionList(
        section: String,
        onSuccess: (MutableList<SectionItem>) -> Unit,
        onException: (Exception) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            val client = KtorClient()[Utils.userId]
            val response = client.get(urlString = "${Utils.baseUrl}/categories/$section")
            val document = Ksoup.parse(html = response.bodyAsText())
            val itemElements = document
                .getElementsByClass(className = "block-body")
                .first()
                ?.select(cssQuery = "div.node--forum")
            val sectionItemList = parseSectionItemInfo(itemElements)
            onSuccess(sectionItemList)
        } catch (e: Exception) {
            onException(e)
        }
    }

    /**
     * 信息爬取并修改
     * @param itemElements 原参数
     */
    private fun parseSectionItemInfo(itemElements: Elements?): MutableList<SectionItem> {
        val result = mutableListOf<SectionItem>()
        if (itemElements != null) {
            for (itemElement in itemElements) {
                val aElements = itemElement
                    .getElementsByTag(tagName = "a")
                val cover = aElements[0]
                    .getElementsByTag(tagName = "img")
                    .attr(attributeKey = "src")
                val title = aElements[1]
                    .text()
                val url = aElements[1]
                    .attr(attributeKey = "href")
                result.add(
                    element = SectionItem(
                        cover = cover,
                        title = title,
                        link = url
                    )
                )
            }
        }
        return result
    }*
}*/