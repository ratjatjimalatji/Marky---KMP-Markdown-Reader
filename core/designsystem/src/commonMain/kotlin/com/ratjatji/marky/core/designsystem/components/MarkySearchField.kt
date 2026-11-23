package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.generated.resources.Res
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cancel
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_clear_search
import com.ratjatji.marky.core.designsystem.generated.resources.ds_cd_close_search
import com.ratjatji.marky.core.designsystem.generated.resources.ds_search_placeholder_android
import com.ratjatji.marky.core.designsystem.generated.resources.ds_search_placeholder_ios
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Search input (`.mk-search`). Wraps M3 `SearchBarDefaults.InputField` in a `surface-2` M3
 * `Surface`. The full M3 `SearchBar` isn't used because its collapsed form suppresses the
 * keyboard and its expanded form takes over the window; Marky's search screen owns its layout.
 *
 * - **Idle** (`active = false`): tapping focuses the field and calls `onActiveChange(true)`.
 * - **Active**: iOS shows a Cancel link beside the field; Android swaps the search icon for a
 *   back arrow and draws a 2dp accent ring. Both show a clear button once [query] isn't empty.
 *   Cancel / back call `onActiveChange(false)`.
 *
 * iOS: 38dp, 11dp radius, 18dp icon, 16sp. Android: 54dp pill, 22dp icon, 15.5sp. The Android
 * avatar from the designs is omitted: Marky has no accounts.
 *
 * @param placeholder defaults to the platform copy ("Search" on iOS, "Search notes" on Android).
 * @param trailingActions icon buttons shown inside the field while it is idle (Android notes list:
 *   Import and Settings). They stay usable when [enabled] is false; only the search part dims.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String? = null,
    onSearch: (String) -> Unit = {},
    trailingActions: (@Composable () -> Unit)? = null,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val scheme = MaterialTheme.colorScheme
    val hint = placeholder ?: stringResource(
        if (ios) Res.string.ds_search_placeholder_ios else Res.string.ds_search_placeholder_android,
    )
    val textStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = if (ios) 16.sp else 15.5.sp,
        color = scheme.onSurface,
    )
    val iconSize = if (ios) MarkyIconSize.sm else MarkyIconSize.md
    // With trailing actions, only the search part dims when disabled (`.mk-search-hit:disabled`).
    val dim = if (!enabled && trailingActions != null) DisabledAlpha else 1f

    Row(
        modifier = modifier.fillMaxWidth().alpha(if (enabled || trailingActions != null) 1f else DisabledAlpha),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MarkySpacing.sm),
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(if (ios) 38.dp else 54.dp),
            shape = if (ios) RoundedCornerShape(11.dp) else CircleShape,
            color = scheme.surfaceVariant,
            border = if (active && !ios) BorderStroke(2.dp, scheme.primary) else null,
        ) {
            CompositionLocalProvider(LocalTextStyle provides textStyle) {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    expanded = active,
                    onExpandedChange = onActiveChange,
                    enabled = enabled,
                    placeholder = {
                        Text(hint, Modifier.alpha(dim), style = textStyle, color = scheme.onSurfaceVariant, maxLines = 1)
                    },
                    leadingIcon = {
                        if (active && !ios) {
                            IconButton(onClick = { onActiveChange(false) }) {
                                Icon(
                                    MarkyIcons.ArrowBack,
                                    contentDescription = stringResource(Res.string.ds_cd_close_search),
                                    modifier = Modifier.size(MarkyIconSize.md),
                                )
                            }
                        } else {
                            Icon(MarkyIcons.Search, contentDescription = null, modifier = Modifier.size(iconSize).alpha(dim))
                        }
                    },
                    trailingIcon = if (active && query.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { onQueryChange("") },
                                colors = IconButtonDefaults.iconButtonColors(contentColor = scheme.onSurfaceVariant),
                            ) {
                                Icon(
                                    MarkyIcons.XCircle,
                                    contentDescription = stringResource(Res.string.ds_cd_clear_search),
                                    modifier = Modifier.size(MarkyIconSize.sm),
                                )
                            }
                        }
                    } else if (!active && trailingActions != null) {
                        trailingActions
                    } else {
                        null
                    },
                    colors = SearchBarDefaults.inputFieldColors(
                        focusedTextColor = scheme.onSurface,
                        unfocusedTextColor = scheme.onSurface,
                        disabledTextColor = scheme.onSurfaceVariant,
                        cursorColor = scheme.primary,
                        focusedLeadingIconColor = scheme.onSurfaceVariant,
                        unfocusedLeadingIconColor = scheme.onSurfaceVariant,
                        disabledLeadingIconColor = scheme.onSurfaceVariant,
                        focusedPlaceholderColor = scheme.onSurfaceVariant,
                        unfocusedPlaceholderColor = scheme.onSurfaceVariant,
                        disabledPlaceholderColor = scheme.onSurfaceVariant,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedTrailingIconColor = scheme.onSurfaceVariant,
                        unfocusedTrailingIconColor = scheme.onSurfaceVariant,
                        disabledTrailingIconColor = scheme.onSurfaceVariant,
                    ),
                )
            }
        }
        if (active && ios) {
            MarkyButton(
                text = stringResource(Res.string.ds_cancel),
                onClick = { onActiveChange(false) },
                variant = ButtonVariant.Link,
            )
        }
    }
}

private const val DisabledAlpha = 0.5f

@Preview(name = "Idle")
@Composable
private fun SearchIdlePreview() = MarkyPreview {
    MarkySearchField(query = "", onQueryChange = {}, active = false, onActiveChange = {})
}

@Preview(name = "Active, empty")
@Composable
private fun SearchActiveEmptyPreview() = MarkyPreview {
    MarkySearchField(query = "", onQueryChange = {}, active = true, onActiveChange = {})
}

@Preview(name = "Active with query")
@Composable
private fun SearchActiveQueryPreview() = MarkyPreview {
    MarkySearchField(query = "river", onQueryChange = {}, active = true, onActiveChange = {})
}

@Preview(name = "Disabled (empty library)")
@Composable
private fun SearchDisabledPreview() = MarkyPreview {
    MarkySearchField(query = "", onQueryChange = {}, active = false, onActiveChange = {}, enabled = false)
}

@Preview(name = "Dark")
@Composable
private fun SearchDarkPreview() = MarkyPreview(darkTheme = true) {
    MarkySearchField(query = "", onQueryChange = {}, active = false, onActiveChange = {})
    MarkySearchField(query = "river", onQueryChange = {}, active = true, onActiveChange = {})
}
