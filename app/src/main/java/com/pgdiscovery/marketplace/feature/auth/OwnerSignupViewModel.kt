package com.pgdiscovery.marketplace.feature.auth

import androidx.lifecycle.viewModelScope
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.BaseViewModel
import com.pgdiscovery.marketplace.core.base.UiEffect
import com.pgdiscovery.marketplace.core.base.UiEvent
import com.pgdiscovery.marketplace.core.base.UiState
import com.pgdiscovery.marketplace.core.base.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OwnerSignupState(
    val name: String = "",
    val business: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: UiText? = null,
    val emailError: UiText? = null,
    val phoneError: UiText? = null,
    val passwordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val formError: UiText? = null,
    val isLoading: Boolean = false,
    val emailSent: Boolean = false,
    val validationAttempt: Int = 0,
) : UiState

sealed interface OwnerSignupEvent : UiEvent {
    data class NameChanged(val value: String) : OwnerSignupEvent
    data class BusinessChanged(val value: String) : OwnerSignupEvent
    data class EmailChanged(val value: String) : OwnerSignupEvent
    data class PhoneChanged(val value: String) : OwnerSignupEvent
    data class PasswordChanged(val value: String) : OwnerSignupEvent
    data class ConfirmPasswordChanged(val value: String) : OwnerSignupEvent
    data object Submit : OwnerSignupEvent
    data object NavigateToLogin : OwnerSignupEvent
}

sealed interface OwnerSignupEffect : UiEffect {
    data object NavigateToLogin : OwnerSignupEffect
    data object NavigateToMain : OwnerSignupEffect
}

@HiltViewModel
class OwnerSignupViewModel @Inject constructor() :
    BaseViewModel<OwnerSignupState, OwnerSignupEvent, OwnerSignupEffect>(
        initialState = OwnerSignupState(),
    ) {

    override fun onEvent(event: OwnerSignupEvent) {
        when (event) {
            is OwnerSignupEvent.NameChanged -> setState {
                copy(name = event.value, nameError = null, formError = null)
            }
            is OwnerSignupEvent.BusinessChanged -> setState {
                copy(business = event.value, formError = null)
            }
            is OwnerSignupEvent.EmailChanged -> setState {
                copy(email = event.value, emailError = null, formError = null)
            }
            is OwnerSignupEvent.PhoneChanged -> setState {
                copy(
                    phone = event.value.filter { it.isDigit() }.take(10),
                    phoneError = null,
                    formError = null,
                )
            }
            is OwnerSignupEvent.PasswordChanged -> setState {
                copy(password = event.value, passwordError = null, formError = null)
            }
            is OwnerSignupEvent.ConfirmPasswordChanged -> setState {
                copy(confirmPassword = event.value, confirmPasswordError = null, formError = null)
            }
            OwnerSignupEvent.Submit -> submit()
            OwnerSignupEvent.NavigateToLogin -> sendEffect(OwnerSignupEffect.NavigateToLogin)
        }
    }

    private fun submit() {
        val state = currentState
        val nameError = if (state.name.isBlank()) {
            UiText.resource(R.string.owner_signup_error_name)
        } else {
            null
        }
        val email = state.email.trim()
        val emailError = when {
            email.isBlank() -> UiText.resource(R.string.owner_signup_error_email)
            !email.contains("@") || !email.contains(".") ->
                UiText.resource(R.string.owner_signup_error_email_invalid)
            else -> null
        }
        val phone = state.phone
        val phoneError = when {
            phone.isBlank() -> UiText.resource(R.string.owner_signup_error_phone)
            !phone.matches(Regex("^[6-9]\\d{9}$")) ->
                UiText.resource(R.string.owner_signup_error_phone_invalid)
            else -> null
        }
        val passwordError = when {
            state.password.isBlank() -> UiText.resource(R.string.owner_signup_error_password)
            state.password.length < 8 -> UiText.resource(R.string.owner_signup_error_password_short)
            else -> null
        }
        val confirmError = when {
            state.confirmPassword != state.password ->
                UiText.resource(R.string.owner_signup_error_password_mismatch)
            else -> null
        }

        setState {
            copy(
                validationAttempt = validationAttempt + 1,
                nameError = nameError,
                emailError = emailError,
                phoneError = phoneError,
                passwordError = passwordError,
                confirmPasswordError = confirmError,
                formError = null,
            )
        }

        if (listOf(nameError, emailError, phoneError, passwordError, confirmError).any { it != null }) {
            return
        }

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            delay(700)
            // Static: show verify-email success (website path) — no API.
            setState { copy(isLoading = false, emailSent = true) }
        }
    }
}
