package com.pgdiscovery.marketplace.feature.auth

import androidx.lifecycle.viewModelScope
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.BaseViewModel
import com.pgdiscovery.marketplace.core.base.UiEffect
import com.pgdiscovery.marketplace.core.base.UiEvent
import com.pgdiscovery.marketplace.core.base.UiState
import com.pgdiscovery.marketplace.core.base.UiText
import com.pgdiscovery.marketplace.data.owner.OwnerStaticData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val formError: UiText? = null,
    val validationAttempt: Int = 0,
) : UiState

sealed interface LoginEvent : UiEvent {
    data class EmailChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data object FillDemoOwner : LoginEvent
    data object Submit : LoginEvent
    data object NavigateToOwnerSignup : LoginEvent
    data object ForgotPassword : LoginEvent
}

sealed interface LoginEffect : UiEffect {
    data object NavigateToMain : LoginEffect
    data object NavigateToOwnerSignup : LoginEffect
    data class ShowMessage(val message: UiText) : LoginEffect
}

@HiltViewModel
class LoginViewModel @Inject constructor() : BaseViewModel<LoginState, LoginEvent, LoginEffect>(
    initialState = LoginState(),
) {
    override fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> setState {
                copy(email = event.value, formError = null)
            }
            is LoginEvent.PasswordChanged -> setState {
                copy(password = event.value, formError = null)
            }
            LoginEvent.FillDemoOwner -> setState {
                copy(
                    email = OwnerStaticData.DEMO_OWNER_EMAIL,
                    password = OwnerStaticData.DEMO_OWNER_PASSWORD,
                    formError = null,
                )
            }
            LoginEvent.Submit -> submit()
            LoginEvent.NavigateToOwnerSignup -> sendEffect(LoginEffect.NavigateToOwnerSignup)
            LoginEvent.ForgotPassword -> sendEffect(
                LoginEffect.ShowMessage(UiText.resource(R.string.login_forgot_static_message)),
            )
        }
    }

    private fun submit() {
        val email = currentState.email.trim()
        val password = currentState.password
        setState { copy(validationAttempt = validationAttempt + 1, formError = null) }

        when {
            email.isBlank() -> {
                setState { copy(formError = UiText.resource(R.string.login_error_email_required)) }
                return
            }
            password.isBlank() -> {
                setState { copy(formError = UiText.resource(R.string.login_error_password_required)) }
                return
            }
        }

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            delay(600) // static UX only — no network
            val isDemoOwner =
                email.equals(OwnerStaticData.DEMO_OWNER_EMAIL, ignoreCase = true) &&
                    password == OwnerStaticData.DEMO_OWNER_PASSWORD
            if (isDemoOwner || (email.contains("@") && password.length >= 6)) {
                // Accept demo owner strictly; also allow any valid-looking owner email for UI demos.
                val name = if (isDemoOwner) {
                    OwnerStaticData.DEMO_OWNER_NAME
                } else {
                    email.substringBefore("@").replaceFirstChar { it.uppercase() }
                }
                StaticAuthSession.signIn(name = name, email = email)
                setState { copy(isLoading = false) }
                sendEffect(LoginEffect.NavigateToMain)
            } else {
                setState {
                    copy(
                        isLoading = false,
                        formError = UiText.resource(R.string.login_error_invalid_credentials),
                    )
                }
            }
        }
    }
}
