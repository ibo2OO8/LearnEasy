package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.favoriteKey
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component.WordCard
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.viewmodel.VocabularyViewModel
import com.ibrohimapk3.learneasy.presentation.tts.rememberTextToSpeech
import org.koin.androidx.compose.koinViewModel

private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)
private val TextHint = Color(0xFF94A3B8)
private val BorderLight = Color(0xFFE2E8F0)
private val AccentBlue = Color(0xFF0284C7)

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
    var category by remember { mutableStateOf<String?>(null) }
    var showCategorySheet by remember { mutableStateOf(false) }
    val searchText = query.trim()
    val categories = vmList.value.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    val list = vmList.value.filter { word ->
        (!showFavoritesOnly || word.favoriteKey in favoriteKeys) &&
                (category == null || word.category == category) &&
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            modifier = Modifier
                                .padding(start = 15.dp)
                                .align(Alignment.CenterStart),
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
                            focusedBorderColor = AccentBlue,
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
                        FilterPill(
                            text = if (category == null) {
                                stringResource(R.string.vocabulary_category_title)
                            } else {
                                category!!.replaceFirstChar { it.uppercase() }
                            },
                            selected = category != null,
                            onClick = { showCategorySheet = true },
                            icon = Icons.Default.FilterList,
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
            if (list.isEmpty() && (searchText.isNotEmpty() || showFavoritesOnly || category != null)) {
                item {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        text = stringResource(
                            if (showFavoritesOnly) R.string.vocabulary_favorites_empty
                            else R.string.vocabulary_search_empty
                        ),
                        color = TextMuted,
                    )
                }
            }
        }
        if (showCategorySheet) {
            ModalBottomSheet(
                onDismissRequest = { showCategorySheet = false },
                containerColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp)
                        .background(Color.White),
                ) {
                    Text(
                        text = stringResource(R.string.vocabulary_category_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    CategoryRow(
                        title = stringResource(R.string.vocabulary_category_all),
                        selected = category == null,
                        onClick = {
                            category = null
                            showCategorySheet = false
                        },
                    )
                    categories.forEach { name ->
                        CategoryRow(
                            title = name.replaceFirstChar { it.uppercase() },
                            selected = category == name,
                            onClick = {
                                category = name
                                showCategorySheet = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) AccentBlue else TextDark,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = AccentBlue,
            )
        }
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(50)
    val contentColor = if (selected) Color.White else TextMuted
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) AccentBlue else Color.White)
            .border(1.dp, if (selected) AccentBlue else BorderLight, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
        }
    }
}
