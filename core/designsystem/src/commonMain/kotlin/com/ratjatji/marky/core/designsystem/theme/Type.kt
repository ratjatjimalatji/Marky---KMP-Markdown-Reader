package com.ratjatji.marky.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.inter_bold
import com.ratjatji.marky.core.designsystem.generated.resources.inter_medium
import com.ratjatji.marky.core.designsystem.generated.resources.inter_regular
import com.ratjatji.marky.core.designsystem.generated.resources.inter_semibold
import com.ratjatji.marky.core.designsystem.generated.resources.jetbrainsmono_regular
import com.ratjatji.marky.core.designsystem.generated.resources.jetbrainsmono_semibold
import com.ratjatji.marky.core.designsystem.generated.resources.newsreader_italic
import com.ratjatji.marky.core.designsystem.generated.resources.newsreader_regular
import com.ratjatji.marky.core.designsystem.generated.resources.newsreader_semibold
import com.ratjatji.marky.core.designsystem.generated.resources.newsreader_semibold_italic
import org.jetbrains.compose.resources.Font

/**
 * Type styles from `tokens.js` that have no Material 3 [Typography] slot.
 * Read via [MarkyTheme.extendedTypography].
 */
@Immutable
data class MarkyTypography(
    /** Quotes, emphasis, comment quote. Newsreader 16/26 italic. */
    val bodyLargeItalic: TextStyle,
    /** Metadata, status line. Inter 11.5/16. */
    val caption: TextStyle,
    /** Inline and block code. JetBrains Mono 13/20. */
    val codeMedium: TextStyle,
    /** Markdown marks in menus. JetBrains Mono 11/16. */
    val syntaxSmall: TextStyle,
)

internal class MarkyFontFamilies(
    val serif: FontFamily,
    val sans: FontFamily,
    val mono: FontFamily,
)

@Composable
internal fun markyFontFamilies() = MarkyFontFamilies(
    serif = FontFamily(
        Font(Res.font.newsreader_regular, FontWeight.Normal),
        Font(Res.font.newsreader_italic, FontWeight.Normal, FontStyle.Italic),
        Font(Res.font.newsreader_semibold, FontWeight.SemiBold),
        Font(Res.font.newsreader_semibold_italic, FontWeight.SemiBold, FontStyle.Italic),
    ),
    sans = FontFamily(
        Font(Res.font.inter_regular, FontWeight.Normal),
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
        Font(Res.font.inter_bold, FontWeight.Bold),
    ),
    mono = FontFamily(
        Font(Res.font.jetbrainsmono_regular, FontWeight.Normal),
        Font(Res.font.jetbrainsmono_semibold, FontWeight.SemiBold),
    ),
)

/**
 * The token type scale mapped onto M3 [Typography]. Tracking in `tokens.js` is in px; it is
 * converted to `em` (px / font size) so it scales with the font.
 *
 * `labelSmall` is uppercase in the designs. `TextStyle` cannot transform case, so the
 * component using it (e.g. `SectionHeader`) uppercases the text itself.
 *
 * Slots the tokens don't define (displayMedium/Small, headlineLarge/Small) keep the M3 baseline
 * metrics in Inter. `headlineSmall` (Inter 24/32 regular) is what M3's `AlertDialog` uses for its
 * title, which matches the Android delete dialog in the designs.
 */
internal fun markyMaterialTypography(f: MarkyFontFamilies): Typography {
    val baseline = Typography()
    return Typography(
        displayLarge = style(f.serif, FontWeight.SemiBold, 34.0, 40, -0.3),
        displayMedium = baseline.displayMedium.copy(fontFamily = f.sans),
        displaySmall = baseline.displaySmall.copy(fontFamily = f.sans),
        headlineLarge = baseline.headlineLarge.copy(fontFamily = f.sans),
        headlineMedium = style(f.serif, FontWeight.SemiBold, 28.0, 34, -0.2),
        headlineSmall = baseline.headlineSmall.copy(fontFamily = f.sans),
        titleLarge = style(f.serif, FontWeight.SemiBold, 21.0, 28),
        titleMedium = style(f.serif, FontWeight.SemiBold, 17.5, 24),
        titleSmall = style(f.sans, FontWeight.SemiBold, 17.0, 22),
        bodyLarge = style(f.serif, FontWeight.Normal, 16.0, 26),
        bodyMedium = style(f.sans, FontWeight.Normal, 14.0, 20),
        bodySmall = style(f.sans, FontWeight.Normal, 13.0, 18),
        labelLarge = style(f.sans, FontWeight.SemiBold, 15.0, 20),
        labelMedium = style(f.sans, FontWeight.Medium, 13.0, 18),
        labelSmall = style(f.sans, FontWeight.SemiBold, 11.0, 16, 0.9),
    )
}

internal fun markyExtendedTypography(f: MarkyFontFamilies) = MarkyTypography(
    bodyLargeItalic = style(f.serif, FontWeight.Normal, 16.0, 26).copy(fontStyle = FontStyle.Italic),
    caption = style(f.sans, FontWeight.Normal, 11.5, 16),
    codeMedium = style(f.mono, FontWeight.Normal, 13.0, 20),
    syntaxSmall = style(f.mono, FontWeight.Normal, 11.0, 16),
)

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: Double,
    lineHeight: Int,
    trackingPx: Double = 0.0,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = (trackingPx / size).em,
)

internal val LocalMarkyTypography = staticCompositionLocalOf<MarkyTypography> {
    error("MarkyTypography not provided. Wrap content in MarkyTheme.")
}
