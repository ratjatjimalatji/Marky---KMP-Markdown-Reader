package com.ratjatji.marky.feature.settings.presentation

import com.ratjatji.marky.feature.settings.domain.model.EditorTextSize
import com.ratjatji.marky.feature.settings.domain.model.ThemePreference

sealed interface SettingsAction {
    data class OnThemeSelect(val theme: ThemePreference) : SettingsAction
    data class OnTextSizeSelect(val size: EditorTextSize) : SettingsAction
}
