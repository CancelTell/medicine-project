package com.example.medicineproject.data.store

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

actual fun createKeyValueStore(): KeyValueStore = DesktopKeyValueStore

private object DesktopKeyValueStore : KeyValueStore {
    private val directory = Path.of(System.getProperty("user.home"), ".medicineproject")
    private fun file(key: String): Path {
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(Charsets.UTF_8))
        return directory.resolve(digest.joinToString("") { "%02x".format(it) })
    }

    @Synchronized
    override fun getString(key: String): String? {
        val path = file(key)
        return if (Files.isRegularFile(path)) Files.readString(path) else null
    }

    @Synchronized
    override fun putString(key: String, value: String) {
        write(file(key), value)
    }

    @Synchronized
    override fun remove(key: String) {
        Files.deleteIfExists(file(key))
    }

    private fun write(path: Path, value: String) {
        Files.createDirectories(directory)
        val temporary = Files.createTempFile(directory, "store-", ".tmp")
        try {
            Files.writeString(temporary, value)
            Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temporary)
        }
    }
}
