package com.example.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity for detailed service evaluation per prospect.
 */
@Entity(tableName = "opportunity_intelligence")
data class OpportunityIntelligenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: String,
    val businessName: String,
    val overallOpportunityIndex: Int = 85, // 0 - 100
    val topServiceCategory: String = "Artificial Intelligence",
    
    // Revenue Estimation
    val minProjectValue: Double = 15000.0,
    val expectedProjectValue: Double = 35000.0,
    val maxProjectValue: Double = 65000.0,
    val upsellPotential: String = "Managed DevSecOps Retainer ($2,500/mo)",
    val crossSellPotential: String = "Real-time Streaming Analytics (SVC-006)",
    val lifetimeCustomerPotential: Double = 120000.0,
    
    // Priority Queue & Status
    val priorityGroup: String = "Contact Today", // "Contact Today", "Follow Up", "Send Proposal", "Schedule Meeting", "Monitor", "Low Priority"
    val nextBestAction: String = "Schedule 15-minute live demo of AI Chatbot intake",
    val nextBestActionReasoning: String = "High website load times and missing contact forms indicate immediate loss of warm website leads.",
    
    // Service Evaluations JSON Array
    val serviceEvaluationsJson: String = "[]",
    val evaluatedAt: Long = System.currentTimeMillis()
)

/**
 * Data model for individual service evaluation under Opportunity Intelligence.
 */
data class ServiceEvaluationItem(
    val serviceId: String,
    val serviceName: String,
    val relevanceScore: Int, // 0-100
    val confidenceScore: Int, // 0-100
    val businessNeedScore: Int, // 0-100
    val estimatedBusinessImpact: String,
    val urgency: String, // "High", "Medium", "Low"
    val evidence: String,
    val missingInformation: String,
    val suggestedVerification: String,
    val priority: String // "Critical", "High", "Medium", "Standard"
)

/**
 * Entity storing phased sales strategy for a prospect.
 */
@Entity(tableName = "sales_strategies")
data class SalesStrategyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: String,
    val businessName: String,
    val firstOffer: String = "Website Performance Audit & AI Intake Chatbot",
    val secondOffer: String = "Custom Cloud Microservice Infrastructure",
    val thirdOffer: String = "Managed DevSecOps & Enterprise Security Retainer",
    val longTermOpportunities: String = "Predictive AI Analytics & Dedicated Mobile Client Portal",
    val bestConversationStarter: String = "Mention their fast growth in regional market vs 3.2s website load bottleneck.",
    val bestValueProposition: String = "Eterno Tech delivers 99.99% cloud uptime and 24/7 AI client intake with 100% IP code ownership.",
    val recommendedSalesSequence: String = "1. Cold Intro Email -> 2. WhatsApp Demo Video -> 3. Executive Discovery Call -> 4. Custom Proposal",
    val sequenceRationale: String = "Technical decision makers respond 3x better to short video proof before committing to a meeting.",
    val createdDate: Long = System.currentTimeMillis()
)

/**
 * Entity for predicted objections and handling strategies.
 */
@Entity(tableName = "objection_predictions")
data class ObjectionPredictorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: String,
    val predictedObjection: String,
    val rootConcern: String,
    val suggestedResponse: String,
    val supportingEvidence: String,
    val relevantPortfolioExample: String,
    val suggestedFollowUpQuestion: String
)

/**
 * Entity for Decision Maker Intelligence.
 */
@Entity(tableName = "decision_makers")
data class DecisionMakerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: String,
    val businessName: String,
    val identifiedName: String = "Marcus Vance",
    val titleRole: String = "Chief Technology Officer / VP IT",
    val preferredCommunicationChannel: String = "WhatsApp / Email",
    val preferredContactTime: String = "Tuesday - Thursday Mornings (9am - 11am)",
    val notes: String = "Prioritizes system SLA guarantees over upfront pricing. Prefers technical whitepapers.",
    val lastInteractionDate: Long = System.currentTimeMillis()
)

/**
 * Entity for Configurable Service Bundles.
 */
@Entity(tableName = "service_bundles")
data class ServiceBundleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bundleCode: String, // e.g. "BUNDLE-GROWTH"
    val bundleName: String, // "Digital Growth Package"
    val description: String,
    val includedServicesJson: String, // JSON array of service IDs or names
    val totalOriginalPrice: Double,
    val bundledPrice: Double,
    val estimatedSavings: Double,
    val isEditable: Boolean = true
)

