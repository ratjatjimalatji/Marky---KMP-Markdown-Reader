package com.ratjatji.marky.feature.settings.presentation

import com.ratjatji.marky.feature.settings.domain.model.EditorTextSize
import com.ratjatji.marky.feature.settings.domain.model.ThemePreference

data class SettingsState(
    val theme: ThemePreference = ThemePreference.System,
    val textSize: EditorTextSize = EditorTextSize.Default,
)
