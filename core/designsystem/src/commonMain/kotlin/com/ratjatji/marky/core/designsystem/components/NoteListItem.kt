package com.ratjatji.marky.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_loading_notes
import com.ratjatji.marky.core.designsystem.generated.resources.ds_meta_separator
import com.ratjatji.marky.core.designsystem.generated.resources.ds_no_additional_text
import com.ratjatji.marky.core.designsystem.generated.resources.ds_words
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/**
 * One note in the list or in search results (`.mk-row`). Wraps an M3 `ListItem` on `paper` with
 * a `line` divider: serif title (+ `accent` pin icon), one-line snippet, then "date · N words"
 * and the comment count.
 *
 * Swipe-to-pin/delete from the designs is not included (not approved; AGENTS.md §2).
 *
 * @param updatedLabel the already-formatted "time since last edit" (e.g. "9:41 AM", "Yesterday").
 * @param snippet text after the title; blank shows "No additional text".
 * @param highlight search query; its first case-insensitive match in the title and snippet is
 *   highlighted with `comment-bg`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NoteListItem(
    title: String,
    snippet: String,
    updatedLabel: String,
    words: Int,
    comments: Int,
    pinned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlight: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    val mark = SpanStyle(background = extended.commentBg, color = extended.commentFg)
    val caption = MarkyTheme.extendedTypography.caption

    Column(modifier) {
        ListItem(
            onClick = onClick,
            supportingContent = {
                Column {
                    if (snippet.isBlank()) {
                        Text(
                            text = stringResource(Res.string.ds_no_additional_text),
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    } else {
                        Text(
                            text = highlighted(snippet, highlight, mark),
                            modifier = Modifier.padding(top = MarkySpacing.xxs),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        modifier = Modifier.padding(top = MarkySpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(updatedLabel, style = caption, color = scheme.onSurfaceVariant)
                        Text(stringResource(Res.string.ds_meta_separator), style = caption, color = scheme.onSurfaceVariant)
                        Text(stringResource(Res.string.ds_words, groupThousands(words)), style = caption, color = scheme.onSurfaceVariant)
                        if (comments > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(MarkyIcons.Comment, null, Modifier.size(MarkyIconSize.xs), tint = extended.commentMark)
                                Text(comments.toString(), style = caption.copy(fontWeight = FontWeight.SemiBold), color = extended.commentMark)
                            }
                        }
                    }
                }
            },
            shapes = ListItemDefaults.shapes(shape = RectangleShape, selectedShape = RectangleShape, pressedShape = RectangleShape),
            colors = ListItemDefaults.colors(containerColor = scheme.background, contentColor = scheme.onSurface),
            contentPadding = PaddingValues(horizontal = MarkySpacing.xl, vertical = MarkySpacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = highlighted(title, highlight, mark),
                    modifier = Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (pinned) {
                    Icon(MarkyIcons.Pin, contentDescription = null, modifier = Modifier.size(MarkyIconSize.xs), tint = scheme.primary)
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
    }
}

/**
 * Loading placeholder row (`.mk-skel`): three shimmering bars. Fallback to raw layout: M3 has no
 * skeleton component.
 */
