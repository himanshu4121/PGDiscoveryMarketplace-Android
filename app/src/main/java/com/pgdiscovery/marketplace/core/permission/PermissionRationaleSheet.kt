package com.pgdiscovery.marketplace.core.permission

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.components.AppModalBottomSheet
import com.pgdiscovery.marketplace.core.ui.components.AppPrimaryButton
import com.pgdiscovery.marketplace.core.ui.components.AppSecondaryButton
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionRationaleSheet(
    permission: AppPermission,
    isPermanentlyDenied: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors
    val messageRes = if (isPermanentlyDenied) {
        permission.settingsMessageRes
    } else {
        permission.messageRes
    }
    val confirmText = stringResource(
        if (isPermanentlyDenied) {
            R.string.permission_open_settings
        } else {
            R.string.permission_allow
        },
    )

    AppModalBottomSheet(
        title = stringResource(permission.titleRes),
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(spacing.xxl)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = permission.rationaleIcon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(spacing.xl),
                )
            }

            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppSecondaryButton(
                    text = stringResource(R.string.permission_not_now),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                AppPrimaryButton(
                    text = confirmText,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AppPermission.rationaleIcon(): ImageVector = when (this) {
    AppPermission.Notifications -> Icons.Outlined.Notifications
    AppPermission.Camera -> Icons.Outlined.CameraAlt
}

@AppComponentPreviews
@Composable
private fun NotificationPermissionRationalePreview() {
    AppBasePreview {
        PermissionRationaleSheet(
            permission = AppPermission.Notifications,
            isPermanentlyDenied = false,
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@AppComponentPreviews
@Composable
private fun NotificationPermissionSettingsPreview() {
    AppBasePreview {
        PermissionRationaleSheet(
            permission = AppPermission.Notifications,
            isPermanentlyDenied = true,
            onConfirm = {},
            onDismiss = {},
        )
    }
}
