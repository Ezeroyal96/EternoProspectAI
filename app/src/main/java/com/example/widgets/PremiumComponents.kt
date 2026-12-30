package com.example.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PureWhiteSurface,
    borderColor: Color = LightGrayBorder,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, spotColor = EternoNavy.copy(alpha = 0.12f))
            .clip(shape),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun DashboardCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    PremiumCard(modifier = modifier) {
        if (title != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkGrayText
                        )
                    )
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText)
                        )
                    }
                }
                if (trailing != null) {
                    trailing()
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
        content()
    }
}

@Composable
fun AnalyticsCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    DashboardCard(title = title, subtitle = subtitle, modifier = modifier, content = content)
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    detail: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    KPIStatCard(title = title, value = value, detail = detail, icon = icon, accent = accent, modifier = modifier)
}

@Composable
fun KPIStatCard(
    title: String,
    value: String,
    detail: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    PremiumCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MediumGrayText,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = DarkGrayText
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText)
        )
    }
}

@Composable
fun AIInsightBanner(
    title: String,
    description: String,
    onActionClick: (() -> Unit)? = null,
    actionLabel: String = "Action",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = EternoNavy),
        border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EternoYellow, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 20.sp
                )
            )
            if (onActionClick != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EternoSkyBlue)
                ) {
                    Text(actionLabel, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InsightCard(
    title: String,
    value: String,
    detail: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    PremiumCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(2.dp))
                Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText))
                Spacer(modifier = Modifier.height(2.dp))
                Text(detail, style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText), maxLines = 2)
            }
        }
    }
}

@Composable
fun ModernSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search prospects, deals, or locations..."
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = MediumGrayText, fontSize = 13.sp) },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null, tint = EternoSkyBlue)
        },
        trailingIcon = {
            if (value.isNotBlank()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = MediumGrayText)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(20.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EternoSkyBlue,
            unfocusedBorderColor = LightGrayBorder,
            focusedContainerColor = Color(0xFFFAFDFF),
            unfocusedContainerColor = Color(0xFFFAFDFF)
        ),
        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
    )
}

@Composable
fun SearchFilterChips(
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(categories) { cat ->
            val isSelected = cat == selectedCategory
            FilterChip(
                selected = isSelected,
                onClick = { onSelectCategory(cat) },
                label = { Text(cat, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EternoNavy,
                    selectedLabelColor = Color.White,
                    containerColor = PureWhiteSurface,
                    labelColor = DarkGrayText
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) EternoNavy else LightGrayBorder
                )
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DarkGrayText
                )
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText)
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PremiumStatusBadge(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    StatusBadge(text = text, accent = accent, modifier = modifier)
}

@Composable
fun PremiumStatusBadge(
    label: String,
    isValid: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (isValid) EternoSuccess else EternoError
    StatusBadge(text = if (isValid) "$label: OK" else "$label: No", accent = accent, modifier = modifier)
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Default.SearchOff,
    action: (@Composable () -> Unit)? = null
) {
    PremiumCard(containerColor = Color(0xFFFCFEFF), borderColor = EternoSkyBlue.copy(alpha = 0.18f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(EternoSkyBlue.copy(alpha = 0.18f), EternoYellow.copy(alpha = 0.16f)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = EternoNavy, modifier = Modifier.size(28.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText),
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = MediumGrayText),
                textAlign = TextAlign.Center
            )
            if (action != null) {
                action()
            }
        }
    }
}

@Composable
fun ErrorStateCard(
    title: String,
    subtitle: String,
    onRetry: (() -> Unit)? = null
) {
    PremiumCard(borderColor = EternoError.copy(alpha = 0.25f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = EternoError, modifier = Modifier.size(28.dp))
            Text(title, style = MaterialTheme.typography.titleMedium.copy(color = DarkGrayText, fontWeight = FontWeight.Bold))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(color = MediumGrayText), textAlign = TextAlign.Center)
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = EternoNavy)
                ) {
                    Text("Retry", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LoadingSkeletonCard() {
    LoadingSkeleton()
}

@Composable
fun LoadingSkeleton(modifier: Modifier = Modifier) {
    PremiumCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE2E8F0))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF1F5F9))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF1F5F9))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC))
            )
        }
    }
}

