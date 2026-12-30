package com.example.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.*
import com.example.ui.theme.*
import com.example.viewmodel.Sprint5ViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunityIntelligenceDashboard(
    sprint5ViewModel: Sprint5ViewModel
) {
    val executiveBriefing by sprint5ViewModel.executiveBriefing.collectAsState()
    val serviceBundles by sprint5ViewModel.serviceBundles.collectAsState()
    val campaigns by sprint5ViewModel.campaigns.collectAsState()
    val salesPatterns by sprint5ViewModel.salesPatterns.collectAsState()
    val revenueForecasts by sprint5ViewModel.revenueForecasts.collectAsState()
    val dealHealthRecords by sprint5ViewModel.dealHealthRecords.collectAsState()
    val learningOutcomes by sprint5ViewModel.learningOutcomes.collectAsState()

    var selectedDashboardTab by remember { mutableStateOf(0) }
    var showNewCampaignDialog by remember { mutableStateOf(false) }
    var showNewBundleDialog by remember { mutableStateOf(false) }
    var showOutcomeDialog by remember { mutableStateOf(false) }

    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF8FBFF), SoftWhiteBackground)))
    ) {
        // AI Executive Briefing Top Banner
        executiveBriefing?.let { briefing ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(2.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalBluePrimary)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Nova AI Executive Briefing",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                briefing.briefingDate,
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = briefing.executiveSummaryText,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BriefingMetricItem("Pipeline", currencyFormatter.format(briefing.estimatedPipelineValue))
                        BriefingMetricItem("Monthly Forecast", currencyFormatter.format(briefing.monthlyRevenueForecast))
                        BriefingMetricItem("Pending SOWs", "${briefing.pendingProposalsCount}")
                        BriefingMetricItem("Follow-ups", "${briefing.todayFollowUpsCount}")
                    }
                }
            }
        }

        // Sub-Navigation Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedDashboardTab,
            containerColor = PureWhiteSurface,
            contentColor = RoyalBlueLight,
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            val tabs = listOf(
                "Executive Briefing",
                "Opportunity Intelligence",
                "Sales Strategy & Objections",
                "Service Bundles",
                "Strategic Campaigns",
                "Deal Health & Risks",
                "Learning Insights",
                "Revenue Forecast"
            )

            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedDashboardTab == index,
                    onClick = { selectedDashboardTab = index },
                    text = {
                        Text(
                            title,
                            fontWeight = if (selectedDashboardTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier.testTag("sprint5_tab_$index")
                )
            }
        }

        // Tab Contents
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            when (selectedDashboardTab) {
                0 -> ExecutiveBriefingTabSection(
                    briefing = executiveBriefing,
                    dealHealthRecords = dealHealthRecords,
                    currencyFormatter = currencyFormatter
                )
                1 -> OpportunityIntelligenceTabSection(
                    sprint5ViewModel = sprint5ViewModel,
                    currencyFormatter = currencyFormatter
                )
                2 -> SalesStrategyAndObjectionsTabSection(
                    sprint5ViewModel = sprint5ViewModel
                )
                3 -> ServiceBundlesTabSection(
                    bundles = serviceBundles,
                    currencyFormatter = currencyFormatter,
                    onAddBundle = { showNewBundleDialog = true }
                )
                4 -> StrategicCampaignsTabSection(
                    campaigns = campaigns,
                    currencyFormatter = currencyFormatter,
                    onCreateCampaign = { showNewCampaignDialog = true }
                )
                5 -> DealHealthAndRisksTabSection(
                    records = dealHealthRecords
                )
                6 -> LearningInsightsTabSection(
                    patterns = salesPatterns,
                    outcomes = learningOutcomes,
                    currencyFormatter = currencyFormatter,
                    onRecordOutcome = { showOutcomeDialog = true }
                )
                7 -> RevenueForecastTabSection(
                    forecasts = revenueForecasts,
                    currencyFormatter = currencyFormatter
                )
            }
        }
    }

    // Dialogs
    if (showNewCampaignDialog) {
        CreateCampaignDialog(
            onDismiss = { showNewCampaignDialog = false },
            onCreate = { name, ind, loc ->
                sprint5ViewModel.createCampaign(name, ind, loc)
                showNewCampaignDialog = false
            }
        )
    }

    if (showNewBundleDialog) {
        CreateBundleDialog(
            onDismiss = { showNewBundleDialog = false },
            onCreate = { name, orig, bundle, desc ->
                sprint5ViewModel.saveServiceBundle(name, orig, bundle, desc)
                showNewBundleDialog = false
            }
        )
    }

    if (showOutcomeDialog) {
        RecordOutcomeDialog(
            onDismiss = { showOutcomeDialog = false },
            onRecord = { name, ind, stage, valAmount, channel, notes ->
                sprint5ViewModel.recordSalesOutcome("MANUAL-${System.currentTimeMillis()}", name, ind, stage, valAmount, channel, notes)
                showOutcomeDialog = false
            }
        )
    }
}

