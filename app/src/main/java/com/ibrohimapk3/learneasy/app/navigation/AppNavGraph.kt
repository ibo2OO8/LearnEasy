package com.ibrohimapk3.learneasy.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
    NavigationBar(
        modifier = modifier.clip(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)),
        containerColor = Color.Black,
    ) {
        NavigationBarItem(
            selected = selectedRoute == "main",
            onClick = onHomeClick,
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_home)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF2878E8),
                selectedTextColor = Color(0xFF2878E8),
                indicatorColor = Color(0xFFE4F0FF),
                unselectedIconColor = Color(0xFF8290A8),
                unselectedTextColor = Color(0xFF8290A8),
            ),
        )
        NavigationBarItem(
            selected = selectedRoute == "profile",
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_profile)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF2878E8),
                selectedTextColor = Color(0xFF2878E8),
                indicatorColor = Color(0xFFE4F0FF),
                unselectedIconColor = Color(0xFF8290A8),
                unselectedTextColor = Color(0xFF8290A8),
            ),
        )
    }
}
