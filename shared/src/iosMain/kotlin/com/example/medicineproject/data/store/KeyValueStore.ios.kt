package com.example.medicineproject.data.store

import platform.Foundation.NSUserDefaults
import kotlinx.cinterop.ExperimentalForeignApi

actual fun createKeyValueStore(): KeyValueStore = AppleKeyValueStore

@OptIn(ExperimentalForeignApi::class)
private object AppleKeyValueStore : KeyValueStore {
    private val preferences = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? = preferences.stringForKey("medicine:$key")

    override fun putString(key: String, value: String) {
        preferences.setObject(value, forKey = "medicine:$key")
    }

    override fun remove(key: String) {
        preferences.removeObjectForKey("medicine:$key")
    }
}
