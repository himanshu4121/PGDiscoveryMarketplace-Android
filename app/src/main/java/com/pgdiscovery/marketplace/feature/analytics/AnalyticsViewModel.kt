package com.pgdiscovery.marketplace.feature.analytics

import com.pgdiscovery.marketplace.core.base.BaseViewModel
import com.pgdiscovery.marketplace.core.base.UiEffect
import com.pgdiscovery.marketplace.core.base.UiEvent
import com.pgdiscovery.marketplace.core.base.UiState
import com.pgdiscovery.marketplace.data.owner.OwnerAnalyticsDayPoint
import com.pgdiscovery.marketplace.data.owner.OwnerStaticData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class AnalyticsState(
    val profileViews: String = "",
    val totalLeads: String = "",
    val phoneClicks: String = "",
    val whatsappClicks: String = "",
    val profileViewsTrendPercent: Int = 0,
    val totalLeadsTrendPercent: Int = 0,
    val last7Days: List<OwnerAnalyticsDayPoint> = emptyList(),
) : UiState

sealed interface AnalyticsEvent : UiEvent

sealed interface AnalyticsEffect : UiEffect

@HiltViewModel
class AnalyticsViewModel @Inject constructor() :
    BaseViewModel<AnalyticsState, AnalyticsEvent, AnalyticsEffect>(
        initialState = AnalyticsState(),
    ) {

    init {
        val data = OwnerStaticData.analytics
        setState {
            copy(
                profileViews = data.profileViews.toString(),
                totalLeads = data.totalLeads.toString(),
                phoneClicks = data.phoneClicks.toString(),
                whatsappClicks = data.whatsappClicks.toString(),
                profileViewsTrendPercent = data.profileViewsTrendPercent,
                totalLeadsTrendPercent = data.totalLeadsTrendPercent,
                last7Days = data.last7Days,
            )
        }
    }

    override fun onEvent(event: AnalyticsEvent) = Unit
}
