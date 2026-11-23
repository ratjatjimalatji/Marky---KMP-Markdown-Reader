package com.ratjatji.marky.core.designsystem.theme

import assertk.assertThat
import assertk.assertions.isCloseTo
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import kotlin.test.Test

class ColorMappingTest {

    private val modes = listOf(false to LightMarkyColors, true to DarkMarkyColors)

    @Test
    fun `every M3 role reads the token AGENTS md maps it to in both modes`() {
        modes.forEach { (dark, t) ->
            val s = t.toColorScheme(dark)
            listOf(
                "background" to (s.background to t.paper),
                "surface" to (s.surface to t.paper),
                "onSurface" to (s.onSurface to t.ink),
                "onSurfaceVariant" to (s.onSurfaceVariant to t.inkMuted),
                "surfaceContainer" to (s.surfaceContainer to t.surface),
                "surfaceContainerHighest" to (s.surfaceContainerHighest to t.surface2),
                "surfaceVariant" to (s.surfaceVariant to t.surface2),
                "outline" to (s.outline to t.lineStrong),
                "outlineVariant" to (s.outlineVariant to t.line),
                "primary" to (s.primary to t.accent),
                "onPrimary" to (s.onPrimary to t.onAccent),
                "primaryContainer" to (s.primaryContainer to t.accentContainer),
                "secondaryContainer" to (s.secondaryContainer to t.accentContainer),
                "onSecondaryContainer" to (s.onSecondaryContainer to t.onAccentContainer),
                "error" to (s.error to t.danger),
                "onError" to (s.onError to t.onDanger),
                "inverseSurface" to (s.inverseSurface to t.inverseSurface),
                "inverseOnSurface" to (s.inverseOnSurface to t.inverseOn),
                "inversePrimary" to (s.inversePrimary to t.inverseAccent),
                "scrim" to (s.scrim to t.scrim),
            ).forEach { (role, pair) ->
                assertThat(pair.first, name = "$role (dark=$dark)").isEqualTo(pair.second)
            }
        }
    }

    @Test
    fun `surface tint equals the surface so M3 tonal elevation adds no tint`() {
        modes.forEach { (dark, t) ->
            val s = t.toColorScheme(dark)
            assertThat(s.surfaceTint, name = "dark=$dark").isEqualTo(s.surface)
        }
    }

    @Test
    fun `extended colours are not swapped between similar tokens`() {
        modes.forEach { (dark, t) ->
            val e = t.toExtendedColors()
            listOf(
                "commentBg" to (e.commentBg to t.commentBg),
                "commentFg" to (e.commentFg to t.commentFg),
                "commentMark" to (e.commentMark to t.commentMark),
                "ink2" to (e.ink2 to t.ink2),
                "surface3" to (e.surface3 to t.surface3),
                "accentSoft" to (e.accentSoft to t.accentSoft),
                "syntax" to (e.syntax to t.syntax),
                "selection" to (e.selection to t.selection),
                "success" to (e.success to t.success),
                "warning" to (e.warning to t.warning),
                "disabledFg" to (e.disabledFg to t.disabledFg),
                "disabledBg" to (e.disabledBg to t.disabledBg),
                "shadow" to (e.shadow to t.shadow),
            ).forEach { (field, pair) ->
                assertThat(pair.first, name = "$field (dark=$dark)").isEqualTo(pair.second)
            }
        }
    }

    @Test
    fun `rgba tokens keep the alpha from tokens js`() {
        val tolerance = 1f / 255f
        listOf(
            "light disabledFg" to (LightMarkyColors.disabledFg.alpha to 0.38f),
            "dark disabledFg" to (DarkMarkyColors.disabledFg.alpha to 0.38f),
            "light disabledBg" to (LightMarkyColors.disabledBg.alpha to 0.10f),
            "dark disabledBg" to (DarkMarkyColors.disabledBg.alpha to 0.12f),
            "light scrim" to (LightMarkyColors.scrim.alpha to 0.36f),
            "dark scrim" to (DarkMarkyColors.scrim.alpha to 0.56f),
            "light shadow" to (LightMarkyColors.shadow.alpha to 0.14f),
            "dark shadow" to (DarkMarkyColors.shadow.alpha to 0.45f),
        ).forEach { (token, pair) ->
            assertThat(pair.first, name = token).isCloseTo(pair.second, tolerance)
        }
    }

    @Test
    fun `light and dark palettes differ for the core roles`() {
        assertThat(DarkMarkyColors.paper).isNotEqualTo(LightMarkyColors.paper)
        assertThat(DarkMarkyColors.ink).isNotEqualTo(LightMarkyColors.ink)
        assertThat(DarkMarkyColors.accent).isNotEqualTo(LightMarkyColors.accent)
    }
}
