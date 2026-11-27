package com.ibrohimapk3.learneasy.app.locale

import android.content.Context
import android.content.res.Configuration
import com.ibrohimapk3.learneasy.data.preferences.AppPreferences
import java.util.Locale

/**
 * Применяет язык, который пользователь выбрал в приложении (хранится в SharedPreferences).
 * Вызывается из MainActivity.attachBaseContext, поэтому все stringResource(...) в Compose
 * берут тексты из values/ (русский) или values-tg/ (таджикский).
 * Если язык ещё не выбран — остаётся язык системы.
 */
object LocaleHelper {

    fun wrap(context: Context): Context {
        val code = AppPreferences(context).getLanguage() ?: return context

        val locale = Locale.forLanguageTag(code)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}
