package com.ibrohimapk3.learneasy.presentation.screen.settings.view.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.presentation.screen.language.view.component.LanguageCard

@Composable
fun LanguageSettingsCard(onLanguageChanged: (AppLanguage) -> Unit) {
    val currentCode = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language
    val currentLanguage = AppLanguage.fromCode(currentCode) ?: AppLanguage.RUSSIAN

    SettingsCard {
        SettingsSectionTitle(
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
