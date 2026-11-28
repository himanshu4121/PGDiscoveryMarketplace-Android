package com.pgdiscovery.marketplace.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.CollectEffect
import com.pgdiscovery.marketplace.core.base.collectUi
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.adaptive.PortraitContainer
import com.pgdiscovery.marketplace.core.ui.adaptive.rememberWindowSizeInfo
import com.pgdiscovery.marketplace.core.ui.background.LoginBrandedSurface
import com.pgdiscovery.marketplace.core.ui.components.AppPrimaryButton
import com.pgdiscovery.marketplace.core.ui.components.AppTextButton
import com.pgdiscovery.marketplace.core.ui.components.AppTextField
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.core.ui.validation.LocalValidationAttempt

@Composable
fun OwnerSignupScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit,
    viewModel: OwnerSignupViewModel = hiltViewModel(),
) {
    val state by viewModel.collectUi()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            OwnerSignupEffect.NavigateToLogin -> onNavigateToLogin()
            OwnerSignupEffect.NavigateToMain -> onNavigateToMain()
        }
    }

    OwnerSignupContent(
        state = state,
        onEvent = viewModel::onEvent,
    )
}

@Composable
fun OwnerSignupContent(
    state: OwnerSignupState,
    onEvent: (OwnerSignupEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    val window = rememberWindowSizeInfo()

    LoginBrandedSurface {
        if (window.isFoldableOrTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                OwnerSignupHeroPanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                )
                PortraitContainer(modifier = Modifier.weight(1f)) {
                    OwnerSignupForm(
                        state = state,
                        onEvent = onEvent,
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    )
                }
            }
        } else {
            PortraitContainer {
                OwnerSignupForm(
                    state = state,
                    onEvent = onEvent,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                )
            }
        }
    }
}

@Composable
private fun OwnerSignupHeroPanel(modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primary)
            .padding(spacing.xl),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        BrandMarkRow(onPrimary = true)
        Column {
            Text(
                text = stringResource(R.string.owner_signup_hero_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Text(
                text = stringResource(R.string.owner_signup_hero_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.appColors.textTertiary,
                modifier = Modifier.padding(top = spacing.md),
            )
            Spacer(modifier = Modifier.height(spacing.xl))
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
                HeroStat(stringResource(R.string.owner_signup_stat_owners_value), stringResource(R.string.owner_signup_stat_owners_label))
                HeroStat(stringResource(R.string.owner_signup_stat_leads_value), stringResource(R.string.owner_signup_stat_leads_label))
            }
        }
        Text(
            text = stringResource(R.string.owner_signup_copyright),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.appColors.textTertiary,
        )
    }
}

@Composable
private fun HeroStat(value: String, label: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.appColors.textTertiary,
            modifier = Modifier.padding(top = MaterialTheme.spacing.xs),
        )
    }
}

