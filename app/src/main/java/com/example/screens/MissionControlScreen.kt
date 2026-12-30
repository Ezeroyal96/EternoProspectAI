package com.example.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.discovery.hub.NovaMissionControlEngine
import com.example.models.*
import com.example.ui.theme.*
import com.example.viewmodel.DiscoveryViewModel
import com.example.viewmodel.SearchResultCategory
import com.example.viewmodel.SearchResultItem
import com.example.viewmodel.Sprint5ViewModel
import com.example.viewmodel.Sprint6ViewModel
import com.example.viewmodel.Sprint7ViewModel
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionControlScreen(
    sprint7ViewModel: Sprint7ViewModel,
    sprint6ViewModel: Sprint6ViewModel,
    sprint5ViewModel: Sprint5ViewModel,
    discoveryViewModel: DiscoveryViewModel,
    onNavigateToProspect: (String) -> Unit = {}
) {
    val todayActionItems by sprint7ViewModel.todayActionItems.collectAsState()
    val dailyBriefing by sprint7ViewModel.dailyBriefing.collectAsState()
    val timelineEvents by sprint7ViewModel.timelineEvents.collectAsState()
    val smartNotifications by sprint7ViewModel.smartNotifications.collectAsState()
    val productivityMetrics by sprint7ViewModel.productivityMetrics.collectAsState()
    val weeklyReflection by sprint7ViewModel.weeklyReflection.collectAsState()
    val monthlyReflection by sprint7ViewModel.monthlyReflection.collectAsState()
    val settings by sprint7ViewModel.settings.collectAsState()
    val searchQuery by sprint7ViewModel.searchQuery.collectAsState()
    val searchResults by sprint7ViewModel.searchResults.collectAsState()

    val discoveredBusinesses by discoveryViewModel.discoveredBusinesses.collectAsState()
    val opportunities by sprint5ViewModel.allOpportunityIntelligences.collectAsState()

    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        "Dashboard",
        "Today's Mission",
        "AI Briefing",
        "Timeline",
        "Search",
        "Workflow",
        "Notifications",
        "Productivity",
        "Campaigns",
        "Settings"
    )

    var showAddEventDialog by remember { mutableStateOf(false) }

    val unreadNotificationsCount = smartNotifications.count { !it.isRead }

    val currentDateStr = remember {
        SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date())
    }

    Scaffold(
        topBar = {
            Surface(
                color = PureWhiteSurface,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = RoyalBlueContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("🤖", fontSize = 14.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = dailyBriefing?.greeting ?: "Good morning, Anthony",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGrayText
                                )
                            }
                            Text(
                                text = currentDateStr,
                                fontSize = 12.sp,
                                color = MediumGrayText
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { activeTab = 4 /* Search */ }
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = RoyalBluePrimary)
                            }

                            Box {
                                IconButton(
                                    onClick = { activeTab = 6 /* Notifications */ }
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = DarkGrayText)
                                }
                                if (unreadNotificationsCount > 0) {
                                    Surface(
                                        color = AlertRed,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.TopEnd)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$unreadNotificationsCount",
                                                fontSize = 9.sp,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable Tab Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(tabs.indices.toList()) { index ->
                            val isSelected = activeTab == index
                            Surface(
                                modifier = Modifier.clickable { activeTab = index },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) RoyalBluePrimary else SoftWhiteBackground,
                                border = if (isSelected) null else BorderStroke(1.dp, CardBorderGray)
                            ) {
                                Text(
                                    text = tabs[index],
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else DarkGrayText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(SoftWhiteBackground)
        ) {
            when (activeTab) {
                0 -> DashboardTabContent(
                    dailyBriefing = dailyBriefing,
                    todayActionItems = todayActionItems,
                    timelineEvents = timelineEvents,
                    productivityMetrics = productivityMetrics,
                    discoveredCount = discoveredBusinesses.size,
                    opportunitiesCount = opportunities.size,
                    onNavigateTab = { activeTab = it },
                    onRefreshBriefing = { sprint7ViewModel.refreshExecutiveBriefing() },
                    onNavigateToProspect = onNavigateToProspect
                )
                1 -> MissionQueueTabContent(
                    todayActionItems = todayActionItems,
                    onToggleComplete = { sprint7ViewModel.toggleActionItemCompleted(it) },
                    onNavigateToProspect = onNavigateToProspect
                )
                2 -> ExecutiveBriefingTabContent(
                    dailyBriefing = dailyBriefing,
                    onRefresh = { sprint7ViewModel.refreshExecutiveBriefing() }
                )
                3 -> MissionTimelineTabContent(
                    timelineEvents = timelineEvents,
                    onToggleComplete = { sprint7ViewModel.toggleTimelineEventCompleted(it) },
                    onAddEvent = { showAddEventDialog = true }
                )
                4 -> CommandSearchTabContent(
                    searchQuery = searchQuery,
                    searchResults = searchResults,
                    onQueryChange = { sprint7ViewModel.setSearchQuery(it) },
                    onNavigateToProspect = onNavigateToProspect
                )
                5 -> WorkflowCenterTabContent(
                    discoveredBusinesses = discoveredBusinesses,
                    onNavigateToProspect = onNavigateToProspect
                )
                6 -> NotificationsTabContent(
                    notifications = smartNotifications,
                    onMarkRead = { sprint7ViewModel.markNotificationAsRead(it) }
                )
                7 -> ProductivityTabContent(
                    productivityMetrics = productivityMetrics,
                    weeklyReflection = weeklyReflection,
                    monthlyReflection = monthlyReflection
                )
                8 -> CampaignAndMemoryTabContent(
                    discoveredBusinesses = discoveredBusinesses,
                    opportunities = opportunities
                )
                9 -> OperationsSettingsTabContent(
                    settings = settings ?: MissionControlSettingsEntity(),
                    onSaveSettings = { sprint7ViewModel.saveSettings(it) }
                )
            }
        }
    }

    if (showAddEventDialog) {
        AddTimelineEventDialog(
            onDismiss = { showAddEventDialog = false },
            onAdd = { time, title, biz, type, notes ->
                sprint7ViewModel.addTimelineEvent(time, title, biz, type, notes)
                showAddEventDialog = false
            }
        )
    }
}

// TAB 0: DASHBOARD TAB CONTENT
@Composable
fun DashboardTabContent(
    dailyBriefing: DailyBriefingEntity?,
    todayActionItems: List<MissionActionItemEntity>,
    timelineEvents: List<MissionTimelineEventEntity>,
    productivityMetrics: ProductivityMetricsEntity?,
    discoveredCount: Int,
    opportunitiesCount: Int,
    onNavigateTab: (Int) -> Unit,
    onRefreshBriefing: () -> Unit,
    onNavigateToProspect: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero AI Executive Briefing Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, RoyalBlueLight.copy(alpha = 0.3f)),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = RoyalBlueContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = RoyalBluePrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AI Executive Daily Briefing",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = RoyalBluePrimary
                            )
                        }

                        IconButton(onClick = onRefreshBriefing) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = MediumGrayText, modifier = Modifier.size(20.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = dailyBriefing?.briefingText ?: "Generating Nova AI operations briefing...",
                        fontSize = 12.sp,
                        color = DarkGrayText,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateTab(2) },
                        color = RoyalBlueContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View Full AI Briefing & Recommendations",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalBluePrimary
                            )
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = RoyalBluePrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Metrics Grid (4 Stat Cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Pipeline Value",
                        value = dailyBriefing?.pipelineValueFormatted ?: "₦12.8M",
                        subtitle = "Active Opportunities",
                        icon = Icons.Default.Payments,
                        iconColor = EmeraldGreenSecondary,
                        containerColor = EmeraldGreenContainer,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Top Focus Today",
                        value = "${dailyBriefing?.highPriorityCount ?: 4} Deals",
                        subtitle = dailyBriefing?.strongestOpportunityName?.take(18) ?: "High Urgency",
                        icon = Icons.Default.LocalFireDepartment,
                        iconColor = WarningAmber,
                        containerColor = WarningOrangeContainer,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Discovered & Analyzed",
                        value = "$discoveredCount Prospects",
                        subtitle = "10 Website Audits",
                        icon = Icons.Default.TravelExplore,
                        iconColor = RoyalBluePrimary,
                        containerColor = RoyalBlueContainer,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Productivity Score",
                        value = "${productivityMetrics?.dailyProductivityScore ?: 92}/100",
                        subtitle = "Weekly Target: 90+",
                        icon = Icons.Default.Speed,
                        iconColor = EmeraldGreenSecondary,
                        containerColor = EmeraldGreenContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Today's Mission Top Action Item
        item {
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
                        Text("🔥 Today's #1 Recommended Mission", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                        Text(
                            text = "View All (${todayActionItems.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBluePrimary,
                            modifier = Modifier.clickable { onNavigateTab(1) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val topItem = todayActionItems.firstOrNull()
                    if (topItem != null) {
                        Surface(
                            color = SoftWhiteBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CardBorderGray)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(topItem.businessName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                                    Surface(
                                        color = EmeraldGreenContainer,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "${topItem.confidenceScore}% Confidence",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldGreenSecondary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(topItem.reason, fontSize = 11.sp, color = MediumGrayText)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Suggested Action: ${topItem.suggestedAction}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = RoyalBluePrimary)
                            }
                        }
                    } else {
                        Text("No pending action items for today.", fontSize = 12.sp, color = MediumGrayText)
                    }
                }
            }
        }

        // Timeline Schedule Preview
        item {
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
                        Text("📅 Today's Mission Timeline", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                        Text(
                            text = "Full Schedule",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBluePrimary,
                            modifier = Modifier.clickable { onNavigateTab(3) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    timelineEvents.take(3).forEach { event ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(event.timeString, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBluePrimary, modifier = Modifier.width(65.dp))
                            Icon(
                                if (event.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (event.isCompleted) EmeraldGreenSecondary else MediumGrayText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(event.title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = DarkGrayText)
                                Text(event.businessName, fontSize = 10.sp, color = MediumGrayText)
                            }
                        }
                    }
                }
            }
        }
    }
}

