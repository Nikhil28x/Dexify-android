package com.example.dexify.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dexify.data.PrefsManager
import com.example.dexify.data.ProgressLogEntry
import com.example.dexify.ui.components.*
import com.example.dexify.ui.theme.DS
import java.text.DateFormat
import java.util.*

@Composable
fun ProgressLogScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { PrefsManager(context) }
    val progressLogs = remember { prefs.loadProgressLog() }
    val sortedKeys = remember { progressLogs.keys.sortedDescending() }
    val totalDays = progressLogs.size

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
                title = "Progress Log",
                subtitle = "Your nutrition history",
                onBack = onBack
            )

            if (progressLogs.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(DS.Spacing.xl.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Assessment,
                        contentDescription = null,
                        tint = DS.Colors.textMuted,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(Modifier.height(DS.Spacing.md.dp))
                    Text(
                        "No logs yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DS.Colors.textPrimary
                    )
                    Spacer(Modifier.height(DS.Spacing.sm.dp))
                    Text(
                        "Complete your daily nutrition goals to start logging.",
                        fontSize = 14.sp,
                        color = DS.Colors.textSecondary,
                        modifier = Modifier.padding(horizontal = DS.Spacing.xl.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = DS.Spacing.sm.dp),
                    verticalArrangement = Arrangement.spacedBy(DS.Spacing.lg.dp)
                ) {
                    // Stats row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = DS.Spacing.md.dp),
                        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
                    ) {
                        Box(Modifier.weight(1f)) {
                            StatBadge(value = "$totalDays", label = "Days Logged", color = DS.Colors.accent)
                        }
                        Box(Modifier.weight(1f)) {
                            StatBadge(value = "$totalDays", label = "Best Streak", color = DS.Colors.warning)
                        }
                        Box(Modifier.weight(1f)) {
                            StatBadge(value = thisWeekCount(sortedKeys), label = "This Week", color = DS.Colors.success)
                        }
                    }

                    // Log entries
                    Column(verticalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)) {
                        SectionHeader("History", icon = Icons.Default.History)

                        sortedKeys.forEach { date ->
                            progressLogs[date]?.let { entry ->
                                ProgressLogEntryCard(
                                    date = date,
                                    entry = entry,
                                    modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(DS.Spacing.xl.dp))
                }
            }
        }
    }
}

@Composable
private fun ProgressLogEntryCard(
    date: String,
    entry: ProgressLogEntry,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val calorieSummary = "${entry.calories} kcal tracked"

    DexCard(modifier = modifier) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(date, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DS.Colors.textPrimary)
                Text(calorieSummary, fontSize = 12.sp, color = DS.Colors.textSecondary)
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(DS.Radius.pill.dp))
                    .background(DS.Colors.success.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = DS.Colors.success,
                    modifier = Modifier.size(14.dp)
                )
                Text("Goal Met", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DS.Colors.success)
            }
            Spacer(Modifier.width(DS.Spacing.sm.dp))
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = DS.Colors.textMuted,
                modifier = Modifier.size(12.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = DS.Spacing.sm.dp)) {
                HorizontalDivider(color = DS.Colors.border)
                Spacer(Modifier.height(DS.Spacing.sm.dp))

                // Macro grid - 2 columns
                Row(
                    horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
                ) {
                    MacroCell("\uD83E\uDD56", "Carbs", "${entry.carbs.toInt()}g", DS.Colors.warning, Modifier.weight(1f))
                    MacroCell("\uD83C\uDF57", "Protein", "${entry.protein.toInt()}g", DS.Colors.info, Modifier.weight(1f))
                }
                Spacer(Modifier.height(DS.Spacing.sm.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
                ) {
                    MacroCell("\uD83E\uDD51", "Fat", "${entry.fat.toInt()}g", DS.Colors.success, Modifier.weight(1f))
                    MacroCell("\uD83D\uDCA7", "Water", "${entry.water.toInt()}ml", DS.Colors.water, Modifier.weight(1f))
                }

                if (entry.note.isNotEmpty()) {
                    Spacer(Modifier.height(DS.Spacing.sm.dp))
                    SectionHeader("Meal Notes", icon = Icons.Default.Notes)
                    Spacer(Modifier.height(4.dp))
                    Text(entry.note, fontSize = 13.sp, color = DS.Colors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun MacroCell(
    emoji: String,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(DS.Radius.sm.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(DS.Spacing.sm.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(emoji)
        Column {
            Text(label, fontSize = 11.sp, color = DS.Colors.textMuted)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

private fun thisWeekCount(keys: List<String>): String {
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
    val startOfWeek = cal.time
    val formatter = DateFormat.getDateInstance(DateFormat.SHORT)
    val count = keys.count { key ->
        try {
            val d = formatter.parse(key)
            d != null && !d.before(startOfWeek)
        } catch (_: Exception) { false }
    }
    return "$count"
}
