package com.example.database

import androidx.room.*
import com.example.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessDao {
    @Query("SELECT * FROM businesses ORDER BY leadScore DESC")
    fun getAllBusinesses(): Flow<List<Business>>

    @Query("SELECT * FROM businesses ORDER BY id ASC")
    suspend fun getAllBusinessesSync(): List<Business>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusiness(business: Business): Long

    @Update
    suspend fun updateBusiness(business: Business)

    @Query("DELETE FROM businesses WHERE id = :id")
    suspend fun deleteBusiness(id: Long)

    @Query("SELECT COUNT(*) FROM businesses")
    fun getBusinessCount(): Flow<Int>
}

@Dao
interface OpportunityDao {
    @Query("SELECT * FROM opportunities ORDER BY estimatedValue DESC")
    fun getAllOpportunities(): Flow<List<Opportunity>>

    @Query("SELECT * FROM opportunities ORDER BY id ASC")
    suspend fun getAllOpportunitiesSync(): List<Opportunity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpportunity(opportunity: Opportunity): Long

    @Update
    suspend fun updateOpportunity(opportunity: Opportunity)

    @Query("DELETE FROM opportunities WHERE id = :id")
    suspend fun deleteOpportunity(id: Long)

    @Query("SELECT SUM(estimatedValue) FROM opportunities")
    fun getTotalPipelineValue(): Flow<Double?>
}

@Dao
interface FollowUpDao {
    @Query("SELECT * FROM followups ORDER BY completed ASC, id DESC")
    fun getAllFollowUps(): Flow<List<FollowUp>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowUp(followUp: FollowUp): Long

    @Query("UPDATE followups SET completed = :completed WHERE id = :id")
    suspend fun updateCompletionStatus(id: Long, completed: Boolean)

    @Query("DELETE FROM followups WHERE id = :id")
    suspend fun deleteFollowUp(id: Long)
}

@Dao
interface NovaMemoryDao {
    @Query("SELECT * FROM nova_memory ORDER BY timestamp DESC")
    fun getAllMemories(): Flow<List<NovaMemory>>

    @Query("SELECT * FROM nova_memory ORDER BY id ASC")
    suspend fun getAllMemoriesSync(): List<NovaMemory>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: NovaMemory): Long
}

@Dao
interface ProposalDao {
    @Query("SELECT * FROM proposals ORDER BY dateGenerated DESC")
    fun getAllProposals(): Flow<List<Proposal>>

    @Query("SELECT * FROM proposals ORDER BY id ASC")
    suspend fun getAllProposalsSync(): List<Proposal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProposal(proposal: Proposal): Long
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearHistory()
}
