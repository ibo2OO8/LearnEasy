package com.ibrohimapk3.learneasy.presentation.screen.grammar.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.presentation.core.component.CustomIndicator
import com.ibrohimapk3.learneasy.presentation.core.component.NavigationBtn
import com.ibrohimapk3.learneasy.presentation.core.component.QuizOptionList
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.grammar.viewmodel.GrammarQuizUiState
import com.ibrohimapk3.learneasy.presentation.screen.grammar.viewmodel.GrammarQuizViewModel
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.SlateMuted
import org.koin.androidx.compose.koinViewModel

private val ScreenBackground = Color(0xFFF8FAFF)
private val TitleColor = Color(0xFF172554)
private val WrongColor = Color(0xFFD32F2F)
private val RightColor = Color(0xFF2E7D32)

@Composable
fun GrammarQuizScreen(
    modifier: Modifier = Modifier,
    id: Int,
    onBack: () -> Unit,
    viewModel: GrammarQuizViewModel = koinViewModel(),
) {
    LaunchedEffect(id) {
        viewModel.load(id)
    }

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        TopBar(
            onClick = onBack,
            text = stringResource(R.string.grammar_quiz_title),
        )

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryBlue)
            }

            state.total == 0 -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.grammar_quiz_empty))
            }

            state.isFinished -> GrammarQuizResult(
                state = state,
                onRestart = viewModel::restart,
                onBackToTopic = onBack,
            )

            else -> GrammarQuizQuestionContent(
                state = state,
                onOptionSelected = viewModel::selectOption,
                onNext = viewModel::next,
            )
        }
    }
}

@Composable
private fun GrammarQuizQuestionContent(
    state: GrammarQuizUiState,
    onOptionSelected: (String) -> Unit,
    onNext: () -> Unit,
) {
    val question = state.currentQuestion ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(5.dp))

        CustomIndicator(state.progress)

        Spacer(Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.grammar_quiz_counter, state.currentIndex + 1, state.total),
            fontSize = 15.sp,
            color = SlateMuted,
        )

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = question.question,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        QuizOptionList(
            options = question.options,
            selectedOption = state.selectedOption,
            onOptionSelected = onOptionSelected,
        )

        Spacer(Modifier.weight(1f))

        NavigationBtn(
            text = stringResource(R.string.action_next),
            click = onNext,
        )
    }
}

@Composable
private fun GrammarQuizResult(
    state: GrammarQuizUiState,
    onRestart: () -> Unit,
    onBackToTopic: () -> Unit,
) {
    val total = state.total
    val correct = state.correctCount
    val percentage = if (total > 0) correct * 100 / total else 0

    val resultText = when {
        percentage >= 90 -> stringResource(R.string.game_result_excellent)
        percentage >= 70 -> stringResource(R.string.game_result_very_good)
        percentage >= 50 -> stringResource(R.string.game_result_good)
        else -> stringResource(R.string.game_result_keep_training)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(80.dp)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.game_finished),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleColor,
                )

                Spacer(Modifier.height(6.dp))

                Text(text = resultText, fontSize = 17.sp, color = Color.Gray)

                Spacer(Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCE8FF))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$correct / $total",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue,
                        )
                        Text(
                            text = stringResource(R.string.game_correct_answers),
                            color = Color(0xFF334155),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "$percentage%",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue,
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = if (state.mistakeIndices.isEmpty()) {
                        stringResource(R.string.grammar_quiz_all_correct)
                    } else {
                        stringResource(R.string.grammar_quiz_mistakes_title)
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleColor,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        items(state.mistakeIndices) { index ->
            val question = state.questions[index]
            val userAnswer = state.answers.getOrNull(index).orEmpty()
            // Показываем предложение уже с правильным вариантом вместо пропуска
            val fullSentence = question.question.replace("___", question.answer)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = fullSentence,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TitleColor,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.grammar_quiz_your_answer, userAnswer),
                        color = WrongColor,
                        fontSize = 15.sp,
                    )
                    Text(
                        text = stringResource(R.string.grammar_quiz_correct_answer, question.answer),
                        color = RightColor,
                        fontSize = 15.sp,
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            ) {
                Text(stringResource(R.string.game_play_again), fontSize = 17.sp)
            }

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = onBackToTopic,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.grammar_quiz_back_to_topic),
                    color = PrimaryBlue,
                    fontSize = 16.sp,
                )
            }
        }
    }
}
