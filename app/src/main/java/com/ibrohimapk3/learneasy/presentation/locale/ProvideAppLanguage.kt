package com.ibrohimapk3.learneasy.presentation.locale

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import java.util.Locale

/**
 * Применяет выбранный язык ко всему Compose-интерфейсу.
 *
 * stringResource(...) берёт тексты из "ресурсов", которые лежат в LocalResources.
 * Мы подставляем сюда ресурсы с нужным языком (values или values-tg).
 * Когда язык меняется, Compose сам перерисовывает экран, а activity не пересоздаётся,
 * поэтому нет мигания и не теряется состояние экрана.
 *
 * language == null — язык не выбран, остаётся язык системы.
 */
@Composable
fun ProvideAppLanguage(
    language: AppLanguage?,
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current

    val environment = remember(baseContext, baseConfiguration, language) {
        createEnvironment(baseContext, baseConfiguration, language)
    }

    CompositionLocalProvider(
        LocalContext provides environment.context,
        LocalConfiguration provides environment.configuration,
        LocalResources provides environment.resources,
        content = content,
    )
}

private class LanguageEnvironment(
    val context: Context,
    val configuration: Configuration,
    val resources: Resources,
)

private fun createEnvironment(
    base: Context,
    baseConfiguration: Configuration,
    language: AppLanguage?,
): LanguageEnvironment {
    if (language == null) {
        return LanguageEnvironment(base, baseConfiguration, base.resources)
    }

    val locale = Locale.forLanguageTag(language.code)
    val configuration = Configuration(baseConfiguration).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }
    val localizedResources = base.createConfigurationContext(configuration).resources

    // ContextWrapper сохраняет связь с activity (нужна навигации), подменяются только ресурсы
    val localizedContext = object : ContextWrapper(base) {
        override fun getResources(): Resources = localizedResources
    }
    return LanguageEnvironment(localizedContext, configuration, localizedResources)
}
