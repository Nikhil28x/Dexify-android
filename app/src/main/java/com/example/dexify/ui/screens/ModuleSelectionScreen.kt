package com.example.dexify.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dexify.ui.components.SectionHeader
import com.example.dexify.ui.components.StatBadge
import com.example.dexify.ui.theme.DS
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ModuleSelectionScreen(
    userName: String,
    streakDays: Int,
    pendingTasks: Int,
    onModuleSelected: (String) -> Unit
) {
    var animate by remember { mutableStateOf(false) }

    val animAlpha by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = tween(600, delayMillis = 100)
    )
    val statsAlpha by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = tween(600, delayMillis = 200)
    )
    val modulesAlpha by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = tween(600, delayMillis = 300)
    )

    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    // Dinosaur bounce
    val dinoOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dinoOffset"
    )

    LaunchedEffect(Unit) { animate = true }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Hey"
        }
    }

    val formattedDate = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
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
        // Ambient glow
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = 80.dp, y = (-120).dp)
                .scale(glowScale)
                .blur(90.dp)
                .clip(CircleShape)
                .background(DS.Colors.accent.copy(alpha = 0.12f))
                .align(Alignment.TopEnd)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Column(
                modifier = Modifier
                    .padding(horizontal = DS.Spacing.md.dp)
                    .padding(top = DS.Spacing.xl.dp, bottom = DS.Spacing.lg.dp)
                    .let { m -> m }
            ) {
                Text(
                    "$greeting,",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DS.Colors.textSecondary.copy(alpha = animAlpha)
                )
                Text(
                    userName,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = DS.Colors.textPrimary.copy(alpha = animAlpha)
                )
                Text(
                    formattedDate,
                    fontSize = 13.sp,
                    color = DS.Colors.textMuted.copy(alpha = animAlpha)
                )
            }

            // Quick stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DS.Spacing.md.dp)
                    .padding(bottom = DS.Spacing.lg.dp)
                    .let { m -> m },
                horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
            ) {
                Box(Modifier.weight(1f)) {
                    StatBadge(value = "4", label = "Modules", color = DS.Colors.accent)
                }
                Box(Modifier.weight(1f)) {
                    StatBadge(value = "$streakDays", label = "Day Streak", color = DS.Colors.success)
                }
                Box(Modifier.weight(1f)) {
                    StatBadge(value = "$pendingTasks", label = "Tasks Due", color = DS.Colors.warning)
                }
            }

            // Modules section
            Column(
                modifier = Modifier.let { m -> m },
                verticalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
            ) {
                SectionHeader(
                    title = "Your Modules",
                    icon = Icons.Default.GridView,
                )
                Spacer(Modifier.height(4.dp))

                ModuleCard(
                    icon = Icons.Default.CheckCircle,
                    title = "To-Do List",
                    subtitle = "Tasks, categories & streaks",
                    accentColor = DS.Colors.info,
                    onClick = { onModuleSelected("todo") }
                )
                ModuleCard(
                    icon = Icons.Default.LocalFireDepartment,
                    title = "Gym Tracker",
                    subtitle = "Macros, water & nutrition",
                    accentColor = DS.Colors.success,
                    onClick = { onModuleSelected("gym") }
                )
                ModuleCard(
                    icon = Icons.Default.BarChart,
                    title = "Progress Log",
                    subtitle = "Daily history & achievements",
                    accentColor = DS.Colors.warning,
                    onClick = { onModuleSelected("progressLog") }
                )
                ModuleCard(
                    icon = Icons.Default.NotificationsActive,
                    title = "Goals & Notifications",
                    subtitle = "Set goals, track consistency",
                    accentColor = DS.Colors.accent,
                    onClick = { onModuleSelected("notifications") }
                )
            }

            // Mascot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DS.Spacing.md.dp)
                    .padding(top = DS.Spacing.lg.dp, bottom = DS.Spacing.xl.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    "\uD83E\uDD96",
                    fontSize = 80.sp,
                    modifier = Modifier.offset(y = dinoOffset.dp)
                )
            }
        }
    }
}

@Composable
private fun ModuleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DS.Spacing.md.dp)
            .clip(RoundedCornerShape(DS.Radius.lg.dp))
            .background(DS.Colors.surface)
            .clickable(onClick = onClick)
            .padding(DS.Spacing.md.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.md.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(DS.Radius.md.dp))
                .background(accentColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = DS.Colors.textPrimary
            )
            Text(
                subtitle,
                fontSize = 13.sp,
                color = DS.Colors.textSecondary
            )
        }

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = DS.Colors.textMuted,
            modifier = Modifier.size(13.dp)
        )
    }
}
