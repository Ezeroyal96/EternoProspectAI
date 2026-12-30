package com.example.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.AppPreferences
import com.example.util.PreferenceKeys
import com.example.viewmodel.EternoViewModel
import com.example.viewmodel.NovaCoreViewModel
import androidx.compose.ui.platform.LocalContext
import com.example.services.BackupRestoreManager
import com.example.services.BackupResult
import com.example.services.DataIntegrityAudit
import com.example.widgets.ReleaseReadinessWidget
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
private fun PreferenceOptionRow(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    unselectedColor: Color,
    selectedIconTint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) selectedColor else unselectedColor
        )
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selected",
                tint = selectedIconTint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ModulesScreen(
    viewModel: EternoViewModel,
    novaCoreViewModel: NovaCoreViewModel? = null,
    onNavigateToNovaCore: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val backupManager = remember { BackupRestoreManager(context) }

    val memories by viewModel.memories.collectAsState()
    val proposals by viewModel.proposals.collectAsState()

    var activeSubModule by remember { mutableStateOf<String?>(null) }
    var backupStatusMsg by remember { mutableStateOf<String?>(null) }
    var exportPreviewText by remember { mutableStateOf<String?>(null) }
    var exportTitle by remember { mutableStateOf("") }

    val activeLanguage by AppPreferences.selectedLanguage.collectAsState()
    var isLangDropdownOpen by remember { mutableStateOf(false) }

    val activeCurrency by AppPreferences.selectedCurrency.collectAsState()
    var isCurrencyDropdownOpen by remember { mutableStateOf(false) }

    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }

    val moduleItems = remember {
        listOf(
            ModuleCardData("Nova Mission Control & Operations Center", "Daily Briefings, Mission Action Queue, Timeline & Search", Icons.Default.Dashboard, "Mission Control"),
            ModuleCardData("Communication & Relationship Suite", "Proposal Agent, Conversation Coach, Smart Reply & Meetings", Icons.Default.Chat, "Communication Suite"),
            ModuleCardData("Industry Sales Playbooks Engine", "Hotels, Schools, Hospitals, Real Estate Playbooks", Icons.Default.MenuBook, "Sales Playbooks"),
            ModuleCardData("12-Stage Sales Workflow Tracker", "Pipeline Stepper, Stage Transitions & Knowledge Gaps", Icons.Default.AccountTree, "Workflow Tracker"),
            ModuleCardData("Opportunity Intelligence & Strategy Engine", "Sprint 5 AI Sales Intelligence, Bundles & Briefings", Icons.Default.Psychology, "Opportunity Intelligence"),
            ModuleCardData("Strategic Campaigns Engine", "Launch Industry-Targeted Sales Outreach Campaigns", Icons.Default.Campaign, "Strategic Campaigns"),
            ModuleCardData("Adaptive Learning & Pattern Recognition", "Track Won/Lost Outcomes & Sales Trends", Icons.Default.TrendingUp, "Learning Insights"),
            ModuleCardData("Revenue Forecast Engine", "Weekly, Monthly, Quarterly & Annual Pipeline Forecasts", Icons.Default.PieChart, "Revenue Forecast"),
            ModuleCardData("Nova Core Knowledge Engine", "SQLite Master Catalog, Company Profile & Sales Playbooks", Icons.Default.AutoAwesome, "Nova Core"),
            ModuleCardData("Memory Bank Engine", "Inspect Nova's persistent client preferences (${memories.size})", Icons.Default.Memory, "Memory Bank")
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FBFF))
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = EternoNavy)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nova Modules & system settings", color = EternoWhite, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text("AI sales intelligence engine • Eterno Tech", color = EternoWhite.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            ReleaseReadinessWidget()
        }

        // Preferred Operating Language Selection Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, RoyalBlueLight.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(RoyalBlueContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Language,
                                    contentDescription = null,
                                    tint = RoyalBluePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Default System Language",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = DarkGrayText
                                )
                                Text(
                                    text = "Select preferred language for Nova AI & Executive Reports",
                                    fontSize = 11.sp,
                                    color = MediumGrayText
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { isLangDropdownOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = CoolIceContainer)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Translate,
                                        contentDescription = null,
                                        tint = RoyalBluePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = activeLanguage,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGrayText
                                    )
                                }
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Open Selection Menu",
                                    tint = MediumGrayText
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = isLangDropdownOpen,
                            onDismissRequest = { isLangDropdownOpen = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            Text(
                                text = "Select Preferred Language Menu",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MediumGrayText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                            Divider(color = LightGrayBorder)
                            PreferenceKeys.SUPPORTED_LANGUAGES.forEach { lang: String ->
                                DropdownMenuItem(
                                    text = {
                                        PreferenceOptionRow(
                                            label = lang,
                                            isSelected = lang == activeLanguage,
                                            selectedColor = RoyalBluePrimary,
                                            unselectedColor = DarkGrayText,
                                            selectedIconTint = RoyalBluePrimary
                                        )
                                    },
                                    onClick = {
                                        AppPreferences.setLanguage(lang)
                                        isLangDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Preferred Operating Currency Selection Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldGreenSecondary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldGreenContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Default System Currency",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = DarkGrayText
                                )
                                Text(
                                    text = "Select preferred currency symbol for deals & forecasts",
                                    fontSize = 11.sp,
                                    color = MediumGrayText
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { isCurrencyDropdownOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = CoolIceContainer)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.AttachMoney,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = activeCurrency,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGrayText
                                    )
                                }
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Open Currency Menu",
                                    tint = MediumGrayText
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = isCurrencyDropdownOpen,
                            onDismissRequest = { isCurrencyDropdownOpen = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            Text(
                                text = "Select Preferred Currency Menu",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MediumGrayText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                            Divider(color = LightGrayBorder)
                            PreferenceKeys.SUPPORTED_CURRENCIES.forEach { curr: String ->
                                DropdownMenuItem(
                                    text = {
                                        PreferenceOptionRow(
                                            label = curr,
                                            isSelected = curr == activeCurrency,
                                            selectedColor = SuccessGreen,
                                            unselectedColor = DarkGrayText,
                                            selectedIconTint = SuccessGreen
                                        )
                                    },
                                    onClick = {
                                        AppPreferences.setCurrency(curr)
                                        isCurrencyDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Data Backup & Export Management Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, RoyalBlueLight.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(RoyalBlueContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Backup,
                                    contentDescription = null,
                                    tint = RoyalBluePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Database Backup & File Export",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = DarkGrayText
                                )
                                Text(
                                    text = "Local JSON Backup, Integrity Audit & PDF/CSV Export",
                                    fontSize = 11.sp,
                                    color = MediumGrayText
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    val res = backupManager.performLocalBackup()
                                    backupStatusMsg = if (res.isSuccess) {
                                        "Backup created successfully! ${res.totalRecordsBackedUp} records saved to internal storage."
                                    } else {
                                        "Backup failed: ${res.errorMessage}"
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(14.dp), tint = RoyalBluePrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Local Backup", fontSize = 11.sp, color = RoyalBluePrimary)
                        }

                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    val audit = backupManager.auditDataIntegrity()
                                    backupStatusMsg = audit.statusSummary
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.HealthAndSafety, contentDescription = null, modifier = Modifier.size(14.dp), tint = SuccessGreen)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Data Audit", fontSize = 11.sp, color = SuccessGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    val text = backupManager.exportProposalsPdfFormatted()
                                    exportTitle = "Executive Proposals Export (PDF Format)"
                                    exportPreviewText = text
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp), tint = DarkNavyHeader)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export Proposals", fontSize = 11.sp, color = DarkNavyHeader)
                        }

                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    val csv = backupManager.exportAnalyticsExcelCsv()
                                    exportTitle = "Businesses Discovery Export (CSV / Excel)"
                                    exportPreviewText = csv
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(14.dp), tint = AmberAccent)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export CSV", fontSize = 11.sp, color = AmberAccent)
                        }
                    }

                    if (backupStatusMsg != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CoolIceContainer)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = backupStatusMsg!!,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkGrayText,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { backupStatusMsg = null },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active SubModule Banner View
        if (activeSubModule != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RoyalBlueLight)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeSubModule!!,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBluePrimary
                                )
                            )
                            IconButton(onClick = { activeSubModule = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        when (activeSubModule) {
                            "Memory Bank" -> {
                                if (memories.isEmpty()) {
                                    Text("No memories recorded yet.", fontSize = 12.sp, color = MediumGrayText)
                                } else {
                                    memories.forEach { mem ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(RoyalBlueContainer)
                                                .padding(10.dp)
                                        ) {
                                            Column {
                                                Text(mem.title, fontWeight = FontWeight.Bold, color = RoyalBluePrimary, fontSize = 12.sp)
                                                Text(mem.detail, fontSize = 11.sp, color = DarkGrayText)
                                            }
                                        }
                                    }
                                }
                            }
                            "Proposal Generator" -> {
                                if (proposals.isEmpty()) {
                                    Text("No generated proposals yet. Draft one from Opportunities tab!", fontSize = 12.sp, color = MediumGrayText)
                                } else {
                                    proposals.forEach { prop ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(EmeraldGreenContainer)
                                                .padding(10.dp)
                                        ) {
                                            Column {
                                                Text(prop.projectTitle, fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 12.sp)
                                                Text("Client: ${prop.clientName} • ${currencyFormatter.format(prop.totalAmount)}", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                                Text(prop.summary, fontSize = 11.sp, color = MediumGrayText)
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF1F5F9))
                                        .padding(16.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "$activeSubModule is fully integrated into Nova Core Knowledge Engine. Manage and search all 13 knowledge tables in the Nova Core tab!",
                                            fontSize = 12.sp,
                                            color = DarkGrayText,
                                            lineHeight = 18.sp
                                        )

                                        if (onNavigateToNovaCore != null) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Button(
                                                onClick = {
                                                    activeSubModule = null
                                                    onNavigateToNovaCore()
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight)
                                            ) {
                                                Text("Open Nova Core", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Module Grid Items
        items(moduleItems) { module ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if ((module.moduleKey == "Nova Core" || module.moduleKey == "Knowledge Base") && onNavigateToNovaCore != null) {
                            onNavigateToNovaCore()
                        } else {
                            activeSubModule = module.moduleKey
                        }
                    }
                    .shadow(1.dp, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(RoyalBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = module.icon,
                            contentDescription = module.title,
                            tint = RoyalBlueLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkGrayText,
                                fontSize = 14.sp
                            )
                        )
                        Text(
                            text = module.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText, fontSize = 11.sp)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Module",
                        tint = MediumGrayText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (exportPreviewText != null) {
        AlertDialog(
            onDismissRequest = { exportPreviewText = null },
            title = {
                Text(
                    text = exportTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkGrayText
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CoolIceContainer)
                        .padding(12.dp)
                ) {
                    Text(
                        text = exportPreviewText!!,
                        fontSize = 11.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = CharcoalText
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { exportPreviewText = null },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Close Export Preview")
                }
            }
        )
    }
}

data class ModuleCardData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val moduleKey: String
)
