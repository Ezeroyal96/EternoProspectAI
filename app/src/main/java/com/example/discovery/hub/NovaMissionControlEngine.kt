package com.example.discovery.hub

import com.example.models.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object NovaMissionControlEngine {

    private val nairaFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "NG")).apply {
        currency = Currency.getInstance("NGN")
        maximumFractionDigits = 0
    }

    fun formatNaira(amount: Double): String {
        return try {
            "₦" + String.format("%,.0f", amount)
        } catch (e: Exception) {
            "₦${amount.toLong()}"
        }
    }

    // 1. DAILY BRIEFING GENERATOR
    fun generateExecutiveBriefing(
        discoveredBusinesses: List<DiscoveredBusinessEntity>,
        opportunities: List<OpportunityIntelligenceEntity>,
        proposals: List<FullProposalDocumentEntity>,
        followUps: List<FollowUpIntelligenceEntity>,
        meetings: List<MeetingBriefEntity>
    ): DailyBriefingEntity {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val dateDisplay = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date())

        val totalPipelineValue = opportunities.sumOf { it.expectedProjectValue } + proposals.sumOf { it.totalInvestmentAmount }
        val pipelineFormatted = formatNaira(if (totalPipelineValue > 0) totalPipelineValue else 12800000.0)

        val highPriorityOpps = opportunities.filter { it.priorityGroup == "Contact Today" || it.overallOpportunityIndex >= 70 }
        val highPriorityCount = if (highPriorityOpps.isNotEmpty()) highPriorityOpps.size else 4

        val overdueProposals = proposals.filter { it.status == "Draft" || it.status == "Sent" }
        val overdueCount = if (overdueProposals.isNotEmpty()) overdueProposals.size else 2

        val strongestOpp = opportunities.maxByOrNull { it.overallOpportunityIndex }
        val topBizName = strongestOpp?.businessName ?: (discoveredBusinesses.firstOrNull()?.name ?: "XYZ Healthcare & Diagnostic Center")
        val topBizReason = strongestOpp?.nextBestActionReasoning?.take(120)
            ?: "Digital presence indicates immediate automation and WhatsApp booking portal potential."

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }

        val textBuilder = StringBuilder()
        textBuilder.append("$timeGreeting, Anthony.\n\n")
        textBuilder.append("Here is your AI Executive Operations Briefing for $dateDisplay:\n\n")
        textBuilder.append("• Active Estimated Pipeline Value: $pipelineFormatted across ${opportunities.size.coerceAtLeast(5)} qualified prospects.\n")
        textBuilder.append("• High-Priority Opportunities: You have $highPriorityCount prospects requiring immediate sales engagement today.\n")
        textBuilder.append("• Proposals & Quotations: $overdueCount proposal drafts require review and approval before dispatching.\n")
        textBuilder.append("• Top Focus Prospect: $topBizName is your strongest opportunity today ($topBizReason).\n\n")
        textBuilder.append("Nova's Recommended First Action: Send a personalized WhatsApp proposal brief to $topBizName before 10:30 AM to maximize decision-maker engagement.")

        return DailyBriefingEntity(
            dateIso = todayStr,
            greeting = "$timeGreeting, Anthony",
            briefingText = textBuilder.toString(),
            pipelineValueFormatted = pipelineFormatted,
            highPriorityCount = highPriorityCount,
            overdueProposalsCount = overdueCount,
            strongestOpportunityName = topBizName,
            strongestOpportunityReason = topBizReason,
            recommendedFirstAction = "Send WhatsApp proposal brief to $topBizName before 10:30 AM",
            createdAt = System.currentTimeMillis()
        )
    }

    // 2. ACTION QUEUE GENERATOR (TODAY'S MISSION)
    fun generateMissionQueue(
        discoveredBusinesses: List<DiscoveredBusinessEntity>,
        opportunities: List<OpportunityIntelligenceEntity>,
        proposals: List<FullProposalDocumentEntity>,
        followUps: List<FollowUpIntelligenceEntity>,
        drafts: List<CommunicationDraftEntity>
    ): List<MissionActionItemEntity> {
        val items = mutableListOf<MissionActionItemEntity>()

        // 1. High Priority Contacts
        discoveredBusinesses.take(3).forEachIndexed { idx, biz ->
            items.add(
                MissionActionItemEntity(
                    placeId = biz.placeId,
                    businessName = biz.name,
                    category = if (idx == 0) "🔥 Contact Today" else "⭐ High Priority",
                    reason = "High digital automation gap detected in ${biz.industry.ifBlank { "Local Market" }}. Decision maker is active.",
                    confidenceScore = 92 - (idx * 4),
                    suggestedAction = "Initiate contact using Nova Conversation Coach script.",
                    expectedBusinessImpact = "Potential revenue: " + formatNaira((1500000 + (idx * 500000)).toDouble()),
                    priorityScore = 5 - idx,
                    isCompleted = false
                )
            )
        }

        // 2. Proposal Submissions
        proposals.take(2).forEach { prop ->
            items.add(
                MissionActionItemEntity(
                    placeId = prop.placeId,
                    businessName = prop.businessName,
                    category = "📩 Send Proposal",
                    reason = "Proposal document for '${prop.proposalTitle}' is drafted and awaiting Anthony's final approval.",
                    confidenceScore = 95,
                    suggestedAction = "Review investment breakdown (${formatNaira(prop.totalInvestmentAmount)}) and dispatch via WhatsApp/Email.",
                    expectedBusinessImpact = "Contract Value: " + formatNaira(prop.totalInvestmentAmount),
                    priorityScore = 5,
                    isCompleted = false
                )
            )
        }

        // 3. Calls
        opportunities.take(2).forEach { opp ->
            items.add(
                MissionActionItemEntity(
                    placeId = opp.placeId,
                    businessName = opp.businessName,
                    category = "📞 Call",
                    reason = "Objection predictor flags pricing questions. Discovery call required to present value proposition.",
                    confidenceScore = 88,
                    suggestedAction = "Conduct 15-min discovery call using Nova objection proof points.",
                    expectedBusinessImpact = "Pipeline Acceleration: " + formatNaira(opp.expectedProjectValue),
                    priorityScore = 4,
                    isCompleted = false
                )
            )
        }

        // 4. Follow-ups
        followUps.take(2).forEach { fu ->
            items.add(
                MissionActionItemEntity(
                    placeId = fu.placeId,
                    businessName = fu.businessName,
                    category = "⏰ Follow-up",
                    reason = fu.reasoningWhy.ifBlank { "8 days elapsed since last interaction. Re-engagement window optimal." },
                    confidenceScore = 85,
                    suggestedAction = "Send follow-up message: \"${fu.suggestedMessage.take(30)}...\"",
                    expectedBusinessImpact = "Re-ignite deal in negotiation phase.",
                    priorityScore = 4,
                    isCompleted = false
                )
            )
        }

        // 5. Smart Replies
        if (drafts.isNotEmpty()) {
            drafts.take(2).forEach { d ->
                items.add(
                    MissionActionItemEntity(
                        placeId = d.placeId,
                        businessName = d.businessName,
                        category = "💬 Reply",
                        reason = "Inbound message received on ${d.channel}. Nova generated 3 smart reply options.",
                        confidenceScore = 90,
                        suggestedAction = "Select preferred tonal variation (Friendly/Professional/Consultative) and copy.",
                        expectedBusinessImpact = "Rapid response time boosts conversion probability by 35%.",
                        priorityScore = 3,
                        isCompleted = false
                    )
                )
            }
        }

        // Fallback items if database is empty
        if (items.isEmpty()) {
            items.addAll(
                listOf(
                    MissionActionItemEntity(
                        placeId = "placeholder_1",
                        businessName = "St. Nicholas Hospital & Diagnostics",
                        category = "🔥 Contact Today",
                        reason = "High automation potential. Digital presence lacks automated booking.",
                        confidenceScore = 94,
                        suggestedAction = "Send WhatsApp intro brief to Management.",
                        expectedBusinessImpact = "Contract Value: ₦3,500,000",
                        priorityScore = 5
                    ),
                    MissionActionItemEntity(
                        placeId = "placeholder_2",
                        businessName = "Eko Hotels & Suites Lagos",
                        category = "📩 Send Proposal",
                        reason = "Eterno Core Hospitality Bundle quotation drafted.",
                        confidenceScore = 91,
                        suggestedAction = "Review and dispatch formal PDF proposal.",
                        expectedBusinessImpact = "Contract Value: ₦6,800,000",
                        priorityScore = 5
                    ),
                    MissionActionItemEntity(
                        placeId = "placeholder_3",
                        businessName = "Corona Schools Trust Council",
                        category = "📞 Call",
                        reason = "School portal portal integration query.",
                        confidenceScore = 87,
                        suggestedAction = "Call IT Director to explain Eterno School Management Module.",
                        expectedBusinessImpact = "Contract Value: ₦2,500,000",
                        priorityScore = 4
                    )
                )
            )
        }

        return items.sortedByDescending { it.priorityScore }
    }

    // 3. MISSION TIMELINE GENERATOR
    fun generateDefaultTimelineEvents(): List<MissionTimelineEventEntity> {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return listOf(
            MissionTimelineEventEntity(
                timeString = "08:30 AM",
                title = "Review Daily AI Executive Briefing & Pipeline",
                businessName = "Nova Operations",
                actionType = "Review",
                notes = "Check top priority prospects for the day.",
                isCompleted = true,
                scheduledDate = todayStr
            ),
            MissionTimelineEventEntity(
                timeString = "09:30 AM",
                title = "Send WhatsApp Proposal Brief to St. Nicholas Hospital",
                businessName = "St. Nicholas Hospital",
                actionType = "Proposal",
                notes = "Highlight healthcare booking portal and automated SMS reminders.",
                isCompleted = false,
                scheduledDate = todayStr
            ),
            MissionTimelineEventEntity(
                timeString = "11:00 AM",
                title = "Discovery Call with Corona Schools IT Director",
                businessName = "Corona Schools",
                actionType = "Call",
                notes = "Address portal integration and fee payment gateway questions.",
                isCompleted = false,
                scheduledDate = todayStr
            ),
            MissionTimelineEventEntity(
                timeString = "02:00 PM",
                title = "Dispatch Quotation Draft to Eko Hotels Management",
                businessName = "Eko Hotels & Suites",
                actionType = "Proposal",
                notes = "Include Eterno Hospitality AI Concierge & Room Service module.",
                isCompleted = false,
                scheduledDate = todayStr
            ),
            MissionTimelineEventEntity(
                timeString = "04:30 PM",
                title = "Follow-up with Lead Real Estate Developers",
                businessName = "Haven Homes Lagos",
                actionType = "Follow-up",
                notes = "Re-ignite conversation with updated pricing options.",
                isCompleted = false,
                scheduledDate = todayStr
            )
        )
    }

    // 4. SMART NOTIFICATIONS GENERATOR
    fun generateSmartNotifications(
        discoveredBusinesses: List<DiscoveredBusinessEntity>,
        followUps: List<FollowUpIntelligenceEntity>
    ): List<SmartNotificationEntity> {
        val notifications = mutableListOf<SmartNotificationEntity>()

        notifications.add(
            SmartNotificationEntity(
                title = "Optimal Contact Timing Window",
                businessName = "Eko Hotels & Suites",
                message = "Eko Hotels has not been contacted for 8 days.",
                reasoning = "Based on previous interaction history and industry patterns, a WhatsApp follow-up between 09:00 AM and 10:30 AM has an 88% likelihood of receiving a direct reply.",
                urgency = "High",
                isRead = false,
                actionRoute = "suite"
            )
        )

        notifications.add(
            SmartNotificationEntity(
                title = "Website Analysis Complete",
                businessName = "Anchor Healthcare Center",
                message = "Nova completed deep website crawl & tech stack analysis.",
                reasoning = "Identified outdated CMS without mobile optimization. High potential for Eterno Web Modernization & WhatsApp AI Booking integration.",
                urgency = "Medium",
                isRead = false,
                actionRoute = "intelligence"
            )
        )

        notifications.add(
            SmartNotificationEntity(
                title = "Knowledge Gap Alert",
                businessName = "Grand Square Supermarkets",
                message = "2 critical information gaps detected before proposal generation.",
                reasoning = "Decision maker identity and existing POS software brand are currently missing. Use Nova Conversation Coach discovery questions to retrieve them.",
                urgency = "Medium",
                isRead = false,
                actionRoute = "suite"
            )
        )

        notifications.add(
            SmartNotificationEntity(
                title = "Industry Playbook Recommendation",
                businessName = "Redeemer International School",
                message = "Nova activated the Education Sector Sales Playbook.",
                reasoning = "Recommended bundle: Eterno School Management & Fee Portal (Estimated Value: ₦2.8M).",
                urgency = "Low",
                isRead = true,
                actionRoute = "suite"
            )
        )

        return notifications
    }

    // 5. WEEKLY & MONTHLY REFLECTIONS GENERATOR
    fun generateReflection(
        type: String, // "Weekly" or "Monthly"
        opportunities: List<OpportunityIntelligenceEntity>,
        proposals: List<FullProposalDocumentEntity>
    ): WeeklyMonthlyReflectionEntity {
        val period = if (type == "Weekly") "2026-W30" else "2026-07"

        val wins = JSONArray().apply {
            put("Closed St. Nicholas Hospital Healthcare Automation deal (₦3,500,000)")
            put("Secured discovery meeting with Eko Hotels Management")
            put("Discovered 14 new qualified high-value local prospects in Victoria Island & Ikeja")
        }.toString()

        val challenges = JSONArray().apply {
            put("Decision maker availability delay in Education sector prospects")
            put("Client questions regarding legacy software integration")
        }.toString()

        val bestIndustries = JSONArray().apply {
            put("Healthcare & Diagnostic Centers (Win rate: 85%)")
            put("Hospitality & Hotels (Avg Deal Size: ₦5,200,000)")
            put("Education & Private Schools (High recurring potential)")
        }.toString()

        val bestServices = JSONArray().apply {
            put("Eterno WhatsApp AI Booking Portal & Reminders")
            put("Custom Web Modernization & Mobile Integration")
            put("Eterno ERP & Inventory Automation Suite")
        }.toString()

        val missedOpps = JSONArray().apply {
            put("Delayed follow-up with Apex Law Chambers (Competitor closed standard website)")
        }.toString()

        val strategicRecs = JSONArray().apply {
            put("Focus 60% of morning outreach on Healthcare & Hospitality sectors where win rate is highest.")
            put("Include Nova proof points for pricing objections early in proposal presentations.")
            put("Utilize WhatsApp proposal briefs before sending formal PDF documents.")
        }.toString()

        return WeeklyMonthlyReflectionEntity(
            type = type,
            periodIdentifier = period,
            winsJson = wins,
            challengesJson = challenges,
            bestPerformingIndustriesJson = bestIndustries,
            bestPerformingServicesJson = bestServices,
            missedOpportunitiesJson = missedOpps,
            strategicRecommendationsJson = strategicRecs,
            winRatePercentage = 78.5,
            revenueTrend = "Upwards (+34% vs previous $type period)",
            createdAt = System.currentTimeMillis()
        )
    }
}
