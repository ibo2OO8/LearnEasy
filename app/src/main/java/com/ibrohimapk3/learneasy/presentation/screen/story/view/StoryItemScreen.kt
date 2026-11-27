package com.ibrohimapk3.learneasy.presentation.screen.story.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.presentation.screen.story.viewmodel.StoryItemViewModel
import com.ibrohimapk3.learneasy.presentation.ui.theme.BgCardBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.TextH4
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.res.stringResource
import com.ibrohimapk3.learneasy.R

@Composable
fun StoryItemScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    id: Int,
    viewModel: StoryItemViewModel = koinViewModel()
) {
    BackHandler(onBack = onBack)

    val item by viewModel.item.collectAsState()

    LaunchedEffect(id) {
        viewModel.loadItem(id)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = TextH4
                )
            }
        }

        if (item.title.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LevelBadge(level = item.level)

                Text(
                    text = item.title,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextH4
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = BgCardBlue)
                ) {
                    SelectionContainer {
                        Text(
                            text = item.text,
                            modifier = Modifier.padding(20.dp),
                            fontSize = 18.sp,
                            lineHeight = 28.sp,
                            color = TextH4
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelBadge(level: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = PrimaryBlue
    ) {
        Text(
            text = level,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}