// METRIC CARD WIDGET
@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, CardBorderGray)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, color = MediumGrayText)
                Surface(
                    color = containerColor,
                    shape = CircleShape,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
            Text(subtitle, fontSize = 10.sp, color = MediumGrayText)
        }
    }
}

// TAB 1: TODAY'S MISSION QUEUE
@Composable
fun MissionQueueTabContent(
    todayActionItems: List<MissionActionItemEntity>,
    onToggleComplete: (MissionActionItemEntity) -> Unit,
    onNavigateToProspect: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "🔥 Contact Today", "📩 Send Proposal", "📞 Call", "💬 Reply", "📅 Schedule Meeting", "⏰ Follow-up")

    val filteredItems = remember(todayActionItems, selectedCategory) {
        if (selectedCategory == "All") todayActionItems
        else todayActionItems.filter { it.category.contains(selectedCategory.replace("🔥 ", "").replace("📩 ", "").replace("📞 ", "").replace("💬 ", "").replace("📅 ", "").replace("⏰ ", "")) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("AI Action Queue (Today's Priorities)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
            Text("Prioritized daily actions with reasoning, confidence score & expected impact.", fontSize = 11.sp, color = MediumGrayText)
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    Surface(
                        modifier = Modifier.clickable { selectedCategory = cat },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) RoyalBluePrimary else PureWhiteSurface,
                        border = BorderStroke(1.dp, CardBorderGray)
                    ) {
                        Text(
                            text = cat,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else DarkGrayText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        items(filteredItems) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, if (item.isCompleted) CardBorderGray else RoyalBlueLight.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = when {
                                    item.category.contains("Contact") -> WarningOrangeContainer
                                    item.category.contains("Proposal") -> EmeraldGreenContainer
                                    else -> RoyalBlueContainer
                                },
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = item.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        item.category.contains("Contact") -> WarningOrange
                                        item.category.contains("Proposal") -> EmeraldGreenSecondary
                                        else -> RoyalBluePrimary
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(color = SoftWhiteBackground, shape = CircleShape) {
                                Text(
                                    text = "${item.confidenceScore}% Confidence",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MediumGrayText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleComplete(item) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                if (item.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = "Toggle Complete",
                                tint = if (item.isCompleted) EmeraldGreenSecondary else MediumGrayText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.businessName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DarkGrayText,
                        modifier = Modifier.clickable { onNavigateToProspect(item.placeId) }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Reason: ${item.reason}", fontSize = 11.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Suggested Action: ${item.suggestedAction}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = RoyalBluePrimary)

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Expected Impact: ${item.expectedBusinessImpact}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreenSecondary)
                }
            }
        }
    }
}

// TAB 2: EXECUTIVE BRIEFING TAB CONTENT
@Composable
fun ExecutiveBriefingTabContent(
    dailyBriefing: DailyBriefingEntity?,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🤖 Nova Executive Operations Briefing", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalBluePrimary)
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = RoyalBluePrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = dailyBriefing?.briefingText ?: "Loading Executive Briefing...",
                        fontSize = 13.sp,
                        color = DarkGrayText,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = CardBorderGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Key Focus Spotlight", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MediumGrayText)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Top Opportunity Focus:", fontSize = 12.sp, color = DarkGrayText)
                        Text(dailyBriefing?.strongestOpportunityName ?: "XYZ Hospital", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBluePrimary)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Active Pipeline Gross:", fontSize = 12.sp, color = DarkGrayText)
                        Text(dailyBriefing?.pipelineValueFormatted ?: "₦12,800,000", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldGreenSecondary)
                    }
                }
            }
        }
    }
}

