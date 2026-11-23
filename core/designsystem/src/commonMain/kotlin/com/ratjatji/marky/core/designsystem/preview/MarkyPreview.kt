package com.ratjatji.marky.core.designsystem.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme

/**
 * Preview scaffold: renders [content] once per platform look (iOS, then Android) on the paper
 * background, so every preview shows both design variants. Preview-only; labels are tooling text.
 */
@Composable
internal fun MarkyPreview(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    Column {
        MarkyPlatform.entries.forEach { platform ->
            MarkyTheme(darkTheme = darkTheme, platform = platform) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column(
                        modifier = Modifier.padding(MarkySpacing.md),
                        verticalArrangement = Arrangement.spacedBy(MarkySpacing.sm),
                    ) {
                        Text(
                            text = platform.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        content()
                    }
                }
            }
        }
    }
}
