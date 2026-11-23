package com.ratjatji.marky

import androidx.compose.runtime.Composable
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme

/**
 * Root composable shared by Android and iOS. Applies [MarkyTheme] (light/dark follows the
 * system). Screens arrive with the navigation unit; until then nothing is rendered that does not
 * come from `designs/marky/`.
 */
@Composable
fun App() {
    MarkyTheme {
    }
}
