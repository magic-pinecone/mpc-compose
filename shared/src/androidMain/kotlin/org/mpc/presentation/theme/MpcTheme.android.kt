package org.mpc.presentation.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

@Composable
internal actual fun PlatformMpcTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colorScheme =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) darkColorScheme() else lightColorScheme()
        }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
    ) {
        CompositionLocalProvider(
            LocalMpcColors provides colorScheme.toMpcColors(),
            LocalMpcTypography provides MaterialTheme.typography.toMpcTypography(),
            content = content,
        )
    }
}

internal fun ColorScheme.toMpcColors() = MpcColors(
    background = color(MpcColorRole.BACKGROUND),
    surface = color(MpcColorRole.SURFACE),
    surfaceSelected = color(MpcColorRole.SURFACE_SELECTED),
    fillQuiet = color(MpcColorRole.FILL_QUIET),
    onFillQuiet = color(MpcColorRole.ON_FILL_QUIET),
    label = color(MpcColorRole.LABEL),
    labelSecondary = color(MpcColorRole.LABEL_SECONDARY),
    labelTertiary = color(MpcColorRole.LABEL_TERTIARY),
    separator = color(MpcColorRole.SEPARATOR),
    borderStrong = color(MpcColorRole.BORDER_STRONG),
    accent = color(MpcColorRole.ACCENT),
    onAccent = color(MpcColorRole.ON_ACCENT),
    accentContainer = color(MpcColorRole.ACCENT_CONTAINER),
    onAccentContainer = color(MpcColorRole.ON_ACCENT_CONTAINER),
    destructive = color(MpcColorRole.DESTRUCTIVE),
    destructiveContainer = color(MpcColorRole.DESTRUCTIVE_CONTAINER),
    onDestructiveContainer = color(MpcColorRole.ON_DESTRUCTIVE_CONTAINER),
)

@Suppress("CyclomaticComplexMethod") // Exhaustive mapping of Material color roles.
private fun ColorScheme.color(role: MpcColorRole): Color = when (role.material) {
    MaterialColorRole.PRIMARY -> primary
    MaterialColorRole.ON_PRIMARY -> onPrimary
    MaterialColorRole.PRIMARY_CONTAINER -> primaryContainer
    MaterialColorRole.ON_PRIMARY_CONTAINER -> onPrimaryContainer
    MaterialColorRole.SECONDARY_CONTAINER -> secondaryContainer
    MaterialColorRole.ON_SECONDARY_CONTAINER -> onSecondaryContainer
    MaterialColorRole.ERROR -> error
    MaterialColorRole.ERROR_CONTAINER -> errorContainer
    MaterialColorRole.ON_ERROR_CONTAINER -> onErrorContainer
    MaterialColorRole.SURFACE -> surface
    MaterialColorRole.SURFACE_CONTAINER_LOW -> surfaceContainerLow
    MaterialColorRole.SURFACE_CONTAINER_HIGH -> surfaceContainerHigh
    MaterialColorRole.ON_SURFACE -> onSurface
    MaterialColorRole.ON_SURFACE_VARIANT -> onSurfaceVariant
    MaterialColorRole.OUTLINE -> outline
    MaterialColorRole.OUTLINE_VARIANT -> outlineVariant
}

private fun Typography.toMpcTypography() = MpcTypography(
    screenTitle = style(MpcTypeRole.SCREEN_TITLE),
    sectionTitle = style(MpcTypeRole.SECTION_TITLE),
    headline = style(MpcTypeRole.HEADLINE),
    body = style(MpcTypeRole.BODY),
    supporting = style(MpcTypeRole.SUPPORTING),
    caption = style(MpcTypeRole.CAPTION),
    label = style(MpcTypeRole.LABEL),
    micro = style(MpcTypeRole.MICRO),
)

private fun Typography.style(role: MpcTypeRole): TextStyle {
    val material = when (role.material) {
        MaterialTypeRole.HEADLINE_SMALL -> headlineSmall
        MaterialTypeRole.TITLE_LARGE -> titleLarge
        MaterialTypeRole.TITLE_MEDIUM -> titleMedium
        MaterialTypeRole.BODY_LARGE -> bodyLarge
        MaterialTypeRole.BODY_MEDIUM -> bodyMedium
        MaterialTypeRole.BODY_SMALL -> bodySmall
        MaterialTypeRole.LABEL_MEDIUM -> labelMedium
        MaterialTypeRole.LABEL_SMALL -> labelSmall
    }
    return role.fontWeight?.let { material.copy(fontWeight = FontWeight(it)) } ?: material
}
