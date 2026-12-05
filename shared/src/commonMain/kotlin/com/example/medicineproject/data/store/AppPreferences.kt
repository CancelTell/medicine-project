package com.example.medicineproject.data.store

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val PREFERENCES_KEY = "preferences:v1"

@Serializable
data class PreferencesState(
    val query: String = "",
    val darkTheme: Boolean = false,
    val language: String? = null,
    val favorites: Map<String, String> = emptyMap(),
)

class AppPreferences(
    private val store: KeyValueStore,
    private val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private val _state = MutableStateFlow(read())
    val state = _state.asStateFlow()
    private val _saveFailed = MutableStateFlow(false)
    val saveFailed = _saveFailed.asStateFlow()

    fun setQuery(query: String) = update(_state.value.copy(query = query))
    fun toggleTheme() = update(_state.value.copy(darkTheme = !_state.value.darkTheme))
    fun setLanguage(language: String) {
        require(language in setOf("ru", "en"))
        update(_state.value.copy(language = language))
    }

    fun toggleFavorite(id: String, title: String) {
        val current = _state.value
        val favorites = if (id in current.favorites) current.favorites - id else current.favorites + (id to title)
        update(current.copy(favorites = favorites))
    }

    private fun update(next: PreferencesState) {
        _state.value = next
        scope.launch(dispatcher) {
            mutex.withLock {
                try {
                    store.putString(PREFERENCES_KEY, json.encodeToString(_state.value))
                    _saveFailed.value = false
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Throwable) {
                    _saveFailed.value = true
                }
            }
        }
    }

    private fun read(): PreferencesState = try {
        store.getString(PREFERENCES_KEY)?.let { json.decodeFromString<PreferencesState>(it) } ?: PreferencesState()
    } catch (error: CancellationException) {
        throw error
    } catch (_: Throwable) {
        PreferencesState()
    }
}
