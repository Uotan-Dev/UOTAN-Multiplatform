package com.gustate.uotan.uotan_multiplatform.main.section

import androidx.paging.PagingSource
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** 用后端 nodes 白名单字段验证分层目录与 Paging 3 参数。 */
class SectionRepositoryTest {
    /** 根目录必须显式请求 parent_id=0，并保留服务端顺序。 */
    @Test
    fun rootsDecodeSingleLevel() = runTest {
        var actual = emptyMap<String, String>()
        val repository = SectionRepository { parameters ->
            actual = parameters
            rootFixture
        }
        val page = repository.roots()
        assertEquals(expected = "0", actual = actual["parent_id"])
        assertEquals(expected = "100", actual = actual["per_page"])
        assertEquals(expected = listOf(10L, 20L), actual = page.items.map { it.nodeId })
        assertEquals(expected = "Category", actual = page.items.first().type)
    }

    /** 子目录固定二十条分页，不递归请求孙节点。 */
    @Test
    fun childrenUsePagingContract() = runTest {
        var actual = emptyMap<String, String>()
        val repository = SectionRepository { parameters ->
            actual = parameters
            childFixture
        }
        val source = repository.children(parentId = 10).pagingSourceFactory()
        val page = assertIs<PagingSource.LoadResult.Page<Int, SectionNode>>(
            source.load(
                PagingSource.LoadParams.Refresh(
                    key = null,
                    loadSize = 60,
                    placeholdersEnabled = false,
                ),
            ),
        )
        assertEquals(expected = "10", actual = actual["parent_id"])
        assertEquals(expected = "20", actual = actual["per_page"])
        assertEquals(expected = 11L, actual = page.data.single().nodeId)
        assertEquals(expected = 2, actual = page.nextKey)
    }

    private companion object {
        val rootFixture = Json.parseToJsonElement(
            """{"page":{"currentPage":1,"lastPage":1,"perPage":100,"shown":2,"total":2,"hasMore":false},"nodes":[{"nodeId":10,"parentId":0,"title":"设备","description":"设备版块","type":"Category","displayOrder":1,"childCount":2},{"nodeId":20,"parentId":0,"title":"社区","description":"社区版块","type":"Category","displayOrder":2,"childCount":1}]}""",
        )

        val childFixture = Json.parseToJsonElement(
            """{"page":{"currentPage":1,"lastPage":2,"perPage":20,"shown":1,"total":21,"hasMore":true},"nodes":[{"nodeId":11,"parentId":10,"title":"Xiaomi 17 Pro","description":"设备交流","type":"Forum","displayOrder":1,"childCount":0}]}""",
        )
    }
}