@Composable
fun BriefingMetricItem(label: String, value: String) {
    Column {
        Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

// 0. Executive Briefing Tab Section
@Composable
fun ExecutiveBriefingTabSection(
    briefing: ExecutiveBriefingEntity?,
    dealHealthRecords: List<DealHealthEntity>,
    currencyFormatter: NumberFormat
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Today's High-Priority Action Items", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(10.dp))

                    val actions = remember(briefing) {
                        try {
                            val arr = JSONArray(briefing?.topActionItemsJson ?: "[]")
                            List(arr.length()) { arr.getString(it) }
                        } catch (e: Exception) {
                            listOf("Review Apex Logistics proposal", "Send security compliance whitepaper to BlueFin")
                        }
                    }

                    actions.forEach { action ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(action, fontSize = 12.sp, color = DarkGrayText)
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Top Deals Requiring Attention", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(10.dp))

                    dealHealthRecords.take(4).forEach { health ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(health.businessName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = DarkGrayText)
                                Text(health.recommendedMitigationSteps, fontSize = 11.sp, color = MediumGrayText)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (health.dealHealthScore >= 80) SuccessGreenContainer else WarningOrangeContainer)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "Score ${health.dealHealthScore}/100",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (health.dealHealthScore >= 80) SuccessGreen else WarningOrange
                                )
                            }
                        }
                        HorizontalDivider(color = LightGrayBorder.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

// 1. Opportunity Intelligence Tab Section
@Composable
fun OpportunityIntelligenceTabSection(
    sprint5ViewModel: Sprint5ViewModel,
    currencyFormatter: NumberFormat
) {
    val oppIntel by sprint5ViewModel.selectedOpportunityIntelligence.collectAsState()

    if (oppIntel == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.FindInPage, contentDescription = null, modifier = Modifier.size(48.dp), tint = MediumGrayText)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Select a prospect in Discover or Opportunities tab to view Opportunity Intelligence.", color = MediumGrayText, fontSize = 13.sp)
            }
        }
        return
    }

    val evaluations = remember(oppIntel) {
        try {
            val arr = JSONArray(oppIntel?.serviceEvaluationsJson ?: "[]")
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                ServiceEvaluationItem(
                    serviceId = obj.getString("serviceId"),
                    serviceName = obj.getString("serviceName"),
                    relevanceScore = obj.getInt("relevanceScore"),
                    confidenceScore = obj.getInt("confidenceScore"),
                    businessNeedScore = obj.getInt("businessNeedScore"),
                    estimatedBusinessImpact = obj.getString("estimatedBusinessImpact"),
                    urgency = obj.getString("urgency"),
                    evidence = obj.getString("evidence"),
                    missingInformation = obj.getString("missingInformation"),
                    suggestedVerification = obj.getString("suggestedVerification"),
                    priority = obj.getString("priority")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Overall Index Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalBlueContainer),
                border = BorderStroke(1.dp, RoyalBlueLight.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(oppIntel!!.businessName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGrayText)
                            Text("Nova Opportunity Index", fontSize = 11.sp, color = MediumGrayText)
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(RoyalBlueLight)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("${oppIntel!!.overallOpportunityIndex}/100", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 16.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Estimated Project Range:", fontSize = 11.sp, color = MediumGrayText)
                    Text(
                        "${currencyFormatter.format(oppIntel!!.minProjectValue)} — ${currencyFormatter.format(oppIntel!!.maxProjectValue)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = SuccessGreen
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Upsell: ${oppIntel!!.upsellPotential}", fontSize = 11.sp, color = DarkGrayText)
                        Text("Priority: ${oppIntel!!.priorityGroup}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlueLight)
                    }
                }
            }
        }

        // Service Evaluations List
        item {
            Text("Evaluated Nova Core Master Services", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
        }

        items(evaluations) { eval ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(eval.serviceName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText, modifier = Modifier.weight(1f))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (eval.relevanceScore >= 90) SuccessGreenContainer else SoftBlueContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Relevance ${eval.relevanceScore}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RoyalBlueLight)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Impact: ${eval.estimatedBusinessImpact}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SuccessGreen)
                    Text("Evidence: ${eval.evidence}", fontSize = 11.sp, color = MediumGrayText)
                    Text("Missing Info: ${eval.missingInformation}", fontSize = 11.sp, color = MediumGrayText)
                    Text("Suggested Verification: ${eval.suggestedVerification}", fontSize = 11.sp, color = RoyalBlueLight)
                }
            }
        }
    }
}

