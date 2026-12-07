package org.mpc.domain.repository

import kotlinx.coroutines.flow.Flow
import org.mpc.domain.model.AppSettings
import org.mpc.domain.model.AppThemeMode
import org.mpc.domain.model.PortalAuthenticationMode
import org.mpc.domain.model.TimetableColorMode

/** Setters throw [SettingsWriteException] when the settings can't be stored; anything else is a bug. */
public interface AppSettingsRepository {
    public val settings: Flow<AppSettings>

    public suspend fun setThemeMode(themeMode: AppThemeMode)

    public suspend fun setPortalAuthenticationMode(authenticationMode: PortalAuthenticationMode)

    public suspend fun setTimetableColorMode(colorMode: TimetableColorMode)

    public suspend fun setHidesWeekend(hidesWeekend: Boolean)
}

/** The settings store couldn't be written, e.g. disk full or storage blocked by the browser. */
public class SettingsWriteException(
    cause: Throwable,
) : Exception(cause.message, cause)
