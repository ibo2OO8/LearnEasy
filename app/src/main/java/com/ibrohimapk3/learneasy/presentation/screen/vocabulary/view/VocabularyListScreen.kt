package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.domain.entity.favoriteKey
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.WordCard
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.viewmodel.VocabularyViewModel
import com.ibrohimapk3.learneasy.presentation.tts.rememberTextToSpeech
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.res.stringResource
import com.ibrohimapk3.learneasy.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabularyListScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    viewModel: VocabularyViewModel = koinViewModel(),
) {
    val vmList = viewModel.vocabularyList.collectAsState()
    val level = viewModel.level.collectAsState().value
    val favoriteKeys = viewModel.favoriteWordKeys.collectAsState().value
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val searchText = query.trim()
    val list = vmList.value.filter { word ->
        (!showFavoritesOnly || word.favoriteKey in favoriteKeys) &&
            (searchText.isEmpty() ||
                word.english.contains(searchText, ignoreCase = true) ||
                word.translation.contains(searchText, ignoreCase = true))
    }
    val speak = rememberTextToSpeech()
    Column(modifier = modifier.fillMaxSize()) {
        TopBar(onClick = {
            onBack()
        }, text = stringResource(R.string.menu_vocabulary))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 5.dp)) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            modifier = Modifier.padding(start = 15.dp).align(Alignment.CenterStart),
                            text = stringResource(R.string.vocabulary_level_header, level),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = !showFavoritesOnly,
                            onClick = { showFavoritesOnly = false },
                            label = { Text(stringResource(R.string.vocabulary_filter_all)) },
                        )
                        FilterChip(
                            selected = showFavoritesOnly,
                            onClick = { showFavoritesOnly = true },
                            label = { Text(stringResource(R.string.vocabulary_filter_favorites)) },
                        )
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.vocabulary_search_placeholder)) },
                    )
                }
            }
            items(
                items = list, key = { word ->
                    word.id
                }) { word ->
                WordCard(
                    word = word,
                    onAudioClick = { speak(word.english) },
                    isFavorite = word.favoriteKey in favoriteKeys,
                    onFavoriteClick = viewModel::toggleFavorite,
                )
            }
            if (list.isEmpty() && (searchText.isNotEmpty() || showFavoritesOnly)) {
                item {
                    Text(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        text = stringResource(
                            if (searchText.isNotEmpty()) R.string.vocabulary_search_empty
                            else R.string.vocabulary_favorites_empty
                        ),
                        color = Color.Gray,
                    )
                }
            }
        }
    }
}
