package com.example.services

import com.example.database.EternoDatabase
import com.example.database.Sprint6Dao
import com.example.discovery.hub.NovaCommunicationEngine
import com.example.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

class Sprint6Repository(
    private val db: EternoDatabase
) {
    private val dao: Sprint6Dao = db.sprint6Dao()

    // 1. DRAFTS
    fun getDraftsForProspect(placeId: String): Flow<List<CommunicationDraftEntity>> =
        dao.getDraftsForProspect(placeId)

    fun getAllDrafts(): Flow<List<CommunicationDraftEntity>> =
        dao.getAllDrafts()

    suspend fun generateAndSaveDraft(
        business: DiscoveredBusinessEntity,
        intelligence: ProspectIntelligenceEntity?,
        websiteAnalysis: WebsiteAnalysisEntity?,
        oppIntel: OpportunityIntelligenceEntity?,
        draftType: String,
        recipientName: String = "Management"
    ): CommunicationDraftEntity {
        val draft = NovaCommunicationEngine.ProposalAgent.generateDraft(
            business, intelligence, websiteAnalysis, oppIntel, draftType, recipientName
        )
        val id = dao.insertDraft(draft)
        return draft.copy(id = id)
    }

    suspend fun updateDraft(draft: CommunicationDraftEntity) =
        dao.updateDraft(draft)

    suspend fun deleteDraft(id: Long) =
        dao.deleteDraft(id)

    // 2. COACH SESSIONS
    fun getLatestCoachSession(placeId: String): Flow<CoachSessionEntity?> =
        dao.getLatestCoachSession(placeId)

    fun getAllCoachSessions(): Flow<List<CoachSessionEntity>> =
        dao.getAllCoachSessions()

    suspend fun generateCoachSession(
        business: DiscoveredBusinessEntity,
        intelligence: ProspectIntelligenceEntity?,
        websiteAnalysis: WebsiteAnalysisEntity?,
        oppIntel: OpportunityIntelligenceEntity?
    ): CoachSessionEntity {
        val session = NovaCommunicationEngine.ConversationCoachAgent.generateCoachSession(
            business, intelligence, websiteAnalysis, oppIntel
        )
        val id = dao.insertCoachSession(session)
        return session.copy(id = id)
    }

    // 3. SMART REPLIES
    fun getSmartRepliesForProspect(placeId: String): Flow<List<SmartReplyEntity>> =
        dao.getSmartRepliesForProspect(placeId)

    fun getAllSmartReplies(): Flow<List<SmartReplyEntity>> =
        dao.getAllSmartReplies()

    suspend fun generateSmartReply(
        placeId: String,
        businessName: String,
        receivedMessage: String,
        messageCategory: String = "Pricing"
    ): SmartReplyEntity {
        val reply = NovaCommunicationEngine.SmartReplyAssistant.generateSmartReply(
            placeId, businessName, receivedMessage, messageCategory
        )
        val id = dao.insertSmartReply(reply)
        return reply.copy(id = id)
    }

    // 4. RELATIONSHIP TIMELINE
    fun getTimelineForProspect(placeId: String): Flow<List<RelationshipTimelineRecordEntity>> =
        dao.getTimelineForProspect(placeId)

    fun getAllTimelineRecords(): Flow<List<RelationshipTimelineRecordEntity>> =
        dao.getAllTimelineRecords()

    suspend fun addTimelineRecord(record: RelationshipTimelineRecordEntity): Long =
        dao.insertTimelineRecord(record)

    // 5. MEETING BRIEFS
    fun getLatestMeetingBrief(placeId: String): Flow<MeetingBriefEntity?> =
        dao.getLatestMeetingBrief(placeId)

    fun getAllUpcomingMeetings(): Flow<List<MeetingBriefEntity>> =
        dao.getAllUpcomingMeetings()

    suspend fun generateMeetingBrief(
        business: DiscoveredBusinessEntity,
        intelligence: ProspectIntelligenceEntity?,
        websiteAnalysis: WebsiteAnalysisEntity?
    ): MeetingBriefEntity {
        val brief = NovaCommunicationEngine.MeetingAssistantEngine.generateMeetingBrief(
            business, intelligence, websiteAnalysis
        )
        val id = dao.insertMeetingBrief(brief)
        return brief.copy(id = id)
    }

    suspend fun updateMeetingBrief(brief: MeetingBriefEntity) =
        dao.updateMeetingBrief(brief)

    // 6. FULL PROPOSALS
    fun getLatestProposalForProspect(placeId: String): Flow<FullProposalDocumentEntity?> =
        dao.getLatestProposalForProspect(placeId)

    fun getAllFullProposals(): Flow<List<FullProposalDocumentEntity>> =
        dao.getAllFullProposals()

    suspend fun generateFullProposal(
        business: DiscoveredBusinessEntity,
        intelligence: ProspectIntelligenceEntity?,
        websiteAnalysis: WebsiteAnalysisEntity?
    ): FullProposalDocumentEntity {
        val proposal = NovaCommunicationEngine.ProposalIntelligenceEngine.generateFullProposal(
            business, intelligence, websiteAnalysis
        )
        val id = dao.insertFullProposal(proposal)
        return proposal.copy(id = id)
    }

    suspend fun updateFullProposal(proposal: FullProposalDocumentEntity) =
        dao.updateFullProposal(proposal)

    // 7. FOLLOW-UP INTEL
    fun getFollowUpIntel(placeId: String): Flow<FollowUpIntelligenceEntity?> =
        dao.getFollowUpIntel(placeId)

    fun getAllFollowUpIntels(): Flow<List<FollowUpIntelligenceEntity>> =
        dao.getAllFollowUpIntels()

    suspend fun evaluateFollowUp(
        business: DiscoveredBusinessEntity,
        lastInteraction: RelationshipTimelineRecordEntity?
    ): FollowUpIntelligenceEntity {
        val intel = NovaCommunicationEngine.FollowUpIntelligenceEngine.evaluateFollowUp(
            business, lastInteraction
        )
        val id = dao.insertFollowUpIntel(intel)
        return intel.copy(id = id)
    }

    // 8. RELATIONSHIP HEALTH
    fun getHealthRecord(placeId: String): Flow<RelationshipHealthRecordEntity?> =
        dao.getHealthRecord(placeId)

    fun getAllHealthRecords(): Flow<List<RelationshipHealthRecordEntity>> =
        dao.getAllHealthRecords()

    suspend fun evaluateHealth(
        business: DiscoveredBusinessEntity,
        timelineRecords: List<RelationshipTimelineRecordEntity>
    ): RelationshipHealthRecordEntity {
        val record = NovaCommunicationEngine.RelationshipManagerEngine.evaluateHealth(
            business, timelineRecords
        )
        val id = dao.insertHealthRecord(record)
        return record.copy(id = id)
    }

    // 9. PLAYBOOKS
    fun getPlaybookByIndustry(industryKey: String): Flow<IndustryPlaybookConfigEntity?> =
        dao.getPlaybookByIndustry(industryKey)

    fun getAllPlaybooks(): Flow<List<IndustryPlaybookConfigEntity>> =
        dao.getAllPlaybooks()

    suspend fun seedPlaybooksIfEmpty() {
        val existing = dao.getAllPlaybooks().first()
        if (existing.isEmpty()) {
            val defaults = NovaCommunicationEngine.SalesPlaybookEngine.getDefaultPlaybooks()
            dao.insertPlaybooks(defaults)
        }
    }

    suspend fun updatePlaybook(playbook: IndustryPlaybookConfigEntity) =
        dao.updatePlaybook(playbook)

    // 10. KNOWLEDGE GAPS
    fun getOpenKnowledgeGapsForProspect(placeId: String): Flow<List<KnowledgeGapRecordEntity>> =
        dao.getOpenKnowledgeGapsForProspect(placeId)

    fun getAllOpenKnowledgeGaps(): Flow<List<KnowledgeGapRecordEntity>> =
        dao.getAllOpenKnowledgeGaps()

    suspend fun detectAndSaveKnowledgeGaps(
        business: DiscoveredBusinessEntity,
        intelligence: ProspectIntelligenceEntity?,
        websiteAnalysis: WebsiteAnalysisEntity?
    ): List<KnowledgeGapRecordEntity> {
        val gaps = NovaCommunicationEngine.KnowledgeGapDetector.detectGaps(
            business, intelligence, websiteAnalysis
        )
        dao.insertKnowledgeGaps(gaps)
        return gaps
    }

    suspend fun updateKnowledgeGap(gap: KnowledgeGapRecordEntity) =
        dao.updateKnowledgeGap(gap)

    // 11. WORKFLOW
    fun getLatestWorkflowStage(placeId: String): Flow<WorkflowStageRecordEntity?> =
        dao.getLatestWorkflowStage(placeId)

    fun getWorkflowHistoryForProspect(placeId: String): Flow<List<WorkflowStageRecordEntity>> =
        dao.getWorkflowHistoryForProspect(placeId)

    fun getAllRecentWorkflowChanges(): Flow<List<WorkflowStageRecordEntity>> =
        dao.getAllRecentWorkflowChanges()

    suspend fun transitionWorkflowStage(
        placeId: String,
        businessName: String,
        fromStage: String,
        toStage: String,
        reason: String
    ): WorkflowStageRecordEntity {
        val record = NovaCommunicationEngine.WorkflowEngine.createTransition(
            placeId, businessName, fromStage, toStage, reason
        )
        val id = dao.insertWorkflowRecord(record)
        return record.copy(id = id)
    }
}
