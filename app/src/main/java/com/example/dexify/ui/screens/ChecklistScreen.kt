package com.example.dexify.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dexify.data.PrefsManager
import com.example.dexify.data.Task
import com.example.dexify.ui.components.*
import com.example.dexify.ui.theme.DS
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.Canvas

@Composable
fun ChecklistScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { PrefsManager(context) }

    var tasks by remember { mutableStateOf(prefs.loadTasks()) }
    var newTaskTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Daily") }
    var activeFilter by remember { mutableStateOf("All") }
    var showStreak by remember { mutableStateOf(false) }

    val userName = remember { prefs.userName ?: "Your" }
    val categories = listOf("Daily", "Work", "Personal")
    val filters = listOf("All", "Daily", "Work", "Personal")

    val filteredTasks = if (activeFilter == "All") tasks else tasks.filter { it.category == activeFilter }
    val completedCount = tasks.count { it.isCompleted }
    val progress = if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size

    fun saveTasks() {
        prefs.saveTasks(tasks)
        prefs.lastResetDate = System.currentTimeMillis()
    }

    // Daily reset check
    LaunchedEffect(Unit) {
        val lastReset = prefs.lastResetDate
        if (lastReset > 0) {
            val cal = Calendar.getInstance()
            val today = cal.get(Calendar.DAY_OF_YEAR)
            cal.timeInMillis = lastReset
            val lastDay = cal.get(Calendar.DAY_OF_YEAR)
            if (today != lastDay) {
                tasks = tasks.map { task ->
                    if (task.category == "Daily") task.copy(isCompleted = false, status = "Ongoing")
                    else task
                }
                saveTasks()
            }
        }
    }

    val formattedDate = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    }

    if (showStreak) {
        TaskStreakSheet(
            onDismiss = { showStreak = false }
        )
    }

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
                title = "$userName Tasks",
                subtitle = formattedDate,
                onBack = {
                    onBack()
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = DS.Spacing.sm.dp),
                verticalArrangement = Arrangement.spacedBy(DS.Spacing.lg.dp)
            ) {
                // Progress summary
                DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "$completedCount of ${tasks.size}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = DS.Colors.textPrimary
                            )
                            Text(
                                "tasks completed today",
                                fontSize = 13.sp,
                                color = DS.Colors.textSecondary
                            )
                        }
                        // Circular progress
                        Box(
                            modifier = Modifier.size(56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(56.dp)) {
                                drawCircle(
                                    color = DS.Colors.border,
                                    style = Stroke(width = 4.dp.toPx())
                                )
                                drawArc(
                                    color = DS.Colors.success,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                "${(progress * 100).toInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DS.Colors.textPrimary
                            )
                        }
                    }
                    if (tasks.isNotEmpty()) {
                        Spacer(Modifier.height(DS.Spacing.sm.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = DS.Colors.success,
                            trackColor = DS.Colors.border,
                        )
                    }
                }

                // Add task input
                DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
                    SectionHeader("New Task", icon = Icons.Default.AddCircle)
                    Spacer(Modifier.height(DS.Spacing.sm.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
                    ) {
                        Box(Modifier.weight(1f)) {
                            DexTextField(
                                placeholder = "What do you need to do?",
                                value = newTaskTitle,
                                onValueChange = { newTaskTitle = it }
                            )
                        }
                        IconButton(
                            onClick = {
                                val trimmed = newTaskTitle.trim()
                                if (trimmed.isNotEmpty()) {
                                    tasks = tasks + Task(title = trimmed, category = selectedCategory)
                                    newTaskTitle = ""
                                    saveTasks()
                                }
                            },
                            enabled = newTaskTitle.trim().isNotEmpty()
                        ) {
                            Icon(
                                Icons.Default.ArrowCircleUp,
                                contentDescription = "Add",
                                tint = if (newTaskTitle.trim().isNotEmpty()) DS.Colors.accent else DS.Colors.textMuted,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(DS.Spacing.sm.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = {
                                    Text(cat, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DS.Colors.accent,
                                    selectedLabelColor = Color.White,
                                    containerColor = DS.Colors.surfaceElevated,
                                    labelColor = DS.Colors.textSecondary
                                ),
                                shape = RoundedCornerShape(DS.Radius.pill.dp),
                                border = null
                            )
                        }
                    }
                }

                // Filter bar
                Column {
                    SectionHeader(
                        title = "Tasks",
                        icon = Icons.Default.FormatListBulleted,
                    )
                    Spacer(Modifier.height(DS.Spacing.sm.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp),
                        contentPadding = PaddingValues(horizontal = DS.Spacing.md.dp)
                    ) {
                        items(filters) { f ->
                            FilterChip(
                                selected = activeFilter == f,
                                onClick = { activeFilter = f },
                                label = {
                                    Text(f, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DS.Colors.accent,
                                    selectedLabelColor = Color.White,
                                    containerColor = DS.Colors.surface,
                                    labelColor = DS.Colors.textSecondary
                                ),
                                shape = RoundedCornerShape(DS.Radius.pill.dp),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = activeFilter == f,
                                    borderColor = DS.Colors.border,
                                    selectedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }
                }

                // Task list
                if (filteredTasks.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = DS.Spacing.xxl.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = DS.Colors.textMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(DS.Spacing.sm.dp))
                        Text(
                            "No tasks here",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = DS.Colors.textMuted
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = DS.Spacing.md.dp),
                        verticalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
                    ) {
                        filteredTasks.forEach { task ->
                            TaskRow(
                                task = task,
                                onToggle = {
                                    tasks = tasks.map {
                                        if (it.id == task.id) it.copy(
                                            isCompleted = !it.isCompleted,
                                            status = if (!it.isCompleted) "Completed" else "Ongoing"
                                        ) else it
                                    }
                                    saveTasks()
                                },
                                onDelete = {
                                    tasks = tasks.filter { it.id != task.id }
                                    saveTasks()
                                },
                                onStatusChange = { newStatus ->
                                    tasks = tasks.map {
                                        if (it.id == task.id) it.copy(
                                            status = newStatus,
                                            isCompleted = newStatus == "Completed"
                                        ) else it
                                    }
                                    saveTasks()
                                }
                            )
                        }
                    }
                }

                // Streak link
                DexCard(
                    modifier = Modifier
                        .padding(horizontal = DS.Spacing.md.dp)
                        .clickable { showStreak = true }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = DS.Colors.warning
                        )
                        Spacer(Modifier.width(DS.Spacing.sm.dp))
                        Text(
                            "View Weekly Streak",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DS.Colors.textPrimary
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = DS.Colors.textMuted
                        )
                    }
                }

                Spacer(Modifier.height(DS.Spacing.xxl.dp))
            }
        }
    }
}

