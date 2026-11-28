package com.pgdiscovery.marketplace.feature.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.CollectEffect
import com.pgdiscovery.marketplace.core.base.collectUi
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.components.AppPrimaryButton
import com.pgdiscovery.marketplace.core.ui.components.AppSecondaryButton
import com.pgdiscovery.marketplace.core.ui.components.AppSurfaceCard
import com.pgdiscovery.marketplace.core.ui.components.AppTextButton
import com.pgdiscovery.marketplace.core.ui.components.AppTextField
import com.pgdiscovery.marketplace.core.ui.components.AppTonalButton
import com.pgdiscovery.marketplace.core.ui.components.AppTopBar
import com.pgdiscovery.marketplace.core.ui.components.LanguagePickerSheet
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.core.ui.scaffold.AppScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onOpenSubscription: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.collectUi()
    val context = LocalContext.current

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            ProfileEffect.NavigateToSubscription -> onOpenSubscription()
            ProfileEffect.NavigateLogout -> onLogout()
            is ProfileEffect.ShowMessage -> {
                Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (state.showLanguageSheet) {
        LanguagePickerSheet(
            selectedLanguage = state.language,
            onDismiss = { viewModel.onEvent(ProfileEvent.DismissLanguageSheet) },
            onLanguageSelected = { viewModel.onEvent(ProfileEvent.LanguageSelected(it)) },
        )
    }

    AppScaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.nav_profile),
                onNavigateBack = onBack,
            )
        },
    ) { _, _ ->
        // AppScaffold already applies system/scaffold insets — do not re-apply padding here.
        ProfileContent(
            state = state,
            onEvent = viewModel::onEvent,
        )
    }
}

@Composable
fun ProfileContent(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md)
            .padding(top = spacing.sm, bottom = spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Column {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.appColors.textPrimary,
            )
            Text(
                text = stringResource(R.string.profile_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.appColors.textSecondary,
                modifier = Modifier.padding(top = spacing.xxs),
            )
        }

        ProfileHeaderCard(state = state)

        QuickActionsCard(
            languageLabel = stringResource(state.language.displayNameRes),
            onSubscription = { onEvent(ProfileEvent.OpenSubscription) },
            onLanguage = { onEvent(ProfileEvent.OpenLanguageSheet) },
        )

        PersonalInfoCard(
            state = state,
            onEvent = onEvent,
        )

        NotificationsCard(
            state = state,
            onEvent = onEvent,
        )

        AccountInfoCard(state = state)

        DangerZoneCard(onEvent = onEvent)
    }
}

