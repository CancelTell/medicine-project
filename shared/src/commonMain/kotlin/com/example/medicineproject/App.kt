package com.example.medicineproject

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.intl.Locale
import com.example.medicineproject.ui.locale.AppLocaleProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.medicineproject.data.ArticleRepositoryImpl
import com.example.medicineproject.data.api.PubMedApi
import com.example.medicineproject.data.datasource.CachedArticleDataSource
import com.example.medicineproject.data.datasource.NetworkArticleDataSource
import com.example.medicineproject.data.network.pubMedHttpClient
import com.example.medicineproject.data.store.AppPreferences
import com.example.medicineproject.data.store.createKeyValueStore
import com.example.medicineproject.domain.ArticleRepository
import com.example.medicineproject.navigation.AppNavDisplay
import com.example.medicineproject.navigation.Navigator
import com.example.medicineproject.navigation.Screen
import com.example.medicineproject.resources.Res
import com.example.medicineproject.resources.app_title
import com.example.medicineproject.resources.preferences_save_failed
import com.example.medicineproject.resources.toggle_theme
import com.example.medicineproject.resources.ic_theme
import com.example.medicineproject.ui.components.AppScaffold
import com.example.medicineproject.ui.components.FavoritesMenu
import com.example.medicineproject.ui.detail.ArticleDetailViewModelFactory
import com.example.medicineproject.ui.list.ArticleListViewModelFactory
import com.example.medicineproject.ui.theme.MedicineAppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(navigator: Navigator = remember { Navigator() }) {
    val store = remember { createKeyValueStore() }
    val scope = rememberCoroutineScope()
    val preferences = remember(store, scope) { AppPreferences(store, scope) }
    val settings by preferences.state.collectAsStateWithLifecycle()
    val saveFailed by preferences.saveFailed.collectAsStateWithLifecycle()
    val client = remember { pubMedHttpClient(BuildKonfig.PUBMED_BASE_URL) }
    DisposableEffect(client) {
        onDispose { client.close() }
    }
    val repository: ArticleRepository = remember(client, store) {
        ArticleRepositoryImpl(CachedArticleDataSource(NetworkArticleDataSource(PubMedApi(client)), store))
    }
    val listViewModelFactory = remember(navigator, repository, preferences) {
        ArticleListViewModelFactory(navigator, repository, { preferences.state.value.query }, preferences::setQuery)
    }
    val detailViewModelFactory = remember(navigator, repository) {
        ArticleDetailViewModelFactory(navigator, repository)
    }

    AppLocaleProvider(settings.language) {
        MedicineAppTheme(darkTheme = settings.darkTheme) {
            AppScaffold(topBar = {
                TopAppBar(
                    title = { Text(stringResource(Res.string.app_title), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    actions = {
                        val language = settings.language ?: Locale.current.language
                        TextButton(onClick = { preferences.setLanguage(if (language == "ru") "en" else "ru") }) {
                            Text(if (language == "ru") "RU" else "EN")
                        }
                        FavoritesMenu(settings.favorites) { navigator.open(Screen.ArticleDetail(it)) }
                        val themeLabel = stringResource(Res.string.toggle_theme)
                        IconButton(
                            onClick = preferences::toggleTheme,
                            modifier = Modifier.semantics { contentDescription = themeLabel },
                        ) { Icon(painterResource(Res.drawable.ic_theme), contentDescription = null) }
                    },
                )
            }) { innerPadding ->
                Column(Modifier.fillMaxSize().padding(innerPadding)) {
                    if (saveFailed) Text(stringResource(Res.string.preferences_save_failed))
                    AppNavDisplay(
                        modifier = Modifier.weight(1f),
                        navigator = navigator,
                        listViewModelFactory = listViewModelFactory,
                        detailViewModelFactory = detailViewModelFactory,
                        favorites = settings.favorites,
                        onToggleFavorite = preferences::toggleFavorite,
                    )
                }
            }
        }
    }
}
