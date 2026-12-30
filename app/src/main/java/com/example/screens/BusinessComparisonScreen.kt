package com.example.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.models.BusinessComparisonItem
import com.example.ui.theme.*
import com.example.viewmodel.DiscoveryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessComparisonScreen(
    viewModel: DiscoveryViewModel,
    onBack: () -> Unit
) {
    val comparisonItems by viewModel.comparisonItems.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Business Intelligence Comparison",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkGrayText
                            )
                        )
                        Text(
                            text = "Comparing ${comparisonItems.size} Selected Businesses Side-by-Side",
                            style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkGrayText)
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.clearComparison() },
                        modifier = Modifier.testTag("clear_comparison_button")
                    ) {
                        Text("Clear All", color = AlertRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhiteSurface)
            )
        }
    ) { innerPadding ->
        if (comparisonItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFFF8FBFF)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.CompareArrows,
                        contentDescription = null,
                        tint = MediumGrayText,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No Businesses Selected for Comparison",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Go to the Discover tab and check 'Compare' on 2 or more businesses to compare their Website Health, Tech Stack, and Opportunity Scores side-by-side.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MediumGrayText)
                    )
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight)
                    ) {
                        Text("Back to Business Discovery")
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFFF8FBFF))
            ) {
                val scrollState = rememberScrollState()

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(scrollState)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    comparisonItems.forEach { item ->
                        ComparisonCard(
                            item = item,
                            onPromote = {
                                item.intelligence?.let { intel ->
                                    viewModel.promoteToOpportunity(item.business, intel)
                                }
                            },
                            onSelectForProfile = {
                                viewModel.selectProspectForProfile(item.business)
                                onBack()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonCard(
    item: BusinessComparisonItem,
    onPromote: () -> Unit,
    onSelectForProfile: () -> Unit
) {
    val b = item.business
    val bi = item.biReport
    val web = item.websiteAnalysis

    Card(
        modifier = Modifier
            .width(300.dp)
            .fillMaxHeight(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, CardBorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Text(
                text = b.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText),
                maxLines = 1
            )
            Text(
                text = "${b.city}, ${b.state} • ${b.industry}",
                style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText)
            )

            Divider(color = CardBorderGray.copy(alpha = 0.5f))

            // Overall Health Meter
            val health = bi?.overallHealthScore ?: 60
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Overall Health", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when {
                        health >= 80 -> SuccessGreenContainer
                        health >= 65 -> WarningOrangeContainer
                        else -> AlertRedContainer
                    }
                ) {
                    Text(
                        text = "$health/100",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = when {
                                health >= 80 -> SuccessGreen
                                health >= 65 -> WarningOrange
                                else -> AlertRed
                            }
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Comparison Metrics
            ComparisonRow(label = "Google Rating", value = "${b.rating} ⭐ (${b.userRatingsTotal} reviews)")
            ComparisonRow(label = "Website SSL", value = if (web?.hasSsl == true) "Secure (HTTPS)" else "No SSL / Insecure")
            ComparisonRow(label = "Mobile Friendly", value = if (web?.isMobileResponsive == true) "Responsive Layout" else "Non-responsive")
            ComparisonRow(label = "Page Speed", value = "${web?.loadTimeMs ?: 0} ms")
            ComparisonRow(label = "Lead Intake Bot", value = if (web?.aiChatbotDetected == true) "AI Bot Active" else "No AI Chatbot")
            ComparisonRow(label = "Online Booking", value = if (web?.hasBookingForms == true) "Booking Active" else "Form Only")

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SoftWhiteBackground,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Primary Recommended Service",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = RoyalBlueLight)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.intelligence?.recommendedServices ?: "Custom Cloud & AI Modernization",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = DarkGrayText)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onSelectForProfile,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight),
                modifier = Modifier.fillMaxWidth().testTag("view_full_report_button")
            ) {
                Text("View Full BI Report")
            }

            OutlinedButton(
                onClick = onPromote,
                modifier = Modifier.fillMaxWidth().testTag("promote_button")
            ) {
                Text("Promote to Opportunity")
            }
        }
    }
}

@Composable
private fun ComparisonRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText))
        Text(text = value, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DarkGrayText))
    }
}
