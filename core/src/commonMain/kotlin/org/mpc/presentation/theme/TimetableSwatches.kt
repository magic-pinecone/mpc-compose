package org.mpc.presentation.theme

import kotlin.math.pow

/** A timetable block fill as 0xAARRGGBB, for light and dark themes. */
public data class TimetableSwatch(
    val lightFill: Long,
    val darkFill: Long,
) {
    public fun fill(darkTheme: Boolean): Long = if (darkTheme) darkFill else lightFill

    /** Black or white text, whichever contrasts more with the fill (WCAG). */
    public fun content(darkTheme: Boolean): Long {
        val luminance = relativeLuminance(fill(darkTheme))
        val blackContrast = (luminance + WCAG_LUMINANCE_OFFSET) / WCAG_LUMINANCE_OFFSET
        val whiteContrast = (1.0 + WCAG_LUMINANCE_OFFSET) / (luminance + WCAG_LUMINANCE_OFFSET)
        return if (whiteContrast > blackContrast) WHITE else BLACK
    }
}

/**
 * Standard Material Design 2014 hues: shade 200 in light mode, shade 700 in dark mode, in the stable
 * BLUE, GREEN, ORANGE, PURPLE, TEAL, INDIGO, PINK, MINT (Light Green), RED, CYAN, YELLOW order.
 * Android and the web use them; iOS uses UIKit's system colors instead.
 * https://m2.material.io/design/color/the-color-system.html#tools-for-picking-colors
 */
public val MaterialTimetableSwatches: List<TimetableSwatch> = listOf(
    TimetableSwatch(0xFF90CAF9, 0xFF1976D2), // Blue
    TimetableSwatch(0xFFA5D6A7, 0xFF388E3C), // Green
    TimetableSwatch(0xFFFFCC80, 0xFFF57C00), // Orange
    TimetableSwatch(0xFFCE93D8, 0xFF7B1FA2), // Purple
    TimetableSwatch(0xFF80CBC4, 0xFF00796B), // Teal
    TimetableSwatch(0xFF9FA8DA, 0xFF303F9F), // Indigo
    TimetableSwatch(0xFFF48FB1, 0xFFC2185B), // Pink
    TimetableSwatch(0xFFC5E1A5, 0xFF689F38), // Mint (Light Green)
    TimetableSwatch(0xFFEF9A9A, 0xFFD32F2F), // Red
    TimetableSwatch(0xFF80DEEA, 0xFF0097A7), // Cyan
    TimetableSwatch(0xFFFFF59D, 0xFFFBC02D), // Yellow
)

private const val WCAG_LUMINANCE_OFFSET = 0.05
private const val WHITE = 0xFFFFFFFF
private const val BLACK = 0xFF000000

@Suppress("MagicNumber") // sRGB channel layout and WCAG relative luminance coefficients.
private fun relativeLuminance(argb: Long): Double {
    fun channel(shift: Int): Double {
        val c = ((argb shr shift) and 0xFF) / 255.0
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
}
