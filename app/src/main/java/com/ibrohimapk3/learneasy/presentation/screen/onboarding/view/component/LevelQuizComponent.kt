package com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.presentation.core.component.CustomIndicator
import com.ibrohimapk3.learneasy.presentation.core.component.NavigationBtn
import com.ibrohimapk3.learneasy.presentation.core.component.QuizOptionList
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.OnBoardingComponents
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.viewmodel.LevelQuizViewModel
import com.ibrohimapk3.learneasy.presentation.ui.theme.BgCardBlue
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.res.stringResource
import com.ibrohimapk3.learneasy.R

@Composable
fun LevelQuizComponent(
    modifier: Modifier = Modifier,
    viewModel: LevelQuizViewModel = koinViewModel(),
    nextScreen: (OnBoardingComponents) -> Unit
) {
    val list by viewModel.list.collectAsState()
    val level by viewModel.level.collectAsState()
    val levelIndex by viewModel.levelIndex.collectAsState()
    val trueAnswer by viewModel.trueAnswer.collectAsState()
    val progressIndex by viewModel.progress.collectAsState()
    val showResult by viewModel.showResult.collectAsState()
    val isPassed by viewModel.isPassed.collectAsState()
    val passedLevel by viewModel.passedLevel.collectAsState()

    // Уровень, который покажем в результате: текущий если пройден, иначе последний пройденный
    val resultLevel = if (isPassed) level else (passedLevel ?: "a1")

    var levelEnd by remember { mutableStateOf(0) }

    var selected by remember {
        mutableStateOf<String?>(null)
    }

    val question = list.getOrNull(levelIndex)
    val errors = list.size - trueAnswer

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(25.dp))
        Text(
            text = stringResource(R.string.quiz_title, level.uppercase()),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        CustomIndicator(progress = progressIndex)

        Spacer(modifier = Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = BgCardBlue
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showResult) {
                    Text(
                        text = if (isPassed) {
                            stringResource(R.string.quiz_result_passed)
                        } else {
                            stringResource(R.string.quiz_result_failed)
                        }, fontSize = 23.sp, fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.quiz_correct_count, trueAnswer, list.size), fontSize = 18.sp
                    )

                    Text(
                        text = stringResource(R.string.quiz_errors, errors), fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.quiz_your_level, resultLevel.uppercase()),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isPassed) {
                            stringResource(R.string.quiz_passed_message)
                        } else {
                            stringResource(R.string.quiz_failed_message)
                        }, fontSize = 16.sp
                    )
                } else {
                    Text(
                        text = question?.question ?: stringResource(R.string.quiz_loading),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        if (!showResult) {
            QuizOptionList(
                options = question?.options ?: emptyList(),
                selectedOption = selected,
                onOptionSelected = {
                    selected = it
                }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        NavigationBtn(
            click = {
                if (showResult) {
                    if (isPassed) {
                        viewModel.continueToNextLevel()
                        if (levelEnd == 3) {
                            // Прошёл последний уровень — сохраняем результат и выходим
                            viewModel.saveResultLevel()
                            nextScreen(OnBoardingComponents.GetName)
                        }
                        levelEnd++
                    } else {
                        // Не прошёл — сохраняем последний пройденный уровень (или A1)
                        viewModel.saveResultLevel()
                        nextScreen(OnBoardingComponents.GetName)
                    }
                    selected = null
                } else {
                    viewModel.checkAnswer(selected)
                    selected = null
                }
            }, text = when {
                !showResult -> stringResource(R.string.action_check)
                isPassed -> stringResource(R.string.quiz_next_level)
                else -> stringResource(R.string.quiz_start_learning)
            }
        )
    }
}
