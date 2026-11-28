package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.modifiers.clickableWithoutRipple
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews
import com.pgdiscovery.marketplace.core.ui.validation.validationErrorAttention

/**
 * Shared text field matching Figma Input / Text (Login node 27:1866).
 *
 * States: default (subtle fill), focused (card fill + 2dp focus border),
 * error (error container + error border + supporting message).
 *
 * Optional [supportingText] shows under the field when there is no error
 * (e.g. format examples). Error message replaces it while [isError] is true.
 *
 * When [isPassword] is true, masking and an eye-toggle trailing icon are handled
 * internally. A custom [trailingIcon] still takes precedence when provided.
 * Password input also strips all whitespace on change so ViewModels/API callers
 * receive a clean value without per-screen trim logic.
 *
 * For select/dropdown fields, pass [readOnly] = true with [onClick] and a [trailingIcon].
 * For multi-line areas, set [singleLine] = false and optionally [minHeight] / [minLines].
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    textFieldModifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    supportingText: String? = null,
    supportingTextColor: androidx.compose.ui.graphics.Color? = null,
    showValidCheck: Boolean = false,
    validCheckColor: androidx.compose.ui.graphics.Color? = null,
    isPassword: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    minHeight: Dp? = null,
    /** White fill + default border (for fields inside expandable cards). */
    elevated: Boolean = false,
    /**
     * Autofill [ContentType] for password managers (e.g. Google).
     * Set on login/credential fields so the system can offer save and fill.
     */
    contentType: ContentType? = null,
    onClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val focused by interactionSource.collectIsFocusedAsState()
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors
    val shape = MaterialTheme.shapes.medium
    val isMultiline = !singleLine

    val resolvedVisualTransformation = when {
        isPassword && !passwordVisible -> PasswordVisualTransformation()
        isPassword -> VisualTransformation.None
        else -> visualTransformation
    }

    val resolvedOnValueChange: (String) -> Unit = remember(isPassword, onValueChange) {
        if (isPassword) {
            { incoming -> onValueChange(incoming.filterNot { it.isWhitespace() }) }
        } else {
            onValueChange
        }
    }

    val labelColor = when {
        !enabled -> colors.textTertiary
        isError -> MaterialTheme.colorScheme.error
        else -> colors.textSecondary
    }
    val fieldBackground = when {
        !enabled -> MaterialTheme.colorScheme.surfaceContainerHigh
        isError -> MaterialTheme.colorScheme.errorContainer
        elevated -> MaterialTheme.colorScheme.surface
        focused && !readOnly -> MaterialTheme.colorScheme.surface
        else -> colors.surfaceSubtle
    }
    val borderModifier = when {
        !enabled -> Modifier.border(
            width = 1.dp,
            color = colors.borderDefault,
            shape = shape,
        )
        isError -> Modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.error,
            shape = shape,
        )
        focused && !readOnly -> Modifier.border(
            width = 2.dp,
            color = colors.borderFocus,
            shape = shape,
        )
        elevated -> Modifier.border(
            width = 1.dp,
            color = colors.borderDefault,
            shape = shape,
        )
        else -> Modifier
    }
    val textColor = when {
        !enabled && value.isNotEmpty() -> colors.textSecondary
        value.isEmpty() && !focused -> colors.textTertiary
        else -> colors.textPrimary
    }
    val fieldHeightModifier = when {
        minHeight != null -> Modifier.height(minHeight)
        isMultiline -> Modifier.height(spacing.xxxl + spacing.xl + spacing.md)
        else -> Modifier.heightIn(min = spacing.xl + spacing.md + spacing.xxs)
    }
    val clickModifier = if (onClick != null) {
        Modifier.clickableWithoutRipple(enabled = enabled, onClick = onClick)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .validationErrorAttention(
                isError = isError,
                errorKey = errorMessage,
            ),
        verticalArrangement = Arrangement.spacedBy(spacing.xxs + spacing.xs),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
        )
        BasicTextField(
            value = value,
            onValueChange = resolvedOnValueChange,
            modifier = textFieldModifier
                .fillMaxWidth()
                .then(clickModifier)
                .semantics {
                    contentDescription = label
                    if (contentType != null) {
                        this.contentType = contentType
                    }
                },
            enabled = enabled && !readOnly,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = if (isMultiline) minLines.coerceAtLeast(3) else 1,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            visualTransformation = resolvedVisualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(fieldHeightModifier)
                        .background(color = fieldBackground, shape = shape)
                        .then(borderModifier)
                        .padding(horizontal = spacing.md, vertical = spacing.md - spacing.xxs),
                    verticalAlignment = if (isMultiline) Alignment.Top else Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (leadingIcon != null) {
                        leadingIcon()
                        Spacer(modifier = Modifier.width(spacing.xs + spacing.xxs))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                color = if (focused) colors.textPrimary else if (!enabled) colors.textDisabled else colors.textTertiary,
                            )
                        }
                        innerTextField()
                    }
                    when {
                        trailingIcon != null -> trailingIcon()
                        isPassword -> {
                            AppPasswordVisibilityToggle(
                                visible = passwordVisible,
                                onToggle = { passwordVisible = !passwordVisible },
                                contentDescription = stringResource(
                                    if (passwordVisible) {
                                        R.string.login_hide_password
                                    } else {
                                        R.string.login_show_password
                                    },
                                ),
                            )
                        }
                        showValidCheck -> {
                            Image(
                                painter = painterResource(R.drawable.ic_check_brand),
                                contentDescription = null,
                                colorFilter = validCheckColor?.let { ColorFilter.tint(it) },
                                modifier = Modifier.size(spacing.md),
                            )
                        }
                    }
                }
            },
        )
        when {
            isError && !errorMessage.isNullOrBlank() -> {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            !supportingText.isNullOrBlank() -> {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = supportingTextColor ?: colors.textTertiary,
                )
            }
        }
    }
}

/**
 * Trailing eye icon for password fields. Sized to the icon asset only so it does
 * not change the text field's height or width (no IconButton min touch target).
 */
@Composable
fun AppPasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val icon: ImageVector =
        if (visible) Icons.Default.VisibilityOff
        else Icons.Default.Visibility
    Image(
        imageVector = icon,
        contentDescription = contentDescription,
        modifier = modifier
            .size(MaterialTheme.spacing.md+MaterialTheme.spacing.xxs)
            .clickableWithoutRipple(onClick = onToggle),
        colorFilter = ColorFilter.tint(MaterialTheme.appColors.textTertiary),
    )
}

@AppComponentPreviews
@Composable
private fun AppTextFieldDefaultPreview() {
    AppBasePreview {
        AppTextField(
            value = "",
            onValueChange = {},
            label = "Mobile Number",
            placeholder = "Enter your mobile number",
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppTextFieldPasswordPreview() {
    AppBasePreview {
        AppTextField(
            value = "secret",
            onValueChange = {},
            label = "Password",
            placeholder = "Enter password",
            isPassword = true,
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppTextFieldErrorPreview() {
    AppBasePreview {
        AppTextField(
            value = "••••••••",
            onValueChange = {},
            label = "Password",
            isPassword = true,
            isError = true,
            errorMessage = "Incorrect mobile number or password.",
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppTextFieldDisabledPreview() {
    AppBasePreview {
        AppTextField(
            value = "9876543210",
            onValueChange = {},
            label = "Reference Contact Number",
            enabled = false,
            elevated = true,
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}
