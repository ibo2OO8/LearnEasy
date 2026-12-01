package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.presentation.ui.theme.SkyAccent
import com.ibrohimapk3.learneasy.presentation.ui.theme.SlateText

/** Нижняя шторка со списком категорий. Выбор закрывает шторку. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryBottomSheet(
    categories: List<String>,
    selectedCategory: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.vocabulary_category_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SlateText,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            CategoryRow(
                title = stringResource(R.string.vocabulary_category_all),
                selected = selectedCategory == null,
                onClick = {
                    onSelect(null)
                    onDismiss()
                },
            )
            categories.forEach { name ->
                CategoryRow(
                    title = formatCategory(name),
                    selected = selectedCategory == name,
                    onClick = {
                        onSelect(name)
                        onDismiss()
                    },
                )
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
            color = if (selected) SkyAccent else SlateText,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = SkyAccent,
            )
        }
    }
}
