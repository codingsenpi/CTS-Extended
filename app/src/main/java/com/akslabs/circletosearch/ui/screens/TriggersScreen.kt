package com.akslabs.circletosearch.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akslabs.circletosearch.CircleToSearchAccessibilityService
import com.akslabs.circletosearch.R
import com.akslabs.circletosearch.data.BottomEdgeConfig
import com.akslabs.circletosearch.data.OverlayConfigurationManager
import com.akslabs.circletosearch.data.StatusBarConfig
import com.akslabs.circletosearch.ui.wobblepulldown.isA11yGranted
import com.akslabs.circletosearch.ui.wobblepulldown.isAssistantGranted

private val HW_TRIGGER_KEYS = listOf(
    "trigger_double_vol_up",
    "trigger_double_vol_down",
    "trigger_long_vol_up",
    "trigger_long_vol_down",
    "trigger_vol_up_down"
)

private val HW_TRIGGER_TITLES = listOf(
    R.string.trigger_double_vol_up_title,
    R.string.trigger_double_vol_down_title,
    R.string.trigger_long_vol_up_title,
    R.string.trigger_long_vol_down_title,
    R.string.trigger_vol_up_down_title
)

private val HW_TRIGGER_SUBTITLES = listOf(
    R.string.trigger_hw_vol_subtitle,
    R.string.trigger_hw_vol_subtitle,
    R.string.trigger_hw_long_subtitle,
    R.string.trigger_hw_long_subtitle,
    R.string.trigger_hw_subtitle
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TriggersScreen(
    onOpenZones: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appPrefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }
    val configManager = remember { OverlayConfigurationManager(context) }

    var a11yGranted by remember { mutableStateOf(isA11yGranted(context)) }
    var assistantGranted by remember { mutableStateOf(isAssistantGranted(context)) }

    var bottomEdge by remember { mutableStateOf(configManager.getBottomEdgeConfig()) }
    var statusBar by remember { mutableStateOf(configManager.getStatusBarConfig()) }
    var bubbleEnabled by remember { mutableStateOf(appPrefs.getBoolean("bubble_enabled", false)) }
    var hwTriggers by remember {
        mutableStateOf(HW_TRIGGER_KEYS.associateWith { appPrefs.getBoolean(it, false) })
    }

    var showBottomEdgeSheet by remember { mutableStateOf(false) }
    var showStatusBarSheet by remember { mutableStateOf(false) }

    val bottomEdgeActive = bottomEdge.leftEnabled || bottomEdge.rightEnabled || bottomEdge.midEnabled

    val refreshState = {
        a11yGranted = isA11yGranted(context)
        assistantGranted = isAssistantGranted(context)
        bottomEdge = configManager.getBottomEdgeConfig()
        statusBar = configManager.getStatusBarConfig()
        bubbleEnabled = appPrefs.getBoolean("bubble_enabled", false)
        hwTriggers = HW_TRIGGER_KEYS.associateWith { appPrefs.getBoolean(it, false) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            refreshState()
            kotlinx.coroutines.delay(1000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.nav_triggers),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!a11yGranted) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.trigger_hw_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                }
                            }
                        ) {
                            Text(stringResource(R.string.overlay_a11y_off_enable))
                        }
                    }
                }
            }

            // ── 1. Screen Gestures ─────────────────────────────────────────
            TriggerSectionTitle(stringResource(R.string.section_screen_gestures))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Bottom Edge Trigger
                    TriggerConfigRow(
                        icon = Icons.Default.TouchApp,
                        title = stringResource(R.string.home_bottom_edge_title),
                        subtitle = stringResource(R.string.home_bottom_edge_subtitle),
                        enabled = a11yGranted,
                        checked = bottomEdgeActive,
                        onCheckedChange = { checked ->
                            val updated = if (checked) {
                                bottomEdge.copy(leftEnabled = true, rightEnabled = true)
                            } else {
                                bottomEdge.copy(leftEnabled = false, rightEnabled = false, midEnabled = false)
                            }
                            bottomEdge = updated
                            configManager.saveBottomEdgeConfig(updated)
                            CircleToSearchAccessibilityService.instance?.refreshOverlays()
                        },
                        onConfigure = { showBottomEdgeSheet = true }
                    )

                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Status Bar Trigger
                    TriggerConfigRow(
                        icon = Icons.Default.Layers,
                        title = stringResource(R.string.trigger_statusbar_title),
                        subtitle = stringResource(R.string.trigger_statusbar_subtitle),
                        enabled = a11yGranted,
                        checked = statusBar.isEnabled,
                        onCheckedChange = { checked ->
                            val updated = statusBar.copy(isEnabled = checked)
                            statusBar = updated
                            configManager.saveStatusBarConfig(updated)
                            CircleToSearchAccessibilityService.instance?.refreshOverlays()
                        },
                        onConfigure = { showStatusBarSheet = true }
                    )

                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Floating Bubble
                    TriggerSwitchRow(
                        icon = Icons.Default.TouchApp,
                        title = stringResource(R.string.label_floating_bubble),
                        subtitle = stringResource(R.string.trigger_bubble_subtitle),
                        enabled = a11yGranted,
                        checked = bubbleEnabled,
                        onCheckedChange = { checked ->
                            bubbleEnabled = checked
                            appPrefs.edit().putBoolean("bubble_enabled", checked).apply()
                            CircleToSearchAccessibilityService.instance?.refreshOverlays()
                        }
                    )
                }
            }

            // ── 2. Hardware Buttons ────────────────────────────────────────
            TriggerSectionTitle(stringResource(R.string.section_hardware_buttons))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    HW_TRIGGER_KEYS.forEachIndexed { index, key ->
                        val checked = hwTriggers[key] ?: false
                        val icon = when (index) {
                            0, 2 -> Icons.AutoMirrored.Filled.VolumeUp
                            1, 3 -> Icons.AutoMirrored.Filled.VolumeDown
                            else -> Icons.Default.Add
                        }
                        TriggerSwitchRow(
                            icon = icon,
                            title = stringResource(HW_TRIGGER_TITLES[index]),
                            subtitle = stringResource(HW_TRIGGER_SUBTITLES[index]),
                            enabled = a11yGranted,
                            checked = checked,
                            onCheckedChange = { on ->
                                hwTriggers = hwTriggers + (key to on)
                                appPrefs.edit().putBoolean(key, on).apply()
                            }
                        )
                        if (index < HW_TRIGGER_KEYS.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        }
                    }
                }
            }

            // ── 3. System & Digital Assistant ─────────────────────────────
            TriggerSectionTitle(stringResource(R.string.section_system_assist))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Default Assistant Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assistant,
                            contentDescription = null,
                            tint = if (assistantGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_set_default_assistant),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = stringResource(
                                    if (assistantGranted) R.string.home_assistant_ready_subtitle
                                    else R.string.home_assistant_setup_subtitle
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        FilledTonalButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (assistantGranted) stringResource(R.string.home_ready) else stringResource(R.string.home_set_up),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Xiaomi HyperOS Guide Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/codingsenpi/HyperCTS-Bridge")))
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.hyperos_bridge_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = stringResource(R.string.hyperos_bridge_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            // ── 4. Advanced & Custom Zones ────────────────────────────────
            TriggerSectionTitle(stringResource(R.string.section_advanced_triggers))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenZones)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.home_custom_overlay),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = stringResource(R.string.section_customization),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.trigger_qs_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = stringResource(R.string.trigger_qs_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Bottom Edge Sheet
    if (showBottomEdgeSheet) {
        BottomEdgeConfigSheet(
            config = bottomEdge,
            onDismiss = { showBottomEdgeSheet = false },
            onSave = { updated ->
                bottomEdge = updated
                configManager.saveBottomEdgeConfig(updated)
                CircleToSearchAccessibilityService.instance?.refreshOverlays()
            }
        )
    }

    // Status Bar Sheet
    if (showStatusBarSheet) {
        StatusBarConfigSheet(
            config = statusBar,
            onDismiss = { showStatusBarSheet = false },
            onSave = { updated ->
                statusBar = updated
                configManager.saveStatusBarConfig(updated)
                CircleToSearchAccessibilityService.instance?.refreshOverlays()
            }
        )
    }
}

