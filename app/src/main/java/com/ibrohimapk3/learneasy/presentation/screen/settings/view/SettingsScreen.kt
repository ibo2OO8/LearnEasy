package com.ibrohimapk3.learneasy.presentation.screen.settings.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.language.view.component.LanguageCard
import org.koin.compose.koinInject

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
    var name by remember { mutableStateOf(getNameUseCase.getName().orEmpty()) }

    Column(modifier = modifier.fillMaxSize()) {
        TopBar(onClick = onBack, text = stringResource(R.string.settings_title))

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_name),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.name_label)) },
                placeholder = { Text(stringResource(R.string.name_placeholder)) },
                singleLine = true,
            )

            Button(
                onClick = { saveNameUseCase.saveName(name) },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }

            Text(
                text = stringResource(R.string.settings_language),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 8.dp),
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
}