@Composable
private fun OwnerSignupForm(
    state: OwnerSignupState,
    onEvent: (OwnerSignupEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    CompositionLocalProvider(LocalValidationAttempt provides state.validationAttempt) {
        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.md, vertical = spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandMarkRow()
            Text(
                text = stringResource(R.string.owner_signup_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.appColors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.owner_signup_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.appColors.textSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = spacing.xs, bottom = spacing.lg),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.extraLarge)
                    .border(1.dp, MaterialTheme.appColors.borderDefault, MaterialTheme.shapes.extraLarge)
                    .padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                if (state.emailSent) {
                    EmailSentContent(
                        email = state.email,
                        onBackToLogin = { onEvent(OwnerSignupEvent.NavigateToLogin) },
                    )
                } else {
                    AppTextField(
                        value = state.name,
                        onValueChange = { onEvent(OwnerSignupEvent.NameChanged(it)) },
                        label = stringResource(R.string.owner_signup_name_label),
                        placeholder = stringResource(R.string.owner_signup_name_placeholder),
                        isError = state.nameError != null,
                        errorMessage = state.nameError?.asString(),
                        enabled = !state.isLoading,
                        elevated = true,
                    )
                    AppTextField(
                        value = state.business,
                        onValueChange = { onEvent(OwnerSignupEvent.BusinessChanged(it)) },
                        label = stringResource(R.string.owner_signup_business_label),
                        placeholder = stringResource(R.string.owner_signup_business_placeholder),
                        enabled = !state.isLoading,
                        elevated = true,
                    )
                    AppTextField(
                        value = state.email,
                        onValueChange = { onEvent(OwnerSignupEvent.EmailChanged(it)) },
                        label = stringResource(R.string.owner_signup_email_label),
                        placeholder = stringResource(R.string.login_email_placeholder),
                        isError = state.emailError != null,
                        errorMessage = state.emailError?.asString(),
                        enabled = !state.isLoading,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        contentType = ContentType.EmailAddress,
                        elevated = true,
                    )
                    AppTextField(
                        value = state.phone,
                        onValueChange = { onEvent(OwnerSignupEvent.PhoneChanged(it)) },
                        label = stringResource(R.string.owner_signup_phone_label),
                        placeholder = stringResource(R.string.owner_signup_phone_placeholder),
                        supportingText = stringResource(R.string.owner_signup_phone_hint),
                        isError = state.phoneError != null,
                        errorMessage = state.phoneError?.asString(),
                        enabled = !state.isLoading,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        contentType = ContentType.PhoneNumberNational,
                        elevated = true,
                    )
                    AppTextField(
                        value = state.password,
                        onValueChange = { onEvent(OwnerSignupEvent.PasswordChanged(it)) },
                        label = stringResource(R.string.owner_signup_password_label),
                        placeholder = stringResource(R.string.owner_signup_password_placeholder),
                        isPassword = true,
                        isError = state.passwordError != null,
                        errorMessage = state.passwordError?.asString(),
                        enabled = !state.isLoading,
                        contentType = ContentType.NewPassword,
                        elevated = true,
                    )
                    AppTextField(
                        value = state.confirmPassword,
                        onValueChange = { onEvent(OwnerSignupEvent.ConfirmPasswordChanged(it)) },
                        label = stringResource(R.string.owner_signup_confirm_password_label),
                        placeholder = stringResource(R.string.owner_signup_confirm_password_placeholder),
                        isPassword = true,
                        isError = state.confirmPasswordError != null,
                        errorMessage = state.confirmPasswordError?.asString(),
                        enabled = !state.isLoading,
                        contentType = ContentType.NewPassword,
                        elevated = true,
                    )
                    AppPrimaryButton(
                        text = stringResource(R.string.owner_signup_submit),
                        onClick = { onEvent(OwnerSignupEvent.Submit) },
                        loading = state.isLoading,
                    )
                }
            }

            if (!state.emailSent) {
                Spacer(modifier = Modifier.height(spacing.md))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(R.string.owner_signup_have_account),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.appColors.textSecondary,
                    )
                    AppTextButton(
                        text = stringResource(R.string.owner_signup_sign_in),
                        onClick = { onEvent(OwnerSignupEvent.NavigateToLogin) },
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmailSentContent(
    email: String,
    onBackToLogin: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(MaterialTheme.appColors.successContainer, MaterialTheme.shapes.extraLarge),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check_brand),
                contentDescription = null,
                tint = MaterialTheme.appColors.success,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = stringResource(R.string.owner_signup_verify_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.appColors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.owner_signup_verify_message, email),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.appColors.textSecondary,
            textAlign = TextAlign.Center,
        )
        AppPrimaryButton(
            text = stringResource(R.string.owner_signup_back_to_sign_in),
            onClick = onBackToLogin,
        )
    }
}

@AppScreenPreviews
@Composable
private fun OwnerSignupPreview() {
    AppBasePreview {
        OwnerSignupContent(state = OwnerSignupState(), onEvent = {})
    }
}
