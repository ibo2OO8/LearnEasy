package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.R

/**
 * Строка фильтров: «Все», «Избранное» и кнопка категорий.
 * Текст кнопки категорий — выбранная категория или «Категория».
 */
@Composable
fun VocabularyFilterRow(
    showFavoritesOnly: Boolean,
    selectedCategory: String?,
    onAllClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onCategoryClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterPill(
            text = stringResource(R.string.vocabulary_filter_all),
            selected = !showFavoritesOnly,
            onClick = onAllClick,
        )
        FilterPill(
            text = stringResource(R.string.vocabulary_filter_favorites),
            selected = showFavoritesOnly,
            onClick = onFavoritesClick,
        )
        FilterPill(
            text = selectedCategory?.let(::formatCategory)
                ?: stringResource(R.string.vocabulary_category_title),
            selected = selectedCategory != null,
            onClick = onCategoryClick,
            icon = Icons.Default.FilterList,
        )
    }
}

/** «verbs» → «Verbs». */
fun formatCategory(name: String): String = name.replaceFirstChar { it.uppercase() }
