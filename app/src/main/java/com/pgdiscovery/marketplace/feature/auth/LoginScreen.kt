package com.pgdiscovery.marketplace.feature.auth

import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.CollectEffect
import com.pgdiscovery.marketplace.core.base.collectUi
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.adaptive.PortraitContainer
import com.pgdiscovery.marketplace.core.ui.background.LoginBrandedSurface
import com.pgdiscovery.marketplace.core.ui.components.AppPrimaryButton
import com.pgdiscovery.marketplace.core.ui.components.AppTextButton
import com.pgdiscovery.marketplace.core.ui.components.AppTextField
import com.pgdiscovery.marketplace.core.ui.components.AppTonalButton
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppScreenPreviews
import com.pgdiscovery.marketplace.core.ui.validation.LocalValidationAttempt

@Composable
fun LoginScreen(
    onNavigateToMain: () -> Unit,
    onNavigateToOwnerSignup: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.collectUi()
    val context = LocalContext.current

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            LoginEffect.NavigateToMain -> onNavigateToMain()
            LoginEffect.NavigateToOwnerSignup -> onNavigateToOwnerSignup()
            is LoginEffect.ShowMessage -> {
                Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    LoginContent(
        state = state,
        onEvent = viewModel::onEvent,
    )
}

@Composable
fun LoginContent(
    state: LoginState,
    onEvent: (LoginEvent) -> Unit,
) {
    val spacing = MaterialTheme.spacing
    LoginBrandedSurface {
        PortraitContainer {
            CompositionLocalProvider(LocalValidationAttempt provides state.validationAttempt) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.md, vertical = spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BrandMarkRow()
                    Spacer(modifier = Modifier.height(spacing.sm))
                    Text(
                        text = stringResource(R.string.login_title),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.appColors.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.login_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.appColors.textSecondary,
                        modifier = Modifier.padding(top = spacing.xs),
                    )
                    Spacer(modifier = Modifier.height(spacing.lg))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.extraLarge,
                            )
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.appColors.borderDefault,
                                shape = MaterialTheme.shapes.extraLarge,
                            )
                            .padding(spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        DemoCredentialsBanner(onFillOwner = { onEvent(LoginEvent.FillDemoOwner) })

                        AppTextField(
                            value = state.email,
                            onValueChange = { onEvent(LoginEvent.EmailChanged(it)) },
                            label = stringResource(R.string.login_email_label),
                            placeholder = stringResource(R.string.login_email_placeholder),
                            enabled = !state.isLoading,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            contentType = ContentType.EmailAddress,
                            elevated = true,
                        )
                        AppTextField(
                            value = state.password,
                            onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                            label = stringResource(R.string.login_password_label),
                            placeholder = stringResource(R.string.login_password_placeholder),
                            isPassword = true,
                            enabled = !state.isLoading,
                            contentType = ContentType.Password,
                            elevated = true,
                        )

                        state.formError?.let { error ->
                            Text(
                                text = error.asString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = MaterialTheme.shapes.medium,
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                                        shape = MaterialTheme.shapes.medium,
                                    )
                                    .padding(
                                        horizontal = spacing.sm + spacing.xs,
                                        vertical = spacing.sm,
                                    ),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            AppTextButton(
                                text = stringResource(R.string.login_forgot_password),
                                onClick = { onEvent(LoginEvent.ForgotPassword) },
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        AppPrimaryButton(
                            text = stringResource(R.string.login_sign_in),
                            onClick = { onEvent(LoginEvent.Submit) },
                            loading = state.isLoading,
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.md))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.login_no_account),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.appColors.textSecondary,
                        )
                        AppTextButton(
                            text = stringResource(R.string.login_create_owner_account),
                            onClick = { onEvent(LoginEvent.NavigateToOwnerSignup) },
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BrandMarkRow(
    onPrimary: Boolean = false,
) {
    val spacing = MaterialTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        modifier = Modifier.padding(bottom = spacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = if (onPrimary) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    shape = RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.brand_mark),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Text(
            text = stringResource(R.string.brand_name),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = if (onPrimary) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.primary
            },
        )
    }
}

@Composable
private fun DemoCredentialsBanner(onFillOwner: () -> Unit) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.appColors.surfaceTinted, MaterialTheme.shapes.medium)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                shape = MaterialTheme.shapes.medium,
            )
            .padding(spacing.sm + spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Text(
            text = stringResource(R.string.login_demo_title),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
        )
        AppTonalButton(
            text = stringResource(R.string.login_demo_owner),
            onClick = onFillOwner,
            height = 36.dp,
            modifier = Modifier.fillMaxWidth(0.45f),
        )
    }
}

@AppScreenPreviews
@Composable
private fun LoginScreenPreview() {
    AppBasePreview {
        LoginContent(
            state = LoginState(),
            onEvent = {},
        )
    }
}
