package com.ibrohimapk3.learneasy.presentation.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ibrohimapk3.learneasy.app.navigation.AppNavGraph
import com.ibrohimapk3.learneasy.presentation.locale.ProvideAppLanguage
import com.ibrohimapk3.learneasy.presentation.screen.language.view.LanguageSelectScreen
import com.ibrohimapk3.learneasy.presentation.ui.theme.LearnEasyTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val vm: MainActivityViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Должно быть до super.onCreate: системный сплэш висит, пока настройки не прочитаны
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !vm.isReady.value }

        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = true

        setContent {
            val language by vm.language.collectAsStateWithLifecycle()

            // Язык применяется прямо в Compose: activity не пересоздаётся, экран не мигает
            ProvideAppLanguage(language) {
                LearnEasyTheme {

                    val isCompleted by vm.isCompleted.collectAsStateWithLifecycle()
                    val isReady by vm.isReady.collectAsStateWithLifecycle()

                    // Выбор языка показываем только при первом запуске, до онбординга
                    val needsLanguage = !isCompleted && language == null

                    Scaffold(
                        containerColor = Color.White
                    ) { innerPadding ->
                        if (!isReady) {
                            // Настройки ещё читаются: показываем пустой белый экран
                            return@Scaffold
                        }
                        if (needsLanguage) {
                            LanguageSelectScreen(
                                modifier = Modifier.padding(innerPadding),
                                onLanguageSelected = vm::changeLanguage
                            )
                        } else {
                            AppNavGraph(
                                isCompleted = isCompleted,
                                onLanguageChanged = vm::changeLanguage,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
