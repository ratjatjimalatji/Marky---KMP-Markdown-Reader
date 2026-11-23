package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme
import androidx.compose.material3.FilterChip as M3FilterChip

/**
 * A list filter with an optional count (`.mk-chip`). Wraps M3 `FilterChip`.
 * Android: 32dp, `radius.sm`, leading checkmark when selected. iOS: 30dp pill, no checkmark.
 * Pass `count = null` to hide the count (e.g. while loading).
 */
@Composable
fun FilterChip(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    M3FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium)
                if (count != null) {
                    Text(
                        text = count.toString(),
                        modifier = Modifier.alpha(0.7f),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }
        },
        modifier = modifier.height(if (ios) 30.dp else 32.dp),
        enabled = enabled,
        leadingIcon = if (selected && !ios) {
            { Icon(MarkyIcons.Checkmark, contentDescription = null, modifier = Modifier.size(MarkyIconSize.xs)) }
        } else {
            null
        },
        shape = if (ios) CircleShape else MaterialTheme.shapes.small,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.Transparent,
            labelColor = extended.ink2,
            selectedContainerColor = scheme.primaryContainer,
            selectedLabelColor = scheme.onPrimaryContainer,
            selectedLeadingIconColor = scheme.onPrimaryContainer,
            disabledContainerColor = Color.Transparent,
            disabledLabelColor = extended.disabledFg,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = scheme.outline,
            selectedBorderColor = Color.Transparent,
            disabledBorderColor = extended.disabledBg,
            borderWidth = 1.dp,
            selectedBorderWidth = 0.dp,
        ),
    )
}

@Composable
private fun ChipStates() {
    Row(horizontalArrangement = Arrangement.spacedBy(MarkySpacing.sm)) {
        FilterChip(label = "All", count = 5, selected = true, onClick = {})
        FilterChip(label = "Pinned", count = 1, selected = false, onClick = {})
        FilterChip(label = "Pinned", count = null, selected = false, onClick = {}, enabled = false)
    }
}

@Preview(name = "Selected / unselected / disabled")
@Composable
private fun FilterChipPreview() = MarkyPreview { ChipStates() }

@Preview(name = "Dark")
@Composable
private fun FilterChipDarkPreview() = MarkyPreview(darkTheme = true) { ChipStates() }
