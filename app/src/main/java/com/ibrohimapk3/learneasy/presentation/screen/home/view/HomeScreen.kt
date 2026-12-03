package com.ibrohimapk3.learneasy.presentation.screen.home.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.presentation.screen.home.view.component.GreetingHeader
import com.ibrohimapk3.learneasy.presentation.screen.home.view.component.MenuButtonCard
import com.ibrohimapk3.learneasy.presentation.screen.home.viewmodel.HomeScreenViewModel
import com.ibrohimapk3.learneasy.presentation.ui.theme.GrammarFon
import com.ibrohimapk3.learneasy.presentation.ui.theme.PlaysFon
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.SecondaryBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.VocabularyFon
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.res.stringResource
import com.ibrohimapk3.learneasy.R
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Settings
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.ibrohimapk3.learneasy.presentation.screen.home.view.component.StreakCard

@Composable
fun HomeScreen(
    onAlphabetClick: () -> Unit,
    onStoriesClick: () -> Unit,
    onVocabularyClick: () -> Unit,
    onGrammarClick: () -> Unit,
    onGamesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onReviewClick: () -> Unit,
    modifier: Modifier = Modifier,
    vm: HomeScreenViewModel = koinViewModel(),
) {
    val level by vm.level.collectAsState()
    val userName by vm.userName.collectAsState()
    val streak by vm.streak.collectAsState()
    val reviewCount by vm.reviewCount.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Box(modifier = Modifier.fillMaxWidth()) {
            GreetingHeader(userName = userName ?: stringResource(R.string.home_default_name))
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings_title),
                    tint = Color(0xFF6B6B6B),
                )
            }
        }

        StreakCard(streak = streak)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (level) {
                null -> Spacer(modifier = Modifier.weight(1f))

                "A1" -> MenuButtonCard(
                    label = stringResource(R.string.menu_alphabet),
                    icon = Icons.Default.SortByAlpha,
                    backgroundColor = SecondaryBlue,
                    contentColor = Color.White,
                    onClick = onAlphabetClick,
                    modifier = Modifier.weight(1f)
                )

                else -> MenuButtonCard(
                    label = stringResource(R.string.menu_stories),
                    icon = Icons.Default.AutoStories,
                    backgroundColor = SecondaryBlue,
                    contentColor = Color.White,
                    onClick = onStoriesClick,
                    modifier = Modifier.weight(1f)
                )
            }
            MenuButtonCard(
                label = stringResource(R.string.menu_vocabulary),
                icon = Icons.AutoMirrored.Filled.MenuBook,
                backgroundColor = VocabularyFon,
                contentColor = Color(0xFF3D2600),
                onClick = onVocabularyClick,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MenuButtonCard(
                label = stringResource(R.string.menu_grammar),
                icon = Icons.Default.Rule,
                backgroundColor = GrammarFon,
                contentColor = Color.White,
                onClick = onGrammarClick,
                modifier = Modifier.weight(1f)
            )
            MenuButtonCard(
                label = stringResource(R.string.menu_games),
                icon = Icons.Default.SportsEsports,
                backgroundColor = PlaysFon,
                contentColor = Color(0xFFB03A48),
                onClick = onGamesClick,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MenuButtonCard(
                label = stringResource(R.string.menu_review_count, reviewCount),
                icon = Icons.Default.Refresh,
                backgroundColor = PrimaryBlue,
                contentColor = Color.White,
                onClick = onReviewClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}