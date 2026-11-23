package com.ratjatji.marky.core.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_comments_count
import com.ratjatji.marky.core.designsystem.generated.resources.ds_retry
import com.ratjatji.marky.core.designsystem.generated.resources.ds_save_failed
import com.ratjatji.marky.core.designsystem.generated.resources.ds_save_saved
import com.ratjatji.marky.core.designsystem.generated.resources.ds_save_saving
import com.ratjatji.marky.core.designsystem.generated.resources.ds_words
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Autosave state. The designs' "Saved on device" offline state is out of scope: Marky is always
 * local (AGENTS.md §2).
 */
enum class SaveState { Saved, Saving, Failed }

/**
 * Editor footer shown while the keyboard is hidden (`.mk-status`): word count, comment count and
 * the save indicator. Failed shows "Not saved · Retry", where Retry is an inline link (keeps the
 * line height stable; exposed to accessibility services as a link).
 *
 * Bottom system-bar insets are the caller's job (e.g. `Modifier.navigationBarsPadding()`).
 */
@Composable
fun EditorStatusLine(
    words: Int,
    comments: Int,
    saveState: SaveState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    val style = MarkyTheme.extendedTypography.caption
    Column(modifier.fillMaxWidth().background(scheme.background)) {
        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
        Row(
            modifier = Modifier.padding(horizontal = MarkySpacing.xl, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MarkySpacing.md),
        ) {
            Text(stringResource(Res.string.ds_words, groupThousands(words)), style = style, color = scheme.onSurfaceVariant)
            IconLabel(
                icon = MarkyIcons.Comment,
                text = pluralStringResource(Res.plurals.ds_comments_count, comments, comments),
                color = extended.commentMark,
                gap = MarkySpacing.xs,
            )
            Spacer(Modifier.weight(1f))
            Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                SaveIndicator(saveState, onRetry)
            }
        }
    }
}

@Composable
private fun SaveIndicator(state: SaveState, onRetry: () -> Unit) {
    val extended = MarkyTheme.extendedColors
    when (state) {
        SaveState.Saved -> IconLabel(MarkyIcons.Checkmark, stringResource(Res.string.ds_save_saved), extended.success, medium = true)
        SaveState.Saving -> Row(verticalAlignment = Alignment.CenterVertically) {
            val pulse = rememberInfiniteTransition()
            val alpha = pulse.animateFloat(
                initialValue = 1f,
                targetValue = 0.25f,
                animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
            )
            val color = MaterialTheme.colorScheme.onSurfaceVariant
            Box(
                Modifier
                    .size(7.dp)
                    .graphicsLayer { this.alpha = alpha.value }
                    .background(color, CircleShape),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                stringResource(Res.string.ds_save_saving),
                style = MarkyTheme.extendedTypography.caption.copy(fontWeight = FontWeight.Medium),
                color = color,
            )
        }
        SaveState.Failed -> {
            val danger = MaterialTheme.colorScheme.error
            val retry = stringResource(Res.string.ds_retry)
            val failed = stringResource(Res.string.ds_save_failed)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(MarkyIcons.Alert, null, Modifier.size(MarkyIconSize.xs), tint = danger)
                Spacer(Modifier.width(5.dp))
                Text(
                    text = buildAnnotatedString {
                        append(failed)
                        append(' ')
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = "retry",
                                styles = TextLinkStyles(SpanStyle(fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)),
                            ) { onRetry() },
                        ) { append(retry) }
                    },
                    style = MarkyTheme.extendedTypography.caption.copy(fontWeight = FontWeight.Medium),
                    color = danger,
                )
            }
        }
    }
}

@Composable
private fun IconLabel(icon: ImageVector, text: String, color: Color, gap: androidx.compose.ui.unit.Dp = 5.dp, medium: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(MarkyIconSize.xs), tint = color)
        Spacer(Modifier.width(gap))
        Text(
            text = text,
            style = MarkyTheme.extendedTypography.caption.let { if (medium) it.copy(fontWeight = FontWeight.Medium) else it },
            color = color,
        )
    }
}

/** "1204" → "1,204", as in the designs. */
internal fun groupThousands(value: Int): String {
    val digits = kotlin.math.abs(value.toLong()).toString()
    val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
    return if (value < 0) "-$grouped" else grouped
}

// ---------------------------------------------------------------- previews

@Preview(name = "Saved", widthDp = 340)
@Composable
private fun StatusSavedPreview() = MarkyPreview { EditorStatusLine(1204, 2, SaveState.Saved, onRetry = {}) }

@Preview(name = "Saving", widthDp = 340)
@Composable
private fun StatusSavingPreview() = MarkyPreview { EditorStatusLine(1204, 2, SaveState.Saving, onRetry = {}) }

@Preview(name = "Failed, with Retry", widthDp = 340)
@Composable
private fun StatusFailedPreview() = MarkyPreview { EditorStatusLine(1204, 1, SaveState.Failed, onRetry = {}) }

@Preview(name = "Dark", widthDp = 340)
@Composable
private fun StatusDarkPreview() = MarkyPreview(darkTheme = true) {
    EditorStatusLine(1204, 2, SaveState.Saved, onRetry = {})
    EditorStatusLine(1204, 2, SaveState.Failed, onRetry = {})
}
