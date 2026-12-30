package com.example.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.discovery.hub.NovaAnalyticsEngine
import com.example.models.*
import com.example.ui.theme.*
import com.example.viewmodel.Sprint8ViewModel
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsExecutiveScreen(
    viewModel: Sprint8ViewModel = viewModel()
) {
    val executiveMetrics by viewModel.executiveMetrics.collectAsState()
    val forecasts by viewModel.forecasts.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val reports by viewModel.reports.collectAsState()
    val aiInsights by viewModel.aiInsights.collectAsState()

    val selectedDateFilter by viewModel.selectedDateFilter.collectAsState()
    val selectedIndustryFilter by viewModel.selectedIndustryFilter.collectAsState()
    val selectedStageFilter by viewModel.selectedStageFilter.collectAsState()

    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        "Dashboard",
        "Pipeline",
        "AI Insights",
        "Forecasts",
        "Campaigns",
        "Reports",
        "Goals"
    )

    var showAddGoalDialog by remember { mutableStateOf(false) }
    var newGoalTitle by remember { mutableStateOf("") }
    var newGoalCategory by remember { mutableStateOf("Revenue") }
    var newGoalTarget by remember { mutableStateOf("15000000") }
    var newGoalUnit by remember { mutableStateOf("₦") }

    var selectedReportForView by remember { mutableStateOf<ExecutiveReportEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Nova Executive Intelligence Suite",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = PureWhiteSurface
                        )
                        Text(
                            "Analytics, Forecasting & Decision Support",
                            fontSize = 11.sp,
                            color = LightSteelBlue
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.generateAndSaveReport("Executive Summary") }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = PureWhiteSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavyHeader)
            )
        },
        containerColor = SoftWhiteBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8FBFF))
        ) {
            // Scrollable Tab Row
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = PureWhiteSurface,
                contentColor = RoyalBluePrimary,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = activeTab == index,
                        onClick = { activeTab = index },
                        text = {
                            Text(
                                title,
                                fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Global Filter Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = null,
                                tint = RoyalBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Executive Filters", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CharcoalText)
                        }
                        Text("Live Sync Active", fontSize = 10.sp, color = EmeraldGreenSuccess, fontWeight = FontWeight.Medium)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedDateFilter == "All Time",
                                onClick = { viewModel.setDateFilter(if (selectedDateFilter == "All Time") "This Month" else "All Time") },
                                label = { Text("Date: $selectedDateFilter", fontSize = 11.sp) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedIndustryFilter != "All Industries",
                                onClick = { viewModel.setIndustryFilter(if (selectedIndustryFilter == "All Industries") "Healthcare" else "All Industries") },
                                label = { Text("Industry: $selectedIndustryFilter", fontSize = 11.sp) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedStageFilter != "All Stages",
                                onClick = { viewModel.setStageFilter(if (selectedStageFilter == "All Stages") "Proposal" else "All Stages") },
                                label = { Text("Stage: $selectedStageFilter", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Tab Content
            Box(modifier = Modifier.fillMaxSize()) {
                when (activeTab) {
                    0 -> ExecutiveDashboardTab(metrics = executiveMetrics, onNavigateTab = { activeTab = it })
                    1 -> PipelineAnalyticsTab(metrics = executiveMetrics)
                    2 -> AiInsightsTab(insights = aiInsights)
                    3 -> ForecastsTab(forecasts = forecasts, confirmedRevenue = executiveMetrics.confirmedRevenue)
                    4 -> CampaignAnalyticsTab(metrics = executiveMetrics)
                    5 -> ReportsTab(
                        reports = reports,
                        onGenerateReport = { viewModel.generateAndSaveReport(it) },
                        onSelectReport = { selectedReportForView = it }
                    )
                    6 -> GoalsTab(
                        goals = goals,
                        onOpenAddDialog = { showAddGoalDialog = true },
                        onUpdateGoal = { goal, newVal -> viewModel.updateGoalProgress(goal, newVal) }
                    )
                }
            }
        }
    }

    // Add Goal Dialog
    if (showAddGoalDialog) {
        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = { Text("Define New Executive Goal", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newGoalTitle,
                        onValueChange = { newGoalTitle = it },
                        label = { Text("Goal Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newGoalTarget,
                        onValueChange = { newGoalTarget = it },
                        label = { Text("Target Value") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newGoalUnit,
                        onValueChange = { newGoalUnit = it },
                        label = { Text("Unit Symbol (e.g. ₦, %, deals)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = newGoalTarget.toDoubleOrNull() ?: 10000000.0
                        viewModel.addGoal(
                            title = newGoalTitle.ifBlank { "Monthly Growth Target" },
                            category = newGoalCategory,
                            targetVal = target,
                            unit = newGoalUnit,
                            date = "2026-08-31"
                        )
                        showAddGoalDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary)
                ) {
                    Text("Save Goal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoalDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // View Report Dialog
    selectedReportForView?.let { report ->
        AlertDialog(
            onDismissRequest = { selectedReportForView = null },
            title = { Text(report.reportTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    item {
                        Text(report.summaryText, fontSize = 12.sp, color = DarkGrayText)
                        Spacer(modifier = Modifier.height(12.dp))
                        if (report.strategicRecommendationsText.isNotBlank()) {
                            Text("Recommendations:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalBluePrimary)
                            Text(report.strategicRecommendationsText, fontSize = 11.sp, color = DarkGrayText)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedReportForView = null },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun ExecutiveDashboardTab(
    metrics: NovaAnalyticsEngine.ExecutiveSummaryMetrics,
    onNavigateTab: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // High Level Financial Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExecutiveMetricCard(
                    title = "Pipeline Value",
                    value = NovaAnalyticsEngine.formatNaira(metrics.pipelineValue),
                    subtitle = "${metrics.activeOpportunities} Active Deals",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconColor = RoyalBluePrimary,
                    containerColor = CoolIceContainer,
                    modifier = Modifier.weight(1f)
                )
                ExecutiveMetricCard(
                    title = "Confirmed Revenue",
                    value = NovaAnalyticsEngine.formatNaira(metrics.confirmedRevenue),
                    subtitle = "Win Rate: ${metrics.winRate.toInt()}%",
                    icon = Icons.Default.CheckCircle,
                    iconColor = EmeraldGreenSuccess,
                    containerColor = LightMintContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            // Secondary KPI Matrix
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Operational Performance Matrix",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = CharcoalText
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        KpiStatBox("Discovered", "${metrics.totalDiscovered}", Icons.Default.Search)
                        KpiStatBox("Analyzed", "${metrics.totalAnalyzed}", Icons.Default.Analytics)
                        KpiStatBox("Proposals", "${metrics.proposalsCreated}", Icons.Default.Description)
                        KpiStatBox("Meetings", "${metrics.meetingsScheduled}", Icons.Default.Event)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = LightBorderGray)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        KpiStatBox("Deals Won", "${metrics.dealsWon}", Icons.Default.EmojiEvents, color = EmeraldGreenSuccess)
                        KpiStatBox("Conversion", "${metrics.conversionRate.toInt()}%", Icons.Default.TrendingUp)
                        KpiStatBox("Avg Deal Size", NovaAnalyticsEngine.formatNaira(metrics.avgDealSize), Icons.Default.Payments)
                        KpiStatBox("Sales Cycle", "${metrics.avgSalesCycleDays} days", Icons.Default.Schedule)
                    }
                }
            }
        }

        item {
            // Quick Action Shortcuts
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Executive Deep Dives", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CharcoalText)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onNavigateTab(1) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Pipeline", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { onNavigateTab(2) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("AI Insights", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { onNavigateTab(3) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Forecasts", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PipelineAnalyticsTab(metrics: NovaAnalyticsEngine.ExecutiveSummaryMetrics) {
    val stages = remember {
        NovaAnalyticsEngine.calculatePipelineByStage(emptyList(), emptyList())
    }
    val industries = remember {
        NovaAnalyticsEngine.calculatePipelineByIndustry(emptyList())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Pipeline Breakdown by Sales Stage", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CharcoalText)
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(stages) { stage ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stage.stageName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkNavyHeader)
                        Text(NovaAnalyticsEngine.formatNaira(stage.value), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalBluePrimary)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = (stage.percentage / 100.0).toFloat().coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = RoyalBluePrimary,
                        trackColor = CoolIceContainer
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${stage.count} Prospects • ${stage.percentage.toInt()}% of Pipeline", fontSize = 10.sp, color = DarkGrayText)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Pipeline Distribution by Target Industry", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CharcoalText)
        }

        items(industries) { ind ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(ind.industryName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CharcoalText)
                        Text("${ind.prospectCount} Companies • Win Rate: ${ind.conversionRate.toInt()}%", fontSize = 10.sp, color = DarkGrayText)
                    }
                    Text(NovaAnalyticsEngine.formatNaira(ind.totalValue), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmeraldGreenSuccess)
                }
            }
        }
    }
}

@Composable
fun AiInsightsTab(insights: List<AiExecutiveInsightEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = RoyalBluePrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Nova Evidence-Based Strategic Insights", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkNavyHeader)
            }
        }

        items(insights) { insight ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CoolIceContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                insight.category,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalBluePrimary
                            )
                        }
                        Text("Confidence: ${insight.confidenceScore}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreenSuccess)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(insight.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = CharcoalText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(insight.insightText, fontSize = 11.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Supporting Data:", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = DarkNavyHeader)
                    Text(insight.supportingEvidence, fontSize = 10.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = LightBorderGray)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Action: ${insight.recommendedAction}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = RoyalBluePrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun ForecastsTab(forecasts: List<Sprint8RevenueForecastEntity>, confirmedRevenue: Double) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CoolIceContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Revenue Forecasting Model", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = RoyalBluePrimary)
                    Text("Distinguishes forecasted value from confirmed closed contracts.", fontSize = 11.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Confirmed Revenue to Date: ${NovaAnalyticsEngine.formatNaira(confirmedRevenue)}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmeraldGreenSuccess)
                }
            }
        }

        items(forecasts) { forecast ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${forecast.forecastPeriod} Forecast (${forecast.periodIdentifier})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavyHeader)
                        Text("${forecast.confidenceScore}% Confidence", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = EmeraldGreenSuccess)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Forecasted Amount", fontSize = 10.sp, color = DarkGrayText)
                            Text(NovaAnalyticsEngine.formatNaira(forecast.forecastedAmount), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RoyalBluePrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Confirmed", fontSize = 10.sp, color = DarkGrayText)
                            Text(NovaAnalyticsEngine.formatNaira(forecast.confirmedAmount), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldGreenSuccess)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Coverage Ratio: ${forecast.pipelineCoverageRatio}x Pipeline", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = DarkNavyHeader)

                    if (forecast.riskFactorDescription.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Risk: ${forecast.riskFactorDescription}", fontSize = 10.sp, color = DarkGrayText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CampaignAnalyticsTab(metrics: NovaAnalyticsEngine.ExecutiveSummaryMetrics) {
    val campaigns = remember {
        listOf(
            CampaignCardData("Hotels & Hospitality Campaign", "Lagos & Abuja", 24, 18, 12, 5, 2, 6800000.0, 28.5),
            CampaignCardData("Hospitals & Medical Diagnostics", "Port Harcourt", 16, 12, 10, 4, 1, 4500000.0, 32.0),
            CampaignCardData("Schools & Institutional Tech", "Abuja", 20, 14, 8, 3, 0, 3200000.0, 22.0)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Active Campaign Performance & ROI", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CharcoalText)
        }

        items(campaigns) { camp ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(camp.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavyHeader)
                            Text(camp.location, fontSize = 10.sp, color = DarkGrayText)
                        }
                        Text("${camp.conversionRate}% Conv.", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmeraldGreenSuccess)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CampStat("Targeted", "${camp.targeted}")
                        CampStat("Analyzed", "${camp.analyzed}")
                        CampStat("Replies", "${camp.replies}")
                        CampStat("Meetings", "${camp.meetings}")
                        CampStat("Won", "${camp.won}")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Estimated Revenue: ${NovaAnalyticsEngine.formatNaira(camp.revenue)}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalBluePrimary)
                }
            }
        }
    }
}

private data class CampaignCardData(
    val title: String, val location: String, val targeted: Int,
    val analyzed: Int, val replies: Int, val meetings: Int,
    val won: Int, val revenue: Double, val conversionRate: Double
)

@Composable
private fun CampStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CharcoalText)
        Text(label, fontSize = 9.sp, color = DarkGrayText)
    }
}

@Composable
fun ReportsTab(
    reports: List<ExecutiveReportEntity>,
    onGenerateReport: (String) -> Unit,
    onSelectReport: (ExecutiveReportEntity) -> Unit
) {
    val reportTypes = listOf(
        "Executive Summary", "Pipeline Report", "Revenue Report",
        "Campaign Report", "Opportunity Report", "Weekly Report"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Generate Exportable Reports", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CharcoalText)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(reportTypes) { type ->
                    Button(
                        onClick = { onGenerateReport(type) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(type, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Generated Reports Archive", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CharcoalText)
        }

        items(reports) { report ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectReport(report) },
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(report.reportTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkNavyHeader)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(report.summaryText.take(120) + "...", fontSize = 11.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Tap to view full report & export", fontSize = 10.sp, color = RoyalBluePrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GoalsTab(
    goals: List<ExecutiveGoalEntity>,
    onOpenAddDialog: () -> Unit,
    onUpdateGoal: (ExecutiveGoalEntity, Double) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Executive Goals & Targets", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CharcoalText)
                Button(
                    onClick = onOpenAddDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Goal", fontSize = 11.sp)
                }
            }
        }

        items(goals) { goal ->
            val progressPct = if (goal.targetValue > 0) (goal.currentValue / goal.targetValue).toFloat() else 0f

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavyHeader)
                        if (goal.isAchieved) {
                            Text("ACHIEVED", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = EmeraldGreenSuccess)
                        } else {
                            Text("In Progress", fontSize = 10.sp, color = WarningAmber)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = progressPct.coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (goal.isAchieved) EmeraldGreenSuccess else RoyalBluePrimary,
                        trackColor = CoolIceContainer
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Current: ${goal.unitSymbol}${goal.currentValue.toInt()}", fontSize = 11.sp, color = DarkGrayText)
                        Text("Target: ${goal.unitSymbol}${goal.targetValue.toInt()}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = CharcoalText)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExecutiveMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkNavyHeader)
            Text(title, fontSize = 10.sp, color = DarkGrayText)
            Text(subtitle, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = iconColor)
        }
    }
}

@Composable
private fun KpiStatBox(label: String, value: String, icon: ImageVector, color: Color = RoyalBluePrimary) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CharcoalText)
        Text(label, fontSize = 9.sp, color = DarkGrayText)
    }
}
