package com.gustate.uotan.uotan_multiplatform.content.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.gustate.uotan.uotan_multiplatform.content.model.ContentPage
import kotlinx.coroutines.CancellationException

/**
 * 将 UotanExtra 有界页交给 Paging 3 调度，ViewModel 不保存页码或拼接列表。
 * 固定 per_page，避免 Refresh 默认三倍 loadSize 改变偏移量，造成 append 跳项。
 */
class ContentPagingSource<T : Any>(
    private val pageSize: Int = 20,
    private val fetchPage: suspend (page: Int, perPage: Int) -> ContentPage<T>
) : PagingSource<Int, T>() {

    /** 使用锚点所在页恢复刷新位置；首尾页和未加载锚点均可安全处理。 */
    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        val anchor = state.anchorPosition ?: return null
        val page = state.closestPageToPosition(anchorPosition = anchor) ?: return null
        return page.prevKey?.plus(other = 1) ?: page.nextKey?.minus(other = 1)
    }

    /** 每次只请求一页；异常交由 LoadState/retry，协程取消必须继续传播。 */
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        return try {
            val requestedPage = params.key ?: 1
            val result = fetchPage(requestedPage, pageSize)
            val info = result.page
            check(info.currentPage == requestedPage && info.perPage == pageSize) {
                "服务端分页参数与请求不一致"
            }
            check(!info.hasMore || (result.items.isNotEmpty() && info.currentPage < info.lastPage)) {
                "服务端返回了无法继续加载的分页信息"
            }
            LoadResult.Page(
                data = result.items,
                prevKey = if (requestedPage > 1) requestedPage - 1 else null,
                nextKey = if (info.hasMore) info.currentPage + 1 else null
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            LoadResult.Error(throwable = exception)
        }
    }
}
