package com.example.discovery.hub

import com.example.models.*
import org.json.JSONArray
import org.json.JSONObject

/**
 * Nova Communication & Relationship Intelligence Suite Engine (Sprint 6)
 * Integrates Proposal Agent, Conversation Coach, Smart Reply, Relationship Manager,
 * Meeting Assistant, Proposal Intelligence, Follow-up Intelligence, Playbooks, Knowledge Gap Detector,
 * Workflow Engine, and Explainability Engine.
 */
object NovaCommunicationEngine {

    // ==========================================
    // 1. PROPOSAL AGENT
    // ==========================================
    object ProposalAgent {
        fun generateDraft(
            business: DiscoveredBusinessEntity,
            intelligence: ProspectIntelligenceEntity?,
            websiteAnalysis: WebsiteAnalysisEntity?,
            oppIntel: OpportunityIntelligenceEntity?,
            draftType: String,
            recipientName: String = "Management"
        ): CommunicationDraftEntity {
            val businessName = business.name
            val industry = business.industry.ifBlank { "Local Business" }
            val websiteUrl = business.website.ifBlank { "your official website" }

            val topDeficiency = when {
                websiteAnalysis?.hasSsl == false -> "the lack of HTTPS security SSL protection"
                websiteAnalysis?.isMobileResponsive == false -> "mobile rendering issues causing visitor drop-offs"
                websiteAnalysis?.hasContactForms == false -> "missing online inquiry forms and booking options"
                websiteAnalysis?.aiChatbotDetected == false -> "lack of 24/7 automated customer lead capture"
                else -> "untapped digital automation and customer engagement channels"
            }

            val subject: String
            val body: String
            val channel: String
            val tone: String

            when (draftType) {
                "WhatsApp" -> {
                    channel = "WhatsApp"
                    tone = "Consultative"
                    subject = "Quick question regarding $businessName"
                    body = """
                        Hello $recipientName, this is Anthony from Eterno Tech. 
                        
                        I was reviewing $businessName's digital presence ($websiteUrl) and noticed $topDeficiency, which may be costing you warm client inquiries each week. 
                        
                        We recently helped a similar $industry streamline their digital intake with automated AI lead capture. Would you be open to a 5-minute chat or brief WhatsApp demo this week?
                        
                        Best regards,
                        Anthony | Eterno Tech
                    """.trimIndent()
                }
                "Email" -> {
                    channel = "Email"
                    tone = "Professional"
                    subject = "Digital Performance & Growth Proposal for $businessName"
                    body = """
                        Dear $recipientName,

                        I hope this email finds you well.

                        At Eterno Tech, we specialize in high-impact software, website optimization, and AI automation solutions for $industry leaders like $businessName.

                        During a recent performance evaluation of your online channels, we identified key growth opportunities regarding $topDeficiency. Addressing these can significantly increase your customer conversion rate and operational efficiency.

                        Key recommendations for $businessName:
                        1. Deploy 24/7 AI Lead Capture & Inquiries Assistant.
                        2. Implement mobile-first responsive performance optimization.
                        3. Integrate automated client appointment scheduling.

                        I would welcome the opportunity to share a tailored 10-minute briefing. Are you available for a brief call on Tuesday or Wednesday morning?

                        Warm regards,

                        Anthony
                        Senior Digital Strategist | Eterno Tech
                    """.trimIndent()
                }
                "Proposal Brief" -> {
                    channel = "Email"
                    tone = "Consultative"
                    subject = "Executive Proposal Brief — $businessName Digital Transformation"
                    body = """
                        EXECUTIVE PROPOSAL BRIEF: $businessName
                        
                        1. OBJECTIVE: Enhance digital presence, automate customer intake, and maximize revenue conversion for $businessName.
                        
                        2. KEY OBSERVED GAPS:
                        - $topDeficiency.
                        - Underutilized digital channels in the $industry market.
                        
                        3. RECOMMENDED ETERNO TECH SOLUTIONS:
                        - AI Business Concierge & Chatbot (24/7 response).
                        - High-Performance Web & Mobile Customer Portal.
                        - Managed Cloud Infrastructure & DevSecOps.
                        
                        4. ESTIMATED IMPACT: Up to +35% lead conversion boost and over $15,000+ in annual efficiency gains.
                        
                        Prepared by Anthony (Eterno Tech AI Employee Nova).
                    """.trimIndent()
                }
                "Quotation Draft" -> {
                    channel = "Email"
                    tone = "Professional"
                    subject = "Formal Quotation & Scope Statement — $businessName"
                    body = """
                        FORMAL QUOTATION FOR $businessName
                        
                        Item 1: Custom Web & Mobile Application Suite
                        - High-performance responsive design, SSL setup, contact intake integration.
                        - Investment: $12,500
                        
                        Item 2: Eterno AI Customer Lead Concierge
                        - 24/7 automated inquiry response, WhatsApp integration, CRM syncing.
                        - Investment: $4,500
                        
                        Item 3: Managed Cloud & DevSecOps Retainer (Annual)
                        - 99.9% uptime SLA, security monitoring, daily backups.
                        - Investment: $3,000 / year
                        
                        TOTAL PROPOSAL VALUE: $20,000 USD
                        
                        Terms: 50% initial milestone deposit, 50% upon final acceptance & delivery.
                        Issued by Eterno Tech.
                    """.trimIndent()
                }
                "Meeting Invitation" -> {
                    channel = "WhatsApp"
                    tone = "Friendly"
                    subject = "Brief Meeting Invitation: $businessName Digital Growth"
                    body = """
                        Hi $recipientName,
                        
                        Following up on our recent notes about $businessName, I'd love to invite you to a brief 15-minute virtual meeting. 
                        
                        We will demonstrate live AI intake tools and review tailored solutions for $businessName.
                        
                        Proposed Times:
                        - Option A: Tuesday at 10:00 AM
                        - Option B: Wednesday at 2:00 PM
                        
                        Please let me know which time works best for your schedule!
                        
                        Best,
                        Anthony | Eterno Tech
                    """.trimIndent()
                }
                "Thank You" -> {
                    channel = "Email"
                    tone = "Warm & Professional"
                    subject = "Thank you for your time today, $recipientName"
                    body = """
                        Dear $recipientName,

                        Thank you for taking the time to speak with Eterno Tech today regarding $businessName.

                        It was great learning more about your strategic priorities in the $industry sector. As discussed, I have attached our preliminary solution summary for your review.

                        Please feel free to reach out directly if you have any questions before our next follow-up.

                        Best regards,
                        Anthony | Eterno Tech
                    """.trimIndent()
                }
                else -> { // Follow-up
                    channel = "WhatsApp"
                    tone = "Consultative"
                    subject = "Follow-up regarding $businessName"
                    body = """
                        Hi $recipientName, 
                        
                        Checking in regarding my previous message about $businessName's digital intake strategy. 
                        
                        We recently finalized an AI automation implementation for a client in $industry that increased qualified leads by 40%. I'd love to share the brief case study with you. 
                        
                        Do you have 5 minutes tomorrow?
                        
                        Best, Anthony | Eterno Tech
                    """.trimIndent()
                }
            }

            return CommunicationDraftEntity(
                placeId = business.placeId,
                businessName = businessName,
                draftType = draftType,
                recipientName = recipientName,
                subject = subject,
                body = body,
                tone = tone,
                channel = channel,
                status = "Draft"
            )
        }
    }

