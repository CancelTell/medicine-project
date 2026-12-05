package com.example.medicineproject.data.datasource

import com.example.medicineproject.data.dto.ArticleSearchDto
import com.example.medicineproject.data.dto.ArticleSummaryDto
import com.example.medicineproject.data.store.KeyValueStore
import com.example.medicineproject.domain.errors.LoadException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CachedArticleDataSource(
    private val network: ArticleDataSource,
    private val store: KeyValueStore,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ArticleDataSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun search(query: String, offset: Int, limit: Int): ArticleSearchDto =
        cached("search:${json.encodeToString(listOf(query, offset.toString(), limit.toString()))}") {
            network.search(query, offset, limit)
        }

    override suspend fun summaries(ids: List<String>): List<ArticleSummaryDto> = withContext(dispatcher) {
        if (ids.isEmpty()) return@withContext emptyList()
        try {
            network.summaries(ids).also { articles ->
                articles.forEach { write("summary:${it.id}", it) }
            }
        } catch (error: LoadException) {
            if (!error.canUseCache()) throw error
            ids.distinct().map { read<ArticleSummaryDto>("summary:$it") ?: throw error }
        }
    }

    override suspend fun relatedIds(id: String): List<String> =
        cached("related:$id") { network.relatedIds(id) }

    override suspend fun publicationRecord(id: String): String =
        cached("record:$id") { network.publicationRecord(id) }

    private suspend inline fun <reified T> cached(key: String, crossinline fetch: suspend () -> T): T =
        withContext(dispatcher) {
            try {
                fetch().also { write(key, it) }
            } catch (error: LoadException) {
                if (!error.canUseCache()) throw error
                read<T>(key) ?: throw error
            }
        }

    private fun LoadException.canUseCache(): Boolean =
        this is LoadException.NoConnection || this is LoadException.Timeout

    private inline fun <reified T> read(key: String): T? = storageOrNull {
        store.getString("cache:v1:$key")?.let { json.decodeFromString<T>(it) }
    }

    private inline fun <reified T> write(key: String, value: T) {
        storageOrNull { store.putString("cache:v1:$key", json.encodeToString(value)) }
    }

    private inline fun <T> storageOrNull(block: () -> T): T? = try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (_: Throwable) {
        null
    }
}
