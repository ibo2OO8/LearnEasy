package com.ibrohimapk3.learneasy.presentation.screen.settings.view.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.domain.usecase.saveName.GetNameUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveName.SaveNameUseCase
import com.ibrohimapk3.learneasy.presentation.core.component.NavigationBtn
import com.ibrohimapk3.learneasy.presentation.ui.theme.BgCardBlue
import com.ibrohimapk3.learneasy.presentation.ui.theme.PrimaryBlue
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private const val MAX_NAME_LENGTH = 13

@Composable
fun NameSettingsCard(onNameSaved: (String) -> Unit = {}) {
    val getNameUseCase: GetNameUseCase = koinInject()
    val saveNameUseCase: SaveNameUseCase = koinInject()
    var name by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(getNameUseCase) {
        name = getNameUseCase.getName().orEmpty().take(MAX_NAME_LENGTH)
    }

    SettingsCard {
        SettingsSectionTitle(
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
                        val savedName = name.take(MAX_NAME_LENGTH)
                        saveNameUseCase.saveName(savedName)
                        onNameSaved(savedName)
                    }
                }
            },
        )
    }
}
