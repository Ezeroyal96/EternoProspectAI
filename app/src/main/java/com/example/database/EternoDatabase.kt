package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.models.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Business::class,
        Opportunity::class,
        FollowUp::class,
        NovaMemory::class,
        Proposal::class,
        ChatMessage::class,
        CompanyProfileEntity::class,
        KnowledgeServiceEntity::class,
        ServiceCategoryEntity::class,
        PricingTierEntity::class,
        IndustryServedEntity::class,
        FaqKnowledgeEntity::class,
        SalesPlaybookEntity::class,
        ObjectionHandlingEntity::class,
        PortfolioProjectEntity::class,
        ProposalTemplateEntity::class,
        BrandVoiceEntity::class,
        PolicyEntity::class,
        NovaSettingEntity::class,
        DiscoveredBusinessEntity::class,
        ProspectIntelligenceEntity::class,
        DiscoveryTemplateEntity::class,
        SearchHistoryEntity::class,
        WebsiteAnalysisEntity::class,
        BusinessIntelligenceReportEntity::class,
        OpportunityIntelligenceEntity::class,
        SalesStrategyEntity::class,
        ObjectionPredictorEntity::class,
        DecisionMakerEntity::class,
        ServiceBundleEntity::class,
        CampaignEntity::class,
        LearningOutcomeEntity::class,
        SalesPatternEntity::class,
        DealHealthEntity::class,
        ExecutiveBriefingEntity::class,
        TimelineEventEntity::class,
        RevenueForecastEntity::class,
        CommunicationDraftEntity::class,
        CoachSessionEntity::class,
        SmartReplyEntity::class,
        RelationshipTimelineRecordEntity::class,
        MeetingBriefEntity::class,
        FullProposalDocumentEntity::class,
        FollowUpIntelligenceEntity::class,
        RelationshipHealthRecordEntity::class,
        IndustryPlaybookConfigEntity::class,
        KnowledgeGapRecordEntity::class,
        WorkflowStageRecordEntity::class,
        MissionActionItemEntity::class,
        DailyBriefingEntity::class,
        MissionTimelineEventEntity::class,
        SmartNotificationEntity::class,
        ProductivityMetricsEntity::class,
        WeeklyMonthlyReflectionEntity::class,
        MissionControlSettingsEntity::class,
        AnalyticsSnapshotEntity::class,
        Sprint8RevenueForecastEntity::class,
        ExecutiveGoalEntity::class,
        ExecutiveReportEntity::class,
        AiExecutiveInsightEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class EternoDatabase : RoomDatabase() {

    abstract fun businessDao(): BusinessDao
    abstract fun opportunityDao(): OpportunityDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun memoryDao(): NovaMemoryDao
    abstract fun proposalDao(): ProposalDao
    abstract fun chatDao(): ChatDao
    abstract fun discoveryDao(): DiscoveryDao
    abstract fun sprint5Dao(): Sprint5Dao
    abstract fun sprint6Dao(): Sprint6Dao
    abstract fun sprint7Dao(): Sprint7Dao
    abstract fun sprint8Dao(): Sprint8Dao

    // Nova Core DAOs
    abstract fun companyProfileDao(): CompanyProfileDao
    abstract fun knowledgeServiceDao(): KnowledgeServiceDao
    abstract fun serviceCategoryDao(): ServiceCategoryDao
    abstract fun pricingTierDao(): PricingTierDao
    abstract fun industryServedDao(): IndustryServedDao
    abstract fun faqKnowledgeDao(): FaqKnowledgeDao
    abstract fun salesPlaybookDao(): SalesPlaybookDao
    abstract fun objectionHandlingDao(): ObjectionHandlingDao
    abstract fun portfolioProjectDao(): PortfolioProjectDao
    abstract fun proposalTemplateDao(): ProposalTemplateDao
    abstract fun brandVoiceDao(): BrandVoiceDao
    abstract fun policyDao(): PolicyDao
    abstract fun novaSettingDao(): NovaSettingDao

    companion object {
        @Volatile
        private var INSTANCE: EternoDatabase? = null

        fun getDatabase(context: Context): EternoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EternoDatabase::class.java,
                    "eterno_prospect_ai.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateSeedData(database)
                    }
                }
            }

            private suspend fun populateSeedData(db: EternoDatabase) {
                // Initial Businesses
                db.businessDao().insertBusiness(
                    Business(
                        name = "Apex Logistics Solutions",
                        industry = "Supply Chain & Freight",
                        location = "Dallas, TX",
                        website = "https://apexlogistics.io",
                        techStack = "Legacy PHP, Monolithic ERP, PHP 7.2",
                        leadScore = 95,
                        status = "Analyzed",
                        recommendedService = "Custom Cloud Logistics & Real-time Tracking Engine",
                        estimatedRevenue = "\$5M - \$10M",
                        notes = "Scalability bottlenecks reported on main dispatch tracking portal during peak hours."
                    )
                )
                db.businessDao().insertBusiness(
                    Business(
                        name = "Vanguard Medical Systems",
                        industry = "Healthcare Tech",
                        location = "Austin, TX",
                        website = "https://vanguardmed.org",
                        techStack = "On-prem Windows Server, REST API v1, MySQL",
                        leadScore = 89,
                        status = "New",
                        recommendedService = "HIPAA Compliant AI Automation & Cloud Portal",
                        estimatedRevenue = "\$12M+",
                        notes = "Seeking automated patient intake & AI document processing pipelines."
                    )
                )
                db.businessDao().insertBusiness(
                    Business(
                        name = "BlueFin Financial Partners",
                        industry = "FinTech & Wealth Management",
                        location = "Houston, TX",
                        website = "https://bluefinwealth.com",
                        techStack = "Java 8, Oracle DB, Static Web Front",
                        leadScore = 92,
                        status = "Qualified",
                        recommendedService = "CyberSecurity Audit & Mobile Client Portal",
                        estimatedRevenue = "\$25M+",
                        notes = "In urgent need of modernized Mobile iOS/Android app with biometrics."
                    )
                )

                // Hot Opportunities
                db.opportunityDao().insertOpportunity(
                    Opportunity(
                        businessName = "Apex Logistics Solutions",
                        contactPerson = "Marcus Vance (CTO)",
                        serviceRequested = "Cloud Logistics Engine & AI Dispatch Automation",
                        estimatedValue = 68000.0,
                        qualificationScore = 96,
                        stage = "Proposal Sent",
                        probability = 85,
                        nextAction = "Review proposal with Marcus on Thursday at 2:00 PM"
                    )
                )
                db.opportunityDao().insertOpportunity(
                    Opportunity(
                        businessName = "BlueFin Financial Partners",
                        contactPerson = "Sarah Jenkins (VP Ops)",
                        serviceRequested = "FinTech Security Modernization & Native Mobile App",
                        estimatedValue = 95000.0,
                        qualificationScore = 91,
                        stage = "Negotiation",
                        probability = 75,
                        nextAction = "Send updated SLA scope document for executive signoff"
                    )
                )
                db.opportunityDao().insertOpportunity(
                    Opportunity(
                        businessName = "Vanguard Medical Systems",
                        contactPerson = "Dr. Robert Sterling",
                        serviceRequested = "AI Document Intake & Workflow Automation",
                        estimatedValue = 45000.0,
                        qualificationScore = 88,
                        stage = "Discovery",
                        probability = 60,
                        nextAction = "Schedule technical discovery demo with engineering team"
                    )
                )

                // Today's Follow-ups
                db.followUpDao().insertFollowUp(
                    FollowUp(
                        prospectName = "Apex Logistics",
                        title = "Follow up with Marcus Vance on Custom Cloud Proposal",
                        category = "Proposal Review",
                        priority = "High",
                        dueDate = "Today, 2:00 PM",
                        completed = false,
                        notes = "Marcus requested clarification on multi-region failover response time."
                    )
                )
                db.followUpDao().insertFollowUp(
                    FollowUp(
                        prospectName = "BlueFin Financial",
                        title = "Send security compliance whitepaper to Sarah Jenkins",
                        category = "Email",
                        priority = "High",
                        dueDate = "Today, 4:30 PM",
                        completed = false,
                        notes = "Highlight SOC2 & end-to-end encryption architecture standards."
                    )
                )

                // Nova Memories
                db.memoryDao().insertMemory(
                    NovaMemory(
                        title = "Apex Logistics Decision Criteria",
                        detail = "Marcus Vance prioritizes 99.99% uptime guarantees over upfront licensing costs.",
                        category = "Client Preference"
                    )
                )

                // Starter Proposals
                db.proposalDao().insertProposal(
                    Proposal(
                        clientName = "Apex Logistics Solutions",
                        projectTitle = "Eterno Cloud Engine & Intelligent Dispatch System",
                        serviceCategory = "Cloud Architecture & AI Automation",
                        totalAmount = 68000.0,
                        summary = "Comprehensive modernization of Apex legacy dispatch system using high-throughput microservices and real-time AI route optimization.",
                        deliverables = "1. AWS Serverless Infrastructure\n2. Real-time Dispatch Dashboard\n3. Driver Mobile Companion App\n4. SLA Uptime Guarantee",
                        timelineWeeks = 8,
                        status = "Sent"
                    )
                )

                // Initial Assistant Chat Greeting
                db.chatDao().insertMessage(
                    ChatMessage(
                        sender = "Nova",
                        text = "Good morning, Anthony. I'm Nova, your AI Sales Intelligence Employee at Eterno Tech. Nova Core knowledge engine is fully active with 10+ master services ready for prospect matching."
                    )
                )

                // ==================== NOVA CORE KNOWLEDGE SEED DATA ====================
                // Company Profile
                db.companyProfileDao().insertOrUpdateProfile(CompanyProfileEntity())

                // Service Categories
                val categories = listOf(
                    ServiceCategoryEntity("CAT-CLOUD", "Cloud Architecture", "Scalable cloud infrastructure & Kubernetes microservices", "Cloud", 1),
                    ServiceCategoryEntity("CAT-AI", "Artificial Intelligence", "Custom Gemini agents, document automation & intake", "Psychology", 2),
                    ServiceCategoryEntity("CAT-DEV", "Software Engineering", "Full-stack web apps and native Android/iOS solutions", "Code", 3),
                    ServiceCategoryEntity("CAT-SEC", "CyberSecurity & DevSecOps", "SOC2 readiness, penetration testing & zero-trust compliance", "Security", 4),
                    ServiceCategoryEntity("CAT-CONSULT", "CTO Advisory", "Fractional CTO leadership, technology roadmap & vendor audit", "TipsAndUpdates", 5),
                    ServiceCategoryEntity("CAT-DATA", "Data & Analytics", "High-throughput streaming analytics and real-time ETL pipelines", "BarChart", 6)
                )
                categories.forEach { db.serviceCategoryDao().insertCategory(it) }

                // Master Service Catalog (10+ comprehensive services)
                val masterServices = listOf(
                    KnowledgeServiceEntity(
                        serviceId = "SVC-001",
                        category = "Cloud Architecture",
                        serviceName = "Custom Cloud Infrastructure Modernization",
                        shortDescription = "Migrate legacy server monoliths to high-speed, auto-scaling Kubernetes/AWS/GCP architectures with 99.99% uptime.",
                        detailedDescription = "Comprehensive transformation of legacy monolog servers, PHP/Java monoliths, and on-prem hardware into resilient containerized cloud environments. Features zero-downtime blue/green deployment and automated fallback.",
                        problemsSolved = "Unplanned downtime during peak hours, slow server load times, expensive maintenance for physical hardware, lack of multi-region redundancy.",
                        benefits = "99.99% Guaranteed SLA Uptime, 60% decrease in server operational overhead, automated load balancing across regions.",
                        deliverables = "1. IaC Terraform Scripts\n2. AWS/GCP Kubernetes Cluster Setup\n3. CI/CD GitHub Actions Pipeline\n4. 24/7 Monitoring Dashboard",
                        idealClientTypes = "Mid-market B2B companies, Logistics operators, SaaS platforms with >50k daily active users.",
                        industries = "Supply Chain, FinTech, E-Commerce, SaaS",
                        startingPrice = 25000.0,
                        estimatedDeliveryTime = "6 - 10 Weeks",
                        keywords = "Cloud, AWS, GCP, Kubernetes, Docker, DevOps, Microservices, Scalability",
                        upsellServices = "Managed DevSecOps & Security Auditing (SVC-004)",
                        crossSellServices = "Real-time Data Analytics Platform (SVC-006)",
                        salesPitch = "Stop letting legacy server crashes eat into your revenue. Eterno Tech modernizes your infrastructure with 99.99% uptime guarantees and automated multi-region backup.",
                        faqs = "Q: Will our services suffer downtime during migration?\nA: No, we utilize blue-green shadow deployments to guarantee zero interruption."
                    ),
                    KnowledgeServiceEntity(
                        serviceId = "SVC-002",
                        category = "Artificial Intelligence",
                        serviceName = "AI Enterprise Automation & Custom Agents",
                        shortDescription = "Deploy bespoke Gemini-powered AI employees, intake pipelines, and automated customer support agents.",
                        detailedDescription = "Custom artificial intelligence agents integrated directly into your existing ERP, CRM, or document processing pipeline. Built using fine-tuned Gemini models with strict data governance.",
                        problemsSolved = "High labor cost for manual data intake, slow customer response times, human error in document auditing and invoice processing.",
                        benefits = "80% reduction in manual intake handling time, 24/7 instant client response, seamless CRM auto-synchronization.",
                        deliverables = "1. Custom Gemini AI Engine Integration\n2. Document Parsing Pipeline\n3. Executive Analytics Dashboard\n4. Staff Training & SLA Support",
                        idealClientTypes = "Healthcare clinics, Law firms, B2B sales teams processing high volumes of client documentation.",
                        industries = "Healthcare, Legal Tech, Financial Services, Real Estate",
                        startingPrice = 20000.0,
                        estimatedDeliveryTime = "4 - 8 Weeks",
                        keywords = "AI, Gemini, Machine Learning, Automation, Intelligent Agents, Document Intake, CRM",
                        upsellServices = "Executive CTO Advisory & Tech Strategy (SVC-005)",
                        crossSellServices = "Full-Stack Web & Native Mobile Engineering (SVC-003)",
                        salesPitch = "Transform your manual labor bottlenecks into autonomous, high-speed AI workflows. Our custom Gemini agents handle document intake with 99.8% precision.",
                        faqs = "Q: Is our company data kept private?\nA: Yes, all AI integrations run isolated with zero public model training on your data."
                    ),
                    KnowledgeServiceEntity(
                        serviceId = "SVC-003",
                        category = "Software Engineering",
                        serviceName = "Full-Stack Web & Native Mobile Engineering",
                        shortDescription = "High-performance React, Jetpack Compose, and Flutter applications engineered for conversion and speed.",
                        detailedDescription = "End-to-end bespoke product development built from ground up with clean Kotlin/Jetpack Compose or React Native frontend and resilient Node.js / Go backend microservices.",
                        problemsSolved = "Outdated, sluggish mobile apps, poor user experience leading to churn, lack of real-time sync capabilities.",
                        benefits = "Sub-100ms UI interaction, offline-first mobile sync, 45% increase in user session retention.",
                        deliverables = "1. Production App Store / Play Store Release\n2. Source Code & Architecture Specs\n3. Web Admin Dashboard\n4. Automated Testing Suite",
                        idealClientTypes = "Fast-growing B2B/B2C startups, Financial services requiring biometrics, On-demand logistics platforms.",
                        industries = "FinTech, Healthcare, Logistics, On-demand Marketplaces",
                        startingPrice = 30000.0,
                        estimatedDeliveryTime = "8 - 12 Weeks",
                        keywords = "Mobile, iOS, Android, Jetpack Compose, React, Kotlin, Full-Stack, Web App",
                        upsellServices = "Custom Cloud Infrastructure Modernization (SVC-001)",
                        crossSellServices = "Managed DevSecOps & Security Auditing (SVC-004)",
                        salesPitch = "Empower your users with sleek, ultra-responsive native applications. We build cross-platform mobile solutions that users love.",
                        faqs = "Q: Do we own the source code after completion?\nA: Absolutely. Eterno Tech delivers 100% IP ownership to your company."
                    ),
                    KnowledgeServiceEntity(
                        serviceId = "SVC-004",
                        category = "CyberSecurity",
                        serviceName = "Managed DevSecOps & SOC2 Security Auditing",
                        shortDescription = "SOC2 compliance preparation, penetration testing, continuous security monitoring, and vulnerability patching.",
                        detailedDescription = "24/7 managed security shield for enterprise cloud systems. Includes continuous vulnerability scanning, end-to-end telemetry encryption, HIPAA/SOC2 readiness audits, and zero-trust policy enforcement.",
                        problemsSolved = "Cybersecurity compliance failure risk, unpatched vulnerabilities, risk of data breaches, delayed enterprise deals due to lack of SOC2 certification.",
                        benefits = "100% audit pass rate for SOC2 Type II compliance, instant threat detection, enhanced trust for enterprise procurement.",
                        deliverables = "1. Penetration Testing Report\n2. SOC2 Readiness Compliance Documentation\n3. Continuous Threat Scanner Setup\n4. Annual Security Audit Certificate",
                        idealClientTypes = "Companies storing sensitive customer data, FinTech apps, Healthcare SaaS providers.",
                        industries = "FinTech, Healthcare, Legal Tech, Government Contracting",
                        startingPrice = 15000.0,
                        estimatedDeliveryTime = "Ongoing Retainer / 4-week Sprint",
                        keywords = "Security, DevSecOps, SOC2, HIPAA, Penetration Testing, Encryption, Compliance",
                        upsellServices = "Custom Cloud Infrastructure Modernization (SVC-001)",
                        crossSellServices = "Executive CTO Advisory & Tech Strategy (SVC-005)",
                        salesPitch = "Pass enterprise security audits with confidence. We turn security compliance into a sales accelerator for your enterprise deals.",
                        faqs = "Q: How fast can you perform a security audit?\nA: Initial vulnerability assessment takes 5 business days."
                    ),
                    KnowledgeServiceEntity(
                        serviceId = "SVC-005",
                        category = "Consulting",
                        serviceName = "Executive CTO Advisory & Tech Strategy",
                        shortDescription = "Fractional CTO leadership, technology roadmap planning, vendor evaluation, and engineering team scaling.",
                        detailedDescription = "Senior technical executive leadership provided on a flexible retainer basis. Ideal for non-technical CEOs or growing teams needing architecture guidance, technical hiring oversight, and vendor contract negotiations.",
                        problemsSolved = "Lack of in-house technical vision, expensive hiring mistakes, poor vendor vendor selection, lack of engineering velocity.",
                        benefits = "Save $200k+ compared to a full-time CTO salary, clear 12-month technology roadmap, accelerated engineering execution.",
                        deliverables = "1. Monthly Executive Strategy Sessions\n2. Technical Architecture Blueprints\n3. Engineering Team Code Reviews\n4. Vendor Selection Matrix",
                        idealClientTypes = "PE portfolio companies, Non-tech founders, Scale-ups expanding their engineering organization.",
                        industries = "All Technology & Digital Enterprise Sectors",
                        startingPrice = 7500.0,
                        estimatedDeliveryTime = "Monthly Retainer",
                        keywords = "CTO, Strategy, Consulting, Fractional Executive, Architecture, Leadership",
                        upsellServices = "Full-Stack Web & Native Mobile Engineering (SVC-003)",
                        crossSellServices = "AI Enterprise Automation & Custom Agents (SVC-002)",
                        salesPitch = "Get fractional CTO leadership from veteran software architects at a fraction of the cost of a full-time executive.",
                        faqs = "Q: How many hours per month are included?\nA: Flexible plans ranging from 15 to 40 hours of direct executive consultation."
                    ),
                    KnowledgeServiceEntity(
                        serviceId = "SVC-006",
                        category = "Data Engineering",
                        serviceName = "Real-Time Data Analytics & Streaming Platform",
                        shortDescription = "High-throughput data streaming pipelines with live executive dashboards and predictive telemetry.",
                        detailedDescription = "Build low-latency streaming infrastructure using Apache Kafka, BigQuery, and custom dashboard engines to track operational KPIs in real time.",
                        problemsSolved = "Delayed daily reporting, siloed database metrics, inability to predict supply chain bottlenecks or customer churn.",
                        benefits = "Real-time visibility into revenue metrics, sub-second query execution across millions of rows, automated anomaly alerts.",
                        deliverables = "1. Real-time Streaming Pipeline\n2. Custom Executive BI Dashboard\n3. Automated Anomaly Detection Alerts",
                        idealClientTypes = "Logistics providers, E-commerce marketplaces, High-frequency financial services.",
                        industries = "Supply Chain, E-Commerce, FinTech, Telecommunications",
                        startingPrice = 22000.0,
                        estimatedDeliveryTime = "6 - 8 Weeks",
                        keywords = "Data, Analytics, Streaming, Kafka, BigQuery, Real-time Dashboard, BI",
                        upsellServices = "AI Enterprise Automation & Custom Agents (SVC-002)",
                        crossSellServices = "Custom Cloud Infrastructure Modernization (SVC-001)",
                        salesPitch = "Transform raw transactional data into actionable executive insights with real-time streaming analytics.",
                        faqs = "Q: Can it connect to our existing SQL database?\nA: Yes, we build non-blocking Change Data Capture (CDC) connectors."
                    ),
                    KnowledgeServiceEntity(
                        serviceId = "SVC-007",
                        category = "Cloud Architecture",
                        serviceName = "High-Throughput Microservice API Gateway",
                        shortDescription = "Decouple monolithic backend databases with modular, high-speed gRPC/REST microservices.",
                        detailedDescription = "Transform fragile backend architectures into resilient microservice meshes equipped with rate limiting, JWT authentication, and edge caching.",
                        problemsSolved = "API timeout errors during traffic spikes, slow multi-database joins, single point of failure bottlenecks.",
                        benefits = "Capable of handling 10,000+ requests per second, isolated fault tolerance, modular independent service releases.",
                        deliverables = "1. Microservice API Mesh Architecture\n2. OpenAPI Specification Docs\n3. Automated Rate Limiting Gateway",
                        idealClientTypes = "High-growth SaaS apps, Payment gateways, Enterprise web portals.",
                        industries = "FinTech, E-Commerce, SaaS",
                        startingPrice = 18000.0,
                        estimatedDeliveryTime = "4 - 6 Weeks",
                        keywords = "API, Microservices, gRPC, REST, API Gateway, Node.js, Go",
                        upsellServices = "Managed DevSecOps & Security Auditing (SVC-004)",
                        crossSellServices = "Full-Stack Web & Native Mobile Engineering (SVC-003)",
                        salesPitch = "Build an unshakeable API foundation that easily scales to handle millions of user requests.",
                        faqs = "Q: Will our frontend require complete rewrite?\nA: No, we provide backward-compatible API adapter endpoints during migration."
                    ),
                    KnowledgeServiceEntity(
                        serviceId = "SVC-008",
                        category = "Artificial Intelligence",
                        serviceName = "Autonomous AI Sales Intelligence Agent",
                        shortDescription = "Deploy Nova-powered automated lead enrichment, website auditing, and proposal generation engines.",
                        detailedDescription = "Integrate our proprietary AI prospect discovery platform into your sales team workflow. Automatically identifies target businesses, scans web tech stacks, and drafts tailored sales collateral.",
                        problemsSolved = "High manual sales research time, cold outreach low conversion rates, slow proposal creation cycles.",
                        benefits = "5x increase in qualified prospect outreach, 85% time savings on proposal drafting.",
                        deliverables = "1. White-labeled Nova Prospect Engine\n2. CRM Auto-Sync Integration\n3. Sales Collateral Auto-Drafter",
                        idealClientTypes = "B2B agencies, Software consultancies, Enterprise sales organizations.",
                        industries = "B2B Services, Software, Staffing, Corporate Consulting",
                        startingPrice = 28000.0,
                        estimatedDeliveryTime = "4 - 6 Weeks",
                        keywords = "Nova, Sales AI, Lead Scoring, Prospect Intelligence, Proposal Generator",
                        upsellServices = "Executive CTO Advisory & Tech Strategy (SVC-005)",
                        crossSellServices = "AI Enterprise Automation & Custom Agents (SVC-002)",
                        salesPitch = "Supercharge your B2B sales team with Nova — your autonomous 24/7 AI Sales Intelligence Employee.",
                        faqs = "Q: Can Nova integrate with Salesforce or Hubspot?\nA: Yes, native bi-directional CRM syncing is fully supported."
                    )
                )
                masterServices.forEach { db.knowledgeServiceDao().insertService(it) }

                // Pricing Tiers
                val pricingTiers = listOf(
                    PricingTierEntity("TIER-01", "Cloud Architecture", "Starter Cloud Migration", "\$15,000 - \$25,000", "Fixed Milestone", "Single cloud provider setup, IaC deployment scripts, 99.9% uptime target", "99.9% Uptime SLA"),
                    PricingTierEntity("TIER-02", "Cloud Architecture", "Enterprise Multi-Region Cluster", "\$50,000 - \$100,000+", "Milestone + Retainer", "Multi-region fallback, Kubernetes auto-scaling, 24/7 incident response", "99.99% Uptime SLA"),
                    PricingTierEntity("TIER-03", "Artificial Intelligence", "Custom AI Agent Workflow", "\$20,000 - \$45,000", "Fixed Milestone", "Fine-tuned Gemini model, document parsing, CRM sync, 1-month post-launch support", "Sub-2s response SLA"),
                    PricingTierEntity("TIER-04", "Software Engineering", "Native Mobile / Web Application", "\$30,000 - \$80,000", "Milestone Based", "iOS, Android & Web, Jetpack Compose UI, Node.js API, App Store submission", "90-day bug warranty")
                )
                pricingTiers.forEach { db.pricingTierDao().insertPricingTier(it) }

                // Industries Served
                val industries = listOf(
                    IndustryServedEntity("IND-01", "Supply Chain & Logistics", "Legacy monolithic dispatch, lack of real-time driver tracking, expensive downtime during peak delivery hours.", "PHP 7.x, Legacy MySQL, Windows Server", "DOT & Cargo Tracking Compliance", "Apex Logistics saved $140,000/yr by migrating legacy dispatch to Eterno Cloud Engine.", "SVC-001, SVC-006"),
                    IndustryServedEntity("IND-02", "Healthcare & Medical Tech", "Manual patient intake queues, paper document auditing, compliance risks with unencrypted records.", "On-Prem Windows Server, Legacy SQL, REST v1", "HIPAA Compliance & SOC2 Security", "Vanguard Medical automated patient intake document processing with 99.8% precision.", "SVC-002, SVC-004"),
                    IndustryServedEntity("IND-03", "FinTech & Wealth Management", "Sluggish mobile user experience, lack of biometric login, delayed SOC2 certification.", "Java 8, Oracle DB, Static Web Front", "FINRA, SEC, SOC2 Type II, End-to-End Encryption", "BlueFin Financial deployed native mobile app with biometrics in 10 weeks.", "SVC-003, SVC-004"),
                    IndustryServedEntity("IND-04", "Legal Tech & Professional Services", "Time-consuming contract review, manual client intake, unstructured file organization.", "SharePoint, On-prem File Storage", "Attorney-Client Data Privilege & Encryption", "Justice Solutions automated contract summaries, saving 15 hours per partner weekly.", "SVC-002, SVC-005")
                )
                industries.forEach { db.industryServedDao().insertIndustry(it) }

                // FAQs
                val faqs = listOf(
                    FaqKnowledgeEntity("FAQ-01", "What makes Eterno Tech different from traditional software agencies?", "Eterno Tech integrates autonomous AI employees (like Nova) directly into your workflow while engineering high-throughput, cloud-native architecture backed by strict SLAs and 100% IP ownership.", "General", "Eterno, Differentiators, Agency, AI", "SVC-001"),
                    FaqKnowledgeEntity("FAQ-02", "How does Nova AI assist our sales and operations team?", "Nova continuously scans market telemetry, audits target company websites, recommends tailored service offerings, and drafts client proposals automatically.", "AI Employees", "Nova, AI Sales, Proposals, Telemetry", "SVC-008"),
                    FaqKnowledgeEntity("FAQ-03", "Do clients retain full ownership of source code and IP?", "Yes. Eterno Tech transfers 100% full intellectual property and source code ownership upon project completion.", "Legal & IP", "IP, Source Code, Ownership, Licensing", "SVC-003"),
                    FaqKnowledgeEntity("FAQ-04", "What is Eterno Tech's typical project timeline?", "Sprint timelines range from 4 to 12 weeks depending on scope complexity. We operate in bi-weekly deployable sprints.", "Project Delivery", "Timeline, Sprints, Agile, Delivery", "SVC-001"),
                    FaqKnowledgeEntity("FAQ-05", "How do you ensure enterprise cloud security during migration?", "All cloud builds follow zero-trust security standards, end-to-end data encryption, and automated SOC2 / HIPAA compliance audits.", "CyberSecurity", "Security, Encryption, Zero-trust, SOC2", "SVC-004")
                )
                faqs.forEach { db.faqKnowledgeDao().insertFaq(it) }

                // Sales Playbooks
                val playbooks = listOf(
                    SalesPlaybookEntity(
                        playbookId = "PB-01",
                        title = "CTO Technical Modernization Pitch",
                        targetScenario = "CTO facing legacy monolithic technical debt and server crashes.",
                        targetPersona = "Chief Technology Officer / VP of Engineering",
                        elevatorPitch = "We eliminate your infrastructure bottlenecks with zero downtime cloud modernization, guaranteed 99.99% uptime, and IaC Terraform deployment.",
                        keyQualifyingQuestions = "1. What is your current TTFB during peak traffic?\n2. How much time does your team spend managing server patches?\n3. Do you have multi-region auto-failover active?",
                        winTheme = "Uncompromising Uptime & Engineering Rigor"
                    ),
                    SalesPlaybookEntity(
                        playbookId = "PB-02",
                        title = "VP Operations AI Intake Pitch",
                        targetScenario = "VP Operations dealing with bloated manual labor intake costs and document backlog.",
                        targetPersona = "VP Operations / Chief Operating Officer",
                        elevatorPitch = "Deploy custom Gemini AI intake agents that handle client documentation 80% faster with 99.8% precision, cutting operating overhead immediately.",
                        keyQualifyingQuestions = "1. How many hours per week does your team spend manually typing intake files?\n2. What is your current error rate on client documentation?\n3. How fast do new leads receive a response?",
                        winTheme = "Immediate ROI & 80% Time Reduction"
                    )
                )
                playbooks.forEach { db.salesPlaybookDao().insertPlaybook(it) }

                // Objection Handling Matrix
                val objections = listOf(
                    ObjectionHandlingEntity(
                        objectionId = "OBJ-01",
                        commonObjection = "Your pricing is higher than standard offshore software development shops.",
                        rootConcern = "Fear of overpaying or misallocating Q3/Q4 engineering budget.",
                        recommendedResponse = "Offshore shops often charge lower hourly rates but lead to severe technical debt, security flaws, and missed deadlines. Eterno Tech delivers senior US architects, 99.99% uptime SLAs, and 100% IP code ownership.",
                        reframeStrategy = "Reframe from hourly cost to total cost of downtime and rework.",
                        proofPoints = "Apex Logistics reduced annual server maintenance costs by $140,000 after Eterno Tech's cloud modernization."
                    ),
                    ObjectionHandlingEntity(
                        objectionId = "OBJ-02",
                        commonObjection = "We already have an in-house engineering team handling these projects.",
                        rootConcern = "Reluctance to disrupt internal team or feeling that external help is unnecessary.",
                        recommendedResponse = "We don't replace your in-house engineering team; we augment them. Eterno Tech handles the heavy lifting of cloud migration or custom AI model fine-tuning so your core team can stay focused on product features.",
                        reframeStrategy = "Position Eterno Tech as an specialized force multiplier, not a replacement.",
                        proofPoints = "Vanguard Medical's internal dev team completed 3x more feature tickets once Eterno Tech automated their CI/CD and AI intake engine."
                    )
                )
                objections.forEach { db.objectionHandlingDao().insertObjection(it) }

                // Portfolio Projects
                val portfolioProjects = listOf(
                    PortfolioProjectEntity("PORT-01", "Supply Chain & Logistics", "Apex Logistics Cloud Dispatch Engine", "Legacy PHP monolith failing during peak hours.", "Migrated to Kubernetes on AWS with real-time route optimization.", "Reduced downtime to 0% and saved $140,000 annually.", "Kubernetes, AWS, Terraform, Kotlin, Node.js"),
                    PortfolioProjectEntity("PORT-02", "FinTech & Wealth Management", "BlueFin Native Biometric Mobile App", "Sluggish mobile interface causing 32% user abandonment.", "Rebuilt native Android app with Jetpack Compose & biometric encryption.", "Increased active user retention by 48% in 60 days.", "Kotlin, Jetpack Compose, Biometrics, SOC2 Encryption")
                )
                portfolioProjects.forEach { db.portfolioProjectDao().insertPortfolioProject(it) }

                // Proposal Templates
                val proposalTemplates = listOf(
                    ProposalTemplateEntity(
                        templateId = "TMPL-01",
                        templateName = "Enterprise Cloud Modernization SOW",
                        category = "Cloud Architecture",
                        executiveSummaryTemplate = "Eterno Tech proposes a comprehensive cloud modernization initiative for {CLIENT_NAME} designed to eliminate legacy infrastructure bottlenecks, improve system availability to 99.99%, and lower cloud operating expenditure.",
                        scopeSection = "1. Architectural Audit & IaC Definition\n2. Kubernetes Cluster Deployment\n3. CI/CD Automated Pipeline\n4. Load Testing & Security Hardening",
                        deliverablesTemplate = "1. Production IaC Repository\n2. Admin Monitoring Dashboard\n3. SLA Maintenance Contract",
                        termsAndConditions = "50% upfront payment upon contract signoff, 50% upon milestone acceptance."
                    )
                )
                proposalTemplates.forEach { db.proposalTemplateDao().insertTemplate(it) }

                // Brand Voice
                val brandVoiceEntries = listOf(
                    BrandVoiceEntity("VOICE-01", "Executive Composure", "Speak directly, confidently, and clearly without jargon or fluff.", "DO: Focus on ROI, uptime, and technical precision.", "DON'T: Use hype words like 'jaw-dropping', 'magic', or sales pressure.", "Peer-level technology partner"),
                    BrandVoiceEntity("VOICE-02", "Engineering Rigor", "Demonstrate deep understanding of system architecture, security, and scalability.", "DO: Reference concrete metrics, SLAs, and technical specifications.", "DON'T: Make vague promises without architectural backing.", "Master technology craftsman")
                )
                brandVoiceEntries.forEach { db.brandVoiceDao().insertBrandVoice(it) }

                // Policies
                val policies = listOf(
                    PolicyEntity("POL-01", "Data Security & Privacy Commitment", "Data Governance", "Zero public model training on client datasets. All data encrypted in transit (TLS 1.3) and at rest (AES-256).", "Eterno Tech adheres strictly to zero-trust principles. All client datasets, credentials, and API access keys remain fully isolated.", "2026-07-24"),
                    PolicyEntity("POL-02", "Uptime & SLA Guarantee Policy", "Operations", "99.99% uptime guarantee for tier-2 cloud architecture deployments.", "In the event of unscheduled downtime exceeding SLA allowances, Eterno Tech provides service credits according to our SLA framework.", "2026-07-24")
                )
                policies.forEach { db.policyDao().insertPolicy(it) }

                // Settings
                val settings = listOf(
                    NovaSettingEntity("SET-01", "ACTIVE", "Nova Knowledge Engine Status", "System"),
                    NovaSettingEntity("SET-02", "Gemini 2.5 Flash", "Active Primary AI Model", "AI Models"),
                    NovaSettingEntity("SET-03", "ENABLED", "Real-Time Prospect Telemetry Indexing", "Telemetry"),
                    NovaSettingEntity("SET-04", "100%", "Offline Knowledge Base Sync Ratio", "Storage")
                )
                settings.forEach { db.novaSettingDao().insertSetting(it) }

                // Sprint 3 Seed Discovery Templates
                val templates = listOf(
                    DiscoveryTemplateEntity(templateName = "Schools & Universities", industry = "Education", category = "Education & Institutional", defaultKeywords = "School, University, Academy, College", iconName = "School"),
                    DiscoveryTemplateEntity(templateName = "Hotels & Hospitality", industry = "Hospitality", category = "Hotels & Tourism", defaultKeywords = "Hotel, Resort, Suites, Lodge", iconName = "Hotel"),
                    DiscoveryTemplateEntity(templateName = "Hospitals & Medical Centers", industry = "Healthcare", category = "Healthcare Tech", defaultKeywords = "Hospital, Clinic, Diagnostics, Medical Center", iconName = "LocalHospital"),
                    DiscoveryTemplateEntity(templateName = "Churches & Religious Centers", industry = "Community", category = "Non-Profit & Religious", defaultKeywords = "Church, Temple, Worship, Ministry", iconName = "Church"),
                    DiscoveryTemplateEntity(templateName = "NGOs & Non-Profits", industry = "Non-Profit", category = "NGO & Foundation", defaultKeywords = "Foundation, NGO, Community, Charity", iconName = "VolunteerActivism"),
                    DiscoveryTemplateEntity(templateName = "Restaurants & Dining Groups", industry = "Food & Beverage", category = "Hospitality", defaultKeywords = "Restaurant, Dining, Bistro, Catering", iconName = "Restaurant"),
                    DiscoveryTemplateEntity(templateName = "Manufacturers & Factories", industry = "Manufacturing", category = "Industrial & Supply Chain", defaultKeywords = "Manufacturing, Factory, Industrial, Assembly", iconName = "PrecisionManufacturing"),
                    DiscoveryTemplateEntity(templateName = "Retail Stores & Chains", industry = "Retail", category = "Commerce", defaultKeywords = "Store, Outlet, Boutique, Supermarket", iconName = "Storefront"),
                    DiscoveryTemplateEntity(templateName = "Law Firms & Legal Services", industry = "Legal", category = "Professional Services", defaultKeywords = "Law Firm, Attorneys, Legal, Defense", iconName = "Gavel"),
                    DiscoveryTemplateEntity(templateName = "Real Estate & Property Developers", industry = "Real Estate", category = "Property Management", defaultKeywords = "Real Estate, Leasing, Property, Realty", iconName = "Apartment"),
                    DiscoveryTemplateEntity(templateName = "Banks & Credit Unions", industry = "Financial Services", category = "FinTech & Banking", defaultKeywords = "Bank, Credit Union, Trust, Commercial Banking", iconName = "AccountBalance")
                )
                templates.forEach { db.discoveryDao().insertDiscoveryTemplate(it) }

                // Initial Seed Search History
                val searchHistory = listOf(
                    SearchHistoryEntity(query = "Supply Chain Freight Logistics", industry = "Supply Chain", city = "Austin", state = "TX", connectorUsed = "Google Places Connector", resultsCount = 8, isFavorite = true),
                    SearchHistoryEntity(query = "Healthcare Medical Diagnostic Clinics", industry = "Healthcare", city = "Dallas", state = "TX", connectorUsed = "Google Places Connector", resultsCount = 12, isFavorite = true),
                    SearchHistoryEntity(query = "FinTech Wealth Management Trust", industry = "FinTech", city = "Houston", state = "TX", connectorUsed = "Bing Maps Connector", resultsCount = 6, isFavorite = false)
                )
                searchHistory.forEach { db.discoveryDao().insertSearchHistory(it) }

                // ==================== SPRINT 5 SEED DATA ====================
                // Service Bundles
                val bundles = listOf(
                    ServiceBundleEntity(
                        bundleCode = "BUNDLE-GROWTH",
                        bundleName = "Digital Growth Package",
                        description = "Full web performance revamp, mobile-responsive intake, and SEO optimization.",
                        includedServicesJson = "[\"SVC-003\", \"Website Performance Audit\", \"Local SEO Meta Package\"]",
                        totalOriginalPrice = 38000.0,
                        bundledPrice = 29500.0,
                        estimatedSavings = 8500.0
                    ),
                    ServiceBundleEntity(
                        bundleCode = "BUNDLE-AI-BIZ",
                        bundleName = "AI Business Package",
                        description = "Bespoke Gemini AI Client Agent, document parsing pipeline, and auto-CRM sync.",
                        includedServicesJson = "[\"SVC-002\", \"SVC-008\", \"Custom Gemini Agent\"]",
                        totalOriginalPrice = 48000.0,
                        bundledPrice = 38000.0,
                        estimatedSavings = 10000.0
                    ),
                    ServiceBundleEntity(
                        bundleCode = "BUNDLE-AUTO",
                        bundleName = "Business Automation Package",
                        description = "End-to-end cloud microservices, workflow automation, and real-time streaming analytics.",
                        includedServicesJson = "[\"SVC-001\", \"SVC-006\", \"SVC-007\"]",
                        totalOriginalPrice = 65000.0,
                        bundledPrice = 52000.0,
                        estimatedSavings = 13000.0
                    ),
                    ServiceBundleEntity(
                        bundleCode = "BUNDLE-MKTG",
                        bundleName = "Marketing Acceleration Package",
                        description = "Nova Prospect Engine, automated campaign workflows, and WhatsApp intro sequences.",
                        includedServicesJson = "[\"SVC-008\", \"Nova Prospect Engine\", \"Outreach Automation\"]",
                        totalOriginalPrice = 35000.0,
                        bundledPrice = 27000.0,
                        estimatedSavings = 8000.0
                    )
                )
                db.sprint5Dao().insertServiceBundles(bundles)

                // Strategic Campaigns
                val initialCampaign = CampaignEntity(
                    campaignName = "Hotels in Port Harcourt",
                    targetIndustry = "Hospitality",
                    targetLocation = "Port Harcourt, NG",
                    status = "Active",
                    discoveredCount = 14,
                    analyzedCount = 10,
                    qualifiedOpportunitiesCount = 6,
                    totalEstimatedValue = 185000.0,
                    outreachPlanSummary = "Discover regional hotels -> Audit booking & intake forms -> Pitch AI Reservation Chatbot (SVC-002)",
                    isReusableTemplate = true
                )
                db.sprint5Dao().insertCampaign(initialCampaign)

                // Sales Patterns
                val patterns = listOf(
                    SalesPatternEntity(
                        patternCategory = "Top Industry",
                        title = "Supply Chain & Logistics High Closing Rate",
                        metricValue = "82% Win Rate",
                        evidenceCount = 12,
                        explanation = "Logistics operators experience severe downtime costs and quickly adopt Cloud Infrastructure Modernization (SVC-001)."
                    ),
                    SalesPatternEntity(
                        patternCategory = "Top Bundle",
                        title = "AI Business Package Preferred by Healthcare",
                        metricValue = "68% Bundle Conversion",
                        evidenceCount = 9,
                        explanation = "Clinics prefer bundled AI Intake + CRM Sync rather than piecemeal custom software."
                    ),
                    SalesPatternEntity(
                        patternCategory = "Top Channel",
                        title = "WhatsApp Video Demo High Response",
                        metricValue = "3.4x Faster Response",
                        evidenceCount = 15,
                        explanation = "Decision makers reply significantly faster to 60-second WhatsApp screen recordings."
                    )
                )
                db.sprint5Dao().insertSalesPatterns(patterns)

                // Learning Outcomes
                val learningOutcomes = listOf(
                    LearningOutcomeEntity(
                        placeId = "SEED-001",
                        businessName = "Apex Logistics Solutions",
                        industry = "Supply Chain",
                        outcomeStage = "Proposal accepted",
                        dealValue = 68000.0,
                        outreachChannelUsed = "Executive Intro Call + Technical Whitepaper",
                        serviceBundleUsed = "Business Automation Package",
                        closingTimeDays = 12,
                        keyFactorForOutcome = "Guaranteed 99.99% uptime SLA overcame hesitation on cloud migration."
                    ),
                    LearningOutcomeEntity(
                        placeId = "SEED-002",
                        businessName = "Vanguard Medical Systems",
                        industry = "Healthcare",
                        outcomeStage = "Meeting booked",
                        dealValue = 45000.0,
                        outreachChannelUsed = "WhatsApp Live Demo Video",
                        serviceBundleUsed = "AI Business Package",
                        closingTimeDays = 5,
                        keyFactorForOutcome = "80% reduction in manual intake labor resonated strongly with Dr. Sterling."
                    )
                )
                learningOutcomes.forEach { db.sprint5Dao().insertLearningOutcome(it) }

                // Revenue Forecasts
                val forecasts = listOf(
                    RevenueForecastEntity(
                        timeframe = "Weekly",
                        pipelineForecast = 45000.0,
                        confirmedRevenue = 15000.0,
                        weightedForecast = 32000.0,
                        targetGoal = 40000.0,
                        forecastNotes = "Apex Logistics proposal review set for Thursday."
                    ),
                    RevenueForecastEntity(
                        timeframe = "Monthly",
                        pipelineForecast = 208000.0,
                        confirmedRevenue = 68000.0,
                        weightedForecast = 145000.0,
                        targetGoal = 150000.0,
                        forecastNotes = "Strong pipeline across Logistics, FinTech, and Healthcare."
                    ),
                    RevenueForecastEntity(
                        timeframe = "Quarterly",
                        pipelineForecast = 580000.0,
                        confirmedRevenue = 180000.0,
                        weightedForecast = 390000.0,
                        targetGoal = 400000.0,
                        forecastNotes = "On track to reach Q3 revenue targets with Nova AI employee assistance."
                    ),
                    RevenueForecastEntity(
                        timeframe = "Annual",
                        pipelineForecast = 2200000.0,
                        confirmedRevenue = 650000.0,
                        weightedForecast = 1500000.0,
                        targetGoal = 1800000.0,
                        forecastNotes = "Eterno Tech scale-up trajectory projected at 2.8x ARR expansion."
                    )
                )
                db.sprint5Dao().insertRevenueForecasts(forecasts)

                // Executive Briefing
                val briefing = ExecutiveBriefingEntity(
                    briefingDate = "2026-07-24",
                    highPriorityProspectsCount = 5,
                    todayFollowUpsCount = 2,
                    pendingProposalsCount = 2,
                    estimatedPipelineValue = 208000.0,
                    monthlyRevenueForecast = 145000.0,
                    newOpportunitiesCount = 4,
                    risksRequiringAttentionCount = 1,
                    executiveSummaryText = "Good morning Anthony. Nova has identified 5 high-priority opportunities today. Apex Logistics ($68k) and BlueFin Financial ($95k) are in late sales stages. Recommended focus: Call Marcus Vance at 2:00 PM."
                )
                db.sprint5Dao().insertExecutiveBriefing(briefing)
            }
        }
    }
}
