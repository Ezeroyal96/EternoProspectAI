package com.example.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mission_action_items")
data class MissionActionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: String,
    val businessName: String,
    val category: String, // Contact Today, Send Proposal, Call, Reply, Schedule Meeting, Follow-up, High Priority, Low Priority
    val reason: String,
    val confidenceScore: Int, // 0 - 100
    val suggestedAction: String,
    val expectedBusinessImpact: String,
    val priorityScore: Int = 1, // 1 to 5
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_executive_briefings")
data class DailyBriefingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String, // e.g. "2026-07-24"
    val greeting: String,
    val briefingText: String,
    val pipelineValueFormatted: String, // e.g. "₦12.8M"
    val highPriorityCount: Int,
    val overdueProposalsCount: Int,
    val strongestOpportunityName: String,
    val strongestOpportunityReason: String,
    val recommendedFirstAction: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mission_timeline_events")
data class MissionTimelineEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timeString: String, // e.g. "09:00 AM"
    val title: String,
    val businessName: String,
    val actionType: String, // Call, Proposal, Follow-up, Review, Meeting
    val notes: String = "",
    val isCompleted: Boolean = false,
    val scheduledDate: String, // e.g. "2026-07-24"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "smart_notifications")
data class SmartNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val businessName: String,
    val message: String,
    val reasoning: String,
    val urgency: String, // High, Medium, Low
    val isRead: Boolean = false,
    val actionRoute: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "productivity_metrics")
data class ProductivityMetricsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val businessesDiscovered: Int = 0,
    val businessesAnalyzed: Int = 0,
    val opportunitiesCreated: Int = 0,
    val proposalsCreated: Int = 0,
    val meetingsBooked: Int = 0,
    val followUpsCompleted: Int = 0,
    val pipelineValueGross: Double = 0.0,
    val dailyProductivityScore: Int = 88
)

@Entity(tableName = "reflections_history")
data class WeeklyMonthlyReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "Weekly" or "Monthly"
    val periodIdentifier: String, // e.g. "2026-W30" or "2026-07"
    val winsJson: String, // JSON array of strings
    val challengesJson: String,
    val bestPerformingIndustriesJson: String,
    val bestPerformingServicesJson: String,
    val missedOpportunitiesJson: String,
    val strategicRecommendationsJson: String,
    val winRatePercentage: Double = 0.0,
    val revenueTrend: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mission_control_settings")
data class MissionControlSettingsEntity(
    @PrimaryKey val id: Long = 1,
    val workingHours: String = "08:00 AM - 06:00 PM",
    val preferredNotificationTime: String = "08:30 AM",
    val defaultFollowUpDays: Int = 3,
    val companyName: String = "Eterno Tech",
    val aiProactivityLevel: String = "Proactive (High)",
    val currencySymbol: String = "₦",
    val themeMode: String = "Bright Material 3"
)
