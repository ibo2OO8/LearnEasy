package com.ibrohimapk3.learneasy.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ibrohimapk3.learneasy.presentation.screen.alphabet.AlphabetScreen
import com.ibrohimapk3.learneasy.presentation.screen.game.view.GameScreen
import com.ibrohimapk3.learneasy.presentation.screen.game.view.word_translation.WordTranslationScreen
import com.ibrohimapk3.learneasy.presentation.screen.grammar.view.GrammarItemScreen
import com.ibrohimapk3.learneasy.presentation.screen.grammar.view.GrammarQuizScreen
import com.ibrohimapk3.learneasy.presentation.screen.grammar.view.GrammarScreen
import com.ibrohimapk3.learneasy.presentation.screen.home.view.HomeScreen
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.OnBoardingScreen
import com.ibrohimapk3.learneasy.presentation.screen.settings.view.SettingsScreen
import com.ibrohimapk3.learneasy.presentation.screen.story.view.StoryItemScreen
import com.ibrohimapk3.learneasy.presentation.screen.story.view.StoryScreen
import com.ibrohimapk3.learneasy.presentation.screen.review.view.ReviewScreen
import com.ibrohimapk3.learneasy.presentation.screen.vocabulary.view.VocabularyListScreen
import com.ibrohimapk3.learneasy.presentation.screen.settings.view.SettingsScreen
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage

private fun NavHostController.navigateReplacing(route: String) {
    val current = currentBackStackEntry?.destination?.route

    navigate(route) {
        if (current != null) {
            popUpTo(current) {
                inclusive = true
            }
        }
        launchSingleTop = true
    }
}

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier, isCompleted: Boolean, onLanguageChanged: (AppLanguage) -> Unit
) {
    val navController = rememberNavController()

    val startDestination = if (isCompleted) {
        "main"
    } else {
        "onBoarding"
    }

    NavHost(
        navController = navController, startDestination = startDestination
    ) {

        composable("onBoarding") {
            OnBoardingScreen(
                modifier = modifier, toScreen = {
                    navController.navigateReplacing("main")
                })
        }

        composable("main") {
            HomeScreen(
                onSettingsClick = {
                    navController.navigateReplacing("settings")
                }, onAlphabetClick = {
                    navController.navigateReplacing("alphabet")
                }, onVocabularyClick = {
                    navController.navigateReplacing("vocabulary")
                }, onGrammarClick = {
                    navController.navigateReplacing("grammar")
                }, onGamesClick = {
                    navController.navigateReplacing("word_translation")
                }, onStoriesClick = {
                    navController.navigateReplacing("stories")
                }, onReviewClick = {
                    navController.navigateReplacing("review")
                }, modifier = modifier
            )
        }

        composable("stories") {
            StoryScreen(modifier = modifier, onBack = {
                navController.navigateReplacing("main")
            }, onItemClick = { id ->
                navController.navigateReplacing("story_item/$id")
            })
        }

        composable("story_item/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()

            if (id != null) {
                StoryItemScreen(
                    modifier = modifier, id = id, onBack = {
                        navController.navigateReplacing("stories")
                    })
            }
        }

        composable("alphabet") {
            AlphabetScreen(
                modifier = modifier, onBack = {
                    navController.navigateReplacing("main")
                })
        }

        composable("vocabulary") {
            VocabularyListScreen(
                modifier = modifier,

                onBack = {
                    navController.navigateReplacing("main")
                })
        }

        composable("grammar") {
            GrammarScreen(modifier = modifier, onBack = {
                navController.navigateReplacing("main")
            }, onTopicClick = { id ->
                navController.navigateReplacing("grammar_item/$id")
            })
        }

        composable("grammar_item/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()

            if (id != null) {
                GrammarItemScreen(
                    modifier = modifier, id = id, onBack = {
                        navController.navigateReplacing("grammar")
                    }, onQuizClick = {
                        // Обычный navigate: «назад» из теста вернёт на тему
                        navController.navigate("grammar_quiz/$id") {
                            launchSingleTop = true
                        }
                    })
            }
        }

        composable("grammar_quiz/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()

            if (id != null) {
                GrammarQuizScreen(
                    modifier = modifier, id = id, onBack = {
                        navController.popBackStack()
                    })
            }
        }

        composable("games") {
            GameScreen(modifier)
        }

        composable("review") {
            ReviewScreen(modifier = modifier, onBack = {
                navController.navigateReplacing("main")
            })
        }

        composable("settings") {
            SettingsScreen(
                modifier = modifier, onBack = {
                    navController.navigateReplacing("main")
                }, onLanguageChanged = onLanguageChanged
            )
        }

        composable("word_translation") {
            WordTranslationScreen(
                modifier = modifier, onBack = {
                    navController.navigateReplacing("main")
                })
        }
    }
}