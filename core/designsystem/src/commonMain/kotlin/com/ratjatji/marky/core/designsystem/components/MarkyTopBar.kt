package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_import
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_settings
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_back_to_notes
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_export
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_more
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_redo
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_undo
import com.ratjatji.marky.core.designsystem.generated.resources.ds_notes_title
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Top of the notes list, with Import (one `.md` file) and Settings icon buttons.
 *
 * - **iOS:** the "Notes" large title (`displayLarge`) with the two actions on its right, above an
 *   idle [MarkySearchField]. The title uses M3 `TopAppBar` with a title-sized height:
 *   `LargeTopAppBar` adds an empty 64dp row above the title that the designs don't have.
 * - **Android:** the idle M3 search bar is the top bar; the actions sit inside it on the right.
 *
 * Tapping the search field calls [onSearchClick]; the search screen owns the active field.
 * [searchEnabled] is false while loading, on error, or when there are no notes. [importEnabled]
 * is false while loading or on a load error (import stays available for an empty list).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryTopBar(
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    searchEnabled: Boolean = true,
    importEnabled: Boolean = true,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val actions: @Composable () -> Unit = {
        Row {
            HeaderAction(MarkyIcons.Import, stringResource(Res.string.ds_cd_import), onImportClick, importEnabled, ios)
            HeaderAction(MarkyIcons.Settings, stringResource(Res.string.ds_cd_settings), onSettingsClick, true, ios)
        }
    }
    val search: @Composable (Modifier) -> Unit = { fieldModifier ->
        MarkySearchField(
            query = "",
            onQueryChange = {},
            active = false,
            onActiveChange = { if (it) onSearchClick() },
            modifier = fieldModifier,
            enabled = searchEnabled,
            trailingActions = if (ios) null else actions,
        )
    }
    Column(modifier.windowInsetsPadding(WindowInsets.statusBars)) {
        if (ios) {
            TopAppBar(
                title = { Text(stringResource(Res.string.ds_notes_title), style = MaterialTheme.typography.displayLarge) },
                actions = { actions() },
                expandedHeight = 50.dp,
                windowInsets = WindowInsets(0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
            search(Modifier.padding(start = MarkySpacing.lg, end = MarkySpacing.lg, bottom = MarkySpacing.md))
        } else {
            search(Modifier.padding(start = MarkySpacing.lg, end = MarkySpacing.lg, top = MarkySpacing.sm, bottom = MarkySpacing.md))
        }
    }
}

/**
 * Note screen top bar (`.mk-etop`): back, then undo · redo · export · more on the right.
 * iOS shows an accent "‹ Notes" back button and the circled ⋯; Android an arrow and the vertical ⋯.
 * Undo is disabled with no history; redo until something has been undone.
 *
 * Wraps M3 `TopAppBar` at the design's 46dp height. The in-place title from the spec is not part
 * of this bar in the designs (open gap, see AGENTS.md §2).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorTopBar(
    canUndo: Boolean,
    canRedo: Boolean,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExport: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    TopAppBar(
        title = {},
        modifier = modifier,
        navigationIcon = { BackNavigation(onBack) },
        actions = {
            MarkyIconButton(MarkyIcons.Undo, stringResource(Res.string.ds_cd_undo), onUndo, enabled = canUndo)
            MarkyIconButton(MarkyIcons.Redo, stringResource(Res.string.ds_cd_redo), onRedo, enabled = canRedo)
            MarkyIconButton(MarkyIcons.Share, stringResource(Res.string.ds_cd_export), onExport)
            MarkyIconButton(if (ios) MarkyIcons.MoreCircle else MarkyIcons.More, stringResource(Res.string.ds_cd_more), onMore)
        },
        expandedHeight = 46.dp,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = MarkySpacing.sm),
    )
}

/**
 * Back + title bar for secondary screens such as Settings (`.mk-dtop`). iOS: accent "‹ Notes"
 * with a centred `titleSmall` title (M3 `CenterAlignedTopAppBar`); Android: back arrow with a
 * 22sp title on the left (M3 `TopAppBar`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.background,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
    )
    if (MarkyTheme.platform == MarkyPlatform.Ios) {
        CenterAlignedTopAppBar(
            title = { Text(title, style = MaterialTheme.typography.titleSmall) },
            modifier = modifier,
            navigationIcon = { BackNavigation(onBack) },
            expandedHeight = 46.dp,
            colors = colors,
        )
    } else {
        TopAppBar(
            title = {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Normal),
                )
            },
            modifier = modifier,
            navigationIcon = { BackNavigation(onBack) },
            expandedHeight = 56.dp,
            colors = colors,
        )
    }
}

/** iOS: accent chevron + "Notes" text button; Android: back-arrow icon button. */
@Composable
private fun BackNavigation(onBack: () -> Unit) {
    val back = stringResource(Res.string.ds_cd_back_to_notes)
    if (MarkyTheme.platform == MarkyPlatform.Ios) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.semantics { contentDescription = back },
            contentPadding = PaddingValues(start = 0.dp, end = MarkySpacing.sm),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(MarkyIcons.Back, contentDescription = null, modifier = Modifier.size(26.dp))
                Text(
                    stringResource(Res.string.ds_notes_title),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.5.sp, lineHeight = 22.sp),
                )
            }
        }
    } else {
        MarkyIconButton(MarkyIcons.ArrowBack, back, onBack)
    }
}

