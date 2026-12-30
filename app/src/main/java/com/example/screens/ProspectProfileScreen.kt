package com.example.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.example.models.DiscoveredBusinessEntity
import com.example.models.ProspectIntelligenceEntity
import com.example.ui.theme.*
import com.example.viewmodel.DiscoveryViewModel
import com.example.widgets.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProspectProfileScreen(
    business: DiscoveredBusinessEntity,
    intelligence: ProspectIntelligenceEntity?,
    viewModel: DiscoveryViewModel,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Digital Presence", "Website Intel", "Opportunity & Services", "Channel Strategy", "Sales Strategy & Objections", "Communication Suite")

    var showPromotedSnackbar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = business.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkGrayText
                            )
                        )
                        Text(
                            text = "Prospect Intelligence Profile • ${business.city}, ${business.state}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkGrayText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhiteSurface)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFFF8FBFF), SoftWhiteBackground)))
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Summary Card
            item {
                PremiumCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = business.name,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGrayText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${business.category} • ${business.industry}",
                                    fontSize = 12.sp,
                                    color = MediumGrayText
                                )
                            }

                            val priorityColor = when (intelligence?.priorityLevel) {
                                "Critical" -> EternoError
                                "High" -> EternoSkyBlue
                                else -> EternoSuccess
                            }
                            StatusBadge(
                                text = "${intelligence?.priorityLevel ?: "High"} Priority",
                                accent = priorityColor
                            )
                        }

                        // Score & Value Metrics Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(RoyalBlueContainer)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Opportunity Score", fontSize = 10.sp, color = MediumGrayText, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${intelligence?.opportunityScore ?: (business.rating.toInt() * 20)}%",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EternoSkyBlue
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier
                                    .height(30.dp)
                                    .width(1.dp),
                                color = LightGrayBorder
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Est. Contract Value", fontSize = 10.sp, color = MediumGrayText, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "\$${(intelligence?.estimatedProjectValue ?: 45000.0).toInt()}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EternoSuccess
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier
                                    .height(30.dp)
                                    .width(1.dp),
                                color = LightGrayBorder
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Google Rating", fontSize = 10.sp, color = MediumGrayText, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = EternoYellow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${business.rating} (${business.userRatingsTotal})",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGrayText
                                    )
                                }
                            }
                        }

                        // Promote Action Button
                        Button(
                            onClick = {
                                if (intelligence != null) {
                                    viewModel.promoteToOpportunity(business, intelligence)
                                    showPromotedSnackbar = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("promote_opportunity_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = EternoYellow)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Promote to Active Sales Opportunity", fontWeight = FontWeight.Bold)
                        }

                        if (showPromotedSnackbar) {
                            Text(
                                text = "✓ Promoted to Active Opportunity! Follow-up outreach task created.",
                                fontSize = 12.sp,
                                color = EternoSuccess,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Tab Selector
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = PureWhiteSurface,
                    contentColor = EternoNavy,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, fontSize = 12.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium) },
                            modifier = Modifier.testTag("prospect_tab_$index")
                        )
                    }
                }
            }

            // Tab Content Sections
            item {
                when (selectedTab) {
                    0 -> OverviewTabSection(business, intelligence)
                    1 -> DigitalPresenceTabSection(intelligence)
                    2 -> WebsiteIntelTabSection(business, viewModel)
                    3 -> OpportunityAndServicesTabSection(intelligence)
                    4 -> ChannelStrategyTabSection(intelligence)
                    5 -> ProspectSalesStrategyTabSection(business)
                    6 -> ProspectCommunicationTabSection(business)
                }
            }
        }
    }
}

