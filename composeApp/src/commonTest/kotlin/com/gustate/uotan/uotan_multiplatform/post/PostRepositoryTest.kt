package com.gustate.uotan.uotan_multiplatform.post

import androidx.paging.PagingSource
import com.gustate.uotan.uotan_multiplatform.main.section.SectionNode
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

/** 以 UotanExtra Controller/Service 白名单字段验证发布主题契约。 */
class PostRepositoryTest {
    /** 节点选择器显式发送 parent_id 并固定使用 Paging 3 的二十条页长。 */
    @Test
    fun nodesUseLayeredPagingContract() = runTest {
        var parameters = emptyMap<String, String>()
        val repository = PostRepository(
            nodeRequest = {
                parameters = it
                nodeFixture
            },
            createRequest = { _, _ -> error("not used") },
        )
        val source = repository.nodesPagingSource(parentId = 10)
        val page = assertIs<PagingSource.LoadResult.Page<Int, SectionNode>>(
            source.load(
                PagingSource.LoadParams.Refresh(
                    key = null,
                    loadSize = 60,
                    placeholdersEnabled = false,
                ),
            ),
        )
        assertEquals(expected = "10", actual = parameters["parent_id"])
        assertEquals(expected = "20", actual = parameters["per_page"])
        assertEquals(expected = 11L, actual = page.data.single().nodeId)
    }

    /** 发布请求按需追加服务端已确认的前缀与附件 Key，不发送空可选字段。 */
    @Test
    fun createThreadSendsOnlyConfirmedFields() = runTest {
        var actualUserId = 0
        var actual = emptyMap<String, String>()
        val repository = PostRepository(
            nodeRequest = { error("not used") },
            createRequest = { userId, parameters ->
                actualUserId = userId
                actual = parameters
                successFixture
            },
        )
        val result = repository.createThread(
            userId = 3059,
            nodeId = 11,
            title = "真实主题标题",
            message = "真实主题正文",
        )
        assertEquals(expected = 3059, actual = actualUserId)
        assertEquals(
            expected = setOf("node_id", "title", "message"),
            actual = actual.keys,
        )
        assertEquals(expected = "11", actual = actual["node_id"])
        assertEquals(expected = 99L, actual = result.thread.threadId)
        assertEquals(expected = "visible", actual = result.state)
    }

    @Test
    fun createThreadAppendsPrefixAndAttachmentKey() = runTest {
        var actual = emptyMap<String, String>()
        val repository = PostRepository(
            nodeRequest = { error("not used") },
            createRequest = { _, parameters -> actual = parameters; successFixture },
        )
        repository.createThread(
            userId = 3059,
            nodeId = 11,
            title = "真实主题标题",
            message = "真实主题正文",
            prefixId = 7,
            attachmentKey = "key-1",
        )
        assertEquals("7", actual["prefix_id"])
        assertEquals("key-1", actual["attachment_key"])
    }

    @Test
    fun prefixesDecodeVerboseCamelCaseFields() = runTest {
        val repository = PostRepository(
            nodeRequest = { error("not used") },
            createRequest = { _, _ -> error("not used") },
            forumRequest = { _, _ -> prefixFixture },
        )
        val data = repository.prefixes(3059, 11)
        assertEquals(true, data.required)
        assertEquals(7L, data.prefixes.single().prefixId)
        assertEquals(true, data.prefixes.single().isUsable)
    }

    /** 字段或权限错误保留统一 errorCode 与后端业务文案。 */
    @Test
    fun createThreadPreservesBusinessError() = runTest {
        val repository = PostRepository(
            nodeRequest = { error("not used") },
            createRequest = { _, _ -> errorFixture },
        )
        val error = assertFailsWith<PostApiException> {
            repository.createThread(3059, 11, "标题", "正文")
        }
        assertEquals(expected = "content_error", actual = error.errorCode)
        assertEquals(expected = "请输入有效的主题标题", actual = error.message)
    }

    private companion object {
        val nodeFixture = Json.parseToJsonElement(
            """{"page":{"currentPage":1,"lastPage":1,"perPage":20,"shown":1,"total":1,"hasMore":false},"nodes":[{"nodeId":11,"parentId":10,"title":"设备交流","description":"讨论设备","type":"Forum","displayOrder":1,"childCount":0}]}""",
        )
        val successFixture = """
            {"status":"success","userId":3059,"data":{"thread":{
              "threadId":99,"nodeId":11,"userId":3059,"username":"汩柏松",
              "title":"真实主题标题","type":"discussion","postDate":1,"lastPostDate":1,
              "viewCount":0,"replyCount":0,"reactionScore":0,"url":"https://www.uotan.cn/threads/99/"
            },"state":"visible"}}
        """.trimIndent()
        val errorFixture = """
            {"status":"error","userId":3059,"data":{
              "httpCode":400,"errorCode":"content_error","message":"请输入有效的主题标题"
            }}
        """.trimIndent()
        val prefixFixture = """{"status":"success","userId":3059,"data":{"nodeId":11,"required":true,"defaultPrefixId":7,"prefixes":[{"prefixId":7,"prefixGroupId":2,"displayOrder":1,"materializedOrder":1,"title":"求助","description":"","usageHelp":"","isUsable":true,"groupId":2}]}}"""
    }
}
