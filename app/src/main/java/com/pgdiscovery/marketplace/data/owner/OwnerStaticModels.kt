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
    val status: String,
    val rooms: List<OwnerRoomVacancy>,
) {
    val availableBeds: Int get() = rooms.sumOf { it.availableBeds }
    val totalBeds: Int get() = rooms.sumOf { it.totalBeds }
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
