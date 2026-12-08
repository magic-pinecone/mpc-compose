package org.mpc.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
actual fun platformTimetablePalette(darkTheme: Boolean): List<TimetableBlockColors> = MaterialTimetableSwatches.map { swatch ->
    TimetableBlockColors(
        container = Color(swatch.fill(darkTheme)),
        content = Color(swatch.content(darkTheme)),
    )
}
