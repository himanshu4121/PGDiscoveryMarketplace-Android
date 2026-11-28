package com.pgdiscovery.marketplace.feature.dashboard

import androidx.lifecycle.viewModelScope
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.BaseViewModel
import com.pgdiscovery.marketplace.core.base.UiEffect
import com.pgdiscovery.marketplace.core.base.UiEvent
import com.pgdiscovery.marketplace.core.base.UiState
import com.pgdiscovery.marketplace.core.base.UiText
import com.pgdiscovery.marketplace.data.owner.OwnerLeadStatus
import com.pgdiscovery.marketplace.data.owner.OwnerLeadSummary
import com.pgdiscovery.marketplace.data.owner.OwnerPropertySummary
import com.pgdiscovery.marketplace.data.owner.OwnerStaticData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiData(
    val activePgCount: Int = 0,
    val availableBeds: Int = 0,
    val totalLeads: Int = 0,
    val newLeads: Int = 0,
    val properties: List<OwnerPropertySummary> = emptyList(),
    val recentLeads: List<OwnerLeadSummary> = emptyList(),
)

data class DashboardState(
    val data: DashboardUiData = DashboardUiData(),
) : UiState

sealed interface DashboardEvent : UiEvent {
    data object AddPg : DashboardEvent
    data object ManageProperties : DashboardEvent
    data object ViewAllLeads : DashboardEvent
    data class AdjustVacancy(
        val propertyId: String,
        val roomType: String,
        val delta: Int,
    ) : DashboardEvent
    data class MarkLeadContacted(val leadId: String) : DashboardEvent
    data class ScheduleLeadVisit(val leadId: String) : DashboardEvent
    data class CallLead(val phone: String) : DashboardEvent
    data class WhatsAppLead(val lead: OwnerLeadSummary) : DashboardEvent
}

sealed interface DashboardEffect : UiEffect {
    data object NavigateToProperties : DashboardEffect
    data object NavigateToLeads : DashboardEffect
    data object NavigateToAddPg : DashboardEffect
    data class DialPhone(val phone: String) : DashboardEffect
    data class OpenWhatsApp(val phone: String, val message: String) : DashboardEffect
    data class ShowMessage(val message: UiText) : DashboardEffect
}

@HiltViewModel
class DashboardViewModel @Inject constructor() :
    BaseViewModel<DashboardState, DashboardEvent, DashboardEffect>(
        initialState = DashboardState(),
    ) {

    init {
        viewModelScope.launch {
            combine(
                OwnerStaticData.properties,
                OwnerStaticData.leads,
            ) { properties, leads ->
                val published = properties.filter { it.status == "Published" }
                val propertyIds = published.map { it.id }.toSet()
                val ownerLeads = leads.filter { it.propertyId in propertyIds }
                DashboardUiData(
                    activePgCount = published.size,
                    availableBeds = published.sumOf { it.availableBeds },
                    totalLeads = ownerLeads.size,
                    newLeads = ownerLeads.count { it.status == OwnerLeadStatus.New },
                    properties = published,
                    recentLeads = ownerLeads.take(4),
                )
            }.collect { data ->
                setState { copy(data = data) }
            }
        }
    }

    override fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.AddPg -> {
                sendEffect(DashboardEffect.NavigateToAddPg)
                sendEffect(
                    DashboardEffect.ShowMessage(UiText.resource(R.string.dashboard_add_pg_coming_soon)),
                )
            }
            DashboardEvent.ManageProperties -> sendEffect(DashboardEffect.NavigateToProperties)
            DashboardEvent.ViewAllLeads -> sendEffect(DashboardEffect.NavigateToLeads)
            is DashboardEvent.AdjustVacancy -> {
                OwnerStaticData.updateVacancy(event.propertyId, event.roomType, event.delta)
                sendEffect(
                    DashboardEffect.ShowMessage(UiText.resource(R.string.dashboard_vacancy_updated)),
                )
            }
            is DashboardEvent.MarkLeadContacted -> {
                OwnerStaticData.updateLeadStatus(event.leadId, OwnerLeadStatus.Contacted)
                sendEffect(
                    DashboardEffect.ShowMessage(UiText.resource(R.string.dashboard_lead_updated)),
                )
            }
            is DashboardEvent.ScheduleLeadVisit -> {
                OwnerStaticData.updateLeadStatus(event.leadId, OwnerLeadStatus.VisitScheduled)
                sendEffect(
                    DashboardEffect.ShowMessage(UiText.resource(R.string.dashboard_lead_updated)),
                )
            }
            is DashboardEvent.CallLead -> sendEffect(DashboardEffect.DialPhone(event.phone))
            is DashboardEvent.WhatsAppLead -> {
                val message =
                    "Hi ${event.lead.userName}, this is regarding your enquiry for ${event.lead.propertyName}."
                sendEffect(DashboardEffect.OpenWhatsApp(event.lead.userPhone, message))
            }
        }
    }
}
