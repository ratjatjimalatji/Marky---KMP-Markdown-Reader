package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cell_bullets
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cell_code
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cell_code_block
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cell_numbered
import com.ratjatji.marky.core.designsystem.generated.resources.ds_done
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_bold
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_bold_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_checklist
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_comment
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_group_blocks
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_group_text
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_italic
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_italic_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_link
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_quote
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_sheet_title
import com.ratjatji.marky.core.designsystem.generated.resources.ds_h1_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_h2_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_h3_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_1
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_2
import com.ratjatji.marky.core.designsystem.generated.resources.ds_heading_3
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * One cell of the Format sheet grid (`.mk-cell`): a [glyph] over a small label on `surface-2`.
 * Active = `accent-container`; disabled fades to 38%. Wraps the toggleable M3 `Surface`, so it
 * gets a state layer and is announced as a toggle. Radius `radius.md` on iOS, `radius.lg` on Android.
 */
@Composable
fun FormatCell(
    label: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glyph: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    Surface(
        checked = active,
        onCheckedChange = { onClick() },
        modifier = modifier.alpha(if (enabled) 1f else 0.38f),
        enabled = enabled,
        shape = if (ios) MaterialTheme.shapes.medium else MaterialTheme.shapes.large,
        color = if (active) scheme.primaryContainer else scheme.surfaceVariant,
        contentColor = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(start = MarkySpacing.xxs, end = MarkySpacing.xxs, top = 10.dp, bottom = MarkySpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides if (active) scheme.onPrimaryContainer else scheme.onSurface) {
                    glyph()
                }
            }
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp), maxLines = 1)
        }
    }
}

/**
 * The full Format sheet opened from ⋯ on the toolbar: a [MarkyBottomSheet] with a four-column
 * grid of [FormatCell]s in two groups.
 *
 * Text: H1 · H2 · H3 · Bold / Italic · Code · Link · Comment.
 * Blocks: Bullets · Numbered · Checklist · Quote / Code block.
 * Inside a code block only Code and Code block stay enabled. Strikethrough, tables, dividers and
 * images from the designs are out of scope.
 *
 * @param onHeading called with 1–3; the caller turns the active level back into a paragraph.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormatSheet(
    state: FormatState,
    onFormat: (MarkdownFormat) -> Unit,
    onHeading: (level: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    MarkyBottomSheet(
        title = stringResource(Res.string.ds_format_sheet_title),
        onDismiss = onDismiss,
        headerAction = if (ios) {
            { MarkyButton(stringResource(Res.string.ds_done), onClick = onDismiss, variant = ButtonVariant.Link) }
        } else {
            null
        },
    ) {
        FormatGrid(state, onFormat, onHeading)
    }
}

/** The sheet's grid on its own, for previews and custom hosts. */
@Composable
internal fun FormatGrid(
    state: FormatState,
    onFormat: (MarkdownFormat) -> Unit,
    onHeading: (Int) -> Unit,
) {
    val text = listOf(
        heading(1, Res.string.ds_h1_glyph, Res.string.ds_heading_1, state, onHeading),
        heading(2, Res.string.ds_h2_glyph, Res.string.ds_heading_2, state, onHeading),
        heading(3, Res.string.ds_h3_glyph, Res.string.ds_heading_3, state, onHeading),
        format(MarkdownFormat.Bold, Res.string.ds_format_bold, state, onFormat),
        format(MarkdownFormat.Italic, Res.string.ds_format_italic, state, onFormat),
        format(MarkdownFormat.Code, Res.string.ds_cell_code, state, onFormat),
        format(MarkdownFormat.Link, Res.string.ds_format_link, state, onFormat),
        format(MarkdownFormat.Comment, Res.string.ds_format_comment, state, onFormat),
    )
    val blocks = listOf(
        format(MarkdownFormat.Bullets, Res.string.ds_cell_bullets, state, onFormat),
        format(MarkdownFormat.Numbered, Res.string.ds_cell_numbered, state, onFormat),
        format(MarkdownFormat.Checklist, Res.string.ds_format_checklist, state, onFormat),
        format(MarkdownFormat.Quote, Res.string.ds_format_quote, state, onFormat),
        format(MarkdownFormat.CodeBlock, Res.string.ds_cell_code_block, state, onFormat),
    )
    Column {
        GroupCaption(stringResource(Res.string.ds_format_group_text))
        Grid(text)
        GroupCaption(stringResource(Res.string.ds_format_group_blocks))
        Grid(blocks)
    }
}

