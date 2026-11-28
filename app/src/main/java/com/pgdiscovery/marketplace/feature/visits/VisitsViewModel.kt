package com.pgdiscovery.marketplace.feature.visits

import androidx.lifecycle.viewModelScope
import com.pgdiscovery.marketplace.core.base.BaseViewModel
import com.pgdiscovery.marketplace.core.base.UiEffect
import com.pgdiscovery.marketplace.core.base.UiEvent
import com.pgdiscovery.marketplace.core.base.UiState
import com.pgdiscovery.marketplace.data.owner.OwnerStaticData
import com.pgdiscovery.marketplace.data.owner.OwnerVisitSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VisitsState(
    val visits: List<OwnerVisitSummary> = emptyList(),
) : UiState

sealed interface VisitsEvent : UiEvent {
    data class CallVisitor(val phone: String) : VisitsEvent
}

sealed interface VisitsEffect : UiEffect {
    data class DialPhone(val phone: String) : VisitsEffect
}

@HiltViewModel
class VisitsViewModel @Inject constructor() :
    BaseViewModel<VisitsState, VisitsEvent, VisitsEffect>(
        initialState = VisitsState(),
    ) {

    init {
        viewModelScope.launch {
            combine(
                OwnerStaticData.properties,
                OwnerStaticData.visits,
            ) { properties, visits ->
                val propertyIds = properties.map { it.id }.toSet()
                visits.filter { it.propertyId in propertyIds }
            }.collect { ownerVisits ->
                setState { copy(visits = ownerVisits) }
            }
        }
    }

    override fun onEvent(event: VisitsEvent) {
        when (event) {
            is VisitsEvent.CallVisitor -> sendEffect(VisitsEffect.DialPhone(event.phone))
        }
    }
}
