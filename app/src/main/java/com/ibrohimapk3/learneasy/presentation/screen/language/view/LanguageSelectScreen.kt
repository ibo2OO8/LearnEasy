package com.ibrohimapk3.learneasy.presentation.screen.language.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.presentation.screen.language.view.component.LanguageCard
import com.ibrohimapk3.learneasy.presentation.screen.language.viewmodel.LanguageViewModel
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import org.koin.androidx.compose.koinViewModel

/**
 * Первый экран при самом первом запуске (до онбординга).
 * Язык сохраняется в SharedPreferences, после чего activity пересоздаётся (onLanguageSelected).
 */
@Composable
fun LanguageSelectScreen(
    onLanguageSelected: () -> Unit,
    modifier: Modifier = Modifier,
    vm: LanguageViewModel = koinViewModel(),
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 60.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(96.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.language_select_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 35.sp,
            textAlign = TextAlign.Center,
            color = PrimaryBlue,
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
            AppLanguage.entries.forEach { language ->
                LanguageCard(
                    language = language,
                    isSelected = false,
                    onClick = {
                        vm.saveLanguage(language)
                        onLanguageSelected()
                    },
                )
            }
        }
    }
}
