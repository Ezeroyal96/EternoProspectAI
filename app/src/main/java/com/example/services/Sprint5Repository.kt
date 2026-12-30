package com.example.services

import com.example.database.Sprint5Dao
import com.example.models.*
import kotlinx.coroutines.flow.Flow

class Sprint5Repository(private val dao: Sprint5Dao) {

    // Opportunity Intelligence
    fun getOpportunityIntelligence(placeId: String): Flow<OpportunityIntelligenceEntity?> =
        dao.getOpportunityIntelligenceByPlaceId(placeId)

    fun getAllOpportunityIntelligence(): Flow<List<OpportunityIntelligenceEntity>> =
        dao.getAllOpportunityIntelligence()

    suspend fun saveOpportunityIntelligence(item: OpportunityIntelligenceEntity): Long =
        dao.insertOpportunityIntelligence(item)

    // Sales Strategy
    fun getSalesStrategy(placeId: String): Flow<SalesStrategyEntity?> =
        dao.getSalesStrategyByPlaceId(placeId)

    suspend fun saveSalesStrategy(strategy: SalesStrategyEntity): Long =
        dao.insertSalesStrategy(strategy)

    // Objections
    fun getObjectionPredictions(placeId: String): Flow<List<ObjectionPredictorEntity>> =
        dao.getObjectionPredictionsByPlaceId(placeId)

    suspend fun saveObjectionPredictions(objections: List<ObjectionPredictorEntity>) =
        dao.insertObjectionPredictions(objections)

    // Decision Maker
    fun getDecisionMaker(placeId: String): Flow<DecisionMakerEntity?> =
        dao.getDecisionMakerByPlaceId(placeId)

    suspend fun saveDecisionMaker(dm: DecisionMakerEntity): Long =
        dao.insertDecisionMaker(dm)

    // Service Bundles
    fun getAllServiceBundles(): Flow<List<ServiceBundleEntity>> =
        dao.getAllServiceBundles()

    suspend fun saveServiceBundle(bundle: ServiceBundleEntity): Long =
        dao.insertServiceBundle(bundle)

    // Strategic Campaigns
    fun getAllCampaigns(): Flow<List<CampaignEntity>> =
        dao.getAllCampaigns()

    suspend fun createCampaign(campaign: CampaignEntity): Long =
        dao.insertCampaign(campaign)

    suspend fun updateCampaign(campaign: CampaignEntity) =
        dao.updateCampaign(campaign)

    // Learning & Patterns
    fun getAllLearningOutcomes(): Flow<List<LearningOutcomeEntity>> =
        dao.getAllLearningOutcomes()

    suspend fun recordLearningOutcome(outcome: LearningOutcomeEntity): Long =
        dao.insertLearningOutcome(outcome)

    fun getAllSalesPatterns(): Flow<List<SalesPatternEntity>> =
        dao.getAllSalesPatterns()

    // Deal Health
    fun getDealHealth(placeId: String): Flow<DealHealthEntity?> =
        dao.getDealHealthByPlaceId(placeId)

    fun getAllDealHealthRecords(): Flow<List<DealHealthEntity>> =
        dao.getAllDealHealthRecords()

    suspend fun saveDealHealth(health: DealHealthEntity): Long =
        dao.insertDealHealth(health)

    // Executive Briefings
    fun getLatestExecutiveBriefing(): Flow<ExecutiveBriefingEntity?> =
        dao.getLatestExecutiveBriefing()

    suspend fun saveExecutiveBriefing(briefing: ExecutiveBriefingEntity): Long =
        dao.insertExecutiveBriefing(briefing)

    // Timeline Events
    fun getTimeline(placeId: String): Flow<List<TimelineEventEntity>> =
        dao.getTimelineForPlaceId(placeId)

    fun getRecentTimelineEvents(): Flow<List<TimelineEventEntity>> =
        dao.getRecentTimelineEvents()

    suspend fun addTimelineEvent(event: TimelineEventEntity): Long =
        dao.insertTimelineEvent(event)

    // Revenue Forecasts
    fun getAllRevenueForecasts(): Flow<List<RevenueForecastEntity>> =
        dao.getAllRevenueForecasts()
}
