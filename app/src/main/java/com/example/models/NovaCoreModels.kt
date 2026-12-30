package com.example.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "company_profile")
data class CompanyProfileEntity(
    @PrimaryKey val id: Long = 1,
    val companyName: String = "Eterno Tech",
    val tagline: String = "Enterprise AI & High-Throughput Software Architecture",
    val overview: String = "Eterno Tech is an elite digital engineering firm specializing in cloud infrastructure, custom AI automation agents, DevSecOps, and enterprise mobile platforms.",
    val missionStatement: String = "To empower mid-market and enterprise organizations with autonomous AI employees and modern scalable software systems.",
    val coreValues: String = "Engineering Rigor, Uncompromising Uptime, Transparent Pricing, AI-First Innovation",
    val foundedYear: Int = 2021,
    val headquarters: String = "Austin & Dallas, Texas",
    val website: String = "https://eternotech.io",
    val contactEmail: String = "contact@eternotech.io",
    val contactPhone: String = "+1 (800) 555-ETERNO",
    val targetMarkets: String = "Mid-Market B2B, Supply Chain, Healthcare, FinTech, Legal Tech",
    val techSpecialties: String = "Kotlin, Jetpack Compose, React, Node.js, Kubernetes, Google Cloud, Gemini AI, AWS"
)

@Entity(tableName = "master_services")
data class KnowledgeServiceEntity(
    @PrimaryKey val serviceId: String, // e.g. "SVC-001"
    val category: String, // "Cloud Architecture", "Artificial Intelligence", "Software Engineering", "CyberSecurity", "Consulting", "Data Engineering"
    val serviceName: String,
    val shortDescription: String,
    val detailedDescription: String,
    val problemsSolved: String,
    val benefits: String,
    val deliverables: String,
    val idealClientTypes: String,
    val industries: String,
    val startingPrice: Double,
    val estimatedDeliveryTime: String,
    val keywords: String,
    val upsellServices: String,
    val crossSellServices: String,
    val salesPitch: String,
    val faqs: String,
    val activeStatus: Boolean = true
)

@Entity(tableName = "service_categories")
data class ServiceCategoryEntity(
    @PrimaryKey val categoryId: String, // e.g. "CAT-CLOUD"
    val categoryName: String,
    val description: String,
    val iconName: String,
    val displayOrder: Int
)

@Entity(tableName = "pricing_tiers")
data class PricingTierEntity(
    @PrimaryKey val tierId: String,
    val serviceCategory: String,
    val tierName: String, // "Starter", "Growth", "Enterprise"
    val priceRange: String,
    val billingModel: String, // "Fixed Price", "Monthly Retainer", "Milestone Based"
    val featuresIncluded: String,
    val slas: String
)

@Entity(tableName = "industries_served")
data class IndustryServedEntity(
    @PrimaryKey val industryId: String,
    val name: String,
    val keyPainPoints: String,
    val typicalTechStack: String,
    val complianceNeeds: String,
    val caseStudyHighlight: String,
    val recommendedServiceIds: String
)

@Entity(tableName = "faq_knowledge")
data class FaqKnowledgeEntity(
    @PrimaryKey val faqId: String,
    val question: String,
    val answer: String,
    val category: String,
    val keywords: String,
    val relatesToServiceId: String = ""
)

@Entity(tableName = "sales_playbooks")
data class SalesPlaybookEntity(
    @PrimaryKey val playbookId: String,
    val title: String,
    val targetScenario: String,
    val targetPersona: String,
    val elevatorPitch: String,
    val keyQualifyingQuestions: String,
    val winTheme: String
)

@Entity(tableName = "objection_handling")
data class ObjectionHandlingEntity(
    @PrimaryKey val objectionId: String,
    val commonObjection: String,
    val rootConcern: String,
    val recommendedResponse: String,
    val reframeStrategy: String,
    val proofPoints: String
)

@Entity(tableName = "portfolio_projects")
data class PortfolioProjectEntity(
    @PrimaryKey val projectId: String,
    val clientIndustry: String,
    val projectTitle: String,
    val challenge: String,
    val solutionDelivered: String,
    val resultsAchieved: String,
    val technologiesUsed: String
)

@Entity(tableName = "proposal_templates")
data class ProposalTemplateEntity(
    @PrimaryKey val templateId: String,
    val templateName: String,
    val category: String,
    val executiveSummaryTemplate: String,
    val scopeSection: String,
    val deliverablesTemplate: String,
    val termsAndConditions: String
)

@Entity(tableName = "brand_voice")
data class BrandVoiceEntity(
    @PrimaryKey val voiceId: String,
    val toneTrait: String,
    val guidelines: String,
    val doList: String,
    val dontList: String,
    val targetPerception: String
)

@Entity(tableName = "policies")
data class PolicyEntity(
    @PrimaryKey val policyId: String,
    val policyName: String,
    val category: String,
    val summary: String,
    val details: String,
    val lastUpdated: String
)

@Entity(tableName = "nova_settings")
data class NovaSettingEntity(
    @PrimaryKey val settingKey: String,
    val value: String,
    val description: String,
    val category: String
)

data class KnowledgeSearchResult(
    val title: String,
    val subtitle: String,
    val category: String,
    val domainType: String, // "Service", "FAQ", "Playbook", "Objection", "Industry", "Portfolio"
    val referenceId: String
)
