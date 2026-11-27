package com.ibrohimapk3.learneasy.presentation.activity

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ibrohimapk3.learneasy.app.locale.LocaleHelper
import com.ibrohimapk3.learneasy.app.navigation.AppNavGraph
import com.ibrohimapk3.learneasy.presentation.screen.language.view.LanguageSelectScreen
import com.ibrohimapk3.learneasy.presentation.ui.theme.LearnEasyTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val vm: MainActivityViewModel by viewModel()

    // Применяем выбранный пользователем язык ещё до создания интерфейса
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = true

        setContent {
            LearnEasyTheme {

                val isCompleted by vm.isCompleted.collectAsStateWithLifecycle()

                // Выбор языка показываем только при первом запуске, до онбординга.
                // После выбора activity пересоздаётся и стартует уже с нужным языком.
                val needsLanguage = remember { !isCompleted && !vm.isLanguageChosen() }

                Scaffold(
                    containerColor = Color.White
                ) { innerPadding ->
                    Log.d("isCompleted1", isCompleted.toString())
                    if (needsLanguage) {
                        LanguageSelectScreen(
                            modifier = Modifier.padding(innerPadding),
                            onLanguageSelected = { recreate() }
                        )
                    } else {
                        AppNavGraph(
                            isCompleted = isCompleted,
                            onLanguageChanged = { recreate() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
