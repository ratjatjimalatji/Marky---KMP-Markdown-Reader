package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_new_note
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyElevation
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Creates a note.
 *
 * - **Android:** M3 extended FAB (`.mk-fab`) on `accent-container`, radius `radius.lg`.
 *   [expanded] collapses it to icon-only while scrolling. Hide it (don't disable it) while the
 *   list is loading or failed. [enabled] is ignored, per Material guidance.
 * - **iOS:** the compose icon (`.mk-ios-bottom .mk-ib`), meant to sit in [MarkyBottomBar].
 *   [expanded] is ignored.
 */
@Composable
fun NewNoteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    enabled: Boolean = true,
) {
    val label = stringResource(Res.string.ds_new_note)
    if (MarkyTheme.platform == MarkyPlatform.Ios) {
        MarkyIconButton(
            icon = MarkyIcons.Compose,
            contentDescription = label,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        )
    } else {
        ExtendedFloatingActionButton(
            text = {
                Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
            },
            icon = { Icon(MarkyIcons.Edit, contentDescription = null, modifier = Modifier.size(MarkyIconSize.md)) },
            onClick = onClick,
            modifier = modifier,
            expanded = expanded,
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = MarkyElevation.e1,
                pressedElevation = MarkyElevation.e1,
            ),
        )
    }
}

/**
 * iOS bottom toolbar of the notes list (`.mk-ios-bottom`): a centred caption ("5 notes",
 * "Loading…") with [NewNoteButton] on the right, above a `line` divider. Android uses the FAB
 * instead and doesn't show this bar.
 *
 * Not a named component in the designs; it is the container `NewNoteButton` sits in on iOS.
 */
@Composable
fun MarkyBottomBar(
    caption: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit,
) {
    Box(modifier) {
        BottomAppBar(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
            contentPadding = PaddingValues(horizontal = MarkySpacing.lg),
            tonalElevation = MarkyElevation.e0,
        ) {
            Box(Modifier.fillMaxWidth()) {
                Text(
                    text = caption,
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(Modifier.align(Alignment.CenterEnd).padding(end = MarkySpacing.xxs)) { action() }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Preview(name = "Expanded / collapsed")
@Composable
private fun NewNoteButtonPreview() = MarkyPreview {
    NewNoteButton(onClick = {})
    NewNoteButton(onClick = {}, expanded = false)
}

@Preview(name = "iOS bottom bar: enabled / loading")
@Composable
private fun MarkyBottomBarPreview() = MarkyPreview {
    MarkyBottomBar(caption = "5 notes") { NewNoteButton(onClick = {}) }
    MarkyBottomBar(caption = "Loading…") { NewNoteButton(onClick = {}, enabled = false) }
}

@Preview(name = "Dark")
@Composable
private fun NewNoteButtonDarkPreview() = MarkyPreview(darkTheme = true) {
    NewNoteButton(onClick = {})
    MarkyBottomBar(caption = "5 notes") { NewNoteButton(onClick = {}) }
}