/**
 * Entity for Strategic Campaigns.
 */
@Entity(tableName = "strategic_campaigns")
data class CampaignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val campaignName: String, // e.g. "Hotels in Port Harcourt"
    val targetIndustry: String,
    val targetLocation: String,
    val status: String = "Active", // "Draft", "Active", "Completed", "Paused"
    val discoveredCount: Int = 0,
    val analyzedCount: Int = 0,
    val qualifiedOpportunitiesCount: Int = 0,
    val totalEstimatedValue: Double = 0.0,
    val outreachPlanSummary: String = "Discover hotels -> Analyze website intake -> Group prospects -> Send personalized AI WhatsApp intro",
    val createdAt: Long = System.currentTimeMillis(),
    val isReusableTemplate: Boolean = true
)

/**
 * Entity for Sales Learning Outcomes.
 */
@Entity(tableName = "learning_outcomes")
data class LearningOutcomeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: String,
    val businessName: String,
    val industry: String,
    val outcomeStage: String, // "Won", "Lost", "No response", "Proposal accepted", "Proposal rejected", "Meeting booked", "Follow-up completed"
    val dealValue: Double = 0.0,
    val outreachChannelUsed: String = "Email",
    val serviceBundleUsed: String = "Digital Growth Package",
    val closingTimeDays: Int = 14,
    val keyFactorForOutcome: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for Sales Pattern Trends.
 */
@Entity(tableName = "sales_patterns")
data class SalesPatternEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patternCategory: String, // "Top Industry", "Top Channel", "Top Bundle", "Closing Speed"
    val title: String,
    val metricValue: String,
    val evidenceCount: Int,
    val explanation: String,
    val confidenceLevel: String = "High",
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for Deal Health Score & Risk Intelligence.
 */
@Entity(tableName = "deal_health_records")
data class DealHealthEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: String,
    val businessName: String,
    val dealHealthScore: Int = 88, // 0 - 100
    val engagementScore: Int = 90,
    val communicationQualityScore: Int = 85,
    val proposalProgressScore: Int = 95,
    val relationshipStrengthScore: Int = 80,
    val followUpQualityScore: Int = 90,
    val riskLevel: String = "Low", // "Low", "Medium", "High", "Critical"
    val risksDetectedJson: String = "[\"Website analysis is 12 days old\", \"Follow-up due in 24h\"]",
    val recommendedMitigationSteps: String = "Send quick project timeline confirmation via WhatsApp.",
    val calculatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for AI Executive Briefings.
 */
@Entity(tableName = "executive_briefings")
data class ExecutiveBriefingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val briefingDate: String, // e.g. "2026-07-24"
    val highPriorityProspectsCount: Int = 5,
    val todayFollowUpsCount: Int = 3,
    val pendingProposalsCount: Int = 2,
    val estimatedPipelineValue: Double = 208000.0,
    val monthlyRevenueForecast: Double = 75000.0,
    val newOpportunitiesCount: Int = 4,
    val risksRequiringAttentionCount: Int = 2,
    val executiveSummaryText: String = "Anthony, today you have 5 high-priority prospects queued. 2 proposals are awaiting final review with $163k total potential.",
    val topActionItemsJson: String = "[\"Call Marcus Vance (Apex Logistics) at 2:00 PM\", \"Send security whitepaper to Sarah Jenkins (BlueFin)\", \"Launch 'Hotels in Port Harcourt' campaign\"]",
    val generatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity for Prospect Opportunity Activity Timeline.
 */
@Entity(tableName = "timeline_events")
data class TimelineEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val placeId: String,
    val businessName: String,
    val eventType: String, // "Business Discovered", "Website Analyzed", "Opportunity Generated", "Proposal Created", "First Contact", "Follow-up", "Meeting", "Negotiation", "Won", "Lost"
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Entity for Revenue Forecasts.
 */
@Entity(tableName = "revenue_forecasts")
data class RevenueForecastEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timeframe: String, // "Weekly", "Monthly", "Quarterly", "Annual"
    val pipelineForecast: Double,
    val confirmedRevenue: Double,
    val weightedForecast: Double, // pipelineForecast * probability
    val targetGoal: Double,
    val forecastNotes: String,
    val calculatedAt: Long = System.currentTimeMillis()
)
