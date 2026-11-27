package com.ibrohimapk3.learneasy.presentation.screen.settings.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.language.view.component.LanguageCard
import com.ibrohimapk3.learneasy.presentation.screen.language.viewmodel.LanguageViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLanguageChanged: () -> Unit,
    modifier: Modifier = Modifier,
    vm: LanguageViewModel = koinViewModel(),
) {
    // Текущий язык берём из того, что реально показано на экране прямо сейчас
    val currentCode = LocalConfiguration.current.locales[0].language
    val currentLanguage = AppLanguage.fromCode(currentCode) ?: AppLanguage.RUSSIAN

    Column(modifier = modifier.fillMaxSize()) {
        TopBar(onClick = onBack, text = stringResource(R.string.settings_title))

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_language),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
            )

            AppLanguage.entries.forEach { language ->
                LanguageCard(
                    language = language,
                    isSelected = language == currentLanguage,
                    onClick = {
                        if (language != currentLanguage) {
                            vm.saveLanguage(language)
                            onLanguageChanged()
                        }
                    },
                )
            }
        }
    }
}
