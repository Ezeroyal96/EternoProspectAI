package com.example.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import com.example.util.AppPreferences
import com.example.util.PreferenceKeys

const val KEY_ONBOARDING_COMPLETED = "onboarding_completed_v1"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onOnboardingFinished: () -> Unit
) {
    val context = LocalContext.current
    var currentStep by remember { mutableStateOf(0) } // 0: Welcome, 1: Nova Intro, 2: Config, 3: Tour

    fun completeOnboarding() {
        val prefs = context.getSharedPreferences(PreferenceKeys.PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).apply()
        onOnboardingFinished()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Eterno Prospect AI — First-Run Setup",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                actions = {
                    TextButton(onClick = { completeOnboarding() }) {
                        Text(
                            text = "Skip Tour",
                            color = RoyalBluePrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureWhiteSurface
                )
            )
        },
        bottomBar = {
            Surface(
                color = PureWhiteSurface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Back")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(80.dp))
                    }

                    // Progress Dots
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(4) { index ->
                            Box(
                                modifier = Modifier
                                    .size(if (index == currentStep) 10.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index == currentStep) RoyalBluePrimary
                                        else LightGrayBorder
                                    )
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (currentStep < 3) {
                                currentStep++
                            } else {
                                completeOnboarding()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            if (currentStep == 3) "Get Started" else "Next",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        containerColor = SoftWhiteBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (currentStep) {
                0 -> WelcomeStep(onNext = { currentStep = 1 })
                1 -> NovaIntroStep()
                2 -> ConfigurationStep()
                3 -> TourStep(onComplete = { completeOnboarding() })
            }
        }
    }
}

@Composable
private fun WelcomeStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(RoyalBluePrimary, DarkNavyHeader)
                    )
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_eterno_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            color = EmeraldGreenContainer,
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = "Eterno Tech Internal App v1.0",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SuccessGreen,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome, Anthony!",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DarkGrayText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Eterno Prospect AI is your autonomous B2B sales intelligence and executive operations suite, built specifically for Eterno Tech.",
            fontSize = 14.sp,
            color = MediumGrayText,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Stars,
                        contentDescription = null,
                        tint = AmberAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Anthony's AI Command Center",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DarkGrayText
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "• Pre-configured profile: Anthony (Lead Executive)\n• Primary Market: West Africa B2B Tech & Enterprise\n• Target Services: AI Automation, Web Engineering, Cloud Modernization",
                    fontSize = 12.sp,
                    color = MediumGrayText,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun NovaIntroStep() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Meet Nova",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGrayText
        )

        Text(
            text = "Your Autonomous AI Sales & Operations Partner",
            fontSize = 13.sp,
            color = RoyalBluePrimary,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(20.dp))

        val capabilities = listOf(
            Triple(
                Icons.Default.Radar,
                "Market & Prospect Discovery",
                "Automated web search, tech stack telemetry, and lead scoring across Nigeria & global targets."
            ),
            Triple(
                Icons.Default.Description,
                "Proposal Engineering",
                "Drafts bespoke engineering proposals, SLAs, and scope documents tailored to Eterno Tech."
            ),
            Triple(
                Icons.Default.Psychology,
                "Shared AI Memory",
                "Learns from previous client conversations, objections, and deal wins to refine future pitches."
            ),
            Triple(
                Icons.Default.Equalizer,
                "Executive Analytics",
                "Real-time pipeline calculations, revenue forecasting, and executive goal tracking."
            )
        )

        capabilities.forEach { (icon, title, desc) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(RoyalBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = RoyalBluePrimary, modifier = Modifier.size(20.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = desc, fontSize = 12.sp, color = MediumGrayText, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfigurationStep() {
    val context = LocalContext.current
    val selectedLanguage by AppPreferences.selectedLanguage.collectAsState()
    var isLanguageMenuExpanded by remember { mutableStateOf(false) }

    val selectedCurrency by AppPreferences.selectedCurrency.collectAsState()
    var isCurrencyMenuExpanded by remember { mutableStateOf(false) }

    var workingHours by remember { mutableStateOf("8:00 AM - 6:00 PM") }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var offlineBackupEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Eterno Tech Configuration",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGrayText
        )

        Text(
            text = "Confirm workspace preferences and language defaults",
            fontSize = 13.sp,
            color = MediumGrayText
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Preferred Language Selection Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, RoyalBluePrimary.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Language,
                        contentDescription = "Language Selector Menu",
                        tint = RoyalBluePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Default System Language",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DarkGrayText
                    )
                }

                Text(
                    text = "Select preferred operating language for Nova AI and Executive Reports",
                    fontSize = 11.sp,
                    color = MediumGrayText,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { isLanguageMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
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
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = selectedLanguage,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGrayText
                                )
                            }
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = "Open Language Menu",
                                tint = MediumGrayText
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isLanguageMenuExpanded,
                        onDismissRequest = { isLanguageMenuExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        Text(
                            text = "Select Preferred Language",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MediumGrayText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                        Divider(color = LightGrayBorder)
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
                                            fontWeight = if (lang == selectedLanguage) FontWeight.Bold else FontWeight.Normal,
                                            color = if (lang == selectedLanguage) RoyalBluePrimary else DarkGrayText
                                        )
                                        if (lang == selectedLanguage) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = RoyalBluePrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    AppPreferences.setLanguage(lang)
                                    isLanguageMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Working Hours & Schedule",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DarkGrayText
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = workingHours,
                    onValueChange = { workingHours = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Default Currency (Default: Nigerian Naira - ₦ NGN)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DarkGrayText
                )
                Spacer(modifier = Modifier.height(6.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { isCurrencyMenuExpanded = true },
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
                                    Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedCurrency,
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
                        expanded = isCurrencyMenuExpanded,
                        onDismissRequest = { isCurrencyMenuExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        Text(
                            text = "Select Preferred Currency",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MediumGrayText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                        Divider(color = LightGrayBorder)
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
                                            fontWeight = if (curr == selectedCurrency) FontWeight.Bold else FontWeight.Normal,
                                            color = if (curr == selectedCurrency) SuccessGreen else DarkGrayText
                                        )
                                        if (curr == selectedCurrency) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = SuccessGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    AppPreferences.setCurrency(curr)
                                    isCurrencyMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, LightGrayBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Follow-up & Reminders", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                        Text("Receive local alerts for due follow-up tasks", fontSize = 11.sp, color = MediumGrayText)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = RoyalBluePrimary)
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 10.dp), color = LightGrayBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Local Data Backup", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkGrayText)
                        Text("Auto-save JSON snapshot to internal device storage", fontSize = 11.sp, color = MediumGrayText)
                    }
                    Switch(
                        checked = offlineBackupEnabled,
                        onCheckedChange = { offlineBackupEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = SuccessGreen)
                    )
                }
            }
        }
    }
}

@Composable
private fun TourStep(onComplete: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Quick Tour",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGrayText
        )

        Text(
            text = "Four key hubs to power your daily sales workflow",
            fontSize = 13.sp,
            color = RoyalBluePrimary,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(20.dp))

        val hubs = listOf(
            Triple("1. Mission Control", Icons.Default.Dashboard, "Daily executive briefing, high-priority tasks, and quick actions."),
            Triple("2. Discovery Engine", Icons.Default.Search, "Search target businesses, analyze tech stacks, and review lead scores."),
            Triple("3. Opportunity & Proposals", Icons.Default.Handshake, "Track active pipeline deals and generate tailored proposals with Nova."),
            Triple("4. Executive Analytics", Icons.Default.BarChart, "Revenue forecasts, executive goals, and AI-driven growth insights.")
        )

        hubs.forEach { (name, icon, desc) ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PureWhiteSurface)
                    .border(1.dp, LightGrayBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = RoyalBluePrimary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGrayText)
                        Text(text = desc, fontSize = 11.sp, color = MediumGrayText)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Complete Tour & Launch App", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}
