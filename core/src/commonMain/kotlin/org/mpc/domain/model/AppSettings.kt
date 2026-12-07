package org.mpc.domain.model

public enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

public enum class PortalAuthenticationMode {
    SECURE_CREDENTIALS,
    MANUAL_PORTAL,
}

public enum class TimetableColorMode {
    CATEGORY,
    SHUFFLED,
}

public data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val portalAuthenticationMode: PortalAuthenticationMode = PortalAuthenticationMode.MANUAL_PORTAL,
    val timetableColorMode: TimetableColorMode = TimetableColorMode.CATEGORY,
)
