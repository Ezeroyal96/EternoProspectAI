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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.ChatMessage
import com.example.ui.theme.*
import com.example.util.AppPreferences
import com.example.util.CurrencyFormatter
import com.example.util.CurrencyRates
import com.example.viewmodel.DiscoveryViewModel
import com.example.viewmodel.EternoViewModel
import com.example.viewmodel.HomeViewModel
import com.example.viewmodel.UiState
import com.example.widgets.*

@Composable
fun HomeScreen(
    viewModel: EternoViewModel,
    discoveryViewModel: DiscoveryViewModel,
    homeViewModel: HomeViewModel,
    onNavigateToDiscover: () -> Unit,
    onNavigateToOpportunities: () -> Unit,
    onNavigateToFollowUps: () -> Unit,
    onNavigateToAIChat: () -> Unit
) {
    val context = LocalContext.current
    val selectedCurrency by AppPreferences.selectedCurrency.collectAsState()
    val companyState by homeViewModel.companies.collectAsState()
    val discoveredBusinesses = (companyState as? UiState.Success)?.data ?: emptyList()
    val opportunities by viewModel.opportunities.collectAsState()
    val followUps by viewModel.followUps.collectAsState()
    val pipelineValue by viewModel.pipelineValue.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isThinking by viewModel.isNovaThinking.collectAsState()
    val askInput by viewModel.askNovaInput.collectAsState()
    val isDiscovering by discoveryViewModel.isDiscovering.collectAsState()

    val formattedPipelineValue = remember(pipelineValue, selectedCurrency) {
        CurrencyFormatter.format(pipelineValue, CurrencyRates.normalizeFromLabel(selectedCurrency))
    }

    val pendingFollowUpsCount = remember(followUps) { followUps.count { !it.completed } }
    val topOpportunity = remember(opportunities) { opportunities.maxByOrNull { it.estimatedValue } }
    val topProspect = remember(discoveredBusinesses) { discoveredBusinesses.maxByOrNull { it.rating } }
    val focusFollowUps = remember(followUps) { followUps.filter { !it.completed }.take(2) }
    val focusItems = remember(followUps, opportunities, discoveredBusinesses, selectedCurrency) {
        buildList {
            focusFollowUps.forEach { item ->
                add(
                    "${item.prospectName}: ${item.title} • ${item.priority} priority • ${item.dueDate}" to onNavigateToFollowUps
                )
            }
            topOpportunity?.let { opp ->
                val formattedOpportunityValue = CurrencyFormatter.format(opp.estimatedValue, CurrencyRates.normalizeFromLabel(selectedCurrency))
                add(
                    "Review ${opp.businessName} ($formattedOpportunityValue) in the pipeline" to onNavigateToOpportunities
                )
            }
            topProspect?.let { prospect ->
                add(
                    "Assess ${prospect.name} (${prospect.rating}★ / ${prospect.city}) for discovery follow-up" to onNavigateToDiscover
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF8FBFF), SoftWhiteBackground)))
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isDiscovering) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = EternoSkyBlue.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.18f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = EternoNavy
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Refreshing discovery data and pipeline insights...",
                            style = MaterialTheme.typography.bodySmall.copy(color = EternoNavy, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
        if (companyState is UiState.Loading) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = EternoSkyBlue.copy(alpha = 0.06f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Loading real company data…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        if (companyState is UiState.Error) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFF4F4),
                    border = BorderStroke(1.dp, Color(0xFFE57373))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text((companyState as UiState.Error).message, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { homeViewModel.refresh() }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }

        // Executive Greeting Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = EternoNavy),
                border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Welcome back, Anthony", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("AI Sales Dashboard", color = Color.White, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EternoSkyBlue.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(EternoYellow)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Nova Active",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Your pipeline currently holds $formattedPipelineValue across ${opportunities.size} qualified opportunities with $pendingFollowUpsCount action items pending.",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EternoSkyBlue.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Live AI signal • Updated now",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Executive KPI Snapshot Grid
        item {
            SectionHeader(
                title = "Executive Snapshot",
                subtitle = "Real-time AI revenue and prospect intelligence",
                trailing = {
                    TextButton(onClick = {
                        homeViewModel.refresh()
                        discoveryViewModel.runDiscovery()
                        viewModel.submitAskNova("Summarize key sales priorities for today.")
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = EternoNavy, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Refresh", color = EternoNavy, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                KPIStatCard(
                    title = "Prospects",
                    value = discoveredBusinesses.size.toString(),
                    detail = "Discovered accounts",
                    icon = Icons.Default.Search,
                    accent = EternoSkyBlue,
                    modifier = Modifier.weight(1f)
                )
                KPIStatCard(
                    title = "Pipeline",
                    value = formattedPipelineValue,
                    detail = "Active contracts",
                    icon = Icons.Default.AttachMoney,
                    accent = EternoSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                KPIStatCard(
                    title = "Hot Deals",
                    value = topOpportunity?.businessName ?: "No active deal",
                    detail = topOpportunity?.let {
                        CurrencyFormatter.format(it.estimatedValue, CurrencyRates.normalizeFromLabel(selectedCurrency)) + " projected"
                    } ?: "Qualified pipeline",
                    icon = Icons.Default.LocalFireDepartment,
                    accent = EternoWarning,
                    modifier = Modifier.weight(1f)
                )
                KPIStatCard(
                    title = "Follow-ups",
                    value = pendingFollowUpsCount.toString(),
                    detail = "Tasks pending",
                    icon = Icons.Default.Event,
                    accent = EternoNavy,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions Grid
        item {
            SectionHeader(
                title = "Quick Workspaces",
                subtitle = "Jump directly to core sales workflows"
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionTile(
                    title = "Discover New Prospects",
                    description = "Search Google Places & Nova Data Hub for targeted leads",
                    icon = Icons.Default.Radar,
                    accent = EternoSkyBlue,
                    onClick = onNavigateToDiscover
                )
                ActionTile(
                    title = "Manage Sales Pipeline",
                    description = "Track deal stages, revenue values, and closing probabilities",
                    icon = Icons.Default.ViewKanban,
                    accent = EternoSuccess,
                    onClick = onNavigateToOpportunities
                )
                ActionTile(
                    title = "Task Workspace & Follow-ups",
                    description = "$pendingFollowUpsCount upcoming follow-ups scheduled",
                    icon = Icons.Default.CheckCircle,
                    accent = EternoWarning,
                    onClick = onNavigateToFollowUps
                )
            }
        }

        // Today’s Focus Preview
        item {
            PremiumCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color(0xFFFCFEFF),
                borderColor = EternoSkyBlue.copy(alpha = 0.18f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Today’s focus",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
                        )
                        Text(
                            text = "Priority execution signals to keep the pipeline moving forward.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EternoSkyBlue.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = "$pendingFollowUpsCount actions",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = EternoNavy,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    focusItems.ifEmpty {
                        listOf(
                            "No active follow-ups or top prospects are due right now." to onNavigateToDiscover
                        )
                    }.forEach { (label, action) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (label.contains("Follow-up") || label.contains("follow-up")) EternoWarning else if (label.contains("pipeline") || label.contains("Review")) EternoSuccess else EternoSkyBlue)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = action,
                                colors = ButtonDefaults.textButtonColors(contentColor = EternoNavy)
                            ) {
                                Text(
                                    text = when {
                                        label.contains("Follow-up") || label.contains("follow-up") -> "Manage"
                                        label.contains("Review") || label.contains("Assess") -> "Open"
                                        else -> "Review"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    color = EternoNavy
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Discoveries Preview
        if (discoveredBusinesses.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Discoveries",
                    subtitle = "Latest prospect accounts added to database",
                    trailing = {
                        TextButton(onClick = onNavigateToDiscover) {
                            Text("View All", color = EternoSkyBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(discoveredBusinesses.take(5)) { b ->
                        ProspectCard(
                            name = b.name,
                            category = b.industry,
                            rating = b.rating,
                            reviews = b.userRatingsTotal,
                            location = b.city,
                            leadScore = (b.rating * 20).toInt().coerceIn(50, 99),
                            onClick = onNavigateToDiscover,
                            modifier = Modifier.width(260.dp)
                        )
                    }
                }
            }
        }

        // AI Chat entry section
        item {
            AskNovaSection(
                input = askInput,
                onInputChange = { viewModel.onAskNovaInputChanged(it) },
                onSubmit = {
                    if (askInput.isNotBlank()) {
                        viewModel.submitAskNova()
                    } else {
                        onNavigateToAIChat()
                    }
                },
                isThinking = isThinking,
                title = "AI Chat",
                subtitle = "Ask Nova to analyze the pipeline, prioritize outreach, and draft next actions",
                onOpenChat = onNavigateToAIChat
            )
        }

        // AI Insight Stream
        item {
            SectionHeader(
                title = "AI Insight Stream",
                subtitle = "Live Nova recommendations & strategy history"
            )
        }

        if (chatMessages.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No AI insights generated yet",
                    subtitle = "Send a prompt to Nova to synthesize prospect intelligence or generate outreach proposals.",
                    icon = Icons.Default.AutoAwesome,
                    action = {
                        Button(
                            onClick = { viewModel.submitAskNova("Summarize my pipeline priorities and next steps.") },
                            colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Generate AI Summary", fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        } else {
            items(chatMessages.takeLast(6)) { message ->
                ChatMessageBubble(message = message)
            }
        }
    }
}

@Composable
fun AIChatScreen(viewModel: EternoViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsState()
    val input by viewModel.askNovaInput.collectAsState()
    val isThinking by viewModel.isNovaThinking.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF8FBFF), SoftWhiteBackground)))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = EternoNavy),
            border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "AI Chat",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Text(
                    text = "Use the existing Nova AI workflow to review pipeline priorities, follow-ups, and account intelligence.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f))
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            if (chatMessages.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Nova AI is ready",
                        subtitle = "Ask about the pipeline, top prospects, or next actions for the day.",
                        icon = Icons.Default.AutoAwesome,
                        action = {
                            Button(
                                onClick = { viewModel.submitAskNova("Summarize my highest-priority sales opportunities and follow-ups.") },
                                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Start AI Summary", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            } else {
                items(chatMessages.takeLast(20)) { message ->
                    ChatMessageBubble(message = message)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = BorderStroke(1.dp, LightGrayBorder)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { viewModel.onAskNovaInputChanged(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask Nova about prospects, pipeline, or tasks") },
                    singleLine = true,
                    enabled = !isThinking,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.submitAskNova() },
                    enabled = input.isNotBlank() && !isThinking,
                    colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isThinking) "Working..." else "Send")
                }
            }
        }
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessage) {
    val isNova = message.sender == "Nova"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isNova) Arrangement.Start else Arrangement.End
    ) {
        if (isNova) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(EternoNavy),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EternoYellow, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isNova) 4.dp else 16.dp,
                bottomEnd = if (isNova) 16.dp else 4.dp
            ),
            color = if (isNova) PureWhiteSurface else EternoSkyBlue,
            shadowElevation = 1.dp,
            border = if (isNova) BorderStroke(1.dp, LightGrayBorder) else null,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isNova) "Nova (AI Employee)" else "Anthony",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isNova) EternoSkyBlue else Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.text,
                    fontSize = 13.sp,
                    color = if (isNova) DarkGrayText else Color.White,
                    lineHeight = 19.sp
                )
            }
        }
    }
}