    // ==========================================
    // 2. CONVERSATION COACH AGENT
    // ==========================================
    object ConversationCoachAgent {
        fun generateCoachSession(
            business: DiscoveredBusinessEntity,
            intelligence: ProspectIntelligenceEntity?,
            websiteAnalysis: WebsiteAnalysisEntity?,
            oppIntel: OpportunityIntelligenceEntity?
        ): CoachSessionEntity {
            val businessName = business.name
            val industry = business.industry.ifBlank { "Target Business" }

            val execSummary = "Prospect $businessName operates in $industry with a rating of ${business.rating}. Primary opportunity centers around automated client intake and web application modernizing."
            val objective = "Establish trust, validate decision-maker needs, and secure agreement for a formal 20-minute solution demonstration."
            val opening = "Hi $businessName team, Anthony here from Eterno Tech. I noticed your recent activity in $industry and was impressed by your reviews. I wanted to share an observation about your online client intake."

            val discQuestions = listOf(
                "How are you currently handling inbound customer inquiries during off-peak hours?",
                "What percentage of your website visitors currently reach out through your digital contact channels?",
                "Are you experiencing any bottlenecks with manual appointment scheduling or client communication?"
            )

            val talkingPoints = listOf(
                "Eterno Tech specializes in bespoke software, AI chatbots, and cloud infrastructure.",
                "Automated intake reduces missed leads by up to 35% without adding staff overhead.",
                "Our solutions are fully managed with guaranteed SLAs and turnkey implementation."
            )

            val recServices = listOf(
                "Eterno AI Customer Concierge (SVC-002)",
                "High-Performance Web Portal Modernization (SVC-001)",
                "Managed Cloud & Security Infrastructure (SVC-005)"
            )

            val objections = listOf(
                ObjectionResponsePair(
                    objection = "We already have a website that works fine.",
                    suggestedResponse = "Understood! Our tools don't replace your website; they layer AI intake and instant 24/7 responses on top of your existing site to convert bounce traffic.",
                    proofPoint = "Added +40% lead capture for local hospitality business in 30 days."
                ),
                ObjectionResponsePair(
                    objection = "We don't have the budget for custom tech right now.",
                    suggestedResponse = "We offer flexible tiered packages and ROI-guaranteed phased milestones starting with a low-barrier initial pilot.",
                    proofPoint = "Flexible monthly payment plans available."
                )
            )

            val objectionsJson = JSONArray().apply {
                objections.forEach { pair ->
                    put(JSONObject().apply {
                        put("objection", pair.objection)
                        put("suggestedResponse", pair.suggestedResponse)
                        put("proofPoint", pair.proofPoint)
                    })
                }
            }.toString()

            val closing = "Shall we schedule a brief 15-minute screen share on Thursday at 10 AM to view the live prototype?"
            val followUpObj = "Send meeting confirmation calendar invite and brief 1-page solution summary via WhatsApp/Email."

            return CoachSessionEntity(
                placeId = business.placeId,
                businessName = businessName,
                executiveSummary = execSummary,
                conversationObjective = objective,
                suggestedOpening = opening,
                discoveryQuestionsJson = JSONArray(discQuestions).toString(),
                keyTalkingPointsJson = JSONArray(talkingPoints).toString(),
                recommendedServicesJson = JSONArray(recServices).toString(),
                likelyObjectionsJson = objectionsJson,
                closingSuggestions = closing,
                followUpObjective = followUpObj,
                confidenceScore = 92
            )
        }
    }

