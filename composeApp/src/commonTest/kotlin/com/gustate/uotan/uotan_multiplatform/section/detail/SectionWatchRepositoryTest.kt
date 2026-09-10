package com.gustate.uotan.uotan_multiplatform.section.detail

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** 锁定版块关注的通知参数与 DELETE 取消语义。 */
class SectionWatchRepositoryTest {
    @Test
    fun watchAndUnwatchUseNormalizedContract() = runTest {
        val calls = mutableListOf<Call>()
        val repository = SectionWatchRepository { userId, nodeId, delete, parameters ->
            calls += Call(userId, nodeId, delete, parameters)
            if (delete) unwatchFixture else watchFixture
        }
        val watched = repository.watch(3059, 11)
        val unwatched = repository.unwatch(3059, 11)

        assertEquals(mapOf("notify" to "thread", "send_alert" to "1", "send_email" to "0"), calls[0].parameters)
        assertEquals(true, calls[1].delete)
        assertEquals(true, watched.watched)
        assertEquals(false, unwatched.watched)
    }

    private data class Call(val userId: Int, val nodeId: Long, val delete: Boolean, val parameters: Map<String, String>)

    private companion object {
        val watchFixture = """{"status":"success","userId":3059,"data":{"nodeId":11,"watched":true,"notify":"thread","sendAlert":true,"sendEmail":false}}"""
        val unwatchFixture = """{"status":"success","userId":3059,"data":{"nodeId":11,"watched":false}}"""
    }
}
