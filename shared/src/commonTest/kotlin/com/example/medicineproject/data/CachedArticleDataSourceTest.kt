package com.example.medicineproject.data

import com.example.medicineproject.data.datasource.ArticleDataSource
import com.example.medicineproject.data.datasource.CachedArticleDataSource
import com.example.medicineproject.data.dto.ArticleSearchDto
import com.example.medicineproject.data.dto.ArticleSummaryDto
import com.example.medicineproject.data.store.KeyValueStore
import com.example.medicineproject.domain.errors.LoadException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CachedArticleDataSourceTest {
    @Test
    fun loadedPageDetailAndLinksSurviveSourceRecreationWithoutNetwork() = runTest {
        val store = MemoryStore()
        val network = Source()
        val dispatcher = StandardTestDispatcher(testScheduler)
        val online = CachedArticleDataSource(network, store, dispatcher)
        val page = online.search("medicine", 0, 20)
        val summaries = online.summaries(page.ids)
        val record = online.publicationRecord("1")
        val links = online.relatedIds("1")
        network.failure = LoadException.NoConnection()
        val offline = CachedArticleDataSource(network, store, dispatcher)
        assertEquals(page, offline.search("medicine", 0, 20))
        assertEquals(summaries, offline.summaries(listOf("1")))
        assertEquals(record, offline.publicationRecord("1"))
        assertEquals(links, offline.relatedIds("1"))
        assertFailsWith<LoadException.NoConnection> { offline.search("medicine", 20, 20) }
        assertFailsWith<LoadException.NoConnection> { offline.search("cancer", 0, 20) }
        assertFailsWith<LoadException.NoConnection> { offline.publicationRecord("2") }
    }

    @Test
    fun timeoutUsesCacheButServerFailureAndCancellationAreNotHidden() = runTest {
        val network = Source()
        val cached = CachedArticleDataSource(network, MemoryStore(), StandardTestDispatcher(testScheduler))
        val page = cached.search("medicine", 0, 20)
        network.failure = LoadException.Timeout()
        assertEquals(page, cached.search("medicine", 0, 20))
        network.failure = LoadException.Server(503)
        assertFailsWith<LoadException.Server> { cached.search("medicine", 0, 20) }
        network.failure = CancellationException("Closed")
        assertFailsWith<CancellationException> { cached.search("medicine", 0, 20) }
    }

    @Test
    fun corruptCacheDoesNotBecomeAnEmptyPageAndFailedWritesDoNotLoseNetworkData() = runTest {
        val store = MemoryStore()
        val network = Source()
        val cached = CachedArticleDataSource(network, store, StandardTestDispatcher(testScheduler))
        cached.search("medicine", 0, 20)
        store.values.keys.toList().forEach { store.values[it] = "broken JSON" }
        network.failure = LoadException.NoConnection()
        assertFailsWith<LoadException.NoConnection> { cached.search("medicine", 0, 20) }
        network.failure = null
        store.failWrites = true
        assertEquals(listOf("1"), cached.search("medicine", 0, 20).ids)
    }

    private class MemoryStore : KeyValueStore {
        val values = mutableMapOf<String, String>()
        var failWrites = false
        override fun getString(key: String) = values[key]
        override fun putString(key: String, value: String) {
            if (failWrites) error("Storage full")
            values[key] = value
        }
        override fun remove(key: String) { values.remove(key) }
    }

    private class Source : ArticleDataSource {
        var failure: Exception? = null
        private fun check() { failure?.let { throw it } }
        override suspend fun search(query: String, offset: Int, limit: Int): ArticleSearchDto {
            check()
            return ArticleSearchDto("1", listOf("1"))
        }
        override suspend fun summaries(ids: List<String>): List<ArticleSummaryDto> {
            check()
            return ids.map { ArticleSummaryDto(it, "Article $it") }
        }
        override suspend fun relatedIds(id: String): List<String> { check(); return listOf("2") }
        override suspend fun publicationRecord(id: String): String { check(); return "Record $id" }
    }
}
