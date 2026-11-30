package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.domain.entity.favoriteKey
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.WordCard
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.viewmodel.VocabularyViewModel
import com.ibrohimapk3.learneasy.presentation.tts.rememberTextToSpeech
import com.ibrohimapk3.learneasy.presentation.ui.theme.VocabularyFon
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.res.stringResource
import com.ibrohimapk3.learneasy.R

private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val TextHint = Color(0xFF94A3B8)
private val BorderLight = Color(0xFFE2E8F0)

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
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp, vertical = 8.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TextHint,
                            )
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.vocabulary_search_placeholder),
                                color = TextHint,
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = VocabularyFon,
                            unfocusedBorderColor = BorderLight,
                            focusedTextColor = TextDark,
                            unfocusedTextColor = TextDark,
                            cursorColor = TextDark,
                        ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterPill(
                            text = stringResource(R.string.vocabulary_filter_all),
                            selected = !showFavoritesOnly,
                            onClick = { showFavoritesOnly = false },
                        )
                        FilterPill(
                            text = stringResource(R.string.vocabulary_filter_favorites),
                            selected = showFavoritesOnly,
                            onClick = { showFavoritesOnly = true },
                        )
                    }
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
                        color = TextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) VocabularyFon else Color.White)
            .border(1.dp, if (selected) VocabularyFon else BorderLight, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) TextDark else TextMuted,
        )
    }
}
