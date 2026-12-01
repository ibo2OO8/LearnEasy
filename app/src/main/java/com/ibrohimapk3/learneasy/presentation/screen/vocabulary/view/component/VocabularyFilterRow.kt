package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.R

/**
 * Строка фильтров: «Все», «Избранное» и круглая кнопка категорий.
 * Если категория выбрана, под строкой показывается её название с крестиком для сброса.
 */
@Composable
fun VocabularyFilterRow(
    showFavoritesOnly: Boolean,
    selectedCategory: String?,
    onAllClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onClearCategory: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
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
            FilterIconPill(
                icon = Icons.Default.FilterList,
                selected = selectedCategory != null,
                onClick = onCategoryClick,
                contentDescription = stringResource(R.string.vocabulary_category_title),
            )
        }
        if (selectedCategory != null) {
            Row {
                FilterPill(
                    text = formatCategory(selectedCategory),
                    selected = true,
                    onClick = onClearCategory,
                    icon = Icons.Default.Close,
                )
            }
        }
    }
}

/** «verbs» → «Verbs». */
fun formatCategory(name: String): String = name.replaceFirstChar { it.uppercase() }
