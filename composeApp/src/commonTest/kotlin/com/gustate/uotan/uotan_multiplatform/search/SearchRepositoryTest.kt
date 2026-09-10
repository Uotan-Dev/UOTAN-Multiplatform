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
    fun nativeSearchUsesSnakeCasePagingAndDecodesSearchId() = runTest {
        var actual = emptyMap<String, String>()
        val repository = SearchRepository { _, operation, parameters ->
            assertEquals("results", operation)
            actual = parameters
            nativeSearchFixture
        }
        val result = repository.search(3059, "KMP")
        assertEquals("KMP", actual["keywords"])
        assertEquals("20", actual["per_page"])
        assertEquals(77L, result.search?.searchId)
        assertEquals(9L, result.results.single().id)
    }

    private companion object {
        val nativeSearchFixture = """{"status":"success","userId":3059,"data":{"search":{"searchId":77,"resultCount":1,"searchQuery":"KMP"},"results":[{"type":"thread","id":9,"result":{"threadId":9,"title":"KMP 主题"}}],"page":{"currentPage":1,"lastPage":1,"perPage":20,"shown":1,"total":1,"hasMore":false}}}"""
    }
}
