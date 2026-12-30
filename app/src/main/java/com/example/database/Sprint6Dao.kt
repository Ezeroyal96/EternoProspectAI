package com.example.database

import androidx.room.*
import com.example.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface Sprint6Dao {

    // Communication Drafts
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraft(draft: CommunicationDraftEntity): Long

    @Query("SELECT * FROM communication_drafts WHERE placeId = :placeId ORDER BY generatedAt DESC")
    fun getDraftsForProspect(placeId: String): Flow<List<CommunicationDraftEntity>>

    @Query("SELECT * FROM communication_drafts ORDER BY generatedAt DESC LIMIT 50")
    fun getAllDrafts(): Flow<List<CommunicationDraftEntity>>

    @Update
    suspend fun updateDraft(draft: CommunicationDraftEntity)

    @Query("DELETE FROM communication_drafts WHERE id = :id")
    suspend fun deleteDraft(id: Long)

    // Coach Sessions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoachSession(session: CoachSessionEntity): Long

    @Query("SELECT * FROM coach_sessions WHERE placeId = :placeId ORDER BY generatedAt DESC LIMIT 1")
    fun getLatestCoachSession(placeId: String): Flow<CoachSessionEntity?>

    @Query("SELECT * FROM coach_sessions ORDER BY generatedAt DESC LIMIT 20")
    fun getAllCoachSessions(): Flow<List<CoachSessionEntity>>

    // Smart Replies
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSmartReply(reply: SmartReplyEntity): Long

    @Query("SELECT * FROM smart_replies WHERE placeId = :placeId ORDER BY generatedAt DESC")
    fun getSmartRepliesForProspect(placeId: String): Flow<List<SmartReplyEntity>>

    @Query("SELECT * FROM smart_replies ORDER BY generatedAt DESC LIMIT 30")
    fun getAllSmartReplies(): Flow<List<SmartReplyEntity>>

    // Relationship Timeline Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineRecord(record: RelationshipTimelineRecordEntity): Long

    @Query("SELECT * FROM relationship_timeline_records WHERE placeId = :placeId ORDER BY timestamp DESC")
    fun getTimelineForProspect(placeId: String): Flow<List<RelationshipTimelineRecordEntity>>

    @Query("SELECT * FROM relationship_timeline_records ORDER BY timestamp DESC LIMIT 100")
    fun getAllTimelineRecords(): Flow<List<RelationshipTimelineRecordEntity>>

    // Meeting Briefs
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeetingBrief(brief: MeetingBriefEntity): Long

    @Query("SELECT * FROM meeting_briefs WHERE placeId = :placeId ORDER BY generatedAt DESC LIMIT 1")
    fun getLatestMeetingBrief(placeId: String): Flow<MeetingBriefEntity?>

    @Query("SELECT * FROM meeting_briefs ORDER BY scheduledTime ASC")
    fun getAllUpcomingMeetings(): Flow<List<MeetingBriefEntity>>

    @Update
    suspend fun updateMeetingBrief(brief: MeetingBriefEntity)

    // Full Proposals
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFullProposal(proposal: FullProposalDocumentEntity): Long

    @Query("SELECT * FROM full_proposals WHERE placeId = :placeId ORDER BY generatedAt DESC LIMIT 1")
    fun getLatestProposalForProspect(placeId: String): Flow<FullProposalDocumentEntity?>

    @Query("SELECT * FROM full_proposals ORDER BY generatedAt DESC")
    fun getAllFullProposals(): Flow<List<FullProposalDocumentEntity>>

    @Update
    suspend fun updateFullProposal(proposal: FullProposalDocumentEntity)

    // Follow-up Intelligences
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowUpIntel(intel: FollowUpIntelligenceEntity): Long

    @Query("SELECT * FROM follow_up_intelligences WHERE placeId = :placeId ORDER BY generatedAt DESC LIMIT 1")
    fun getFollowUpIntel(placeId: String): Flow<FollowUpIntelligenceEntity?>

    @Query("SELECT * FROM follow_up_intelligences ORDER BY generatedAt DESC")
    fun getAllFollowUpIntels(): Flow<List<FollowUpIntelligenceEntity>>

    // Relationship Health Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthRecord(record: RelationshipHealthRecordEntity): Long

    @Query("SELECT * FROM relationship_health_records WHERE placeId = :placeId ORDER BY lastUpdated DESC LIMIT 1")
    fun getHealthRecord(placeId: String): Flow<RelationshipHealthRecordEntity?>

    @Query("SELECT * FROM relationship_health_records ORDER BY healthScore ASC")
    fun getAllHealthRecords(): Flow<List<RelationshipHealthRecordEntity>>

    // Industry Playbooks
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaybook(playbook: IndustryPlaybookConfigEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaybooks(playbooks: List<IndustryPlaybookConfigEntity>)

    @Query("SELECT * FROM industry_playbooks WHERE industryKey = :industryKey LIMIT 1")
    fun getPlaybookByIndustry(industryKey: String): Flow<IndustryPlaybookConfigEntity?>

    @Query("SELECT * FROM industry_playbooks ORDER BY industryName ASC")
    fun getAllPlaybooks(): Flow<List<IndustryPlaybookConfigEntity>>

    @Update
    suspend fun updatePlaybook(playbook: IndustryPlaybookConfigEntity)

    // Knowledge Gaps
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeGap(gap: KnowledgeGapRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeGaps(gaps: List<KnowledgeGapRecordEntity>)

    @Query("SELECT * FROM knowledge_gaps WHERE placeId = :placeId AND isResolved = 0")
    fun getOpenKnowledgeGapsForProspect(placeId: String): Flow<List<KnowledgeGapRecordEntity>>

    @Query("SELECT * FROM knowledge_gaps WHERE isResolved = 0 ORDER BY impactScore DESC")
    fun getAllOpenKnowledgeGaps(): Flow<List<KnowledgeGapRecordEntity>>

    @Update
    suspend fun updateKnowledgeGap(gap: KnowledgeGapRecordEntity)

    // Workflow Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflowRecord(record: WorkflowStageRecordEntity): Long

    @Query("SELECT * FROM workflow_records WHERE placeId = :placeId ORDER BY transitionTimestamp DESC LIMIT 1")
    fun getLatestWorkflowStage(placeId: String): Flow<WorkflowStageRecordEntity?>

    @Query("SELECT * FROM workflow_records WHERE placeId = :placeId ORDER BY transitionTimestamp DESC")
    fun getWorkflowHistoryForProspect(placeId: String): Flow<List<WorkflowStageRecordEntity>>

    @Query("SELECT * FROM workflow_records ORDER BY transitionTimestamp DESC LIMIT 50")
    fun getAllRecentWorkflowChanges(): Flow<List<WorkflowStageRecordEntity>>
}
