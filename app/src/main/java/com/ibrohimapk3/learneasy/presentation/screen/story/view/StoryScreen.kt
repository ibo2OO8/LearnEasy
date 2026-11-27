package com.ibrohimapk3.learneasy.presentation.screen.story.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.presentation.core.component.ContentCard
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.grammar.view.component.HeaderSection
import com.ibrohimapk3.learneasy.presentation.screen.story.viewmodel.StoryViewModel
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.res.stringResource
import com.ibrohimapk3.learneasy.R

@Composable
fun StoryScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    vm: StoryViewModel = koinViewModel(),
    onItemClick: (id: Int) -> Unit,
) {
    var isEnabled by remember { mutableStateOf(true) }
    val list = vm.storyList.collectAsState()
    Column(modifier = modifier) {
        TopBar(
            onClick = onBack, text = stringResource(R.string.stories_title)
        )

        Surface(
            modifier = Modifier.fillMaxSize(), color = Color.White
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 3.dp)
            ) {
                item {
                    HeaderSection()
                }
                items(list.value, key = { it.id }) { list ->

                    ContentCard(
                        title = list.title, description = list.text,
                        onClick = {
                            if (isEnabled) {
                                isEnabled = false
                                onItemClick(list.id)
                            }
                        },
                    )
                }
            }
        }
    }
}