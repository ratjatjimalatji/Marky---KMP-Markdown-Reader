package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme

/**
 * Icon-only top-bar action (`.mk-ib`): back, undo, redo, export, more.
 * iOS tints the icon with `accent`; Android uses `ink`. [selected] fills it with
 * `accent-container`. Uses the M3 40dp container (iOS designs show 38dp).
 */
@Composable
fun MarkyIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val disabled = MarkyTheme.extendedColors.disabledFg
    val tint = if (MarkyTheme.platform == MarkyPlatform.Ios) scheme.primary else scheme.onSurface
    val glyph: @Composable () -> Unit = {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(MarkyIconSize.md))
    }

    if (selected) {
        FilledTonalIconToggleButton(
            checked = true,
            onCheckedChange = { onClick() },
            modifier = modifier,
            enabled = enabled,
            colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                checkedContainerColor = scheme.primaryContainer,
                checkedContentColor = scheme.onPrimaryContainer,
                disabledContentColor = disabled,
            ),
            content = glyph,
        )
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(contentColor = tint, disabledContentColor = disabled),
            content = glyph,
        )
    }
}

@Preview(name = "Enabled / disabled / selected")
@Composable
private fun MarkyIconButtonPreview() = MarkyPreview {
    MarkyIconButton(MarkyIcons.Undo, "Undo", onClick = {})
    MarkyIconButton(MarkyIcons.Redo, "Redo", onClick = {}, enabled = false)
    MarkyIconButton(MarkyIcons.Eye, "Preview", onClick = {}, selected = true)
}

@Preview(name = "Dark")
@Composable
private fun MarkyIconButtonDarkPreview() = MarkyPreview(darkTheme = true) {
    MarkyIconButton(MarkyIcons.Undo, "Undo", onClick = {})
    MarkyIconButton(MarkyIcons.Redo, "Redo", onClick = {}, enabled = false)
    MarkyIconButton(MarkyIcons.Eye, "Preview", onClick = {}, selected = true)
}
