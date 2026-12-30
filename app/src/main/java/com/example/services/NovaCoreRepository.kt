package com.example.services

import com.example.database.EternoDatabase
import com.example.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class NovaCoreRepository(private val database: EternoDatabase) {

    // Flows
    val companyProfile: Flow<CompanyProfileEntity?> = database.companyProfileDao().getCompanyProfile()
    val allServices: Flow<List<KnowledgeServiceEntity>> = database.knowledgeServiceDao().getAllServices()
    val activeServices: Flow<List<KnowledgeServiceEntity>> = database.knowledgeServiceDao().getActiveServices()
    val categories: Flow<List<ServiceCategoryEntity>> = database.serviceCategoryDao().getAllCategories()
    val pricingTiers: Flow<List<PricingTierEntity>> = database.pricingTierDao().getAllPricingTiers()
    val industries: Flow<List<IndustryServedEntity>> = database.industryServedDao().getAllIndustries()
    val faqs: Flow<List<FaqKnowledgeEntity>> = database.faqKnowledgeDao().getAllFaqs()
    val playbooks: Flow<List<SalesPlaybookEntity>> = database.salesPlaybookDao().getAllPlaybooks()
    val objections: Flow<List<ObjectionHandlingEntity>> = database.objectionHandlingDao().getAllObjections()
    val portfolioProjects: Flow<List<PortfolioProjectEntity>> = database.portfolioProjectDao().getAllPortfolioProjects()
    val proposalTemplates: Flow<List<ProposalTemplateEntity>> = database.proposalTemplateDao().getAllTemplates()
    val brandVoiceEntries: Flow<List<BrandVoiceEntity>> = database.brandVoiceDao().getAllBrandVoiceEntries()
    val policies: Flow<List<PolicyEntity>> = database.policyDao().getAllPolicies()
    val settings: Flow<List<NovaSettingEntity>> = database.novaSettingDao().getAllSettings()

    // Master Service Catalog CRUD
    suspend fun addService(service: KnowledgeServiceEntity) {
        database.knowledgeServiceDao().insertService(service)
    }

    suspend fun updateService(service: KnowledgeServiceEntity) {
        database.knowledgeServiceDao().updateService(service)
    }

    suspend fun deleteService(serviceId: String) {
        database.knowledgeServiceDao().deleteService(serviceId)
    }

    suspend fun toggleServiceActiveStatus(serviceId: String, currentStatus: Boolean) {
        database.knowledgeServiceDao().setServiceActiveStatus(serviceId, !currentStatus)
    }

    suspend fun getServiceById(serviceId: String): KnowledgeServiceEntity? {
        return database.knowledgeServiceDao().getServiceById(serviceId)
    }

    // Company Profile update
    suspend fun updateCompanyProfile(profile: CompanyProfileEntity) {
        database.companyProfileDao().insertOrUpdateProfile(profile)
    }

    // Combined Search Across Knowledge Engine
    fun searchKnowledgeEngine(query: String): Flow<List<KnowledgeSearchResult>> {
        val cleanQuery = query.trim().lowercase()

        return combine(
            listOf(
                allServices,
                faqs,
                playbooks,
                objections,
                industries,
                portfolioProjects
            )
        ) { array ->
            @Suppress("UNCHECKED_CAST")
            val servicesList = array[0] as List<KnowledgeServiceEntity>
            @Suppress("UNCHECKED_CAST")
            val faqsList = array[1] as List<FaqKnowledgeEntity>
            @Suppress("UNCHECKED_CAST")
            val playbooksList = array[2] as List<SalesPlaybookEntity>
            @Suppress("UNCHECKED_CAST")
            val objectionsList = array[3] as List<ObjectionHandlingEntity>
            @Suppress("UNCHECKED_CAST")
            val industriesList = array[4] as List<IndustryServedEntity>
            @Suppress("UNCHECKED_CAST")
            val portfolioList = array[5] as List<PortfolioProjectEntity>

            val results = mutableListOf<KnowledgeSearchResult>()

            if (cleanQuery.isBlank()) return@combine results

            // Search Services
            servicesList.filter {
                it.serviceName.lowercase().contains(cleanQuery) ||
                it.category.lowercase().contains(cleanQuery) ||
                it.keywords.lowercase().contains(cleanQuery) ||
                it.shortDescription.lowercase().contains(cleanQuery)
            }.forEach {
                results.add(
                    KnowledgeSearchResult(
                        title = it.serviceName,
                        subtitle = "${it.category} • Starting \$${it.startingPrice.toInt()}",
                        category = it.category,
                        domainType = "Service",
                        referenceId = it.serviceId
                    )
                )
            }

            // Search FAQs
            faqsList.filter {
                it.question.lowercase().contains(cleanQuery) ||
                it.answer.lowercase().contains(cleanQuery) ||
                it.keywords.lowercase().contains(cleanQuery)
            }.forEach {
                results.add(
                    KnowledgeSearchResult(
                        title = it.question,
                        subtitle = it.answer.take(80) + "...",
                        category = it.category,
                        domainType = "FAQ",
                        referenceId = it.faqId
                    )
                )
            }

            // Search Playbooks
            playbooksList.filter {
                it.title.lowercase().contains(cleanQuery) ||
                it.targetScenario.lowercase().contains(cleanQuery) ||
                it.elevatorPitch.lowercase().contains(cleanQuery)
            }.forEach {
                results.add(
                    KnowledgeSearchResult(
                        title = it.title,
                        subtitle = it.targetPersona + " • " + it.winTheme,
                        category = "Sales Playbook",
                        domainType = "Playbook",
                        referenceId = it.playbookId
                    )
                )
            }

            // Search Objections
            objectionsList.filter {
                it.commonObjection.lowercase().contains(cleanQuery) ||
                it.recommendedResponse.lowercase().contains(cleanQuery)
            }.forEach {
                results.add(
                    KnowledgeSearchResult(
                        title = "Objection: ${it.commonObjection}",
                        subtitle = it.recommendedResponse.take(80) + "...",
                        category = "Objection Handling",
                        domainType = "Objection",
                        referenceId = it.objectionId
                    )
                )
            }

            // Search Industries
            industriesList.filter {
                it.name.lowercase().contains(cleanQuery) ||
                it.keyPainPoints.lowercase().contains(cleanQuery)
            }.forEach {
                results.add(
                    KnowledgeSearchResult(
                        title = "Industry: ${it.name}",
                        subtitle = "Pain points: " + it.keyPainPoints.take(70) + "...",
                        category = "Industry",
                        domainType = "Industry",
                        referenceId = it.industryId
                    )
                )
            }

            // Search Portfolio
            portfolioList.filter {
                it.projectTitle.lowercase().contains(cleanQuery) ||
                it.technologiesUsed.lowercase().contains(cleanQuery) ||
                it.resultsAchieved.lowercase().contains(cleanQuery)
            }.forEach {
                results.add(
                    KnowledgeSearchResult(
                        title = it.projectTitle,
                        subtitle = it.clientIndustry + " • " + it.resultsAchieved,
                        category = "Portfolio",
                        domainType = "Portfolio",
                        referenceId = it.projectId
                    )
                )
            }

            results
        }
    }
}
