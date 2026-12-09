package org.mpc.presentation.theme

/*
 * The design tokens as plain values, so every UI reads the same ones: Compose converts them to Dp and shapes
 * (`MpcSpacing`, `MpcShapes` in :shared), and the web turns them into CSS custom properties. Colors and type are
 * roles, not values: Android resolves them from its Material scheme, iOS from UIKit, and the web from M3E's scheme,
 * each through the Material role named here (iOS has its own UIKit mapping).
 */

/** Lite's seed blue (ARGB). The web derives its Material scheme from it. */
public const val MPC_SEED_COLOR: Long = 0xFF2196F3

public enum class MpcSpacingToken(
    public val dp: Int,
) {
    HAIRLINE(1),
    SPACE_1(4),
    SPACE_2(8),
    SPACE_3(12),
    CARD(14),
    SPACE_4(16),
    SPACE_6(24),
    SPACE_8(32),
}

public enum class MpcShapeToken(
    public val radiusDp: Int,
) {
    SWATCH(3),
    BLOCK(4),
    BADGE(8),
    CARD(16),

    /** Top corners only. */
    SHEET(28),
}

/** The Material 3 color roles the Mpc roles resolve to. */
public enum class MaterialColorRole {
    PRIMARY,
    ON_PRIMARY,
    PRIMARY_CONTAINER,
    ON_PRIMARY_CONTAINER,
    SECONDARY_CONTAINER,
    ON_SECONDARY_CONTAINER,
    ERROR,
    ERROR_CONTAINER,
    ON_ERROR_CONTAINER,
    SURFACE,
    SURFACE_CONTAINER_LOW,
    SURFACE_CONTAINER_HIGH,
    ON_SURFACE,
    ON_SURFACE_VARIANT,
    OUTLINE,
    OUTLINE_VARIANT,
}

/** Mpc color roles (the fields of `MpcColors`) and the Material role each takes on Android and the web. */
public enum class MpcColorRole(
    public val material: MaterialColorRole,
) {
    BACKGROUND(MaterialColorRole.SURFACE),
    SURFACE(MaterialColorRole.SURFACE_CONTAINER_LOW),
    SURFACE_SELECTED(MaterialColorRole.SURFACE_CONTAINER_HIGH),
    FILL_QUIET(MaterialColorRole.SECONDARY_CONTAINER),
    ON_FILL_QUIET(MaterialColorRole.ON_SECONDARY_CONTAINER),
    LABEL(MaterialColorRole.ON_SURFACE),
    LABEL_SECONDARY(MaterialColorRole.ON_SURFACE_VARIANT),
    LABEL_TERTIARY(MaterialColorRole.OUTLINE),
    SEPARATOR(MaterialColorRole.OUTLINE_VARIANT),
    BORDER_STRONG(MaterialColorRole.OUTLINE),
    ACCENT(MaterialColorRole.PRIMARY),
    ON_ACCENT(MaterialColorRole.ON_PRIMARY),
    ACCENT_CONTAINER(MaterialColorRole.PRIMARY_CONTAINER),
    ON_ACCENT_CONTAINER(MaterialColorRole.ON_PRIMARY_CONTAINER),
    DESTRUCTIVE(MaterialColorRole.ERROR),
    DESTRUCTIVE_CONTAINER(MaterialColorRole.ERROR_CONTAINER),
    ON_DESTRUCTIVE_CONTAINER(MaterialColorRole.ON_ERROR_CONTAINER),
}

/** The Material 3 type scale roles the Mpc type roles resolve to. */
public enum class MaterialTypeRole {
    HEADLINE_SMALL,
    TITLE_LARGE,
    TITLE_MEDIUM,
    BODY_LARGE,
    BODY_MEDIUM,
    BODY_SMALL,
    LABEL_MEDIUM,
    LABEL_SMALL,
}

/** Mpc type roles (the fields of `MpcTypography`), with a weight where the Mpc role overrides Material's. */
public enum class MpcTypeRole(
    public val material: MaterialTypeRole,
    public val fontWeight: Int? = null,
) {
    SCREEN_TITLE(MaterialTypeRole.HEADLINE_SMALL),
    SECTION_TITLE(MaterialTypeRole.TITLE_LARGE),
    HEADLINE(MaterialTypeRole.TITLE_MEDIUM, fontWeight = 600),
    BODY(MaterialTypeRole.BODY_LARGE),
    SUPPORTING(MaterialTypeRole.BODY_MEDIUM),
    CAPTION(MaterialTypeRole.BODY_SMALL),
    LABEL(MaterialTypeRole.LABEL_MEDIUM),
    MICRO(MaterialTypeRole.LABEL_SMALL),
}
