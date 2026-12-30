package com.example.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.models.*
import com.example.ui.theme.*
import com.example.viewmodel.NovaCoreViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovaCoreScreen(
    viewModel: NovaCoreViewModel,
    onBackClick: (() -> Unit)? = null
) {
    val companyProfile by viewModel.companyProfile.collectAsState()
    val services by viewModel.filteredServices.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val pricingTiers by viewModel.pricingTiers.collectAsState()
    val industries by viewModel.industries.collectAsState()
    val faqs by viewModel.faqs.collectAsState()
    val playbooks by viewModel.playbooks.collectAsState()
    val objections by viewModel.objections.collectAsState()
    val portfolioProjects by viewModel.portfolioProjects.collectAsState()
    val proposalTemplates by viewModel.proposalTemplates.collectAsState()
    val brandVoiceEntries by viewModel.brandVoiceEntries.collectAsState()
    val policies by viewModel.policies.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedSection by viewModel.selectedSection.collectAsState()
    val selectedCategoryFilter by viewModel.selectedCategoryFilter.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    val viewingServiceDetail by viewModel.viewingServiceDetail.collectAsState()
    val isAddEditServiceDialogOpen by viewModel.isAddEditServiceDialogOpen.collectAsState()
    val serviceBeingEdited by viewModel.serviceBeingEdited.collectAsState()

    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }

    val sections = remember {
        listOf(
            "Services" to Icons.Default.Category,
            "Company" to Icons.Default.Business,
            "Pricing" to Icons.Default.Payments,
            "Industries" to Icons.Default.Apartment,
            "FAQs" to Icons.Default.Quiz,
            "Playbooks" to Icons.Default.MenuBook,
            "Brand Voice" to Icons.Default.RecordVoiceOver,
            "Policies" to Icons.Default.Gavel,
            "Settings" to Icons.Default.Settings
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = RoyalBlueLight,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Nova Core Engine",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGrayText
                                )
                            )
                        }
                        Text(
                            text = "Central Knowledge Base & Master Catalog • Eterno Tech",
                            style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText)
                        )
                    }
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.openAddServiceDialog() },
                        modifier = Modifier.testTag("add_service_top_btn")
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Add Service", tint = RoyalBlueLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFCFEFF))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SoftWhiteBackground)
        ) {
            // Search Bar & Filter Header
            Surface(
                color = Color(0xFFFCFEFF),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    // Global Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nova_core_search_bar"),
                        placeholder = { Text("Search Nova Knowledge Base by keyword...", fontSize = 13.sp, color = MediumGrayText) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = RoyalBlueLight) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = MediumGrayText)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalBlueLight,
                            unfocusedBorderColor = LightGrayBorder,
                            focusedContainerColor = PureWhiteSurface,
                            unfocusedContainerColor = PureWhiteSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Section Navigation Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 16.dp)
                    ) {
                        items(sections) { (name, icon) ->
                            val isSelected = selectedSection == name && searchQuery.isBlank()
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onSectionSelected(name) },
                                label = { Text(name, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = name,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isSelected) RoyalBlueLight else MediumGrayText
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBlueContainer,
                                    selectedLabelColor = RoyalBluePrimary,
                                    containerColor = Color(0xFFF1F5F9),
                                    labelColor = DarkGrayText
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Main Content Area
            if (searchQuery.isNotBlank()) {
                // Global Search Results List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "SEARCH RESULTS FOR \"$searchQuery\" (${searchResults.size} found)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MediumGrayText,
                            letterSpacing = 0.5.sp
                        )
                    }

                    if (searchResults.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No knowledge records found matching \"$searchQuery\". Try another keyword or add a new service.", color = MediumGrayText, fontSize = 13.sp)
                            }
                        }
                    } else {
                        items(searchResults) { result ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(1.dp, RoundedCornerShape(14.dp)),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(RoyalBlueContainer)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(result.domainType.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = RoyalBluePrimary)
                                        }
                                        Text(result.category, fontSize = 11.sp, color = MediumGrayText)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(result.title, fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(result.subtitle, fontSize = 12.sp, color = MediumGrayText)
                                }
                            }
                        }
                    }
                }
            } else {
                // Section-Specific View
                when (selectedSection) {
                    "Services" -> ServiceCatalogView(
                        services = services,
                        categories = categories,
                        selectedCategoryFilter = selectedCategoryFilter,
                        onCategorySelect = { viewModel.onCategoryFilterSelected(it) },
                        onServiceClick = { viewModel.openServiceDetail(it) },
                        onServiceToggle = { id, status -> viewModel.toggleServiceStatus(id, status) },
                        onAddServiceClick = { viewModel.openAddServiceDialog() },
                        currencyFormatter = currencyFormatter
                    )
                    "Company" -> CompanyProfileView(companyProfile)
                    "Pricing" -> PricingView(pricingTiers, currencyFormatter)
                    "Industries" -> IndustriesView(industries)
                    "FAQs" -> FaqsView(faqs)
                    "Playbooks" -> PlaybooksView(playbooks, objections)
                    "Brand Voice" -> BrandVoiceView(brandVoiceEntries)
                    "Policies" -> PoliciesView(policies)
                    "Settings" -> SettingsView(settings)
                }
            }
        }
    }

    // Detail Dialog
    if (viewingServiceDetail != null) {
        ServiceDetailDialog(
            service = viewingServiceDetail!!,
            onDismiss = { viewModel.closeServiceDetail() },
            onEdit = {
                val svc = viewingServiceDetail!!
                viewModel.closeServiceDetail()
                viewModel.openEditServiceDialog(svc)
            },
            onDelete = {
                viewModel.deleteService(viewingServiceDetail!!.serviceId)
            },
            currencyFormatter = currencyFormatter
        )
    }

    // Add / Edit Dialog
    if (isAddEditServiceDialogOpen) {
        AddEditServiceDialog(
            serviceToEdit = serviceBeingEdited,
            categories = categories,
            onDismiss = { viewModel.closeAddEditServiceDialog() },
            onSave = { serviceId, category, name, shortDesc, detailedDesc, problems, benefits, deliverables, idealClients, industriesTxt, price, deliveryTime, keywordsTxt, upsell, crossSell, salesPitch, faqsTxt, active ->
                viewModel.saveService(
                    serviceId, category, name, shortDesc, detailedDesc, problems, benefits, deliverables, idealClients, industriesTxt, price, deliveryTime, keywordsTxt, upsell, crossSell, salesPitch, faqsTxt, active
                )
            }
        )
    }
}

