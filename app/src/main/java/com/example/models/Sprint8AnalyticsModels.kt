package com.example.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analytics_snapshots")
data class AnalyticsSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val periodType: String = "Monthly", // "Daily", "Weekly", "Monthly", "Quarterly"
    val totalDiscovered: Int = 0,
    val totalAnalyzed: Int = 0,
    val activeOpportunitiesCount: Int = 0,
    val proposalsCreatedCount: Int = 0,
    val meetingsScheduledCount: Int = 0,
    val dealsWonCount: Int = 0,
    val dealsLostCount: Int = 0,
    val pipelineValueGross: Double = 0.0,
    val confirmedRevenue: Double = 0.0,
    val conversionRatePercentage: Double = 0.0,
    val winRatePercentage: Double = 0.0,
    val averageDealSizeAmount: Double = 0.0,
    val averageSalesCycleDays: Int = 14,
    val followUpCompletionRatePercentage: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "executive_revenue_forecasts")
data class Sprint8RevenueForecastEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val forecastPeriod: String, // "Weekly", "Monthly", "Quarterly", "Annual"
    val periodIdentifier: String, // e.g. "2026-Q3" or "2026-08"
    val forecastedAmount: Double,
    val confirmedAmount: Double,
    val confidenceScore: Int, // 0 - 100
    val keyAssumptionsJson: String, // JSON array of strings
    val pipelineCoverageRatio: Double = 2.5,
    val riskFactorDescription: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "executive_goals")
data class ExecutiveGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "Revenue", "Meetings", "Proposals", "New Prospects", "FollowUps"
    val targetValue: Double,
    val currentValue: Double,
    val unitSymbol: String = "₦",
    val targetDate: String, // e.g. "2026-08-31"
    val isAchieved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "executive_reports")
data class ExecutiveReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportTitle: String,
    val reportType: String, // "Executive Summary", "Pipeline Report", "Revenue Report", "Campaign Report", "Opportunity Report", "Activity Report", "Weekly Report", "Monthly Report"
    val summaryText: String,
    val keyMetricsJson: String, // JSON string key-value map
    val strategicRecommendationsText: String = "",
    val generatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_executive_insights")
data class AiExecutiveInsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "Industry Growth", "Service Conversion", "Campaign Performance", "Objection Trend", "Channel Effectiveness"
    val insightText: String,
    val supportingEvidence: String,
    val confidenceScore: Int, // 0 - 100
    val recommendedAction: String,
    val isPriority: Boolean = true,
    val generatedAt: Long = System.currentTimeMillis()
)
