import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import groovy.json.JsonOutput
import java.io.OutputStream
import java.security.DigestInputStream
import java.security.MessageDigest

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

tasks.withType<Sync>().matching {
    it.name in setOf("jsBrowserDistribution", "wasmJsBrowserDistribution")
}.configureEach {
    val workerTemplate = layout.projectDirectory.file("src/offline/service-worker.js")
    inputs.file(workerTemplate)
    filesMatching("index.html") {
        filter { line ->
            line.replace("</body>", "<script>if ('serviceWorker' in navigator) navigator.serviceWorker.register('./service-worker.js');</script></body>")
        }
    }
    doLast {
        val assets = destinationDir.walkTopDown()
            .filter { it.isFile && it.name != "service-worker.js" && it.extension !in setOf("map", "txt") }
            .map { it.relativeTo(destinationDir).invariantSeparatorsPath }
            .sorted().toList()
        val digest = MessageDigest.getInstance("SHA-256")
        for (asset in assets) {
            digest.update(asset.toByteArray())
            destinationDir.resolve(asset).inputStream().use { input ->
                DigestInputStream(input, digest).transferTo(OutputStream.nullOutputStream())
            }
        }
        destinationDir.resolve("service-worker.js").writeText(
            workerTemplate.asFile.readText()
                .replace("__ASSETS__", JsonOutput.toJson(assets))
                .replace("__VERSION__", digest.digest().joinToString("") { "%02x".format(it) })
        )
    }
}

kotlin {
    js {
        browser()
        binaries.executable()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))

            implementation(libs.compose.ui)
        }
    }
}
