package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.EternoDatabase
import com.example.discovery.hub.NovaMissionControlEngine
import com.example.models.*
import com.example.services.Sprint7Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SearchResultCategory(
    val categoryName: String,
    val items: List<SearchResultItem>
)

data class SearchResultItem(
    val title: String,
    val subtitle: String,
    val detailTag: String,
    val categoryType: String,
    val placeId: String = ""
)

class Sprint7ViewModel(application: Application) : AndroidViewModel(application) {

    private val db = EternoDatabase.getDatabase(application)
    private val repository = Sprint7Repository(db)

    // State Flows
    val todayActionItems: StateFlow<List<MissionActionItemEntity>> = repository.getTodayActionItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyBriefing: StateFlow<DailyBriefingEntity?> = repository.getLatestBriefing()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val timelineEvents: StateFlow<List<MissionTimelineEventEntity>> = repository.getTodayTimelineEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val smartNotifications: StateFlow<List<SmartNotificationEntity>> = repository.getAllSmartNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val productivityMetrics: StateFlow<ProductivityMetricsEntity?> = repository.getLatestProductivityMetrics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val weeklyReflection: StateFlow<WeeklyMonthlyReflectionEntity?> = repository.getLatestReflection("Weekly")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val monthlyReflection: StateFlow<WeeklyMonthlyReflectionEntity?> = repository.getLatestReflection("Monthly")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val settings: StateFlow<MissionControlSettingsEntity?> = repository.getSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Command Center Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Combined Search Results
    val searchResults: StateFlow<List<SearchResultCategory>> = combine(
        _searchQuery,
        db.discoveryDao().getAllDiscoveredBusinesses(),
        db.sprint5Dao().getAllOpportunityIntelligence(),
        db.sprint6Dao().getAllFullProposals()
    ) { query, businesses, opps, proposals ->
        if (query.isBlank()) {
            emptyList()
        } else {
            val q = query.trim().lowercase()
            val categories = mutableListOf<SearchResultCategory>()

            // 1. Businesses
            val matchedBiz = businesses.filter { it.name.lowercase().contains(q) || it.industry.lowercase().contains(q) || it.address.lowercase().contains(q) }
            if (matchedBiz.isNotEmpty()) {
                categories.add(
                    SearchResultCategory(
                        "Businesses & Contacts",
                        matchedBiz.map { SearchResultItem(it.name, "${it.industry} • ${it.phone}", "Discovered Business", "business", it.placeId) }
                    )
                )
            }

            // 2. Opportunities
            val matchedOpps = opps.filter { it.businessName.lowercase().contains(q) || it.topServiceCategory.lowercase().contains(q) || it.nextBestAction.lowercase().contains(q) }
            if (matchedOpps.isNotEmpty()) {
                categories.add(
                    SearchResultCategory(
                        "Opportunities & Sales Strategies",
                        matchedOpps.map { SearchResultItem(it.businessName, "${it.topServiceCategory} • ${it.nextBestAction}", "Value: ${NovaMissionControlEngine.formatNaira(it.expectedProjectValue)}", "opportunity", it.placeId) }
                    )
                )
            }

            // 3. Proposals
            val matchedProps = proposals.filter { it.businessName.lowercase().contains(q) || it.proposalTitle.lowercase().contains(q) }
            if (matchedProps.isNotEmpty()) {
                categories.add(
                    SearchResultCategory(
                        "Proposals & Quotations",
                        matchedProps.map { SearchResultItem(it.proposalTitle, it.businessName, "Total: ${NovaMissionControlEngine.formatNaira(it.totalInvestmentAmount)}", "proposal", it.placeId) }
                    )
                )
            }

            categories
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        initializeData()
    }

    fun initializeData() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedSettingsIfEmpty()
            repository.seedTimelineIfEmpty()
            repository.seedNotificationsIfEmpty()
            repository.refreshMissionQueue()
            repository.generateAndSaveBriefing()
            repository.calculateAndSaveCurrentProductivity()
            repository.generateAndSaveReflection("Weekly")
            repository.generateAndSaveReflection("Monthly")
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleActionItemCompleted(item: MissionActionItemEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateActionItem(item.copy(isCompleted = !item.isCompleted))
        }
    }

    fun toggleTimelineEventCompleted(event: MissionTimelineEventEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTimelineEvent(event.copy(isCompleted = !event.isCompleted))
        }
    }

    fun addTimelineEvent(timeString: String, title: String, businessName: String, actionType: String, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            val newEvent = MissionTimelineEventEntity(
                timeString = timeString,
                title = title,
                businessName = businessName,
                actionType = actionType,
                notes = notes,
                isCompleted = false,
                scheduledDate = dateStr
            )
            repository.addTimelineEvent(newEvent)
        }
    }

    fun markNotificationAsRead(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markNotificationAsRead(id)
        }
    }

    fun saveSettings(settings: MissionControlSettingsEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveSettings(settings)
        }
    }

    fun refreshExecutiveBriefing() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.generateAndSaveBriefing()
            repository.refreshMissionQueue()
        }
    }
}
