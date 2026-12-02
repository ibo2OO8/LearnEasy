package com.ibrohimapk3.learneasy.presentation.screen.settings.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.presentation.core.component.TopBar
import com.ibrohimapk3.learneasy.presentation.screen.settings.view.component.LanguageSettingsCard
import com.ibrohimapk3.learneasy.presentation.screen.settings.view.component.NameSettingsCard
import com.ibrohimapk3.learneasy.presentation.screen.settings.view.component.ReviewSettingsCard
import com.ibrohimapk3.learneasy.presentation.ui.theme.ThirdlyBlue

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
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
            NameSettingsCard()
            LanguageSettingsCard(onLanguageChanged = onLanguageChanged)
            ReviewSettingsCard()

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
