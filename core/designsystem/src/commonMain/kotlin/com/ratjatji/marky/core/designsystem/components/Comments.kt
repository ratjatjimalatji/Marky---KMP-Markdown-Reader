package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_add
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cancel
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_comment_number
import com.ratjatji.marky.core.designsystem.generated.resources.ds_comment_at_cursor
import com.ratjatji.marky.core.designsystem.generated.resources.ds_comment_included_in_export
import com.ratjatji.marky.core.designsystem.generated.resources.ds_comment_on_selection
import com.ratjatji.marky.core.designsystem.generated.resources.ds_comment_placeholder
import com.ratjatji.marky.core.designsystem.generated.resources.ds_comment_quote
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyElevation
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Card above the keyboard that adds a comment (`.mk-cc`). Wraps M3 `Card` + [MarkyTextField] +
 * [MarkyButton]s. Comments are stored inline as `<!-- … -->` and included in exports.
 *
 * @param quote the selected text, or null for a comment at the cursor.
 */
@Composable
fun CommentComposer(
    quote: String?,
    text: String,
    onTextChange: (String) -> Unit,
    onAdd: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainer, contentColor = scheme.onSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = MarkyElevation.e3),
        border = BorderStroke(1.dp, scheme.outlineVariant),
    ) {
        Column(Modifier.padding(MarkySpacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(MarkyIcons.Comment, null, Modifier.size(MarkyIconSize.xs), tint = extended.commentMark)
                Text(
                    text = stringResource(
                        if (quote != null) Res.string.ds_comment_on_selection else Res.string.ds_comment_at_cursor,
                    ).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.06.em),
                    color = scheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(MarkySpacing.sm))
            if (quote != null) {
                Row(Modifier.height(IntrinsicSize.Min).padding(bottom = 10.dp)) {
                    VerticalDivider(Modifier.fillMaxHeight(), thickness = 3.dp, color = extended.commentMark)
                    Text(
                        text = stringResource(Res.string.ds_comment_quote, quote),
                        modifier = Modifier.padding(start = 10.dp),
                        style = MarkyTheme.extendedTypography.bodyLargeItalic.copy(fontSize = 14.sp, lineHeight = 22.sp),
                        color = extended.ink2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            MarkyTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = stringResource(Res.string.ds_comment_placeholder),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MarkySpacing.sm),
            ) {
                Text(
                    text = stringResource(Res.string.ds_comment_included_in_export),
                    modifier = Modifier.weight(1f),
                    style = MarkyTheme.extendedTypography.caption,
                    color = scheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(MarkySpacing.xs)) {
                    MarkyButton(stringResource(Res.string.ds_cancel), onCancel, variant = ButtonVariant.Text)
                    MarkyButton(stringResource(Res.string.ds_add), onAdd, enabled = text.isNotBlank())
                }
            }
        }
    }
}

/**
 * Numbered comment marker shown in the rendered text (`.pv-ref`): a `comment-bg` pill with the
 * number in 10sp bold. In `MarkdownPreview` it is placed inline (raised) next to the commented text.
 */
@Composable
fun CommentMarker(number: Int, modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.ds_cd_comment_number, number)
    Surface(
        modifier = modifier.semantics { contentDescription = description },
        shape = CircleShape,
        color = MarkyTheme.extendedColors.commentBg,
        contentColor = MarkyTheme.extendedColors.commentFg,
    ) {
        Text(
            text = number.toString(),
            modifier = Modifier
                .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
                .padding(horizontal = MarkySpacing.xs),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * A comment shown under its paragraph in Preview (`.pv-note`): comment icon, bold number, text,
 * on `comment-bg` with `radius.md`.
 */
@Composable
fun CommentNote(number: Int, text: String, modifier: Modifier = Modifier) {
    val extended = MarkyTheme.extendedColors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = extended.commentBg,
        contentColor = extended.commentFg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MarkySpacing.md, vertical = MarkySpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MarkySpacing.sm),
        ) {
            Icon(
                MarkyIcons.Comment,
                contentDescription = null,
                modifier = Modifier.padding(top = 1.dp).size(MarkyIconSize.sm),
                tint = extended.commentMark,
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(number.toString()) }
                    append(' ')
                    append(text)
                },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
            )
        }
    }
}

// ---------------------------------------------------------------- previews

@Preview(name = "Composer: empty, Add disabled", widthDp = 340)
@Composable
private fun ComposerEmptyPreview() = MarkyPreview {
    CommentComposer(quote = "that summer", text = "", onTextChange = {}, onAdd = {}, onCancel = {})
}

@Preview(name = "Composer: filled", widthDp = 340)
@Composable
private fun ComposerFilledPreview() = MarkyPreview {
    CommentComposer(quote = "that summer", text = "Which summer? Add the year.", onTextChange = {}, onAdd = {}, onCancel = {})
}

@Preview(name = "Composer: at cursor", widthDp = 340)
@Composable
private fun ComposerCursorPreview() = MarkyPreview {
    CommentComposer(quote = null, text = "", onTextChange = {}, onAdd = {}, onCancel = {})
}

@Preview(name = "Composer: dark", widthDp = 340)
@Composable
private fun ComposerDarkPreview() = MarkyPreview(darkTheme = true) {
    CommentComposer(quote = "that summer", text = "Which summer? Add the year.", onTextChange = {}, onAdd = {}, onCancel = {})
}

@Preview(name = "Marker and note", widthDp = 300)
@Composable
private fun CommentNotePreview() = MarkyPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(MarkySpacing.sm)) {
        CommentMarker(1)
        CommentMarker(12)
    }
    CommentNote(1, "Foreshadow the dam upstream here?")
}

@Preview(name = "Marker and note: dark", widthDp = 300)
@Composable
private fun CommentNoteDarkPreview() = MarkyPreview(darkTheme = true) {
    CommentMarker(1)
    CommentNote(1, "Foreshadow the dam upstream here?")
}