// ==================== SUB-VIEWS ====================

@Composable
fun ServiceCatalogView(
    services: List<KnowledgeServiceEntity>,
    categories: List<ServiceCategoryEntity>,
    selectedCategoryFilter: String,
    onCategorySelect: (String) -> Unit,
    onServiceClick: (KnowledgeServiceEntity) -> Unit,
    onServiceToggle: (String, Boolean) -> Unit,
    onAddServiceClick: () -> Unit,
    currencyFormatter: NumberFormat
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Master Service Catalog (${services.size} Services)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
                    )
                    Text("Central knowledge source for pricing & deliverables", fontSize = 11.sp, color = MediumGrayText)
                }

                Button(
                    onClick = onAddServiceClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_service_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Service", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategoryFilter == "All",
                        onClick = { onCategorySelect("All") },
                        label = { Text("All Categories (${services.size})", fontSize = 11.sp) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategoryFilter == cat.categoryName,
                        onClick = { onCategorySelect(cat.categoryName) },
                        label = { Text(cat.categoryName, fontSize = 11.sp) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        if (services.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhiteSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Category, contentDescription = null, tint = MediumGrayText, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No Services in this Category", fontWeight = FontWeight.Bold, color = DarkGrayText)
                        Text("Click 'Add Service' to register new offerings in Nova Core.", fontSize = 12.sp, color = MediumGrayText)
                    }
                }
            }
        } else {
            items(services, key = { it.serviceId }) { service ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onServiceClick(service) }
                        .shadow(1.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(RoyalBlueContainer)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = service.category,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalBluePrimary
                                    )
                                }

                                Text(
                                    text = service.serviceId,
                                    fontSize = 10.sp,
                                    color = MediumGrayText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Switch(
                                checked = service.activeStatus,
                                onCheckedChange = { onServiceToggle(service.serviceId, service.activeStatus) },
                                modifier = Modifier.scale(0.8f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = service.serviceName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkGrayText,
                                fontSize = 16.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = service.shortDescription,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MediumGrayText,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Starting at ",
                                    fontSize = 11.sp,
                                    color = MediumGrayText
                                )
                                Text(
                                    text = currencyFormatter.format(service.startingPrice),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MediumGrayText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = service.estimatedDeliveryTime,
                                    fontSize = 11.sp,
                                    color = MediumGrayText,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Scale helper for small switches
fun Modifier.scale(scale: Float): Modifier = this.then(
    Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
)

@Composable
fun CompanyProfileView(profile: CompanyProfileEntity?) {
    if (profile == null) return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, RoyalBlueLight.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(RoyalBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Business, contentDescription = null, tint = Color.White)
                        }

                        Column {
                            Text(profile.companyName, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DarkGrayText)
                            Text(profile.tagline, fontSize = 12.sp, color = RoyalBlueLight, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("COMPANY OVERVIEW", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText, letterSpacing = 0.5.sp)
                    Text(profile.overview, fontSize = 13.sp, color = DarkGrayText, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("MISSION STATEMENT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText, letterSpacing = 0.5.sp)
                    Text(profile.missionStatement, fontSize = 13.sp, color = DarkGrayText, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("CORE VALUES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText, letterSpacing = 0.5.sp)
                    Text(profile.coreValues, fontSize = 13.sp, color = DarkGrayText, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("CONTACT & HEADQUARTERS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Spacer(modifier = Modifier.height(10.dp))
                    ContactRow(Icons.Default.LocationOn, profile.headquarters)
                    ContactRow(Icons.Default.Language, profile.website)
                    ContactRow(Icons.Default.Email, profile.contactEmail)
                    ContactRow(Icons.Default.Phone, profile.contactPhone)
                }
            }
        }
    }
}

@Composable
fun ContactRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = RoyalBlueLight, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text, fontSize = 13.sp, color = DarkGrayText, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PricingView(pricingTiers: List<PricingTierEntity>, currencyFormatter: NumberFormat) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Pricing Tiers & Billing Framework",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
            )
        }

        items(pricingTiers) { tier ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tier.tierName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGrayText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldGreenContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(tier.priceRange, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                    }

                    Text("Billing Model: ${tier.billingModel} • Category: ${tier.serviceCategory}", fontSize = 11.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("INCLUDED FEATURES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(tier.featuresIncluded, fontSize = 12.sp, color = DarkGrayText, modifier = Modifier.padding(top = 2.dp))

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("SERVICE LEVEL AGREEMENT (SLA)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(tier.slas, fontSize = 12.sp, color = RoyalBlueLight, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

@Composable
fun IndustriesView(industries: List<IndustryServedEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Target Industries Served (${industries.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
            )
        }

        items(industries) { ind ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(ind.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("KEY PAIN POINTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(ind.keyPainPoints, fontSize = 12.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("TYPICAL TECH STACK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(ind.typicalTechStack, fontSize = 12.sp, color = RoyalBlueLight, fontWeight = FontWeight.Medium)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("CASE STUDY HIGHLIGHT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(ind.caseStudyHighlight, fontSize = 12.sp, color = SuccessGreen, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun FaqsView(faqs: List<FaqKnowledgeEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Frequently Asked Questions (${faqs.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
            )
        }

        items(faqs) { faq ->
            var expanded by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .shadow(1.dp, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(faq.question, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText, modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = RoyalBlueLight
                        )
                    }

                    if (expanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(faq.answer, fontSize = 12.sp, color = DarkGrayText, lineHeight = 18.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Category: ${faq.category}", fontSize = 10.sp, color = MediumGrayText)
                    }
                }
            }
        }
    }
}

@Composable
fun PlaybooksView(playbooks: List<SalesPlaybookEntity>, objections: List<ObjectionHandlingEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Sales Playbooks & Objection Handling",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
            )
        }

        item {
            Text("SALES PLAYBOOKS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MediumGrayText, letterSpacing = 0.5.sp)
        }

        items(playbooks) { pb ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(pb.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                    Text("Target Persona: ${pb.targetPersona}", fontSize = 11.sp, color = RoyalBlueLight, fontWeight = FontWeight.SemiBold)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("ELEVATOR PITCH", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(pb.elevatorPitch, fontSize = 12.sp, color = DarkGrayText, lineHeight = 16.sp)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("QUALIFYING QUESTIONS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(pb.keyQualifyingQuestions, fontSize = 12.sp, color = DarkGrayText)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("OBJECTION HANDLING MATRIX", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MediumGrayText, letterSpacing = 0.5.sp)
        }

        items(objections) { obj ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Objection: \"${obj.commonObjection}\"", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFB91C1C))

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("RECOMMENDED RESPONSE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(obj.recommendedResponse, fontSize = 12.sp, color = DarkGrayText, lineHeight = 16.sp)

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("REFRAME STRATEGY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText)
                    Text(obj.reframeStrategy, fontSize = 12.sp, color = RoyalBlueLight)
                }
            }
        }
    }
}

@Composable
fun BrandVoiceView(entries: List<BrandVoiceEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Brand Voice & Tone Guidelines",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
            )
        }

        items(entries) { voice ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(voice.toneTrait, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalBluePrimary)
                    Text(voice.guidelines, fontSize = 12.sp, color = DarkGrayText, modifier = Modifier.padding(top = 4.dp))

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("DO LIST", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    Text(voice.doList, fontSize = 12.sp, color = DarkGrayText)

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("DON'T LIST", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                    Text(voice.dontList, fontSize = 12.sp, color = DarkGrayText)
                }
            }
        }
    }
}

@Composable
fun PoliciesView(policies: List<PolicyEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Corporate Policies & Compliance",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
            )
        }

        items(policies) { pol ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(pol.policyName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DarkGrayText)
                    Text("Category: ${pol.category} • Updated: ${pol.lastUpdated}", fontSize = 11.sp, color = MediumGrayText)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(pol.summary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGrayText)
                    Text(pol.details, fontSize = 12.sp, color = MediumGrayText, lineHeight = 16.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
fun SettingsView(settings: List<NovaSettingEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Nova Core Telemetry & System Settings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
            )
        }

        items(settings) { set ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(set.description, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                        Text("Category: ${set.category}", fontSize = 11.sp, color = MediumGrayText)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(RoyalBlueContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(set.value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlueLight)
                    }
                }
            }
        }
    }
}

// ==================== DIALOGS ====================

@Composable
fun ServiceDetailDialog(
    service: KnowledgeServiceEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    currencyFormatter: NumberFormat
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhiteSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(RoyalBlueContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(service.category, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlueLight)
                    }

                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = RoyalBlueLight)
                        }
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFB91C1C))
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = MediumGrayText)
                        }
                    }
                }

                Text(service.serviceName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkGrayText)
                Text("Service ID: ${service.serviceId} • Price: ${currencyFormatter.format(service.startingPrice)}", fontSize = 12.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(12.dp))

                DetailSection("DETAILED DESCRIPTION", service.detailedDescription)
                DetailSection("PROBLEMS SOLVED", service.problemsSolved)
                DetailSection("KEY BENEFITS", service.benefits)
                DetailSection("DELIVERABLES", service.deliverables)
                DetailSection("IDEAL CLIENT TYPES", service.idealClientTypes)
                DetailSection("INDUSTRIES", service.industries)
                DetailSection("ESTIMATED DELIVERY TIME", service.estimatedDeliveryTime)
                DetailSection("SALES PITCH", service.salesPitch)
                DetailSection("KEYWORDS", service.keywords)
                DetailSection("UPSELL & CROSS-SELL", "Upsell: ${service.upsellServices}\nCross-sell: ${service.crossSellServices}")
                DetailSection("FREQUENTLY ASKED QUESTIONS", service.faqs)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight)
                ) {
                    Text("Close Details")
                }
            }
        }
    }
}

