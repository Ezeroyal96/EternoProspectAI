package com.example.screens

import android.content.Context
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import com.example.util.PreferenceKeys
import com.example.viewmodel.AppSettingsViewModel
import com.example.viewmodel.DiscoveryViewModel
import com.example.viewmodel.EternoViewModel
import com.example.viewmodel.HomeViewModel
import com.example.viewmodel.NovaCoreViewModel
import com.example.viewmodel.Sprint5ViewModel
import com.example.viewmodel.Sprint6ViewModel
import com.example.viewmodel.Sprint7ViewModel
import com.example.viewmodel.Sprint8ViewModel

sealed class NavigationTab(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isPrimary: Boolean = true
) {
    object Home : NavigationTab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object Discover : NavigationTab("discover", "Discover", Icons.Filled.Search, Icons.Outlined.Search)
    object Opportunities : NavigationTab("opportunities", "Pipeline", Icons.Filled.LocalFireDepartment, Icons.Outlined.LocalFireDepartment)
    object Suite : NavigationTab("suite", "Messaging", Icons.Filled.Chat, Icons.Outlined.Chat)
    object Analytics : NavigationTab("analytics", "Analytics", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    object AIChat : NavigationTab("ai-chat", "AI Chat", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, isPrimary = false)
    object FollowUps : NavigationTab("followups", "Follow-ups", Icons.Filled.Event, Icons.Outlined.Event, isPrimary = false)
    object Intelligence : NavigationTab("intelligence", "Intelligence", Icons.Filled.Psychology, Icons.Outlined.Psychology, isPrimary = false)
    object NovaCore : NavigationTab("novacore", "Nova Core", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, isPrimary = false)
    object Settings : NavigationTab("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings, isPrimary = false)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: EternoViewModel,
    appSettingsViewModel: AppSettingsViewModel = viewModel(),
    discoveryViewModel: DiscoveryViewModel = viewModel(),
    novaCoreViewModel: NovaCoreViewModel = viewModel(),
    sprint5ViewModel: Sprint5ViewModel = viewModel(),
    sprint6ViewModel: Sprint6ViewModel = viewModel(),
    sprint7ViewModel: Sprint7ViewModel = viewModel(),
    sprint8ViewModel: Sprint8ViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel()
) {
    var selectedTab by remember { mutableStateOf<NavigationTab>(NavigationTab.Home) }
    var isOverflowMenuOpen by remember { mutableStateOf(false) }

    val allTabs = remember {
        listOf(
            NavigationTab.Home,
            NavigationTab.Discover,
            NavigationTab.Opportunities,
            NavigationTab.Suite,
            NavigationTab.Analytics,
            NavigationTab.AIChat,
            NavigationTab.FollowUps,
            NavigationTab.Intelligence,
            NavigationTab.NovaCore,
            NavigationTab.Settings
        )
    }

    val primaryTabs = remember { allTabs.filter { it.isPrimary } }

    val currentLanguage by appSettingsViewModel.selectedLanguage.collectAsState()
    var isLangMenuOpen by remember { mutableStateOf(false) }

    val currentCurrency by appSettingsViewModel.selectedCurrencyLabel.collectAsState()
    var isCurrencyMenuOpen by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        if (isWideScreen) {
            // Tablet / Desktop Adaptive Layout with Side Navigation Rail
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = EternoNavy,
                    header = {
                        Spacer(modifier = Modifier.height(14.dp))
                        EternoLogoMark()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Eterno Prospect AI",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Premium sales intelligence",
                            color = Color.White.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    },
                    modifier = Modifier.fillMaxHeight()
                ) {
                    allTabs.forEach { tab ->
                        val isSelected = selectedTab.route == tab.route
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title,
                                    tint = if (isSelected) EternoSkyBlue else Color.White.copy(alpha = 0.7f)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) EternoSkyBlue else Color.White.copy(alpha = 0.7f)
                                )
                            },
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }

                Divider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp),
                    color = LightGrayBorder
                )

                // Main Content Workspace
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = selectedTab.title,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkGrayText
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    LiveAiStatusPill()
                                }
                            },
                            actions = {
                                QuickHeaderActions(
                                    currentLanguage = currentLanguage,
                                    currentCurrency = currentCurrency,
                                    isLangMenuOpen = isLangMenuOpen,
                                    isCurrencyMenuOpen = isCurrencyMenuOpen,
                                    onOpenLang = { isLangMenuOpen = true },
                                    onOpenCurrency = { isCurrencyMenuOpen = true },
                                    onDismissLang = { isLangMenuOpen = false },
                                    onDismissCurrency = { isCurrencyMenuOpen = false },
                                    onSelectLang = { lang ->
                                        appSettingsViewModel.setLanguage(lang)
                                        isLangMenuOpen = false
                                    },
                                    onSelectCurrency = { curr ->
                                        appSettingsViewModel.setCurrency(curr)
                                        isCurrencyMenuOpen = false
                                    }
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFCFEFF))
                        )
                    }
                ) { innerPadding ->
                    ScreenContent(
                        selectedTab = selectedTab,
                        innerPadding = innerPadding,
                        viewModel = viewModel,
                        discoveryViewModel = discoveryViewModel,
                        novaCoreViewModel = novaCoreViewModel,
                        sprint5ViewModel = sprint5ViewModel,
                        sprint6ViewModel = sprint6ViewModel,
                        sprint7ViewModel = sprint7ViewModel,
                        sprint8ViewModel = sprint8ViewModel,
                        homeViewModel = homeViewModel,
                        onNavigateTab = { selectedTab = it }
                    )
                }
            }
        } else {
            // Compact Phone Layout with Bottom Navigation Bar & Overflow Action Drawer
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                EternoLogoMark()
                                Column(horizontalAlignment = Alignment.Start) {
                                    Text(
                                        text = "Eterno Prospect AI",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkGrayText
                                        )
                                    )
                                    Text(
                                        text = "Nova AI (${currentLanguage.split(" ").firstOrNull() ?: "EN"} | ${currentCurrency.split(" ").firstOrNull() ?: "₦"})",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText, fontSize = 10.sp)
                                    )
                                }
                            }
                        },
                        actions = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                QuickHeaderActions(
                                    currentLanguage = currentLanguage,
                                    currentCurrency = currentCurrency,
                                    isLangMenuOpen = isLangMenuOpen,
                                    isCurrencyMenuOpen = isCurrencyMenuOpen,
                                    onOpenLang = { isLangMenuOpen = true },
                                    onOpenCurrency = { isCurrencyMenuOpen = true },
                                    onDismissLang = { isLangMenuOpen = false },
                                    onDismissCurrency = { isCurrencyMenuOpen = false },
                                    onSelectLang = { lang ->
                                        appSettingsViewModel.setLanguage(lang)
                                        isLangMenuOpen = false
                                    },
                                    onSelectCurrency = { curr ->
                                        appSettingsViewModel.setCurrency(curr)
                                        isCurrencyMenuOpen = false
                                    }
                                )

                                Box {
                                    IconButton(onClick = { isOverflowMenuOpen = true }) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "More Options", tint = DarkGrayText)
                                    }

                                    DropdownMenu(
                                        expanded = isOverflowMenuOpen,
                                        onDismissRequest = { isOverflowMenuOpen = false }
                                    ) {
                                        Text(
                                            text = "Secondary Workspaces",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MediumGrayText,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                        HorizontalDivider(color = LightGrayBorder)
                                        allTabs.filter { !it.isPrimary }.forEach { tab ->
                                            DropdownMenuItem(
                                                text = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(tab.selectedIcon, contentDescription = null, tint = EternoSkyBlue, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        Text(tab.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                    }
                                                },
                                                onClick = {
                                                    selectedTab = tab
                                                    isOverflowMenuOpen = false
                                                },
                                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFFFCFEFF))
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = Color(0xFFFCFEFF),
                        tonalElevation = 8.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        primaryTabs.forEach { tab ->
                            val isSelected = selectedTab.route == tab.route
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EternoNavy,
                                    selectedTextColor = EternoNavy,
                                    indicatorColor = Color(0xFFE6F7FF),
                                    unselectedIconColor = MediumGrayText,
                                    unselectedTextColor = MediumGrayText
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                ScreenContent(
                    selectedTab = selectedTab,
                    innerPadding = innerPadding,
                    viewModel = viewModel,
                    discoveryViewModel = discoveryViewModel,
                    novaCoreViewModel = novaCoreViewModel,
                    sprint5ViewModel = sprint5ViewModel,
                    sprint6ViewModel = sprint6ViewModel,
                    sprint7ViewModel = sprint7ViewModel,
                    sprint8ViewModel = sprint8ViewModel,
                    homeViewModel = homeViewModel,
                    onNavigateTab = { selectedTab = it }
                )
            }
        }
    }
}

