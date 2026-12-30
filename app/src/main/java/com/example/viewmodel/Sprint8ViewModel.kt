package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.EternoDatabase
import com.example.discovery.hub.NovaAnalyticsEngine
import com.example.models.*
import com.example.services.Sprint8Repository
import com.example.services.Sprint7Repository
import com.example.services.Sprint5Repository
import com.example.services.Sprint6Repository
import com.example.services.DiscoveryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class Sprint8ViewModel(application: Application) : AndroidViewModel(application) {
    private val database = EternoDatabase.getDatabase(application)
    private val repository = Sprint8Repository(application)
    private val sprint7Repo = Sprint7Repository(database)
    private val sprint5Repo = Sprint5Repository(database.sprint5Dao())
    private val sprint6Repo = Sprint6Repository(database)
    private val discoveryRepo = DiscoveryRepository(database)

    val forecasts: StateFlow<List<Sprint8RevenueForecastEntity>> = repository.getAllForecasts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<ExecutiveGoalEntity>> = repository.getAllGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ExecutiveReportEntity>> = repository.getAllReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiInsights: StateFlow<List<AiExecutiveInsightEntity>> = repository.getAllAiInsights()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filters
    private val _selectedDateFilter = MutableStateFlow("All Time")
    val selectedDateFilter: StateFlow<String> = _selectedDateFilter.asStateFlow()

    private val _selectedIndustryFilter = MutableStateFlow("All Industries")
    val selectedIndustryFilter: StateFlow<String> = _selectedIndustryFilter.asStateFlow()

    private val _selectedLocationFilter = MutableStateFlow("All Locations")
    val selectedLocationFilter: StateFlow<String> = _selectedLocationFilter.asStateFlow()

    private val _selectedCampaignFilter = MutableStateFlow("All Campaigns")
    val selectedCampaignFilter: StateFlow<String> = _selectedCampaignFilter.asStateFlow()

    private val _selectedStageFilter = MutableStateFlow("All Stages")
    val selectedStageFilter: StateFlow<String> = _selectedStageFilter.asStateFlow()

    // Calculated Executive Metrics
    val executiveMetrics: StateFlow<NovaAnalyticsEngine.ExecutiveSummaryMetrics> = combine(
        discoveryRepo.discoveredBusinesses,
        sprint5Repo.getAllOpportunityIntelligence(),
        sprint6Repo.getAllFullProposals(),
        sprint5Repo.getAllCampaigns(),
        sprint6Repo.getAllUpcomingMeetings()
    ) { businesses, opps, proposals, campaigns, meetings ->
        var filteredOpps = opps
        if (_selectedIndustryFilter.value != "All Industries") {
            filteredOpps = filteredOpps.filter { it.topServiceCategory.contains(_selectedIndustryFilter.value, ignoreCase = true) }
        }

        NovaAnalyticsEngine.calculateExecutiveMetrics(
            businesses = businesses,
            opportunities = filteredOpps,
            proposals = proposals,
            campaigns = campaigns,
            meetings = meetings,
            followUps = emptyList()
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        NovaAnalyticsEngine.ExecutiveSummaryMetrics(
            totalDiscovered = 0, totalAnalyzed = 0, activeOpportunities = 0,
            proposalsCreated = 0, meetingsScheduled = 0, dealsWon = 0, dealsLost = 0,
            pipelineValue = 0.0, confirmedRevenue = 0.0, conversionRate = 0.0,
            winRate = 0.0, avgDealSize = 0.0, avgSalesCycleDays = 0, followUpCompletionRate = 0.0
        )
    )

    init {
        viewModelScope.launch {
            repository.initializeSprint8DataIfNeeded()
        }
    }

    fun setDateFilter(filter: String) { _selectedDateFilter.value = filter }
    fun setIndustryFilter(industry: String) { _selectedIndustryFilter.value = industry }
    fun setLocationFilter(location: String) { _selectedLocationFilter.value = location }
    fun setCampaignFilter(campaign: String) { _selectedCampaignFilter.value = campaign }
    fun setStageFilter(stage: String) { _selectedStageFilter.value = stage }

    fun addGoal(title: String, category: String, targetVal: Double, unit: String, date: String) {
        viewModelScope.launch {
            repository.saveNewGoal(
                ExecutiveGoalEntity(
                    title = title,
                    category = category,
                    targetValue = targetVal,
                    currentValue = 0.0,
                    unitSymbol = unit,
                    targetDate = date
                )
            )
        }
    }

    fun generateAndSaveReport(reportType: String) {
        viewModelScope.launch {
            val metrics = executiveMetrics.value
            val newReport = NovaAnalyticsEngine.generateExecutiveReport(reportType, metrics)
            repository.saveGeneratedReport(newReport)
        }
    }

    fun updateGoalProgress(goal: ExecutiveGoalEntity, newValue: Double) {
        viewModelScope.launch {
            val isAchieved = newValue >= goal.targetValue
            repository.updateGoal(goal.copy(currentValue = newValue, isAchieved = isAchieved))
        }
    }
}
