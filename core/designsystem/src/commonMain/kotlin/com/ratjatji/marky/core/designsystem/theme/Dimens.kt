package com.ratjatji.marky.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 4-point spacing scale (`tokens.js` SPACE). Gutters: 16dp for lists, 20–24dp for reading surfaces. */
object MarkySpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
}

/** Corner radii (`tokens.js` RADII). */
object MarkyRadii {
    /** Android text field. */
    val xs = 4.dp

    /** Android chip, small cells. */
    val sm = 8.dp

    /** iOS buttons, grid cells, banners. */
    val md = 12.dp

    /** FAB, comment composer. */
    val lg = 16.dp

    /** iOS sheets. */
    val xl = 20.dp

    /** Android sheets & dialogs. */
    val xxl = 28.dp
}

/**
 * Radius tokens mapped onto M3 [Shapes]. `xl` (20dp) has no slot; use [MarkyRadii.xl].
 * `full` is `CircleShape` / `RoundedCornerShape(50)`.
 */
internal val MarkyShapes = Shapes(
    extraSmall = RoundedCornerShape(MarkyRadii.xs),
    small = RoundedCornerShape(MarkyRadii.sm),
    medium = RoundedCornerShape(MarkyRadii.md),
    large = RoundedCornerShape(MarkyRadii.lg),
    extraLarge = RoundedCornerShape(MarkyRadii.xxl),
)

/**
 * Elevation (`tokens.js` ELEV). The designs use warm-tinted CSS shadows; Compose shadows are
 * specified by elevation, so each level uses the CSS y-offset as its dp value
 * (e1 `0 1px 3px`, e2 `0 4px 14px`, e3 `0 12px 32px`). Tint with
 * [MarkyExtendedColors.shadow] where a `Modifier.shadow` is drawn directly.
 */
object MarkyElevation {
    /** Rows, flat surfaces. */
    val e0 = 0.dp

    /** Segmented thumb, FAB at rest. */
    val e1 = 1.dp

    /** Format toolbar, snackbar. */
    val e2 = 4.dp

    /** Menus, popovers, dialogs. */
    val e3 = 12.dp
}

/** Icon sizes from the Icons section of the design system: 14, 18, 22 and 24dp. */
object MarkyIconSize {
    val xs = 14.dp
    val sm = 18.dp
    val md = 22.dp
    val lg = 24.dp
}

/**
 * Editor and preview body sizes for Settings › Text size (`SIZES` in app.js). The line height
 * keeps the `bodyLarge` ratio (26 / 16 = 1.625).
 */
object MarkyEditorTextSize {
    val small = 14.sp
    val default = 16.sp
    val large = 18.sp
    const val LINE_HEIGHT_RATIO = 1.625f
}
