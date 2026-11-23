package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_mode_edit
import com.ratjatji.marky.core.designsystem.generated.resources.ds_mode_preview
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyElevation
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Editor view mode. The designs' Split mode is out of scope (AGENTS.md §2). */
enum class EditorMode(internal val label: StringResource) {
    Edit(Res.string.ds_mode_edit),
    Preview(Res.string.ds_mode_preview),
}

/**
 * Edit ⇄ Preview switch (`.mk-seg`). Wraps M3 `SingleChoiceSegmentedButtonRow` + `SegmentedButton`.
 *
 * - **iOS:** `UISegmentedControl` look: `surface-2` track (9dp radius, 2dp inset), the selected
 *   segment is a `surface` thumb with `e1` shadow and semibold `ink` text.
 * - **Android:** M3 outlined segmented button, pill, `accent-container` selection with a checkmark.
 *
 * Preview is disabled while the note is empty ([previewEnabled] = false).
 */
@Composable
fun ModeSegmentedControl(
    mode: EditorMode,
    onModeChange: (EditorMode) -> Unit,
    previewEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    val modes = EditorMode.entries

    val row: @Composable (Modifier) -> Unit = { rowModifier ->
        SingleChoiceSegmentedButtonRow(modifier = rowModifier.fillMaxWidth()) {
            modes.forEachIndexed { index, item ->
                val selected = item == mode
                val enabled = item == EditorMode.Edit || previewEnabled
                SegmentedButton(
                    selected = selected,
                    onClick = { onModeChange(item) },
                    shape = if (ios) {
                        RoundedCornerShape(7.dp)
                    } else {
                        SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
                    },
                    modifier = Modifier
                        .height(if (ios) 30.dp else 38.dp)
                        .then(
                            if (ios && selected) {
                                Modifier.shadow(MarkyElevation.e1, RoundedCornerShape(7.dp), ambientColor = extended.shadow, spotColor = extended.shadow)
                            } else {
                                Modifier
                            },
                        ),
                    enabled = enabled,
                    colors = if (ios) {
                        SegmentedButtonDefaults.colors(
                            activeContainerColor = scheme.surfaceContainer,
                            activeContentColor = scheme.onSurface,
                            activeBorderColor = Color.Transparent,
                            inactiveContainerColor = Color.Transparent,
                            inactiveContentColor = scheme.onSurfaceVariant,
                            inactiveBorderColor = Color.Transparent,
                            disabledInactiveContainerColor = Color.Transparent,
                            disabledInactiveContentColor = extended.disabledFg,
                            disabledInactiveBorderColor = Color.Transparent,
                        )
                    } else {
                        SegmentedButtonDefaults.colors(
                            activeContainerColor = scheme.secondaryContainer,
                            activeContentColor = scheme.onSecondaryContainer,
                            activeBorderColor = scheme.outline,
                            inactiveContainerColor = Color.Transparent,
                            inactiveContentColor = scheme.onSurfaceVariant,
                            inactiveBorderColor = scheme.outline,
                            disabledInactiveContainerColor = Color.Transparent,
                            disabledInactiveContentColor = extended.disabledFg,
                            disabledInactiveBorderColor = scheme.outline,
                        )
                    },
                    border = if (ios) BorderStroke(0.dp, Color.Transparent) else SegmentedButtonDefaults.borderStroke(scheme.outline),
                    icon = {
                        if (!ios && selected) {
                            Icon(MarkyIcons.Checkmark, contentDescription = null, modifier = Modifier.size(MarkyIconSize.xs))
                        }
                    },
                ) {
                    Text(
                        text = stringResource(item.label),
                        style = MaterialTheme.typography.labelMedium.let {
                            if (ios && selected) it.copy(fontWeight = FontWeight.SemiBold) else it
                        },
                    )
                }
            }
        }
    }

    if (ios) {
        Surface(modifier = modifier, shape = RoundedCornerShape(9.dp), color = scheme.surfaceVariant) {
            row(Modifier.padding(2.dp))
        }
    } else {
        row(modifier)
    }
}

@Preview(name = "Edit selected")
@Composable
private fun SegEditPreview() = MarkyPreview {
    ModeSegmentedControl(mode = EditorMode.Edit, onModeChange = {}, previewEnabled = true)
}

@Preview(name = "Preview selected")
@Composable
private fun SegPreviewPreview() = MarkyPreview {
    ModeSegmentedControl(mode = EditorMode.Preview, onModeChange = {}, previewEnabled = true)
}

@Preview(name = "Preview disabled (empty note)")
@Composable
private fun SegDisabledPreview() = MarkyPreview {
    ModeSegmentedControl(mode = EditorMode.Edit, onModeChange = {}, previewEnabled = false)
}

@Preview(name = "Dark")
@Composable
private fun SegDarkPreview() = MarkyPreview(darkTheme = true) {
    ModeSegmentedControl(mode = EditorMode.Edit, onModeChange = {}, previewEnabled = true)
    ModeSegmentedControl(mode = EditorMode.Preview, onModeChange = {}, previewEnabled = true)
}
