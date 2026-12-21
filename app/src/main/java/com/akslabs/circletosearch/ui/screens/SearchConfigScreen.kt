package com.akslabs.circletosearch.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BorderOuter
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akslabs.circletosearch.R
import com.akslabs.circletosearch.data.SearchEngine
import com.akslabs.circletosearch.ui.components.SearchPrivacyControls
import com.akslabs.circletosearch.ui.components.TextEnginesAndAiControls
import com.akslabs.circletosearch.ui.components.UnifiedSearchMethodSelector
import com.akslabs.circletosearch.utils.UIPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchConfigScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiPreferences = remember { UIPreferences(context) }

    var isDesktop by remember { mutableStateOf(uiPreferences.isDesktopMode()) }
    var isDark by remember { mutableStateOf(uiPreferences.isDarkMode()) }
    var showBorder by remember { mutableStateOf(uiPreferences.isShowGradientBorder()) }
    var showFriendlyMessages by remember { mutableStateOf(uiPreferences.isShowFriendlyMessages()) }

    val allEngines = remember { SearchEngine.values() }
    val initialOrderString = uiPreferences.getSearchEngineOrder()
    val engineOrder = remember {
        val preferredNames = initialOrderString?.split(",") ?: emptyList()
        val ordered = mutableListOf<SearchEngine>()
        preferredNames.forEach { name ->
            allEngines.find { it.name == name }?.let { ordered.add(it) }
        }
        allEngines.forEach { engine ->
            if (!ordered.contains(engine)) ordered.add(engine)
        }
        mutableStateListOf(*ordered.toTypedArray())
    }

    LaunchedEffect(engineOrder.toList()) {
        uiPreferences.setSearchEngineOrder(engineOrder.joinToString(",") { it.name })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.nav_search),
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
            // ── 1. Search Mode Switcher ────────────────────────────────────
            Text(
                text = stringResource(R.string.section_search_method),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                UnifiedSearchMethodSelector(
                    uiPreferences = uiPreferences,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // ── 2. Search Engines Priority ─────────────────────────────────
            Text(
                text = stringResource(R.string.section_search_engines),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    engineOrder.forEachIndexed { index, engine ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Text(
                                text = engine.getDisplayName(context),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )

                            // Up button
                            IconButton(
                                onClick = {
                                    if (index > 0) {
                                        val temp = engineOrder[index]
                                        engineOrder[index] = engineOrder[index - 1]
                                        engineOrder[index - 1] = temp
                                    }
                                },
                                enabled = index > 0,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.ArrowUpward,
                                    contentDescription = "Move up",
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Down button
                            IconButton(
                                onClick = {
                                    if (index < engineOrder.lastIndex) {
                                        val temp = engineOrder[index]
                                        engineOrder[index] = engineOrder[index + 1]
                                        engineOrder[index + 1] = temp
                                    }
                                },
                                enabled = index < engineOrder.lastIndex,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.ArrowDownward,
                                    contentDescription = "Move down",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (index < engineOrder.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 56.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }

            // ── 3. Browser & Viewport ──────────────────────────────────────
            Text(
                text = stringResource(R.string.menu_settings),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SearchOptionToggle(
                        icon = Icons.Default.DesktopWindows,
                        title = stringResource(R.string.menu_desktop_mode),
                        subtitle = "Request desktop website versions in search results",
                        checked = isDesktop,
                        onCheckedChange = {
                            isDesktop = it
                            uiPreferences.setDesktopMode(it)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    SearchOptionToggle(
                        icon = Icons.Default.DarkMode,
                        title = stringResource(R.string.menu_dark_mode),
                        subtitle = "Force dark styling inside search webviews",
                        checked = isDark,
                        onCheckedChange = {
                            isDark = it
                            uiPreferences.setDarkMode(it)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    SearchOptionToggle(
                        icon = Icons.Default.BorderOuter,
                        title = stringResource(R.string.pref_border_glow_title),
                        subtitle = stringResource(R.string.pref_border_glow_subtitle),
                        checked = showBorder,
                        onCheckedChange = {
                            showBorder = it
                            uiPreferences.setShowGradientBorder(it)
                        }
                    )
                }
            }

            // ── 4. Privacy & Performance ───────────────────────────────────
            Text(
                text = stringResource(R.string.section_privacy_performance),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                SearchPrivacyControls(uiPreferences = uiPreferences)
            }

            // ── 5. Text Engines & AI Prompts ───────────────────────────────
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                TextEnginesAndAiControls(uiPreferences = uiPreferences)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SearchOptionToggle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