    // ==========================================
    // 3. SMART REPLY ASSISTANT
    // ==========================================
    object SmartReplyAssistant {
        fun generateSmartReply(
            placeId: String,
            businessName: String,
            receivedMessage: String,
            messageCategory: String = "Pricing"
        ): SmartReplyEntity {
            val primaryReply = "Thank you for asking about our pricing structure! Our solutions for $businessName are modular, starting from $3,500 for core AI chatbot integration up to comprehensive custom web applications. I can prepare a exact line-item quotation based on your priorities."
            
            val toneExplanation = "Consultative and value-focused. Acknowledges budget inquiry directly while re-framing toward ROI and customization."
            val reasoning = "Directly addresses pricing without locking into static rates before scope discovery, while demonstrating Eterno Tech's transparency."

            val friendly = "Thanks for reaching out! We'd love to help $businessName. Our packages are super flexible and start around $3,500. Let's do a quick 5-minute call so I can tailor the exact quote for you!"
            val professional = "Thank you for your inquiry regarding Eterno Tech's pricing model. Our customized digital packages range from $3,500 to $25,000 depending on scope, deliverables, and service levels. I would be pleased to provide a formal proposal following a brief requirements review."
            val consultative = "Great question! Investing in $businessName's digital automation yields an immediate return. Most clients start with our $4,500 AI Concierge module, which pays for itself within 60 days through automated lead intake. Would you like me to send over a sample ROI breakdown?"

            return SmartReplyEntity(
                placeId = placeId,
                businessName = businessName,
                receivedMessage = receivedMessage,
                messageCategory = messageCategory,
                primarySuggestedReply = primaryReply,
                toneExplanation = toneExplanation,
                reasoning = reasoning,
                friendlyReply = friendly,
                professionalReply = professional,
                consultativeReply = consultative
            )
        }
    }

