package com.ibrohimapk3.learneasy.presentation.screen.onboarding.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.component.ChooseLevelComponent
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.component.GetNameComponent
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.component.GreetingComponent
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.component.LevelQuizComponent
import com.ibrohimapk3.learneasy.presentation.screen.onboarding.view.component.WhichLevelUserHasComponent

enum class OnBoardingComponents {
    Greeting, WhichLevel, ChooseLevel, LevelQuiz, GetName,
}

/** Минимальный интервал между переходами: второй клик быстрее этого времени игнорируется. */
private const val NAVIGATION_DEBOUNCE_MS = 500L

/** История переходов сохраняется при повороте экрана. */
private val historySaver = listSaver<SnapshotStateList<OnBoardingComponents>, String>(
    save = { list -> list.map { it.name } },
    restore = { names -> names.map { OnBoardingComponents.valueOf(it) }.toMutableStateList() },
)

@Composable
fun OnBoardingScreen(modifier: Modifier, toScreen: () -> Unit) {
    var screenState by rememberSaveable { mutableStateOf(OnBoardingComponents.Greeting) }
    val history = rememberSaveable(saver = historySaver) { mutableStateListOf<OnBoardingComponents>() }
    var lastNavigationAt by remember { mutableLongStateOf(0L) }

    // Защита от двойного нажатия: без неё второй клик попадал уже на следующий экран
    // и пропускал шаги, из-за чего мог появиться пустой экран квиза.
    fun canNavigate(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastNavigationAt < NAVIGATION_DEBOUNCE_MS) return false
        lastNavigationAt = now
        return true
    }

    val navigateTo: (OnBoardingComponents) -> Unit = { next ->
        if (canNavigate()) {
            history.add(screenState)
            screenState = next
        }
    }

    val goBack: () -> Unit = {
        if (history.isNotEmpty() && canNavigate()) {
            screenState = history.removeAt(history.lastIndex)
        }
    }

    val finish: () -> Unit = {
        if (canNavigate()) toScreen()
    }

    // Системная кнопка «назад» ведёт на предыдущий шаг, а на первом шаге закрывает приложение
    BackHandler(enabled = history.isNotEmpty(), onBack = goBack)

    Column(modifier = modifier.fillMaxSize()) {
        if (history.isNotEmpty()) {
            Row(modifier = Modifier.statusBarsPadding().padding(start = 8.dp, top = 8.dp)) {
                IconButton(onClick = goBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                    )
                }
            }
        }

        val contentModifier = Modifier.weight(1f)

        when (screenState) {
            OnBoardingComponents.Greeting -> GreetingComponent(
                modifier = contentModifier, nextScreen = navigateTo)

            OnBoardingComponents.WhichLevel -> WhichLevelUserHasComponent(
                modifier = contentModifier, nextScreen = navigateTo)

            OnBoardingComponents.ChooseLevel -> ChooseLevelComponent(
                modifier = contentModifier, onNext = navigateTo)

            OnBoardingComponents.GetName -> GetNameComponent(
                modifier = contentModifier, nextScreen = finish)

            OnBoardingComponents.LevelQuiz -> LevelQuizComponent(
                modifier = contentModifier, nextScreen = navigateTo)
        }
    }
}
