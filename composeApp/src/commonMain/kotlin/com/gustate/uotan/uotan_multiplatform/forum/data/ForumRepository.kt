/**
 * Copyright 2026 Gurtal(Zhuangzhi Meng) And Uotan-Dev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.gustate.uotan.uotan_multiplatform.forum.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.gustate.uotan.uotan_multiplatform.forum.model.Category
import com.gustate.uotan.uotan_multiplatform.forum.model.Forum
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumBody
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumCategorySection
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumDetail
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumDetailBody
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumWatchNotify
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumWatchResult
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumsNode
import com.gustate.uotan.uotan_multiplatform.forum.model.PinForumResult
import com.gustate.uotan.uotan_multiplatform.forum.model.PinnedForumsBody
import com.gustate.uotan.uotan_multiplatform.forum.model.UnpinForumResult
import com.gustate.uotan.uotan_multiplatform.net.api.decodeApiData
import com.gustate.uotan.uotan_multiplatform.post.ThreadPrefixData
import com.gustate.uotan.uotan_multiplatform.utils.Utils.baseApiUrl
import com.gustate.uotan.uotan_multiplatform.utils.model.UserId
import com.gustate.uotan.uotan_multiplatform.utils.net.KtorClient
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.Parameters
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/**
 * 版块域数据仓库
 * 统一封装 app-forums 分区分页、按分区查版块分页、详情、固定、关注与主题前缀接口
 * @property clientProvider 按用户 ID 提供 [HttpClient] 的函数 (默认自动区分登录与游客客户端)
 */
