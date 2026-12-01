package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.presentation.ui.theme.SkyAccent
import com.ibrohimapk3.learneasy.presentation.ui.theme.SlateBorder
import com.ibrohimapk3.learneasy.presentation.ui.theme.SlateHint
import com.ibrohimapk3.learneasy.presentation.ui.theme.SlateText

/** Поле поиска слов: белое, скруглённое, с лупой. */
@Composable
fun VocabularySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 8.dp),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = SlateHint,
            )
        },
        placeholder = {
            Text(
                text = stringResource(R.string.vocabulary_search_placeholder),
                color = SlateHint,
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = SkyAccent,
            unfocusedBorderColor = SlateBorder,
            focusedTextColor = SlateText,
            unfocusedTextColor = SlateText,
            cursorColor = SlateText,
        ),
    )
}
