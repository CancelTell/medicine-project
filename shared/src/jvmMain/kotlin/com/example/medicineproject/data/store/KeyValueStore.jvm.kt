package com.example.medicineproject.data.store

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.Properties

actual fun createKeyValueStore(): KeyValueStore = DesktopKeyValueStore

private object DesktopKeyValueStore : KeyValueStore {
    private val directory = Path.of(System.getProperty("user.home"), ".medicineproject")
    private val path = directory.resolve("store.properties")

    private fun read(): Properties = Properties().apply {
        if (Files.isRegularFile(path)) Files.newInputStream(path).use { load(it) }
    }

    @Synchronized
    override fun getString(key: String): String? = read().getProperty(key)

    @Synchronized
    override fun putString(key: String, value: String) {
        val properties = read()
        properties.setProperty(key, value)
        write(properties)
    }

    @Synchronized
    override fun remove(key: String) {
        val properties = read()
        properties.remove(key)
        write(properties)
    }

    private fun write(properties: Properties) {
        Files.createDirectories(directory)
        val temporary = Files.createTempFile(directory, "store-", ".tmp")
        try {
            Files.newOutputStream(temporary).use { properties.store(it, null) }
            Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temporary)
        }
    }
}