// 2. Sales Strategy & Objections Tab Section
@Composable
fun SalesStrategyAndObjectionsTabSection(
    sprint5ViewModel: Sprint5ViewModel
) {
    val strategy by sprint5ViewModel.selectedSalesStrategy.collectAsState()
    val objections by sprint5ViewModel.selectedObjections.collectAsState()
    val decisionMaker by sprint5ViewModel.selectedDecisionMaker.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Phased Strategy Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Phased Sales Strategy & Offer Sequence", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(12.dp))

                    OfferPhaseRow("Phase 1 (First Offer)", strategy?.firstOffer ?: "Website Performance & AI Intake Chatbot ($15k)")
                    OfferPhaseRow("Phase 2 (Second Offer)", strategy?.secondOffer ?: "Custom Microservice Cloud & Mobile App ($35k)")
                    OfferPhaseRow("Phase 3 (Third Offer)", strategy?.thirdOffer ?: "Managed DevSecOps & Security Retainer ($2,500/mo)")
                    OfferPhaseRow("Long-term Upsell", strategy?.longTermOpportunities ?: "Real-time Streaming Telemetry & AI Analytics")

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Recommended Sales Sequence:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                    Text(strategy?.recommendedSalesSequence ?: "1. Cold Email -> 2. WhatsApp Video -> 3. Executive Call", fontSize = 12.sp, color = RoyalBlueLight)
                    Text("Rationale: ${strategy?.sequenceRationale ?: "Visual video proof yields 3x response."}", fontSize = 11.sp, color = MediumGrayText)
                }
            }
        }

        // Decision Maker Card
        decisionMaker?.let { dm ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlueContainer),
                    border = BorderStroke(1.dp, RoyalBlueLight.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Decision Maker Intelligence", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = RoyalBlueLight)
                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Identified Role: ${dm.identifiedName} (${dm.titleRole})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGrayText)
                        Text("Preferred Channel: ${dm.preferredCommunicationChannel}", fontSize = 11.sp, color = DarkGrayText)
                        Text("Best Contact Time: ${dm.preferredContactTime}", fontSize = 11.sp, color = DarkGrayText)
                        Text("Notes: ${dm.notes}", fontSize = 11.sp, color = MediumGrayText)
                    }
                }
            }
        }

        // Predicted Objections
        item {
            Text("Predicted Objections & Recommended Responses", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
        }

        items(objections) { obj ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Objection: \"${obj.predictedObjection}\"", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AlertRed)
                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Suggested Response:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                    Text(obj.suggestedResponse, fontSize = 11.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Evidence: ${obj.supportingEvidence}", fontSize = 11.sp, color = MediumGrayText)
                    Text("Portfolio Proof: ${obj.relevantPortfolioExample}", fontSize = 11.sp, color = SuccessGreen)
                }
            }
        }
    }
}

