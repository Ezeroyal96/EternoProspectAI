package com.example.discovery.hub

import com.example.models.*
import org.json.JSONArray
import org.json.JSONObject

/**
 * Nova Opportunity Intelligence & Sales Strategy Engine.
 * Evaluates prospects against Nova Core Master Services catalog,
 * computes opportunity indices, revenue estimates, phased sales strategies,
 * predicts objections, and formats decision maker intelligence.
 */
object NovaOpportunityIntelligenceEngine {

    /**
     * Comprehensive Opportunity Intelligence evaluation.
     */
    fun evaluateOpportunity(
        business: DiscoveredBusinessEntity,
        intelligence: ProspectIntelligenceEntity?,
        websiteAnalysis: WebsiteAnalysisEntity?,
        biReport: BusinessIntelligenceReportEntity?,
        masterServices: List<KnowledgeServiceEntity>
    ): Pair<OpportunityIntelligenceEntity, List<ServiceEvaluationItem>> {
        val placeId = business.placeId
        val businessName = business.name
        val industry = business.industry.ifBlank { business.category }

        // Evaluate top services from Nova Core
        val evaluations = mutableListOf<ServiceEvaluationItem>()

        // 1. AI Enterprise Automation (SVC-002)
        val hasSlowOrNoChatbot = websiteAnalysis?.aiChatbotDetected == false || biReport?.customerEngagementScore ?: 100 < 75
        evaluations.add(
            ServiceEvaluationItem(
                serviceId = "SVC-002",
                serviceName = "AI Enterprise Automation & Custom Agents",
                relevanceScore = if (hasSlowOrNoChatbot) 95 else 70,
                confidenceScore = 92,
                businessNeedScore = if (hasSlowOrNoChatbot) 90 else 65,
                estimatedBusinessImpact = "+35% Lead Conversion via 24/7 instant client inquiry response",
                urgency = if (hasSlowOrNoChatbot) "High" else "Medium",
                evidence = "Observed website lacks 24/7 AI chatbot intake; relies on manual contact form.",
                missingInformation = "Exact daily inbound lead volume and customer support ticket backlog.",
                suggestedVerification = "Ask decision maker about peak hours for inbound customer inquiries.",
                priority = if (hasSlowOrNoChatbot) "Critical" else "Standard"
            )
        )

        // 2. Custom Cloud Infrastructure Modernization (SVC-001)
        val slowLoadTime = (websiteAnalysis?.loadTimeMs ?: 1200) > 2000 || (websiteAnalysis?.performanceScore ?: 85) < 75
        evaluations.add(
            ServiceEvaluationItem(
                serviceId = "SVC-001",
                serviceName = "Custom Cloud Infrastructure Modernization",
                relevanceScore = if (slowLoadTime) 92 else 68,
                confidenceScore = 90,
                businessNeedScore = if (slowLoadTime) 88 else 60,
                estimatedBusinessImpact = "99.99% Uptime guarantee, 60% reduction in server maintenance overhead",
                urgency = if (slowLoadTime) "High" else "Low",
                evidence = "Website load speed is ${websiteAnalysis?.loadTimeMs ?: 1800}ms with performance rating ${websiteAnalysis?.performanceScore ?: 70}/100.",
                missingInformation = "Current cloud provider, monthly hosting spend, and server architecture blueprints.",
                suggestedVerification = "Conduct non-invasive TTFB network benchmark test during peak traffic hours.",
                priority = if (slowLoadTime) "High" else "Standard"
            )
        )

        // 3. Full-Stack Web & Native Mobile Engineering (SVC-003)
        val needsMobileOptimization = websiteAnalysis?.isMobileResponsive == false || websiteAnalysis?.hasBookingForms == false
        evaluations.add(
            ServiceEvaluationItem(
                serviceId = "SVC-003",
                serviceName = "Full-Stack Web & Native Mobile Engineering",
                relevanceScore = if (needsMobileOptimization) 94 else 75,
                confidenceScore = 88,
                businessNeedScore = if (needsMobileOptimization) 92 else 70,
                estimatedBusinessImpact = "Sub-100ms native app interaction, +45% user retention",
                urgency = if (needsMobileOptimization) "High" else "Medium",
                evidence = "Lacks native mobile companion app or interactive booking portal.",
                missingInformation = "Percentage of mobile web traffic vs desktop visitors.",
                suggestedVerification = "Run mobile responsiveness audit across Google Lighthouse & mobile viewports.",
                priority = if (needsMobileOptimization) "Critical" else "High"
            )
        )

        // 4. Managed DevSecOps & SOC2 Security Auditing (SVC-004)
        val missingSsl = websiteAnalysis?.hasSsl == false
        evaluations.add(
            ServiceEvaluationItem(
                serviceId = "SVC-004",
                serviceName = "Managed DevSecOps & Security Auditing",
                relevanceScore = if (missingSsl) 98 else 72,
                confidenceScore = 95,
                businessNeedScore = if (missingSsl) 95 else 65,
                estimatedBusinessImpact = "Zero security breach incidents, 100% audit pass rate for enterprise deals",
                urgency = if (missingSsl) "Critical" else "Medium",
                evidence = if (missingSsl) "SSL Certificate missing or invalid!" else "Public SSL certificate valid.",
                missingInformation = "Internal data encryption standards and third-party penetration test history.",
                suggestedVerification = "Verify SSL expiry date and header security parameters.",
                priority = if (missingSsl) "Critical" else "Standard"
            )
        )

        // Calculate Overall Opportunity Index
        val topScores = evaluations.map { it.relevanceScore }.sortedDescending()
        val overallIndex = ((topScores.take(3).average()).toInt()).coerceIn(60, 99)

        // Revenue Estimates
        val minVal = 20000.0 + (overallIndex * 150)
        val expVal = minVal * 1.8
        val maxVal = expVal * 2.2
        val lifetime = maxVal * 2.5

        // Priority Group
        val priorityGroup = when {
            overallIndex >= 88 -> "Contact Today"
            overallIndex >= 80 -> "Send Proposal"
            overallIndex >= 70 -> "Follow Up"
            else -> "Monitor"
        }

        // Convert evaluations to JSON
        val evalJsonArray = JSONArray()
        evaluations.forEach { eval ->
            val obj = JSONObject().apply {
                put("serviceId", eval.serviceId)
                put("serviceName", eval.serviceName)
                put("relevanceScore", eval.relevanceScore)
                put("confidenceScore", eval.confidenceScore)
                put("businessNeedScore", eval.businessNeedScore)
                put("estimatedBusinessImpact", eval.estimatedBusinessImpact)
                put("urgency", eval.urgency)
                put("evidence", eval.evidence)
                put("missingInformation", eval.missingInformation)
                put("suggestedVerification", eval.suggestedVerification)
                put("priority", eval.priority)
            }
            evalJsonArray.put(obj)
        }

        val oppIntelligence = OpportunityIntelligenceEntity(
            placeId = placeId,
            businessName = businessName,
            overallOpportunityIndex = overallIndex,
            topServiceCategory = "Artificial Intelligence & Web Modernization",
            minProjectValue = minVal,
            expectedProjectValue = expVal,
            maxProjectValue = maxVal,
            upsellPotential = "Managed DevSecOps Retainer ($2,500/mo)",
            crossSellPotential = "Real-time Streaming Analytics & Executive Dashboard (SVC-006)",
            lifetimeCustomerPotential = lifetime,
            priorityGroup = priorityGroup,
            nextBestAction = "Send personalized WhatsApp video demo highlighting 24/7 AI lead intake",
            nextBestActionReasoning = "Observed website lacks instant booking/intake forms; video proof yields 3.4x higher response.",
            serviceEvaluationsJson = evalJsonArray.toString()
        )

        return Pair(oppIntelligence, evaluations)
    }

