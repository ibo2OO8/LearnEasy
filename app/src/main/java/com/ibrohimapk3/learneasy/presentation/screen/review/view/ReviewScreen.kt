package com.ibrohimapk3.learneasy.presentation.screen.review.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection
import com.ibrohimapk3.learneasy.presentation.core.component.CustomIndicator
import com.ibrohimapk3.learneasy.presentation.core.component.NavigationBtn
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.review.viewmodel.ReviewItem
import com.ibrohimapk3.learneasy.presentation.screen.review.viewmodel.ReviewViewModel
import com.ibrohimapk3.learneasy.presentation.tts.rememberTextToSpeech
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import org.koin.androidx.compose.koinViewModel

private val PageBackground = Color(0xFFF8FAFF)
private val TitleColor = Color(0xFF172554)
private val CardBlue = Color(0xFFDCE8FF)
private val WrongColor = Color(0xFFB03A48)

@Composable
fun ReviewScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val speak = rememberTextToSpeech()

    // После последнего слова сразу возвращаемся на главный экран
    LaunchedEffect(state.isSessionDone, state.total) {
        if (state.isSessionDone && state.total > 0) onBack()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PageBackground),
    ) {
        TopBar(onClick = onBack, text = stringResource(R.string.review_title))

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color(0xFF2878E8))
            }

            state.isSessionDone && state.total == 0 -> EmptyReview(
                hasFavorites = state.hasFavorites,
                onBack = onBack,
            )

            // Сессия закончилась: LaunchedEffect уже вернул на главный экран
            state.isSessionDone -> Unit

            else -> state.current?.let { item ->
                ReviewQuestion(
                    item = item,
                    direction = state.direction,
                    input = state.input,
                    isChecked = state.isChecked,
                    isCorrect = state.isCorrect,
                    finished = state.finished,
                    total = state.total,
                    onSpeak = { speak(item.word.english) },
                    onInputChange = viewModel::onInputChange,
                    onCheck = viewModel::check,
                    onNext = viewModel::next,
                )
            }
        }
    }
}

@Composable
private fun ReviewQuestion(
    item: ReviewItem,
    direction: ReviewDirection,
    input: String,
    isChecked: Boolean,
    isCorrect: Boolean,
    finished: Int,
    total: Int,
    onSpeak: () -> Unit,
    onInputChange: (String) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
) {
    val front = if (direction == ReviewDirection.EN_TO_RU) item.word.english else item.word.translation

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(5.dp))

        CustomIndicator(if (total == 0) 0f else finished.toFloat() / total)

        Spacer(Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.review_choose_translation),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TitleColor,
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                        .background(CardBlue)
                        .clickable(onClick = onSpeak),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("🔊", fontSize = 22.sp)
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = front,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleColor,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        OutlinedTextField(
            value = input,
            onValueChange = onInputChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isChecked,
            singleLine = true,
            label = { Text(stringResource(R.string.review_type_answer)) },
            shape = RoundedCornerShape(14.dp),
            textStyle = TextStyle(fontSize = 18.sp, color = TitleColor),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onCheck() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                focusedLabelColor = PrimaryBlue,
                cursorColor = PrimaryBlue,
                unfocusedBorderColor = PrimaryBlue.copy(alpha = 0.3f),
            ),
        )

        Spacer(Modifier.height(16.dp))

        if (isChecked) {
            if (isCorrect) {
                Text(
                    text = stringResource(R.string.review_correct),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    text = stringResource(R.string.review_wrong),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = WrongColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.correctAnswer,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.review_you_typed, input),
                    fontSize = 15.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (item.word.example.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.word.example,
                    fontSize = 15.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.weight(1f))

        NavigationBtn(
            text = stringResource(if (isChecked) R.string.review_next else R.string.action_check),
            click = if (isChecked) onNext else onCheck,
        )
    }
}

@Composable
private fun EmptyReview(
    hasFavorites: Boolean,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(
                if (hasFavorites) R.string.review_empty_all else R.string.review_empty_no_favorites
            ),
            fontSize = 18.sp,
            color = TitleColor,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(24.dp))

        NavigationBtn(
            text = stringResource(R.string.review_back),
            click = onBack,
        )
    }
}
