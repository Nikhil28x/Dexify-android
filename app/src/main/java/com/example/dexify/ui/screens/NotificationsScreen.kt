package com.example.dexify.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dexify.data.GoalCategory
import com.example.dexify.data.GoalItem
import com.example.dexify.data.PrefsManager
import com.example.dexify.notifications.NotificationHelper
import com.example.dexify.ui.components.*
import com.example.dexify.ui.theme.DS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { PrefsManager(context) }

    var goals by remember { mutableStateOf(prefs.loadGoals()) }
    var showAddGoal by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }

    fun saveGoals() { prefs.saveGoals(goals) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DS.Colors.background, Color(0xFF13131F))
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            DexNavBar(
                title = "Goals",
                subtitle = "Track your consistency",
                onBack = onBack,
                trailingIcon = Icons.Default.Add,
                onTrailingAction = { showAddGoal = true }
            )

            // Tab bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DS.Colors.surface)
            ) {
                listOf("Goals", "Notifications").forEachIndexed { i, tab ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = i }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            tab,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selectedTab == i) DS.Colors.textPrimary else DS.Colors.textMuted
                        )
                    }
                }
            }
            // Tab indicator
            Row(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (selectedTab == 0) DS.Colors.accent else Color.Transparent)
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (selectedTab == 1) DS.Colors.accent else Color.Transparent)
                )
            }
            HorizontalDivider(color = DS.Colors.border, thickness = 1.dp)

            if (selectedTab == 0) {
                GoalsTab(
                    goals = goals,
                    onCheckIn = { goal ->
                        goals = goals.map { if (it.id == goal.id) it.checkIn() else it }
                        saveGoals()
                    }
                )
            } else {
                NotificationSettingsTab()
            }
        }
    }

    if (showAddGoal) {
        AddGoalSheet(
            onDismiss = { showAddGoal = false },
            onAdd = { goal ->
                goals = goals + goal
                saveGoals()
                showAddGoal = false
            }
        )
    }
}

@Composable
private fun GoalsTab(
    goals: List<GoalItem>,
    onCheckIn: (GoalItem) -> Unit
) {
    val overallStreak = goals.maxOfOrNull { it.currentStreak } ?: 0
    val todayDone = goals.count { it.isCheckedInToday }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = DS.Spacing.sm.dp),
        verticalArrangement = Arrangement.spacedBy(DS.Spacing.lg.dp)
    ) {
        // Summary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DS.Spacing.md.dp),
            horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
        ) {
            Box(Modifier.weight(1f)) { StatBadge(value = "$overallStreak", label = "Best Streak", color = DS.Colors.warning) }
            Box(Modifier.weight(1f)) { StatBadge(value = "${goals.size}", label = "Active Goals", color = DS.Colors.accent) }
            Box(Modifier.weight(1f)) { StatBadge(value = "$todayDone/${goals.size}", label = "Today", color = DS.Colors.success) }
        }

        if (goals.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = DS.Spacing.xxl.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.GpsFixed, contentDescription = null, tint = DS.Colors.textMuted, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(DS.Spacing.md.dp))
                Text("No goals yet", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = DS.Colors.textPrimary)
                Spacer(Modifier.height(DS.Spacing.sm.dp))
                Text(
                    "Tap + to add your first goal and start tracking consistency.",
                    fontSize = 13.sp,
                    color = DS.Colors.textSecondary,
                    modifier = Modifier.padding(horizontal = DS.Spacing.xl.dp)
                )
            }
        } else {
            goals.forEach { goal ->
                GoalCard(
                    goal = goal,
                    onCheckIn = { onCheckIn(goal) },
                    modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)
                )
            }
        }

        Spacer(Modifier.height(DS.Spacing.xl.dp))
    }
}

@Composable
private fun GoalCard(
    goal: GoalItem,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val categoryIcon = goalCategoryIcon(goal.category)

    DexCard(modifier = modifier) {
        // Header row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(goal.category.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    categoryIcon,
                    contentDescription = null,
                    tint = goal.category.color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(goal.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = DS.Colors.textPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = DS.Colors.warning,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${goal.currentStreak} day streak",
                        fontSize = 12.sp,
                        color = DS.Colors.textMuted
                    )
                }
            }
            // Check-in button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (goal.isCheckedInToday) DS.Colors.success else DS.Colors.surfaceElevated)
                    .clickable(enabled = !goal.isCheckedInToday, onClick = onCheckIn),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (goal.isCheckedInToday) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = null,
                    tint = if (goal.isCheckedInToday) Color.White else DS.Colors.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(DS.Spacing.sm.dp))

        // Progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "${goal.completedDates.size} / ${goal.targetCount} days",
                fontSize = 11.sp,
                color = DS.Colors.textMuted
            )
            Text(
                "${(goal.completionRate * 100).toInt()}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = goal.category.color
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(DS.Colors.surfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(goal.completionRate.toFloat())
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(goal.category.color)
            )
        }

        Spacer(Modifier.height(DS.Spacing.sm.dp))

        // Expand for heatmap
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Last 30 Days", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = DS.Colors.textMuted)
            Spacer(Modifier.weight(1f))
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = DS.Colors.textMuted,
                modifier = Modifier.size(11.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            ConsistencyHeatmap(goal = goal)
        }
    }
}

