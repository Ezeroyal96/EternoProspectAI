package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.EternoDatabase
import com.example.models.*
import com.example.services.EternoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EternoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EternoRepository

    init {
        val database = EternoDatabase.getDatabase(application)
        repository = EternoRepository(database)
    }

    val businesses: StateFlow<List<Business>> = repository.allBusinesses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val opportunities: StateFlow<List<Opportunity>> = repository.allOpportunities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followUps: StateFlow<List<FollowUp>> = repository.allFollowUps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<NovaMemory>> = repository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val proposals: StateFlow<List<Proposal>> = repository.allProposals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.chatHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pipelineValue: StateFlow<Double> = repository.totalPipelineValue
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _isNovaThinking = MutableStateFlow(false)
    val isNovaThinking: StateFlow<Boolean> = _isNovaThinking.asStateFlow()

    private val _askNovaInput = MutableStateFlow("")
    val askNovaInput: StateFlow<String> = _askNovaInput.asStateFlow()

    fun onAskNovaInputChanged(text: String) {
        _askNovaInput.value = text
    }

    fun submitAskNova(customPrompt: String? = null) {
        val query = customPrompt ?: _askNovaInput.value
        if (query.isBlank()) return

        _askNovaInput.value = ""
        _isNovaThinking.value = true

        viewModelScope.launch {
            try {
                repository.sendUserMessageAndAskNova(query)
            } finally {
                _isNovaThinking.value = false
            }
        }
    }

    fun toggleFollowUp(id: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleFollowUpCompletion(id, currentStatus)
        }
    }

    fun addNewBusiness(name: String, industry: String, location: String, website: String) {
        viewModelScope.launch {
            val business = Business(
                name = name,
                industry = industry,
                location = location,
                website = website,
                techStack = "Modern Web, Node.js, CloudFront",
                leadScore = (85..98).random(),
                status = "Discovered",
                recommendedService = "AI Enterprise Automation & Software Modernization",
                estimatedRevenue = "\$5M - \$15M",
                notes = "Discovered by Anthony via Nova Market Telemetry."
            )
            repository.addBusiness(business)

            // Auto-ask Nova to evaluate this new prospect
            repository.sendUserMessageAndAskNova("Nova, please evaluate our newly added business: $name ($website) in $industry.")
        }
    }

    fun addFollowUpTask(prospectName: String, title: String, priority: String, dueDate: String) {
        viewModelScope.launch {
            val followUp = FollowUp(
                prospectName = prospectName,
                title = title,
                category = "Meeting / Call",
                priority = priority,
                dueDate = dueDate,
                completed = false,
                notes = "Scheduled via Eterno Prospect AI Workspace."
            )
            repository.addFollowUp(followUp)
        }
    }

    fun updateOpportunityStage(id: Long, stage: String) {
        viewModelScope.launch {
            val current = opportunities.value.firstOrNull { it.id == id } ?: return@launch
            repository.updateOpportunityStage(id, stage, current.probability)
        }
    }

    fun addOpportunity(opportunity: Opportunity) {
        viewModelScope.launch {
            repository.addOpportunity(opportunity)
        }
    }

    fun generateQuickProposal(opportunity: Opportunity) {
        viewModelScope.launch {
            val proposal = Proposal(
                clientName = opportunity.businessName,
                projectTitle = "Eterno Tech Solution for " + opportunity.serviceRequested,
                serviceCategory = opportunity.serviceRequested,
                totalAmount = opportunity.estimatedValue,
                summary = "Bespoke engineering proposal developed by Nova AI for " + opportunity.businessName + ".",
                deliverables = "1. Full Scope Engineering Architecture\n2. 24/7 Managed Cloud Infrastructure\n3. Bi-weekly Sprint Releases\n4. Dedicated SLA Support",
                timelineWeeks = 6,
                status = "Draft"
            )
            repository.addProposal(proposal)

            repository.sendUserMessageAndAskNova("Draft a short executive proposal summary for " + opportunity.businessName + " valued at \$" + opportunity.estimatedValue.toInt() + ".")
        }
    }
}
