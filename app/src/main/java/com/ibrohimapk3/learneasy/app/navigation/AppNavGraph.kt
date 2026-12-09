package com.ibrohimapk3.learneasy.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.presentation.core.component.BottomBarHeight
import com.ibrohimapk3.learneasy.presentation.core.component.BottomBarMargin
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.presentation.screen.alphabet.AlphabetScreen
import com.ibrohimapk3.learneasy.presentation.screen.game.view.GameScreen
import com.ibrohimapk3.learneasy.presentation.screen.game.view.word_translation.WordTranslationScreen
import com.ibrohimapk3.learneasy.presentation.screen.grammar.view.GrammarItemScreen
import com.ibrohimapk3.learneasy.presentation.screen.grammar.view.GrammarQuizScreen
import com.ibrohimapk3.learneasy.presentation.screen.grammar.view.GrammarScreen
import com.ibrohimapk3.learneasy.presentation.screen.home.view.HomeScreen
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.OnBoardingScreen
import com.ibrohimapk3.learneasy.presentation.screen.profile.view.ProfileScreen
import com.ibrohimapk3.learneasy.presentation.screen.review.view.ReviewScreen
import com.ibrohimapk3.learneasy.presentation.screen.story.view.StoryItemScreen
import com.ibrohimapk3.learneasy.presentation.screen.story.view.StoryScreen
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.VocabularyListScreen

private fun NavHostController.navigateReplacing(route: String) {
    val current = currentBackStackEntry?.destination?.route
    navigate(route) {
        if (current != null) {
            popUpTo(current) { inclusive = true }
        }
        launchSingleTop = true
    }
}

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    isCompleted: Boolean,
    onLanguageChanged: (AppLanguage) -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val startDestination = if (isCompleted) "main" else "onBoarding"

    // Панель лежит поверх экрана, а не под ним: за скруглёнными углами панели
    // виден сам экран, а не фон Scaffold.
    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable("onBoarding") {
                OnBoardingScreen(
                    modifier = Modifier.fillMaxSize(),
                    toScreen = { navController.navigateReplacing("main") },
                )
            }

            composable("main") {
                HomeScreen(
                    onAlphabetClick = { navController.navigateReplacing("alphabet") },
                    onVocabularyClick = { navController.navigateReplacing("vocabulary") },
                    onGrammarClick = { navController.navigateReplacing("grammar") },
                    onGamesClick = { navController.navigateReplacing("word_translation") },
                    onStoriesClick = { navController.navigateReplacing("stories") },
                    onReviewClick = { navController.navigateReplacing("review") },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            composable("profile") {
                ProfileScreen(
                    modifier = Modifier.fillMaxSize(),
                    onBack = { navController.navigateReplacing("main") },
                    onLanguageChanged = onLanguageChanged,
                )
            }

            composable("stories") {
                StoryScreen(
                    modifier = Modifier.fillMaxSize(),
                    onBack = { navController.navigateReplacing("main") },
                    onItemClick = { id -> navController.navigateReplacing("story_item/$id") },
                )
            }

            composable("story_item/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                if (id != null) {
                    StoryItemScreen(
                        modifier = Modifier.fillMaxSize(),
                        id = id,
                        onBack = { navController.navigateReplacing("stories") },
                    )
                }
            }

            composable("alphabet") {
                AlphabetScreen(
                    modifier = Modifier.fillMaxSize(),
                    onBack = { navController.navigateReplacing("main") },
                )
            }

            composable("vocabulary") {
                VocabularyListScreen(
                    modifier = Modifier.fillMaxSize(),
                    onBack = { navController.navigateReplacing("main") },
                )
            }

            composable("grammar") {
                GrammarScreen(
                    modifier = Modifier.fillMaxSize(),
                    onBack = { navController.navigateReplacing("main") },
                    onTopicClick = { id -> navController.navigateReplacing("grammar_item/$id") },
                )
            }

            composable("grammar_item/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                if (id != null) {
                    GrammarItemScreen(
                        modifier = Modifier.fillMaxSize(),
                        id = id,
                        onBack = { navController.navigateReplacing("grammar") },
                        onQuizClick = {
                            navController.navigate("grammar_quiz/$id") { launchSingleTop = true }
                        },
                    )
                }
            }

            composable("grammar_quiz/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                if (id != null) {
                    GrammarQuizScreen(
                        modifier = Modifier.fillMaxSize(),
                        id = id,
                        onBack = { navController.popBackStack() },
                    )
                }
            }

            composable("games") { GameScreen(Modifier.fillMaxSize()) }

            composable("review") {
                ReviewScreen(
                    modifier = Modifier.fillMaxSize(),
                    onBack = { navController.navigateReplacing("main") },
                )
            }

            composable("word_translation") {
                WordTranslationScreen(
                    modifier = Modifier.fillMaxSize(),
                    onBack = { navController.navigateReplacing("main") },
                )
            }
        }

        if (currentRoute == "main" || currentRoute == "profile") {
            ProfileBottomNavigation(
                modifier = Modifier.align(Alignment.BottomCenter),
                selectedRoute = currentRoute,
                onHomeClick = { navController.navigateReplacing("main") },
                onProfileClick = { navController.navigateReplacing("profile") },
            )
        }
    }
}

@Composable
private fun ProfileBottomNavigation(
    modifier: Modifier = Modifier,
    selectedRoute: String,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    // Плавающая панель-«капсула»: полностью скруглённая, с отступами от краёв экрана
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = BottomBarMargin)
            .shadow(elevation = 14.dp, shape = shape)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.94f))
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.14f), shape = shape)
            .height(BottomBarHeight)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BottomBarItem(
            modifier = Modifier.weight(1f),
            selected = selectedRoute == "main",
            icon = Icons.Default.Home,
            label = stringResource(R.string.nav_home),
            onClick = onHomeClick,
        )
        BottomBarItem(
            modifier = Modifier.weight(1f),
            selected = selectedRoute == "profile",
            icon = Icons.Default.Person,
            label = stringResource(R.string.nav_profile),
            onClick = onProfileClick,
        )
    }
}

@Composable
private fun BottomBarItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val tint = if (selected) Color(0xFF2878E8) else Color(0xFF8290A8)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) Color(0xFFE4F0FF) else Color.Transparent)
                .padding(horizontal = 20.dp, vertical = 3.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