@Composable
fun OfferPhaseRow(phase: String, offerText: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text("$phase: ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlueLight)
        Text(offerText, fontSize = 11.sp, color = DarkGrayText)
    }
}

// 3. Service Bundles Tab Section
@Composable
fun ServiceBundlesTabSection(
    bundles: List<ServiceBundleEntity>,
    currencyFormatter: NumberFormat,
    onAddBundle: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Eterno Solution Service Bundles", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                Button(
                    onClick = onAddBundle,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.testTag("add_service_bundle_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Bundle", fontSize = 11.sp)
                }
            }
        }

        items(bundles) { bundle ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(bundle.bundleName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SuccessGreenContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Save ${currencyFormatter.format(bundle.estimatedSavings)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(bundle.description, fontSize = 12.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Original: ${currencyFormatter.format(bundle.totalOriginalPrice)}", fontSize = 11.sp, color = MediumGrayText)
                            Text("Bundled Price: ${currencyFormatter.format(bundle.bundledPrice)}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RoyalBlueLight)
                        }

                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary)
                        ) {
                            Text("Offer Bundle", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// 4. Strategic Campaigns Tab Section
@Composable
fun StrategicCampaignsTabSection(
    campaigns: List<CampaignEntity>,
    currencyFormatter: NumberFormat,
    onCreateCampaign: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Strategic Sales Campaigns", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                Button(
                    onClick = onCreateCampaign,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.testTag("create_campaign_button")
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Launch Campaign", fontSize = 11.sp)
                }
            }
        }

        items(campaigns) { campaign ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(campaign.campaignName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SuccessGreenContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(campaign.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Target: ${campaign.targetIndustry} in ${campaign.targetLocation}", fontSize = 12.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Discovered: ${campaign.discoveredCount}", fontSize = 11.sp, color = DarkGrayText)
                        Text("Analyzed: ${campaign.analyzedCount}", fontSize = 11.sp, color = DarkGrayText)
                        Text("Qualified: ${campaign.qualifiedOpportunitiesCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlueLight)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Est. Value: ${currencyFormatter.format(campaign.totalEstimatedValue)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SuccessGreen)
                    Text("Outreach Plan: ${campaign.outreachPlanSummary}", fontSize = 11.sp, color = MediumGrayText)
                }
            }
        }
    }
}

// 5. Deal Health & Risks Tab Section
@Composable
fun DealHealthAndRisksTabSection(
    records: List<DealHealthEntity>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Deal Health & Risk Intelligence Tracker", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
        }

        items(records) { record ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(record.businessName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (record.dealHealthScore >= 80) SuccessGreenContainer else WarningOrangeContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Health ${record.dealHealthScore}/100", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (record.dealHealthScore >= 80) SuccessGreen else WarningOrange)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Engagement: ${record.engagementScore}%", fontSize = 11.sp, color = DarkGrayText)
                        Text("Comms: ${record.communicationQualityScore}%", fontSize = 11.sp, color = DarkGrayText)
                        Text("Proposal: ${record.proposalProgressScore}%", fontSize = 11.sp, color = DarkGrayText)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Recommended Mitigation: ${record.recommendedMitigationSteps}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = RoyalBlueLight)
                }
            }
        }
    }
}