/** Notes-list header action: accent on iOS (`.mk-ib`), `ink-muted` inside the Android search bar. */
@Composable
private fun HeaderAction(icon: ImageVector, description: String, onClick: () -> Unit, enabled: Boolean, ios: Boolean) {
    val scheme = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = if (ios) scheme.primary else scheme.onSurfaceVariant,
            disabledContentColor = MarkyTheme.extendedColors.disabledFg,
        ),
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(MarkyIconSize.md))
    }
}

// ---------------------------------------------------------------- previews

@Preview(name = "Library", widthDp = 340)
@Composable
private fun LibraryTopBarPreview() = MarkyPreview { LibraryTopBar(onSearchClick = {}, onImportClick = {}, onSettingsClick = {}) }

@Preview(name = "Library: search disabled", widthDp = 340)
@Composable
private fun LibraryTopBarDisabledPreview() = MarkyPreview { LibraryTopBar(onSearchClick = {}, onImportClick = {}, onSettingsClick = {}, searchEnabled = false) }

@Preview(name = "Library: loading (import disabled)", widthDp = 340)
@Composable
private fun LibraryTopBarLoadingPreview() = MarkyPreview {
    LibraryTopBar(onSearchClick = {}, onImportClick = {}, onSettingsClick = {}, searchEnabled = false, importEnabled = false)
}

@Preview(name = "Detail (Settings)", widthDp = 340)
@Composable
private fun DetailTopBarPreview() = MarkyPreview { DetailTopBar(title = "Settings", onBack = {}) }

@Preview(name = "Editor: undo available", widthDp = 340)
@Composable
private fun EditorTopBarUndoPreview() = MarkyPreview {
    EditorTopBar(canUndo = true, canRedo = false, onBack = {}, onUndo = {}, onRedo = {}, onExport = {}, onMore = {})
}

@Preview(name = "Editor: nothing to undo or redo", widthDp = 340)
@Composable
private fun EditorTopBarIdlePreview() = MarkyPreview {
    EditorTopBar(canUndo = false, canRedo = false, onBack = {}, onUndo = {}, onRedo = {}, onExport = {}, onMore = {})
}

@Preview(name = "Dark", widthDp = 340)
@Composable
private fun TopBarsDarkPreview() = MarkyPreview(darkTheme = true) {
    LibraryTopBar(onSearchClick = {}, onImportClick = {}, onSettingsClick = {})
    EditorTopBar(canUndo = true, canRedo = true, onBack = {}, onUndo = {}, onRedo = {}, onExport = {}, onMore = {})
    DetailTopBar(title = "Settings", onBack = {})
}
