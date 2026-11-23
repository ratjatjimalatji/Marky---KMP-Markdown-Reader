package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.icons.MarkyIcons
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyIconSize
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme

enum class ButtonVariant {
    /** One per surface, for the primary action. */
    Filled,

    /** Secondary action (iOS sheet Cancel, Try again). */
    Tonal,

    /** Secondary action (Android sheet Cancel). */
    Outlined,

    /** Inside dialogs and cards. */
    Text,

    /** Irreversible actions. */
    Destructive,

    /** `.mk-link` in app.css: iOS Cancel / Done (16sp, regular). */
    Link,

    /** `.mk-link.sm` in app.css: section-header actions such as Clear. */
    LinkSmall,
}

/**
 * The main action button (`.mk-btn`). Wraps the M3 button matching [variant].
 *
 * Height 44dp on iOS / 40dp on Android (48dp touch target from M3). Radius `radius.md` on iOS, a
 * full pill on Android. Disabled uses `disabled-bg` / `disabled-fg`. [loading] keeps the colours,
 * shows a spinner and ignores clicks.
 */
@Composable
fun MarkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Filled,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val ios = MarkyTheme.platform == MarkyPlatform.Ios
    val isLink = variant == ButtonVariant.Link || variant == ButtonVariant.LinkSmall
    val shape = if (ios) MaterialTheme.shapes.medium else CircleShape
    val colors = buttonColors(variant)
    val padding = when {
        isLink -> PaddingValues(horizontal = MarkySpacing.xs, vertical = 6.dp)
        variant == ButtonVariant.Text -> PaddingValues(horizontal = MarkySpacing.md)
        ios -> PaddingValues(horizontal = MarkySpacing.xl)
        else -> PaddingValues(horizontal = MarkySpacing.xxl)
    }
    val sized = if (isLink) modifier else modifier.height(if (ios) IosHeight else AndroidHeight)
    val click = { if (!loading) onClick() }
    val content: @Composable () -> Unit = {
        ButtonContent(text = text, style = buttonTextStyle(variant, ios), loading = loading, icon = leadingIcon)
    }

    when (variant) {
        ButtonVariant.Filled, ButtonVariant.Destructive ->
            Button(click, sized, enabled, shape, colors, contentPadding = padding) { content() }

        ButtonVariant.Tonal ->
            FilledTonalButton(click, sized, enabled, shape, colors, contentPadding = padding) { content() }

        ButtonVariant.Outlined -> OutlinedButton(
            onClick = click,
            modifier = sized,
            enabled = enabled,
            shape = shape,
            colors = colors,
            border = if (enabled) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
            contentPadding = padding,
        ) { content() }

        ButtonVariant.Text, ButtonVariant.Link, ButtonVariant.LinkSmall ->
            TextButton(click, sized, enabled, shape, colors, contentPadding = padding) { content() }
    }
}

@Composable
private fun ButtonContent(text: String, style: TextStyle, loading: Boolean, icon: ImageVector?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        when {
            loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(MarkySpacing.sm))
            }
            icon != null -> {
                Icon(icon, contentDescription = null, modifier = Modifier.size(MarkyIconSize.sm))
                Spacer(Modifier.width(MarkySpacing.sm))
            }
        }
        Text(text = text, style = style, maxLines = 1)
    }
}

@Composable
private fun buttonColors(variant: ButtonVariant): ButtonColors {
    val scheme = MaterialTheme.colorScheme
    val disabledFg = MarkyTheme.extendedColors.disabledFg
    val disabledBg = MarkyTheme.extendedColors.disabledBg
    return when (variant) {
        ButtonVariant.Filled -> ButtonDefaults.buttonColors(
            containerColor = scheme.primary,
            contentColor = scheme.onPrimary,
            disabledContainerColor = disabledBg,
            disabledContentColor = disabledFg,
        )
        ButtonVariant.Tonal -> ButtonDefaults.filledTonalButtonColors(
            containerColor = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
            disabledContainerColor = disabledBg,
            disabledContentColor = disabledFg,
        )
        ButtonVariant.Outlined -> ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = scheme.primary,
            disabledContainerColor = disabledBg,
            disabledContentColor = disabledFg,
        )
        ButtonVariant.Destructive -> ButtonDefaults.buttonColors(
            containerColor = scheme.error,
            contentColor = scheme.onError,
            disabledContainerColor = disabledBg,
            disabledContentColor = disabledFg,
        )
        ButtonVariant.Text, ButtonVariant.Link, ButtonVariant.LinkSmall -> ButtonDefaults.textButtonColors(
            contentColor = scheme.primary,
            disabledContentColor = disabledFg,
        )
    }
}

@Composable
private fun buttonTextStyle(variant: ButtonVariant, ios: Boolean): TextStyle {
    val type = MaterialTheme.typography
    return when (variant) {
        // .mk-link: 16px, regular, sans.
        ButtonVariant.Link -> type.bodyMedium.copy(fontSize = 16.sp, lineHeight = 22.sp)
        // .mk-link.sm: 13px / 500 = labelMedium.
        ButtonVariant.LinkSmall -> type.labelMedium
        // iOS: labelLarge (15/600). Android (.android .mk-btn): 14px / 500 / .01em tracking.
        else -> if (ios) type.labelLarge else type.labelLarge.copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.01.em,
        )
    }
}

private val IosHeight = 44.dp
private val AndroidHeight = 40.dp

// ---------------------------------------------------------------- previews

@Composable
private fun AllVariants(enabled: Boolean = true, loading: Boolean = false, icon: ImageVector? = null) {
    ButtonVariant.entries.forEach { variant ->
        MarkyButton(
            text = variant.name,
            onClick = {},
            variant = variant,
            enabled = enabled,
            loading = loading,
            leadingIcon = icon,
        )
    }
}

@Preview(name = "Enabled")
@Composable
private fun MarkyButtonEnabledPreview() = MarkyPreview { AllVariants() }

@Preview(name = "Disabled")
@Composable
private fun MarkyButtonDisabledPreview() = MarkyPreview { AllVariants(enabled = false) }

@Preview(name = "Loading")
@Composable
private fun MarkyButtonLoadingPreview() = MarkyPreview { AllVariants(loading = true) }

@Preview(name = "Leading icon")
@Composable
private fun MarkyButtonIconPreview() = MarkyPreview {
    MarkyButton(text = "Export", onClick = {}, leadingIcon = MarkyIcons.Download)
    MarkyButton(text = "Try again", onClick = {}, variant = ButtonVariant.Tonal, leadingIcon = MarkyIcons.Refresh)
}

@Preview(name = "Dark")
@Composable
private fun MarkyButtonDarkPreview() = MarkyPreview(darkTheme = true) {
    AllVariants()
    AllVariants(enabled = false)
}