@Composable
fun NoteListItemSkeleton(modifier: Modifier = Modifier, titleWidthFraction: Float = 0.7f) {
    val extended = MarkyTheme.extendedColors
    val base = MaterialTheme.colorScheme.surfaceVariant
    val loading = stringResource(Res.string.ds_cd_loading_notes)
    val shimmer = rememberInfiniteTransition()
    val offset = shimmer.animateFloat(
        initialValue = 2f,
        targetValue = -2f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
    )
    Column(modifier.semantics { contentDescription = loading }) {
        Column(Modifier.padding(horizontal = MarkySpacing.xl, vertical = 14.dp)) {
            listOf(16.dp to titleWidthFraction, 12.dp to 1f, 12.dp to 0.4f).forEach { (height, width) ->
                Box(
                    Modifier
                        .padding(vertical = 7.dp)
                        .fillMaxWidth(width)
                        .height(height)
                        .drawBehind {
                            // `linear-gradient(90deg, surface-2, surface-3, surface-2)` sliding left.
                            val w = size.width
                            val x = offset.value * w
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    0f to base,
                                    0.5f to extended.surface3,
                                    1f to base,
                                    startX = x - w,
                                    endX = x + w,
                                ),
                                cornerRadius = CornerRadius(6.dp.toPx()),
                            )
                        },
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/**
 * Uppercase group label above rows (`.mk-sec`): Pinned, Today, Yesterday, Previous 7 days,
 * Earlier, or Recent. [action] is an optional trailing control, e.g. a [ButtonVariant.LinkSmall]
 * "Clear" button.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = MarkySpacing.xl, end = MarkySpacing.xl, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        action?.invoke()
    }
}

/**
 * Returns the range of the first case-insensitive occurrence of [query] in [text], or null when
 * [query] is null/blank or not found. Uses char-wise case folding (no `lowercase()` on the whole
 * string), so offsets stay valid even when lowercasing would change the string's length.
 */
internal fun firstMatch(text: String, query: String?): IntRange? {
    val q = query?.trim().orEmpty()
    if (q.isEmpty()) return null
    val start = text.indexOf(q, ignoreCase = true)
    return if (start < 0) null else start until start + q.length
}

private fun highlighted(text: String, query: String?, style: SpanStyle): AnnotatedString {
    val range = firstMatch(text, query) ?: return AnnotatedString(text)
    return buildAnnotatedString {
        append(text.substring(0, range.first))
        withStyle(style) { append(text.substring(range)) }
        append(text.substring(range.last + 1))
    }
}

// ---------------------------------------------------------------- previews

@Composable
private fun SampleRow(pinned: Boolean = false, comments: Int = 0, highlight: String? = null, snippet: String = "The Overstory by Richard Powers Piranesi by Susanna Clarke") =
    NoteListItem(
        title = if (pinned) "Book outline" else "Reading list",
        snippet = snippet,
        updatedLabel = "Yesterday",
        words = 1204,
        comments = comments,
        pinned = pinned,
        onClick = {},
        highlight = highlight,
    )

@Preview(name = "Row: default", widthDp = 340)
@Composable
private fun RowDefaultPreview() = MarkyPreview { SampleRow() }

@Preview(name = "Row: pinned with comments", widthDp = 340)
@Composable
private fun RowPinnedPreview() = MarkyPreview { SampleRow(pinned = true, comments = 2) }

@Preview(name = "Row: search match", widthDp = 340)
@Composable
private fun RowMatchPreview() = MarkyPreview {
    SampleRow(pinned = true, comments = 2, highlight = "river", snippet = "…changed course twice. The river remembers.")
}

@Preview(name = "Row: no snippet", widthDp = 340)
@Composable
private fun RowEmptySnippetPreview() = MarkyPreview { SampleRow(snippet = "") }

@Preview(name = "Row: long title", widthDp = 340)
@Composable
private fun RowLongTitlePreview() = MarkyPreview {
    NoteListItem(
        title = "Quarterly planning sync with the whole product and design organisation",
        snippet = "Agenda", updatedLabel = "Monday", words = 12, comments = 0, pinned = true, onClick = {},
    )
}

@Preview(name = "Row: skeleton", widthDp = 340)
@Composable
private fun RowSkeletonPreview() = MarkyPreview { NoteListItemSkeleton() }

@Preview(name = "Row: dark", widthDp = 340)
@Composable
private fun RowDarkPreview() = MarkyPreview(darkTheme = true) {
    SampleRow(pinned = true, comments = 2, highlight = "book")
    NoteListItemSkeleton()
}

@Preview(name = "SectionHeader", widthDp = 340)
@Composable
private fun SectionHeaderPreview() = MarkyPreview {
    SectionHeader("This week")
    SectionHeader("Recent") { MarkyButton("Clear", onClick = {}, variant = ButtonVariant.LinkSmall) }
    SectionHeader("Recent") { MarkyButton("Clear", onClick = {}, variant = ButtonVariant.LinkSmall, enabled = false) }
}

@Preview(name = "SectionHeader: dark", widthDp = 340)
@Composable
private fun SectionHeaderDarkPreview() = MarkyPreview(darkTheme = true) {
    SectionHeader("Recent") { MarkyButton("Clear", onClick = {}, variant = ButtonVariant.LinkSmall) }
}