@Composable
private fun ConsistencyHeatmap(goal: GoalItem) {
    val dates = goal.last30DaysDates
    val today = GoalItem.dateKey(java.util.Date())

    Column(modifier = Modifier.padding(top = DS.Spacing.sm.dp)) {
        // 10 columns x 3 rows grid
        for (row in 0..2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (col in 0..9) {
                    val idx = row * 10 + col
                    if (idx < dates.size) {
                        val dateKey = dates[idx]
                        val filled = goal.completedDates.contains(dateKey)
                        val isToday = dateKey == today
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(24.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (filled) goal.category.color else DS.Colors.surfaceElevated)
                                .then(
                                    if (isToday) Modifier.border(
                                        1.5.dp,
                                        goal.category.color,
                                        RoundedCornerShape(3.dp)
                                    ) else Modifier
                                )
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            if (row < 2) Spacer(Modifier.height(4.dp))
        }

        Spacer(Modifier.height(DS.Spacing.sm.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(DS.Colors.surfaceElevated)
            )
            Spacer(Modifier.width(4.dp))
            Text("Missed", fontSize = 10.sp, color = DS.Colors.textMuted)
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(goal.category.color)
            )
            Spacer(Modifier.width(4.dp))
            Text("Completed", fontSize = 10.sp, color = DS.Colors.textMuted)
        }
    }
}

@Composable
private fun NotificationSettingsTab() {
    val context = LocalContext.current
    val prefs = remember { PrefsManager(context) }

    var taskReminderEnabled by remember { mutableStateOf(prefs.taskReminderEnabled) }
    var waterReminderEnabled by remember { mutableStateOf(prefs.waterReminderEnabled) }
    var nutritionReminderEnabled by remember { mutableStateOf(prefs.nutritionReminderEnabled) }
    var consistencyReminderEnabled by remember { mutableStateOf(prefs.consistencyReminderEnabled) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = DS.Spacing.sm.dp),
        verticalArrangement = Arrangement.spacedBy(DS.Spacing.lg.dp)
    ) {
        // Settings card
        DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
            SectionHeader("Reminders", icon = Icons.Default.Notifications)
            Spacer(Modifier.height(DS.Spacing.md.dp))

            NotifToggleRow(
                icon = Icons.Default.CheckCircle,
                title = "Task Reminder",
                subtitle = "Daily nudge to complete your tasks",
                color = DS.Colors.info,
                isOn = taskReminderEnabled,
                onToggle = {
                    taskReminderEnabled = it
                    prefs.taskReminderEnabled = it
                    NotificationHelper.scheduleTaskReminder(context, it, prefs.taskReminderHour)
                }
            )
            HorizontalDivider(color = DS.Colors.border, modifier = Modifier.padding(vertical = DS.Spacing.sm.dp))

            NotifToggleRow(
                icon = Icons.Default.WaterDrop,
                title = "Water Reminders",
                subtitle = "Every 3 hrs from 9am",
                color = DS.Colors.water,
                isOn = waterReminderEnabled,
                onToggle = {
                    waterReminderEnabled = it
                    prefs.waterReminderEnabled = it
                    NotificationHelper.scheduleWaterReminder(context, it)
                }
            )
            HorizontalDivider(color = DS.Colors.border, modifier = Modifier.padding(vertical = DS.Spacing.sm.dp))

            NotifToggleRow(
                icon = Icons.Default.Restaurant,
                title = "Nutrition Log Reminder",
                subtitle = "Nudge at 1pm to log your meals",
                color = DS.Colors.warning,
                isOn = nutritionReminderEnabled,
                onToggle = {
                    nutritionReminderEnabled = it
                    prefs.nutritionReminderEnabled = it
                    NotificationHelper.scheduleNutritionReminder(context, it)
                }
            )
            HorizontalDivider(color = DS.Colors.border, modifier = Modifier.padding(vertical = DS.Spacing.sm.dp))

            NotifToggleRow(
                icon = Icons.Default.LocalFireDepartment,
                title = "Consistency Reminder",
                subtitle = "Evening nudge to keep your streak",
                color = DS.Colors.danger,
                isOn = consistencyReminderEnabled,
                onToggle = {
                    consistencyReminderEnabled = it
                    prefs.consistencyReminderEnabled = it
                    NotificationHelper.scheduleConsistencyReminder(context, it, prefs.consistencyReminderHour)
                }
            )
        }

        Spacer(Modifier.height(DS.Spacing.xl.dp))
    }
}

