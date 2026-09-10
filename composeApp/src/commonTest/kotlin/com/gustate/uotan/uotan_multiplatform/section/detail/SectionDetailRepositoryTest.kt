package com.gustate.uotan.uotan_multiplatform.section.detail

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

/** 验证版块详情复用 app-threads 的 node_id 分页契约。 */
class SectionDetailRepositoryTest {
    @Test
    fun threadsUseNodeAndStablePageSize() = runTest {
        var actual = emptyMap<String, String>()
        val repository = SectionDetailRepository { parameters ->
            actual = parameters
            Json.parseToJsonElement("""{"page":{"currentPage":2,"lastPage":2,"perPage":20,"shown":1,"total":21,"hasMore":false},"threads":[{"threadId":9,"nodeId":11,"userId":3,"username":"作者","title":"版块主题","type":"discussion","postDate":1,"lastPostDate":2,"viewCount":3,"replyCount":4,"reactionScore":5,"url":"https://www.uotan.cn/threads/9/"}]}""")
        }
        val result = repository.threads(11, 2)
        assertEquals("11", actual["node_id"])
        assertEquals("2", actual["page"])
        assertEquals("20", actual["per_page"])
        assertEquals(9L, result.threads.single().threadId)
    }
}
