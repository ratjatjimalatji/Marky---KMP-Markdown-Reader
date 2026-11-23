package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme

/** Info has no icon; Success shows a check; Error shows an alert. */
enum class SnackKind { Info, Success, Error }

/**
 * Short, temporary feedback (`.mk-snack`). Wraps M3 `Snackbar` on `inverse-surface`, action in
 * `inverse-accent`. 14dp radius on iOS, `radius.xs` on Android.
 *
 * Usually shown through [MarkySnackbarHost]; use this directly only for custom hosting.
 */
@Composable
fun MarkySnackbar(
    message: String,
    modifier: Modifier = Modifier,
    kind: SnackKind = SnackKind.Info,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 18.sp)
    Snackbar(
        modifier = modifier,
        action = actionLabel?.let {
            {
                TextButton(onClick = onAction, colors = ButtonDefaults.textButtonColors(contentColor = scheme.inversePrimary)) {
                    Text(it, style = textStyle.copy(fontWeight = FontWeight.Bold))
                }
            }
        },
        shape = if (MarkyTheme.platform == MarkyPlatform.Ios) RoundedCornerShape(14.dp) else MaterialTheme.shapes.extraSmall,
        containerColor = scheme.inverseSurface,
        contentColor = scheme.inverseOnSurface,
        actionContentColor = scheme.inversePrimary,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val icon = when (kind) {
                SnackKind.Info -> null
                SnackKind.Success -> MarkyIcons.Checkmark
                SnackKind.Error -> MarkyIcons.Alert
            }
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(MarkyIconSize.sm), tint = scheme.inversePrimary)
            }
            Text(message, style = textStyle)
        }
    }
}

/**
 * [SnackbarVisuals] that carries a [SnackKind]. Durations follow the designs: about 3.5s
 * (`Short`) without an action, 6.5s (`Long`) with one.
 */
class MarkySnackbarVisuals(
    override val message: String,
    val kind: SnackKind = SnackKind.Info,
    override val actionLabel: String? = null,
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration =
        if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Long
}

/** M3 `SnackbarHost` that renders every snackbar as a [MarkySnackbar]. */
@Composable
fun MarkySnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState, modifier) { data ->
        MarkySnackbar(
            message = data.visuals.message,
            kind = (data.visuals as? MarkySnackbarVisuals)?.kind ?: SnackKind.Info,
            actionLabel = data.visuals.actionLabel,
            onAction = data::performAction,
        )
    }
}

// ---------------------------------------------------------------- previews

@Composable
private fun SnackStates() {
    MarkySnackbar("Empty note discarded")
    MarkySnackbar("Exported “book-outline.md”", kind = SnackKind.Success)
    MarkySnackbar("Export failed. Try again.", kind = SnackKind.Error, actionLabel = "Retry")
}

@Preview(name = "Info / success / error with action", widthDp = 340)
@Composable
private fun SnackbarPreview() = MarkyPreview { SnackStates() }

@Preview(name = "Dark", widthDp = 340)
@Composable
private fun SnackbarDarkPreview() = MarkyPreview(darkTheme = true) { SnackStates() }