private class CellSpec(
    val label: StringResource,
    val active: Boolean,
    val enabled: Boolean,
    val onClick: () -> Unit,
    val glyph: @Composable () -> Unit,
)

private fun heading(level: Int, glyph: StringResource, label: StringResource, state: FormatState, onHeading: (Int) -> Unit) =
    CellSpec(label, state.headingLevel == level, !state.inCodeBlock, { onHeading(level) }) {
        Text(stringResource(glyph), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold))
    }

private fun format(format: MarkdownFormat, label: StringResource, state: FormatState, onFormat: (MarkdownFormat) -> Unit) =
    CellSpec(
        label = label,
        active = if (format == MarkdownFormat.CodeBlock) state.inCodeBlock else format in state.active,
        enabled = !state.inCodeBlock || format.enabledInCodeBlock,
        onClick = { onFormat(format) },
    ) {
        val icon = format.icon
        when {
            icon != null -> Icon(icon, contentDescription = null, modifier = Modifier.size(MarkyIconSize.sm))
            format == MarkdownFormat.Bold -> Text(
                stringResource(Res.string.ds_format_bold_glyph),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
            )
            else -> Text(
                stringResource(Res.string.ds_format_italic_glyph),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontStyle = FontStyle.Italic),
            )
        }
    }

@Composable
private fun GroupCaption(text: String) {
    Text(
        text = text.uppercase(),
        modifier = Modifier.padding(top = MarkySpacing.md, bottom = MarkySpacing.sm),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Grid(cells: List<CellSpec>) {
    Column(verticalArrangement = Arrangement.spacedBy(MarkySpacing.sm)) {
        cells.chunked(Columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(MarkySpacing.sm)) {
                row.forEach { cell ->
                    FormatCell(
                        label = stringResource(cell.label),
                        active = cell.active,
                        enabled = cell.enabled,
                        onClick = cell.onClick,
                        modifier = Modifier.weight(1f),
                        glyph = cell.glyph,
                    )
                }
                repeat(Columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private const val Columns = 4

// ---------------------------------------------------------------- previews

@Preview(name = "Cell: default / active / disabled", widthDp = 340)
@Composable
private fun FormatCellPreview() = MarkyPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(MarkySpacing.sm)) {
        FormatCell("Bold", active = false, enabled = true, onClick = {}, modifier = Modifier.weight(1f)) { Text("B") }
        FormatCell("Heading 2", active = true, enabled = true, onClick = {}, modifier = Modifier.weight(1f)) { Text("H2") }
        FormatCell("Link", active = false, enabled = false, onClick = {}, modifier = Modifier.weight(1f)) {
            Icon(MarkyIcons.Link, null, Modifier.size(MarkyIconSize.sm))
        }
    }
}

@Preview(name = "Grid: cursor in bold, H2", widthDp = 340)
@Composable
private fun FormatGridPreview() = MarkyPreview {
    FormatGrid(FormatState(headingLevel = 2, active = setOf(MarkdownFormat.Bold)), {}, {})
}

@Preview(name = "Grid: in code block", widthDp = 340)
@Composable
private fun FormatGridCodePreview() = MarkyPreview {
    FormatGrid(FormatState(inCodeBlock = true), {}, {})
}

@Preview(name = "Grid: dark", widthDp = 340)
@Composable
private fun FormatGridDarkPreview() = MarkyPreview(darkTheme = true) {
    FormatGrid(FormatState(headingLevel = 1, active = setOf(MarkdownFormat.Quote)), {}, {})
}