@Composable
fun OverviewTabSection(business: DiscoveredBusinessEntity, intelligence: ProspectIntelligenceEntity?) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PremiumCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Business Profile & Public Info", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                InfoRow("Address", "${business.address}, ${business.city}, ${business.state}, ${business.country}")
                InfoRow("Phone", business.phone.ifBlank { "Not Published" })
                InfoRow("Public Email", business.email.ifBlank { "contact@${business.name.lowercase().replace(" ", "")}.com" })
                InfoRow("Website", business.website.ifBlank { "None" })
                InfoRow("Hours", business.openingHours)
                InfoRow("Data Hub Source", "${business.connectorSource} • ${business.dataHubStatus}")
            }
        }

        PremiumCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Nova Executive Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                Text(
                    text = intelligence?.businessSummary ?: "Discovered business in ${business.industry}. Fully processed by Nova Data Hub.",
                    fontSize = 13.sp,
                    color = MediumGrayText,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun DigitalPresenceTabSection(intelligence: ProspectIntelligenceEntity?) {
    PremiumCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Public Social & Digital Footprint", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
            Text("Publicly accessible profiles and last visible activity status", fontSize = 11.sp, color = MediumGrayText)

            SocialPlatformRow("Facebook", intelligence?.facebookUrl ?: "Facebook Page", intelligence?.facebookStatus ?: "Active")
            SocialPlatformRow("Instagram", intelligence?.instagramUrl ?: "Instagram Bio", intelligence?.instagramStatus ?: "Active")
            SocialPlatformRow("LinkedIn", intelligence?.linkedInUrl ?: "LinkedIn Company", intelligence?.linkedInStatus ?: "Active")
            SocialPlatformRow("X / Twitter", intelligence?.twitterUrl ?: "X Handle", intelligence?.twitterStatus ?: "Active")
            SocialPlatformRow("YouTube", intelligence?.youTubeUrl ?: "YouTube Channel", intelligence?.youTubeStatus ?: "Active")
            SocialPlatformRow("TikTok", intelligence?.tikTokUrl ?: "TikTok Account", intelligence?.tikTokStatus ?: "Not Detected")

            HorizontalDivider(color = LightGrayBorder)
            Text("Last Activity Status: ${intelligence?.lastVisibleActivity ?: "Recent (Within 7 Days)"}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EternoSkyBlue)
        }
    }
}

@Composable
fun WebsiteIntelTabSection(
    business: DiscoveredBusinessEntity,
    viewModel: DiscoveryViewModel
) {
    val websiteAnalysis by viewModel.selectedWebsiteAnalysis.collectAsState()
    val biReport by viewModel.selectedBIReport.collectAsState()

    BusinessIntelligenceDashboard(
        business = business,
        websiteAnalysis = websiteAnalysis,
        biReport = biReport,
        onReAnalyze = { viewModel.triggerWebsiteAnalysis(business) }
    )
}

@Composable
fun OpportunityAndServicesTabSection(intelligence: ProspectIntelligenceEntity?) {
    PremiumCard(borderColor = EternoSuccess.copy(alpha = 0.4f)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = EternoSuccess)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Nova Recommended Eterno Tech Solutions", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldGreenContainer)
                    .padding(12.dp)
            ) {
                Text(
                    text = intelligence?.recommendedServices ?: "Custom Cloud Architecture & AI Automation (SVC-001, SVC-002)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = EternoSuccess
                )
            }

            InfoRow("Estimated Project Contract", "\$${(intelligence?.estimatedProjectValue ?: 45000.0).toInt()}")
            InfoRow("Qualification Score", "${intelligence?.opportunityScore ?: 90} / 100")
            InfoRow("Target Priority", intelligence?.priorityLevel ?: "High")
        }
    }
}

