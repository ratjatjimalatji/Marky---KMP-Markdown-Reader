package com.ratjatji.marky.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Every colour token from `designs/marky/tokens.js` (light and dark). The mock-keyboard tokens
 * (`keyboard`, `key`, `key-fn`) are prototype-only and intentionally omitted.
 *
 * Internal: feature code reads colours through `MaterialTheme.colorScheme` (tokens with an M3
 * role) or [MarkyTheme.extendedColors] (tokens without one).
 */
@Immutable
internal data class MarkyColors(
    val paper: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    val line: Color,
    val lineStrong: Color,
    val ink: Color,
    val ink2: Color,
    val inkMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val accentSoft: Color,
    val syntax: Color,
    val commentBg: Color,
    val commentFg: Color,
    val commentMark: Color,
    val selection: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val onDanger: Color,
    val inverseSurface: Color,
    val inverseOn: Color,
    val inverseAccent: Color,
    val disabledFg: Color,
    val disabledBg: Color,
    val scrim: Color,
    val shadow: Color,
)

internal val LightMarkyColors = MarkyColors(
    paper = Color(0xFFF7F3EC),
    surface = Color(0xFFFFFDF8),
    surface2 = Color(0xFFEDE6DA),
    surface3 = Color(0xFFE2D8C8),
    line = Color(0xFFE6DED1),
    lineStrong = Color(0xFFCFC4B4),
    ink = Color(0xFF2B2620),
    ink2 = Color(0xFF5D544A),
    inkMuted = Color(0xFF8C8274),
    accent = Color(0xFFB4532A),
    onAccent = Color(0xFFFFFFFF),
    accentContainer = Color(0xFFF2D9CB),
    onAccentContainer = Color(0xFF5A220C),
    accentSoft = Color(0xFFF7EBE3),
    syntax = Color(0xFFC9A48C),
    commentBg = Color(0xFFFBE7B5),
    commentFg = Color(0xFF6F5A1F),
    commentMark = Color(0xFFB79A4C),
    selection = Color(0xFFF3CDB8),
    success = Color(0xFF4F7A4B),
    warning = Color(0xFF9A6B00),
    danger = Color(0xFFB3261E),
    onDanger = Color(0xFFFFFFFF),
    inverseSurface = Color(0xFF2B2620),
    inverseOn = Color(0xFFF7F3EC),
    inverseAccent = Color(0xFFF2B48F),
    disabledFg = Color(0x612B2620),
    disabledBg = Color(0x1A2B2620),
    scrim = Color(0x5C281E14),
    shadow = Color(0x24463214),
)

internal val DarkMarkyColors = MarkyColors(
    paper = Color(0xFF191613),
    surface = Color(0xFF23201C),
    surface2 = Color(0xFF2E2A25),
    surface3 = Color(0xFF3A352E),
    line = Color(0xFF332E28),
    lineStrong = Color(0xFF4D463C),
    ink = Color(0xFFEDE6DA),
    ink2 = Color(0xFFCFC5B6),
    inkMuted = Color(0xFF9C9182),
    accent = Color(0xFFE8946A),
    onAccent = Color(0xFF3A1708),
    accentContainer = Color(0xFF5C3020),
    onAccentContainer = Color(0xFFFFDBC9),
    accentSoft = Color(0xFF2F241D),
    syntax = Color(0xFF8E715E),
    commentBg = Color(0xFF4A3D17),
    commentFg = Color(0xFFF3DB92),
    commentMark = Color(0xFFC9A646),
    selection = Color(0xFF6A3F2A),
    success = Color(0xFF93C48D),
    warning = Color(0xFFE8C06A),
    danger = Color(0xFFF2B8B5),
    onDanger = Color(0xFF601410),
    inverseSurface = Color(0xFFEDE6DA),
    inverseOn = Color(0xFF2B2620),
    inverseAccent = Color(0xFFB4532A),
    disabledFg = Color(0x61EDE6DA),
    disabledBg = Color(0x1FEDE6DA),
    scrim = Color(0x8F000000),
    shadow = Color(0x73000000),
)

/** Tokens that have no Material 3 `ColorScheme` role. Read via [MarkyTheme.extendedColors]. */
@Immutable
data class MarkyExtendedColors(
    val ink2: Color,
    val surface3: Color,
    val accentSoft: Color,
    val syntax: Color,
    val commentBg: Color,
    val commentFg: Color,
    val commentMark: Color,
    val selection: Color,
    val success: Color,
    val warning: Color,
    val disabledFg: Color,
    val disabledBg: Color,
    val shadow: Color,
)

internal fun MarkyColors.toExtendedColors() = MarkyExtendedColors(
    ink2 = ink2,
    surface3 = surface3,
    accentSoft = accentSoft,
    syntax = syntax,
    commentBg = commentBg,
    commentFg = commentFg,
    commentMark = commentMark,
    selection = selection,
    success = success,
    warning = warning,
    disabledFg = disabledFg,
    disabledBg = disabledBg,
    shadow = shadow,
)

/**
 * Token → M3 role mapping (AGENTS.md §2). Roles the designs don't use (secondary, tertiary,
 * error container) reuse the accent / danger tokens so no stock M3 purple can leak in.
 * `surfaceTint` equals `surface`, which turns off M3's tonal-elevation tint: the designs
 * express elevation with shadows only.
 */
internal fun MarkyColors.toColorScheme(darkTheme: Boolean): ColorScheme {
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentContainer,
        onPrimaryContainer = onAccentContainer,
        inversePrimary = inverseAccent,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = accentContainer,
        onSecondaryContainer = onAccentContainer,
        tertiary = accent,
        onTertiary = onAccent,
        tertiaryContainer = accentContainer,
        onTertiaryContainer = onAccentContainer,
        background = paper,
        onBackground = ink,
        surface = paper,
        onSurface = ink,
        surfaceVariant = surface2,
        onSurfaceVariant = inkMuted,
        surfaceTint = paper,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOn,
        error = danger,
        onError = onDanger,
        errorContainer = danger,
        onErrorContainer = onDanger,
        outline = lineStrong,
        outlineVariant = line,
        scrim = scrim,
        surfaceBright = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surface2,
        surfaceContainerLow = surface,
        surfaceContainerLowest = surface,
        surfaceDim = paper,
    )
}

internal val LocalMarkyExtendedColors = staticCompositionLocalOf { LightMarkyColors.toExtendedColors() }