@Composable
private fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onStatusChange: (String) -> Unit
) {
    val statusColor = when (task.status) {
        "Completed" -> DS.Colors.success
        "Ongoing" -> DS.Colors.warning
        else -> DS.Colors.textMuted
    }
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DS.Radius.md.dp))
            .background(DS.Colors.surface)
            .border(
                1.dp,
                if (task.isCompleted) DS.Colors.success.copy(alpha = 0.3f) else DS.Colors.border,
                RoundedCornerShape(DS.Radius.md.dp)
            )
            .padding(horizontal = DS.Spacing.md.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
    ) {
        IconButton(onClick = onToggle, modifier = Modifier.size(24.dp)) {
            Icon(
                if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Toggle",
                tint = if (task.isCompleted) DS.Colors.success else DS.Colors.textMuted,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            task.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = if (task.isCompleted) DS.Colors.textMuted else DS.Colors.textPrimary,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier.weight(1f)
        )

        Text(
            task.category,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = DS.Colors.textMuted,
            modifier = Modifier
                .clip(RoundedCornerShape(DS.Radius.pill.dp))
                .background(DS.Colors.surfaceElevated)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )

        Box {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(statusColor)
                    .clickable { showMenu = true }
            )
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                containerColor = DS.Colors.surfaceElevated
            ) {
                DropdownMenuItem(
                    text = { Text("Completed", color = DS.Colors.textPrimary) },
                    onClick = { onStatusChange("Completed"); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text("Ongoing", color = DS.Colors.textPrimary) },
                    onClick = { onStatusChange("Ongoing"); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text("Not today", color = DS.Colors.textPrimary) },
                    onClick = { onStatusChange("Not today"); showMenu = false }
                )
                HorizontalDivider(color = DS.Colors.border)
                DropdownMenuItem(
                    text = { Text("Delete", color = DS.Colors.danger) },
                    leadingIcon = {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = DS.Colors.danger)
                    },
                    onClick = { onDelete(); showMenu = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskStreakSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { PrefsManager(context) }
    val orderedDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var streaks by remember { mutableStateOf(prefs.loadTaskStreaks()) }
    val streakCount = streaks.values.count { it }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DS.Colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DS.Spacing.md.dp)
                .padding(bottom = DS.Spacing.xl.dp)
        ) {
            DexCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            "$streakCount",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black,
                            color = DS.Colors.warning
                        )
                        Text(
                            "days this week",
                            fontSize = 14.sp,
                            color = DS.Colors.textSecondary
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = DS.Colors.warning.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Spacer(Modifier.height(DS.Spacing.lg.dp))
            DexCard {
                SectionHeader("Weekly Progress", icon = Icons.Default.CalendarMonth)
                Spacer(Modifier.height(DS.Spacing.sm.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    orderedDays.forEach { day ->
                        val checked = streaks[day] == true
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                streaks = streaks.toMutableMap().apply { this[day] = !checked }
                                prefs.saveTaskStreaks(streaks)
                            }
                        ) {
                            Text(
                                day.first().toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (checked) Color.White else DS.Colors.textMuted
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (checked) DS.Colors.warning else DS.Colors.surfaceElevated
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (checked) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