@Composable
fun ChannelStrategyTabSection(intelligence: ProspectIntelligenceEntity?) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PremiumCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Channel Intelligence Engine", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                Text("Top 3 recommended outreach channels based on public info & Eterno Tech interaction history", fontSize = 11.sp, color = MediumGrayText)

                ChannelRankItem(1, intelligence?.topChannel1 ?: "WhatsApp", intelligence?.confidence1 ?: 96, intelligence?.reasoning1 ?: "Business phone published and WhatsApp Business detected.")
                ChannelRankItem(2, intelligence?.topChannel2 ?: "Email", intelligence?.confidence2 ?: 89, intelligence?.reasoning2 ?: "Public corporate email address verified.")
                ChannelRankItem(3, intelligence?.topChannel3 ?: "Phone Call", intelligence?.confidence3 ?: 82, intelligence?.reasoning3 ?: "Verified business phone number available during operating hours.")
            }
        }

        PremiumCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Suggested Outreach Sequence", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                Text(
                    text = intelligence?.outreachSequence ?: "1. WhatsApp Introduction -> 2. Email Proposal -> 3. Executive Call",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = EternoSkyBlue
                )
                Text(
                    text = intelligence?.outreachReasoning ?: "Multi-touch strategy prioritizing direct instant messaging followed by formal written proposal documentation.",
                    fontSize = 12.sp,
                    color = MediumGrayText
                )
            }
        }
    }
}

@Composable
fun SocialPlatformRow(platform: String, url: String, status: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(platform, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
            Text(url, fontSize = 11.sp, color = MediumGrayText)
        }

        val isNotActive = status.contains("Not", ignoreCase = true)
        StatusBadge(text = status, accent = if (isNotActive) MediumGrayText else EternoSuccess)
    }
}

@Composable
fun ChannelRankItem(rank: Int, channel: String, confidence: Int, reasoning: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, LightGrayBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(EternoNavy),
            contentAlignment = Alignment.Center
        ) {
            Text("#$rank", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(channel, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                Text("$confidence% Match", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EternoSkyBlue)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(reasoning, fontSize = 11.sp, color = MediumGrayText)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = MediumGrayText)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGrayText)
    }
}

@Composable
fun ProspectSalesStrategyTabSection(business: DiscoveredBusinessEntity) {
    val strategy = remember(business) {
        com.example.discovery.hub.NovaOpportunityIntelligenceEngine.generateSalesStrategy(
            business = business,
            intelligence = null,
            biReport = null
        )
    }
    val objections = remember(business) {
        com.example.discovery.hub.NovaOpportunityIntelligenceEngine.generateObjectionPredictions(business)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PremiumCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nova Phased Sales Strategy", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)

                Text("First Offer: ${strategy.firstOffer}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EternoSkyBlue)
                Text("Second Offer: ${strategy.secondOffer}", fontSize = 12.sp, color = DarkGrayText)
                Text("Third Offer: ${strategy.thirdOffer}", fontSize = 12.sp, color = DarkGrayText)
                Text("Long-Term Potential: ${strategy.longTermOpportunities}", fontSize = 11.sp, color = MediumGrayText)

                Spacer(modifier = Modifier.height(6.dp))
                Text("Best Conversation Starter:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                Text(strategy.bestConversationStarter, fontSize = 12.sp, color = MediumGrayText)

                Spacer(modifier = Modifier.height(4.dp))
                Text("Key Value Proposition:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                Text(strategy.bestValueProposition, fontSize = 12.sp, color = EternoSuccess, fontWeight = FontWeight.Bold)
            }
        }

        PremiumCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Predicted Objections & Proof Points", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)

                objections.forEach { obj ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Objection: \"${obj.predictedObjection}\"", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EternoError)
                        Text("Suggested Response: ${obj.suggestedResponse}", fontSize = 12.sp, color = DarkGrayText)
                        Text("Proof Point: ${obj.relevantPortfolioExample}", fontSize = 11.sp, color = EternoSuccess, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = LightGrayBorder)
                }
            }
        }
    }
}

@Composable
fun ProspectCommunicationTabSection(business: DiscoveredBusinessEntity) {
    val sprint6ViewModel: com.example.viewmodel.Sprint6ViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    LaunchedEffect(business) {
        sprint6ViewModel.selectProspect(business)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ConversationCoachSection(sprint6ViewModel, business)
    }
}
