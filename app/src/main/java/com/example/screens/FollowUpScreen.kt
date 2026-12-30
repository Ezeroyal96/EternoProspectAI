package com.example.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.FollowUp
import com.example.ui.theme.*
import com.example.viewmodel.EternoViewModel
import com.example.widgets.*

@Composable
fun FollowUpScreen(viewModel: EternoViewModel) {
    val followUps by viewModel.followUps.collectAsState()

    var selectedFilter by remember { mutableStateOf("Pending") }
    var showScheduleDialog by remember { mutableStateOf(false) }

    val filteredFollowUps = remember(followUps, selectedFilter) {
        when (selectedFilter) {
            "Pending" -> followUps.filter { !it.completed }
            "Completed" -> followUps.filter { it.completed }
            else -> followUps
        }
    }

    Scaffold(
        containerColor = SoftWhiteBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showScheduleDialog = true },
                containerColor = EternoNavy,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("schedule_followup_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Schedule Follow-up", tint = EternoYellow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Schedule Task", fontWeight = FontWeight.Bold)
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
            // Header Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = EternoNavy),
                    border = BorderStroke(1.dp, EternoSkyBlue.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Task & Follow-up Workspace", color = Color.White, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                            StatusBadge(text = "${filteredFollowUps.size} Active", accent = EternoSkyBlue)
                        }
                        Text("Action items and automated reminders managed by Nova AI", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                SearchFilterChips(
                    categories = listOf("Pending", "Completed", "All"),
                    selectedCategory = selectedFilter,
                    onSelectCategory = { selectedFilter = it }
                )
            }

            if (filteredFollowUps.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No follow-ups in this view",
                        subtitle = "Your upcoming tasks will appear here as outreach actions are scheduled or completed.",
                        icon = Icons.Default.Event,
                        action = {
                            Button(
                                onClick = { showScheduleDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Schedule Task", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            } else {
                items(filteredFollowUps, key = { it.id }) { item ->
                    FollowUpCardItem(
                        item = item,
                        onToggleCompletion = {
                            viewModel.toggleFollowUp(item.id, item.completed)
                        }
                    )
                }
            }
        }
    }

    if (showScheduleDialog) {
        ScheduleFollowUpDialog(
            onDismiss = { showScheduleDialog = false },
            onConfirm = { name, title, prio, due ->
                viewModel.addFollowUpTask(name, title, prio, due)
                showScheduleDialog = false
            }
        )
    }
}

@Composable
fun FollowUpCardItem(
    item: FollowUp,
    onToggleCompletion: () -> Unit
) {
    val priorityColor = when (item.priority) {
        "High" -> EternoError
        "Medium" -> EternoWarning
        else -> EternoSuccess
    }

    PremiumCard(borderColor = if (item.completed) LightGrayBorder else priorityColor.copy(alpha = 0.3f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.completed,
                onCheckedChange = { onToggleCompletion() },
                colors = CheckboxDefaults.colors(checkedColor = EternoSuccess),
                modifier = Modifier.testTag("followup_checkbox_${item.id}")
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.prospectName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EternoSkyBlue
                    )
                    StatusBadge(text = item.priority, accent = priorityColor)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGrayText,
                    textDecoration = if (item.completed) TextDecoration.LineThrough else null
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MediumGrayText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.dueDate,
                        fontSize = 11.sp,
                        color = MediumGrayText,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (item.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.notes,
                        fontSize = 11.sp,
                        color = MediumGrayText,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
fun ScheduleFollowUpDialog(
    onDismiss: () -> Unit,
    onConfirm: (prospectName: String, title: String, priority: String, dueDate: String) -> Unit
) {
    var prospectName by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("High") }
    var dueDate by remember { mutableStateOf("Today, 3:00 PM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Follow-Up Task", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = prospectName,
                    onValueChange = { prospectName = it },
                    label = { Text("Prospect / Client Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Action Item / Goal") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date / Time") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(prospectName, title, priority, dueDate) },
                enabled = prospectName.isNotBlank() && title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EternoNavy),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Schedule Task", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
