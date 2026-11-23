package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_note_title
import com.ratjatji.marky.core.designsystem.generated.resources.ds_untitled
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import org.jetbrains.compose.resources.stringResource

/** Longest title accepted (`maxlength="200"` in the designs). */
const val NoteTitleMaxLength = 200

/**
 * The note's title, edited in place between the top bar and the Edit/Preview switch (`.mk-title`).
 * Borderless serif `headlineMedium` that wraps instead of scrolling; empty shows "Untitled".
 * Return / Next calls [onNext] (move focus to the body). Line breaks are never inserted: pasted
 * newlines become spaces, and input is capped at [NoteTitleMaxLength].
 *
 * *Fallback* to `BasicTextField`: M3 text fields add the container, indicator and padding the
 * design explicitly doesn't have (same reasoning as `MarkdownSource`).
 */
@Composable
fun NoteTitleField(
    title: String,
    onTitleChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onNext: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.headlineMedium.copy(color = scheme.onSurface)
    val description = stringResource(Res.string.ds_cd_note_title)
    BasicTextField(
        value = title,
        onValueChange = { onTitleChange(sanitizeTitle(it)) },
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = MarkySpacing.xxs, bottom = MarkySpacing.sm)
            .semantics { contentDescription = description },
        textStyle = style,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        cursorBrush = SolidColor(scheme.primary),
        decorationBox = { inner ->
            Box {
                if (title.isEmpty()) {
                    Text(stringResource(Res.string.ds_untitled), style = style, color = scheme.onSurfaceVariant)
                }
                inner()
            }
        },
    )
}

/** Newlines (typed or pasted) become spaces; the result is capped at [NoteTitleMaxLength] chars
 * without splitting a surrogate pair. */
internal fun sanitizeTitle(input: String): String {
    val flat = input.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
    if (flat.length <= NoteTitleMaxLength) return flat
    val cut = if (flat[NoteTitleMaxLength - 1].isHighSurrogate()) NoteTitleMaxLength - 1 else NoteTitleMaxLength
    return flat.substring(0, cut)
}

// ---------------------------------------------------------------- previews

@Preview(name = "Filled", widthDp = 340)
@Composable
private fun TitleFilledPreview() = MarkyPreview { NoteTitleField(title = "Book outline", onTitleChange = {}) }

@Preview(name = "Empty: Untitled", widthDp = 340)
@Composable
private fun TitleEmptyPreview() = MarkyPreview { NoteTitleField(title = "", onTitleChange = {}) }

@Preview(name = "Long title wraps", widthDp = 340)
@Composable
private fun TitleLongPreview() = MarkyPreview {
    NoteTitleField(title = "Meeting notes: beta launch sync with design and engineering", onTitleChange = {})
}

@Preview(name = "Dark", widthDp = 340)
@Composable
private fun TitleDarkPreview() = MarkyPreview(darkTheme = true) {
    NoteTitleField(title = "Book outline", onTitleChange = {})
    NoteTitleField(title = "", onTitleChange = {})
}
