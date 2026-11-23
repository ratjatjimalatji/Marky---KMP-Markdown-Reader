package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_formatting
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_heading_level
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_all
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_bold
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_bold_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_bulleted_list
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cell_code_block
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_checklist
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_comment
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_heading_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_inline_code
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_italic
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_italic_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_link
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_numbered_list
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_paragraph_glyph
import com.ratjatji.marky.core.designsystem.generated.resources.ds_format_quote
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyElevation
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The inline / block formats the toolbar toggles. Strikethrough from the designs is out of scope
 * (AGENTS.md §2). Order matches the toolbar.
 */
enum class MarkdownFormat(internal val label: StringResource) {
    Bold(Res.string.ds_format_bold),
    Italic(Res.string.ds_format_italic),
    Comment(Res.string.ds_format_comment),
    Link(Res.string.ds_format_link),
    Code(Res.string.ds_format_inline_code),
    Bullets(Res.string.ds_format_bulleted_list),
    Checklist(Res.string.ds_format_checklist),
    Numbered(Res.string.ds_format_numbered_list),
    Quote(Res.string.ds_format_quote),

    /** Format sheet only; not on the toolbar. */
    CodeBlock(Res.string.ds_cell_code_block),
    ;

    internal val icon: ImageVector?
        get() = when (this) {
            Bold, Italic -> null
            Comment -> MarkyIcons.Comment
            Link -> MarkyIcons.Link
            Code -> MarkyIcons.Code
            Bullets -> MarkyIcons.List
            Checklist -> MarkyIcons.Task
            Numbered -> MarkyIcons.Olist
            Quote -> MarkyIcons.Quote
            CodeBlock -> MarkyIcons.CodeBlock
        }

    /** Inline code and code block stay enabled inside a code block (the latter to remove it). */
    internal val enabledInCodeBlock: Boolean get() = this == Code || this == CodeBlock
}

/**
 * What the toolbar shows, derived from the editor selection.
 *
 * @param headingLevel 1–6 when the cursor's line is a heading, 0 for a paragraph.
 * @param active formats the cursor or selection is already inside (tapping again removes them).
 * @param inCodeBlock disables every tool except inline code and ⋯.
 * @param headingPickerOpen / [moreOpen] keep H / ⋯ highlighted while their popover is open.
 */
@Immutable
data class FormatState(
    val headingLevel: Int = 0,
    val active: Set<MarkdownFormat> = emptySet(),
    val inCodeBlock: Boolean = false,
    val headingPickerOpen: Boolean = false,
    val moreOpen: Boolean = false,
)

/**
 * One toolbar toggle (`.mk-fb`). Wraps M3 `IconToggleButton`, so screen readers announce the
 * on/off state. Active = `accent-container`; disabled = `disabled-fg`. 36×38dp, 9dp radius.
 * Bold and Italic render as styled letters; everything else as an icon.
 */
@Composable
fun FormatButton(
    format: MarkdownFormat,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(format.label)
    FormatToggle(
        checked = active,
        enabled = enabled,
        onClick = onClick,
        contentDescription = label,
        modifier = modifier.size(width = 36.dp, height = 38.dp),
    ) {
        val icon = format.icon
        when {
            icon != null -> Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            format == MarkdownFormat.Bold -> Text(
                text = stringResource(Res.string.ds_format_bold_glyph),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
            )
            else -> Text(
                text = stringResource(Res.string.ds_format_italic_glyph),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, fontStyle = FontStyle.Italic),
            )
        }
    }
}

/**
 * The floating format toolbar above the keyboard (`.mk-tb`). An elevated M3 `Surface` (`e2`,
 * `line` border, 14dp radius on iOS / 12dp on Android, 48dp tall) holding a sideways-scrolling
 * row of [FormatButton]s that fades out on the right, with ⋯ pinned at the end.
 *
 * Order: Heading · Bold · Italic | Comment · Link · Code | Bullets · Checklist · Numbered ·
 * Quote | ⋯. M3 `HorizontalFloatingToolbar` isn't used: it enforces a 64dp minimum height.
 *
 * Add `Modifier.imePadding()` at the call site to keep it above the keyboard.
 */
@Composable
fun FormatToolbar(
    state: FormatState,
    onFormat: (MarkdownFormat) -> Unit,
    onHeadingClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val scheme = MaterialTheme.colorScheme
    val toolbarLabel = stringResource(Res.string.ds_cd_formatting)
    val fadeStart = scheme.background // only alpha is used by the DstIn mask

    Surface(
        modifier = modifier.fillMaxWidth().height(48.dp).semantics { contentDescription = toolbarLabel },
        shape = RoundedCornerShape(if (ios) 14.dp else 12.dp),
        color = scheme.surfaceContainer,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        shadowElevation = MarkyElevation.e2,
    ) {
        Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        // `mask-image: linear-gradient(90deg, #000 88%, transparent)`
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0.88f to fadeStart,
                                1f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                    .horizontalScroll(rememberScrollState())
                    .padding(end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                HeadingButton(
                    level = state.headingLevel,
                    active = state.headingLevel > 0 || state.headingPickerOpen,
                    enabled = !state.inCodeBlock,
                    onClick = onHeadingClick,
                )
                Group(state, onFormat, MarkdownFormat.Bold, MarkdownFormat.Italic)
                Separator()
                Group(state, onFormat, MarkdownFormat.Comment, MarkdownFormat.Link, MarkdownFormat.Code)
                Separator()
                Group(state, onFormat, MarkdownFormat.Bullets, MarkdownFormat.Checklist, MarkdownFormat.Numbered, MarkdownFormat.Quote)
            }
            MoreButton(active = state.moreOpen, onClick = onMoreClick)
        }
    }
}

