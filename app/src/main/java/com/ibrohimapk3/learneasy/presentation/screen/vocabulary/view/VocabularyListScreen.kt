package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.VocabularyModel
import com.ibrohimapk3.learneasy.domain.entity.favoriteKey
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.CategoryBottomSheet
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.EmptyResultText
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.VocabularyFilterRow
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.VocabularyHeader
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.VocabularySearchField
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.WordCard
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.viewmodel.VocabularyViewModel
import com.ibrohimapk3.learneasy.presentation.tts.rememberTextToSpeech
import org.koin.androidx.compose.koinViewModel

/**
 * Экран словаря. Состояние фильтров живёт здесь, отрисовка — в компонентах.
 */
@Composable
fun VocabularyListScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    viewModel: VocabularyViewModel = koinViewModel(),
) {
    val words by viewModel.vocabularyList.collectAsState()
    val level by viewModel.level.collectAsState()
    val favoriteKeys by viewModel.favoriteWordKeys.collectAsState()
    val speak = rememberTextToSpeech()

    var showFavoritesOnly by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var showCategorySheet by remember { mutableStateOf(false) }

    val searchText = query.trim()
    val categories = remember(words) {
        words.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val visibleWords = words.filter { word ->
        matchesFilters(word, showFavoritesOnly, favoriteKeys, category, searchText)
    }
    val isNothingFound = visibleWords.isEmpty() &&
        (searchText.isNotEmpty() || showFavoritesOnly || category != null)

    Column(modifier = modifier.fillMaxSize()) {
        TopBar(onClick = onBack, text = stringResource(R.string.menu_vocabulary))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 5.dp)) {
                    VocabularyHeader(level = level)
                    VocabularySearchField(
                        query = query,
                        onQueryChange = { query = it },
                    )
                    VocabularyFilterRow(
                        showFavoritesOnly = showFavoritesOnly,
                        selectedCategory = category,
                        onAllClick = { showFavoritesOnly = false },
                        onFavoritesClick = { showFavoritesOnly = true },
                        onCategoryClick = { showCategorySheet = true },
                        onClearCategory = { category = null },
                    )
                }
            }

            items(items = visibleWords, key = { it.id }) { word ->
                WordCard(
                    word = word,
                    onAudioClick = { speak(word.english) },
                    isFavorite = word.favoriteKey in favoriteKeys,
                    onFavoriteClick = viewModel::toggleFavorite,
                )
            }

            if (isNothingFound) {
                item {
                    EmptyResultText(
                        text = stringResource(
                            if (showFavoritesOnly) R.string.vocabulary_favorites_empty
                            else R.string.vocabulary_search_empty
                        ),
                    )
                }
            }
        }
    }

    if (showCategorySheet) {
        CategoryBottomSheet(
            categories = categories,
            selectedCategory = category,
            onSelect = { category = it },
            onDismiss = { showCategorySheet = false },
        )
    }
}

/** Слово проходит фильтры: избранное, категория и поиск по тексту. */
private fun matchesFilters(
    word: VocabularyModel,
    showFavoritesOnly: Boolean,
    favoriteKeys: Set<String>,
    category: String?,
    searchText: String,
): Boolean {
    val inFavorites = !showFavoritesOnly || word.favoriteKey in favoriteKeys
    val inCategory = category == null || word.category == category
    val matchesSearch = searchText.isEmpty() ||
        word.english.contains(searchText, ignoreCase = true) ||
        word.translation.contains(searchText, ignoreCase = true)
    return inFavorites && inCategory && matchesSearch
}
