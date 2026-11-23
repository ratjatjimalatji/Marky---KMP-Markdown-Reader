package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme

/**
 * On/off setting (`.mk-switch`). Wraps M3 `Switch`.
 *
 * Android matches M3 exactly (outlined `surface-2` track, `ink-muted` thumb → `accent` track,
 * `on-accent` thumb). iOS uses a `surface-3` / `accent` track with a white thumb that stays the
 * same size in both states (empty `thumbContent`). Disabled is the enabled look at 38% opacity.
 *
 * The iOS thumb colour is hardcoded `#fff` in the designs (`.mk-switch::after`); there is no token
 * for it, so it is the only literal colour in the design system.
 */
@Composable
fun MarkySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val colors = if (ios) {
        SwitchDefaults.colors(
            checkedThumbColor = IosThumb,
            checkedTrackColor = scheme.primary,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = IosThumb,
            uncheckedTrackColor = extended.surface3,
            uncheckedBorderColor = Color.Transparent,
            disabledCheckedThumbColor = IosThumb,
            disabledCheckedTrackColor = scheme.primary,
            disabledCheckedBorderColor = Color.Transparent,
            disabledUncheckedThumbColor = IosThumb,
            disabledUncheckedTrackColor = extended.surface3,
            disabledUncheckedBorderColor = Color.Transparent,
        )
    } else {
        SwitchDefaults.colors(
            checkedThumbColor = scheme.onPrimary,
            checkedTrackColor = scheme.primary,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = scheme.onSurfaceVariant,
            uncheckedTrackColor = scheme.surfaceVariant,
            uncheckedBorderColor = scheme.onSurfaceVariant,
            disabledCheckedThumbColor = scheme.onPrimary,
            disabledCheckedTrackColor = scheme.primary,
            disabledCheckedBorderColor = Color.Transparent,
            disabledUncheckedThumbColor = scheme.onSurfaceVariant,
            disabledUncheckedTrackColor = scheme.surfaceVariant,
            disabledUncheckedBorderColor = scheme.onSurfaceVariant,
        )
    }
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.alpha(if (enabled) 1f else DisabledAlpha),
        thumbContent = if (ios) ({ Box(Modifier) }) else null,
        enabled = enabled,
        colors = colors,
    )
}

/**
 * A list option with an icon, a title and a description (`.mk-opt`). Wraps an M3 `ListItem`
 * (selectable) with an M3 `RadioButton` trailing. Disabled fades the text to 50%.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RadioOption(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    Column(modifier) {
        ListItem(
            selected = selected,
            onClick = onClick,
            modifier = Modifier.semantics { role = Role.RadioButton },
            enabled = enabled,
            leadingContent = {
                Surface(shape = RoundedCornerShape(10.dp), color = scheme.surfaceVariant, contentColor = extended.ink2) {
                    Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(MarkyIconSize.sm))
                    }
                }
            },
            supportingContent = {
                Text(
                    text = description,
                    modifier = Modifier.alpha(if (enabled) 1f else 0.5f),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = scheme.onSurfaceVariant,
                )
            },
            trailingContent = {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    enabled = enabled,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = scheme.primary,
                        unselectedColor = scheme.onSurfaceVariant,
                        disabledSelectedColor = extended.disabledFg,
                        disabledUnselectedColor = extended.disabledFg,
                    ),
                )
            },
            shapes = ListItemDefaults.shapes(
                shape = RectangleShape,
                selectedShape = RectangleShape,
                pressedShape = RectangleShape,
            ),
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent,
                selectedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                contentColor = scheme.onSurface,
                selectedContentColor = scheme.onSurface,
                disabledContentColor = scheme.onSurface,
            ),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        ) {
            Text(
                text = title,
                modifier = Modifier.alpha(if (enabled) 1f else 0.5f),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold),
            )
        }
        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
    }
}

/**
 * A checklist item's box in Preview (`.mk-check`). Wraps M3 `Checkbox`: `accent` when checked,
 * `ink-muted` outline when not, `disabled-fg` when disabled. M3 fixes the box at 18dp with a 2dp
 * radius; the designs show 20dp with 6dp corners, which `Checkbox` can't express.
 */
@Composable
fun TaskCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val disabled = MarkyTheme.extendedColors.disabledFg
    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = CheckboxDefaults.colors(
            checkedColor = scheme.primary,
            uncheckedColor = scheme.onSurfaceVariant,
            checkmarkColor = scheme.onPrimary,
            disabledCheckedColor = disabled,
            disabledUncheckedColor = disabled,
        ),
    )
}

private val IosThumb = Color.White
private const val DisabledAlpha = 0.38f

// ---------------------------------------------------------------- previews

@Composable
private fun SwitchStates() {
    Row(horizontalArrangement = Arrangement.spacedBy(MarkySpacing.md)) {
        MarkySwitch(checked = true, onCheckedChange = {})
        MarkySwitch(checked = false, onCheckedChange = {})
        MarkySwitch(checked = true, onCheckedChange = {}, enabled = false)
        MarkySwitch(checked = false, onCheckedChange = {}, enabled = false)
    }
}

@Preview(name = "Switch: on / off / disabled")
@Composable
private fun SwitchPreview() = MarkyPreview { SwitchStates() }

@Preview(name = "Switch: dark")
@Composable
private fun SwitchDarkPreview() = MarkyPreview(darkTheme = true) { SwitchStates() }

@Composable
private fun RadioStates() {
    RadioOption("Markdown", "Plain .md file", MarkyIcons.File, selected = true, onClick = {})
    RadioOption("Plain text", "Unselected option", MarkyIcons.File, selected = false, onClick = {})
    RadioOption("Markdown", "Plain .md file", MarkyIcons.File, selected = true, onClick = {}, enabled = false)
}

@Preview(name = "RadioOption: selected / unselected / disabled")
@Composable
private fun RadioOptionPreview() = MarkyPreview { RadioStates() }

@Preview(name = "RadioOption: dark")
@Composable
private fun RadioOptionDarkPreview() = MarkyPreview(darkTheme = true) { RadioStates() }

@Composable
private fun CheckStates() {
    Row {
        TaskCheckbox(checked = false, onCheckedChange = {})
        TaskCheckbox(checked = true, onCheckedChange = {})
        TaskCheckbox(checked = false, onCheckedChange = {}, enabled = false)
        TaskCheckbox(checked = true, onCheckedChange = {}, enabled = false)
    }
}

@Preview(name = "TaskCheckbox: states")
@Composable
private fun TaskCheckboxPreview() = MarkyPreview { CheckStates() }

@Preview(name = "TaskCheckbox: dark")
@Composable
private fun TaskCheckboxDarkPreview() = MarkyPreview(darkTheme = true) { CheckStates() }