    // ==========================================
    // 4. RELATIONSHIP MANAGER & HEALTH ENGINE
    // ==========================================
    object RelationshipManagerEngine {
        fun evaluateHealth(
            business: DiscoveredBusinessEntity,
            timelineRecords: List<RelationshipTimelineRecordEntity>
        ): RelationshipHealthRecordEntity {
            val interactionCount = timelineRecords.size
            val daysSinceLast = if (timelineRecords.isNotEmpty()) {
                val diffMs = System.currentTimeMillis() - timelineRecords.maxOf { it.timestamp }
                (diffMs / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
            } else 3

            val score = when {
                interactionCount >= 5 && daysSinceLast <= 2 -> 92
                interactionCount >= 3 && daysSinceLast <= 5 -> 80
                interactionCount >= 1 && daysSinceLast <= 10 -> 68
                else -> 50
            }

            val engagement = when {
                score >= 85 -> "VIP High Engagement"
                score >= 70 -> "Active Communication"
                score >= 55 -> "Moderate Lead"
                else -> "Needs Attention / Stale"
            }

            val evidence = listOf(
                "Logged $interactionCount total relationship activities in timeline.",
                "Last communication occurred $daysSinceLast days ago.",
                "Prospect responded to initial discovery inquiry."
            )

            val improvements = listOf(
                "Schedule a follow-up demo within 48 hours to maintain warm lead momentum.",
                "Share custom proposal document with decision maker.",
                "Inquire about specific Q3 digital budget allocation."
            )

            return RelationshipHealthRecordEntity(
                placeId = business.placeId,
                businessName = business.name,
                healthScore = score,
                communicationFrequency = if (interactionCount > 3) "Active (2+ times/week)" else "Intermittent",
                responseRatePercentage = if (score > 75) 88 else 60,
                engagementLevel = engagement,
                proposalProgress = "In Evaluation",
                meetingCount = timelineRecords.count { it.eventType == "Meeting" },
                timeSinceLastInteractionDays = daysSinceLast,
                followUpConsistencyScore = score - 5,
                confidenceScore = 90,
                evidenceJson = JSONArray(evidence).toString(),
                suggestedImprovementsJson = JSONArray(improvements).toString()
            )
        }
    }

    // ==========================================
    // 5. MEETING ASSISTANT
    // ==========================================
    object MeetingAssistantEngine {
        fun generateMeetingBrief(
            business: DiscoveredBusinessEntity,
            intelligence: ProspectIntelligenceEntity?,
            websiteAnalysis: WebsiteAnalysisEntity?
        ): MeetingBriefEntity {
            val businessName = business.name
            val industry = business.industry.ifBlank { "Commercial Industry" }

            val summary = "$businessName is a prominent $industry entity. Key objective for this meeting is showcasing Eterno Tech AI lead capture and web portal capabilities."
            val recentChanges = "Website inspection confirmed domain active with $120ms load latency and room for mobile UX optimization."
            val oppSummary = "High likelihood of converting to a $15,000+ custom software and AI concierge bundle."

            val agenda = listOf("Introduction & Eterno Tech Overview (5m)", "Review of $businessName Current Digital Audit (5m)", "Live Prototype & AI Chatbot Demo (10m)", "Pricing, Timeline & Q&A (10m)")
            val questions = listOf("What is your current monthly budget for software & digital marketing?", "Who else on your executive team will review the proposal?", "What is your target launch date for new digital systems?")
            val risks = listOf("Decision maker might request extended trial before commitment.", "Existing third-party website provider might resist migration.")
            val outcomes = listOf("Agreement on scope of work.", "Approval to issue formal $15,000 quotation.", "Scheduled follow-up decision call.")
            val checklist = listOf("Send calendar invite link.", "Attach 1-page PDF presentation.", "Prepare customized demo script with $businessName logo.")

            return MeetingBriefEntity(
                placeId = business.placeId,
                businessName = businessName,
                meetingTitle = "Strategic Digital Solution Demo — $businessName",
                businessSummary = summary,
                recentWebsiteChanges = recentChanges,
                opportunitySummary = oppSummary,
                recommendedAgendaJson = JSONArray(agenda).toString(),
                questionsToAskJson = JSONArray(questions).toString(),
                risksJson = JSONArray(risks).toString(),
                desiredOutcomesJson = JSONArray(outcomes).toString(),
                followUpChecklistJson = JSONArray(checklist).toString(),
                status = "Upcoming"
            )
        }
    }

