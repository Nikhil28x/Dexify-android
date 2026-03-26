package com.example.dexify.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dexify.data.PrefsManager
import com.example.dexify.data.ProgressLogEntry
import com.example.dexify.notifications.NotificationHelper
import com.example.dexify.ui.components.*
import com.example.dexify.ui.theme.DS
import java.text.DateFormat
import java.util.*

@Composable
fun NutritionTrackerScreen(
    carbGoal: Double,
    proteinGoal: Double,
    fatGoal: Double,
    waterGoal: Double,
    onBack: () -> Unit,
    onEditGoals: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { PrefsManager(context) }

    var carbs by remember { mutableStateOf(prefs.carbs) }
    var protein by remember { mutableStateOf(prefs.protein) }
    var fat by remember { mutableStateOf(prefs.fat) }
    var water by remember { mutableStateOf(prefs.water) }
    var mealNote by remember { mutableStateOf(prefs.mealNote) }

    var inputCarbs by remember { mutableStateOf("") }
    var inputProtein by remember { mutableStateOf("") }
    var inputFat by remember { mutableStateOf("") }
    var inputWater by remember { mutableStateOf("") }
    var showResetConfirm by remember { mutableStateOf(false) }

    val calories = (carbs * 4 + protein * 4 + fat * 9).toInt()
    val calorieGoal = (carbGoal * 4 + proteinGoal * 4 + fatGoal * 9).toInt()
    val overallProgress = if (carbGoal > 0 && proteinGoal > 0 && fatGoal > 0 && waterGoal > 0) {
        ((carbs / carbGoal + protein / proteinGoal + fat / fatGoal + water / waterGoal) / 4.0).coerceAtMost(1.0).toFloat()
    } else 0f

    fun save() {
        prefs.carbs = carbs
        prefs.protein = protein
        prefs.fat = fat
        prefs.water = water
        prefs.mealNote = mealNote
    }

    fun checkAndLogProgress() {
        if (carbs >= carbGoal && protein >= proteinGoal && fat >= fatGoal && water >= waterGoal) {
            val dateKey = DateFormat.getDateInstance(DateFormat.SHORT).format(Date())
            val logs = prefs.loadProgressLog()
            if (!logs.containsKey(dateKey)) {
                logs[dateKey] = ProgressLogEntry(carbs, protein, fat, water, mealNote)
                prefs.saveProgressLog(logs)
                NotificationHelper.sendInstantNotification(
                    context, "Goal Achieved!", "You've hit all your nutrition goals for today. Great work!"
                )
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset today's progress?", color = DS.Colors.textPrimary) },
            confirmButton = {
                TextButton(onClick = {
                    carbs = 0.0; protein = 0.0; fat = 0.0; water = 0.0; mealNote = ""
                    save()
                    showResetConfirm = false
                }) {
                    Text("Reset", color = DS.Colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = DS.Colors.textSecondary)
                }
            },
            containerColor = DS.Colors.surface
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
                title = "Gym Tracker",
                subtitle = "Daily Nutrition",
                onBack = onBack,
                trailingIcon = Icons.Default.Refresh,
                onTrailingAction = { showResetConfirm = true }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = DS.Spacing.sm.dp),
                verticalArrangement = Arrangement.spacedBy(DS.Spacing.lg.dp)
            ) {
                // Overall progress card
                DexCard(
                    modifier = Modifier.padding(horizontal = DS.Spacing.md.dp),
                    padding = DS.Spacing.lg
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Today's Progress", fontSize = 13.sp, color = DS.Colors.textSecondary)
                            Text(
                                "$calories kcal",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = DS.Colors.textPrimary
                            )
                            Text("of $calorieGoal kcal goal", fontSize = 12.sp, color = DS.Colors.textMuted)
                        }
                        Box(
                            modifier = Modifier.size(70.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(70.dp)) {
                                drawCircle(
                                    color = DS.Colors.border,
                                    style = Stroke(width = 6.dp.toPx())
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        colors = listOf(DS.Colors.accent, DS.Colors.success)
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = 360f * overallProgress,
                                    useCenter = false,
                                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                "${(overallProgress * 100).toInt()}%",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DS.Colors.textPrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(DS.Spacing.md.dp))
                    DexSecondaryButton("Edit Goals", icon = Icons.Default.Edit) { onEditGoals() }
                }

                // Macro trackers
                DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
                    SectionHeader("Macros", icon = Icons.Default.BarChart)
                    Spacer(Modifier.height(DS.Spacing.md.dp))
                    MacroTrackerRow("\uD83E\uDD56", "Carbs", "g", carbs, carbGoal, DS.Colors.warning, inputCarbs, { inputCarbs = it }) {
                        inputCarbs.toDoubleOrNull()?.let { carbs += it; inputCarbs = ""; save(); checkAndLogProgress() }
                    }
                    HorizontalDivider(color = DS.Colors.border, modifier = Modifier.padding(vertical = DS.Spacing.sm.dp))
                    MacroTrackerRow("\uD83C\uDF57", "Protein", "g", protein, proteinGoal, DS.Colors.info, inputProtein, { inputProtein = it }) {
                        inputProtein.toDoubleOrNull()?.let { protein += it; inputProtein = ""; save(); checkAndLogProgress() }
                    }
                    HorizontalDivider(color = DS.Colors.border, modifier = Modifier.padding(vertical = DS.Spacing.sm.dp))
                    MacroTrackerRow("\uD83E\uDD51", "Fats", "g", fat, fatGoal, DS.Colors.success, inputFat, { inputFat = it }) {
                        inputFat.toDoubleOrNull()?.let { fat += it; inputFat = ""; save(); checkAndLogProgress() }
                    }
                }

                // Water
                DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
                    SectionHeader("Hydration", icon = Icons.Default.WaterDrop)
                    Spacer(Modifier.height(DS.Spacing.md.dp))
                    MacroTrackerRow("\uD83D\uDCA7", "Water", "ml", water, waterGoal, DS.Colors.water, inputWater, { inputWater = it }) {
                        inputWater.toDoubleOrNull()?.let { water += it; inputWater = ""; save(); checkAndLogProgress() }
                    }
                }

                // Meal notes
                DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
                    SectionHeader("What I Ate Today", icon = Icons.Default.Notes)
                    Spacer(Modifier.height(DS.Spacing.sm.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp)
                            .clip(RoundedCornerShape(DS.Radius.sm.dp))
                            .background(DS.Colors.surfaceElevated)
                            .padding(DS.Spacing.sm.dp)
                    ) {
                        if (mealNote.isEmpty()) {
                            Text(
                                "Add your meals, snacks, notes...",
                                color = DS.Colors.textMuted,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = mealNote,
                            onValueChange = { mealNote = it; save() },
                            textStyle = TextStyle(
                                color = DS.Colors.textPrimary,
                                fontSize = 14.sp
                            ),
                            cursorBrush = SolidColor(DS.Colors.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(DS.Spacing.xl.dp))
            }
        }
    }
}

@Composable
private fun MacroTrackerRow(
    emoji: String,
    title: String,
    unit: String,
    value: Double,
    goal: Double,
    barColor: Color,
    inputText: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit
) {
    val progress = if (goal > 0) (value / goal).coerceAtMost(1.0).toFloat() else 0f
    val isReached = value >= goal && goal > 0

    Column(verticalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji)
            Spacer(Modifier.width(4.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DS.Colors.textPrimary)
            Spacer(Modifier.weight(1f))
            Text(
                "${value.toInt()}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isReached) DS.Colors.success else barColor
            )
            Text(
                " / ${goal.toInt()} $unit",
                fontSize = 12.sp,
                color = DS.Colors.textMuted
            )
            if (isReached) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Default.Verified,
                    contentDescription = null,
                    tint = DS.Colors.success,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(DS.Colors.surfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isReached) DS.Colors.success else barColor)
            )
        }

        // Input row
        Row(
            horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(DS.Radius.sm.dp))
                    .background(DS.Colors.surfaceElevated)
                    .padding(horizontal = DS.Spacing.sm.dp, vertical = 8.dp)
            ) {
                if (inputText.isEmpty()) {
                    Text("Add $unit", fontSize = 14.sp, color = DS.Colors.textMuted)
                }
                BasicTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    textStyle = TextStyle(color = DS.Colors.textPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(DS.Colors.accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            TextButton(
                onClick = onAdd,
                modifier = Modifier
                    .clip(RoundedCornerShape(DS.Radius.sm.dp))
                    .background(barColor.copy(alpha = 0.2f)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Add", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = barColor)
            }
        }
    }
}
