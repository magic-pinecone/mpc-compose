package org.mpc.web.data

import kotlinx.browser.localStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.mpc.domain.model.AppSettings
import org.mpc.domain.model.AppThemeMode
import org.mpc.domain.model.PortalAuthenticationMode
import org.mpc.domain.model.TimetableColorMode
import org.mpc.domain.repository.AppSettingsRepository
import org.mpc.domain.repository.SettingsWriteException

/** Settings in localStorage. Lite kept them in memory only, so there is nothing to migrate. */
internal class LocalStorageSettingsRepository : AppSettingsRepository {
    private val state = MutableStateFlow(read())

    override val settings: StateFlow<AppSettings> = state.asStateFlow()

    override suspend fun setThemeMode(themeMode: AppThemeMode) = write(THEME_MODE_KEY, themeMode.name) {
        copy(themeMode = themeMode)
    }

    // The web app has no Portal sign-in.
    override suspend fun setPortalAuthenticationMode(authenticationMode: PortalAuthenticationMode) = Unit

    override suspend fun setTimetableColorMode(colorMode: TimetableColorMode) = write(COLOR_MODE_KEY, colorMode.name) {
        copy(timetableColorMode = colorMode)
    }

    override suspend fun setHidesWeekend(hidesWeekend: Boolean) = write(HIDES_WEEKEND_KEY, hidesWeekend.toString()) {
        copy(hidesWeekend = hidesWeekend)
    }

    private fun write(
        key: String,
        value: String,
        change: AppSettings.() -> AppSettings,
    ) {
        try {
            localStorage.setItem(key, value)
        } catch (cause: Throwable) {
            // QuotaExceededError, or storage blocked (some private browsing modes).
            throw SettingsWriteException(cause)
        }
        state.value = state.value.change()
    }

    private fun read(): AppSettings {
        val defaults = AppSettings()
        fun item(key: String): String? = runCatching { localStorage.getItem(key) }.getOrNull()
        return defaults.copy(
            themeMode = AppThemeMode.entries.firstOrNull { it.name == item(THEME_MODE_KEY) } ?: defaults.themeMode,
            timetableColorMode = TimetableColorMode.entries.firstOrNull { it.name == item(COLOR_MODE_KEY) }
                ?: defaults.timetableColorMode,
            hidesWeekend = item(HIDES_WEEKEND_KEY)?.toBooleanStrictOrNull() ?: defaults.hidesWeekend,
        )
    }
}

private const val THEME_MODE_KEY = "magic_pinecone.settings.theme_mode"
private const val COLOR_MODE_KEY = "magic_pinecone.settings.timetable_color_mode"
private const val HIDES_WEEKEND_KEY = "magic_pinecone.settings.hides_weekend"
