package com.akslabs.circletosearch.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.akslabs.circletosearch.R
import com.akslabs.circletosearch.ui.screens.AboutSettingsScreen
import com.akslabs.circletosearch.ui.screens.HomeScreen
import com.akslabs.circletosearch.ui.screens.SearchConfigScreen
import com.akslabs.circletosearch.ui.screens.TriggersScreen

enum class MainTab(val index: Int) {
    HOME(0),
    TRIGGERS(1),
    SEARCH(2),
    SETTINGS(3)
}

@Composable
fun MainScaffold(
    initialPage: String? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember {
        mutableStateOf(
            when (initialPage) {
                "triggers" -> MainTab.TRIGGERS
                "search" -> MainTab.SEARCH
                "general", "about" -> MainTab.SETTINGS
                else -> MainTab.HOME
            }
        )
    }

    var showingZones by remember { mutableStateOf(initialPage == "zones") }

    LaunchedEffect(initialPage) {
        if (initialPage != null) {
            when (initialPage) {
                "triggers" -> {
                    selectedTab = MainTab.TRIGGERS
                    showingZones = false
                }
                "zones" -> showingZones = true
                "search" -> {
                    selectedTab = MainTab.SEARCH
                    showingZones = false
                }
                "general", "about" -> {
                    selectedTab = MainTab.SETTINGS
                    showingZones = false
                }
            }
        }
    }

    if (showingZones) {
        OverlaySettingsScreen(
            onBack = { showingZones = false },
            initialPage = "zones"
        )
        return
    }

    BackHandler(enabled = selectedTab != MainTab.HOME) {
        selectedTab = MainTab.HOME
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = NavigationBarDefaults.Elevation
            ) {
                // Home
                NavigationBarItem(
                    selected = selectedTab == MainTab.HOME,
                    onClick = { selectedTab = MainTab.HOME },
                    icon = {
                        Icon(
                            if (selectedTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = stringResource(R.string.nav_home)
                        )
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_home),
                            fontWeight = if (selectedTab == MainTab.HOME) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )

                // Triggers
                NavigationBarItem(
                    selected = selectedTab == MainTab.TRIGGERS,
                    onClick = { selectedTab = MainTab.TRIGGERS },
                    icon = {
                        Icon(
                            if (selectedTab == MainTab.TRIGGERS) Icons.Filled.TouchApp else Icons.Outlined.TouchApp,
                            contentDescription = stringResource(R.string.nav_triggers)
                        )
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_triggers),
                            fontWeight = if (selectedTab == MainTab.TRIGGERS) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )

                // Search
                NavigationBarItem(
                    selected = selectedTab == MainTab.SEARCH,
                    onClick = { selectedTab = MainTab.SEARCH },
                    icon = {
                        Icon(
                            if (selectedTab == MainTab.SEARCH) Icons.Filled.Search else Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.nav_search)
                        )
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_search),
                            fontWeight = if (selectedTab == MainTab.SEARCH) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )

                // Settings & About
                NavigationBarItem(
                    selected = selectedTab == MainTab.SETTINGS,
                    onClick = { selectedTab = MainTab.SETTINGS },
                    icon = {
                        Icon(
                            if (selectedTab == MainTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.nav_settings)
                        )
                    },
                    label = {
                        Text(
                            stringResource(R.string.nav_settings),
                            fontWeight = if (selectedTab == MainTab.SETTINGS) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(animationSpec = androidx.compose.animation.core.tween(180))
                    .togetherWith(fadeOut(animationSpec = androidx.compose.animation.core.tween(140)))
            },
            label = "tabSwitch",
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) { tab ->
            when (tab) {
                MainTab.HOME -> HomeScreen(
                    onNavigateToTab = { index ->
                        when (index) {
                            1 -> selectedTab = MainTab.TRIGGERS
                            2 -> selectedTab = MainTab.SEARCH
                            3 -> selectedTab = MainTab.SETTINGS
                        }
                    }
                )
                MainTab.TRIGGERS -> TriggersScreen(
                    onOpenZones = { showingZones = true }
                )
                MainTab.SEARCH -> SearchConfigScreen()
                MainTab.SETTINGS -> AboutSettingsScreen()
            }
        }
    }
}

