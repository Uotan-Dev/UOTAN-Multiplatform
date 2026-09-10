package com.gustate.uotan.uotan_multiplatform.search

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** 锁定 SearchController 的历史数组及 snake_case 数据库字段。 */
class SearchRepositoryTest {
    @Test
    fun historyDecodesDatabaseRows() = runTest {
        val repository = SearchRepository { userId, operation, parameters ->
            assertEquals(3059, userId)
            assertEquals("history", operation)
            assertEquals(emptyMap(), parameters)
            """{"status":"success","userId":3059,"data":[{"user_id":3059,"keyword":"KMP","search_at":123}] }"""
        }
        val item = repository.history(3059).single()
        assertEquals("KMP", item.keyword)
        assertEquals(123, item.searchAt)
    }

    @Test
    fun addSendsOnlyKeyword() = runTest {
        var actual = emptyMap<String, String>()
        val repository = SearchRepository { _, operation, parameters ->
            assertEquals("add", operation)
            actual = parameters
            """{"status":"success","userId":3059,"data":{}}"""
        }
        repository.add(3059, "Compose")
        assertEquals(mapOf("keyword" to "Compose"), actual)
    }

    @Test
    fun queryEncodingCannotEscapeParameter() {
        assertEquals("KMP%20%26%20Compose", encodeQuery("KMP & Compose"))
        assertEquals("%E6%9F%9A%E5%9D%9B", encodeQuery("柚坛"))
    }
}
