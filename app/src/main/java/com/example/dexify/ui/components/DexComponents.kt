package com.example.dexify.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dexify.ui.theme.DS

@Composable
fun DexCard(
    modifier: Modifier = Modifier,
    padding: Int = DS.Spacing.md,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DS.Radius.lg.dp))
            .background(DS.Colors.surface)
            .border(1.dp, DS.Colors.border, RoundedCornerShape(DS.Radius.lg.dp))
            .padding(padding.dp),
        content = content
    )
}

@Composable
fun DexPrimaryButton(
    title: String,
    icon: ImageVector? = null,
    isDisabled: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isDisabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DS.Radius.md.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DS.Colors.accent,
            disabledContainerColor = DS.Colors.textMuted
        ),
        contentPadding = PaddingValues(vertical = 14.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(DS.Spacing.sm.dp))
        }
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun DexSecondaryButton(
    title: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DS.Radius.md.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = DS.Colors.surfaceElevated,
            contentColor = DS.Colors.textPrimary
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, DS.Colors.border),
        contentPadding = PaddingValues(vertical = 13.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(DS.Spacing.sm.dp))
        }
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DexTextField(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DS.Radius.md.dp))
            .background(DS.Colors.surfaceElevated)
            .border(1.dp, DS.Colors.border, RoundedCornerShape(DS.Radius.md.dp))
            .padding(DS.Spacing.md.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = DS.Colors.textMuted,
                fontSize = 15.sp
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                color = DS.Colors.textPrimary,
                fontSize = 15.sp
            ),
            cursorBrush = SolidColor(DS.Colors.accent),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun DexNavBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    onTrailingAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DS.Spacing.md.dp, vertical = DS.Spacing.sm.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(DS.Colors.surfaceElevated)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = DS.Colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(DS.Spacing.sm.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = if (onBack == null) Alignment.CenterHorizontally else Alignment.Start
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DS.Colors.textPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = DS.Colors.textSecondary
                )
            }
        }

        if (trailingIcon != null && onTrailingAction != null) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(DS.Colors.surfaceElevated)
                    .clickable(onClick = onTrailingAction),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    trailingIcon,
                    contentDescription = null,
                    tint = DS.Colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else if (onBack != null) {
            Spacer(Modifier.width(36.dp))
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DS.Spacing.sm.dp)
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = DS.Colors.accent,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = DS.Colors.textMuted,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
fun StatBadge(value: String, label: String, color: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(DS.Radius.md.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(DS.Radius.md.dp))
            .padding(vertical = DS.Spacing.md.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = DS.Colors.textMuted
        )
    }
}
