package com.pgdiscovery.marketplace.feature.profile

import androidx.lifecycle.viewModelScope
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.BaseViewModel
import com.pgdiscovery.marketplace.core.base.UiEffect
import com.pgdiscovery.marketplace.core.base.UiEvent
import com.pgdiscovery.marketplace.core.base.UiState
import com.pgdiscovery.marketplace.core.base.UiText
import com.pgdiscovery.marketplace.core.locale.AppLanguage
import com.pgdiscovery.marketplace.core.locale.AppLocaleController
import com.pgdiscovery.marketplace.feature.auth.StaticAuthSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val editName: String = "",
    val editPhone: String = "",
    val isEditingInfo: Boolean = false,
    val nameError: UiText? = null,
    val phoneError: UiText? = null,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val showLanguageSheet: Boolean = false,
    val notifyNewLeads: Boolean = true,
    val notifyVisitRequests: Boolean = true,
    val notifyVacancyReminders: Boolean = false,
    val memberSince: String = StaticAuthSession.DEMO_MEMBER_SINCE,
) : UiState

sealed interface ProfileEvent : UiEvent {
    data object StartEditInfo : ProfileEvent
    data object CancelEditInfo : ProfileEvent
    data class NameChanged(val value: String) : ProfileEvent
    data class PhoneChanged(val value: String) : ProfileEvent
    data object SaveInfo : ProfileEvent
    data object OpenSubscription : ProfileEvent
    data object OpenLanguageSheet : ProfileEvent
    data object DismissLanguageSheet : ProfileEvent
    data class LanguageSelected(val language: AppLanguage) : ProfileEvent
    data class ToggleNewLeads(val enabled: Boolean) : ProfileEvent
    data class ToggleVisitRequests(val enabled: Boolean) : ProfileEvent
    data class ToggleVacancyReminders(val enabled: Boolean) : ProfileEvent
    data object SaveNotifications : ProfileEvent
    data object DeleteAccount : ProfileEvent
    data object Logout : ProfileEvent
}

sealed interface ProfileEffect : UiEffect {
    data object NavigateToSubscription : ProfileEffect
    data object NavigateLogout : ProfileEffect
    data class ShowMessage(val message: UiText) : ProfileEffect
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val localeController: AppLocaleController,
) : BaseViewModel<ProfileState, ProfileEvent, ProfileEffect>(
    initialState = ProfileState(),
) {

    init {
        loadProfile()
        viewModelScope.launch {
            localeController.language.collect { language ->
                setState { copy(language = language) }
            }
        }
    }

    override fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.StartEditInfo -> setState {
                copy(
                    isEditingInfo = true,
                    editName = name,
                    editPhone = phone,
                    nameError = null,
                    phoneError = null,
                )
            }
            ProfileEvent.CancelEditInfo -> setState {
                copy(
                    isEditingInfo = false,
                    editName = name,
                    editPhone = phone,
                    nameError = null,
                    phoneError = null,
                )
            }
            is ProfileEvent.NameChanged -> setState {
                copy(editName = event.value, nameError = null)
            }
            is ProfileEvent.PhoneChanged -> {
                val digits = event.value.filter { it.isDigit() }.take(10)
                setState { copy(editPhone = digits, phoneError = null) }
            }
            ProfileEvent.SaveInfo -> saveInfo()
            ProfileEvent.OpenSubscription -> sendEffect(ProfileEffect.NavigateToSubscription)
            ProfileEvent.OpenLanguageSheet -> setState { copy(showLanguageSheet = true) }
            ProfileEvent.DismissLanguageSheet -> setState { copy(showLanguageSheet = false) }
            is ProfileEvent.LanguageSelected -> {
                localeController.setLanguage(event.language)
                setState { copy(showLanguageSheet = false) }
                sendEffect(
                    ProfileEffect.ShowMessage(UiText.resource(R.string.profile_language_updated)),
                )
            }
            is ProfileEvent.ToggleNewLeads -> setState { copy(notifyNewLeads = event.enabled) }
            is ProfileEvent.ToggleVisitRequests ->
                setState { copy(notifyVisitRequests = event.enabled) }
            is ProfileEvent.ToggleVacancyReminders ->
                setState { copy(notifyVacancyReminders = event.enabled) }
            ProfileEvent.SaveNotifications -> sendEffect(
                ProfileEffect.ShowMessage(UiText.resource(R.string.profile_notifications_saved)),
            )
            ProfileEvent.DeleteAccount -> sendEffect(
                ProfileEffect.ShowMessage(UiText.resource(R.string.profile_delete_coming_soon)),
            )
            ProfileEvent.Logout -> sendEffect(ProfileEffect.NavigateLogout)
        }
    }

    private fun loadProfile() {
        val name = StaticAuthSession.ownerName()
        val email = StaticAuthSession.ownerEmail()
        val phone = StaticAuthSession.ownerPhone()
        setState {
            copy(
                name = name,
                email = email,
                phone = phone,
                editName = name,
                editPhone = phone,
                language = localeController.current(),
            )
        }
    }

    private fun saveInfo() {
        val name = uiState.value.editName.trim()
        val phone = uiState.value.editPhone.trim()
        var nameError: UiText? = null
        var phoneError: UiText? = null
        if (name.length < 2) {
            nameError = UiText.resource(R.string.profile_error_name)
        }
        if (phone.isNotEmpty() && phone.length != 10) {
            phoneError = UiText.resource(R.string.profile_error_phone)
        }
        if (nameError != null || phoneError != null) {
            setState { copy(nameError = nameError, phoneError = phoneError) }
            return
        }
        StaticAuthSession.updateProfile(name = name, phone = phone.ifBlank { StaticAuthSession.DEMO_OWNER_PHONE })
        setState {
            copy(
                name = name,
                phone = phone.ifBlank { StaticAuthSession.DEMO_OWNER_PHONE },
                isEditingInfo = false,
                nameError = null,
                phoneError = null,
            )
        }
        sendEffect(ProfileEffect.ShowMessage(UiText.resource(R.string.profile_info_saved)))
    }
}
