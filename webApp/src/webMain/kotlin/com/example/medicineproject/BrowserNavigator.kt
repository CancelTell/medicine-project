package com.example.medicineproject

import com.example.medicineproject.navigation.Navigator
import com.example.medicineproject.navigation.Screen

private fun address(): String = js("location.hash")
private fun savedPath(): String = js("(history.state && history.state.medicinePath) || ''")
private fun depth(): Int = js("(history.state && history.state.medicineUrl === location.hash && history.state.medicineDepth) || 0")
private fun push(path: String, url: String, depth: Int): Unit =
    js("history.pushState({medicinePath:path, medicineUrl:url, medicineDepth:depth}, '', url)")
private fun replace(path: String, url: String, depth: Int): Unit =
    js("history.replaceState({medicinePath:path, medicineUrl:url, medicineDepth:depth}, '', url)")
private fun goBack(): Unit = js("history.back()")
private fun onAddressChanged(listener: () -> Unit): Unit =
    js("(() => { window.addEventListener('popstate', listener); window.addEventListener('hashchange', listener); })()")

private fun stackFromAddress(): List<Screen> {
    val root = listOf(Screen.ArticleList)
    val id = address().removePrefix("#/article/")
    if (id.isEmpty() || id.length > 10 || !id.all { it in '0'..'9' }) return root
    val entries = savedPath().split('/').mapNotNull { item ->
        val parts = item.split(':')
        if (parts.size != 2) return@mapNotNull null
        val entryId = parts[0].toLongOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
        val pmid = parts[1].takeIf { it.isNotEmpty() && it.length <= 10 && it.all { c -> c in '0'..'9' } }
            ?: return@mapNotNull null
        Screen.ArticleDetail(pmid, entryId)
    }
    val valid = entries.lastOrNull()?.id == id && entries.map { it.entryId }.distinct().size == entries.size
    return root + if (valid) entries else listOf(Screen.ArticleDetail(id, 1))
}

class BrowserNavigator : Navigator(stackFromAddress()) {
    init {
        syncAddress(pushEntry = false)
        onAddressChanged { restore(stackFromAddress()) }
    }

    override fun open(screen: Screen) {
        if (screen is Screen.ArticleDetail && (backStack.value.last() as? Screen.ArticleDetail)?.id == screen.id) return
        super.open(screen)
        syncAddress(pushEntry = true)
    }

    override fun back() {
        if (backStack.value.size <= 1) return
        if (depth() > 0) {
            goBack()
        } else {
            restore(listOf(Screen.ArticleList))
            syncAddress(pushEntry = false)
        }
    }

    private fun syncAddress(pushEntry: Boolean) {
        val entries = backStack.value.filterIsInstance<Screen.ArticleDetail>()
        val path = entries.joinToString("/") { "${it.entryId}:${it.id}" }
        val url = entries.lastOrNull()?.let { "#/article/${it.id}" } ?: "#/"
        if (pushEntry) push(path, url, depth() + 1) else replace(path, url, depth())
    }
}