@Composable
fun DetailSection(label: String, value: String) {
    if (value.isNotBlank()) {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MediumGrayText, letterSpacing = 0.5.sp)
            Text(value, fontSize = 12.sp, color = DarkGrayText, lineHeight = 16.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditServiceDialog(
    serviceToEdit: KnowledgeServiceEntity?,
    categories: List<ServiceCategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (
        serviceId: String,
        category: String,
        serviceName: String,
        shortDescription: String,
        detailedDescription: String,
        problemsSolved: String,
        benefits: String,
        deliverables: String,
        idealClientTypes: String,
        industries: String,
        startingPrice: Double,
        estimatedDeliveryTime: String,
        keywords: String,
        upsellServices: String,
        crossSellServices: String,
        salesPitch: String,
        faqs: String,
        activeStatus: Boolean
    ) -> Unit
) {
    var serviceId by remember { mutableStateOf(serviceToEdit?.serviceId ?: "") }
    var serviceName by remember { mutableStateOf(serviceToEdit?.serviceName ?: "") }
    var category by remember { mutableStateOf(serviceToEdit?.category ?: (categories.firstOrNull()?.categoryName ?: "Cloud Architecture")) }
    var shortDesc by remember { mutableStateOf(serviceToEdit?.shortDescription ?: "") }
    var detailedDesc by remember { mutableStateOf(serviceToEdit?.detailedDescription ?: "") }
    var problems by remember { mutableStateOf(serviceToEdit?.problemsSolved ?: "") }
    var benefits by remember { mutableStateOf(serviceToEdit?.benefits ?: "") }
    var deliverables by remember { mutableStateOf(serviceToEdit?.deliverables ?: "") }
    var idealClients by remember { mutableStateOf(serviceToEdit?.idealClientTypes ?: "") }
    var industriesTxt by remember { mutableStateOf(serviceToEdit?.industries ?: "") }
    var priceTxt by remember { mutableStateOf(serviceToEdit?.startingPrice?.toInt()?.toString() ?: "20000") }
    var deliveryTime by remember { mutableStateOf(serviceToEdit?.estimatedDeliveryTime ?: "4 - 8 Weeks") }
    var keywordsTxt by remember { mutableStateOf(serviceToEdit?.keywords ?: "") }
    var upsell by remember { mutableStateOf(serviceToEdit?.upsellServices ?: "") }
    var crossSell by remember { mutableStateOf(serviceToEdit?.crossSellServices ?: "") }
    var salesPitch by remember { mutableStateOf(serviceToEdit?.salesPitch ?: "") }
    var faqsTxt by remember { mutableStateOf(serviceToEdit?.faqs ?: "") }
    var activeStatus by remember { mutableStateOf(serviceToEdit?.activeStatus ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhiteSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (serviceToEdit == null) "Add Service to Nova Core" else "Edit Service Record",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkGrayText
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text("Service Name") },
                    modifier = Modifier.fillMaxWidth().testTag("service_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Cloud, AI, Engineering)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = priceTxt,
                    onValueChange = { priceTxt = it },
                    label = { Text("Starting Price ($ USD)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = shortDesc,
                    onValueChange = { shortDesc = it },
                    label = { Text("Short Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = detailedDesc,
                    onValueChange = { detailedDesc = it },
                    label = { Text("Detailed Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = problems,
                    onValueChange = { problems = it },
                    label = { Text("Problems Solved") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = deliverables,
                    onValueChange = { deliverables = it },
                    label = { Text("Deliverables") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = salesPitch,
                    onValueChange = { salesPitch = it },
                    label = { Text("Sales Pitch") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = keywordsTxt,
                    onValueChange = { keywordsTxt = it },
                    label = { Text("Keywords (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val priceVal = priceTxt.toDoubleOrNull() ?: 20000.0
                        onSave(
                            serviceId, category, serviceName, shortDesc, detailedDesc, problems, benefits, deliverables, idealClients, industriesTxt, priceVal, deliveryTime, keywordsTxt, upsell, crossSell, salesPitch, faqsTxt, activeStatus
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_service_submit_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueLight),
                    enabled = serviceName.isNotBlank() && category.isNotBlank()
                ) {
                    Text(if (serviceToEdit == null) "Save New Service" else "Update Service")
                }
            }
        }
    }
}
