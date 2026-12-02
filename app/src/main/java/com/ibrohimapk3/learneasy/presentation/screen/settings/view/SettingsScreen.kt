package com.ibrohimapk3.learneasy.presentation.screen.settings.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.domain.usecase.saveName.GetNameUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveName.SaveNameUseCase
import com.ibrohimapk3.learneasy.presentation.core.component.NavigationBtn
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.language.view.component.LanguageCard
import com.ibrohimapk3.learneasy.presentation.ui.theme.BgCardBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.SecondaryBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.ThirdlyBlue
import org.koin.compose.koinInject
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.RadioButton
import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository
import com.ibrohimapk3.learneasy.domain.srs.DEFAULT_NEW_CARDS_PER_DAY
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentCode = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language
    val currentLanguage = AppLanguage.fromCode(currentCode) ?: AppLanguage.RUSSIAN
    val getNameUseCase: GetNameUseCase = koinInject()
    val saveNameUseCase: SaveNameUseCase = koinInject()
    var name by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(getNameUseCase) {
        name = getNameUseCase.getName().orEmpty().take(MAX_NAME_LENGTH)
    }

    val reviewSettings: ReviewSettingsRepository = koinInject()
    var dailyLimit by remember { mutableStateOf(DEFAULT_NEW_CARDS_PER_DAY) }
    var direction by remember { mutableStateOf(ReviewDirection.EN_TO_RU) }

    LaunchedEffect(reviewSettings) {
        dailyLimit = reviewSettings.getDailyNewLimit()
        direction = reviewSettings.getDirection()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ThirdlyBlue),
    ) {
        Column(modifier = Modifier.background(Color.White)) {
            TopBar(onClick = onBack, text = stringResource(R.string.settings_title))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BgCardBlue),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SectionTitle(
                        icon = Icons.Default.Person,
                        title = stringResource(R.string.settings_name),
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(MAX_NAME_LENGTH) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.name_label)) },
                        placeholder = { Text(stringResource(R.string.name_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            focusedLabelColor = PrimaryBlue,
                            cursorColor = PrimaryBlue,
                            unfocusedBorderColor = BgCardBlue,
                        ),
                    )

                    NavigationBtn(
                        text = stringResource(R.string.action_save),
                        click = {
                            if (name.isNotBlank()) {
                                coroutineScope.launch {
                                    saveNameUseCase.saveName(name.take(MAX_NAME_LENGTH))
                                }
                            }
                        },
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BgCardBlue),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SectionTitle(
                        icon = Icons.Default.Language,
                        title = stringResource(R.string.settings_language),
                    )

                    AppLanguage.entries.forEach { language ->
                        LanguageCard(
                            language = language,
                            isSelected = language == currentLanguage,
                            onClick = {
                                if (language != currentLanguage) onLanguageChanged(language)
                            },
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ThirdlyBlue),
                border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    SectionTitle(
                        icon = Icons.Default.Refresh,
                        title = stringResource(R.string.review_settings_section),
                    )

                    Text(
                        text = stringResource(R.string.review_daily_limit),
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DAILY_LIMIT_OPTIONS.forEach { option ->
                            FilterChip(
                                selected = option == dailyLimit,
                                onClick = {
                                    dailyLimit = option
                                    coroutineScope.launch { reviewSettings.saveDailyNewLimit(option) }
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

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

private const val MAX_NAME_LENGTH = 13

private val DAILY_LIMIT_OPTIONS = listOf(5, 10, 20, 30)

@Composable
private fun SectionTitle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SecondaryBlue,
        )
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SecondaryBlue,
        )
    }
}