@Composable
private fun TriggerSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun TriggerSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled && checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.7f else 0.38f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
private fun TriggerConfigRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onConfigure: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onConfigure)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled && checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.7f else 0.38f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onConfigure,
            enabled = enabled
        ) {
            Icon(
                Icons.Default.Settings,
                contentDescription = stringResource(R.string.title_settings),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomEdgeConfigSheet(
    config: BottomEdgeConfig,
    onDismiss: () -> Unit,
    onSave: (BottomEdgeConfig) -> Unit
) {
    var left by remember { mutableStateOf(config.leftEnabled) }
    var right by remember { mutableStateOf(config.rightEnabled) }
    var mid by remember { mutableStateOf(config.midEnabled) }
    var cornerSize by remember { mutableFloatStateOf(config.cornerSizeDp.toFloat()) }
    var midSize by remember { mutableFloatStateOf(config.midSizeDp.toFloat()) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.dialog_bottom_edge_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            // Live Preview Canvas
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val mutedColor = MaterialTheme.colorScheme.outlineVariant
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cRadius = (cornerSize / 100f * 48.dp.toPx()).coerceIn(16.dp.toPx(), 64.dp.toPx())
                    val mRadius = (midSize / 100f * 40.dp.toPx()).coerceIn(16.dp.toPx(), 48.dp.toPx())

                    // Left corner arc
                    drawArc(
                        color = if (left) primaryColor else mutedColor,
                        startAngle = 180f,
                        sweepAngle = 90f,
                        useCenter = true,
                        topLeft = Offset(0f, h - cRadius),
                        size = Size(cRadius * 2, cRadius * 2)
                    )

                    // Right corner arc
                    drawArc(
                        color = if (right) primaryColor else mutedColor,
                        startAngle = 270f,
                        sweepAngle = 90f,
                        useCenter = true,
                        topLeft = Offset(w - cRadius * 2, h - cRadius),
                        size = Size(cRadius * 2, cRadius * 2)
                    )

                    // Mid pill
                    if (mid) {
                        drawArc(
                            color = primaryColor,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset((w / 2) - mRadius, h - mRadius),
                            size = Size(mRadius * 2, mRadius * 2)
                        )
                    }
                }
            }

            // Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilterChip(
                    selected = left,
                    onClick = { left = !left },
                    label = { Text(stringResource(R.string.home_corner_left)) }
                )
                FilterChip(
                    selected = mid,
                    onClick = { mid = !mid },
                    label = { Text(stringResource(R.string.home_bottom_mid_title)) }
                )
                FilterChip(
                    selected = right,
                    onClick = { right = !right },
                    label = { Text(stringResource(R.string.home_corner_right)) }
                )
            }

            // Sliders
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.home_corner_size), style = MaterialTheme.typography.bodyMedium)
                    Text("${cornerSize.toInt()} dp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = cornerSize,
                    onValueChange = { cornerSize = it },
                    valueRange = 32f..120f
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.home_mid_size), style = MaterialTheme.typography.bodyMedium)
                    Text("${midSize.toInt()} dp", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = midSize,
                    onValueChange = { midSize = it },
                    valueRange = 24f..96f
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.btn_cancel))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            config.copy(
                                leftEnabled = left,
                                rightEnabled = right,
                                midEnabled = mid,
                                cornerSizeDp = cornerSize.toInt(),
                                midSizeDp = midSize.toInt()
                            )
                        )
                        onDismiss()
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusBarConfigSheet(
    config: StatusBarConfig,
    onDismiss: () -> Unit,
    onSave: (StatusBarConfig) -> Unit
) {
    var height by remember { mutableFloatStateOf(if (config.heightPx == 0) 24f else config.heightPx.toFloat()) }
    var yOffset by remember { mutableFloatStateOf(config.yOffsetPx.toFloat()) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.dialog_statusbar_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.home_statusbar_height), style = MaterialTheme.typography.bodyMedium)
                    Text("${height.toInt()} px", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = height,
                    onValueChange = { height = it },
                    valueRange = 12f..100f
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.home_statusbar_ypos), style = MaterialTheme.typography.bodyMedium)
                    Text("${yOffset.toInt()} px", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = yOffset,
                    onValueChange = { yOffset = it },
                    valueRange = 0f..80f
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.btn_cancel))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            config.copy(
                                heightPx = height.toInt(),
                                yOffsetPx = yOffset.toInt()
                            )
                        )
                        onDismiss()
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}

