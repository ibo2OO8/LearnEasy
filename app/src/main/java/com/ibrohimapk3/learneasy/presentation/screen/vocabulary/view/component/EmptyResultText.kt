package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.presentation.ui.theme.SlateMuted

/** Сообщение, когда по фильтрам ничего не найдено. */
@Composable
fun EmptyResultText(text: String) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        text = text,
        color = SlateMuted,
    )
}