@Composable
private fun Group(state: FormatState, onFormat: (MarkdownFormat) -> Unit, vararg formats: MarkdownFormat) {
    formats.forEach { format ->
        FormatButton(
            format = format,
            active = format in state.active,
            enabled = !state.inCodeBlock || format.enabledInCodeBlock,
            onClick = { onFormat(format) },
        )
    }
}

@Composable
private fun Separator() {
    Box(
        Modifier
            .padding(horizontal = 3.dp)
            .size(width = 1.dp, height = 22.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

/** `.mk-fb.hd`: serif "H" with the level (or ¶) as a subscript; opens [HeadingPicker]. */
@Composable
private fun HeadingButton(level: Int, active: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val h = stringResource(Res.string.ds_format_heading_glyph)
    val sub = if (level > 0) level.toString() else stringResource(Res.string.ds_format_paragraph_glyph)
    val serif = MaterialTheme.typography.bodyLarge
    val sans = MaterialTheme.typography.labelSmall
    FormatToggle(
        checked = active,
        enabled = enabled,
        onClick = onClick,
        contentDescription = stringResource(Res.string.ds_cd_heading_level),
        modifier = Modifier.size(width = 44.dp, height = 38.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontFamily = serif.fontFamily, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)) { append(h) }
                withStyle(
                    SpanStyle(
                        fontFamily = sans.fontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        baselineShift = androidx.compose.ui.text.style.BaselineShift(-0.2f),
                    ),
                ) { append(sub) }
            },
            style = TextStyle(lineHeight = 22.sp),
        )
    }
}

/** `.mk-fb.more`: accent ⋯ pinned right, separated by a `line` border. */
@Composable
private fun MoreButton(active: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(1.dp)
                .height(38.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Spacer(Modifier.width(2.dp))
        FormatToggle(
            checked = active,
            enabled = true,
            onClick = onClick,
            contentDescription = stringResource(Res.string.ds_format_all),
            modifier = Modifier.size(width = 36.dp, height = 38.dp),
            shape = RoundedCornerShape(topEnd = 9.dp, bottomEnd = 9.dp),
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            Icon(MarkyIcons.MoreH, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun FormatToggle(
    checked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(9.dp),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    IconToggleButton(
        checked = checked,
        onCheckedChange = { onClick() },
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        enabled = enabled,
        colors = toggleColors(contentColor),
        shape = shape,
        content = content,
    )
}

@Composable
private fun toggleColors(contentColor: Color): IconToggleButtonColors {
    val scheme = MaterialTheme.colorScheme
    return IconButtonDefaults.iconToggleButtonColors(
        containerColor = Color.Transparent,
        contentColor = contentColor,
        checkedContainerColor = scheme.primaryContainer,
        checkedContentColor = scheme.onPrimaryContainer,
        disabledContainerColor = Color.Transparent,
        disabledContentColor = MarkyTheme.extendedColors.disabledFg,
    )
}

// ---------------------------------------------------------------- previews

@Preview(name = "FormatButton: states")
@Composable
private fun FormatButtonPreview() = MarkyPreview {
    Row {
        FormatButton(MarkdownFormat.Bold, active = false, enabled = true, onClick = {})
        FormatButton(MarkdownFormat.Bold, active = true, enabled = true, onClick = {})
        FormatButton(MarkdownFormat.Bold, active = false, enabled = false, onClick = {})
        FormatButton(MarkdownFormat.Italic, active = false, enabled = true, onClick = {})
        FormatButton(MarkdownFormat.Comment, active = false, enabled = true, onClick = {})
        FormatButton(MarkdownFormat.Bullets, active = true, enabled = true, onClick = {})
        FormatButton(MarkdownFormat.Link, active = false, enabled = false, onClick = {})
    }
}

@Preview(name = "Toolbar: cursor inside bold, H2", widthDp = 340)
@Composable
private fun FormatToolbarBoldPreview() = MarkyPreview {
    FormatToolbar(FormatState(headingLevel = 2, active = setOf(MarkdownFormat.Bold)), {}, {}, {})
}

@Preview(name = "Toolbar: in code block", widthDp = 340)
@Composable
private fun FormatToolbarCodePreview() = MarkyPreview {
    FormatToolbar(FormatState(inCodeBlock = true, active = setOf(MarkdownFormat.Code)), {}, {}, {})
}

@Preview(name = "Toolbar: dark", widthDp = 340)
@Composable
private fun FormatToolbarDarkPreview() = MarkyPreview(darkTheme = true) {
    FormatToolbar(FormatState(active = setOf(MarkdownFormat.Bold)), {}, {}, {})
    FormatToolbar(FormatState(inCodeBlock = true), {}, {}, {})
}
