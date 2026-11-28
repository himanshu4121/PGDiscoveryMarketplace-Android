package com.pgdiscovery.marketplace.data.owner

/**
 * Static (no-API) domain models mirroring the PGPulse Owner website demo data.
 */
data class OwnerRoomVacancy(
    val type: String,
    val price: Int,
    val totalBeds: Int,
    val availableBeds: Int,
)

data class OwnerPropertySummary(
    val id: String,
    val name: String,
    val area: String,
    val gender: String,
    val status: String,
    val reviewCount: Int,
    val rooms: List<OwnerRoomVacancy>,
) {
    val availableBeds: Int get() = rooms.sumOf { it.availableBeds }
    val totalBeds: Int get() = rooms.sumOf { it.totalBeds }
    val minPrice: Int get() = rooms.minOfOrNull { it.price } ?: 0
}

enum class OwnerLeadStatus {
    New,
    Contacted,
    VisitScheduled,
    Visited,
    Converted,
    Closed,
}

data class OwnerLeadSummary(
    val id: String,
    val propertyId: String,
    val propertyName: String,
    val userName: String,
    val userPhone: String,
    val roomType: String,
    val budget: Int,
    val moveInDate: String,
    val status: OwnerLeadStatus,
    val timeAgo: String,
)

enum class OwnerVisitStatus {
    Requested,
    Confirmed,
    Rescheduled,
    Completed,
    Cancelled,
    NoShow,
}

data class OwnerVisitSummary(
    val id: String,
    val propertyId: String,
    val propertyName: String,
    val userName: String,
    val userPhone: String,
    val date: String,
    val timeSlot: String,
    val message: String,
    val status: OwnerVisitStatus,
)

data class OwnerAnalyticsDayPoint(
    val dayKey: String,
    val views: Int,
    val leads: Int,
)

data class OwnerAnalyticsSummary(
    val profileViews: Int,
    val totalLeads: Int,
    val phoneClicks: Int,
    val whatsappClicks: Int,
    val profileViewsTrendPercent: Int,
    val totalLeadsTrendPercent: Int,
    val last7Days: List<OwnerAnalyticsDayPoint>,
)
