package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.EternoDatabase
import com.example.models.*
import com.example.services.NovaCoreRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NovaCoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NovaCoreRepository

    init {
        val database = EternoDatabase.getDatabase(application)
        repository = NovaCoreRepository(database)
    }

    // State Flows from Repository
    val companyProfile: StateFlow<CompanyProfileEntity?> = repository.companyProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val masterServices: StateFlow<List<KnowledgeServiceEntity>> = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeServices: StateFlow<List<KnowledgeServiceEntity>> = repository.activeServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<ServiceCategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pricingTiers: StateFlow<List<PricingTierEntity>> = repository.pricingTiers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val industries: StateFlow<List<IndustryServedEntity>> = repository.industries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val faqs: StateFlow<List<FaqKnowledgeEntity>> = repository.faqs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playbooks: StateFlow<List<SalesPlaybookEntity>> = repository.playbooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val objections: StateFlow<List<ObjectionHandlingEntity>> = repository.objections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val portfolioProjects: StateFlow<List<PortfolioProjectEntity>> = repository.portfolioProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val proposalTemplates: StateFlow<List<ProposalTemplateEntity>> = repository.proposalTemplates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val brandVoiceEntries: StateFlow<List<BrandVoiceEntity>> = repository.brandVoiceEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val policies: StateFlow<List<PolicyEntity>> = repository.policies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<List<NovaSettingEntity>> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Local State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSection = MutableStateFlow("Services") // "Services", "Company", "Pricing", "Industries", "FAQs", "Playbooks", "Brand Voice", "Settings"
    val selectedSection: StateFlow<String> = _selectedSection.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    private val _viewingServiceDetail = MutableStateFlow<KnowledgeServiceEntity?>(null)
    val viewingServiceDetail: StateFlow<KnowledgeServiceEntity?> = _viewingServiceDetail.asStateFlow()

    private val _isAddEditServiceDialogOpen = MutableStateFlow(false)
    val isAddEditServiceDialogOpen: StateFlow<Boolean> = _isAddEditServiceDialogOpen.asStateFlow()

    private val _serviceBeingEdited = MutableStateFlow<KnowledgeServiceEntity?>(null)
    val serviceBeingEdited: StateFlow<KnowledgeServiceEntity?> = _serviceBeingEdited.asStateFlow()

    // Unified Search Results
    val searchResults: StateFlow<List<KnowledgeSearchResult>> = _searchQuery
        .flatMapLatest { query ->
            repository.searchKnowledgeEngine(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Services based on Category and Search
    val filteredServices: StateFlow<List<KnowledgeServiceEntity>> = combine(
        masterServices,
        _selectedCategoryFilter,
        _searchQuery
    ) { services, category, query ->
        services.filter { service ->
            val matchesCategory = (category == "All" || service.category == category)
            val matchesQuery = query.isBlank() ||
                    service.serviceName.contains(query, ignoreCase = true) ||
                    service.category.contains(query, ignoreCase = true) ||
                    service.keywords.contains(query, ignoreCase = true) ||
                    service.shortDescription.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onSectionSelected(section: String) {
        _selectedSection.value = section
    }

    fun onCategoryFilterSelected(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun openServiceDetail(service: KnowledgeServiceEntity) {
        _viewingServiceDetail.value = service
    }

    fun closeServiceDetail() {
        _viewingServiceDetail.value = null
    }

    fun openAddServiceDialog() {
        _serviceBeingEdited.value = null
        _isAddEditServiceDialogOpen.value = true
    }

    fun openEditServiceDialog(service: KnowledgeServiceEntity) {
        _serviceBeingEdited.value = service
        _isAddEditServiceDialogOpen.value = true
    }

    fun closeAddEditServiceDialog() {
        _isAddEditServiceDialogOpen.value = false
        _serviceBeingEdited.value = null
    }

    fun saveService(
        serviceId: String,
        category: String,
        serviceName: String,
        shortDescription: String,
        detailedDescription: String,
        problemsSolved: String,
        benefits: String,
        deliverables: String,
        idealClientTypes: String,
        industries: String,
        startingPrice: Double,
        estimatedDeliveryTime: String,
        keywords: String,
        upsellServices: String,
        crossSellServices: String,
        salesPitch: String,
        faqs: String,
        activeStatus: Boolean
    ) {
        viewModelScope.launch {
            val autoId = if (serviceId.isBlank()) "SVC-${(100..999).random()}" else serviceId

            val service = KnowledgeServiceEntity(
                serviceId = autoId,
                category = category,
                serviceName = serviceName,
                shortDescription = shortDescription,
                detailedDescription = detailedDescription,
                problemsSolved = problemsSolved,
                benefits = benefits,
                deliverables = deliverables,
                idealClientTypes = idealClientTypes,
                industries = industries,
                startingPrice = startingPrice,
                estimatedDeliveryTime = estimatedDeliveryTime,
                keywords = keywords,
                upsellServices = upsellServices,
                crossSellServices = crossSellServices,
                salesPitch = salesPitch,
                faqs = faqs,
                activeStatus = activeStatus
            )

            repository.addService(service)
            closeAddEditServiceDialog()
        }
    }

    fun toggleServiceStatus(serviceId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleServiceActiveStatus(serviceId, currentStatus)
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            repository.deleteService(serviceId)
            if (_viewingServiceDetail.value?.serviceId == serviceId) {
                closeServiceDetail()
            }
        }
    }
}
