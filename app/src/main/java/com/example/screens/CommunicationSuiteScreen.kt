package com.example.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.discovery.hub.NovaCommunicationEngine
import com.example.models.*
import com.example.ui.theme.*
import com.example.viewmodel.DiscoveryViewModel
import com.example.viewmodel.Sprint6ViewModel
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunicationSuiteScreen(
    sprint6ViewModel: Sprint6ViewModel,
    discoveryViewModel: DiscoveryViewModel? = null
) {
    val context = LocalContext.current
    val selectedBusiness by sprint6ViewModel.selectedBusiness.collectAsState()
    val allBusinesses: List<DiscoveredBusinessEntity> by (discoveryViewModel?.discoveredBusinesses?.collectAsState() ?: remember { mutableStateOf(emptyList()) })

    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        "Proposal Agent",
        "Conversation Coach",
        "Smart Reply",
        "Relationship & Health",
        "Meeting Assistant",
        "Proposal Intelligence",
        "Sales Playbooks",
        "Workflow & Gaps"
    )

    var showProspectSelector by remember { mutableStateOf(false) }

    // Auto select first business if none selected
    LaunchedEffect(allBusinesses, selectedBusiness) {
        if (selectedBusiness == null && allBusinesses.isNotEmpty()) {
            sprint6ViewModel.selectProspect(allBusinesses.first())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF8FBFF), SoftWhiteBackground)))
    ) {
        // Top Header Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = EternoNavy,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Nova Communication & Relationship Suite",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "AI Sales Assistant for Anthony | Eterno Tech",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.clickable { showProspectSelector = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Business,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                selectedBusiness?.name ?: "Select Prospect",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Tabs
                ScrollableTabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    edgePadding = 0.dp,
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = activeTab == index,
                            onClick = { activeTab = index },
                            text = {
                                Text(
                                    title,
                                    fontSize = 12.sp,
                                    fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (activeTab == index) Color.White else Color.White.copy(alpha = 0.7f)
                                )
                            }
                        )
                    }
                }
            }
        }

        // Active Tab Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            when (activeTab) {
                0 -> ProposalAgentSection(sprint6ViewModel, selectedBusiness)
                1 -> ConversationCoachSection(sprint6ViewModel, selectedBusiness)
                2 -> SmartReplySection(sprint6ViewModel, selectedBusiness)
                3 -> RelationshipHealthSection(sprint6ViewModel, selectedBusiness)
                4 -> MeetingAssistantSection(sprint6ViewModel, selectedBusiness)
                5 -> FullProposalIntelligenceSection(sprint6ViewModel, selectedBusiness)
                6 -> SalesPlaybooksSection(sprint6ViewModel)
                7 -> WorkflowAndGapsSection(sprint6ViewModel, selectedBusiness)
            }
        }
    }

    // Prospect Selector Dialog
    if (showProspectSelector) {
        AlertDialog(
            onDismissRequest = { showProspectSelector = false },
            title = { Text("Select Active Prospect", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(allBusinesses) { biz ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    sprint6ViewModel.selectProspect(biz)
                                    showProspectSelector = false
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedBusiness?.placeId == biz.placeId) SoftWhiteBackground else PureWhiteSurface,
                            border = BorderStroke(1.dp, CardBorderGray)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Store, contentDescription = null, tint = RoyalBluePrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(biz.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(biz.industry.ifBlank { "Local Business" }, fontSize = 11.sp, color = MediumGrayText)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProspectSelector = false }) {
                    Text("Close")
                }
            }
        )
    }
}