class ForumRepository(
    private val clientProvider: suspend (UserId) -> HttpClient = ::defaultForumClient
) {

    companion object {
        // 默认每页条数
        const val DEFAULT_PAGE_SIZE = 20
        // 距底部剩余条数触发预加载
        private const val DEFAULT_PREFETCH_DISTANCE = 5
        // 内存中最多保留的页数
        private const val MAX_CACHED_PAGES = 5
        // 目录批量拉取时的单页条数 (服务端上限 100)
        private const val DIRECTORY_BATCH_PAGE_SIZE = 100
    }

    /**
     * 聚合拉取当前用户可见的全部「分区 -> 版块列表」目录结构
     * 会并行拉取各根分区下的直属版块及嵌套子分区版块, 并补充根目录无分区版块
     * @param userId 用户 ID (游客传 0)
     * @return 按分区展示顺序排列的非空 [ForumCategorySection] 列表
     */
    suspend fun getAllForumSections(userId: UserId): List<ForumCategorySection> = coroutineScope {
        val rootCategoriesDeferred = async {
            fetchAllPages { page ->
                getCategoriesWithPage(
                    userId = userId,
                    parentCategoryId = 0L,
                    page = page,
                    perPage = DIRECTORY_BATCH_PAGE_SIZE
                )
            }
        }
        val rootForumsDeferred = async {
            fetchAllPages { page ->
                getChildForumsWithPage(
                    userId = userId,
                    categoryNodeId = 0L,
                    page = page,
                    perPage = DIRECTORY_BATCH_PAGE_SIZE
                )
            }
        }

        val rootCategories = rootCategoriesDeferred.await()
        val rootForums = rootForumsDeferred.await()

        val categorySections = rootCategories.map { category ->
            async {
                val forums = collectForumsUnderCategory(
                    userId = userId,
                    categoryId = category.nodeId
                )
                if (forums.isEmpty()) null
                else ForumCategorySection(category = category, forums = forums)
            }
        }.awaitAll().filterNotNull()

        buildList {
            if (rootForums.isNotEmpty()) {
                add(
                    element = ForumCategorySection(
                        category = Category(
                            nodeId = 0L,
                            parentId = 0L,
                            title = "",
                            description = "",
                            displayOrder = -1
                        ),
                        forums = rootForums
                    )
                )
            }
            addAll(elements = categorySections)
        }
    }

    /**
     * 递归收集指定分区下的全部直属与子分区可见版块
     * @param userId 用户 ID
     * @param categoryId 分区节点 ID
     * @return 去重且保持展示顺序的 [Forum] 列表
     */
    private suspend fun collectForumsUnderCategory(
        userId: UserId,
        categoryId: Long
    ): List<Forum> = coroutineScope {
        val directForumsDeferred = async {
            fetchAllPages { page ->
                getChildForumsWithPage(
                    userId = userId,
                    categoryNodeId = categoryId,
                    page = page,
                    perPage = DIRECTORY_BATCH_PAGE_SIZE
                )
            }
        }
        val subCategoriesDeferred = async {
            fetchAllPages { page ->
                getCategoriesWithPage(
                    userId = userId,
                    parentCategoryId = categoryId,
                    page = page,
                    perPage = DIRECTORY_BATCH_PAGE_SIZE
                )
            }
        }

        val directForums = directForumsDeferred.await()
        val subCategories = subCategoriesDeferred.await()
        val nestedForums = subCategories.map { subCategory ->
            async {
                collectForumsUnderCategory(
                    userId = userId,
                    categoryId = subCategory.nodeId
                )
            }
        }.awaitAll().flatten()

        (directForums + nestedForums).distinctBy { it.nodeId }
    }

    /**
     * 循环拉取某一目录接口的全部页面并合并节点列表
     * @param fetchPage 按页码拉取单页 [ForumBody] 的挂起函数
     * @return 合并后的完整节点列表
     */
    private suspend fun <T : ForumsNode> fetchAllPages(
        fetchPage: suspend (page: Int) -> ForumBody<T>
    ): List<T> {
        val first = fetchPage(1)
        if (first.page.lastPage <= 1) return first.nodes
        return buildList {
            addAll(elements = first.nodes)
            for (page in 2..first.page.lastPage) {
                addAll(elements = fetchPage(page).nodes)
            }
        }
    }

    /**
     * 获取根分区或指定分区的直属子分区 (Paging 3 多页)
     * @param userId 用户 ID (游客传 0)
     * @param parentCategoryId 父分区节点 ID (0 表示根分区)
     * @param pageSize 每页条数
     * @return [Pager] 分区分页器
     */
    fun categories(
        userId: UserId,
        parentCategoryId: Long = 0L,
        pageSize: Int = DEFAULT_PAGE_SIZE
    ): Pager<Int, Category> =
        createPager(pageSize = pageSize) { page, perPage ->
            getCategoriesWithPage(
                userId = userId,
                parentCategoryId = parentCategoryId,
                page = page,
                perPage = perPage
            )
        }

    /**
     * 获取指定分区的直属普通版块 (Paging 3 多页)
     * @param userId 用户 ID (游客传 0)
     * @param categoryNodeId 分区节点 ID (传 0 获取根目录无分区版块)
     * @param pageSize 每页条数
     * @return [Pager] 版块分页器
     */
    fun childForums(
        userId: UserId,
        categoryNodeId: Long = 0L,
        pageSize: Int = DEFAULT_PAGE_SIZE
    ): Pager<Int, Forum> =
        createPager(pageSize = pageSize) { page, perPage ->
            getChildForumsWithPage(
                userId = userId,
                categoryNodeId = categoryNodeId,
                page = page,
                perPage = perPage
            )
        }

    /**
     * 单页获取根分区或指定分区的直属子分区
     * GET /api/app-forums/categories 或 GET /api/app-forums/{node_id}/categories
     * @param userId 用户 ID (游客传 0)
     * @param parentCategoryId 父分区节点 ID (0 表示根分区)
     * @param page 页码 (从 1 开始)
     * @param perPage 每页条数
     * @return [ForumBody] 分区分页结果
     */
    suspend fun getCategoriesWithPage(
        userId: UserId,
        parentCategoryId: Long = 0L,
        page: Int = 1,
        perPage: Int = DEFAULT_PAGE_SIZE
    ): ForumBody<Category> {
        val path =
            if (parentCategoryId > 0L) "/$parentCategoryId/categories"
            else "/categories"
        return getNodeWithPage(
            userId = userId,
            path = path,
            page = page,
            perPage = perPage
        )
    }

    /**
     * 单页获取指定分区的直属普通版块
     * GET /api/app-forums/{node_id}/forums
     * @param userId 用户 ID (游客传 0)
     * @param categoryNodeId 分区节点 ID (传 0 获取根目录无分区版块)
     * @param page 页码 (从 1 开始)
     * @param perPage 每页条数
     * @return [ForumBody] 版块分页结果
     */
    suspend fun getChildForumsWithPage(
        userId: UserId,
        categoryNodeId: Long = 0L,
        page: Int = 1,
        perPage: Int = DEFAULT_PAGE_SIZE
    ): ForumBody<Forum> = getNodeWithPage(
        userId = userId,
        path = "/$categoryNodeId/forums",
        page = page,
        perPage = perPage
    )

    /**
     * 获取指定版块详情
     * GET /api/app-forums/{node_id}
     * @param userId 用户 ID (游客传 0)
     * @param nodeId 版块节点 ID
     * @return [ForumDetail] 版块详情
     */
    suspend fun getForumDetail(
        userId: UserId,
        nodeId: Long
    ): ForumDetail = clientProvider(userId)
        .get(urlString = "$baseApiUrl/app-forums/$nodeId")
        .decodeApiData<ForumDetailBody>()
        .forum

    /**
     * 获取当前用户固定的可见版块列表
     * GET /api/app-forums/pinned
     * @param userId 当前登录用户 ID
     * @return 按自定义顺序排列的 [Forum] 列表
     */
    suspend fun getPinnedForums(userId: UserId): List<Forum> =
        clientProvider(userId)
            .get(urlString = "$baseApiUrl/app-forums/pinned")
            .decodeApiData<PinnedForumsBody>()
            .nodes

    /**
     * 固定指定版块或调整已固定版块的排序位置
     * POST /api/app-forums/{node_id}/pin
     * @param userId 当前登录用户 ID
     * @param nodeId 版块节点 ID
     * @param displayOrder 目标排序位置 (从 0 开始)
     * @return [PinForumResult] 固定结果与实际落盘顺序
     */
    suspend fun pinForum(
        userId: UserId,
        nodeId: Long,
        displayOrder: Int = 0
    ): PinForumResult = clientProvider(userId)
        .submitForm(
            url = "$baseApiUrl/app-forums/$nodeId/pin",
            formParameters = Parameters.build {
                append(name = "display_order", value = displayOrder.toString())
            }
        )
        .decodeApiData()

    /**
     * 取消固定指定版块
     * DELETE /api/app-forums/{node_id}/pin
     * @param userId 当前登录用户 ID
     * @param nodeId 版块节点 ID
     * @return [UnpinForumResult] 取消固定结果
     */
    suspend fun unpinForum(
        userId: UserId,
        nodeId: Long
    ): UnpinForumResult = clientProvider(userId)
        .delete(urlString = "$baseApiUrl/app-forums/$nodeId/pin")
        .decodeApiData()

    /**
     * 关注版块或更新通知设置
     * POST /api/app-forums/{node_id}/watch
     * @param userId 当前登录用户 ID
     * @param nodeId 版块节点 ID
     * @param notify 通知类型
     * @param sendAlert 是否发送站内提醒
     * @param sendEmail 是否发送邮件
     * @return [ForumWatchResult] 实际生效的关注设置
     */
    suspend fun watchForum(
        userId: UserId,
        nodeId: Long,
        notify: ForumWatchNotify = ForumWatchNotify.THREAD,
        sendAlert: Boolean = true,
        sendEmail: Boolean = false
    ): ForumWatchResult = clientProvider(userId)
        .submitForm(
            url = "$baseApiUrl/app-forums/$nodeId/watch",
            formParameters = Parameters.build {
                append(name = "notify", value = notify.value)
                append(name = "send_alert", value = if (sendAlert) "1" else "0")
                append(name = "send_email", value = if (sendEmail) "1" else "0")
            }
        )
        .decodeApiData()

    /**
     * 取消关注指定版块
     * DELETE /api/app-forums/{node_id}/watch
     * @param userId 当前登录用户 ID
     * @param nodeId 版块节点 ID
     * @return [ForumWatchResult] 取消关注后的状态
     */
    suspend fun unwatchForum(
        userId: UserId,
        nodeId: Long
    ): ForumWatchResult = clientProvider(userId)
        .delete(urlString = "$baseApiUrl/app-forums/$nodeId/watch")
        .decodeApiData()

    /**
     * 获取当前用户在版块内可用的主题前缀
     * GET /api/app-forums/{node_id}/prefixes
     * @param userId 当前登录用户 ID
     * @param nodeId 版块节点 ID
     * @return [ThreadPrefixData] 版块前缀配置
     */
    suspend fun getForumPrefixes(
        userId: UserId,
        nodeId: Long
    ): ThreadPrefixData = clientProvider(userId)
        .get(urlString = "$baseApiUrl/app-forums/$nodeId/prefixes")
        .decodeApiData()

    /**
     * 构造统一配置的版块目录 Pager
     * @param pageSize 固定每页条数 (与 initialLoadSize 保持一致, 避免页码偏移错乱)
     * @param fetchPage 按页请求后端的回调
     * @return [Pager] 分页器
     */
    private fun <T : ForumsNode> createPager(
        pageSize: Int,
        fetchPage: suspend (page: Int, perPage: Int) -> ForumBody<T>
    ): Pager<Int, T> = Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                prefetchDistance = DEFAULT_PREFETCH_DISTANCE,
                enablePlaceholders = false,
                maxSize = pageSize * MAX_CACHED_PAGES
            ),
            pagingSourceFactory = {
                ForumPagingSource(
                    pageSize = pageSize,
                    fetchPage = fetchPage
                )
            }
        )

    /**
     * 请求单一类型节点分页接口并解包为 [ForumBody]
     * @param userId 用户 ID (游客传 0)
     * @param path 相对 /app-forums 的子路径
     * @param page 页码
     * @param perPage 每页条数
     * @return [ForumBody] 当前页数据与分页信息
     */
    private suspend inline fun <reified T : ForumsNode> getNodeWithPage(
        userId: UserId,
        path: String,
        page: Int,
        perPage: Int
    ): ForumBody<T> = clientProvider(userId)
        .get(urlString = "$baseApiUrl/app-forums$path") {
            parameter(key = "page", value = page)
            parameter(key = "per_page", value = perPage)
        }
        .decodeApiData()
}

/**
 * 按用户登录态选择对应 Ktor 客户端
 * @param userId 用户 ID (大于 0 使用鉴权客户端, 否则使用公开客户端)
 * @return [HttpClient] 实例
 */
private suspend fun defaultForumClient(userId: UserId): HttpClient {
    return if (userId > 0)
        KtorClient.getUserClient(userId = userId)
    else KtorClient.publicClient
}