package com.example.services

import android.util.Log
import com.example.database.EternoDatabase
import com.example.discovery.connectors.ConnectorManager
import com.example.discovery.connectors.DiscoveryConnector
import com.example.discovery.connectors.DiscoveryRequest
import com.example.discovery.connectors.DiscoveryResult
import com.example.discovery.hub.NovaDataHub
import com.example.models.*
import kotlinx.coroutines.flow.Flow

class DiscoveryRepository(private val database: EternoDatabase) {

    private val connectorManager = ConnectorManager()
    val novaDataHub = NovaDataHub(database.discoveryDao())

    val discoveredBusinesses: Flow<List<DiscoveredBusinessEntity>> = novaDataHub.allDiscoveredBusinesses
    val discoveryTemplates: Flow<List<DiscoveryTemplateEntity>> = database.discoveryDao().getAllDiscoveryTemplates()
    val searchHistory: Flow<List<SearchHistoryEntity>> = database.discoveryDao().getSearchHistory()
    val allBIReports: Flow<List<BusinessIntelligenceReportEntity>> = database.discoveryDao().getAllBIReports()

    fun getAvailableConnectors(): List<DiscoveryConnector> {
        return connectorManager.getAllConnectors()
    }

    /**
     * Executes business discovery:
     * 1. Calls Connector Layer (Google Places, Bing, OSM, CSV, etc.)
     * 2. Passes results through Nova Data Hub (Duplicate detection, Caching, Prospect Intelligence generation, SQLite save).
     * 3. Saves Search History.
     */
    suspend fun executeDiscovery(criteria: DiscoveryCriteria): List<DiscoveredBusinessEntity> {
        val location = criteria.location.takeIf { it.city.isNotBlank() || it.state.isNotBlank() || it.country.isNotBlank() || it.latitude != null || it.longitude != null }
            ?: DiscoveryLocation(
                country = criteria.country,
                state = criteria.state,
                city = criteria.city,
                latitude = criteria.latitude,
                longitude = criteria.longitude,
                radiusKm = criteria.radiusKm
            )

        val request = DiscoveryRequest(
            query = criteria.query.ifBlank { criteria.industry },
            industry = criteria.industry,
            category = criteria.category,
            city = location.city,
            state = location.state,
            country = location.country,
            latitude = location.latitude,
            longitude = location.longitude,
            radiusMeters = (location.radiusKm.coerceAtLeast(1) * 1000),
            pageSize = 20
        )

        val result = connectorManager.executeDiscovery(
    request = request,
    connectorId = criteria.connectorName
)

val processedList = mutableListOf<DiscoveredBusinessEntity>()

when (result) {

    is DiscoveryResult.Success -> {
        println("SUCCESS: ${result.items.size} businesses returned")

        for (raw in result.items) {
            val processed = novaDataHub.processAndStoreDiscoveredBusiness(raw)
            processedList.add(processed)
        }
    }

    is DiscoveryResult.Error -> {
        val fullMessage = buildDiscoveryErrorMessage(result)
        Log.e("DiscoveryRepository", fullMessage)
        throw Exception(fullMessage)
    }

    is DiscoveryResult.RateLimited -> {
        throw Exception(result.message)
    }
}

        // Save Search History
        database.discoveryDao().insertSearchHistory(
            SearchHistoryEntity(
                query = criteria.query.ifBlank { criteria.industry },
                industry = criteria.industry,
                city = criteria.city,
                state = criteria.state,
                connectorUsed = criteria.connectorName,
                resultsCount = processedList.size,
                isFavorite = false
            )
        )

        return processedList
    }

    private fun buildDiscoveryErrorMessage(result: DiscoveryResult.Error): String {
        val statusLine = result.httpStatusCode?.let { "HTTP $it" } ?: "HTTP unknown"
        val bodyLine = result.responseBody?.takeIf { it.isNotBlank() }
        val googleMessageLine = result.googleErrorMessage?.takeIf { it.isNotBlank() }
        val googleStatusLine = result.googleErrorStatus?.takeIf { it.isNotBlank() }
        val detailsLine = result.errorDetails?.takeIf { it.isNotBlank() }

        return listOfNotNull(
            statusLine,
            bodyLine,
            googleMessageLine?.let { "Google error message: $it" },
            googleStatusLine?.let { "Google error status: $it" },
            detailsLine?.let { "Error details: $it" }
        ).joinToString(separator = "\n")
    }

