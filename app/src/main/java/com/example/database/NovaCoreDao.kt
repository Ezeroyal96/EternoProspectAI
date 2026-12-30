package com.example.database

import androidx.room.*
import com.example.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanyProfileDao {
    @Query("SELECT * FROM company_profile WHERE id = 1 LIMIT 1")
    fun getCompanyProfile(): Flow<CompanyProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: CompanyProfileEntity)
}

@Dao
interface KnowledgeServiceDao {
    @Query("SELECT * FROM master_services ORDER BY category ASC, serviceName ASC")
    fun getAllServices(): Flow<List<KnowledgeServiceEntity>>

    @Query("SELECT * FROM master_services WHERE activeStatus = 1 ORDER BY category ASC, serviceName ASC")
    fun getActiveServices(): Flow<List<KnowledgeServiceEntity>>

    @Query("SELECT * FROM master_services WHERE serviceId = :serviceId LIMIT 1")
    suspend fun getServiceById(serviceId: String): KnowledgeServiceEntity?

    @Query("SELECT * FROM master_services WHERE category = :category ORDER BY serviceName ASC")
    fun getServicesByCategory(category: String): Flow<List<KnowledgeServiceEntity>>

    @Query("""
        SELECT * FROM master_services 
        WHERE serviceName LIKE '%' || :query || '%' 
           OR category LIKE '%' || :query || '%' 
           OR keywords LIKE '%' || :query || '%' 
           OR shortDescription LIKE '%' || :query || '%'
           OR detailedDescription LIKE '%' || :query || '%'
    """)
    fun searchServices(query: String): Flow<List<KnowledgeServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: KnowledgeServiceEntity)

    @Update
    suspend fun updateService(service: KnowledgeServiceEntity)

    @Query("DELETE FROM master_services WHERE serviceId = :serviceId")
    suspend fun deleteService(serviceId: String)

    @Query("UPDATE master_services SET activeStatus = :activeStatus WHERE serviceId = :serviceId")
    suspend fun setServiceActiveStatus(serviceId: String, activeStatus: Boolean)
}

@Dao
interface ServiceCategoryDao {
    @Query("SELECT * FROM service_categories ORDER BY displayOrder ASC")
    fun getAllCategories(): Flow<List<ServiceCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: ServiceCategoryEntity)
}

@Dao
interface PricingTierDao {
    @Query("SELECT * FROM pricing_tiers ORDER BY tierId ASC")
    fun getAllPricingTiers(): Flow<List<PricingTierEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPricingTier(tier: PricingTierEntity)
}

@Dao
interface IndustryServedDao {
    @Query("SELECT * FROM industries_served ORDER BY name ASC")
    fun getAllIndustries(): Flow<List<IndustryServedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIndustry(industry: IndustryServedEntity)
}

@Dao
interface FaqKnowledgeDao {
    @Query("SELECT * FROM faq_knowledge ORDER BY category ASC, faqId ASC")
    fun getAllFaqs(): Flow<List<FaqKnowledgeEntity>>

    @Query("""
        SELECT * FROM faq_knowledge 
        WHERE question LIKE '%' || :query || '%' 
           OR answer LIKE '%' || :query || '%' 
           OR keywords LIKE '%' || :query || '%'
    """)
    fun searchFaqs(query: String): Flow<List<FaqKnowledgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaq(faq: FaqKnowledgeEntity)
}

@Dao
interface SalesPlaybookDao {
    @Query("SELECT * FROM sales_playbooks ORDER BY title ASC")
    fun getAllPlaybooks(): Flow<List<SalesPlaybookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaybook(playbook: SalesPlaybookEntity)
}

@Dao
interface ObjectionHandlingDao {
    @Query("SELECT * FROM objection_handling ORDER BY objectionId ASC")
    fun getAllObjections(): Flow<List<ObjectionHandlingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertObjection(objection: ObjectionHandlingEntity)
}

@Dao
interface PortfolioProjectDao {
    @Query("SELECT * FROM portfolio_projects ORDER BY projectId ASC")
    fun getAllPortfolioProjects(): Flow<List<PortfolioProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPortfolioProject(project: PortfolioProjectEntity)
}

@Dao
interface ProposalTemplateDao {
    @Query("SELECT * FROM proposal_templates ORDER BY templateName ASC")
    fun getAllTemplates(): Flow<List<ProposalTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: ProposalTemplateEntity)
}

@Dao
interface BrandVoiceDao {
    @Query("SELECT * FROM brand_voice ORDER BY voiceId ASC")
    fun getAllBrandVoiceEntries(): Flow<List<BrandVoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrandVoice(brandVoice: BrandVoiceEntity)
}

@Dao
interface PolicyDao {
    @Query("SELECT * FROM policies ORDER BY policyName ASC")
    fun getAllPolicies(): Flow<List<PolicyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPolicy(policy: PolicyEntity)
}

@Dao
interface NovaSettingDao {
    @Query("SELECT * FROM nova_settings ORDER BY category ASC, settingKey ASC")
    fun getAllSettings(): Flow<List<NovaSettingEntity>>

    @Query("SELECT value FROM nova_settings WHERE settingKey = :key LIMIT 1")
    suspend fun getSettingValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: NovaSettingEntity)
}
