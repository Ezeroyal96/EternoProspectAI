package com.example.services

import com.example.database.EternoDatabase
import com.example.models.*
import kotlinx.coroutines.flow.Flow

class EternoRepository(private val database: EternoDatabase) {

    private val geminiService = GeminiNovaService()

    val allBusinesses: Flow<List<Business>> = database.businessDao().getAllBusinesses()
    val allOpportunities: Flow<List<Opportunity>> = database.opportunityDao().getAllOpportunities()
    val allFollowUps: Flow<List<FollowUp>> = database.followUpDao().getAllFollowUps()
    val allMemories: Flow<List<NovaMemory>> = database.memoryDao().getAllMemories()
    val allProposals: Flow<List<Proposal>> = database.proposalDao().getAllProposals()
    val chatHistory: Flow<List<ChatMessage>> = database.chatDao().getAllMessages()
    val totalPipelineValue: Flow<Double?> = database.opportunityDao().getTotalPipelineValue()

    suspend fun addBusiness(business: Business) {
        database.businessDao().insertBusiness(business)
    }

    suspend fun addOpportunity(opportunity: Opportunity) {
        database.opportunityDao().insertOpportunity(opportunity)
    }

    suspend fun updateOpportunityStage(id: Long, stage: String, probability: Int) {
        val current = database.opportunityDao().getAllOpportunitiesSync().firstOrNull { it.id == id }
        if (current != null) {
            database.opportunityDao().updateOpportunity(
                current.copy(stage = stage, probability = probability)
            )
        }
    }

    suspend fun addFollowUp(followUp: FollowUp) {
        database.followUpDao().insertFollowUp(followUp)
    }

    suspend fun toggleFollowUpCompletion(id: Long, currentStatus: Boolean) {
        database.followUpDao().updateCompletionStatus(id, !currentStatus)
    }

    suspend fun addProposal(proposal: Proposal) {
        database.proposalDao().insertProposal(proposal)
    }

    suspend fun addMemory(title: String, detail: String, category: String) {
        database.memoryDao().insertMemory(
            NovaMemory(title = title, detail = detail, category = category)
        )
    }

    suspend fun sendUserMessageAndAskNova(userText: String): String {
        // Save user message
        database.chatDao().insertMessage(ChatMessage(sender = "Anthony", text = userText))

        // Ask Nova
        val novaReply = geminiService.askNova(userText)

        // Save Nova message
        database.chatDao().insertMessage(ChatMessage(sender = "Nova", text = novaReply))

        return novaReply
    }

    suspend fun clearChat() {
        database.chatDao().clearHistory()
    }
}
