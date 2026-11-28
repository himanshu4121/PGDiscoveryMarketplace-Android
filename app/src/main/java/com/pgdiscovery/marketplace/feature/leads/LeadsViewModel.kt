package com.pgdiscovery.marketplace.feature.leads

import androidx.lifecycle.viewModelScope
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.base.BaseViewModel
import com.pgdiscovery.marketplace.core.base.UiEffect
import com.pgdiscovery.marketplace.core.base.UiEvent
import com.pgdiscovery.marketplace.core.base.UiState
import com.pgdiscovery.marketplace.core.base.UiText
import com.pgdiscovery.marketplace.data.owner.OwnerLeadStatus
import com.pgdiscovery.marketplace.data.owner.OwnerLeadSummary
import com.pgdiscovery.marketplace.data.owner.OwnerStaticData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LeadsFilterTab {
    All,
    New,
    Contacted,
    VisitScheduled,
    Converted,
    Closed,
}

data class LeadsTabCount(
    val tab: LeadsFilterTab,
    val count: Int,
)

data class LeadsState(
    val selectedTab: LeadsFilterTab = LeadsFilterTab.All,
    val tabCounts: List<LeadsTabCount> = emptyList(),
    val leads: List<OwnerLeadSummary> = emptyList(),
) : UiState

sealed interface LeadsEvent : UiEvent {
    data class SelectTab(val tab: LeadsFilterTab) : LeadsEvent
    data class MarkContacted(val leadId: String) : LeadsEvent
    data class ScheduleVisit(val leadId: String) : LeadsEvent
    data class CallLead(val phone: String) : LeadsEvent
    data class WhatsAppLead(val lead: OwnerLeadSummary) : LeadsEvent
}

sealed interface LeadsEffect : UiEffect {
    data class DialPhone(val phone: String) : LeadsEffect
    data class OpenWhatsApp(val phone: String, val message: String) : LeadsEffect
    data class ShowMessage(val message: UiText) : LeadsEffect
}

@HiltViewModel
class LeadsViewModel @Inject constructor() :
    BaseViewModel<LeadsState, LeadsEvent, LeadsEffect>(
        initialState = LeadsState(),
    ) {

    private var selectedTab: LeadsFilterTab = LeadsFilterTab.All
    private var allLeads: List<OwnerLeadSummary> = emptyList()

    init {
        viewModelScope.launch {
            combine(
                OwnerStaticData.properties,
                OwnerStaticData.leads,
            ) { properties, leads ->
                val propertyIds = properties.map { it.id }.toSet()
                leads.filter { it.propertyId in propertyIds }
            }.collect { ownerLeads ->
                allLeads = ownerLeads
                publishState()
            }
        }
    }

    override fun onEvent(event: LeadsEvent) {
        when (event) {
            is LeadsEvent.SelectTab -> {
                selectedTab = event.tab
                publishState()
            }
            is LeadsEvent.MarkContacted -> {
                OwnerStaticData.updateLeadStatus(event.leadId, OwnerLeadStatus.Contacted)
                sendEffect(LeadsEffect.ShowMessage(UiText.resource(R.string.dashboard_lead_updated)))
            }
            is LeadsEvent.ScheduleVisit -> {
                OwnerStaticData.updateLeadStatus(event.leadId, OwnerLeadStatus.VisitScheduled)
                sendEffect(LeadsEffect.ShowMessage(UiText.resource(R.string.dashboard_lead_updated)))
            }
            is LeadsEvent.CallLead -> sendEffect(LeadsEffect.DialPhone(event.phone))
            is LeadsEvent.WhatsAppLead -> {
                val message =
                    "Hi ${event.lead.userName}, this is regarding your enquiry for ${event.lead.propertyName}."
                sendEffect(LeadsEffect.OpenWhatsApp(event.lead.userPhone, message))
            }
        }
    }

    private fun publishState() {
        val counts = LeadsFilterTab.entries.map { tab ->
            LeadsTabCount(
                tab = tab,
                count = when (tab) {
                    LeadsFilterTab.All -> allLeads.size
                    LeadsFilterTab.New -> allLeads.count { it.status == OwnerLeadStatus.New }
                    LeadsFilterTab.Contacted -> allLeads.count { it.status == OwnerLeadStatus.Contacted }
                    LeadsFilterTab.VisitScheduled ->
                        allLeads.count { it.status == OwnerLeadStatus.VisitScheduled }
                    LeadsFilterTab.Converted -> allLeads.count { it.status == OwnerLeadStatus.Converted }
                    LeadsFilterTab.Closed -> allLeads.count { it.status == OwnerLeadStatus.Closed }
                },
            )
        }
        val filtered = when (selectedTab) {
            LeadsFilterTab.All -> allLeads
            LeadsFilterTab.New -> allLeads.filter { it.status == OwnerLeadStatus.New }
            LeadsFilterTab.Contacted -> allLeads.filter { it.status == OwnerLeadStatus.Contacted }
            LeadsFilterTab.VisitScheduled ->
                allLeads.filter { it.status == OwnerLeadStatus.VisitScheduled }
            LeadsFilterTab.Converted -> allLeads.filter { it.status == OwnerLeadStatus.Converted }
            LeadsFilterTab.Closed -> allLeads.filter { it.status == OwnerLeadStatus.Closed }
        }
        setState {
            copy(
                selectedTab = selectedTab,
                tabCounts = counts,
                leads = filtered,
            )
        }
    }
}
