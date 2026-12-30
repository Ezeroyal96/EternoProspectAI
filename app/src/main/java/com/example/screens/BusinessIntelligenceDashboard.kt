package com.example.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.*
import com.example.ui.theme.*
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessIntelligenceDashboard(
    business: DiscoveredBusinessEntity,
    websiteAnalysis: WebsiteAnalysisEntity?,
    biReport: BusinessIntelligenceReportEntity?,
    onReAnalyze: () -> Unit
) {
    if (websiteAnalysis == null || biReport == null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = RoyalBlueLight)
                Text(
                    text = "Nova Website Inspection & BI Engine Running...",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Evaluating SSL, Mobile Responsiveness, Load Speed, Lead Forms, AI Chatbot presence, and Nova Core Service Recommendations.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MediumGrayText)
                )
                Button(
                    onClick = onReAnalyze,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight),
                    modifier = Modifier.testTag("run_analysis_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Trigger Deep Inspection")
                }
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // 1. Executive Summary & Overall Health Gauge
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Business Health & Digital Report",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkGrayText
                            )
                        )
                        Text(
                            text = "${biReport.businessName} • ${biReport.industry}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText)
                        )
                    }

                    // Priority Badge
                    val priorityBg = when (biReport.priorityLevel) {
                        "Critical" -> AlertRedContainer
                        "High" -> WarningOrangeContainer
                        else -> SoftBlueContainer
                    }
                    val priorityTxt = when (biReport.priorityLevel) {
                        "Critical" -> AlertRed
                        "High" -> WarningOrange
                        else -> RoyalBlueLight
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = priorityBg,
                        modifier = Modifier.testTag("priority_badge")
                    ) {
                        Text(
                            text = "${biReport.priorityLevel} Priority",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = priorityTxt
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Divider(color = CardBorderGray.copy(alpha = 0.5f))

                // Overall Health Score Gauge Visual
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Score Meter
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    biReport.overallHealthScore >= 80 -> SuccessGreenContainer
                                    biReport.overallHealthScore >= 65 -> WarningOrangeContainer
                                    else -> AlertRedContainer
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${biReport.overallHealthScore}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        biReport.overallHealthScore >= 80 -> SuccessGreen
                                        biReport.overallHealthScore >= 65 -> WarningOrange
                                        else -> AlertRed
                                    }
                                )
                            )
                            Text(
                                text = "/100",
                                style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Overall Health Score",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = biReport.overallHealthReasoning,
                            style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText)
                        )
                    }
                }

                // Executive Summary Text
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftWhiteBackground
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Assessment,
                                contentDescription = null,
                                tint = RoyalBlueLight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Executive Summary",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGrayText
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = biReport.executiveSummary,
                            style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText)
                        )
                    }
                }
            }
        }

        // 2. Anthony's AI Sales Cheatsheet
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SoftBlueContainer.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, RoyalBlueLight.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = RoyalBlueLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Anthony's AI Sales Cheatsheet",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlueLight
                        )
                    )
                }

                Divider(color = RoyalBlueLight.copy(alpha = 0.2f))

                CheatsheetItem(
                    label = "Conversation Opener",
                    value = biReport.bestConversationStarter,
                    icon = Icons.Default.Chat
                )

                CheatsheetItem(
                    label = "First Service To Pitch",
                    value = biReport.firstServiceToIntroduce,
                    icon = Icons.Default.Build
                )

                CheatsheetItem(
                    label = "Follow-up Angle",
                    value = biReport.suggestedFollowUpAngle,
                    icon = Icons.Default.Schedule
                )

                CheatsheetItem(
                    label = "Key Value Proposition",
                    value = biReport.keyValueProposition,
                    icon = Icons.Default.Star
                )
            }
        }

        // 3. Transparent Business Health Scores Breakdown
        Text(
            text = "Detailed Health Score Breakdowns",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = DarkGrayText
            )
        )

        HealthScoreCard(
            title = "Website Technical Health",
            score = biReport.websiteHealthScore,
            reasoning = biReport.websiteHealthReasoning,
            factors = listOf("HTTPS SSL Status", "Mobile Responsiveness", "Load Performance Speed", "Navigation Structure"),
            improvements = listOf("Upgrade hosting to cloud edge CDN", "Optimize landing page image assets")
        )

        HealthScoreCard(
            title = "Digital Presence & Reputation",
            score = biReport.digitalPresenceScore,
            reasoning = biReport.digitalPresenceReasoning,
            factors = listOf("Google Maps Star Rating (${business.rating})", "Social Profiles Count", "Recent Activity"),
            improvements = listOf("Claim missing directory profiles", "Publish weekly updates on LinkedIn & Meta")
        )

        HealthScoreCard(
            title = "Customer Engagement & Intake",
            score = biReport.customerEngagementScore,
            reasoning = biReport.customerEngagementReasoning,
            factors = listOf("AI Chatbot Presence", "Online Booking Capabilities", "Interactive Lead Forms"),
            improvements = listOf("Deploy Eterno Tech 24/7 AI Intake Chatbot", "Enable direct appointment booking")
        )

        HealthScoreCard(
            title = "Marketing & Lead Readiness",
            score = biReport.marketingReadinessScore,
            reasoning = biReport.marketingReadinessReasoning,
            factors = listOf("SEO Title & Meta Tags", "Social Media Backlinks", "Blog Activity"),
            improvements = listOf("Revive corporate blog with monthly AI articles", "Optimize meta tags for local SEO")
        )

        HealthScoreCard(
            title = "Technology & Cloud Adoption",
            score = biReport.techAdoptionScore,
            reasoning = biReport.techAdoptionReasoning,
            factors = listOf("Detected Tech Stack", "Modern Microservices Architecture"),
            improvements = listOf("Migrate legacy web CMS to high-performance cloud stack")
        )

        HealthScoreCard(
            title = "Sales & Workflow Automation Readiness",
            score = biReport.automationReadinessScore,
            reasoning = biReport.automationReadinessReasoning,
            factors = listOf("Manual Form Processing", "Document Intake Complexity"),
            improvements = listOf("Automate client document intake via Eterno AI workflow engine")
        )

        // 4. Technical Website Inspection Metrics
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Technical Website Indicators (18 Parameters)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Divider(color = CardBorderGray.copy(alpha = 0.5f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricChip(label = "Domain Status", value = websiteAnalysis.domainStatus, isGood = websiteAnalysis.isAvailable)
                    MetricChip(label = "HTTPS / SSL", value = if (websiteAnalysis.hasSsl) "Valid SSL" else "No SSL", isGood = websiteAnalysis.hasSsl)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricChip(label = "Mobile Friendly", value = if (websiteAnalysis.isMobileResponsive) "Responsive" else "Non-responsive", isGood = websiteAnalysis.isMobileResponsive)
                    MetricChip(label = "Load Time", value = "${websiteAnalysis.loadTimeMs} ms", isGood = websiteAnalysis.loadTimeMs < 1500)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricChip(label = "CTA Visibility", value = websiteAnalysis.ctaVisibility, isGood = websiteAnalysis.ctaVisibility.contains("High"))
                    MetricChip(label = "Lead Contact Forms", value = if (websiteAnalysis.hasContactForms) "Present" else "Missing", isGood = websiteAnalysis.hasContactForms)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricChip(label = "AI Chatbot", value = if (websiteAnalysis.aiChatbotDetected) "Detected" else "Not Present", isGood = websiteAnalysis.aiChatbotDetected)
                    MetricChip(label = "Online Booking", value = if (websiteAnalysis.hasBookingForms) "Active" else "None", isGood = websiteAnalysis.hasBookingForms)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SoftWhiteBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Detected Public Tech Stack",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = MediumGrayText)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = websiteAnalysis.detectedTechStack,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = DarkGrayText)
                        )
                    }
                }
            }
        }

        // 5. Recommended Eterno Tech Services
        Text(
            text = "Eterno Tech Service Recommendations",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = DarkGrayText
            )
        )

        val recommendedList = parseRecommendedServices(biReport.recommendedServicesJson)
        if (recommendedList.isEmpty()) {
            Text(
                text = "No custom services matched.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MediumGrayText)
            )
        } else {
            recommendedList.forEach { rec ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                    border = BorderStroke(1.dp, CardBorderGray)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rec.serviceName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlueLight
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = RoyalBlueContainer
                            ) {
                                Text(
                                    text = "${rec.confidenceScore}% Confidence",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalBlueLight
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Divider(color = CardBorderGray.copy(alpha = 0.5f))

                        Text(
                            text = "Problem Observed: ${rec.problemObserved}",
                            style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText)
                        )
                        Text(
                            text = "Expected Benefit: ${rec.expectedBenefit}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = SuccessGreen
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthScoreCard(
    title: String,
    score: Int,
    reasoning: String,
    factors: List<String>,
    improvements: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, CardBorderGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = reasoning,
                        style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText),
                        maxLines = if (expanded) 10 else 2
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Score Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        score >= 80 -> SuccessGreenContainer
                        score >= 65 -> WarningOrangeContainer
                        else -> AlertRedContainer
                    }
                ) {
                    Text(
                        text = "$score/100",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = when {
                                score >= 80 -> SuccessGreen
                                score >= 65 -> WarningOrange
                                else -> AlertRed
                            }
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand"
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Divider(color = CardBorderGray.copy(alpha = 0.5f))

                    Text(
                        text = "Contributing Factors:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
                    )
                    factors.forEach { f ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = f, style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText))
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Recommended Improvements:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
                    )
                    improvements.forEach { imp ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = RoyalBlueLight, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = imp, style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheatsheetItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = RoyalBlueLight, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = RoyalBlueLight)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText)
            )
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String, isGood: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isGood) SuccessGreenContainer else AlertRedContainer,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (isGood) Icons.Default.Check else Icons.Default.Warning,
                contentDescription = null,
                tint = if (isGood) SuccessGreen else AlertRed,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText, fontSize = 10.sp))
                Text(text = value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = if (isGood) SuccessGreen else AlertRed))
            }
        }
    }
}

private fun parseRecommendedServices(json: String): List<DetailedServiceRecommendation> {
    if (json.isBlank() || json == "[]") return emptyList()
    val list = mutableListOf<DetailedServiceRecommendation>()
    try {
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                DetailedServiceRecommendation(
                    serviceName = obj.optString("serviceName", "Cloud & AI Service"),
                    confidenceScore = obj.optInt("confidenceScore", 85),
                    whyRecommended = obj.optString("whyRecommended", ""),
                    problemObserved = obj.optString("problemObserved", ""),
                    expectedBenefit = obj.optString("expectedBenefit", ""),
                    opportunityLevel = obj.optString("opportunityLevel", "High")
                )
            )
        }
    } catch (e: Exception) {
        // Fallback
    }
    return list
}
