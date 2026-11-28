package com.pgdiscovery.marketplace.feature.properties

import androidx.lifecycle.viewModelScope
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.BaseViewModel
import com.pgdiscovery.marketplace.core.base.UiEffect
import com.pgdiscovery.marketplace.core.base.UiEvent
import com.pgdiscovery.marketplace.core.base.UiState
import com.pgdiscovery.marketplace.core.base.UiText
import com.pgdiscovery.marketplace.data.owner.OwnerPropertySummary
import com.pgdiscovery.marketplace.data.owner.OwnerStaticData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PropertiesState(
    val properties: List<OwnerPropertySummary> = emptyList(),
    val expandedVacancyPropertyId: String? = null,
) : UiState

sealed interface PropertiesEvent : UiEvent {
    data object AddPg : PropertiesEvent
    data class ViewListing(val propertyId: String) : PropertiesEvent
    data class EditProperty(val propertyId: String) : PropertiesEvent
    data class ToggleVacancyEditor(val propertyId: String) : PropertiesEvent
    data class AdjustVacancy(
        val propertyId: String,
        val roomType: String,
        val delta: Int,
    ) : PropertiesEvent
}

sealed interface PropertiesEffect : UiEffect {
    data class ShowMessage(val message: UiText) : PropertiesEffect
}

@HiltViewModel
class PropertiesViewModel @Inject constructor() :
    BaseViewModel<PropertiesState, PropertiesEvent, PropertiesEffect>(
        initialState = PropertiesState(),
    ) {

    init {
        viewModelScope.launch {
            OwnerStaticData.properties.collect { properties ->
                setState { copy(properties = properties) }
            }
        }
    }

    override fun onEvent(event: PropertiesEvent) {
        when (event) {
            PropertiesEvent.AddPg -> sendEffect(
                PropertiesEffect.ShowMessage(UiText.resource(R.string.properties_add_pg_coming_soon)),
            )
            is PropertiesEvent.ViewListing -> sendEffect(
                PropertiesEffect.ShowMessage(UiText.resource(R.string.properties_view_coming_soon)),
            )
            is PropertiesEvent.EditProperty -> sendEffect(
                PropertiesEffect.ShowMessage(UiText.resource(R.string.properties_edit_coming_soon)),
            )
            is PropertiesEvent.ToggleVacancyEditor -> {
                setState {
                    copy(
                        expandedVacancyPropertyId = if (expandedVacancyPropertyId == event.propertyId) {
                            null
                        } else {
                            event.propertyId
                        },
                    )
                }
            }
            is PropertiesEvent.AdjustVacancy -> {
                OwnerStaticData.updateVacancy(event.propertyId, event.roomType, event.delta)
                sendEffect(
                    PropertiesEffect.ShowMessage(UiText.resource(R.string.dashboard_vacancy_updated)),
                )
            }
        }
    }
}
