package com.example.database

import androidx.room.*
import com.example.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface Sprint5Dao {

    // Opportunity Intelligence
    @Query("SELECT * FROM opportunity_intelligence WHERE placeId = :placeId LIMIT 1")
    fun getOpportunityIntelligenceByPlaceId(placeId: String): Flow<OpportunityIntelligenceEntity?>

    @Query("SELECT * FROM opportunity_intelligence ORDER BY overallOpportunityIndex DESC")
    fun getAllOpportunityIntelligence(): Flow<List<OpportunityIntelligenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpportunityIntelligence(item: OpportunityIntelligenceEntity): Long

    // Sales Strategies
    @Query("SELECT * FROM sales_strategies WHERE placeId = :placeId LIMIT 1")
    fun getSalesStrategyByPlaceId(placeId: String): Flow<SalesStrategyEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalesStrategy(strategy: SalesStrategyEntity): Long

    // Objection Predictions
    @Query("SELECT * FROM objection_predictions WHERE placeId = :placeId")
    fun getObjectionPredictionsByPlaceId(placeId: String): Flow<List<ObjectionPredictorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObjectionPredictions(objections: List<ObjectionPredictorEntity>)

    // Decision Makers
    @Query("SELECT * FROM decision_makers WHERE placeId = :placeId LIMIT 1")
    fun getDecisionMakerByPlaceId(placeId: String): Flow<DecisionMakerEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDecisionMaker(decisionMaker: DecisionMakerEntity): Long

    // Service Bundles
    @Query("SELECT * FROM service_bundles ORDER BY id ASC")
    fun getAllServiceBundles(): Flow<List<ServiceBundleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceBundle(bundle: ServiceBundleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceBundles(bundles: List<ServiceBundleEntity>)

    // Strategic Campaigns
    @Query("SELECT * FROM strategic_campaigns ORDER BY createdAt DESC")
    fun getAllCampaigns(): Flow<List<CampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: CampaignEntity): Long

    @Update
    suspend fun updateCampaign(campaign: CampaignEntity)

    // Learning Outcomes
    @Query("SELECT * FROM learning_outcomes ORDER BY recordedAt DESC")
    fun getAllLearningOutcomes(): Flow<List<LearningOutcomeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningOutcome(outcome: LearningOutcomeEntity): Long

    // Sales Patterns
    @Query("SELECT * FROM sales_patterns ORDER BY evidenceCount DESC")
    fun getAllSalesPatterns(): Flow<List<SalesPatternEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalesPatterns(patterns: List<SalesPatternEntity>)

    // Deal Health
    @Query("SELECT * FROM deal_health_records WHERE placeId = :placeId LIMIT 1")
    fun getDealHealthByPlaceId(placeId: String): Flow<DealHealthEntity?>

    @Query("SELECT * FROM deal_health_records ORDER BY dealHealthScore ASC")
    fun getAllDealHealthRecords(): Flow<List<DealHealthEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDealHealth(health: DealHealthEntity): Long

    // Executive Briefings
    @Query("SELECT * FROM executive_briefings ORDER BY generatedAt DESC LIMIT 1")
    fun getLatestExecutiveBriefing(): Flow<ExecutiveBriefingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExecutiveBriefing(briefing: ExecutiveBriefingEntity): Long

    // Timeline Events
    @Query("SELECT * FROM timeline_events WHERE placeId = :placeId ORDER BY timestamp ASC")
    fun getTimelineForPlaceId(placeId: String): Flow<List<TimelineEventEntity>>

    @Query("SELECT * FROM timeline_events ORDER BY timestamp DESC LIMIT 30")
    fun getRecentTimelineEvents(): Flow<List<TimelineEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineEvent(event: TimelineEventEntity): Long

    // Revenue Forecasts
    @Query("SELECT * FROM revenue_forecasts ORDER BY id ASC")
    fun getAllRevenueForecasts(): Flow<List<RevenueForecastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevenueForecasts(forecasts: List<RevenueForecastEntity>)
}