@Composable
private fun QuickHeaderActions(
    currentLanguage: String,
    currentCurrency: String,
    isLangMenuOpen: Boolean,
    isCurrencyMenuOpen: Boolean,
    onOpenLang: () -> Unit,
    onOpenCurrency: () -> Unit,
    onDismissLang: () -> Unit,
    onDismissCurrency: () -> Unit,
    onSelectLang: (String) -> Unit,
    onSelectCurrency: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box {
            IconButton(
                onClick = onOpenCurrency,
                modifier = Modifier.testTag("currency_selector_button")
            ) {
                Icon(
                    Icons.Default.MonetizationOn,
                    contentDescription = "Currency Selection Menu",
                    tint = EternoYellow
                )
            }

            DropdownMenu(
                expanded = isCurrencyMenuOpen,
                onDismissRequest = onDismissCurrency
            ) {
                Text(
                    text = "Preferred Currency",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MediumGrayText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
                HorizontalDivider(color = LightGrayBorder)
                PreferenceKeys.SUPPORTED_CURRENCIES.forEach { curr ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = curr,
                                    fontSize = 13.sp,
                                    fontWeight = if (curr == currentCurrency) FontWeight.Bold else FontWeight.Normal,
                                    color = if (curr == currentCurrency) EternoSuccess else DarkGrayText
                                )
                                if (curr == currentCurrency) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = EternoSuccess,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onClick = { onSelectCurrency(curr) }
                    )
                }
            }
        }

        Box {
            IconButton(
                onClick = onOpenLang,
                modifier = Modifier.testTag("language_selector_button")
            ) {
                Icon(
                    Icons.Default.Language,
                    contentDescription = "Language Selection Menu",
                    tint = EternoSkyBlue
                )
            }

            DropdownMenu(
                expanded = isLangMenuOpen,
                onDismissRequest = onDismissLang
            ) {
                Text(
                    text = "System Language",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MediumGrayText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
                HorizontalDivider(color = LightGrayBorder)
                PreferenceKeys.SUPPORTED_LANGUAGES.forEach { lang ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = lang,
                                    fontSize = 13.sp,
                                    fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Normal,
                                    color = if (lang == currentLanguage) EternoSkyBlue else DarkGrayText
                                )
                                if (lang == currentLanguage) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = EternoSkyBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        onClick = { onSelectLang(lang) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveAiStatusPill() {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = EmeraldGreenContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, EternoSuccess.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(EternoSuccess)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Live AI",
                color = EternoSuccess,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun ScreenContent(
    selectedTab: NavigationTab,
    innerPadding: PaddingValues,
    viewModel: EternoViewModel,
    discoveryViewModel: DiscoveryViewModel,
    novaCoreViewModel: NovaCoreViewModel,
    sprint5ViewModel: Sprint5ViewModel,
    sprint6ViewModel: Sprint6ViewModel,
    sprint7ViewModel: Sprint7ViewModel,
    sprint8ViewModel: Sprint8ViewModel,
    homeViewModel: HomeViewModel,
    onNavigateTab: (NavigationTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        Crossfade(
            targetState = selectedTab,
            animationSpec = tween(300),
            label = "tab_crossfade"
        ) { currentTab ->
            when (currentTab) {
                NavigationTab.Home -> HomeScreen(
                    viewModel = viewModel,
                    discoveryViewModel = discoveryViewModel,
                    homeViewModel = homeViewModel,
                    onNavigateToDiscover = { onNavigateTab(NavigationTab.Discover) },
                    onNavigateToOpportunities = { onNavigateTab(NavigationTab.Opportunities) },
                    onNavigateToFollowUps = { onNavigateTab(NavigationTab.FollowUps) },
                    onNavigateToAIChat = { onNavigateTab(NavigationTab.AIChat) }
                )
                NavigationTab.Discover -> DiscoverScreen(viewModel = viewModel, discoveryViewModel = discoveryViewModel)
                NavigationTab.Intelligence -> OpportunityIntelligenceDashboard(sprint5ViewModel = sprint5ViewModel)
                NavigationTab.Analytics -> AnalyticsExecutiveScreen(viewModel = sprint8ViewModel)
                NavigationTab.Suite -> CommunicationSuiteScreen(sprint6ViewModel = sprint6ViewModel, discoveryViewModel = discoveryViewModel)
                NavigationTab.AIChat -> AIChatScreen(viewModel = viewModel)
                NavigationTab.Opportunities -> OpportunityScreen(viewModel = viewModel)
                NavigationTab.FollowUps -> FollowUpScreen(viewModel = viewModel)
                NavigationTab.NovaCore -> NovaCoreScreen(viewModel = novaCoreViewModel)
                NavigationTab.Settings -> ModulesScreen(
                    viewModel = viewModel,
                    novaCoreViewModel = novaCoreViewModel,
                    onNavigateToNovaCore = { onNavigateTab(NavigationTab.NovaCore) }
                )
            }
        }
    }
}

@Composable
private fun EternoLogoMark() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = EternoNavy,
        shadowElevation = 2.dp,
        modifier = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(
                        color = EternoSkyBlue,
                        shape = RoundedCornerShape(8.dp)
                    )
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .offset(x = 4.dp, y = (-4).dp)
                    .background(
                        color = EternoYellow,
                        shape = RoundedCornerShape(6.dp)
                    )
            )
        }
    }
}
