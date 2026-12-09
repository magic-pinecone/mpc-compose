package org.mpc.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Immutable
data class MpcColors(
    val background: Color,
    val surface: Color,
    val surfaceSelected: Color,
    val fillQuiet: Color,
    val onFillQuiet: Color,
    val label: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val separator: Color,
    val borderStrong: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val destructive: Color,
    val destructiveContainer: Color,
    val onDestructiveContainer: Color,
)

@Immutable
data class MpcTypography(
    val screenTitle: TextStyle,
    val sectionTitle: TextStyle,
    val headline: TextStyle,
    val body: TextStyle,
    val supporting: TextStyle,
    val caption: TextStyle,
    val label: TextStyle,
    val micro: TextStyle,
)

/** [MpcSpacingToken] as Dp. */
object MpcSpacing {
    val hairline = MpcSpacingToken.HAIRLINE.toDp()
    val space1 = MpcSpacingToken.SPACE_1.toDp()
    val space2 = MpcSpacingToken.SPACE_2.toDp()
    val space3 = MpcSpacingToken.SPACE_3.toDp()
    val card = MpcSpacingToken.CARD.toDp()
    val space4 = MpcSpacingToken.SPACE_4.toDp()
    val space6 = MpcSpacingToken.SPACE_6.toDp()
    val space8 = MpcSpacingToken.SPACE_8.toDp()
}

/** [MpcShapeToken] as Compose shapes. */
object MpcShapes {
    val swatch = RoundedCornerShape(MpcShapeToken.SWATCH.radiusDp.dp)
    val block = RoundedCornerShape(MpcShapeToken.BLOCK.radiusDp.dp)
    val badge = RoundedCornerShape(MpcShapeToken.BADGE.radiusDp.dp)
    val card = RoundedCornerShape(MpcShapeToken.CARD.radiusDp.dp)
    val sheet = RoundedCornerShape(topStart = MpcShapeToken.SHEET.radiusDp.dp, topEnd = MpcShapeToken.SHEET.radiusDp.dp)
}

private fun MpcSpacingToken.toDp() = dp.dp