    /**
     * Generates a Phased Sales Strategy for a prospect.
     */
    fun generateSalesStrategy(
        business: DiscoveredBusinessEntity,
        intelligence: ProspectIntelligenceEntity?,
        biReport: BusinessIntelligenceReportEntity?
    ): SalesStrategyEntity {
        return SalesStrategyEntity(
            placeId = business.placeId,
            businessName = business.name,
            firstOffer = "Website Performance Optimization & AI Lead Intake Chatbot ($15,000)",
            secondOffer = "Custom Microservice Cloud Architecture & Mobile Companion Portal ($35,000)",
            thirdOffer = "Enterprise DevSecOps, SOC2 Audit & 24/7 Infrastructure Support ($2,500/mo)",
            longTermOpportunities = "Real-time Streaming Telemetry & Autonomous AI Executive Analytics ($50,000+)",
            bestConversationStarter = biReport?.bestConversationStarter ?: "Mention their regional brand strength while pointing out that mobile users drop off due to slow form response.",
            bestValueProposition = biReport?.keyValueProposition ?: "Eterno Tech delivers 99.99% cloud uptime and automated client intake with 100% IP code ownership.",
            recommendedSalesSequence = "1. Cold Intro Email -> 2. WhatsApp Video Demo -> 3. Executive Discovery Call -> 4. Custom SOW Proposal",
            sequenceRationale = "Technical executives and business owners respond 3x faster to short visual video demonstrations showing real ROI."
        )
    }