    // ==========================================
    // 6. PROPOSAL INTELLIGENCE ENGINE
    // ==========================================
    object ProposalIntelligenceEngine {
        fun generateFullProposal(
            business: DiscoveredBusinessEntity,
            intelligence: ProspectIntelligenceEntity?,
            websiteAnalysis: WebsiteAnalysisEntity?
        ): FullProposalDocumentEntity {
            val businessName = business.name
            val execSummary = "Eterno Tech is pleased to submit this comprehensive Digital Transformation Proposal for $businessName. This proposal outlines a turnkey solution combining AI automation, web performance modernization, and enterprise cloud infrastructure."

            val challenges = listOf(
                "Manual client intake leading to delayed response times and lost lead opportunities.",
                "Non-optimized mobile website layout impacting search rankings and conversion.",
                "Lack of unified digital customer database for automated marketing follow-ups."
            )

            val solution = "Eterno Tech will deploy our proprietary Eterno AI Customer Concierge combined with a modern responsive Web Application Portal and managed cloud hosting."
            val scope = "Full design, build, AI model fine-tuning, database setup, WhatsApp API integration, staff onboarding, and 12-month DevSecOps support."

            val deliverables = listOf(
                "Custom Mobile-First Web Application with SSL security",
                "24/7 AI Lead Intake Chatbot & WhatsApp Connector",
                "Executive Management Dashboard & Client CRM",
                "12 Months Managed Cloud Hosting & Security Monitoring"
            )

            val items = listOf(
                ProposalPricingLineItem("High-Performance Web Portal", "Custom responsive web development", 12500.0),
                ProposalPricingLineItem("Eterno AI Customer Concierge", "WhatsApp & Web chatbot intake setup", 4500.0),
                ProposalPricingLineItem("Managed DevSecOps Retainer (1 Yr)", "Cloud hosting, SLA, security", 3000.0)
            )

            val pricingJson = JSONArray().apply {
                items.forEach { item ->
                    put(JSONObject().apply {
                        put("serviceName", item.serviceName)
                        put("description", item.description)
                        put("cost", item.cost)
                    })
                }
            }.toString()

            val benefits = listOf(
                "Up to +35% increase in qualified inbound client bookings.",
                "24/7 instant response guarantee for all customer inquiries.",
                "Complete ownership of custom codebase and client data."
            )

            val addons = listOf(
                "Custom Mobile App (iOS & Android) — Additional $8,500",
                "Multi-lingual Language Expansion — Additional $1,500"
            )

            val terms = "Standard Eterno Tech Terms: 50% milestone deposit upon signing, 25% upon prototype review, 25% upon final deployment. 30-day warranty and SLA included."

            return FullProposalDocumentEntity(
                placeId = business.placeId,
                businessName = businessName,
                proposalTitle = "$businessName Digital Modernization Proposal",
                executiveSummary = execSummary,
                businessChallengesJson = JSONArray(challenges).toString(),
                recommendedSolution = solution,
                scopeOfWork = scope,
                deliverablesJson = JSONArray(deliverables).toString(),
                projectTimeline = "4 to 6 Weeks",
                pricingBreakdownJson = pricingJson,
                totalInvestmentAmount = 20000.0,
                currency = "USD",
                benefitsJson = JSONArray(benefits).toString(),
                optionalAddonsJson = JSONArray(addons).toString(),
                callToAction = "To accept this proposal, please sign below or confirm via email.",
                termsAndConditions = terms,
                status = "Draft"
            )
        }
    }

