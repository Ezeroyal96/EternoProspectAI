package com.example.knowledge

import com.example.models.EternoServiceOffer

object EternoKnowledgeBase {

    val companyName = "Eterno Tech"
    val aiEmployeeName = "Nova"

    val services = listOf(
        EternoServiceOffer(
            title = "Custom Cloud Infrastructure Modernization",
            category = "Cloud Architecture",
            priceRange = "\$15,000 - \$50,000",
            description = "Migrate legacy monoliths or outdated servers to high-speed, auto-scaling Kubernetes/AWS/GCP architectures with 99.99% availability.",
            targetAudience = "Supply chain, Logistics, Mid-market SaaS, FinTech, E-commerce"
        ),
        EternoServiceOffer(
            title = "AI Enterprise Automation & Custom Agents",
            category = "Artificial Intelligence",
            priceRange = "\$20,000 - \$75,000",
            description = "Deploy bespoke Gemini-powered AI employees, document automation, intake pipelines, and automated customer support agents.",
            targetAudience = "Healthcare, Legal, Financial Services, B2B Sales Teams"
        ),
        EternoServiceOffer(
            title = "Full-Stack Web & Native Mobile Engineering",
            category = "Software Engineering",
            priceRange = "\$25,000 - \$100,000",
            description = "High-performance React/Jetpack Compose/Flutter web and mobile applications engineered for high conversion and speed.",
            targetAudience = "FinTech, Healthcare, On-demand Services, Modern SaaS"
        ),
        EternoServiceOffer(
            title = "Managed DevSecOps & Security Auditing",
            category = "CyberSecurity",
            priceRange = "\$10,000 - \$30,000/yr",
            description = "SOC2 compliance preparation, penetration testing, continuous security monitoring, and vulnerability patching.",
            targetAudience = "Financial Institutions, Healthcare (HIPAA), Enterprise B2B"
        ),
        EternoServiceOffer(
            title = "Executive CTO Advisory & Tech Strategy",
            category = "Consulting",
            priceRange = "\$5,000 - \$15,000/mo",
            description = "Fractional CTO leadership, technology roadmap planning, vendor evaluation, and engineering team scaling.",
            targetAudience = "Growing Startups, PE Portfolio Companies, Non-tech Executives"
        )
    )

    fun getRecommendedServiceForTechStack(techStack: String, industry: String): EternoServiceOffer {
        val lowerTech = techStack.lowercase()
        val lowerInd = industry.lowercase()

        return when {
            lowerTech.contains("legacy") || lowerTech.contains("monolith") || lowerTech.contains("php 7") || lowerTech.contains("on-prem") ->
                services[0] // Cloud Modernization
            lowerInd.contains("health") || lowerInd.contains("medical") || lowerInd.contains("legal") ->
                services[1] // AI Enterprise Automation
            lowerInd.contains("fintech") || lowerInd.contains("wealth") || lowerInd.contains("finance") ->
                services[3] // DevSecOps & CyberSecurity
            lowerTech.contains("static") || lowerTech.contains("wordpress") || lowerTech.contains("drupal") ->
                services[2] // Full-Stack Web/Mobile
            else -> services[4] // Executive Advisory
        }
    }
}
