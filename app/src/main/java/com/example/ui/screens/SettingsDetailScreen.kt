package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.service.ReadLockAccessibilityService
import com.example.ui.FocusViewModel
import com.example.ui.components.AppSwitch
import com.example.ui.theme.appBlackButtonBorder
import com.example.ui.theme.appBlackButtonColors

@Composable
fun SettingsDetailScreen(
    section: String,
    viewModel: FocusViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val serviceConnected by ReadLockAccessibilityService.isServiceConnected.collectAsState()

    val isScheduleEnabled by viewModel.isScheduleEnabled.collectAsState()
    val startHour by viewModel.scheduleStartHour.collectAsState()
    val endHour by viewModel.scheduleEndHour.collectAsState()
    val isProTierEnabled by viewModel.isProTierEnabled.collectAsState()
    val isCloudSyncEnabled by viewModel.isCloudSyncEnabled.collectAsState()
    val isDndEnabled by viewModel.isDndEnabled.collectAsState()
    val partnerEmail by viewModel.partnerEmail.collectAsState()
    val isPartnerNotificationsEnabled by viewModel.isPartnerNotificationsEnabled.collectAsState()
    val parentalPin by viewModel.parentalPin.collectAsState()
    val reminderInterval by viewModel.reminderInterval.collectAsState()
    val isPrivateTrackingEnabled by viewModel.isPrivateTrackingEnabled.collectAsState()

    var accessibilityEnabled by remember {
        mutableStateOf(isAccessibilityServiceEnabled(context) || serviceConnected)
    }

    LaunchedEffect(serviceConnected) {
        accessibilityEnabled = isAccessibilityServiceEnabled(context) || serviceConnected
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityEnabled = isAccessibilityServiceEnabled(context) || serviceConnected
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val pageTitle = when (section) {
        "shield" -> "Focus Shield"
        "powers" -> "Focus Powers & Sync"
        "schedule" -> "Daily Focus Schedule"
        "reminders" -> "Break Reminder Cadence"
        "partner" -> "Accountability Partner"
        "pin" -> "Parental Lock PIN"
        else -> "Offline Privacy & About"
    }

    val glassSurface = Color(0xFF10162B).copy(alpha = 0.72f)
    val glassBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.28f),
            Color(0xFF818CF8).copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.04f)
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF050814),
                        Color(0xFF0C1126),
                        Color(0xFF070A17)
                    )
                )
            )
            .statusBarsPadding()
    ) {
        // Accessible Top Bar with 48dp Back Touch Target
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val backInteraction = remember { MutableInteractionSource() }
            val backPressed by backInteraction.collectIsPressedAsState()
            val backScale by animateFloatAsState(
                targetValue = if (backPressed) 0.92f else 1f,
                animationSpec = tween(100),
                label = "back_scale"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer { scaleX = backScale; scaleY = backScale }
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (backPressed) 0.16f else 0.08f))
                    .clickable(
                        interactionSource = backInteraction,
                        indication = ripple(bounded = false, color = Color.White),
                        role = Role.Button,
                        onClick = onBack
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back to Settings",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = pageTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (section) {
                "shield" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(glassSurface)
                            .border(1.dp, glassBorder, RoundedCornerShape(22.dp))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(if (accessibilityEnabled) Color(0xFF10B981) else Color(0xFF7C3AED))
                                    ) {
                                        Icon(
                                            imageVector = if (accessibilityEnabled) Icons.Default.CheckCircle else Icons.Default.Security,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (accessibilityEnabled) "Shield Active" else "Permission Required",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (accessibilityEnabled) "Real-time distraction blocking enabled" else "Required to block distracting apps",
                                            fontSize = 12.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "FocusLock uses Android's Accessibility Service solely to detect when a restricted app is opened during an active focus session or bedtime curfew and redirect you back to focus.",
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFFCBD5E1)
                            )

                            Button(
                                onClick = { com.example.security.AccessibilityHelper.openAccessibilitySettings(context) },
                                colors = appBlackButtonColors(),
                                border = appBlackButtonBorder(),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("enable_accessibility_button")
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (accessibilityEnabled) "MANAGE IN ANDROID SETTINGS" else "ENABLE ACCESSIBILITY SHIELD",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                "powers" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(glassSurface)
                            .border(1.dp, glassBorder, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            SettingsToggleRow(
                                icon = Icons.Default.NotificationsOff,
                                iconColor = Color(0xFF8B5CF6),
                                title = "Auto Do Not Disturb",
                                subtitle = "Silence notifications during active focus sessions",
                                checked = isDndEnabled,
                                onCheckedChange = { viewModel.setDndEnabled(it) },
                                modifier = Modifier.testTag("dnd_switch")
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.White.copy(alpha = 0.08f))
                            SettingsToggleRow(
                                icon = Icons.Default.Star,
                                iconColor = Color(0xFFA855F7),
                                title = "Pro Tier Focus",
                                subtitle = "Unlock Whitelist Mode & all 8 professional focus modes",
                                checked = isProTierEnabled,
                                onCheckedChange = { viewModel.setProTierEnabled(it) },
                                modifier = Modifier.testTag("pro_tier_switch")
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.White.copy(alpha = 0.08f))
                            SettingsToggleRow(
                                icon = Icons.Default.CloudSync,
                                iconColor = Color(0xFF38BDF8),
                                title = "Supabase Cloud Sync",
                                subtitle = "Sync room stats and sessions across devices",
                                checked = isCloudSyncEnabled,
                                onCheckedChange = { viewModel.setCloudSyncEnabled(it) },
                                modifier = Modifier.testTag("cloud_sync_switch")
                            )
                        }
                    }
                }

                "schedule" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(glassSurface)
                            .border(1.dp, glassBorder, RoundedCornerShape(22.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SettingsToggleRow(
                                icon = Icons.Default.Timer,
                                iconColor = Color(0xFF8B5CF6),
                                title = "Daily Focus Schedule",
                                subtitle = if (isScheduleEnabled) "${formatScheduleHour(startHour)} → ${formatScheduleHour(endHour)}" else "Automatically trigger daily focus window",
                                checked = isScheduleEnabled,
                                onCheckedChange = { viewModel.toggleSchedule(it) },
                                modifier = Modifier.testTag("schedule_switch")
                            )

                            AnimatedVisibility(visible = isScheduleEnabled) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Start", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(46.dp))
                                        Slider(
                                            value = startHour.toFloat(),
                                            onValueChange = { viewModel.saveScheduleHours(it.toInt(), endHour) },
                                            valueRange = 0f..23f,
                                            steps = 22,
                                            colors = SliderDefaults.colors(
                                                thumbColor = Color(0xFFA78BFA),
                                                activeTrackColor = Color(0xFF8B5CF6),
                                                inactiveTrackColor = Color.White.copy(alpha = 0.12f)
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("End", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(46.dp))
                                        Slider(
                                            value = endHour.toFloat(),
                                            onValueChange = { viewModel.saveScheduleHours(startHour, it.toInt()) },
                                            valueRange = 0f..23f,
                                            steps = 22,
                                            colors = SliderDefaults.colors(
                                                thumbColor = Color(0xFFA78BFA),
                                                activeTrackColor = Color(0xFF8B5CF6),
                                                inactiveTrackColor = Color.White.copy(alpha = 0.12f)
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "reminders" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(glassSurface)
                            .border(1.dp, glassBorder, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            val options = listOf(
                                "0" to "Off (No break reminders)",
                                "15" to "Every 15 minutes",
                                "25" to "Every 25 minutes",
                                "45" to "Every 45 minutes",
                                "60" to "Every 60 minutes"
                            )
                            options.forEachIndexed { idx, (value, label) ->
                                val isSelected = reminderInterval == value || (value == "0" && reminderInterval.isBlank())
                                val rowInteraction = remember { MutableInteractionSource() }
                                val pressed by rowInteraction.collectIsPressedAsState()
                                val scale by animateFloatAsState(if (pressed) 0.985f else 1f, tween(90), label = "rem_scale")

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .graphicsLayer { scaleX = scale; scaleY = scale }
                                        .background(if (pressed) Color.White.copy(alpha = 0.08f) else Color.Transparent)
                                        .clickable(
                                            interactionSource = rowInteraction,
                                            indication = ripple(color = Color.White),
                                            role = Role.RadioButton
                                        ) {
                                            viewModel.setReminderInterval(value)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                        color = if (isSelected) Color(0xFFC4B5FD) else Color.White
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = Color(0xFF8B5CF6),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (idx < options.lastIndex) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.White.copy(alpha = 0.08f))
                                }
                            }
                        }
                    }
                }

                "partner" -> {
                    var draftEmail by remember(partnerEmail) { mutableStateOf(partnerEmail) }
                    var draftNotify by remember(isPartnerNotificationsEnabled) { mutableStateOf(isPartnerNotificationsEnabled) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(glassSurface)
                            .border(1.dp, glassBorder, RoundedCornerShape(22.dp))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            OutlinedTextField(
                                value = draftEmail,
                                onValueChange = { draftEmail = it },
                                label = { Text("Partner Email", color = Color(0xFF94A3B8)) },
                                placeholder = { Text("friend@example.com", color = Color(0xFF64748B)) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF8B5CF6),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("partner_email_field")
                            )

                            SettingsToggleRow(
                                icon = Icons.Default.Handshake,
                                iconColor = Color(0xFF3B82F6),
                                title = "Early Quit Alerts",
                                subtitle = "Notify your partner if you abandon a session early",
                                checked = draftNotify,
                                onCheckedChange = { draftNotify = it },
                                modifier = Modifier.testTag("partner_notifications_switch")
                            )

                            Button(
                                onClick = {
                                    viewModel.setPartnerEmail(draftEmail.trim())
                                    viewModel.setPartnerNotificationsEnabled(draftNotify)
                                    Toast.makeText(context, "Partner settings saved", Toast.LENGTH_SHORT).show()
                                    onBack()
                                },
                                colors = appBlackButtonColors(),
                                border = appBlackButtonBorder(),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                            ) {
                                Text("SAVE PARTNER SETTINGS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }

                "pin" -> {
                    var draftPin by remember(parentalPin) { mutableStateOf(parentalPin) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(glassSurface)
                            .border(1.dp, glassBorder, RoundedCornerShape(22.dp))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Protect focus blocklists and reading app configuration with a 4-digit PIN. Leave blank to disable.",
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFFCBD5E1)
                            )

                            OutlinedTextField(
                                value = draftPin,
                                onValueChange = { if (it.length <= 4) draftPin = it.filter { ch -> ch.isDigit() } },
                                label = { Text("4-Digit PIN", color = Color(0xFF94A3B8)) },
                                placeholder = { Text("e.g. 1234", color = Color(0xFF64748B)) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF8B5CF6),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parental_pin_field")
                            )

                            Button(
                                onClick = {
                                    viewModel.setParentalPin(draftPin)
                                    Toast.makeText(context, if (draftPin.isBlank()) "Parental PIN disabled" else "Parental PIN saved", Toast.LENGTH_SHORT).show()
                                    onBack()
                                },
                                colors = appBlackButtonColors(),
                                border = appBlackButtonBorder(),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                            ) {
                                Text("SAVE PIN", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(glassSurface)
                            .border(1.dp, glassBorder, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            SettingsToggleRow(
                                icon = Icons.Default.Lock,
                                iconColor = Color(0xFF10B981),
                                title = "Offline Privacy Mode",
                                subtitle = "All usage telemetry remains 100% on-device",
                                checked = isPrivateTrackingEnabled,
                                onCheckedChange = { viewModel.setPrivateTrackingEnabled(it) },
                                modifier = Modifier.testTag("private_tracking_switch")
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.White.copy(alpha = 0.08f))
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("About FocusLock", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color.White)
                                Text(
                                    text = "Crafted by Temeselew Buta (Temu). Designed for deep focus, digital wellbeing, and strict Android privacy compliance.",
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.985f else 1f, tween(90), label = "toggle_row_scale")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .background(if (isPressed) Color.White.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Switch
            ) { onCheckedChange(!checked) }
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.22f))
                    .border(0.8.dp, iconColor.copy(alpha = 0.45f), CircleShape)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                Text(text = subtitle, fontSize = 11.sp, color = Color(0xFF94A3B8))
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        AppSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

private fun formatScheduleHour(hour: Int): String {
    return when {
        hour == 0 -> "12 AM"
        hour < 12 -> "$hour AM"
        hour == 12 -> "12 PM"
        else -> "${hour - 12} PM"
    }
}
