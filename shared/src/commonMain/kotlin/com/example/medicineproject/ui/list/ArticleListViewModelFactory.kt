package com.example.medicineproject.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.medicineproject.domain.ArticleRepository
import com.example.medicineproject.navigation.Navigator
import kotlin.reflect.KClass

class ArticleListViewModelFactory(
    private val navigator: Navigator,
    private val repository: ArticleRepository,
    private val readQuery: () -> String = { "" },
    private val onQueryChanged: (String) -> Unit = {},
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
        @Suppress("UNCHECKED_CAST")
        return ArticleListViewModel(
            navigator = navigator,
            repository = repository,
            initialQuery = readQuery(),
            onQueryChanged = onQueryChanged,
        ) as T
    }
}