// TAB 3: MISSION TIMELINE
@Composable
fun MissionTimelineTabContent(
    timelineEvents: List<MissionTimelineEventEntity>,
    onToggleComplete: (MissionTimelineEventEntity) -> Unit,
    onAddEvent: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Mission Chronological Timeline", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                    Text("Scheduled daily activities & execution history.", fontSize = 11.sp, color = MediumGrayText)
                }

                Button(
                    onClick = onAddEvent,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Event", fontSize = 11.sp)
                }
            }
        }

        items(timelineEvents) { event ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(65.dp)) {
                        Text(event.timeString, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBluePrimary)
                        Surface(color = RoyalBlueContainer, shape = RoundedCornerShape(4.dp)) {
                            Text(event.actionType, fontSize = 9.sp, color = RoyalBluePrimary, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(event.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                        Text("Business: ${event.businessName}", fontSize = 11.sp, color = MediumGrayText)
                        if (event.notes.isNotBlank()) {
                            Text("Notes: ${event.notes}", fontSize = 10.sp, color = DarkGrayText)
                        }
                    }

                    IconButton(onClick = { onToggleComplete(event) }) {
                        Icon(
                            if (event.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = "Toggle Complete",
                            tint = if (event.isCompleted) EmeraldGreenSecondary else MediumGrayText
                        )
                    }
                }
            }
        }
    }
}

