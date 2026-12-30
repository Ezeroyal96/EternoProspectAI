package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.EternoDatabase
import com.example.discovery.connectors.DiscoveryConnector
import com.example.models.*
import com.example.services.DiscoveryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DiscoveryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DiscoveryRepository

    init {
        val database = EternoDatabase.getDatabase(application)
        repository = DiscoveryRepository(database)
    }

    val discoveredBusinesses: StateFlow<List<DiscoveredBusinessEntity>> = repository.discoveredBusinesses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<DiscoveryTemplateEntity>> = repository.discoveryTemplates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableConnectors: List<DiscoveryConnector> = repository.getAvailableConnectors()

    // Current Discovery Parameters State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCity = MutableStateFlow("")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _selectedState = MutableStateFlow("")
    val selectedState: StateFlow<String> = _selectedState.asStateFlow()

    private val _selectedCountry = MutableStateFlow("")
    val selectedCountry: StateFlow<String> = _selectedCountry.asStateFlow()

    private val _selectedLatitude = MutableStateFlow<Double?>(null)
    val selectedLatitude: StateFlow<Double?> = _selectedLatitude.asStateFlow()

    private val _selectedLongitude = MutableStateFlow<Double?>(null)
    val selectedLongitude: StateFlow<Double?> = _selectedLongitude.asStateFlow()

    private val _selectedSearchMode = MutableStateFlow(DiscoverySearchMode.SPECIFIC_LOCATION)
    val selectedSearchMode: StateFlow<DiscoverySearchMode> = _selectedSearchMode.asStateFlow()

    private val _selectedConnector = MutableStateFlow("Google Places")
    val selectedConnector: StateFlow<String> = _selectedConnector.asStateFlow()

    private val _selectedIndustry = MutableStateFlow("All")
    val selectedIndustry: StateFlow<String> = _selectedIndustry.asStateFlow()

    private val _selectedRadiusKm = MutableStateFlow(25)
    val selectedRadiusKm: StateFlow<Int> = _selectedRadiusKm.asStateFlow()

    private val _isDiscovering = MutableStateFlow(false)
    val isDiscovering: StateFlow<Boolean> = _isDiscovering.asStateFlow()

    private val _selectedProspectPlaceId = MutableStateFlow<String?>(null)
    val selectedProspectPlaceId: StateFlow<String?> = _selectedProspectPlaceId.asStateFlow()

    private val _selectedProspectIntel = MutableStateFlow<ProspectIntelligenceEntity?>(null)
    val selectedProspectIntel: StateFlow<ProspectIntelligenceEntity?> = _selectedProspectIntel.asStateFlow()

    private val _selectedProspectBusiness = MutableStateFlow<DiscoveredBusinessEntity?>(null)
    val selectedProspectBusiness: StateFlow<DiscoveredBusinessEntity?> = _selectedProspectBusiness.asStateFlow()

    private val _selectedWebsiteAnalysis = MutableStateFlow<WebsiteAnalysisEntity?>(null)
    val selectedWebsiteAnalysis: StateFlow<WebsiteAnalysisEntity?> = _selectedWebsiteAnalysis.asStateFlow()

    private val _selectedBIReport = MutableStateFlow<BusinessIntelligenceReportEntity?>(null)
    val selectedBIReport: StateFlow<BusinessIntelligenceReportEntity?> = _selectedBIReport.asStateFlow()

    // Business Comparison State
    private val _comparisonBusinesses = MutableStateFlow<List<DiscoveredBusinessEntity>>(emptyList())
    val comparisonBusinesses: StateFlow<List<DiscoveredBusinessEntity>> = _comparisonBusinesses.asStateFlow()

    private val _comparisonItems = MutableStateFlow<List<BusinessComparisonItem>>(emptyList())
    val comparisonItems: StateFlow<List<BusinessComparisonItem>> = _comparisonItems.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        // Run initial discovery to populate Data Hub
        runDiscovery()
    }

    fun onQueryChanged(query: String) { _searchQuery.value = query }
    fun onCityChanged(city: String) { _selectedCity.value = city.trim() }
    fun onStateChanged(state: String) { _selectedState.value = state.trim() }
    fun onCountryChanged(country: String) { _selectedCountry.value = country.trim() }
    fun onLatitudeChanged(latitude: Double?) { _selectedLatitude.value = latitude }
    fun onLongitudeChanged(longitude: Double?) { _selectedLongitude.value = longitude }
    fun onSearchModeChanged(mode: DiscoverySearchMode) { _selectedSearchMode.value = mode }
    fun onConnectorChanged(connector: String) { _selectedConnector.value = connector }
    fun onIndustryChanged(industry: String) { _selectedIndustry.value = industry }
    fun onRadiusChanged(radius: Int) { _selectedRadiusKm.value = radius.coerceAtLeast(1) }

    fun buildCurrentLocation(): DiscoveryLocation {
        return DiscoveryLocation(
            country = _selectedCountry.value,
            state = _selectedState.value,
            city = _selectedCity.value,
            latitude = _selectedLatitude.value,
            longitude = _selectedLongitude.value,
            radiusKm = _selectedRadiusKm.value
        )
    }

    fun runDiscovery() {
        _isDiscovering.value = true
        _statusMessage.value = null

        viewModelScope.launch {
            try {
                val location = buildCurrentLocation()
                val criteria = DiscoveryCriteria(
                    query = _searchQuery.value,
                    industry = _selectedIndustry.value,
                    city = location.city,
                    state = location.state,
                    country = location.country,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    radiusKm = location.radiusKm,
                    connectorName = _selectedConnector.value,
                    searchMode = _selectedSearchMode.value,
                    location = location
                )
                val results = repository.executeDiscovery(criteria)
                val summaryLocation = listOfNotNull(location.city.takeIf { it.isNotBlank() }, location.state.takeIf { it.isNotBlank() }, location.country.takeIf { it.isNotBlank() }).joinToString(", ")
                _statusMessage.value = if (results.isEmpty()) {
                    if (summaryLocation.isNotBlank()) {
                        "Google Places returned 0 businesses for $summaryLocation."
                    } else {
                        "Google Places returned 0 businesses for the current search."
                    }
                } else {
                    "Google Places returned ${results.size} businesses. Nova Data Hub stored them and completed duplicate checks."
                }
            } catch (e: Exception) {
                val detailedMessage = e.message ?: "Discovery execution failed."
                android.util.Log.e("DiscoveryViewModel", detailedMessage)
                _statusMessage.value = detailedMessage
            } finally {
                _isDiscovering.value = false
            }
        }
    }

    fun applyTemplate(template: DiscoveryTemplateEntity) {
        _selectedIndustry.value = template.industry
        _searchQuery.value = template.defaultKeywords
        runDiscovery()
    }

    fun selectProspectForProfile(business: DiscoveredBusinessEntity) {
        _selectedProspectBusiness.value = business
        _selectedProspectPlaceId.value = business.placeId

        viewModelScope.launch {
            val intel = repository.getProspectIntelligence(business.placeId)
            _selectedProspectIntel.value = intel

            // Load or generate website analysis & BI report
            val pair = repository.runWebsiteAnalysis(business)
            _selectedWebsiteAnalysis.value = pair.first
            _selectedBIReport.value = pair.second
        }
    }

    fun triggerWebsiteAnalysis(business: DiscoveredBusinessEntity) {
        viewModelScope.launch {
            _statusMessage.value = "Nova Website Engine inspecting ${business.website}..."
            val pair = repository.runWebsiteAnalysis(business)
            _selectedWebsiteAnalysis.value = pair.first
            _selectedBIReport.value = pair.second
            _statusMessage.value = "Website Analysis & Business Intelligence Report generated for ${business.name}."
        }
    }

    fun toggleBusinessForComparison(business: DiscoveredBusinessEntity) {
        val currentList = _comparisonBusinesses.value.toMutableList()
        val existing = currentList.firstOrNull { it.placeId == business.placeId }
        if (existing != null) {
            currentList.remove(existing)
        } else {
            if (currentList.size < 4) {
                currentList.add(business)
            } else {
                _statusMessage.value = "Comparison limit reached (Max 4 businesses)."
                return
            }
        }
        _comparisonBusinesses.value = currentList

        // Rebuild comparison items
        viewModelScope.launch {
            val items = mutableListOf<BusinessComparisonItem>()
            for (b in currentList) {
                val intel = repository.getProspectIntelligence(b.placeId)
                val pair = repository.runWebsiteAnalysis(b)
                items.add(BusinessComparisonItem(b, intel, pair.first, pair.second))
            }
            _comparisonItems.value = items
        }
    }

    fun clearComparison() {
        _comparisonBusinesses.value = emptyList()
        _comparisonItems.value = emptyList()
    }

    fun clearSelectedProspect() {
        _selectedProspectBusiness.value = null
        _selectedProspectPlaceId.value = null
        _selectedProspectIntel.value = null
        _selectedWebsiteAnalysis.value = null
        _selectedBIReport.value = null
    }

    fun saveCustomTemplate(name: String, industry: String, category: String, keywords: String) {
        viewModelScope.launch {
            repository.createCustomTemplate(name, industry, category, keywords)
            _statusMessage.value = "Custom Template '$name' saved to Nova Discovery templates."
        }
    }

    fun toggleSearchFavorite(id: Long, isFav: Boolean) {
        viewModelScope.launch {
            repository.toggleSearchFavorite(id, isFav)
        }
    }

    fun promoteToOpportunity(business: DiscoveredBusinessEntity, intel: ProspectIntelligenceEntity) {
        viewModelScope.launch {
            repository.promoteProspectToOpportunity(business, intel)
            _statusMessage.value = "${business.name} successfully promoted to Active Opportunity with ${intel.topChannel1} outreach sequence."
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