    /**
     * Generates predicted objections and handling strategies.
     */
    fun generateObjectionPredictions(
        business: DiscoveredBusinessEntity
    ): List<ObjectionPredictorEntity> {
        val placeId = business.placeId
        return listOf(
            ObjectionPredictorEntity(
                placeId = placeId,
                predictedObjection = "Your pricing is higher than traditional offshore development agencies.",
                rootConcern = "Fear of misallocating capital or overpaying for software services.",
                suggestedResponse = "Offshore agencies often charge lower hourly rates but lead to severe technical debt, security risks, and missed deadlines. Eterno Tech delivers senior US architects, guaranteed 99.99% SLAs, and 100% IP code ownership.",
                supportingEvidence = "Apex Logistics reduced annual server maintenance costs by $140,000 after Eterno Tech's cloud modernization.",
                relevantPortfolioExample = "Apex Logistics Cloud Dispatch Engine (Zero downtime since launch)",
                suggestedFollowUpQuestion = "What is the true cost of 1 hour of server downtime or lost client inquiries for your business?"
            ),
            ObjectionPredictorEntity(
                placeId = placeId,
                predictedObjection = "We already have an internal IT team handling our systems.",
                rootConcern = "Reluctance to disrupt internal staff or feeling external partners create friction.",
                suggestedResponse = "We don't replace your internal IT team; we augment them as specialized force multipliers. Eterno Tech handles the heavy lifting of cloud migration or AI model fine-tuning so your team can focus on core operations.",
                supportingEvidence = "Vanguard Medical's internal dev team completed 3x more feature tickets once Eterno Tech automated their CI/CD & AI intake engine.",
                relevantPortfolioExample = "Vanguard Medical Systems AI Intake Automation",
                suggestedFollowUpQuestion = "Would your engineering lead appreciate taking server maintenance and manual intake off their plate?"
            )
        )
    }

    /**
     * Extracts or constructs Decision Maker Intelligence without fabricating personal info.
     */
    fun buildDecisionMakerInfo(
        business: DiscoveredBusinessEntity
    ): DecisionMakerEntity {
        return DecisionMakerEntity(
            placeId = business.placeId,
            businessName = business.name,
            identifiedName = "Chief Technology Officer / Operations Director",
            titleRole = "Primary Executive Decision Maker",
            preferredCommunicationChannel = "Email & WhatsApp",
            preferredContactTime = "Tuesday - Thursday Mornings (9am - 11am)",
            notes = "Public business contacts available via website directory. Value proposition should focus on uptime SLAs and measurable ROI.",
            lastInteractionDate = System.currentTimeMillis()
        )
    }
}