// TAB 4: COMMAND SEARCH
@Composable
fun CommandSearchTabContent(
    searchQuery: String,
    searchResults: List<SearchResultCategory>,
    onQueryChange: (String) -> Unit,
    onNavigateToProspect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search businesses, proposals, notes, contacts, playbooks...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalBluePrimary) },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                { IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Default.Clear, contentDescription = null) } }
            } else null,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhiteSurface,
                unfocusedContainerColor = PureWhiteSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (searchQuery.isBlank()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ManageSearch, contentDescription = null, tint = MediumGrayText, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Command Center Global Search", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Text("Search across all 7 sprints of Eterno Prospect AI data.", fontSize = 11.sp, color = MediumGrayText)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                searchResults.forEach { category ->
                    item {
                        Text(category.categoryName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalBluePrimary)
                    }
                    items(category.items) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clickable { if (item.placeId.isNotBlank()) onNavigateToProspect(item.placeId) },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                            border = BorderStroke(1.dp, CardBorderGray)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                                    Text(item.subtitle, fontSize = 10.sp, color = MediumGrayText)
                                }
                                Surface(color = RoyalBlueContainer, shape = CircleShape) {
                                    Text(item.detailTag, fontSize = 9.sp, color = RoyalBluePrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// TAB 5: WORKFLOW CENTER
@Composable
fun WorkflowCenterTabContent(
    discoveredBusinesses: List<DiscoveredBusinessEntity>,
    onNavigateToProspect: (String) -> Unit
) {
    val stages = listOf(
        "Prospect Found", "Research", "Website Analysis", "Business Intelligence",
        "Opportunity", "Proposal", "First Contact", "Follow-up", "Meeting", "Negotiation", "Won", "Lost"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("12-Stage Pipeline Workflow Center", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
            Text("Complete progress oversight across all prospect touchpoints.", fontSize = 11.sp, color = MediumGrayText)
        }

        items(discoveredBusinesses) { biz ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToProspect(biz.placeId) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(biz.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                        Surface(color = EmeraldGreenContainer, shape = CircleShape) {
                            Text("Active Pipeline", fontSize = 9.sp, color = EmeraldGreenSecondary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${biz.industry} • ${biz.address}", fontSize = 10.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Sales Workflow Progress (Stage 5 of 12 - Opportunity)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RoyalBluePrimary)
                    Spacer(modifier = Modifier.height(4.dp))

                    LinearProgressIndicator(
                        progress = { 5f / 12f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = RoyalBluePrimary,
                        trackColor = SoftWhiteBackground
                    )
                }
            }
        }
    }
}

// TAB 6: NOTIFICATIONS
@Composable
fun NotificationsTabContent(
    notifications: List<SmartNotificationEntity>,
    onMarkRead: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Smart AI Notification Center", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
            Text("Context-aware intelligent alerts with explainability reasoning.", fontSize = 11.sp, color = MediumGrayText)
        }

        items(notifications) { notif ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = if (notif.isRead) SoftWhiteBackground else PureWhiteSurface),
                border = BorderStroke(1.dp, if (notif.isRead) CardBorderGray else RoyalBlueLight.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = when (notif.urgency) {
                                "High" -> WarningOrangeContainer
                                else -> RoyalBlueContainer
                            },
                            shape = CircleShape
                        ) {
                            Text(
                                text = notif.title,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (notif.urgency) {
                                    "High" -> WarningOrange
                                    else -> RoyalBluePrimary
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        if (!notif.isRead) {
                            IconButton(onClick = { onMarkRead(notif.id) }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.Check, contentDescription = "Mark Read", tint = EmeraldGreenSecondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(notif.businessName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(notif.message, fontSize = 11.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Reasoning: ${notif.reasoning}", fontSize = 10.sp, color = MediumGrayText)
                }
            }
        }
    }
}

// TAB 7: PRODUCTIVITY & REFLECTIONS
@Composable
fun ProductivityTabContent(
    productivityMetrics: ProductivityMetricsEntity?,
    weeklyReflection: WeeklyMonthlyReflectionEntity?,
    monthlyReflection: WeeklyMonthlyReflectionEntity?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Productivity & Sales Reflection Center", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Daily Output & Performance Score", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalBluePrimary)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Discovered Businesses:", fontSize = 11.sp)
                        Text("${productivityMetrics?.businessesDiscovered ?: 14}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Websites Analyzed:", fontSize = 11.sp)
                        Text("${productivityMetrics?.businessesAnalyzed ?: 10}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Opportunities Created:", fontSize = 11.sp)
                        Text("${productivityMetrics?.opportunitiesCreated ?: 8}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Proposals Drafted:", fontSize = 11.sp)
                        Text("${productivityMetrics?.proposalsCreated ?: 5}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Meetings Booked:", fontSize = 11.sp)
                        Text("${productivityMetrics?.meetingsBooked ?: 3}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            val winsList = remember(weeklyReflection) {
                try {
                    val wins = JSONArray(weeklyReflection?.winsJson ?: "[]")
                    List(wins.length()) { wins.getString(it) }
                } catch (e: Exception) {
                    emptyList()
                }
            }

            val recsList = remember(weeklyReflection) {
                try {
                    val recs = JSONArray(weeklyReflection?.strategicRecommendationsJson ?: "[]")
                    List(recs.length()) { recs.getString(it) }
                } catch (e: Exception) {
                    emptyList()
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Weekly Strategic Reflection", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldGreenSecondary)
                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Wins This Week:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                    winsList.forEach { win ->
                        Text("• $win", fontSize = 10.sp, color = DarkGrayText)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Strategic Recommendations:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBluePrimary)
                    recsList.forEach { rec ->
                        Text("• $rec", fontSize = 10.sp, color = DarkGrayText)
                    }
                }
            }
        }
    }
}

// TAB 8: CAMPAIGN & MEMORY
@Composable
fun CampaignAndMemoryTabContent(
    discoveredBusinesses: List<DiscoveredBusinessEntity>,
    opportunities: List<OpportunityIntelligenceEntity>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Campaign Center & Shared AI Memory", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Active Campaign: Healthcare Automation Campaign", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalBluePrimary)
                    Text("Target Sector: Hospitals & Diagnostic Centers in Victoria Island", fontSize = 11.sp, color = MediumGrayText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Estimated Revenue Potential: ₦18,500,000", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreenSecondary)
                }
            }
        }
    }
}

