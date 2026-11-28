package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Primary filled button matching Figma Button Large (Login 27:1892, View Sales Order 198:4737).
 * Default height = xl + md + xxs (32+16+2 = 50dp).
 */
@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    height: Dp = MaterialTheme.spacing.xl + MaterialTheme.spacing.md + MaterialTheme.spacing.xxs,
    contentPadding: PaddingValues? = null,
    fillMaxWidth: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    val spacing = MaterialTheme.spacing
    Button(
        onClick = onClick,
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height),
        enabled = enabled && !loading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.6f),
            disabledContentColor = contentColor,
        ),
        contentPadding = contentPadding ?: PaddingValues(
            horizontal = spacing.lg,
            vertical = spacing.md - spacing.xxs,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.lg),
                color = contentColor,
                strokeWidth = 2.dp,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(spacing.xs))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Outlined secondary button matching Figma Cancel on Forgot Password sheet
 * and Download PDF / Share on WhatsApp actions (Figma node 200:3168).
 */
@Composable
fun AppSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    height: Dp = MaterialTheme.spacing.xl + MaterialTheme.spacing.md + MaterialTheme.spacing.xxs,
    contentPadding: PaddingValues? = null,
    fillMaxWidth: Boolean = true,
) {
    val spacing = MaterialTheme.spacing
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height),
        enabled = enabled && !loading,
        shape = shape,
        border = BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
        ),
        contentPadding = contentPadding ?: PaddingValues(
            horizontal = spacing.lg,
            vertical = spacing.md - spacing.xxs,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.md),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.dp,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(spacing.xs+spacing.sm))
                }
                val mulishBoldFontFamily = FontFamily(
                    Font(R.font.mulish_bold),
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = mulishBoldFontFamily),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Tonal / subtle secondary button matching Figma surface subtle styling
 * (e.g. Create Delivery button on Confirmation screen node 198:4749).
 */
@Composable
fun AppTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    height: Dp = MaterialTheme.spacing.xl + MaterialTheme.spacing.md,
    containerColor: Color = MaterialTheme.appColors.surfaceSubtle,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    contentPadding: PaddingValues? = null,
    fillMaxWidth: Boolean = true,
) {
    val spacing = MaterialTheme.spacing
    Button(
        onClick = onClick,
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height),
        enabled = enabled && !loading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = contentPadding ?: PaddingValues(
            horizontal = spacing.md,
            vertical = spacing.sm,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.md),
                color = contentColor,
                strokeWidth = 2.dp,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(spacing.xs))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Text button for footer actions and links (e.g. "Back to Sales" node 198:4758).
 */
@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.appColors.textSecondary,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppPrimaryButtonPreview() {
    AppBasePreview {
        AppPrimaryButton(text = "Sign In", onClick = {})
    }
}

@AppComponentPreviews
@Composable
private fun AppPrimaryButtonLoadingPreview() {
    AppBasePreview {
        AppPrimaryButton(text = "Sign In", onClick = {}, loading = true)
    }
}

@AppComponentPreviews
@Composable
private fun AppSecondaryButtonPreview() {
    AppBasePreview {
        AppSecondaryButton(text = "Cancel", onClick = {})
    }
}

@AppComponentPreviews
@Composable
private fun AppTonalButtonPreview() {
    AppBasePreview {
        AppTonalButton(text = "Create Delivery", onClick = {})
    }
}

@AppComponentPreviews
@Composable
private fun AppTextButtonPreview() {
    AppBasePreview {
        AppTextButton(text = "Back to Sales", onClick = {})
    }
}
