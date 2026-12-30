package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.EternoDatabase
import com.example.models.*
import com.example.services.Sprint6Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class Sprint6ViewModel(application: Application) : AndroidViewModel(application) {

    private val db = EternoDatabase.getDatabase(application)
    private val repository = Sprint6Repository(db)

    // Active Selected Prospect State
    private val _selectedBusiness = MutableStateFlow<DiscoveredBusinessEntity?>(null)
    val selectedBusiness: StateFlow<DiscoveredBusinessEntity?> = _selectedBusiness.asStateFlow()

    // 1. DRAFTS
    val allDrafts: StateFlow<List<CommunicationDraftEntity>> = repository.getAllDrafts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedProspectDrafts: StateFlow<List<CommunicationDraftEntity>> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(emptyList())
            else repository.getDraftsForProspect(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. COACH SESSIONS
    val latestCoachSession: StateFlow<CoachSessionEntity?> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(null)
            else repository.getLatestCoachSession(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 3. SMART REPLIES
    val selectedProspectSmartReplies: StateFlow<List<SmartReplyEntity>> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(emptyList())
            else repository.getSmartRepliesForProspect(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 4. TIMELINE
    val selectedProspectTimeline: StateFlow<List<RelationshipTimelineRecordEntity>> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(emptyList())
            else repository.getTimelineForProspect(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 5. MEETING BRIEFS
    val latestMeetingBrief: StateFlow<MeetingBriefEntity?> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(null)
            else repository.getLatestMeetingBrief(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val upcomingMeetings: StateFlow<List<MeetingBriefEntity>> = repository.getAllUpcomingMeetings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 6. FULL PROPOSALS
    val latestFullProposal: StateFlow<FullProposalDocumentEntity?> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(null)
            else repository.getLatestProposalForProspect(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allFullProposals: StateFlow<List<FullProposalDocumentEntity>> = repository.getAllFullProposals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 7. FOLLOW-UP INTEL
    val followUpIntel: StateFlow<FollowUpIntelligenceEntity?> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(null)
            else repository.getFollowUpIntel(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 8. HEALTH RECORDS
    val relationshipHealth: StateFlow<RelationshipHealthRecordEntity?> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(null)
            else repository.getHealthRecord(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 9. PLAYBOOKS
    val allPlaybooks: StateFlow<List<IndustryPlaybookConfigEntity>> = repository.getAllPlaybooks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 10. KNOWLEDGE GAPS
    val openKnowledgeGaps: StateFlow<List<KnowledgeGapRecordEntity>> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) repository.getAllOpenKnowledgeGaps()
            else repository.getOpenKnowledgeGapsForProspect(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 11. WORKFLOW
    val latestWorkflowStage: StateFlow<WorkflowStageRecordEntity?> = _selectedBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(null)
            else repository.getLatestWorkflowStage(biz.placeId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val recentWorkflowChanges: StateFlow<List<WorkflowStageRecordEntity>> = repository.getAllRecentWorkflowChanges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedPlaybooksIfEmpty()
        }
    }

    fun selectProspect(business: DiscoveredBusinessEntity) {
        _selectedBusiness.value = business
        runSuiteEvaluations(business)
    }

    fun runSuiteEvaluations(business: DiscoveredBusinessEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val placeId = business.placeId

            // Fetch contextual records
            val intel = db.discoveryDao().getProspectIntelligenceByPlaceId(placeId)
            val webAnalysis = db.discoveryDao().getWebsiteAnalysisByPlaceId(placeId)
            val oppIntel = db.sprint5Dao().getOpportunityIntelligenceByPlaceId(placeId).firstOrNull()

            // 1. Generate Coach Session if missing
            if (repository.getLatestCoachSession(placeId).firstOrNull() == null) {
                repository.generateCoachSession(business, intel, webAnalysis, oppIntel)
            }

            // 2. Generate Meeting Brief if missing
            if (repository.getLatestMeetingBrief(placeId).firstOrNull() == null) {
                repository.generateMeetingBrief(business, intel, webAnalysis)
            }

            // 3. Generate Full Proposal if missing
            if (repository.getLatestProposalForProspect(placeId).firstOrNull() == null) {
                repository.generateFullProposal(business, intel, webAnalysis)
            }

            // 4. Evaluate Follow-up Intel
            if (repository.getFollowUpIntel(placeId).firstOrNull() == null) {
                repository.evaluateFollowUp(business, null)
            }

            // 5. Evaluate Health
            val timeline = repository.getTimelineForProspect(placeId).first()
            if (repository.getHealthRecord(placeId).firstOrNull() == null) {
                repository.evaluateHealth(business, timeline)
            }

            // 6. Detect Knowledge Gaps
            repository.detectAndSaveKnowledgeGaps(business, intel, webAnalysis)

            // 7. Ensure initial Workflow Stage
            if (repository.getLatestWorkflowStage(placeId).firstOrNull() == null) {
                repository.transitionWorkflowStage(
                    placeId, business.name, "", "Discover Prospect", "Initial prospect registration in suite."
                )
            }
        }
    }

    // TRIGGER ACTIONS
    fun generateDraft(draftType: String, recipientName: String = "Management") {
        val biz = _selectedBusiness.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val intel = db.discoveryDao().getProspectIntelligenceByPlaceId(biz.placeId)
            val webAnalysis = db.discoveryDao().getWebsiteAnalysisByPlaceId(biz.placeId)
            val oppIntel = db.sprint5Dao().getOpportunityIntelligenceByPlaceId(biz.placeId).firstOrNull()

            repository.generateAndSaveDraft(biz, intel, webAnalysis, oppIntel, draftType, recipientName)
        }
    }

    fun generateSmartReply(receivedMessage: String, category: String) {
        val biz = _selectedBusiness.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.generateSmartReply(biz.placeId, biz.name, receivedMessage, category)
        }
    }

    fun addTimelineRecord(eventType: String, title: String, summary: String, stage: String = "In Progress") {
        val biz = _selectedBusiness.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val record = RelationshipTimelineRecordEntity(
                placeId = biz.placeId,
                businessName = biz.name,
                eventType = eventType,
                title = title,
                summary = summary,
                salesStage = stage
            )
            repository.addTimelineRecord(record)

            // Re-evaluate health after new timeline activity
            val timeline = repository.getTimelineForProspect(biz.placeId).first()
            repository.evaluateHealth(biz, timeline)
        }
    }

    fun transitionWorkflowStage(toStage: String, reason: String) {
        val biz = _selectedBusiness.value ?: return
        val currentStage = latestWorkflowStage.value?.currentStage ?: "Discover Prospect"
        viewModelScope.launch(Dispatchers.IO) {
            repository.transitionWorkflowStage(
                biz.placeId, biz.name, currentStage, toStage, reason
            )
            addTimelineRecord("SalesStageChange", "Stage Moved to $toStage", reason, toStage)
        }
    }

    fun updateDraft(draft: CommunicationDraftEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDraft(draft)
        }
    }

    fun updateProposal(proposal: FullProposalDocumentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateFullProposal(proposal)
        }
    }

    fun updatePlaybook(playbook: IndustryPlaybookConfigEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePlaybook(playbook)
        }
    }

    fun resolveKnowledgeGap(gap: KnowledgeGapRecordEntity, answer: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateKnowledgeGap(
                gap.copy(isResolved = true, resolvedAnswer = answer)
            )
        }
    }
}
