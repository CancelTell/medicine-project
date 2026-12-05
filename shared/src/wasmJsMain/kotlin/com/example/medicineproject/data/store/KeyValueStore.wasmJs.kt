package com.example.medicineproject.data.store

actual fun createKeyValueStore(): KeyValueStore = BrowserKeyValueStore

private object BrowserKeyValueStore : KeyValueStore {
    override fun getString(key: String): String? = readLocal(key)
    override fun putString(key: String, value: String) = writeLocal(key, value)
    override fun remove(key: String) = removeLocal(key)
}

private fun readLocal(key: String): String? = js("localStorage.getItem('medicine:' + key)")
private fun writeLocal(key: String, value: String): Unit = js("localStorage.setItem('medicine:' + key, value)")
private fun removeLocal(key: String): Unit = js("localStorage.removeItem('medicine:' + key)")