@Composable
private fun NotifToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    isOn: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DS.Colors.textPrimary)
            Text(subtitle, fontSize = 11.sp, color = DS.Colors.textMuted)
        }
        Switch(
            checked = isOn,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = color,
                uncheckedThumbColor = DS.Colors.textMuted,
                uncheckedTrackColor = DS.Colors.surfaceElevated
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGoalSheet(
    onDismiss: () -> Unit,
    onAdd: (GoalItem) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var targetCount by remember { mutableIntStateOf(30) }
    var category by remember { mutableStateOf(GoalCategory.FITNESS) }
    var reminderEnabled by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DS.Colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DS.Spacing.md.dp)
                .padding(bottom = DS.Spacing.xl.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = DS.Colors.textSecondary)
                }
                Text("New Goal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DS.Colors.textPrimary)
                TextButton(
                    onClick = {
                        if (title.trim().isNotEmpty()) {
                            onAdd(
                                GoalItem(
                                    title = title.trim(),
                                    description = description,
                                    targetCount = targetCount,
                                    category = category,
                                    reminderEnabled = reminderEnabled
                                )
                            )
                        }
                    },
                    enabled = title.trim().isNotEmpty()
                ) {
                    Text(
                        "Add",
                        fontWeight = FontWeight.SemiBold,
                        color = if (title.trim().isNotEmpty()) DS.Colors.accent else DS.Colors.textMuted
                    )
                }
            }

            Spacer(Modifier.height(DS.Spacing.lg.dp))

            // Goal details
            DexCard {
                SectionHeader("Goal Details", icon = Icons.Default.Edit)
                Spacer(Modifier.height(DS.Spacing.md.dp))
                DexTextField(
                    placeholder = "Goal title (e.g. Meditate daily)",
                    value = title,
                    onValueChange = { title = it }
                )
                Spacer(Modifier.height(DS.Spacing.sm.dp))
                DexTextField(
                    placeholder = "Description (optional)",
                    value = description,
                    onValueChange = { description = it }
                )
            }

            Spacer(Modifier.height(DS.Spacing.lg.dp))

            // Category
            DexCard {
                SectionHeader("Category", icon = Icons.Default.Label)
                Spacer(Modifier.height(DS.Spacing.md.dp))

                // 3-column grid
                Column(verticalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)) {
                    GoalCategory.entries.chunked(3).forEach { rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowItems.forEach { cat ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(DS.Radius.sm.dp))
                                        .background(if (category == cat) cat.color else DS.Colors.surfaceElevated)
                                        .clickable { category = cat }
                                        .padding(vertical = DS.Spacing.sm.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        goalCategoryIcon(cat),
                                        contentDescription = null,
                                        tint = if (category == cat) Color.White else cat.color,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        cat.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (category == cat) Color.White else DS.Colors.textSecondary
                                    )
                                }
                            }
                            // Fill remaining space
                            repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(DS.Spacing.lg.dp))

            // Target
            DexCard {
                SectionHeader("Target", icon = Icons.Default.Flag)
                Spacer(Modifier.height(DS.Spacing.md.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target days", fontSize = 14.sp, color = DS.Colors.textSecondary)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { if (targetCount > 1) targetCount-- }) {
                        Icon(Icons.Default.RemoveCircle, contentDescription = null, tint = DS.Colors.textMuted, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        "$targetCount",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DS.Colors.textPrimary,
                        modifier = Modifier.widthIn(min = 36.dp)
                    )
                    IconButton(onClick = { targetCount++ }) {
                        Icon(Icons.Default.AddCircle, contentDescription = null, tint = DS.Colors.accent, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Spacer(Modifier.height(DS.Spacing.lg.dp))

            // Reminder
            DexCard {
                SectionHeader("Reminder", icon = Icons.Default.Notifications)
                Spacer(Modifier.height(DS.Spacing.md.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily reminder", fontSize = 14.sp, color = DS.Colors.textSecondary)
                    Spacer(Modifier.weight(1f))
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { reminderEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DS.Colors.accent,
                            uncheckedThumbColor = DS.Colors.textMuted,
                            uncheckedTrackColor = DS.Colors.surfaceElevated
                        )
                    )
                }
            }
        }
    }
}

fun goalCategoryIcon(category: GoalCategory): ImageVector {
    return when (category) {
        GoalCategory.HEALTH -> Icons.Default.Favorite
        GoalCategory.FITNESS -> Icons.Default.FitnessCenter
        GoalCategory.NUTRITION -> Icons.Default.Restaurant
        GoalCategory.MINDFULNESS -> Icons.Default.Psychology
        GoalCategory.PRODUCTIVITY -> Icons.Default.CheckCircle
        GoalCategory.CUSTOM -> Icons.Default.Star
    }
}