    suspend fun getProspectIntelligence(placeId: String): ProspectIntelligenceEntity? {
        return database.discoveryDao().getProspectIntelligenceByPlaceId(placeId)
    }

    fun getProspectIntelligenceFlow(placeId: String): Flow<ProspectIntelligenceEntity?> {
        return database.discoveryDao().getProspectIntelligenceByPlaceIdFlow(placeId)
    }

    suspend fun getWebsiteAnalysis(placeId: String): WebsiteAnalysisEntity? {
        return database.discoveryDao().getWebsiteAnalysisByPlaceId(placeId)
    }

    fun getWebsiteAnalysisFlow(placeId: String): Flow<WebsiteAnalysisEntity?> {
        return database.discoveryDao().getWebsiteAnalysisByPlaceIdFlow(placeId)
    }

    suspend fun getBIReport(placeId: String): BusinessIntelligenceReportEntity? {
        return database.discoveryDao().getBIReportByPlaceId(placeId)
    }

    fun getBIReportFlow(placeId: String): Flow<BusinessIntelligenceReportEntity?> {
        return database.discoveryDao().getBIReportByPlaceIdFlow(placeId)
    }

    suspend fun runWebsiteAnalysis(business: DiscoveredBusinessEntity): Pair<WebsiteAnalysisEntity, BusinessIntelligenceReportEntity> {
        return novaDataHub.analyzeAndStoreWebsiteIntelligence(business)
    }

    suspend fun createCustomTemplate(name: String, industry: String, category: String, keywords: String) {
        database.discoveryDao().insertDiscoveryTemplate(
            DiscoveryTemplateEntity(
                templateName = name,
                industry = industry,
                category = category,
                defaultKeywords = keywords,
                isCustom = true,
                iconName = "Bookmark"
            )
        )
    }

    suspend fun toggleSearchFavorite(id: Long, isFavorite: Boolean) {
        database.discoveryDao().updateFavoriteSearch(id, !isFavorite)
    }

    /**
     * Promotes a Discovered Prospect into an Active Opportunity in Eterno Tech sales pipeline.
     */
    suspend fun promoteProspectToOpportunity(business: DiscoveredBusinessEntity, intel: ProspectIntelligenceEntity) {
        // Save to Business table if not present
        database.businessDao().insertBusiness(
            Business(
                name = business.name,
                industry = business.industry,
                location = "${business.city}, ${business.state}",
                website = business.website,
                techStack = "Discovered via ${business.connectorSource}. Status: ${business.websiteStatus}",
                leadScore = intel.opportunityScore,
                status = "Qualified",
                recommendedService = intel.recommendedServices,
                estimatedRevenue = "\$${intel.estimatedProjectValue.toInt()} Est. Value",
                notes = "Promoted from Nova Business Discovery Engine. Channel Strategy: ${intel.topChannel1} (${intel.confidence1}%)"
            )
        )

        // Save to Opportunity table
        database.opportunityDao().insertOpportunity(
            Opportunity(
                businessName = business.name,
                contactPerson = "Public Intake / Executive Contact",
                serviceRequested = intel.recommendedServices,
                estimatedValue = intel.estimatedProjectValue,
                qualificationScore = intel.opportunityScore,
                stage = "Discovery",
                probability = 70,
                nextAction = "Initiate ${intel.topChannel1} contact sequence using Nova Outreach Strategy."
            )
        )

        // Create initial follow-up task
        database.followUpDao().insertFollowUp(
            FollowUp(
                prospectName = business.name,
                title = "Send ${intel.topChannel1} outreach to ${business.name}",
                category = "Outreach",
                priority = intel.priorityLevel,
                dueDate = "Today, 5:00 PM",
                completed = false,
                notes = intel.outreachSequence
            )
        )
    }
}
