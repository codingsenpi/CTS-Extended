/*
 * Copyright (C) 2025 AKS-Labs
 */

package com.akslabs.circletosearch.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akslabs.circletosearch.R
import com.akslabs.circletosearch.data.SearchEngine
import com.akslabs.circletosearch.utils.UIPreferences
import com.akslabs.circletosearch.utils.VisualSearchMode

/**
 * A unified search method selector component that allows users to switch
 * between Multi-Search and Google Lens modes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchMethodSelector(
    isLensOnly: Boolean,
    onMethodChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.section_search_method),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                onClick = { onMethodChange(false) },
                selected = !isLensOnly,
                icon = { SegmentedButtonDefaults.Icon(!isLensOnly) },
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ManageSearch,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.search_method_multi), style = MaterialTheme.typography.labelLarge)
                }
            }
            SegmentedButton(
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                onClick = { onMethodChange(true) },
                selected = isLensOnly,
                icon = { SegmentedButtonDefaults.Icon(isLensOnly) },
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.search_method_lens), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/**
 * A reactive wrapper for SearchMethodSelector that observes UIPreferences.
 * Uses the flow as the single source of truth so that all instances
 * (Home screen and Settings sheet) are always synchronized.
 */
@Composable
fun UnifiedSearchMethodSelector(
    uiPreferences: UIPreferences,
    modifier: Modifier = Modifier
) {
    // The flow IS the state — one reactive source drives both Home and Settings.
    // Writing via setUseGoogleLensOnly() triggers the SharedPreferences listener,
    // which emits into this flow, which recomposes this composable instantly.
    val context = LocalContext.current
    val isLensOnly by uiPreferences.observeUseGoogleLensOnly().collectAsState(
        initial = uiPreferences.isUseGoogleLensOnly()
    )
    var showUnavailableDialog by remember { mutableStateOf(false) }

    SearchMethodSelector(
        isLensOnly = isLensOnly,
        onMethodChange = { newValue ->
            if (newValue && !isGoogleLensAppAvailable(context)) {
                showUnavailableDialog = true
            } else {
                // commit() ensures the write is synchronous so the accessibility
                // service and CircleToSearchScreen both read the updated value
                // before the search is triggered.
                uiPreferences.setUseGoogleLensOnly(newValue)
            }
        },
        modifier = modifier
    )

    if (showUnavailableDialog) {
        AlertDialog(
            onDismissRequest = { showUnavailableDialog = false },
            title = { Text(stringResource(R.string.lens_unavailable_title)) },
            text = { Text(stringResource(R.string.lens_unavailable_message)) },
            confirmButton = {
                TextButton(onClick = { showUnavailableDialog = false }) {
                    Text(stringResource(android.R.string.ok))
                }
            }
        )
    }
}

/**
 * Shared Privacy & Performance controls for visual search behavior
 * (Instant / Ask / Offline) and background tab preloading.
 */
@Composable
fun SearchPrivacyControls(
    uiPreferences: UIPreferences,
    modifier: Modifier = Modifier
) {
    val visualMode by uiPreferences.observeVisualSearchMode().collectAsState(
        initial = uiPreferences.getVisualSearchMode()
    )
    var tabPreloading by remember { mutableStateOf(uiPreferences.isTabPreloadingEnabled()) }

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.pref_visual_search_mode_title),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        val modes = listOf(
            Triple(VisualSearchMode.INSTANT, R.string.visual_mode_instant, R.string.visual_mode_instant_desc),
            Triple(VisualSearchMode.ASK, R.string.visual_mode_ask, R.string.visual_mode_ask_desc),
            Triple(VisualSearchMode.OFFLINE, R.string.visual_mode_offline, R.string.visual_mode_offline_desc),
        )
        modes.forEach { (mode, titleRes, descRes) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { uiPreferences.setVisualSearchMode(mode) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = visualMode == mode,
                    onClick = { uiPreferences.setVisualSearchMode(mode) }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = stringResource(descRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val next = !tabPreloading
                    tabPreloading = next
                    uiPreferences.setTabPreloadingEnabled(next)
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = if (tabPreloading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.pref_tab_preloading_title),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = stringResource(R.string.pref_tab_preloading_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = tabPreloading,
                onCheckedChange = {
                    tabPreloading = it
                    uiPreferences.setTabPreloadingEnabled(it)
                }
            )
        }
    }
}

/**
 * Shared Text Search Engine chips (including Ecosia, Qwant, Perplexity, Custom %s)
 * and AI Image Prompt inputs for Duck.ai and Brave Leo.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TextEnginesAndAiControls(
    uiPreferences: UIPreferences,
    modifier: Modifier = Modifier
) {
    val enabledIds = remember {
        mutableStateListOf(*uiPreferences.getEnabledTextEngineIds().toTypedArray())
    }
    var customEnabled by remember { mutableStateOf(uiPreferences.isCustomTextEngineEnabled()) }
    var customName by remember { mutableStateOf(uiPreferences.getCustomTextEngineName()) }
    var customUrl by remember { mutableStateOf(uiPreferences.getCustomTextEngineUrl()) }

    var duckPrompt by remember { mutableStateOf(uiPreferences.getAiPrompt(SearchEngine.DuckAI)) }
    var leoPrompt by remember { mutableStateOf(uiPreferences.getAiPrompt(SearchEngine.BraveLeo)) }

    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.section_text_engines),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.section_text_engines_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SearchEngine.textEngines().forEach { engine ->
                val selected = enabledIds.contains(engine.id)
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (selected) {
                            if (enabledIds.size > 1 || customEnabled) {
                                enabledIds.remove(engine.id)
                            }
                        } else {
                            enabledIds.add(engine.id)
                        }
                        uiPreferences.setEnabledTextEngineIds(enabledIds.toSet())
                    },
                    label = { Text(engine.getDisplayName(LocalContext.current)) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
            FilterChip(
                selected = customEnabled,
                onClick = {
                    val next = !customEnabled
                    if (next || enabledIds.isNotEmpty()) {
                        customEnabled = next
                        uiPreferences.setCustomTextEngineEnabled(next)
                    }
                },
                label = { Text(stringResource(R.string.engine_custom)) },
                leadingIcon = if (customEnabled) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null
            )
        }

        if (customEnabled) {
            OutlinedTextField(
                value = customName,
                onValueChange = {
                    customName = it
                    uiPreferences.setCustomTextEngineName(it)
                },
                label = { Text(stringResource(R.string.custom_engine_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customUrl,
                onValueChange = {
                    customUrl = it
                    uiPreferences.setCustomTextEngineUrl(it)
                },
                label = { Text(stringResource(R.string.custom_engine_url_label)) },
                placeholder = { Text("https://searx.example/search?q=%s") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 4.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )

        Text(
            text = stringResource(R.string.section_ai_prompts),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            ),
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = duckPrompt,
            onValueChange = {
                duckPrompt = it
                uiPreferences.setAiPrompt(SearchEngine.DuckAI, it)
            },
            label = { Text(stringResource(R.string.ai_prompt_label, SearchEngine.DuckAI.name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = leoPrompt,
            onValueChange = {
                leoPrompt = it
                uiPreferences.setAiPrompt(SearchEngine.BraveLeo, it)
            },
            label = { Text(stringResource(R.string.ai_prompt_label, SearchEngine.BraveLeo.name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