// 6. Learning Insights Tab Section
@Composable
fun LearningInsightsTabSection(
    patterns: List<SalesPatternEntity>,
    outcomes: List<LearningOutcomeEntity>,
    currencyFormatter: NumberFormat,
    onRecordOutcome: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nova Adaptive Learning & Pattern Recognition", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                Button(
                    onClick = onRecordOutcome,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.testTag("record_outcome_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Record Outcome", fontSize = 11.sp)
                }
            }
        }

        item {
            Text("Verified Sales Patterns from Eterno Tech History", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
        }

        items(patterns) { pattern ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(pattern.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText, modifier = Modifier.weight(1f))
                        Text(pattern.metricValue, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SuccessGreen)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(pattern.explanation, fontSize = 11.sp, color = MediumGrayText)
                }
            }
        }

        item {
            Text("Recent Outcome Records", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
        }

        items(outcomes) { outcome ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(outcome.businessName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                        Text(outcome.outcomeStage, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = RoyalBlueLight)
                    }
                    Text("Value: ${currencyFormatter.format(outcome.dealValue)} | Channel: ${outcome.outreachChannelUsed}", fontSize = 11.sp, color = MediumGrayText)
                }
            }
        }
    }
}

// 7. Revenue Forecast Tab Section
@Composable
fun RevenueForecastTabSection(
    forecasts: List<RevenueForecastEntity>,
    currencyFormatter: NumberFormat
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Revenue Forecast Engine", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
        }

        items(forecasts) { forecast ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${forecast.timeframe} Forecast", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                        Text("Target: ${currencyFormatter.format(forecast.targetGoal)}", fontSize = 12.sp, color = MediumGrayText)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Pipeline Value", fontSize = 10.sp, color = MediumGrayText)
                            Text(currencyFormatter.format(forecast.pipelineForecast), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                        }
                        Column {
                            Text("Weighted Forecast", fontSize = 10.sp, color = MediumGrayText)
                            Text(currencyFormatter.format(forecast.weightedForecast), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalBlueLight)
                        }
                        Column {
                            Text("Confirmed Revenue", fontSize = 10.sp, color = MediumGrayText)
                            Text(currencyFormatter.format(forecast.confirmedRevenue), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SuccessGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(forecast.forecastNotes, fontSize = 11.sp, color = MediumGrayText)
                }
            }
        }
    }
}

// Dialog Composable Helpers
@Composable
fun CreateCampaignDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("Hotels in Port Harcourt") }
    var industry by remember { mutableStateOf("Hospitality") }
    var location by remember { mutableStateOf("Port Harcourt, NG") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Launch Strategic Campaign") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Campaign Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = industry,
                    onValueChange = { industry = it },
                    label = { Text("Target Industry") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Target Location") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(name, industry, location) }) {
                Text("Launch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CreateBundleDialog(
    onDismiss: () -> Unit,
    onCreate: (String, Double, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("AI Business Suite") }
    var orig by remember { mutableStateOf("45000") }
    var bundle by remember { mutableStateOf("35000") }
    var desc by remember { mutableStateOf("Custom Gemini Agent + CRM Auto-sync") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Solution Bundle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Bundle Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = orig,
                    onValueChange = { orig = it },
                    label = { Text("Original Price ($)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bundle,
                    onValueChange = { bundle = it },
                    label = { Text("Bundled Price ($)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(name, orig.toDoubleOrNull() ?: 45000.0, bundle.toDoubleOrNull() ?: 35000.0, desc) }) {
                Text("Save Bundle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun RecordOutcomeDialog(
    onDismiss: () -> Unit,
    onRecord: (String, String, String, Double, String, String) -> Unit
) {
    var name by remember { mutableStateOf("Apex Logistics") }
    var ind by remember { mutableStateOf("Supply Chain") }
    var stage by remember { mutableStateOf("Proposal accepted") }
    var dealVal by remember { mutableStateOf("68000") }
    var channel by remember { mutableStateOf("WhatsApp") }
    var notes by remember { mutableStateOf("Uptime SLA guarantee was key factor") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Sales Outcome") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Business Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ind, onValueChange = { ind = it }, label = { Text("Industry") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = stage, onValueChange = { stage = it }, label = { Text("Outcome Stage") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dealVal, onValueChange = { dealVal = it }, label = { Text("Deal Value ($)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Key Factor / Notes") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onRecord(name, ind, stage, dealVal.toDoubleOrNull() ?: 50000.0, channel, notes) }) {
                Text("Record")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
