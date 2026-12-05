package com.example.medicineproject.data.store

import android.content.Context

object AndroidStoreContext {
    var value: Context? = null
}

actual fun createKeyValueStore(): KeyValueStore {
    val context = requireNotNull(AndroidStoreContext.value) { "Initialize storage in Application.onCreate" }
    val preferences = context.getSharedPreferences("medicine", Context.MODE_PRIVATE)
    return object : KeyValueStore {
        override fun getString(key: String): String? = preferences.getString(key, null)

        override fun putString(key: String, value: String) {
            preferences.edit().putString(key, value).apply()
        }

        override fun remove(key: String) {
            preferences.edit().remove(key).apply()
        }
    }
}
