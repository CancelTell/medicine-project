package com.example.medicineproject.data

import com.example.medicineproject.data.store.AppPreferences
import com.example.medicineproject.data.store.KeyValueStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AppPreferencesTest {
    @Test
    fun preferencesAndFavoritesAreRestoredAndRemovedFavoritesStayRemoved() = runTest {
        val store = MemoryStore()
        val dispatcher = StandardTestDispatcher(testScheduler)
        val preferences = AppPreferences(store, this, dispatcher)
        preferences.setQuery("cancer")
        preferences.toggleTheme()
        preferences.setLanguage("ru")
        preferences.toggleFavorite("1", "Article 1")
        advanceUntilIdle()
        val restored = AppPreferences(store, this, dispatcher)
        assertEquals("cancer", restored.state.value.query)
        assertTrue(restored.state.value.darkTheme)
        assertEquals("ru", restored.state.value.language)
        assertEquals(mapOf("1" to "Article 1"), restored.state.value.favorites)
        restored.toggleFavorite("1", "Article 1")
        advanceUntilIdle()
        assertTrue(AppPreferences(store, this, dispatcher).state.value.favorites.isEmpty())
    }

    @Test
    fun corruptPreferencesUseDefaultsAndFailedWritesKeepCurrentState() = runTest {
        val store = MemoryStore()
        store.value = "invalid JSON"
        val preferences = AppPreferences(store, this, StandardTestDispatcher(testScheduler))
        assertEquals("", preferences.state.value.query)
        store.fail = true
        preferences.setQuery("medicine")
        advanceUntilIdle()
        assertEquals("medicine", preferences.state.value.query)
        assertTrue(preferences.saveFailed.value)
        store.fail = false
        preferences.toggleTheme()
        advanceUntilIdle()
        assertFalse(preferences.saveFailed.value)
    }

    private class MemoryStore : KeyValueStore {
        var value: String? = null
        var fail = false
        override fun getString(key: String): String? = value
        override fun putString(key: String, value: String) {
            if (fail) error("Storage full")
            this.value = value
        }
        override fun remove(key: String) { value = null }
    }
}
