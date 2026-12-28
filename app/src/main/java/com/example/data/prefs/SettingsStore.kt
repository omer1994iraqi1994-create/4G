package com.example.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings {
        val langCode = prefs.getString(KEY_LANGUAGE, AppLanguage.ARABIC.code) ?: AppLanguage.ARABIC.code
        val themeName = prefs.getString(KEY_THEME, ThemePreference.DARK.name) ?: ThemePreference.DARK.name
        return AppSettings(
            language = if (langCode == AppLanguage.ENGLISH.code) AppLanguage.ENGLISH else AppLanguage.ARABIC,
            themePreference = runCatching { ThemePreference.valueOf(themeName) }.getOrDefault(ThemePreference.DARK),
            showVoLteWarningBeforeLteOnly = prefs.getBoolean(KEY_VOLTE_WARNING, true),
            selectedSimSlotIndex = prefs.getInt(KEY_SIM_SLOT, 0).coerceIn(0, 1)
        )
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        prefs.edit()
            .putString(KEY_LANGUAGE, updated.language.code)
            .putString(KEY_THEME, updated.themePreference.name)
            .putBoolean(KEY_VOLTE_WARNING, updated.showVoLteWarningBeforeLteOnly)
            .putInt(KEY_SIM_SLOT, updated.selectedSimSlotIndex)
            .apply()
        _settings.value = updated
    }

    companion object {
        private const val PREFS_NAME = "lte_only_pro_settings"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME = "theme"
        private const val KEY_VOLTE_WARNING = "volte_warning"
        private const val KEY_SIM_SLOT = "sim_slot"
    }
}
