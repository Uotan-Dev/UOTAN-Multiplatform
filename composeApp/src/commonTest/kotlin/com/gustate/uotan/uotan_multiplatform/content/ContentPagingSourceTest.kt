package com.gustate.uotan.uotan_multiplatform.content

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.gustate.uotan.uotan_multiplatform.content.model.ContentPage
import com.gustate.uotan.uotan_multiplatform.content.model.ContentPageInfo
import com.gustate.uotan.uotan_multiplatform.content.net.decodeContentResponse
import com.gustate.uotan.uotan_multiplatform.content.paging.ContentPagingSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

/** 使用单页测试夹具验证调度契约；这些数据不会进入应用。 */
class ContentPagingSourceTest {
    /** 首次 loadSize 较大时仍使用固定 per_page，后续页不会产生偏移。 */
    @Test
    fun refreshAndAppendKeepPageSize() = runTest {
        val requests = mutableListOf<Pair<Int, Int>>()
        val source = ContentPagingSource<Int> { page, size ->
            requests.add(page to size)
            fixture(page = page, hasMore = page < 3)
        }
        val first = assertIs<PagingSource.LoadResult.Page<Int, Int>>(
            source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 60, placeholdersEnabled = false))
        )
        assertNull(first.prevKey)
        assertEquals(2, first.nextKey)
        val last = assertIs<PagingSource.LoadResult.Page<Int, Int>>(
            source.load(PagingSource.LoadParams.Append(key = 3, loadSize = 20, placeholdersEnabled = false))
        )
        assertNull(last.nextKey)
        assertEquals(listOf(1 to 20, 3 to 20), requests)
    }

    /** 空响应必须终止加载，不发起自动遍历。 */
    @Test
    fun emptyStopsLoading() = runTest {
        val source = ContentPagingSource<Int> { page, _ -> fixture(page, false, emptyList()) }
        val result = assertIs<PagingSource.LoadResult.Page<Int, Int>>(
            source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))
        )
        assertEquals(emptyList(), result.data)
        assertNull(result.nextKey)
    }

    /** refresh 与 append 的失败可重试同一个 key，不能吞掉取消。 */
    @Test
    fun failureRetryAndCancellation() = runTest {
        var fail = true
        val source = ContentPagingSource<Int> { page, _ ->
            if (fail) error("offline")
            fixture(page, false)
        }
        val refresh = PagingSource.LoadParams.Refresh<Int>(key = null, loadSize = 20, placeholdersEnabled = false)
        val append = PagingSource.LoadParams.Append(key = 2, loadSize = 20, placeholdersEnabled = false)
        assertIs<PagingSource.LoadResult.Error<Int, Int>>(source.load(refresh))
        assertIs<PagingSource.LoadResult.Error<Int, Int>>(source.load(append))
        fail = false
        assertIs<PagingSource.LoadResult.Page<Int, Int>>(source.load(append))
        val cancelled = ContentPagingSource<Int> { _, _ -> throw CancellationException() }
        assertFailsWith<CancellationException> { cancelled.load(refresh) }
    }

    /** 空状态无锚点；首、中、尾页刷新均返回锚点所在页。 */
    @Test
    fun refreshKeyUsesAnchorPage() {
        val source = ContentPagingSource<Int> { page, _ -> fixture(page, false) }
        assertNull(source.getRefreshKey(PagingState(emptyList(), null, PagingConfig(20), 0)))
        for (page in 1..3) {
            val loaded = PagingSource.LoadResult.Page(
                data = listOf(page),
                prevKey = if (page > 1) page - 1 else null,
                nextKey = if (page < 3) page + 1 else null
            )
            assertEquals(page, source.getRefreshKey(PagingState(listOf(loaded), 0, PagingConfig(20), 0)))
        }
    }

    /** 服务端声称还有下一页却返回空页时，显示错误而非无限请求。 */
    @Test
    fun inconsistentPageFails() = runTest {
        val source = ContentPagingSource<Int> { page, _ -> fixture(page, true, emptyList()) }
        assertIs<PagingSource.LoadResult.Error<Int, Int>>(
            source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))
        )
    }

    /** HTTP 错误、业务错误、损坏响应不能被伪装成空列表。 */
    @Test
    fun envelopeFailuresAreNotEmptySuccess() {
        assertFailsWith<IllegalStateException> { decodeContentResponse(503, "server details") }
        assertFailsWith<IllegalStateException> { decodeContentResponse(200, """{"status":"error","data":{}}""") }
        assertFailsWith<IllegalStateException> { decodeContentResponse(200, """{"status":"success"}""") }
        assertEquals("{}", decodeContentResponse(200, """{"status":"success","data":{}}""").toString())
    }

    /** 单页夹具仅用于隔离 PagingSource 行为。 */
    private fun fixture(page: Int, hasMore: Boolean, items: List<Int> = listOf(page)) = ContentPage(
        items = items,
        page = ContentPageInfo(page, 3, 20, items.size, 60, hasMore)
    )
}