    // ==========================================
    // 7. FOLLOW-UP INTELLIGENCE
    // ==========================================
    object FollowUpIntelligenceEngine {
        fun evaluateFollowUp(
            business: DiscoveredBusinessEntity,
            lastInteraction: RelationshipTimelineRecordEntity?
        ): FollowUpIntelligenceEntity {
            val msg = "Hi ${business.name} management! Anthony here. Just checking if you had a chance to review the solution proposal we sent over earlier this week?"
            val goal = "Re-engage decision maker and obtain approval for a 15-minute demo."
            val reason = "Prospect showed high initial interest and follow-up on Tuesday mornings yields an 80% higher open rate in this industry."

            return FollowUpIntelligenceEntity(
                placeId = business.placeId,
                businessName = business.name,
                bestDay = "Tuesday",
                bestTime = "10:00 AM",
                bestChannel = "WhatsApp",
                suggestedMessage = msg,
                followUpGoal = goal,
                priority = "High",
                reasoningWhy = reason
            )
        }
    }

    // ==========================================
    // 8. SALES PLAYBOOK ENGINE
    // ==========================================
    object SalesPlaybookEngine {
        fun getDefaultPlaybooks(): List<IndustryPlaybookConfigEntity> {
            return listOf(
                createPlaybook("Hotels", "Hotels & Hospitality", "Playbook for hotels, resorts, and lodges focusing on automated guest booking, AI Concierge, and direct booking engines."),
                createPlaybook("Schools", "Educational Institutions", "Playbook for schools and universities focusing on student admission portals, tuition payment intake, and parent communication bots."),
                createPlaybook("Churches", "Churches & Religious Centers", "Playbook for religious centers focusing on member portal app, live streaming integration, and donation automation."),
                createPlaybook("Hospitals", "Hospitals & Healthcare Clinics", "Playbook for clinics and medical centers focusing on patient appointment booking, telemedicine intake, and privacy-compliant records."),
                createPlaybook("Manufacturers", "Manufacturing & Supply Chain", "Playbook for factory and logistics firms focusing on B2B inventory portals, quote automation, and vendor portals."),
                createPlaybook("NGOs", "NGOs & Non-Profits", "Playbook for non-profit organizations focusing on donor management, campaign analytics, and international grant portals."),
                createPlaybook("Real Estate", "Real Estate & Property Management", "Playbook for agencies focusing on property virtual tours, WhatsApp inquiry bots, and lead qualification."),
                createPlaybook("Restaurants", "Restaurants & Food Services", "Playbook for dining establishments focusing on digital QR menus, online food ordering, and loyalty rewards."),
                createPlaybook("Law Firms", "Legal & Consulting Services", "Playbook for law offices focusing on confidential client intake, consultation booking, and retainer management.")
            )
        }

        private fun createPlaybook(key: String, name: String, desc: String): IndustryPlaybookConfigEntity {
            val research = listOf("Verify website mobile responsiveness", "Check online booking functionality", "Inspect Google Maps reviews and response frequency")
            val questions = listOf("What is your current monthly direct booking rate?", "How do you handle off-hours inquiries?", "What software manages your customer database?")
            val services = listOf("Eterno AI Customer Concierge", "Custom Mobile & Web Portal", "Cloud Hosting & SLA")

            val objections = listOf(
                ObjectionResponsePair("Our current software is fine.", "We build complementary layers that connect seamlessly with your existing tools.", "Zero downtime integration guaranteed."),
                ObjectionResponsePair("Too expensive.", "Our flexible monthly plans ensure rapid ROI.", "Clients recover investment in <60 days.")
            )

            val objJson = JSONArray().apply {
                objections.forEach { pair ->
                    put(JSONObject().apply {
                        put("objection", pair.objection)
                        put("suggestedResponse", pair.suggestedResponse)
                        put("proofPoint", pair.proofPoint)
                    })
                }
            }.toString()

            val commSeq = listOf("Day 1: WhatsApp Intro & Audit", "Day 3: Value Case Study Email", "Day 5: 15-Minute Demo Call Invitation")
            val schedule = listOf("Follow up every 3 business days", "Send reminder 2 hours before scheduled meetings")
            val closing = listOf("Confirm decision maker approval", "Issue formal proposal", "Secure initial 50% deposit")

            return IndustryPlaybookConfigEntity(
                industryKey = key,
                industryName = name,
                description = desc,
                researchSequenceJson = JSONArray(research).toString(),
                discoveryQuestionsJson = JSONArray(questions).toString(),
                recommendedServicesJson = JSONArray(services).toString(),
                objectionHandlingJson = objJson,
                communicationSequenceJson = JSONArray(commSeq).toString(),
                followUpScheduleJson = JSONArray(schedule).toString(),
                closingChecklistJson = JSONArray(closing).toString(),
                isDefault = true
            )
        }
    }

