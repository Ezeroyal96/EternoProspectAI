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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.models.DiscoveredBusinessEntity
import com.example.models.DiscoverySearchMode
import com.example.models.DiscoveryTemplateEntity
import com.example.models.SearchHistoryEntity
import com.example.ui.theme.*
import com.example.viewmodel.DiscoveryViewModel
import com.example.viewmodel.EternoViewModel
import com.example.widgets.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    viewModel: EternoViewModel,
    discoveryViewModel: DiscoveryViewModel = viewModel()
) {
    val discoveredBusinesses by discoveryViewModel.discoveredBusinesses.collectAsState()
    val templates by discoveryViewModel.templates.collectAsState()
    val searchHistory by discoveryViewModel.searchHistory.collectAsState()
    val isDiscovering by discoveryViewModel.isDiscovering.collectAsState()
    val statusMessage by discoveryViewModel.statusMessage.collectAsState()

    val searchQuery by discoveryViewModel.searchQuery.collectAsState()
    val selectedCity by discoveryViewModel.selectedCity.collectAsState()
    val selectedState by discoveryViewModel.selectedState.collectAsState()
    val selectedCountry by discoveryViewModel.selectedCountry.collectAsState()
    val selectedSearchMode by discoveryViewModel.selectedSearchMode.collectAsState()
    val selectedConnector by discoveryViewModel.selectedConnector.collectAsState()
    val selectedIndustry by discoveryViewModel.selectedIndustry.collectAsState()

    val selectedProspectBusiness by discoveryViewModel.selectedProspectBusiness.collectAsState()
    val selectedProspectIntel by discoveryViewModel.selectedProspectIntel.collectAsState()
    val comparisonBusinesses by discoveryViewModel.comparisonBusinesses.collectAsState()

    var showCustomTemplateDialog by remember { mutableStateOf(false) }
    var showSearchHistoryDialog by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showComparisonScreen by remember { mutableStateOf(false) }

    if (showComparisonScreen) {
        BusinessComparisonScreen(
            viewModel = discoveryViewModel,
            onBack = { showComparisonScreen = false }
        )
        return
    }

    if (selectedProspectBusiness != null) {
        ProspectProfileScreen(
            business = selectedProspectBusiness!!,
            intelligence = selectedProspectIntel,
            viewModel = discoveryViewModel,
            onBack = { discoveryViewModel.clearSelectedProspect() }
        )
        return
    }

    Scaffold(
        containerColor = SoftWhiteBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCustomTemplateDialog = true },
                containerColor = EternoNavy,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_custom_template_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = "Save Custom Template", tint = EternoYellow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Template", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftWhiteBackground)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFCFEFF)),
                    border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.18f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Prospect Discovery Studio",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGrayText
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Live Google Places intelligence with Room-backed prospect storage",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = MediumGrayText)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EternoSkyBlue.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = "AI-guided discovery",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        color = EternoNavy,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { showSearchHistoryDialog = true },
                                modifier = Modifier.testTag("search_history_icon")
                            ) {
                                Icon(Icons.Default.History, contentDescription = "Search History", tint = EternoSkyBlue)
                            }
                        }
                    }
                }
            }

            // Status Message Banner
            if (statusMessage != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldGreenContainer),
                        border = BorderStroke(1.dp, EternoSuccess.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EternoSuccess, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = statusMessage!!,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EternoSuccess
                                )
                            }
                            IconButton(onClick = { discoveryViewModel.clearStatusMessage() }) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = EternoSuccess, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Search Bar & Search Mode Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModernSearchBar(
                        value = searchQuery,
                        onValueChange = { discoveryViewModel.onQueryChanged(it) },
                        placeholder = "Search businesses by name, keyword, or industry...",
                        modifier = Modifier.testTag("search_discovery_input")
                    )

                    // Search Mode Chips Row (Near Me, Specific City, Worldwide)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val searchModes = listOf(
                            DiscoverySearchMode.NEAR_ME to "Near Me",
                            DiscoverySearchMode.SPECIFIC_LOCATION to "City / State",
                            DiscoverySearchMode.WORLDWIDE to "Worldwide"
                        )
                        searchModes.forEach { (mode, label) ->
                            val isSelected = selectedSearchMode == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = { discoveryViewModel.onSearchModeChanged(mode) },
                                label = { Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EternoNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Connector & Location Controls Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                    border = BorderStroke(1.dp, LightGrayBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Hub, contentDescription = null, tint = EternoSkyBlue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Connector Source:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                            }

                            StatusBadge(text = selectedConnector, accent = EternoSkyBlue)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(discoveryViewModel.availableConnectors) { connector ->
                                val isSel = selectedConnector == connector.connectorName
                                FilterChip(
                                    selected = isSel,
                                    onClick = { discoveryViewModel.onConnectorChanged(connector.connectorName) },
                                    label = { Text(connector.connectorName, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EternoSkyBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = LightGrayBorder)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clickable { showLocationDialog = true }
                                    .testTag("location_selector"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Place, contentDescription = null, tint = EternoSuccess, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = buildString {
                                        val loc = listOfNotNull(
                                            selectedCity.takeIf { it.isNotBlank() },
                                            selectedState.takeIf { it.isNotBlank() },
                                            selectedCountry.takeIf { it.isNotBlank() }
                                        ).joinToString(", ")
                                        append(if (loc.isNotBlank()) loc else "Worldwide")
                                        append(" • ${selectedIndustry.ifBlank { "All Industries" }}")
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGrayText
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.Edit, contentDescription = null, tint = MediumGrayText, modifier = Modifier.size(14.dp))
                            }

                            Button(
                                onClick = { discoveryViewModel.runDiscovery() },
                                enabled = !isDiscovering,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                                modifier = Modifier.testTag("execute_discovery_button")
                            ) {
                                if (isDiscovering) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(14.dp), tint = EternoYellow)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Discover Leads", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Discovery Templates Bar
            item {
                Column {
                    SectionHeader(
                        title = "Discovery Templates",
                        subtitle = "Select preset industry filters"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedIndustry == "All",
                                onClick = {
                                    discoveryViewModel.onIndustryChanged("All")
                                    discoveryViewModel.runDiscovery()
                                },
                                label = { Text("All Categories", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EternoNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }

                        items(templates) { template ->
                            val isSel = selectedIndustry == template.industry
                            FilterChip(
                                selected = isSel,
                                onClick = { discoveryViewModel.applyTemplate(template) },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (template.isCustom) {
                                            Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(12.dp), tint = EternoYellow)
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(template.templateName, fontSize = 11.sp)
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EternoNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Comparison Active Banner
            if (comparisonBusinesses.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalBlueContainer),
                        border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CompareArrows, contentDescription = null, tint = EternoSkyBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${comparisonBusinesses.size} Businesses Selected for Comparison",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = EternoNavy
                                    )
                                )
                            }

                            Button(
                                onClick = { showComparisonScreen = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EternoSkyBlue),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("launch_comparison_button")
                            ) {
                                Text("Compare Now", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Results Header Counter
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
                                text = "Discovered Prospects (${discoveredBusinesses.size})",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGrayText
                                )
                            )
                            Text(
                                text = if (discoveredBusinesses.isEmpty()) "Run discovery to populate target prospects" else "Room-backed prospects ready for AI analysis",
                                style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            StatusBadge(text = "Room DB", accent = EternoSuccess)
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusBadge(text = "AI-ready", accent = EternoSkyBlue)
                        }
                    }

                    if (discoveredBusinesses.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(text = "${discoveredBusinesses.size} leads ready", accent = EternoSkyBlue)
                            StatusBadge(text = "Synced locally", accent = EternoSuccess)
                            StatusBadge(text = "Ready to compare", accent = EternoWarning)
                        }
                    }
                }
            }

            // Animated Loading Skeletons
            if (isDiscovering) {
                items(3) {
                    LoadingSkeletonCard()
                }
            } else if (discoveredBusinesses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No prospects discovered yet",
                        subtitle = "Launch a live discovery search to populate the database with Google Places results.",
                        icon = Icons.Default.SearchOff,
                        action = {
                            Button(
                                onClick = { discoveryViewModel.runDiscovery() },
                                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Radar, contentDescription = null, tint = EternoYellow, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Launch Search", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            } else {
                items(discoveredBusinesses, key = { it.id }) { business ->
                    val isCompared = comparisonBusinesses.any { it.placeId == business.placeId }
                    DiscoveredBusinessCardItem(
                        business = business,
                        isCompared = isCompared,
                        onToggleCompare = { discoveryViewModel.toggleBusinessForComparison(business) },
                        onViewProfile = { discoveryViewModel.selectProspectForProfile(business) }
                    )
                }
            }
        }
    }

    if (showLocationDialog) {
        LocationDialog(
            currentCity = selectedCity,
            currentState = selectedState,
            currentCountry = selectedCountry,
            currentSearchMode = selectedSearchMode,
            onDismiss = { showLocationDialog = false },
            onConfirm = { city, state, country, searchMode ->
                discoveryViewModel.onCityChanged(city)
                discoveryViewModel.onStateChanged(state)
                discoveryViewModel.onCountryChanged(country)
                discoveryViewModel.onSearchModeChanged(searchMode)
                showLocationDialog = false
                discoveryViewModel.runDiscovery()
            }
        )
    }

    if (showCustomTemplateDialog) {
        CustomTemplateDialog(
            onDismiss = { showCustomTemplateDialog = false },
            onConfirm = { name, ind, cat, kw ->
                discoveryViewModel.saveCustomTemplate(name, ind, cat, kw)
                showCustomTemplateDialog = false
            }
        )
    }

    if (showSearchHistoryDialog) {
        SearchHistoryDialog(
            historyList = searchHistory,
            onDismiss = { showSearchHistoryDialog = false },
            onSelectSearch = { h ->
                discoveryViewModel.onIndustryChanged(h.industry)
                discoveryViewModel.onCityChanged(h.city)
                discoveryViewModel.onStateChanged(h.state)
                discoveryViewModel.onConnectorChanged(h.connectorUsed)
                showSearchHistoryDialog = false
                discoveryViewModel.runDiscovery()
            },
            onToggleFavorite = { h ->
                discoveryViewModel.toggleSearchFavorite(h.id, h.isFavorite)
            }
        )
    }
}

@Composable
fun DiscoveredBusinessCardItem(
    business: DiscoveredBusinessEntity,
    isCompared: Boolean = false,
    onToggleCompare: () -> Unit = {},
    onViewProfile: () -> Unit
) {
    PremiumCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewProfile() },
        containerColor = Color(0xFFFCFEFF),
        borderColor = if (isCompared) EternoSkyBlue else LightGrayBorder,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = business.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkGrayText
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${business.category} • ${business.city}, ${business.state}",
                        style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText)
                    )
                }

                StatusBadge(text = business.dataHubStatus, accent = EternoSuccess)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = EternoYellow, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${business.rating} (${business.userRatingsTotal} reviews)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGrayText
                    )
                }

                Text(
                    text = business.connectorSource,
                    fontSize = 11.sp,
                    color = MediumGrayText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = EternoSkyBlue.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.2f))
            ) {
                Text(
                    text = "Live ${business.connectorSource} signal",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = EternoNavy
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = business.website.ifBlank { "No website listed" },
                    fontSize = 11.sp,
                    color = EternoSkyBlue,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = business.websiteStatus,
                    fontSize = 10.sp,
                    color = DarkGrayText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleCompare,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isCompared) EternoSkyBlue else DarkGrayText
                    ),
                    border = BorderStroke(1.dp, if (isCompared) EternoSkyBlue else LightGrayBorder),
                    modifier = Modifier.testTag("toggle_compare_${business.id}")
                ) {
                    Icon(
                        if (isCompared) Icons.Default.Check else Icons.Default.CompareArrows,
                        contentDescription = "Compare",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isCompared) "Comparing" else "Compare", fontSize = 11.sp)
                }

                Button(
                    onClick = onViewProfile,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                    modifier = Modifier.testTag("view_prospect_profile_${business.id}")
                ) {
                    Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp), tint = EternoYellow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Prospect Intelligence", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LocationDialog(
    currentCity: String,
    currentState: String,
    currentCountry: String,
    currentSearchMode: DiscoverySearchMode,
    onDismiss: () -> Unit,
    onConfirm: (city: String, state: String, country: String, searchMode: DiscoverySearchMode) -> Unit
) {
    var city by remember { mutableStateOf(currentCity) }
    var state by remember { mutableStateOf(currentState) }
    var country by remember { mutableStateOf(currentCountry) }
    var searchMode by remember { mutableStateOf(currentSearchMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Search Location Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val modes = listOf(
                        DiscoverySearchMode.NEAR_ME to "Near Me",
                        DiscoverySearchMode.SPECIFIC_LOCATION to "City",
                        DiscoverySearchMode.WORLDWIDE to "Worldwide"
                    )
                    modes.forEach { (mode, label) ->
                        FilterChip(
                            selected = searchMode == mode,
                            onClick = { searchMode = mode },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = state,
                    onValueChange = { state = it },
                    label = { Text("State / Region") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(city, state, country, searchMode) },
                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Apply Location", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CustomTemplateDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, industry: String, category: String, keywords: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var industry by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var keywords by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Custom Discovery Template", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Template Name (e.g., Solar Tech Operators)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = industry,
                    onValueChange = { industry = it },
                    label = { Text("Industry") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = keywords,
                    onValueChange = { keywords = it },
                    label = { Text("Default Search Keywords") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, industry, category, keywords) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Template", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SearchHistoryDialog(
    historyList: List<SearchHistoryEntity>,
    onDismiss: () -> Unit,
    onSelectSearch: (SearchHistoryEntity) -> Unit,
    onToggleFavorite: (SearchHistoryEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Recent & Favorite Searches", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (historyList.isEmpty()) {
                    Text("No search history recorded yet.", fontSize = 12.sp, color = MediumGrayText)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(historyList) { h ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectSearch(h) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                                border = BorderStroke(1.dp, LightGrayBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(h.query, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                                        Text("${h.city}, ${h.state} • ${h.connectorUsed} (${h.resultsCount} leads)", fontSize = 10.sp, color = MediumGrayText)
                                    }

                                    IconButton(onClick = { onToggleFavorite(h) }) {
                                        Icon(
                                            if (h.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (h.isFavorite) Color(0xFFEF4444) else MediumGrayText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
