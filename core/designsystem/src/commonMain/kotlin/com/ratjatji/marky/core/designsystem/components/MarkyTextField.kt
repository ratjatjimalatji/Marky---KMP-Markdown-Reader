package com.ratjatji.marky.core.designsystem.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ratjatji.marky.core.designsystem.preview.MarkyPreview
import com.ratjatji.marky.core.designsystem.theme.MarkyPlatform
import com.ratjatji.marky.core.designsystem.theme.MarkySpacing
import com.ratjatji.marky.core.designsystem.theme.MarkyTheme

/**
 * Single-line outlined input (`.mk-field`), used by the comment composer.
 *
 * Built from M3's outlined text field parts (`OutlinedTextFieldDefaults.DecorationBox` +
 * `Container`) over `BasicTextField`, the M3-sanctioned way to set the design's 10×12dp padding
 * and 1.5dp outline, which `OutlinedTextField` itself fixes at 16dp / 1dp.
 *
 * Radius: 10dp on iOS, `radius.xs` on Android. Input beyond [maxLength] is ignored.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    maxLength: Int = 280,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = MarkyTheme.extendedColors
    val shape = if (MarkyTheme.platform == MarkyPlatform.Ios) RoundedCornerShape(10.dp) else MaterialTheme.shapes.extraSmall
    val interaction = remember { MutableInteractionSource() }
    val textStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 14.5.sp,
        color = if (enabled) scheme.onSurface else extended.disabledFg,
    )
    val colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = scheme.background,
        unfocusedContainerColor = scheme.background,
        errorContainerColor = scheme.background,
        disabledContainerColor = Color.Transparent,
        focusedBorderColor = scheme.primary,
        unfocusedBorderColor = scheme.outline,
        errorBorderColor = scheme.error,
        disabledBorderColor = extended.disabledBg,
        focusedPlaceholderColor = scheme.onSurfaceVariant,
        unfocusedPlaceholderColor = scheme.onSurfaceVariant,
        disabledPlaceholderColor = extended.disabledFg,
        cursorColor = scheme.primary,
        errorCursorColor = scheme.error,
    )

    Column(modifier) {
        BasicTextField(
            value = value,
            onValueChange = { if (it.length <= maxLength) onValueChange(it) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(if (isError) scheme.error else scheme.primary),
            interactionSource = interaction,
            decorationBox = { inner ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = inner,
                    enabled = enabled,
                    singleLine = true,
                    visualTransformation = VisualTransformation.None,
                    interactionSource = interaction,
                    isError = isError,
                    placeholder = { Text(placeholder, style = textStyle) },
                    colors = colors,
                    contentPadding = PaddingValues(horizontal = MarkySpacing.md, vertical = 10.dp),
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interaction,
                            colors = colors,
                            shape = shape,
                            focusedBorderThickness = 1.5.dp,
                            unfocusedBorderThickness = 1.5.dp,
                        )
                    },
                )
            },
        )
        if (supportingText != null) {
            Text(
                text = supportingText,
                modifier = Modifier.padding(top = MarkySpacing.xs),
                style = MarkyTheme.extendedTypography.caption,
                color = if (isError) scheme.error else scheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Empty")
@Composable
private fun TextFieldEmptyPreview() = MarkyPreview {
    MarkyTextField(value = "", onValueChange = {}, placeholder = "Write a comment…")
}

@Preview(name = "Filled")
@Composable
private fun TextFieldFilledPreview() = MarkyPreview {
    MarkyTextField(value = "Foreshadow the dam upstream", onValueChange = {}, placeholder = "Write a comment…")
}

@Preview(name = "Disabled")
@Composable
private fun TextFieldDisabledPreview() = MarkyPreview {
    MarkyTextField(value = "", onValueChange = {}, placeholder = "Write a comment…", enabled = false)
}

@Preview(name = "Error")
@Composable
private fun TextFieldErrorPreview() = MarkyPreview {
    MarkyTextField(
        value = "x".repeat(30),
        onValueChange = {},
        placeholder = "Write a comment…",
        isError = true,
        supportingText = "280 characters max",
    )
}

@Preview(name = "Dark")
@Composable
private fun TextFieldDarkPreview() = MarkyPreview(darkTheme = true) {
    MarkyTextField(value = "", onValueChange = {}, placeholder = "Write a comment…")
    MarkyTextField(value = "Foreshadow the dam upstream", onValueChange = {}, placeholder = "Write a comment…")
}
