package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cancel
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyElevation
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkyRadii
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Modal sheet (`.mk-sheet`). Wraps M3 `ModalBottomSheet` on `surface` over `scrim`.
 * iOS: 20dp top corners, 36×5dp grabber, `titleSmall` title. Android: 28dp corners, 32×4dp
 * handle, 22sp regular title.
 *
 * @param headerAction optional trailing header control, e.g. an iOS "Done" [ButtonVariant.Link].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkyBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    ),
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val scheme = MaterialTheme.colorScheme
    val radius = if (ios) MarkyRadii.xl else MarkyRadii.xxl
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = radius, topEnd = radius),
        containerColor = scheme.surfaceContainer,
        contentColor = scheme.onSurface,
        tonalElevation = MarkyElevation.e0,
        scrimColor = scheme.scrim,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                modifier = Modifier.padding(top = if (ios) MarkySpacing.sm else MarkySpacing.lg, bottom = if (ios) MarkySpacing.md else MarkySpacing.lg),
                width = if (ios) 36.dp else 32.dp,
                height = if (ios) 5.dp else 4.dp,
                color = scheme.outline,
            )
        },
    ) {
        Column(Modifier.padding(start = 18.dp, end = 18.dp, bottom = if (ios) 34.dp else 28.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp).padding(bottom = MarkySpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = if (ios) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.titleSmall.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Normal)
                    },
                )
                headerAction?.invoke()
            }
            content()
        }
    }
}

/**
 * Confirms a destructive action.
 *
 * - **Android:** M3 `AlertDialog` (`radius.xxl`, `surface`) with a `danger` icon, centred title
 *   and text-button actions; the confirm button is `danger` when [destructive].
 * - **iOS:** an alert built on M3 `BasicAlertDialog`: 270dp, 14dp radius, centred text, and a
 *   split action row with hairline separators. `AlertDialog` can't lay out that action row.
 *
 * @param icon Android-only header icon; defaults to the trash icon for destructive dialogs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    destructive: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String = stringResource(Res.string.ds_cancel),
    icon: androidx.compose.ui.graphics.vector.ImageVector? = if (destructive) MarkyIcons.Trash else null,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    val confirmColor = if (destructive) scheme.error else scheme.primary

    if (MarkyTheme.platform == MarkyPlatform.Android) {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = onConfirm, colors = ButtonDefaults.textButtonColors(contentColor = confirmColor)) {
                    Text(confirmLabel, style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium))
                }
            },
            modifier = modifier,
            dismissButton = {
                TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = scheme.primary)) {
                    Text(dismissLabel, style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium))
                }
            },
            icon = icon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(MarkyIconSize.md)) } },
            title = { Text(title, textAlign = TextAlign.Center) },
            text = { Text(message, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)) },
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = scheme.surfaceContainer,
            iconContentColor = scheme.error,
            titleContentColor = scheme.onSurface,
            textContentColor = extended.ink2,
            tonalElevation = MarkyElevation.e0,
        )
    } else {
        BasicAlertDialog(onDismissRequest = onDismiss, modifier = modifier.width(270.dp)) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = scheme.surfaceContainer.copy(alpha = 0.96f),
                contentColor = scheme.onSurface,
            ) {
                Column {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(start = MarkySpacing.lg, end = MarkySpacing.lg, top = MarkySpacing.xl, bottom = MarkySpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MarkySpacing.xs),
                    ) {
                        Text(title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                        Text(message, style = MaterialTheme.typography.bodySmall, color = extended.ink2, textAlign = TextAlign.Center)
                    }
                    HorizontalDivider(thickness = 1.dp, color = scheme.outline)
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        IosAlertAction(dismissLabel, scheme.primary, bold = false, onClick = onDismiss, modifier = Modifier.weight(1f))
                        VerticalDivider(Modifier.fillMaxHeight(), thickness = 1.dp, color = scheme.outline)
                        IosAlertAction(confirmLabel, confirmColor, bold = destructive, onClick = onConfirm, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun IosAlertAction(label: String, color: Color, bold: Boolean, onClick: () -> Unit, modifier: Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(0.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.5.sp,
                lineHeight = 22.sp,
                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            ),
        )
    }
}

// ---------------------------------------------------------------- previews

@Preview(name = "ConfirmDialog: delete note", widthDp = 340, heightDp = 420)
@Composable
private fun ConfirmDialogPreview() = MarkyPreview {
    ConfirmDialog(
        title = "Delete “Book outline”?",
        message = "The note will be removed from this device.",
        confirmLabel = "Delete",
        destructive = true,
        onConfirm = {},
        onDismiss = {},
    )
}

@Preview(name = "ConfirmDialog: dark", widthDp = 340, heightDp = 420)
@Composable
private fun ConfirmDialogDarkPreview() = MarkyPreview(darkTheme = true) {
    ConfirmDialog(
        title = "Delete “Book outline”?",
        message = "The note will be removed from this device.",
        confirmLabel = "Delete",
        destructive = true,
        onConfirm = {},
        onDismiss = {},
    )
}

