package com.example.dexify.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dexify.ui.components.DexPrimaryButton
import com.example.dexify.ui.components.DexTextField
import com.example.dexify.ui.theme.DS

@Composable
fun LaunchScreen(onNameEntered: (String) -> Unit) {
    var enteredName by remember { mutableStateOf("") }
    var animate by remember { mutableStateOf(false) }

    val animAlpha by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = tween(700, delayMillis = 100)
    )
    val animOffset by animateDpAsState(
        targetValue = if (animate) 0.dp else 16.dp,
        animationSpec = tween(700, delayMillis = 100)
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = tween(700, delayMillis = 550)
    )
    val cardOffset by animateDpAsState(
        targetValue = if (animate) 0.dp else 30.dp,
        animationSpec = tween(700, delayMillis = 550)
    )

    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    LaunchedEffect(Unit) { animate = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DS.Colors.background, DS.Colors.surface)
                )
            )
    ) {
        // Glow
        Box(
            modifier = Modifier
                .size(320.dp)
                .offset(y = (-80).dp)
                .scale(glowScale)
                .blur(80.dp)
                .clip(CircleShape)
                .background(DS.Colors.accent.copy(alpha = 0.15f))
                .align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = DS.Spacing.md.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            // Logo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset(y = animOffset)
                    .let { m -> m }
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(DS.Colors.accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "D",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        color = DS.Colors.accent
                    )
                }
                Spacer(Modifier.height(DS.Spacing.lg.dp))
                Text(
                    "Dexify",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    color = DS.Colors.textPrimary.copy(alpha = animAlpha)
                )
                Spacer(Modifier.height(DS.Spacing.xs.dp))
                Text(
                    "Track what matters.",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = DS.Colors.textSecondary.copy(alpha = animAlpha)
                )
            }

            Spacer(Modifier.weight(1f))

            // Input card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = cardOffset)
                    .clip(RoundedCornerShape(DS.Radius.xl.dp))
                    .background(DS.Colors.surface)
                    .border(1.dp, DS.Colors.border, RoundedCornerShape(DS.Radius.xl.dp))
                    .padding(DS.Spacing.lg.dp)
                    .let { m -> m }
            ) {
                Text(
                    "What should we call you?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DS.Colors.textSecondary.copy(alpha = cardAlpha)
                )
                Spacer(Modifier.height(DS.Spacing.xs.dp))
                DexTextField(
                    placeholder = "Your name",
                    value = enteredName,
                    onValueChange = { enteredName = it }
                )
                Spacer(Modifier.height(DS.Spacing.md.dp))
                DexPrimaryButton(
                    title = "Get Started",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    isDisabled = enteredName.trim().isEmpty()
                ) {
                    onNameEntered(enteredName.trim())
                }
            }

            Spacer(Modifier.height(DS.Spacing.xl.dp))
        }
    }
}
