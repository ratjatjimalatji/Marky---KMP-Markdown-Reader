package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_paragraph_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_1
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_1_mark
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_2
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_2_mark
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_3
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_3_mark
import com.ratjatji.marky.core.designsystem.generated.resources.ds_paragraph
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyElevation
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * One entry of a [MarkyMenu].
 *
 * @param destructive draws the item in `danger` (e.g. Delete note).
 * @param startsGroup draws a separator above this item: a `line` hairline on Android, a thick
 *   `surface-2` band on iOS.
 */
@Immutable
data class MenuItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val startsGroup: Boolean = false,
)

/**
 * Overflow menu (`.mk-menu`). Wraps M3 `DropdownMenu` + `DropdownMenuItem`.
 * iOS: 14dp radius, `line` border, icons on the right, rounded items. Android: M3 dropdown look,
 * leading icons. Anchor it by placing it in a `Box` with the button that opens it.
 */
@Composable
fun MarkyMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    items: List<MenuItem>,
    modifier: Modifier = Modifier,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    MarkyDropdown(expanded = expanded, onDismiss = onDismiss, modifier = modifier.width(228.dp)) {
        items.forEach { item ->
            if (item.startsGroup) GroupSeparator(ios)
            val color = if (item.destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            val icon: @Composable () -> Unit = {
                Icon(item.icon, contentDescription = null, modifier = Modifier.size(MarkyIconSize.sm))
            }
            DropdownMenuItem(
                text = { Text(item.label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp)) },
                onClick = {
                    item.onClick()
                    onDismiss()
                },
                modifier = Modifier.markyItemShape(ios),
                leadingIcon = if (ios) null else icon,
                trailingIcon = if (ios) icon else null,
                enabled = item.enabled,
                colors = MenuDefaults.itemColors(
                    textColor = color,
                    leadingIconColor = color,
                    trailingIconColor = color,
                    disabledTextColor = MarkyTheme.extendedColors.disabledFg,
                    disabledLeadingIconColor = MarkyTheme.extendedColors.disabledFg,
                    disabledTrailingIconColor = MarkyTheme.extendedColors.disabledFg,
                ),
                contentPadding = itemPadding(ios),
            )
        }
    }
}

/**
 * Heading level popover anchored to the toolbar's H button (`.mk-pop`). Wraps M3 `DropdownMenu`.
 * Each option shows its markdown mark and is drawn at its real size; the current level is
 * highlighted with `accent-soft` and a check.
 *
 * @param current 1–3 for a heading, 0 for a paragraph.
 * @param onSelect called with the chosen level (0 = paragraph).
 */
@Composable
fun HeadingPicker(
    expanded: Boolean,
    current: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val serif = MaterialTheme.typography.bodyLarge
    MarkyDropdown(expanded = expanded, onDismiss = onDismiss, modifier = modifier.width(216.dp)) {
        HeadingOptions.forEach { option ->
            val selected = option.level == current
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(option.label),
                        style = serif.copy(
                            fontSize = option.size,
                            lineHeight = option.size * 1.3f,
                            fontWeight = if (option.level > 0) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                },
                onClick = {
                    onSelect(option.level)
                    onDismiss()
                },
                modifier = Modifier
                    .markyItemShape(ios)
                    .background(if (selected) MarkyTheme.extendedColors.accentSoft else Color.Transparent)
                    .semantics {
                        role = Role.RadioButton
                        this.selected = selected
                    },
                leadingIcon = {
                    Text(
                        text = stringResource(option.mark),
                        modifier = Modifier.width(26.dp),
                        style = MarkyTheme.extendedTypography.syntaxSmall,
                        color = MarkyTheme.extendedColors.syntax,
                    )
                },
                trailingIcon = if (selected) {
                    {
                        Icon(
                            MarkyIcons.Checkmark,
                            contentDescription = null,
                            modifier = Modifier.size(MarkyIconSize.sm),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    null
                },
                colors = MenuDefaults.itemColors(textColor = MaterialTheme.colorScheme.onSurface),
                contentPadding = itemPadding(ios),
            )
        }
    }
}

private class HeadingOption(val level: Int, val label: StringResource, val mark: StringResource, val size: TextUnit)

/** Sizes from `headingPop()` in app.js. */
private val HeadingOptions = listOf(
    HeadingOption(1, Res.string.ds_heading_1, Res.string.ds_heading_1_mark, 20.sp),
    HeadingOption(2, Res.string.ds_heading_2, Res.string.ds_heading_2_mark, 17.5.sp),
    HeadingOption(3, Res.string.ds_heading_3, Res.string.ds_heading_3_mark, 15.5.sp),
    HeadingOption(0, Res.string.ds_paragraph, Res.string.ds_format_paragraph_glyph, 14.5.sp),
)

/** Shared `DropdownMenu` styling for menus and popovers (`.mk-menu`, `.mk-pop`). */
@Composable
private fun MarkyDropdown(
    expanded: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = RoundedCornerShape(if (ios) 14.dp else 6.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = MarkyElevation.e0,
        shadowElevation = MarkyElevation.e3,
        border = if (ios) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        content = content,
    )
}

@Composable
private fun GroupSeparator(ios: Boolean) {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 5.dp),
        // iOS: a thick `surface-2` band across the menu; Android: a `line` hairline.
        thickness = if (ios) 6.dp else 1.dp,
        color = if (ios) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.outlineVariant,
    )
}

/** iOS items are inset 6dp and rounded (9dp); Android items are square and full width. */
private fun Modifier.markyItemShape(ios: Boolean): Modifier =
    if (ios) padding(horizontal = 6.dp).clip(RoundedCornerShape(9.dp)) else this

private fun itemPadding(ios: Boolean): PaddingValues =
    if (ios) PaddingValues(horizontal = 10.dp) else PaddingValues(horizontal = MarkySpacing.lg)

// ---------------------------------------------------------------- previews

@Preview(name = "MarkyMenu: note actions", heightDp = 420)
@Composable
private fun MarkyMenuPreview() = MarkyPreview {
    Box(Modifier.height(200.dp)) {
        MarkyMenu(
            expanded = true,
            onDismiss = {},
            items = listOf(
                MenuItem("Pin to top", MarkyIcons.Pin, {}),
                MenuItem("Export…", MarkyIcons.Share, {}),
                MenuItem("Delete note", MarkyIcons.Trash, {}, destructive = true, startsGroup = true),
            ),
        )
    }
}

@Preview(name = "HeadingPicker: H2", heightDp = 420)
@Composable
private fun HeadingPickerPreview() = MarkyPreview {
    Box(Modifier.height(200.dp)) {
        HeadingPicker(expanded = true, current = 2, onSelect = {}, onDismiss = {})
    }
}

@Preview(name = "HeadingPicker: dark, paragraph", heightDp = 420)
@Composable
private fun HeadingPickerDarkPreview() = MarkyPreview(darkTheme = true) {
    Box(Modifier.height(200.dp)) {
        HeadingPicker(expanded = true, current = 0, onSelect = {}, onDismiss = {})
    }
}
