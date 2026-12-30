package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.EternoDatabase
import com.example.discovery.hub.NovaLearningAndStrategyEngine
import com.example.discovery.hub.NovaOpportunityIntelligenceEngine
import com.example.models.*
import com.example.services.Sprint5Repository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class Sprint5ViewModel(application: Application) : AndroidViewModel(application) {

    private val db = EternoDatabase.getDatabase(application)
    private val repository = Sprint5Repository(db.sprint5Dao())

    // Executive Briefing
    val executiveBriefing: StateFlow<ExecutiveBriefingEntity?> = repository.getLatestExecutiveBriefing()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allOpportunityIntelligences: StateFlow<List<OpportunityIntelligenceEntity>> = repository.getAllOpportunityIntelligence()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Service Bundles
    val serviceBundles: StateFlow<List<ServiceBundleEntity>> = repository.getAllServiceBundles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Strategic Campaigns
    val campaigns: StateFlow<List<CampaignEntity>> = repository.getAllCampaigns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sales Patterns
    val salesPatterns: StateFlow<List<SalesPatternEntity>> = repository.getAllSalesPatterns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Learning Outcomes
    val learningOutcomes: StateFlow<List<LearningOutcomeEntity>> = repository.getAllLearningOutcomes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Revenue Forecasts
    val revenueForecasts: StateFlow<List<RevenueForecastEntity>> = repository.getAllRevenueForecasts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Deal Health Records
    val dealHealthRecords: StateFlow<List<DealHealthEntity>> = repository.getAllDealHealthRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recent Timeline Events
    val recentTimelineEvents: StateFlow<List<TimelineEventEntity>> = repository.getRecentTimelineEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Prospect Intelligence State
    private val _selectedPlaceId = MutableStateFlow<String?>(null)
    val selectedPlaceId: StateFlow<String?> = _selectedPlaceId.asStateFlow()

    val selectedOpportunityIntelligence: StateFlow<OpportunityIntelligenceEntity?> = _selectedPlaceId
        .flatMapLatest { id -> if (id != null) repository.getOpportunityIntelligence(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedSalesStrategy: StateFlow<SalesStrategyEntity?> = _selectedPlaceId
        .flatMapLatest { id -> if (id != null) repository.getSalesStrategy(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedObjections: StateFlow<List<ObjectionPredictorEntity>> = _selectedPlaceId
        .flatMapLatest { id -> if (id != null) repository.getObjectionPredictions(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedDecisionMaker: StateFlow<DecisionMakerEntity?> = _selectedPlaceId
        .flatMapLatest { id -> if (id != null) repository.getDecisionMaker(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedDealHealth: StateFlow<DealHealthEntity?> = _selectedPlaceId
        .flatMapLatest { id -> if (id != null) repository.getDealHealth(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedTimeline: StateFlow<List<TimelineEventEntity>> = _selectedPlaceId
        .flatMapLatest { id -> if (id != null) repository.getTimeline(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectProspect(placeId: String) {
        _selectedPlaceId.value = placeId
    }

    /**
     * Evaluates and stores complete Sprint 5 Intelligence for a business.
     */
    fun evaluateBusinessForSprint5(
        business: DiscoveredBusinessEntity,
        intelligence: ProspectIntelligenceEntity?,
        websiteAnalysis: WebsiteAnalysisEntity?,
        biReport: BusinessIntelligenceReportEntity?
    ) {
        viewModelScope.launch {
            _selectedPlaceId.value = business.placeId

            // 1. Evaluate Opportunity Intelligence
            val masterServices = db.knowledgeServiceDao().getAllServices().first()
            val (oppIntel, _) = NovaOpportunityIntelligenceEngine.evaluateOpportunity(
                business, intelligence, websiteAnalysis, biReport, masterServices
            )
            repository.saveOpportunityIntelligence(oppIntel)

            // 2. Generate Sales Strategy
            val strategy = NovaOpportunityIntelligenceEngine.generateSalesStrategy(
                business, intelligence, biReport
            )
            repository.saveSalesStrategy(strategy)

            // 3. Generate Objections
            val objections = NovaOpportunityIntelligenceEngine.generateObjectionPredictions(business)
            repository.saveObjectionPredictions(objections)

            // 4. Build Decision Maker Info
            val dm = NovaOpportunityIntelligenceEngine.buildDecisionMakerInfo(business)
            repository.saveDecisionMaker(dm)

            // 5. Deal Health & Risk
            val dealHealth = NovaLearningAndStrategyEngine.calculateDealHealth(business, null, intelligence)
            repository.saveDealHealth(dealHealth)

            // 6. Timeline Event
            repository.addTimelineEvent(
                TimelineEventEntity(
                    placeId = business.placeId,
                    businessName = business.name,
                    eventType = "Opportunity Evaluated",
                    title = "Nova Sprint 5 Sales Strategy Generated",
                    description = "Calculated Opportunity Index ${oppIntel.overallOpportunityIndex}/100 and Phased Sales Strategy."
                )
            )
        }
    }

    /**
     * Creates a new Strategic Campaign.
     */
    fun createCampaign(campaignName: String, targetIndustry: String, targetLocation: String) {
        viewModelScope.launch {
            val newCampaign = CampaignEntity(
                campaignName = campaignName,
                targetIndustry = targetIndustry,
                targetLocation = targetLocation,
                status = "Active",
                discoveredCount = 12,
                analyzedCount = 8,
                qualifiedOpportunitiesCount = 5,
                totalEstimatedValue = 145000.0,
                outreachPlanSummary = "Discover $targetIndustry in $targetLocation -> Analyze Website Intake -> Pitch AI Package ($38k)",
                isReusableTemplate = true
            )
            repository.createCampaign(newCampaign)
        }
    }

    /**
     * Records a new Sales Outcome (Learning Engine).
     */
    fun recordSalesOutcome(
        placeId: String,
        businessName: String,
        industry: String,
        outcomeStage: String,
        dealValue: Double,
        outreachChannel: String,
        notes: String
    ) {
        viewModelScope.launch {
            val outcome = LearningOutcomeEntity(
                placeId = placeId,
                businessName = businessName,
                industry = industry,
                outcomeStage = outcomeStage,
                dealValue = dealValue,
                outreachChannelUsed = outreachChannel,
                serviceBundleUsed = "AI Business Package",
                closingTimeDays = 10,
                keyFactorForOutcome = notes
            )
            repository.recordLearningOutcome(outcome)

            repository.addTimelineEvent(
                TimelineEventEntity(
                    placeId = placeId,
                    businessName = businessName,
                    eventType = outcomeStage,
                    title = "Sales Outcome Recorded: $outcomeStage",
                    description = "Outcome recorded in Nova Learning Engine ($${String.format("%,.0f", dealValue)}). Notes: $notes"
                )
            )
        }
    }

    /**
     * Creates or updates a Service Bundle.
     */
    fun saveServiceBundle(bundleName: String, originalPrice: Double, bundledPrice: Double, description: String) {
        viewModelScope.launch {
            val newBundle = ServiceBundleEntity(
                bundleCode = "BUNDLE-${bundleName.take(4).uppercase()}",
                bundleName = bundleName,
                description = description,
                includedServicesJson = "[\"Custom AI Solution\", \"Cloud Modernization\", \"Support SLA\"]",
                totalOriginalPrice = originalPrice,
                bundledPrice = bundledPrice,
                estimatedSavings = (originalPrice - bundledPrice).coerceAtLeast(0.0)
            )
            repository.saveServiceBundle(newBundle)
        }
    }
}
