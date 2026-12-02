package com.ibrohimapk3.learneasy.presentation.screen.review.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.Grade
import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.srs.Sm2Scheduler
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.review.viewmodel.ReviewItem
import com.ibrohimapk3.learneasy.presentation.screen.review.viewmodel.ReviewViewModel
import com.ibrohimapk3.learneasy.presentation.tts.rememberTextToSpeech
import org.koin.androidx.compose.koinViewModel

@Composable
fun ReviewScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val speak = rememberTextToSpeech()

    Column(modifier = modifier.fillMaxSize()) {
        TopBar(onClick = onBack, text = stringResource(R.string.review_title))

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            state.isSessionDone && state.total == 0 -> EmptyReview(
                hasFavorites = state.hasFavorites,
                onBack = onBack,
                onPractice = viewModel::startPractice,
            )

            state.isSessionDone -> ReviewSummary(
                total = state.total,
                correct = state.correct,
                onBack = onBack,
                onPractice = viewModel::startPractice,
            )

            else -> state.current?.let { item ->
                val front = if (state.direction == ReviewDirection.EN_TO_RU) item.word.english else item.word.translation
                val back = if (state.direction == ReviewDirection.EN_TO_RU) item.word.translation else item.word.english
                ReviewCardContent(
                    item = item,
                    front = front,
                    back = back,
                    revealed = state.revealed,
                    finished = state.finished,
                    total = state.total,
                    onReveal = viewModel::reveal,
                    onSpeak = { speak(item.word.english) },
                    onAnswer = viewModel::answer,
                )
            }
        }
    }
}

@Composable
private fun ReviewCardContent(
    item: ReviewItem,
    front: String,
    back: String,
    revealed: Boolean,
    finished: Int,
    total: Int,
    onReveal: () -> Unit,
    onSpeak: () -> Unit,
    onAnswer: (Grade) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else finished.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.review_progress, finished, total),
            style = MaterialTheme.typography.labelMedium,
        )

        Card(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = front,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = onSpeak) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = stringResource(R.string.review_speak),
                    )
                }

                if (revealed) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                    Text(
                        text = back,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    if (item.word.example.isNotBlank()) {
                        Text(
                            text = item.word.example,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                }
            }
        }

        if (revealed) {
            GradeButtons(card = item.card, onAnswer = onAnswer)
        } else {
            Button(onClick = onReveal, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.review_show_answer))
            }
        }
    }
}

@Composable
private fun GradeButtons(card: ReviewCard, onAnswer: (Grade) -> Unit) {
    val options = listOf(
        Grade.AGAIN to R.string.review_again,
        Grade.HARD to R.string.review_hard,
        Grade.GOOD to R.string.review_good,
        Grade.EASY to R.string.review_easy,
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (grade, labelRes) ->
                    val days = Sm2Scheduler.previewIntervalDays(card, grade)
                    Button(
                        onClick = { onAnswer(grade) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(labelRes))
                            Text(
                                text = stringResource(R.string.review_interval, days),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewSummary(
    total: Int,
    correct: Int,
    onBack: () -> Unit,
    onPractice: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.review_done_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.review_summary, total, correct),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 12.dp),
        )
        Button(onClick = onPractice, modifier = Modifier.padding(top = 24.dp)) {
            Text(stringResource(R.string.review_practice))
        }
        Button(onClick = onBack, modifier = Modifier.padding(top = 12.dp)) {
            Text(stringResource(R.string.review_back))
        }
    }
}

@Composable
private fun EmptyReview(
    hasFavorites: Boolean,
    onBack: () -> Unit,
    onPractice: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(
                if (hasFavorites) R.string.review_empty_all else R.string.review_empty_no_favorites
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
        if (hasFavorites) {
            Button(onClick = onPractice, modifier = Modifier.padding(top = 24.dp)) {
                Text(stringResource(R.string.review_practice))
            }
        }
        Button(onClick = onBack, modifier = Modifier.padding(top = 12.dp)) {
            Text(stringResource(R.string.review_back))
        }
    }
}
