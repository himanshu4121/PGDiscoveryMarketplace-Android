package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Shared cancel-confirmation bottom sheet used across detail screens
 * (Sales Order, Sales Return / Return Stock, Stock Receiving / Receive Stock, etc.).
 *
 * Layout, styling, spacing, reason field, and button interactions stay fixed;
 * screens pass screen-specific [title], [message], labels, and button copy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CancelConfirmationBottomSheet(
    title: String,
    message: String,
    cancellationReason: String,
    cancellationReasonError: String?,
    isCancelling: Boolean,
    reasonLabel: String,
    reasonPlaceholder: String,
    dismissButtonText: String,
    confirmButtonText: String,
    onCancellationReasonChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors

    AppModalBottomSheet(
        title = title,
        onDismissRequest = { if (!isCancelling) onDismiss() },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }

            AppTextField(
                label = reasonLabel,
                value = cancellationReason,
                onValueChange = onCancellationReasonChanged,
                placeholder = reasonPlaceholder,
                isError = cancellationReasonError != null,
                errorMessage = cancellationReasonError,
                enabled = !isCancelling,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppSecondaryButton(
                    text = dismissButtonText,
                    onClick = onDismiss,
                    enabled = !isCancelling,
                    modifier = Modifier.weight(1f),
                )

                AppPrimaryButton(
                    text = confirmButtonText,
                    onClick = onConfirm,
                    enabled = cancellationReason.trim().isNotBlank(),
                    loading = isCancelling,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@AppComponentPreviews
@Composable
private fun CancelConfirmationBottomSheetPreview() {
    AppBasePreview {
        CancelConfirmationBottomSheet(
            title = stringResource(R.string.sales_details_cancel_dialog_title),
            message = stringResource(
                R.string.sales_details_cancel_dialog_message,
                "SO-1024",
            ),
            cancellationReason = "Customer requested cancellation",
            cancellationReasonError = null,
            isCancelling = false,
            reasonLabel = stringResource(R.string.sales_details_cancel_reason_label),
            reasonPlaceholder = stringResource(R.string.sales_details_cancel_reason_placeholder),
            dismissButtonText = stringResource(R.string.sales_details_btn_keep_order),
            confirmButtonText = stringResource(R.string.sales_details_btn_confirm_cancel),
            onCancellationReasonChanged = {},
            onConfirm = {},
            onDismiss = {},
        )
    }
}
