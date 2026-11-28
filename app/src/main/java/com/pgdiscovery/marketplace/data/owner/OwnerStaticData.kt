package com.pgdiscovery.marketplace.data.owner

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory Owner demo store (website mock parity). No network.
 */
object OwnerStaticData {

    private val initialProperties = listOf(
        OwnerPropertySummary(
            id = "p1",
            name = "Shree Residency",
            area = "Navrangpura",
            gender = "Boys",
            status = "Published",
            reviewCount = 38,
            rooms = listOf(
                OwnerRoomVacancy("Single", 9_500, 10, 2),
                OwnerRoomVacancy("Double", 6_500, 20, 4),
                OwnerRoomVacancy("Triple", 5_000, 12, 1),
            ),
        ),
        OwnerPropertySummary(
            id = "p2",
            name = "Sunrise PG",
            area = "Vastrapur",
            gender = "Co-living",
            status = "Published",
            reviewCount = 54,
            rooms = listOf(
                OwnerRoomVacancy("Single", 12_000, 8, 1),
                OwnerRoomVacancy("Double", 8_500, 16, 3),
            ),
        ),
    )

    private val initialLeads = listOf(
        OwnerLeadSummary(
            id = "l1",
            propertyId = "p1",
            propertyName = "Shree Residency",
            userName = "Aarav Shah",
            userPhone = "9876543210",
            roomType = "Single",
            budget = 9_000,
            moveInDate = "2024-02-01",
            status = OwnerLeadStatus.New,
            timeAgo = "2h ago",
        ),
        OwnerLeadSummary(
            id = "l2",
            propertyId = "p1",
            propertyName = "Shree Residency",
            userName = "Dev Patel",
            userPhone = "9765432198",
            roomType = "Double",
            budget = 7_000,
            moveInDate = "2024-01-20",
            status = OwnerLeadStatus.Contacted,
            timeAgo = "1d ago",
        ),
        OwnerLeadSummary(
            id = "l3",
            propertyId = "p2",
            propertyName = "Sunrise PG",
            userName = "Riya Joshi",
            userPhone = "9654321087",
            roomType = "Single",
            budget = 12_000,
            moveInDate = "2024-02-15",
            status = OwnerLeadStatus.VisitScheduled,
            timeAgo = "3d ago",
        ),
        OwnerLeadSummary(
            id = "l4",
            propertyId = "p2",
            propertyName = "Sunrise PG",
            userName = "Karan Mehta",
            userPhone = "9543210987",
            roomType = "Double",
            budget = 8_000,
            moveInDate = "2024-03-01",
            status = OwnerLeadStatus.Converted,
            timeAgo = "5d ago",
        ),
    )

    private val initialVisits = listOf(
        OwnerVisitSummary(
            id = "v1",
            propertyId = "p1",
            propertyName = "Shree Residency",
            userName = "Aarav Shah",
            userPhone = "9876543210",
            date = "2024-01-20",
            timeSlot = "11:00 AM – 12:00 PM",
            message = "Would like to see the single rooms.",
            status = OwnerVisitStatus.Confirmed,
        ),
        OwnerVisitSummary(
            id = "v2",
            propertyId = "p2",
            propertyName = "Sunrise PG",
            userName = "Riya Joshi",
            userPhone = "9654321087",
            date = "2024-01-18",
            timeSlot = "3:00 PM – 4:00 PM",
            message = "Interested in co-living options.",
            status = OwnerVisitStatus.Requested,
        ),
    )

    private val _properties = MutableStateFlow(initialProperties)
    val properties: StateFlow<List<OwnerPropertySummary>> = _properties.asStateFlow()

    private val _leads = MutableStateFlow(initialLeads)
    val leads: StateFlow<List<OwnerLeadSummary>> = _leads.asStateFlow()

    private val _visits = MutableStateFlow(initialVisits)
    val visits: StateFlow<List<OwnerVisitSummary>> = _visits.asStateFlow()

    /** Demo Owner credentials from the website Login page. */
    const val DEMO_OWNER_EMAIL = "ramesh@pgowner.com"
    const val DEMO_OWNER_PASSWORD = "owner12345"
    const val DEMO_OWNER_NAME = "Ramesh Patel"

    /** Hardcoded analytics matching website OwnerAnalyticsPage. */
    val analytics: OwnerAnalyticsSummary = OwnerAnalyticsSummary(
        profileViews = 234,
        totalLeads = 42,
        phoneClicks = 18,
        whatsappClicks = 31,
        profileViewsTrendPercent = 18,
        totalLeadsTrendPercent = 24,
        last7Days = listOf(
            OwnerAnalyticsDayPoint("mon", 24, 3),
            OwnerAnalyticsDayPoint("tue", 32, 5),
            OwnerAnalyticsDayPoint("wed", 18, 2),
            OwnerAnalyticsDayPoint("thu", 41, 7),
            OwnerAnalyticsDayPoint("fri", 38, 6),
            OwnerAnalyticsDayPoint("sat", 52, 9),
            OwnerAnalyticsDayPoint("sun", 29, 4),
        ),
    )

    fun updateVacancy(propertyId: String, roomType: String, delta: Int) {
        _properties.update { list ->
            list.map { property ->
                if (property.id != propertyId) return@map property
                property.copy(
                    rooms = property.rooms.map { room ->
                        if (room.type != roomType) return@map room
                        val next = (room.availableBeds + delta).coerceIn(0, room.totalBeds)
                        room.copy(availableBeds = next)
                    },
                )
            }
        }
    }

    fun updateLeadStatus(leadId: String, status: OwnerLeadStatus) {
        _leads.update { list ->
            list.map { lead ->
                if (lead.id == leadId) lead.copy(status = status) else lead
            }
        }
    }

    fun reset() {
        _properties.value = initialProperties
        _leads.value = initialLeads
        _visits.value = initialVisits
    }
}
