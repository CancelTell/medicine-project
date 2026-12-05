package com.example.medicineproject.navigation

import com.example.medicineproject.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

open class Navigator(initialStack: List<Screen> = listOf(Screen.ArticleList)) {
    private var nextEntryId = initialStack.filterIsInstance<Screen.ArticleDetail>().maxOfOrNull { it.entryId } ?: 0L
    private val _backStack = MutableStateFlow(initialStack)
    val backStack: StateFlow<List<Screen>> = _backStack.asStateFlow()

    open fun open(screen: Screen) {
        val entry = when (screen) {
            is Screen.ArticleDetail -> screen.copy(entryId = ++nextEntryId)
            Screen.ArticleList -> screen
        }
        _backStack.update { it + entry }
    }

    open fun back() {
        _backStack.update { stack -> if (stack.size > 1) stack.dropLast(1) else stack }
    }

    protected fun restore(stack: List<Screen>) {
        require(stack.firstOrNull() == Screen.ArticleList)
        nextEntryId = maxOf(nextEntryId, stack.filterIsInstance<Screen.ArticleDetail>().maxOfOrNull { it.entryId } ?: 0L)
        _backStack.value = stack
    }
}