    // ==========================================
    // 9. KNOWLEDGE GAP DETECTOR
    // ==========================================
    object KnowledgeGapDetector {
        fun detectGaps(
            business: DiscoveredBusinessEntity,
            intelligence: ProspectIntelligenceEntity?,
            websiteAnalysis: WebsiteAnalysisEntity?
        ): List<KnowledgeGapRecordEntity> {
            val gaps = mutableListOf<KnowledgeGapRecordEntity>()

            if (business.phone.isBlank()) {
                gaps.add(
                    KnowledgeGapRecordEntity(
                        placeId = business.placeId,
                        businessName = business.name,
                        gapCategory = "Decision Maker Contact Unknown",
                        gapDescription = "Direct phone number or decision maker email is missing from current profile.",
                        impactScore = 85,
                        suggestedQuestionsJson = JSONArray(listOf("May I have the direct email for your IT or Digital Operations director?", "Who oversees new software acquisitions at ${business.name}?")).toString()
                    )
                )
            }

            if (websiteAnalysis?.hasContactForms == false) {
                gaps.add(
                    KnowledgeGapRecordEntity(
                        placeId = business.placeId,
                        businessName = business.name,
                        gapCategory = "Existing Software Unknown",
                        gapDescription = "Unclear what CRM or appointment software is currently used internally.",
                        impactScore = 75,
                        suggestedQuestionsJson = JSONArray(listOf("What software system currently manages your customer bookings?", "Do you use a CRM like HubSpot or Salesforce?")).toString()
                    )
                )
            }

            gaps.add(
                KnowledgeGapRecordEntity(
                    placeId = business.placeId,
                    businessName = business.name,
                    gapCategory = "Budget Allocation Unknown",
                    gapDescription = "Annual budget for digital transformation and AI automation has not been confirmed.",
                    impactScore = 90,
                    suggestedQuestionsJson = JSONArray(listOf("What range of budget has been allocated for Q3 digital upgrades?", "Is this project funded from OPEX or CAPEX budgets?")).toString()
                )
            )

            return gaps
        }
    }

    // ==========================================
    // 10. WORKFLOW ENGINE
    // ==========================================
    object WorkflowEngine {
        val STAGES = listOf(
            "Discover Prospect",
            "Research",
            "Website Analysis",
            "Business Intelligence",
            "Opportunity Analysis",
            "Proposal",
            "First Contact",
            "Follow-up",
            "Meeting",
            "Negotiation",
            "Won",
            "Lost"
        )

        fun createTransition(
            placeId: String,
            businessName: String,
            fromStage: String,
            toStage: String,
            reason: String
        ): WorkflowStageRecordEntity {
            return WorkflowStageRecordEntity(
                placeId = placeId,
                businessName = businessName,
                currentStage = toStage,
                previousStage = fromStage,
                changedBy = "Anthony (via Nova)",
                changeReason = reason
            )
        }
    }

    // ==========================================
    // 11. EXPLAINABILITY ENGINE
    // ==========================================
    object ExplainabilityEngine {
        fun <T> wrap(
            data: T,
            why: String,
            evidence: List<String>,
            confidence: Int = 92,
            missingInfo: List<String> = emptyList(),
            suggestedVerification: String = "Verify with decision maker during initial discovery call."
        ): ExplainabilityResult<T> {
            return ExplainabilityResult(
                data = data,
                why = why,
                evidence = evidence,
                confidencePercentage = confidence,
                missingInformation = missingInfo,
                suggestedVerification = suggestedVerification
            )
        }
    }
}
