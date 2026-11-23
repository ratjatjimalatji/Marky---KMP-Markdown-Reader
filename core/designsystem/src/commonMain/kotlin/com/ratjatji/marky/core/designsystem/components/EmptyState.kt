package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyRadii
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing

/**
 * Full-area message (`.mk-empty`): a 92dp `surface-2` tile with the icon in `accent` (or `danger`
 * when [isError]), a serif title, a short explanation, and at most one [action] (a [MarkyButton]).
 *
 * *Fallback* to a raw `Column`: M3 has no empty-state component.
 *
 * @param compact the `.small` variant: less top padding, used inside an already-populated screen.
 */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    compact: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = MarkySpacing.xxxl, end = MarkySpacing.xxxl, top = if (compact) 36.dp else 56.dp, bottom = MarkySpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MarkySpacing.sm),
    ) {
        Surface(
            modifier = Modifier.padding(bottom = MarkySpacing.sm),
            shape = RoundedCornerShape(MarkyRadii.xxl),
            color = scheme.surfaceVariant,
            contentColor = if (isError) scheme.error else scheme.primary,
        ) {
            Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(42.dp))
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 27.5.sp),
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            modifier = Modifier.widthIn(max = 250.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp, lineHeight = 19.sp),
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(MarkySpacing.md))
            action()
        }
    }
}

// ---------------------------------------------------------------- previews

@Preview(name = "No notes", widthDp = 340)
@Composable
private fun EmptyNoNotesPreview() = MarkyPreview {
    EmptyState(
        icon = MarkyIcons.Notebook,
        title = "No notes yet",
        message = "Write your first note. You don’t need to know markdown.",
        action = { MarkyButton("New note", onClick = {}, leadingIcon = MarkyIcons.Edit) },
    )
}

@Preview(name = "No search results", widthDp = 340)
@Composable
private fun EmptyNoResultsPreview() = MarkyPreview {
    EmptyState(
        icon = MarkyIcons.Search,
        title = "No results for “zebra”",
        message = "Check the spelling, or create a new note with this title.",
    )
}

@Preview(name = "Load error", widthDp = 340)
@Composable
private fun EmptyErrorPreview() = MarkyPreview {
    EmptyState(
        icon = MarkyIcons.Alert,
        title = "Couldn’t load your notes",
        message = "Something went wrong while reading notes from storage.",
        action = { MarkyButton("Try again", onClick = {}, variant = ButtonVariant.Tonal, leadingIcon = MarkyIcons.Refresh) },
        isError = true,
    )
}

@Preview(name = "Compact", widthDp = 340)
@Composable
private fun EmptyCompactPreview() = MarkyPreview {
    EmptyState(icon = MarkyIcons.Pin, title = "No pinned notes", message = "Pin a note to keep it at the top.", compact = true)
}

@Preview(name = "Dark", widthDp = 340)
@Composable
private fun EmptyDarkPreview() = MarkyPreview(darkTheme = true) {
    EmptyState(
        icon = MarkyIcons.Notebook,
        title = "No notes yet",
        message = "Write your first note. You don’t need to know markdown.",
        action = { MarkyButton("New note", onClick = {}, leadingIcon = MarkyIcons.Edit) },
    )
}
