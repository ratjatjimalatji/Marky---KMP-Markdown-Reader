package com.ratjatji.marky.feature.settings.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.ratjatji.marky.core.designsystem.components.DetailTopBar
import com.ratjatji.marky.core.designsystem.components.MarkySegmentedControl
import com.ratjatji.marky.core.designsystem.components.RadioOption
import com.ratjatji.marky.core.designsystem.components.SectionHeader
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.theme.MarkyEditorTextSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import com.ratjatji.marky.feature.settings.domain.model.EditorTextSize
import com.ratjatji.marky.feature.settings.domain.model.ThemePreference
import com.ratjatji.marky.feature.settings.presentation.generated.resources.Res
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_section_appearance
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_section_editor
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_text_size
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_text_size_default
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_text_size_description
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_text_size_large
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_text_size_preview
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_text_size_sample
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_text_size_sample_emphasis
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_text_size_small
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_theme_dark
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_theme_dark_description
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_theme_light
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_theme_light_description
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_theme_system
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_theme_system_description
import com.ratjatji.marky.feature.settings.presentation.generated.resources.settings_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Settings (an agreed extension): Appearance (System / Light / Dark) and Editor › Text size.
 *
 * `SettingsRoot` + `SettingsViewModel` arrive with persistence (DataStore) and navigation; this
 * stateless screen is what they will render.
 */
@Composable
fun SettingsScreen(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = { DetailTopBar(title = stringResource(Res.string.settings_title), onBack = onBackClick) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            SectionHeader(stringResource(Res.string.settings_section_appearance))
            SettingsGroup {
                ThemeOptions.forEach { option ->
                    RadioOption(
                        title = stringResource(option.title),
                        description = stringResource(option.description),
                        icon = option.icon(),
                        selected = state.theme == option.theme,
                        onClick = { onAction(SettingsAction.OnThemeSelect(option.theme)) },
                    )
                }
            }
            SectionHeader(stringResource(Res.string.settings_section_editor))
            SettingsGroup {
                Column(Modifier.padding(start = 6.dp, end = 6.dp, top = MarkySpacing.md, bottom = MarkySpacing.xxs)) {
                    Text(
                        text = stringResource(Res.string.settings_text_size),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = stringResource(Res.string.settings_text_size_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val sizes = EditorTextSize.entries
                MarkySegmentedControl(
                    options = sizes.map { stringResource(it.label) },
                    selectedIndex = sizes.indexOf(state.textSize),
                    onSelect = { onAction(SettingsAction.OnTextSizeSelect(sizes[it])) },
                    modifier = Modifier.padding(vertical = MarkySpacing.sm),
                )
                TextSizePreview(state.textSize.fontSize, Modifier.padding(bottom = 14.dp))
            }
        }
    }
}

/** `.mk-group`: an inset rounded `surface` card on iOS, plain on Android. */
@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    Surface(
        modifier = Modifier.fillMaxWidth().padding(start = MarkySpacing.lg, end = MarkySpacing.lg, bottom = MarkySpacing.sm),
        shape = MaterialTheme.shapes.medium,
        color = if (ios) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
    ) {
        Column(Modifier.padding(PaddingValues(horizontal = if (ios) MarkySpacing.md else 0.dp)), content = content)
    }
}

/** `.mk-sizeprev`: sample body text at the chosen size. Decorative; the segmented control carries the state. */
@Composable
private fun TextSizePreview(fontSize: TextUnit, modifier: Modifier = Modifier) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (ios) scheme.background else scheme.surfaceVariant,
        border = if (ios) BorderStroke(1.dp, scheme.outlineVariant) else null,
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = stringResource(Res.string.settings_text_size_preview).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            val emphasis = stringResource(Res.string.settings_text_size_sample_emphasis)
            Text(
                text = withBold(stringResource(Res.string.settings_text_size_sample, emphasis), emphasis),
                modifier = Modifier.padding(top = MarkySpacing.xs),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = fontSize,
                    lineHeight = fontSize * MarkyEditorTextSize.LINE_HEIGHT_RATIO,
                ),
            )
        }
    }
}

/** Bolds the first occurrence of [bold] in [text]; the argument is placed by the localised template. */
private fun withBold(text: String, bold: String): AnnotatedString {
    val start = text.indexOf(bold)
    if (start < 0 || bold.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text.substring(0, start))
        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(bold) }
        append(text.substring(start + bold.length))
    }
}

private class ThemeOption(
    val theme: ThemePreference,
    val title: StringResource,
    val description: StringResource,
    val icon: () -> ImageVector,
)

private val ThemeOptions = listOf(
    ThemeOption(ThemePreference.System, Res.string.settings_theme_system, Res.string.settings_theme_system_description) { MarkyIcons.Contrast },
    ThemeOption(ThemePreference.Light, Res.string.settings_theme_light, Res.string.settings_theme_light_description) { MarkyIcons.Sun },
    ThemeOption(ThemePreference.Dark, Res.string.settings_theme_dark, Res.string.settings_theme_dark_description) { MarkyIcons.Moon },
)

private val EditorTextSize.label: StringResource
    get() = when (this) {
        EditorTextSize.Small -> Res.string.settings_text_size_small
        EditorTextSize.Default -> Res.string.settings_text_size_default
        EditorTextSize.Large -> Res.string.settings_text_size_large
    }

/** Editor / preview body size for this setting (design token, `SIZES` in app.js). */
val EditorTextSize.fontSize: TextUnit
    get() = when (this) {
        EditorTextSize.Small -> MarkyEditorTextSize.small
        EditorTextSize.Default -> MarkyEditorTextSize.default
        EditorTextSize.Large -> MarkyEditorTextSize.large
    }

// ---------------------------------------------------------------- previews

@Composable
private fun SettingsPreview(state: SettingsState, dark: Boolean, platform: MarkyPlatform) {
    MarkyTheme(darkTheme = dark, platform = platform) {
        SettingsScreen(state = state, onAction = {}, onBackClick = {})
    }
}

@Preview(name = "iOS: defaults", widthDp = 360, heightDp = 640)
@Composable
private fun SettingsIosPreview() = SettingsPreview(SettingsState(), dark = false, platform = MarkyPlatform.Ios)

@Preview(name = "Android: defaults", widthDp = 360, heightDp = 640)
@Composable
private fun SettingsAndroidPreview() = SettingsPreview(SettingsState(), dark = false, platform = MarkyPlatform.Android)

@Preview(name = "iOS: Dark, large text", widthDp = 360, heightDp = 640)
@Composable
private fun SettingsIosDarkLargePreview() =
    SettingsPreview(SettingsState(ThemePreference.Dark, EditorTextSize.Large), dark = true, platform = MarkyPlatform.Ios)

@Preview(name = "Android: Dark, large text", widthDp = 360, heightDp = 640)
@Composable
private fun SettingsAndroidDarkLargePreview() =
    SettingsPreview(SettingsState(ThemePreference.Dark, EditorTextSize.Large), dark = true, platform = MarkyPlatform.Android)

@Preview(name = "Android: small text", widthDp = 360, heightDp = 640)
@Composable
private fun SettingsSmallPreview() =
    SettingsPreview(SettingsState(ThemePreference.Light, EditorTextSize.Small), dark = false, platform = MarkyPlatform.Android)
