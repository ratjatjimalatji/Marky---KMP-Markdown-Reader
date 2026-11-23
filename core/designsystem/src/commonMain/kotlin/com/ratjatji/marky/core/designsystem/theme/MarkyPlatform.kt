package com.ratjatji.marky.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The platform look a component renders with. The designs define iOS and Android variants of
 * several components; both use the same Material 3 base and differ only in parameters
 * (shape, colours, text style, icon).
 */
enum class MarkyPlatform {
    Ios,
    Android,
    ;

    companion object {
        /** The platform the app is actually running on. */
        val Current: MarkyPlatform get() = currentMarkyPlatform()
    }
}

internal expect fun currentMarkyPlatform(): MarkyPlatform

/** Overridable (e.g. in previews) via [MarkyTheme]'s `platform` parameter. */
val LocalMarkyPlatform = staticCompositionLocalOf { MarkyPlatform.Current }
