package com.ibrohimapk3.learneasy.presentation.screen.settings.view.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository
import com.ibrohimapk3.learneasy.domain.srs.DEFAULT_SESSION_SIZE
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val SESSION_SIZE_OPTIONS = listOf(5, 10, 20, 50)

@Composable
fun ReviewSettingsCard() {
    val reviewSettings: ReviewSettingsRepository = koinInject()
    var sessionSize by remember { mutableStateOf(DEFAULT_SESSION_SIZE) }
    var direction by remember { mutableStateOf(ReviewDirection.EN_TO_RU) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(reviewSettings) {
        sessionSize = reviewSettings.getSessionSize()
        direction = reviewSettings.getDirection()
    }

    SettingsCard {
        SettingsSectionTitle(
            icon = Icons.Default.Refresh,
            title = stringResource(R.string.review_settings_section),
        )

        Text(
            text = stringResource(R.string.review_daily_limit),
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SESSION_SIZE_OPTIONS.forEach { option ->
                FilterChip(
                    selected = option == sessionSize,
                    onClick = {
                        sessionSize = option
                        coroutineScope.launch { reviewSettings.saveSessionSize(option) }
                    },
                    label = { Text(option.toString()) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White,
                        labelColor = PrimaryBlue,
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        Text(
            text = stringResource(R.string.review_direction),
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
        )
        ReviewDirection.entries.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        direction = option
                        coroutineScope.launch { reviewSettings.saveDirection(option) }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = option == direction,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = PrimaryBlue,
                        unselectedColor = PrimaryBlue,
                    ),
                )
                Text(
                    text = stringResource(
                        if (option == ReviewDirection.EN_TO_RU) R.string.review_dir_en_ru
                        else R.string.review_dir_ru_en
                    ),
                    color = PrimaryBlue,
                )
            }
        }
    }
}
