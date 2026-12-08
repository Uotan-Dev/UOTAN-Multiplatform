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

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumBody
import com.gustate.uotan.uotan_multiplatform.forum.model.ForumsNode
import kotlinx.coroutines.CancellationException

/**
 * 板块或分区的分页数据源类
 * @property pageSize 每页条数
 * @property fetchPage 指定 (页码, 每页条数) 并拉取一页数据的回调
 */
class ForumPagingSource<T : ForumsNode>(
    private val pageSize: Int = 20,
    private val fetchPage: suspend (page: Int, perPage: Int) -> ForumBody<T>
) : PagingSource<Int, T>() {

    /**
     * 更新数据时调用
     * @param params 本次拉取的页码
     * @return [LoadResult] 实例
     */
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        try {
            val requestPage = params.key ?: 1
            val result = fetchPage(
                requestPage,
                pageSize
            )
            val pageInfo = result.page
            check(
                value = pageInfo.currentPage == requestPage
                /* && pageInfo.perPage == pageSize 没必要，太严苛了 */
            ) {
                "服务端分页参数与请求参数不一致"
            }
            check(
                value = !pageInfo.hasMore || (result.nodes.isNotEmpty() && pageInfo.currentPage < pageInfo.lastPage)
            ) {
                "服务器返回了无法继续加载的分页信息"
            }
            return LoadResult.Page(
                data = result.nodes,
                prevKey = if (requestPage > 1) requestPage - 1 else null,
                nextKey = if (pageInfo.hasMore) pageInfo.currentPage + 1 else null
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return LoadResult.Error(throwable = e)
        }
    }

    /**
     * 刷新或重载时获取刷新页数
     * @param state 当前列表快照滚动的锚点
     * @return 推荐重新加载的页码
     *     会回滚 null, 即第一页
     */
    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        val anchor = state.anchorPosition ?: return null
        val closestPage = state.closestPageToPosition(anchorPosition = anchor) ?: return null
        return closestPage.prevKey?.plus(other = 1)
            ?: closestPage.nextKey?.minus(other = 1)
    }

}