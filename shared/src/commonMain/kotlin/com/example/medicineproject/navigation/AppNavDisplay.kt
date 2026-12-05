package com.example.medicineproject.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import com.example.medicineproject.resources.Res
import com.example.medicineproject.resources.select_article
import com.example.medicineproject.ui.components.CenteredContent
import org.jetbrains.compose.resources.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import com.example.medicineproject.ui.detail.ArticleDetailViewModel
import com.example.medicineproject.ui.detail.ArticleDetailViewModelFactory
import com.example.medicineproject.ui.list.ArticleListViewModel
import com.example.medicineproject.ui.list.ArticleListViewModelFactory
import com.example.medicineproject.ui.screens.detail.ArticleDetailScreen
import com.example.medicineproject.ui.screens.list.ArticleListScreen
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.medicineproject.navigation.Screen

private const val TRANSITION_MS = 300

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AppNavDisplay(
    modifier: Modifier,
    navigator: Navigator,
    listViewModelFactory: ArticleListViewModelFactory,
    detailViewModelFactory: ArticleDetailViewModelFactory,
    favorites: Map<String, String> = emptyMap(),
    onToggleFavorite: (String, String) -> Unit = { _, _ -> },
) {
    val backStack by navigator.backStack.collectAsStateWithLifecycle()
    val listDetailStrategy = rememberListDetailSceneStrategy<Screen>(
        backNavigationBehavior = BackNavigationBehavior.PopLatest,
    )
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = navigator::back,
        sceneStrategies = listOf(listDetailStrategy),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { slide(SlideDirection.Start) },
        popTransitionSpec = { slide(SlideDirection.End) },
        predictivePopTransitionSpec = { slide(SlideDirection.End) },
        entryProvider = entryProvider {
            entry<Screen.ArticleList>(
                metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = {
                    CenteredContent { Text(stringResource(Res.string.select_article)) }
                }),
            ) {
                val viewModel: ArticleListViewModel = viewModel(factory = listViewModelFactory)
                val state by viewModel.state.collectAsStateWithLifecycle()
                ArticleListScreen(state = state, onIntent = viewModel::onIntent)
            }
            entry<Screen.ArticleDetail>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
                val viewModel: ArticleDetailViewModel = viewModel(
                    key = "detail-${key.entryId}",
                    factory = detailViewModelFactory,
                    extras = ArticleDetailViewModelFactory.extrasFor(key.id),
                )
                val state by viewModel.state.collectAsStateWithLifecycle()
                ArticleDetailScreen(
                    state = state,
                    onIntent = viewModel::onIntent,
                    isFavorite = key.id in favorites,
                    onFavoriteClick = {
                        val article = (state as? com.example.medicineproject.ui.detail.ArticleDetailState.Success)?.article
                        if (article != null) onToggleFavorite(key.id, article.title)
                    },
                )
            }
        },
    )
}

private fun AnimatedContentTransitionScope<*>.slide(direction: SlideDirection): ContentTransform =
    (slideIntoContainer(direction, tween(TRANSITION_MS)) + fadeIn(tween(TRANSITION_MS)))
        .togetherWith(
            slideOutOfContainer(direction, tween(TRANSITION_MS)) + fadeOut(tween(TRANSITION_MS)),
        )
