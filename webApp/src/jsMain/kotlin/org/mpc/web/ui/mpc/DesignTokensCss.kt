package org.mpc.web.ui.mpc

import org.jetbrains.compose.web.css.StyleScope
import org.mpc.presentation.theme.MPC_SEED_COLOR
import org.mpc.presentation.theme.MpcColorRole
import org.mpc.presentation.theme.MpcShapeToken
import org.mpc.presentation.theme.MpcSpacingToken
import org.mpc.presentation.theme.MpcTypeRole

/**
 * The web's token resolver, next to Android's Material scheme and iOS's UIKit colors: :core's tokens become CSS
 * custom properties, which the stylesheet reads instead of raw values.
 * - `--mpc-color-<role>` and `--mpc-type-<role>-*` point at M3E's scheme (`--md-sys-*`), seeded from [MPC_SEED_COLOR].
 * - `--mpc-space-<token>` and `--mpc-shape-<token>` hold the values themselves.
 * Declare them on `m3e-theme`, which carries the `--md-sys-*` properties they refer to.
 */
internal fun StyleScope.designTokenProperties() {
    MpcColorRole.entries.forEach { role ->
        property("--mpc-color-${role.cssName}", "var(--md-sys-color-${role.material.cssName})")
    }
    MpcTypeRole.entries.forEach { role ->
        val scale = "--md-sys-typescale-${role.material.cssName}"
        property("--mpc-type-${role.cssName}-font-size", "var($scale-font-size)")
        property("--mpc-type-${role.cssName}-line-height", "var($scale-line-height)")
        property("--mpc-type-${role.cssName}-tracking", "var($scale-tracking)")
        property("--mpc-type-${role.cssName}-font-weight", role.fontWeight?.toString() ?: "var($scale-font-weight)")
    }
    // SPACE_4 becomes --mpc-space-4, like MpcSpacing.space4.
    MpcSpacingToken.entries.forEach { token ->
        property("--mpc-space-${token.cssName.removePrefix("space-")}", "${token.dp}px")
    }
    MpcShapeToken.entries.forEach { token -> property("--mpc-shape-${token.cssName}", "${token.radiusDp}px") }
    // Compose's CourseCard corner, for M3E's cards too.
    property("--m3e-card-shape", "var(--mpc-shape-card)")
}

/** [MPC_SEED_COLOR] as `#RRGGBB`, for m3e-theme's `color`. */
internal val seedColorHex: String = "#" + (MPC_SEED_COLOR and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()

private val Enum<*>.cssName: String get() = name.lowercase().replace('_', '-')