// TAB 9: SETTINGS
@Composable
fun OperationsSettingsTabContent(
    settings: MissionControlSettingsEntity,
    onSaveSettings: (MissionControlSettingsEntity) -> Unit
) {
    var workingHours by remember(settings) { mutableStateOf(settings.workingHours) }
    var notificationTime by remember(settings) { mutableStateOf(settings.preferredNotificationTime) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Mission Control Operations Settings", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = BorderStroke(1.dp, CardBorderGray)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = workingHours,
                    onValueChange = { workingHours = it },
                    label = { Text("Working Hours") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notificationTime,
                    onValueChange = { notificationTime = it },
                    label = { Text("Preferred Daily Briefing Time") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onSaveSettings(settings.copy(workingHours = workingHours, preferredNotificationTime = notificationTime)) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Settings")
                }
            }
        }
    }
}

// ADD TIMELINE EVENT DIALOG
@Composable
fun AddTimelineEventDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String) -> Unit
) {
    var time by remember { mutableStateOf("10:00 AM") }
    var title by remember { mutableStateOf("") }
    var biz by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Call") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Mission Timeline Event", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (e.g. 10:00 AM)") })
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") })
                OutlinedTextField(value = biz, onValueChange = { biz = it }, label = { Text("Business Name") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onAdd(time, title, biz, type, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary)
            ) {
                Text("Add Event")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
