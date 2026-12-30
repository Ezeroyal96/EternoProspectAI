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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.Opportunity
import com.example.ui.theme.*
import com.example.util.AppPreferences
import com.example.util.CurrencyFormatter
import com.example.util.CurrencyRates
import com.example.viewmodel.EternoViewModel
import com.example.widgets.*

@Composable
fun OpportunityScreen(viewModel: EternoViewModel) {
    val context = LocalContext.current
    val selectedCurrency by AppPreferences.selectedCurrency.collectAsState()
    val opportunities by viewModel.opportunities.collectAsState()
    val pipelineValue by viewModel.pipelineValue.collectAsState()

    val formattedPipelineValue = remember(pipelineValue, selectedCurrency) {
        CurrencyFormatter.format(pipelineValue, CurrencyRates.normalizeFromLabel(selectedCurrency))
    }

    var selectedStageFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val stages = listOf("All", "Discovery", "Qualified", "Proposal Sent", "Negotiation", "Closed Won")

    val filteredOpportunities = remember(opportunities, selectedStageFilter) {
        if (selectedStageFilter == "All") opportunities
        else opportunities.filter { it.stage.equals(selectedStageFilter, ignoreCase = true) }
    }

    Scaffold(
        containerColor = SoftWhiteBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = EternoNavy,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_opportunity_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Deal", tint = EternoYellow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Deal", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FBFF))
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pipeline Header Banner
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
                                Text("Sales Pipeline Value", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    formattedPipelineValue,
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            StatusBadge(text = "Kanban Board", accent = EternoSkyBlue)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${opportunities.size} Active Opportunities in Pipeline",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Pipeline Filter Row
            item {
                Column {
                    SectionHeader(
                        title = "Pipeline Stages",
                        subtitle = "Filter deals by stage"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(stages) { stage ->
                            val isSelected = selectedStageFilter == stage
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStageFilter = stage },
                                label = { Text(stage, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EternoNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            if (filteredOpportunities.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No deals in this stage",
                        subtitle = "Your sales pipeline will populate as prospects are qualified and promoted.",
                        icon = Icons.Default.Assessment,
                        action = {
                            Button(
                                onClick = { selectedStageFilter = "All" },
                                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Show All Deals", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            } else {
                items(filteredOpportunities, key = { it.id }) { opportunity ->
                    OpportunityCardItem(
                        opportunity = opportunity,
                        onGenerateProposal = { viewModel.generateQuickProposal(opportunity) },
                        onAdvanceStage = {
                            val nextStage = when (opportunity.stage) {
                                "Discovery" -> "Qualified"
                                "Qualified" -> "Proposal Sent"
                                "Proposal Sent" -> "Negotiation"
                                "Negotiation" -> "Closed Won"
                                else -> "Closed Won"
                            }
                            viewModel.updateOpportunityStage(opportunity.id, nextStage)
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddOpportunityDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, contact, service, valStr, prob ->
                val valNum = valStr.toDoubleOrNull() ?: 25000.0
                val probNum = prob.toIntOrNull() ?: 75
                viewModel.addOpportunity(
                    Opportunity(
                        businessName = name,
                        contactPerson = contact,
                        serviceRequested = service,
                        estimatedValue = valNum,
                        qualificationScore = 85,
                        stage = "Discovery",
                        probability = probNum,
                        nextAction = "Schedule Discovery Call"
                    )
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
fun OpportunityCardItem(
    opportunity: Opportunity,
    onGenerateProposal: () -> Unit,
    onAdvanceStage: () -> Unit = {}
) {
    val context = LocalContext.current

    val stageAccent = when (opportunity.stage) {
        "Closed Won" -> EternoSuccess
        "Negotiation" -> Color(0xFF8B5CF6)
        "Proposal Sent" -> EternoWarning
        "Qualified" -> EternoSkyBlue
        else -> MediumGrayText
    }

    PremiumCard(borderColor = stageAccent.copy(alpha = 0.3f)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = opportunity.businessName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkGrayText
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Contact: ${opportunity.contactPerson}",
                        style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText)
                    )
                }

                Text(
                    text = CurrencyFormatter.format(context, opportunity.estimatedValue),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = EternoSuccess
                    )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalBlueContainer)
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "Requested Service Solution:",
                        fontSize = 10.sp,
                        color = MediumGrayText,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = opportunity.serviceRequested,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EternoNavy
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Win Probability: ${opportunity.probability}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MediumGrayText
                )

                Spacer(modifier = Modifier.width(10.dp))

                LinearProgressIndicator(
                    progress = { opportunity.probability / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape),
                    color = if (opportunity.probability >= 80) EternoSuccess else EternoSkyBlue,
                    trackColor = LightGrayBorder
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(text = "Stage: ${opportunity.stage}", accent = stageAccent)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (opportunity.stage != "Closed Won") {
                        IconButton(
                            onClick = onAdvanceStage,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Advance Stage", tint = EternoSkyBlue)
                        }
                    }

                    Button(
                        onClick = onGenerateProposal,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("generate_proposal_button_${opportunity.id}")
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp), tint = EternoYellow)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Draft Proposal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddOpportunityDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, contact: String, service: String, value: String, prob: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var service by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("25000") }
    var prob by remember { mutableStateOf("75") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Opportunity to Pipeline", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Business Name") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contact Person") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = service, onValueChange = { service = it }, label = { Text("Requested Service") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = value, onValueChange = { value = it }, label = { Text("Estimated Value ($)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = prob, onValueChange = { prob = it }, label = { Text("Win Probability (%)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, contact, service, value, prob) },
                enabled = name.isNotBlank() && contact.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Add Deal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
