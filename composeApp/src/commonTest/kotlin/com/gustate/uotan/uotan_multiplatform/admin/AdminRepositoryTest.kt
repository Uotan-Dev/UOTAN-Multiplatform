package com.gustate.uotan.uotan_multiplatform.admin

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** 以 AdminController/ModerationService 白名单字段验证管理契约。 */
class AdminRepositoryTest {
    @Test
    fun queueUsesConfirmedPagingParameters() = runTest {
        var actual = emptyMap<String, String>()
        val repository = AdminRepository { userId, method, action, parameters ->
            assertEquals(3059, userId)
            assertEquals("GET", method)
            assertEquals("queue", action)
            actual = parameters
            queueFixture
        }
        val result = repository.queue(3059, "thread", 2)
        assertEquals("thread", actual["type"])
        assertEquals("asc", actual["direction"])
        assertEquals("2", actual["page"])
        assertEquals(7L, result.items.single().contentId)
        assertTrue(result.page.hasMore)
    }

    @Test
    fun reviewMapsRejectToBackendAction() = runTest {
        var actual = emptyMap<String, String>()
        val repository = AdminRepository { _, method, action, parameters ->
            assertEquals("POST", method)
            assertEquals("review", action)
            actual = parameters
            reviewFixture
        }
        repository.review(3059, item, approve = false, reason = "违规")
        assertEquals("reject", actual["action"])
        assertEquals("7", actual["content_id"])
    }

    @Test
    fun preservesPermissionError() = runTest {
        val repository = AdminRepository { _, _, _, _ -> errorFixture }
        val error = assertFailsWith<AdminApiException> { repository.queue(1, "", 1) }
        assertEquals("moderation_error", error.errorCode)
        assertEquals("需要版主权限", error.message)
    }

    private companion object {
        val item = ModerationItem("thread", 7, 3, "作者", "待审核主题", 1, nodeId = 2, state = "moderated")
        val queueFixture = """{"status":"success","userId":3059,"data":{"page":{"currentPage":2,"lastPage":3,"perPage":20,"shown":1,"total":41,"hasMore":true},"items":[{"type":"thread","contentId":7,"userId":3,"username":"作者","title":"待审核主题","contentDate":1,"nodeId":2,"state":"moderated"}]}}"""
        val reviewFixture = """{"status":"success","userId":3059,"data":{"type":"thread","contentId":7,"action":"reject","processed":true}}"""
        val errorFixture = """{"status":"error","userId":1,"data":{"httpCode":403,"errorCode":"moderation_error","message":"需要版主权限"}}"""
    }
}
