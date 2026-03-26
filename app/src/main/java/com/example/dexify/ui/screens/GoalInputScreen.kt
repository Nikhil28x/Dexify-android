package com.example.dexify.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dexify.ui.components.*
import com.example.dexify.ui.theme.DS

@Composable
fun GoalInputScreen(
    carbGoal: Double,
    proteinGoal: Double,
    fatGoal: Double,
    waterGoal: Double,
    onGoalsSet: (carbs: Double, protein: Double, fat: Double, water: Double) -> Unit,
    onBack: () -> Unit
) {
    var carbs by remember { mutableStateOf(carbGoal) }
    var protein by remember { mutableStateOf(proteinGoal) }
    var fat by remember { mutableStateOf(fatGoal) }
    var water by remember { mutableStateOf(waterGoal) }

    val estCals = (carbs * 4 + protein * 4 + fat * 9).toInt()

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
                title = "Daily Goals",
                subtitle = "Set your nutrition targets",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = DS.Spacing.sm.dp),
                verticalArrangement = Arrangement.spacedBy(DS.Spacing.lg.dp)
            ) {
                // Hero banner
                DexCard(
                    modifier = Modifier.padding(horizontal = DS.Spacing.md.dp),
                    padding = DS.Spacing.lg
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.md.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Fuel Your Goals",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = DS.Colors.textPrimary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Set your daily macro and hydration targets to start tracking.",
                                fontSize = 13.sp,
                                color = DS.Colors.textSecondary
                            )
                        }
                        Icon(
                            Icons.Default.GpsFixed,
                            contentDescription = null,
                            tint = DS.Colors.success.copy(alpha = 0.6f),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Macronutrients
                DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
                    SectionHeader("Macronutrients", icon = Icons.Default.Restaurant)
                    Spacer(Modifier.height(DS.Spacing.md.dp))
                    GoalFieldRow("\uD83E\uDD56", "Carbohydrates", "g", carbs, DS.Colors.warning) { carbs = it }
                    HorizontalDivider(color = DS.Colors.border, modifier = Modifier.padding(vertical = DS.Spacing.sm.dp))
                    GoalFieldRow("\uD83C\uDF57", "Protein", "g", protein, DS.Colors.info) { protein = it }
                    HorizontalDivider(color = DS.Colors.border, modifier = Modifier.padding(vertical = DS.Spacing.sm.dp))
                    GoalFieldRow("\uD83E\uDD51", "Fats", "g", fat, DS.Colors.success) { fat = it }
                }

                // Hydration
                DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
                    SectionHeader("Hydration", icon = Icons.Default.WaterDrop)
                    Spacer(Modifier.height(DS.Spacing.md.dp))
                    GoalFieldRow("\uD83D\uDCA7", "Water", "ml", water, DS.Colors.water) { water = it }
                }

                // Calorie estimate
                DexCard(modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Estimated Daily Calories",
                                fontSize = 13.sp,
                                color = DS.Colors.textSecondary
                            )
                            Text(
                                "$estCals kcal",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = DS.Colors.textPrimary
                            )
                        }
                        Icon(
                            Icons.Default.Bolt,
                            contentDescription = null,
                            tint = DS.Colors.warning.copy(alpha = 0.5f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                DexPrimaryButton(
                    title = "Start Tracking",
                    icon = Icons.Default.PlayArrow,
                    modifier = Modifier.padding(horizontal = DS.Spacing.md.dp)
                ) {
                    onGoalsSet(carbs, protein, fat, water)
                }

                Spacer(Modifier.height(DS.Spacing.xl.dp))
            }
        }
    }
}

@Composable
fun GoalFieldRow(
    emoji: String,
    title: String,
    unit: String,
    value: Double,
    color: Color,
    onValueChange: (Double) -> Unit
) {
    var text by remember { mutableStateOf(if (value == 0.0) "" else value.toInt().toString()) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
    ) {
        Text(emoji, fontSize = 20.sp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = DS.Colors.textPrimary
            )
            Text(unit, fontSize = 11.sp, color = DS.Colors.textMuted)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = text,
                onValueChange = { newVal ->
                    text = newVal
                    newVal.toDoubleOrNull()?.let { onValueChange(it) }
                },
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    textAlign = TextAlign.End
                ),
                cursorBrush = SolidColor(color),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.width(70.dp),
                singleLine = true
            )
            Spacer(Modifier.width(6.dp))
            Text(unit, fontSize = 13.sp, color = DS.Colors.textMuted)
        }
    }
}
