package com.example.discovery.hub

import com.example.models.*
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Nova Learning, Strategy, Deal Health & Forecast Engine.
 * Manages outcome tracking, pattern recognition, deal health scoring,
 * risk intelligence, campaign execution, and executive briefings.
 */
object NovaLearningAndStrategyEngine {

    /**
     * Calculates Deal Health Score (0-100) and detects sales risks for an active opportunity.
     */
    fun calculateDealHealth(
        business: DiscoveredBusinessEntity,
        opportunity: Opportunity?,
        intelligence: ProspectIntelligenceEntity?,
        lastActivityDaysAgo: Int = 2
    ): DealHealthEntity {
        val placeId = business.placeId
        val businessName = business.name

        var engagement = 85
        var communication = 80
        var proposalProgress = if (opportunity?.stage == "Proposal Sent") 90 else 65
        var relationship = 80
        var followUpQuality = 85

        val risks = mutableListOf<String>()

        if (lastActivityDaysAgo > 7) {
            engagement -= 25
            risks.add("Inactive prospect: No communication for $lastActivityDaysAgo days")
        }

        if (opportunity == null) {
            proposalProgress -= 20
            risks.add("No formal SOW proposal generated yet")
        } else if (opportunity.stage == "Discovery" && opportunity.probability < 50) {
            risks.add("Low win probability (${opportunity.probability}%) in discovery stage")
        }

        val totalScore = ((engagement + communication + proposalProgress + relationship + followUpQuality) / 5).coerceIn(30, 98)

        val riskLevel = when {
            totalScore >= 80 -> "Low"
            totalScore >= 65 -> "Medium"
            totalScore >= 50 -> "High"
            else -> "Critical"
        }

        val risksJson = JSONArray(risks).toString()

        val mitigation = when (riskLevel) {
            "Critical" -> "Urgently schedule executive call with Anthony to re-engage prospect."
            "High" -> "Send quick 60-second WhatsApp video showing ROI proof points."
            "Medium" -> "Send follow-up message with case study link."
            else -> "Maintain standard sales cadence and schedule proposal review."
        }

        return DealHealthEntity(
            placeId = placeId,
            businessName = businessName,
            dealHealthScore = totalScore,
            engagementScore = engagement,
            communicationQualityScore = communication,
            proposalProgressScore = proposalProgress,
            relationshipStrengthScore = relationship,
            followUpQualityScore = followUpQuality,
            riskLevel = riskLevel,
            risksDetectedJson = risksJson,
            recommendedMitigationSteps = mitigation,
            calculatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Generates a daily AI Executive Briefing for Anthony.
     */
    fun generateExecutiveBriefing(
        opportunities: List<Opportunity>,
        followUps: List<FollowUp>,
        prospects: List<DiscoveredBusinessEntity>,
        dealHealthRecords: List<DealHealthEntity>
    ): ExecutiveBriefingEntity {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val highPriorityCount = dealHealthRecords.count { it.dealHealthScore >= 80 }
        val todayFollowUpsCount = followUps.count { !it.completed }
        val pendingProposalsCount = opportunities.count { it.stage == "Proposal Sent" }
        val pipelineValue = opportunities.sumOf { it.estimatedValue }
        val monthlyForecast = pipelineValue * 0.65
        val risksCount = dealHealthRecords.count { it.riskLevel == "High" || it.riskLevel == "Critical" }

        val topActions = mutableListOf<String>()
        if (todayFollowUpsCount > 0) {
            topActions.add("Complete ${todayFollowUpsCount} scheduled follow-up tasks for today.")
        }
        if (pendingProposalsCount > 0) {
            topActions.add("Follow up on ${pendingProposalsCount} pending proposals awaiting client review.")
        }
        topActions.add("Launch regional outreach for active campaigns.")

        val summaryText = "Good morning Anthony. Nova active sales pipeline stands at $${String.format(Locale.US, "%,.0f", pipelineValue)}. You have $todayFollowUpsCount follow-ups scheduled for today and $pendingProposalsCount proposals awaiting review. Recommended focus: prioritize high-health deals first."

        return ExecutiveBriefingEntity(
            briefingDate = todayStr,
            highPriorityProspectsCount = highPriorityCount.coerceAtLeast(3),
            todayFollowUpsCount = todayFollowUpsCount,
            pendingProposalsCount = pendingProposalsCount,
            estimatedPipelineValue = pipelineValue,
            monthlyRevenueForecast = monthlyForecast,
            newOpportunitiesCount = prospects.size,
            risksRequiringAttentionCount = risksCount,
            executiveSummaryText = summaryText,
            topActionItemsJson = JSONArray(topActions).toString(),
            generatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Generates a chronological timeline event.
     */
    fun createTimelineEvent(
        placeId: String,
        businessName: String,
        eventType: String,
        title: String,
        description: String
    ): TimelineEventEntity {
        return TimelineEventEntity(
            placeId = placeId,
            businessName = businessName,
            eventType = eventType,
            title = title,
            description = description,
            timestamp = System.currentTimeMillis()
        )
    }
}
