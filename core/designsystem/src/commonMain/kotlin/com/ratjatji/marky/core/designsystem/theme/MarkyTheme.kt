package com.ratjatji.marky.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember

/**
 * The Marky theme ("Quiet Paper"). Wraps [MaterialTheme] and feeds it from the design tokens, so
 * stock M3 components pick up the right colours, type and shapes. Dark mode follows the system.
 *
 * @param platform the platform look; defaults to the running platform. Previews override it to
 *   show the iOS and Android variants side by side.
 */
@Composable
fun MarkyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    platform: MarkyPlatform = MarkyPlatform.Current,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkMarkyColors else LightMarkyColors
    val colorScheme = remember(darkTheme) { palette.toColorScheme(darkTheme) }
    val extendedColors = remember(darkTheme) { palette.toExtendedColors() }
    val families = markyFontFamilies()
    val typography = remember(families) { markyMaterialTypography(families) }
    val extendedTypography = remember(families) { markyExtendedTypography(families) }
    val selectionColors = remember(darkTheme) {
        TextSelectionColors(handleColor = palette.accent, backgroundColor = palette.selection)
    }

    CompositionLocalProvider(
        LocalMarkyExtendedColors provides extendedColors,
        LocalMarkyTypography provides extendedTypography,
        LocalMarkyPlatform provides platform,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = MarkyShapes,
        ) {
            CompositionLocalProvider(
                LocalTextSelectionColors provides selectionColors,
                content = content,
            )
        }
    }
}

/**
 * Access to the Marky tokens that `MaterialTheme` doesn't carry. M3 roles stay on
 * `MaterialTheme.colorScheme` / `.typography` / `.shapes`.
 */
object MarkyTheme {
    val extendedColors: MarkyExtendedColors
        @Composable @ReadOnlyComposable
        get() = LocalMarkyExtendedColors.current

    val extendedTypography: MarkyTypography
        @Composable @ReadOnlyComposable
        get() = LocalMarkyTypography.current

    val platform: MarkyPlatform
        @Composable @ReadOnlyComposable
        get() = LocalMarkyPlatform.current

    val spacing: MarkySpacing get() = MarkySpacing
    val radii: MarkyRadii get() = MarkyRadii
    val elevation: MarkyElevation get() = MarkyElevation
    val iconSize: MarkyIconSize get() = MarkyIconSize
}
