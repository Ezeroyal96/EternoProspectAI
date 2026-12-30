package com.example.database

import androidx.room.*
import com.example.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DiscoveryDao {

    @Query("SELECT * FROM discovered_businesses ORDER BY discoveredAt DESC")
    fun getAllDiscoveredBusinesses(): Flow<List<DiscoveredBusinessEntity>>

    @Query("SELECT * FROM discovered_businesses ORDER BY discoveredAt DESC")
    suspend fun getAllDiscoveredBusinessesOnce(): List<DiscoveredBusinessEntity>

    @Query("SELECT * FROM discovered_businesses WHERE placeId = :placeId LIMIT 1")
    suspend fun getDiscoveredBusinessByPlaceId(placeId: String): DiscoveredBusinessEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiscoveredBusiness(business: DiscoveredBusinessEntity): Long

    @Query("SELECT * FROM prospect_intelligence WHERE placeId = :placeId LIMIT 1")
    suspend fun getProspectIntelligenceByPlaceId(placeId: String): ProspectIntelligenceEntity?

    @Query("SELECT * FROM prospect_intelligence WHERE placeId = :placeId LIMIT 1")
    fun getProspectIntelligenceByPlaceIdFlow(placeId: String): Flow<ProspectIntelligenceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProspectIntelligence(intelligence: ProspectIntelligenceEntity): Long

    // Discovery Templates
    @Query("SELECT * FROM discovery_templates ORDER BY isCustom DESC, templateName ASC")
    fun getAllDiscoveryTemplates(): Flow<List<DiscoveryTemplateEntity>>

    @Query("SELECT * FROM discovery_templates ORDER BY isCustom DESC, templateName ASC")
    suspend fun getAllDiscoveryTemplatesOnce(): List<DiscoveryTemplateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiscoveryTemplate(template: DiscoveryTemplateEntity): Long

    // Search History & Favorite Searches
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 20")
    fun getSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(search: SearchHistoryEntity): Long

    @Query("UPDATE search_history SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteSearch(id: Long, isFavorite: Boolean)

    // Website Analysis
    @Query("SELECT * FROM website_analysis WHERE placeId = :placeId LIMIT 1")
    suspend fun getWebsiteAnalysisByPlaceId(placeId: String): WebsiteAnalysisEntity?

    @Query("SELECT * FROM website_analysis WHERE placeId = :placeId LIMIT 1")
    fun getWebsiteAnalysisByPlaceIdFlow(placeId: String): Flow<WebsiteAnalysisEntity?>

    @Query("SELECT * FROM website_analysis ORDER BY analyzedAt DESC")
    fun getAllWebsiteAnalyses(): Flow<List<WebsiteAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebsiteAnalysis(analysis: WebsiteAnalysisEntity): Long

    // Business Intelligence Reports
    @Query("SELECT * FROM business_intelligence_reports WHERE placeId = :placeId LIMIT 1")
    suspend fun getBIReportByPlaceId(placeId: String): BusinessIntelligenceReportEntity?

    @Query("SELECT * FROM business_intelligence_reports WHERE placeId = :placeId LIMIT 1")
    fun getBIReportByPlaceIdFlow(placeId: String): Flow<BusinessIntelligenceReportEntity?>

    @Query("SELECT * FROM business_intelligence_reports ORDER BY generatedAt DESC")
    fun getAllBIReports(): Flow<List<BusinessIntelligenceReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBIReport(report: BusinessIntelligenceReportEntity): Long
}