@Composable
private fun ProfileHeaderCard(state: ProfileState) {
    val spacing = MaterialTheme.spacing
    AppSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials(state.name),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.appColors.textPrimary,
                )
                Text(
                    text = state.email.ifBlank { stringResource(R.string.profile_email_fallback) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.appColors.textSecondary,
                    modifier = Modifier.padding(top = spacing.xxs),
                )
                Row(
                    modifier = Modifier.padding(top = spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    StatusPill(
                        text = stringResource(R.string.profile_badge_owner),
                        background = MaterialTheme.appColors.surfaceTinted,
                        foreground = MaterialTheme.colorScheme.primary,
                    )
                    StatusPill(
                        text = stringResource(R.string.profile_badge_verified),
                        background = MaterialTheme.appColors.successContainer,
                        foreground = MaterialTheme.appColors.success,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsCard(
    languageLabel: String,
    onSubscription: () -> Unit,
    onLanguage: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    AppSurfaceCard {
        Text(
            text = stringResource(R.string.profile_section_shortcuts),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.appColors.textPrimary,
        )
        Spacer(modifier = Modifier.height(spacing.sm))
        ProfileActionRow(
            iconRes = R.drawable.ic_nav_analytics,
            title = stringResource(R.string.nav_subscription),
            subtitle = stringResource(R.string.profile_subscription_subtitle),
            onClick = onSubscription,
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = spacing.sm),
            color = MaterialTheme.appColors.borderSubtle,
        )
        ProfileActionRow(
            iconRes = R.drawable.ic_nav_dashboard,
            title = stringResource(R.string.profile_language),
            subtitle = languageLabel,
            onClick = onLanguage,
        )
    }
}

@Composable
private fun PersonalInfoCard(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    AppSurfaceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.profile_section_personal),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.appColors.textPrimary,
            )
            if (!state.isEditingInfo) {
                AppTextButton(
                    text = stringResource(R.string.profile_edit),
                    onClick = { onEvent(ProfileEvent.StartEditInfo) },
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(modifier = Modifier.height(spacing.sm))
        if (state.isEditingInfo) {
            AppTextField(
                value = state.editName,
                onValueChange = { onEvent(ProfileEvent.NameChanged(it)) },
                label = stringResource(R.string.profile_field_name),
                isError = state.nameError != null,
                errorMessage = state.nameError?.asString(),
                elevated = true,
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            AppTextField(
                value = state.editPhone,
                onValueChange = { onEvent(ProfileEvent.PhoneChanged(it)) },
                label = stringResource(R.string.profile_field_phone),
                isError = state.phoneError != null,
                errorMessage = state.phoneError?.asString(),
                elevated = true,
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            AppTextField(
                value = state.email,
                onValueChange = {},
                label = stringResource(R.string.profile_field_email),
                enabled = false,
                elevated = true,
                supportingText = stringResource(R.string.profile_email_locked_hint),
            )
            Spacer(modifier = Modifier.height(spacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                AppSecondaryButton(
                    text = stringResource(R.string.profile_cancel),
                    onClick = { onEvent(ProfileEvent.CancelEditInfo) },
                    modifier = Modifier.weight(1f),
                )
                AppPrimaryButton(
                    text = stringResource(R.string.profile_save),
                    onClick = { onEvent(ProfileEvent.SaveInfo) },
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            InfoRow(
                label = stringResource(R.string.profile_field_name),
                value = state.name,
            )
            InfoRow(
                label = stringResource(R.string.profile_field_phone),
                value = state.phone,
            )
            InfoRow(
                label = stringResource(R.string.profile_field_email),
                value = state.email.ifBlank { stringResource(R.string.profile_email_fallback) },
            )
        }
    }
}

@Composable
private fun NotificationsCard(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    AppSurfaceCard {
        Text(
            text = stringResource(R.string.profile_section_notifications),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.appColors.textPrimary,
        )
        Text(
            text = stringResource(R.string.profile_notifications_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.appColors.textSecondary,
            modifier = Modifier.padding(top = spacing.xxs, bottom = spacing.sm),
        )
        NotificationToggleRow(
            title = stringResource(R.string.profile_notify_new_leads),
            subtitle = stringResource(R.string.profile_notify_new_leads_desc),
            checked = state.notifyNewLeads,
            onCheckedChange = { onEvent(ProfileEvent.ToggleNewLeads(it)) },
        )
        NotificationToggleRow(
            title = stringResource(R.string.profile_notify_visits),
            subtitle = stringResource(R.string.profile_notify_visits_desc),
            checked = state.notifyVisitRequests,
            onCheckedChange = { onEvent(ProfileEvent.ToggleVisitRequests(it)) },
        )
        NotificationToggleRow(
            title = stringResource(R.string.profile_notify_vacancy),
            subtitle = stringResource(R.string.profile_notify_vacancy_desc),
            checked = state.notifyVacancyReminders,
            onCheckedChange = { onEvent(ProfileEvent.ToggleVacancyReminders(it)) },
        )
        Spacer(modifier = Modifier.height(spacing.sm))
        AppTonalButton(
            text = stringResource(R.string.profile_save_notifications),
            onClick = { onEvent(ProfileEvent.SaveNotifications) },
        )
    }
}

@Composable
private fun AccountInfoCard(state: ProfileState) {
    val spacing = MaterialTheme.spacing
    AppSurfaceCard {
        Text(
            text = stringResource(R.string.profile_section_account),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.appColors.textPrimary,
        )
        Spacer(modifier = Modifier.height(spacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AccountMetaTile(
                label = stringResource(R.string.profile_account_type),
                value = stringResource(R.string.profile_badge_owner),
                modifier = Modifier.weight(1f),
            )
            AccountMetaTile(
                label = stringResource(R.string.profile_account_status),
                value = stringResource(R.string.profile_status_active),
                valueColor = MaterialTheme.appColors.success,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(spacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AccountMetaTile(
                label = stringResource(R.string.profile_member_since),
                value = state.memberSince,
                modifier = Modifier.weight(1f),
            )
            AccountMetaTile(
                label = stringResource(R.string.profile_login_email),
                value = state.email.ifBlank { stringResource(R.string.profile_email_fallback) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DangerZoneCard(onEvent: (ProfileEvent) -> Unit) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                shape = MaterialTheme.shapes.extraLarge,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
                .padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_leads),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.profile_danger_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error,
                )
                Text(
                    text = stringResource(R.string.profile_danger_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
        Column(modifier = Modifier.padding(spacing.md)) {
            Text(
                text = stringResource(R.string.profile_sign_out_title),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.appColors.textPrimary,
            )
            Text(
                text = stringResource(R.string.profile_sign_out_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.appColors.textSecondary,
                modifier = Modifier.padding(top = spacing.xxs, bottom = spacing.sm),
            )
            AppSecondaryButton(
                text = stringResource(R.string.profile_logout),
                onClick = { onEvent(ProfileEvent.Logout) },
            )
            Spacer(modifier = Modifier.height(spacing.md))
            Text(
                text = stringResource(R.string.profile_delete_title),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                text = stringResource(R.string.profile_delete_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.appColors.textSecondary,
                modifier = Modifier.padding(top = spacing.xxs, bottom = spacing.sm),
            )
            AppPrimaryButton(
                text = stringResource(R.string.profile_delete_action),
                onClick = { onEvent(ProfileEvent.DeleteAccount) },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            )
        }
    }
}

@Composable
private fun ProfileActionRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.appColors.surfaceTinted),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.appColors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.appColors.textSecondary,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_nav_visits),
            contentDescription = null,
            tint = MaterialTheme.appColors.textTertiary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.appColors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.appColors.textSecondary,
                modifier = Modifier.padding(top = spacing.xxs),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xs),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.appColors.textTertiary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.appColors.textPrimary,
            modifier = Modifier.padding(top = spacing.xxs),
        )
    }
}

@Composable
private fun AccountMetaTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.appColors.textPrimary,
) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.appColors.surfaceBase)
            .border(1.dp, MaterialTheme.appColors.borderSubtle, MaterialTheme.shapes.medium)
            .padding(spacing.sm + spacing.xs),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.appColors.textSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            modifier = Modifier.padding(top = spacing.xs),
            maxLines = 2,
        )
    }
}

@Composable
private fun StatusPill(
    text: String,
    background: androidx.compose.ui.graphics.Color,
    foreground: androidx.compose.ui.graphics.Color,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = foreground,
        modifier = Modifier
            .background(background, MaterialTheme.shapes.small)
            .padding(
                horizontal = MaterialTheme.spacing.sm,
                vertical = MaterialTheme.spacing.xxs,
            ),
    )
}

private fun initials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "PG"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

@AppScreenPreviews
@Composable
private fun ProfileScreenPreview() {
    AppBasePreview {
        ProfileContent(
            state = ProfileState(
                name = "Ramesh Patel",
                email = "ramesh@pgowner.com",
                phone = "9898765432",
            ),
            onEvent = {},
        )
    }
}