// ==========================================
// 1. PROPOSAL AGENT TAB
// ==========================================
@Composable
fun ProposalAgentSection(viewModel: Sprint6ViewModel, business: DiscoveredBusinessEntity?) {
    val context = LocalContext.current
    val drafts by viewModel.selectedProspectDrafts.collectAsState()

    var draftType by remember { mutableStateOf("WhatsApp") }
    var recipientName by remember { mutableStateOf("Decision Maker") }

    if (business == null) {
        EmptyProspectState("Please select a prospect to generate communication drafts.")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Proposal Agent — AI Draft Generator", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                    Text("Generates personalized messaging using Nova Core & Opportunity Intelligence for Anthony's review.", fontSize = 11.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = recipientName,
                        onValueChange = { recipientName = it },
                        label = { Text("Recipient Name / Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Communication Format & Channel:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(6.dp))

                    val types = listOf("WhatsApp", "Email", "Proposal Brief", "Quotation Draft", "Meeting Invitation", "Thank You", "Follow-up")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(types) { t ->
                            FilterChip(
                                selected = draftType == t,
                                onClick = { draftType = t },
                                label = { Text(t, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBluePrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            viewModel.generateDraft(draftType, recipientName)
                            Toast.makeText(context, "Generated $draftType draft for Anthony's review!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate AI Draft for Review")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Drafts for ${business.name} (${drafts.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
            }
        }

        items(drafts) { draft ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = RoyalBlueLight.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "${draft.draftType} (${draft.channel})",
                                color = RoyalBlueLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Text("Status: ${draft.status}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = EmeraldGreenSecondary)
                    }

                    if (draft.subject.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Subject: ${draft.subject}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SoftWhiteBackground,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            draft.body,
                            fontSize = 12.sp,
                            color = DarkGrayText,
                            modifier = Modifier.padding(12.dp),
                            lineHeight = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Draft Message", draft.body)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Copied to clipboard for Anthony!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy Draft", fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                viewModel.updateDraft(draft.copy(status = "Approved"))
                                Toast.makeText(context, "Draft Approved by Anthony!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenSecondary),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Approve Draft", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. CONVERSATION COACH TAB
// ==========================================
@Composable
fun ConversationCoachSection(viewModel: Sprint6ViewModel, business: DiscoveredBusinessEntity?) {
    val session by viewModel.latestCoachSession.collectAsState()

    if (business == null) {
        EmptyProspectState("Please select a prospect to view Conversation Coach prep.")
        return
    }

    if (session == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = RoyalBluePrimary)
        }
        return
    }

    val questions = remember(session) {
        try { JSONArray(session?.discoveryQuestionsJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }
    val points = remember(session) {
        try { JSONArray(session?.keyTalkingPointsJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }
    val services = remember(session) {
        try { JSONArray(session?.recommendedServicesJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }
    val objections = remember(session) {
        try {
            val arr = JSONArray(session?.likelyObjectionsJson ?: "[]")
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                ObjectionResponsePair(
                    objection = obj.getString("objection"),
                    suggestedResponse = obj.getString("suggestedResponse"),
                    proofPoint = obj.optString("proofPoint", "")
                )
            }
        } catch (e: Exception) { emptyList() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Conversation Coach — Pre-Interaction Prep", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                        Surface(color = RoyalBlueLight.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                            Text("Confidence: ${session?.confidenceScore}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlueLight, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Executive Prospect Summary:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    Text(session?.executiveSummary ?: "", fontSize = 12.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Conversation Objective:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    Text(session?.conversationObjective ?: "", fontSize = 12.sp, color = RoyalBlueLight, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Suggested Conversation Opening", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("\"${session?.suggestedOpening}\"", fontSize = 12.sp, color = DarkGrayText, fontWeight = FontWeight.Medium)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Key Discovery Questions to Ask", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(8.dp))
                    questions.forEachIndexed { idx, q ->
                        Row(modifier = Modifier.padding(vertical = 3.dp)) {
                            Text("${idx + 1}. ", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalBluePrimary)
                            Text(q, fontSize = 12.sp, color = DarkGrayText)
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Likely Objections & Recommended Responses", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(10.dp))
                    objections.forEach { pair ->
                        Text("Objection: \"${pair.objection}\"", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        Text("Suggested Response: ${pair.suggestedResponse}", fontSize = 11.sp, color = DarkGrayText)
                        if (pair.proofPoint.isNotBlank()) {
                            Text("Proof Point: ${pair.proofPoint}", fontSize = 11.sp, color = EmeraldGreenSecondary, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Closing & Follow-up Objectives", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Closing Suggestion: ${session?.closingSuggestions}", fontSize = 12.sp, color = DarkGrayText)
                    Text("Follow-Up Objective: ${session?.followUpObjective}", fontSize = 12.sp, color = EmeraldGreenSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ==========================================
// 3. SMART REPLY TAB
// ==========================================
@Composable
fun SmartReplySection(viewModel: Sprint6ViewModel, business: DiscoveredBusinessEntity?) {
    val context = LocalContext.current
    val replies by viewModel.selectedProspectSmartReplies.collectAsState()

    var receivedMessage by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Pricing") }

    if (business == null) {
        EmptyProspectState("Please select a prospect to generate smart replies.")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Smart Reply Assistant", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                    Text("Paste an inbound client message from WhatsApp or Email for Nova to generate 3 alternative replies.", fontSize = 11.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = receivedMessage,
                        onValueChange = { receivedMessage = it },
                        label = { Text("Inbound Received Message") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val categories = listOf("Pricing", "Enquiry", "Objection", "Appointment", "Proposal Request", "Negotiation", "General")
                    Text("Message Category:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (receivedMessage.isBlank()) {
                                Toast.makeText(context, "Please enter a received message first.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.generateSmartReply(receivedMessage, category)
                            Toast.makeText(context, "Generated 3 smart reply options!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Generate Smart Replies")
                    }
                }
            }
        }

        items(replies) { reply ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Inbound (${reply.messageCategory}): \"${reply.receivedMessage}\"", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MediumGrayText)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Primary Recommended Reply:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalBlueLight)
                    Text(reply.primarySuggestedReply, fontSize = 12.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Tone Explanation: ${reply.toneExplanation}", fontSize = 11.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = CardBorderGray)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Alternative Tonal Variations:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)

                    Text("1. Friendly Version:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreenSecondary)
                    Text(reply.friendlyReply, fontSize = 11.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("2. Professional Version:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBluePrimary)
                    Text(reply.professionalReply, fontSize = 11.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("3. Consultative Version:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = WarningAmber)
                    Text(reply.consultativeReply, fontSize = 11.sp, color = DarkGrayText)
                }
            }
        }
    }
}

// ==========================================
// 4. RELATIONSHIP & HEALTH TAB
// ==========================================
@Composable
fun RelationshipHealthSection(viewModel: Sprint6ViewModel, business: DiscoveredBusinessEntity?) {
    val context = LocalContext.current
    val health by viewModel.relationshipHealth.collectAsState()
    val timeline by viewModel.selectedProspectTimeline.collectAsState()

    var showAddLogDialog by remember { mutableStateOf(false) }

    if (business == null) {
        EmptyProspectState("Please select a prospect to view Relationship Health & Timeline.")
        return
    }

    val evidence = remember(health) {
        try { JSONArray(health?.evidenceJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }
    val improvements = remember(health) {
        try { JSONArray(health?.suggestedImprovementsJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Relationship Health Engine", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                            Text(health?.engagementLevel ?: "Active Prospect", fontSize = 12.sp, color = EmeraldGreenSecondary, fontWeight = FontWeight.SemiBold)
                        }

                        Surface(
                            color = if ((health?.healthScore ?: 0) >= 80) EmeraldGreenSecondary else WarningAmber,
                            shape = CircleShape
                        ) {
                            Text(
                                "${health?.healthScore ?: 80}/100",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HealthMetricBadge("Frequency", health?.communicationFrequency ?: "Active")
                        HealthMetricBadge("Response Rate", "${health?.responseRatePercentage ?: 85}%")
                        HealthMetricBadge("Meetings", "${health?.meetingCount ?: 1}")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Evidence & Key Observations:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    evidence.forEach { ev ->
                        Text("• $ev", fontSize = 11.sp, color = MediumGrayText)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Suggested Health Improvements:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    improvements.forEach { imp ->
                        Text("• $imp", fontSize = 11.sp, color = RoyalBlueLight, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Relationship Timeline Stream", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                Button(
                    onClick = { showAddLogDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log Activity", fontSize = 11.sp)
                }
            }
        }

        items(timeline) { rec ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EventNote, contentDescription = null, tint = RoyalBluePrimary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${rec.eventType}: ${rec.title}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                        Text(rec.summary, fontSize = 11.sp, color = MediumGrayText)
                    }
                    Text(rec.salesStage, fontSize = 10.sp, color = RoyalBlueLight, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showAddLogDialog) {
        var logType by remember { mutableStateOf("Call") }
        var logTitle by remember { mutableStateOf("") }
        var logSummary by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddLogDialog = false },
            title = { Text("Log Activity for ${business.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = logTitle,
                        onValueChange = { logTitle = it },
                        label = { Text("Activity Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = logSummary,
                        onValueChange = { logSummary = it },
                        label = { Text("Summary Notes") },
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addTimelineRecord(logType, logTitle, logSummary)
                    showAddLogDialog = false
                }) {
                    Text("Save Activity")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLogDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ==========================================
// 5. MEETING ASSISTANT TAB
// ==========================================
@Composable
fun MeetingAssistantSection(viewModel: Sprint6ViewModel, business: DiscoveredBusinessEntity?) {
    val brief by viewModel.latestMeetingBrief.collectAsState()

    if (business == null) {
        EmptyProspectState("Please select a prospect to view Meeting Assistant prep.")
        return
    }

    if (brief == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = RoyalBluePrimary)
        }
        return
    }

    val agenda = remember(brief) {
        try { JSONArray(brief?.recommendedAgendaJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }
    val questions = remember(brief) {
        try { JSONArray(brief?.questionsToAskJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }
    val checklist = remember(brief) {
        try { JSONArray(brief?.followUpChecklistJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Meeting Assistant Brief — ${brief?.meetingTitle}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Business Summary:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    Text(brief?.businessSummary ?: "", fontSize = 12.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Recent Website Changes:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    Text(brief?.recentWebsiteChanges ?: "", fontSize = 12.sp, color = RoyalBlueLight)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Recommended Meeting Agenda", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(6.dp))
                    agenda.forEach { item ->
                        Text("• $item", fontSize = 12.sp, color = DarkGrayText)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Questions Anthony Should Ask", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(6.dp))
                    questions.forEach { q ->
                        Text("? $q", fontSize = 12.sp, color = RoyalBluePrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Post-Meeting Follow-Up Checklist", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(6.dp))
                    checklist.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGreenSecondary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(item, fontSize = 12.sp, color = DarkGrayText)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. PROPOSAL INTELLIGENCE TAB
// ==========================================
@Composable
fun FullProposalIntelligenceSection(viewModel: Sprint6ViewModel, business: DiscoveredBusinessEntity?) {
    val context = LocalContext.current
    val proposal by viewModel.latestFullProposal.collectAsState()

    if (business == null) {
        EmptyProspectState("Please select a prospect to view Proposal Intelligence.")
        return
    }

    if (proposal == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = RoyalBluePrimary)
        }
        return
    }

    val deliverables = remember(proposal) {
        try { JSONArray(proposal?.deliverablesJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }
    val benefits = remember(proposal) {
        try { JSONArray(proposal?.benefitsJson ?: "[]").run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(proposal?.proposalTitle ?: "Proposal", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                        Surface(color = RoyalBlueLight.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                            Text("Status: ${proposal?.status}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlueLight, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Executive Summary:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    Text(proposal?.executiveSummary ?: "", fontSize = 12.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Recommended Solution:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    Text(proposal?.recommendedSolution ?: "", fontSize = 12.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Scope of Work:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    Text(proposal?.scopeOfWork ?: "", fontSize = 12.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Key Deliverables:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    deliverables.forEach { del ->
                        Text("• $del", fontSize = 11.sp, color = EmeraldGreenSecondary, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Investment:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                        Text("$${proposal?.totalInvestmentAmount ?: 0.0} ${proposal?.currency}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalBluePrimary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Terms & Conditions (Nova Core):", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DarkGrayText)
                    Text(proposal?.termsAndConditions ?: "", fontSize = 11.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Full Proposal", "${proposal?.proposalTitle}\n\n${proposal?.executiveSummary}\n\nInvestment: $${proposal?.totalInvestmentAmount}")
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Full Proposal copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export / Share Formal Proposal")
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. SALES PLAYBOOKS TAB
// ==========================================
@Composable
fun SalesPlaybooksSection(viewModel: Sprint6ViewModel) {
    val playbooks by viewModel.allPlaybooks.collectAsState()
    var selectedPlaybook by remember { mutableStateOf<IndustryPlaybookConfigEntity?>(null) }

    LaunchedEffect(playbooks) {
        if (selectedPlaybook == null && playbooks.isNotEmpty()) {
            selectedPlaybook = playbooks.first()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Industry Sales Playbooks (${playbooks.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
            Text("Configurable sales execution sequences for specific vertical industries.", fontSize = 11.sp, color = MediumGrayText)

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(playbooks) { pb ->
                    FilterChip(
                        selected = selectedPlaybook?.industryKey == pb.industryKey,
                        onClick = { selectedPlaybook = pb },
                        label = { Text(pb.industryName, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBluePrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        selectedPlaybook?.let { pb ->
            val research = try { JSONArray(pb.researchSequenceJson).run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
            val questions = try { JSONArray(pb.discoveryQuestionsJson).run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
            val services = try { JSONArray(pb.recommendedServicesJson).run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }
            val comm = try { JSONArray(pb.communicationSequenceJson).run { List(length()) { getString(it) } } } catch (e: Exception) { emptyList() }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                    border = BorderStroke(1.dp, CardBorderGray)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(pb.industryName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalBluePrimary)
                        Text(pb.description, fontSize = 12.sp, color = MediumGrayText)

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("1. Pre-Contact Research Sequence:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                        research.forEach { item -> Text("• $item", fontSize = 11.sp, color = DarkGrayText) }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("2. Core Discovery Questions:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                        questions.forEach { item -> Text("? $item", fontSize = 11.sp, color = RoyalBlueLight) }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("3. Recommended Nova Core Services:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                        services.forEach { item -> Text("✓ $item", fontSize = 11.sp, color = EmeraldGreenSecondary, fontWeight = FontWeight.SemiBold) }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("4. Communication Sequence:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                        comm.forEach { item -> Text("→ $item", fontSize = 11.sp, color = DarkGrayText) }
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. WORKFLOW & KNOWLEDGE GAPS TAB
// ==========================================
@Composable
fun WorkflowAndGapsSection(viewModel: Sprint6ViewModel, business: DiscoveredBusinessEntity?) {
    val context = LocalContext.current
    val latestStage by viewModel.latestWorkflowStage.collectAsState()
    val gaps by viewModel.openKnowledgeGaps.collectAsState()

    var showStageDialog by remember { mutableStateOf(false) }

    if (business == null) {
        EmptyProspectState("Please select a prospect to view Workflow Pipeline & Knowledge Gaps.")
        return
    }

    val currentStageName = latestStage?.currentStage ?: "Discover Prospect"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("12-Stage Sales Workflow Tracker", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                            Text("Active Stage: $currentStageName", fontSize = 12.sp, color = RoyalBlueLight, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showStageDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Move Stage", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pipeline Visual Stepper
                    val stages = NovaCommunicationEngine.WorkflowEngine.STAGES
                    val currentIdx = stages.indexOf(currentStageName).coerceAtLeast(0)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(stages.size) { idx ->
                            val stName = stages[idx]
                            val isPassed = idx <= currentIdx
                            Surface(
                                color = if (isPassed) RoyalBluePrimary else SoftWhiteBackground,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    stName,
                                    color = if (isPassed) Color.White else MediumGrayText,
                                    fontSize = 10.sp,
                                    fontWeight = if (isPassed) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Knowledge Gap Detector (${gaps.size} Open Gaps)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
            Text("Missing prospect information identified by Nova before generating client recommendations.", fontSize = 11.sp, color = MediumGrayText)
        }

        items(gaps) { gap ->
            val gapQuestions = remember(gap) {
                try {
                    val arr = JSONArray(gap.suggestedQuestionsJson)
                    List(arr.length()) { arr.getString(it) }
                } catch (e: Exception) {
                    emptyList()
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = BorderStroke(1.dp, CardBorderGray)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(gap.gapCategory, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFDC2626))
                        Text("Impact: ${gap.impactScore}%", fontSize = 10.sp, color = WarningAmber, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(gap.gapDescription, fontSize = 11.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Suggested Questions to Ask:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBluePrimary)
                    gapQuestions.forEach { q ->
                        Text("? $q", fontSize = 11.sp, color = DarkGrayText)
                    }
                }
            }
        }
    }

    if (showStageDialog) {
        var newStage by remember { mutableStateOf(currentStageName) }
        var reason by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showStageDialog = false },
            title = { Text("Move Sales Workflow Stage") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Target Stage:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    NovaCommunicationEngine.WorkflowEngine.STAGES.forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { newStage = st }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = newStage == st, onClick = { newStage = st })
                            Text(st, fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Transition Reason") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.transitionWorkflowStage(newStage, reason.ifBlank { "Manual stage update by Anthony." })
                    showStageDialog = false
                }) {
                    Text("Confirm Transition")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStageDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ==========================================
// UTILITY COMPOSABLES
// ==========================================
@Composable
fun EmptyProspectState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.PersonSearch, contentDescription = null, tint = RoyalBluePrimary, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(message, textAlign = TextAlign.Center, color = MediumGrayText, fontSize = 13.sp)
        }
    }
}

@Composable
fun HealthMetricBadge(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(SoftWhiteBackground, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 10.sp, color = MediumGrayText)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
    }
}