@Composable
fun ActionTile(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color = EternoSkyBlue,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFFCFEFF),
        border = BorderStroke(1.dp, LightGrayBorder),
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = DarkGrayText))
                Spacer(modifier = Modifier.height(2.dp))
                Text(description, style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MediumGrayText, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ActionTile(title = title, description = subtitle, icon = icon, onClick = onClick, modifier = modifier)
}

@Composable
fun BusinessScoreCard(
    score: Int,
    label: String = "Opportunity Match Score",
    modifier: Modifier = Modifier
) {
    val (accent, text) = when {
        score >= 85 -> EternoSuccess to "High Match"
        score >= 70 -> EternoSkyBlue to "Qualified Match"
        else -> EternoWarning to "Moderate Match"
    }

    PremiumCard(modifier = modifier, containerColor = accent.copy(alpha = 0.06f), borderColor = accent.copy(alpha = 0.25f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MediumGrayText, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(2.dp))
                Text(text, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText))
            }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text("$score%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = accent))
            }
        }
    }
}

@Composable
fun ProspectCard(
    name: String,
    category: String,
    rating: Double,
    reviews: Int,
    location: String,
    leadScore: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val elevation by animateDpAsState(if (isHovered) 12.dp else 4.dp, label = "prospectCardElevation")
    val scale by animateFloatAsState(if (isHovered) 1.02f else 1f, label = "prospectCardScale")

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFFCFEFF),
        border = BorderStroke(1.dp, LightGrayBorder),
        shadowElevation = elevation,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = if (isHovered) -2f else 0f
            }
            .hoverable(interactionSource)
            .shadow(elevation = elevation, shape = RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("$category • $location", style = MaterialTheme.typography.bodySmall.copy(color = MediumGrayText))
                }
                StatusBadge(text = "Score $leadScore", accent = EternoSkyBlue)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = EternoYellow, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("$rating ($reviews reviews)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGrayText)
            }
        }
    }
}

@Composable
fun FloatingActionPanel(
    visible: Boolean,
    title: String,
    onPrimaryClick: () -> Unit,
    primaryLabel: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = EternoNavy,
            shadowElevation = 8.dp,
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPrimaryClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EternoSkyBlue)
                    ) {
                        Text(primaryLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = EternoNavy),
        border = BorderStroke(1.dp, LightGrayBorder)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun FilterChipRow(
    items: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    SearchFilterChips(categories = items, selectedCategory = selected, onSelectCategory = onSelect)
}

@Composable
fun PremiumSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String = "Search prospects, industries, or cities"
) {
    ModernSearchBar(value = value, onValueChange = onValueChange, modifier = modifier, placeholder = hint)
}

@Composable
fun EternoBusinessCard(
    businessName: String,
    industry: String,
    rating: Double,
    address: String,
    website: String,
    phone: String,
    leadScore: Int,
    aiRecommendation: String,
    estimatedValue: String,
    bestContactPlatform: String,
    onView: () -> Unit,
    onSave: () -> Unit,
    onAnalyze: () -> Unit,
    onGenerateProposal: () -> Unit,
    onCreateQuote: () -> Unit,
    onScheduleFollowUp: () -> Unit
) {
    PremiumCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = businessName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkGrayText)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = industry, style = MaterialTheme.typography.bodyMedium.copy(color = MediumGrayText))
                }
                StatusBadge(text = "Lead $leadScore", accent = EternoSkyBlue)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = EternoYellow, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "$rating/5", fontWeight = FontWeight.Bold, color = DarkGrayText)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = aiRecommendation, style = MaterialTheme.typography.bodySmall.copy(color = EternoSuccess, fontWeight = FontWeight.Bold))
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Address: $address", style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText))
                Text("Website: $website", style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText))
                Text("Phone: $phone", style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText))
                Text("Estimated Value: $estimatedValue", style = MaterialTheme.typography.bodySmall.copy(color = EternoNavy, fontWeight = FontWeight.Bold))
                Text("Best Contact: $bestContactPlatform", style = MaterialTheme.typography.bodySmall.copy(color = DarkGrayText))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrimaryActionButton("View", onView, modifier = Modifier.weight(1f))
                SecondaryActionButton("Save", onSave, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryActionButton("Analyse", onAnalyze, modifier = Modifier.weight(1f))
                SecondaryActionButton("Proposal", onGenerateProposal, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryActionButton("Quote", onCreateQuote, modifier = Modifier.weight(1f))
                SecondaryActionButton("Follow-up", onScheduleFollowUp, modifier = Modifier.weight(1f))
            }
        }
    }
}
