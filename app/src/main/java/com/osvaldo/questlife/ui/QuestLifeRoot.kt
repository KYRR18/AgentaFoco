package com.osvaldo.questlife.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.osvaldo.questlife.ui.theme.E4Colors
import com.osvaldo.questlife.ui.theme.QuestLifeTheme

private enum class Tab(val label: String, val icon: ImageVector) {
    Hero("Héroe", Icons.Filled.Shield),
    Quests("Misiones", Icons.Filled.Checklist),
    Rewards("Tienda", Icons.Filled.Storefront),
    Stats("Estadísticas", Icons.Filled.BarChart),
    Settings("Ajustes", Icons.Filled.Settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestLifeRoot() {
    QuestLifeTheme {
        var selected by rememberSaveable { mutableStateOf(Tab.Hero) }
        val pages = rememberSaveableStateHolder()
        BackHandler(enabled = selected != Tab.Hero) { selected = Tab.Hero }
        Surface(color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp
                val compactLabels = maxWidth < 360.dp
                Row(Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(containerColor = Color.White, contentColor = E4Colors.navy) {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                Tab.entries.forEach { tab ->
                                    NavigationRailItem(
                                        selected = selected == tab,
                                        onClick = { selected = tab },
                                        icon = { Icon(tab.icon, null) },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                        colors = NavigationRailItemDefaults.colors(
                                            indicatorColor = E4Colors.blue,
                                            selectedIconColor = Color.White,
                                            selectedTextColor = E4Colors.navy,
                                            unselectedIconColor = E4Colors.slate,
                                            unselectedTextColor = E4Colors.slate,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = if (useRail) {
                            WindowInsets.safeDrawing.only(
                                WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom,
                            )
                        } else {
                            WindowInsets.safeDrawing
                        },
                        topBar = {
                            TopAppBar(
                                title = { Text("Agenda Foco", style = MaterialTheme.typography.titleLarge) },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = E4Colors.navy,
                                    scrolledContainerColor = E4Colors.navy,
                                    titleContentColor = Color.White,
                                ),
                            )
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = Color.White,
                                    contentColor = E4Colors.navy,
                                    tonalElevation = 0.dp,
                                ) {
                                    Tab.entries.forEach { tab ->
                                        val shortLabel = tab == Tab.Stats && compactLabels
                                        NavigationBarItem(
                                            selected = selected == tab,
                                            onClick = { selected = tab },
                                            icon = { Icon(tab.icon, if (shortLabel) tab.label else null) },
                                            label = {
                                                Text(
                                                    if (shortLabel) "Datos" else tab.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 2,
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                indicatorColor = E4Colors.blue,
                                                selectedIconColor = Color.White,
                                                selectedTextColor = E4Colors.navy,
                                                unselectedIconColor = E4Colors.slate,
                                                unselectedTextColor = E4Colors.slate,
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                    ) { padding ->
                        Box(
                            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                                pages.SaveableStateProvider(selected.name) {
                                    when (selected) {
                                        Tab.Hero -> CharacterScreen()
                                        Tab.Quests -> QuestsScreen()
                                        Tab.Rewards -> RewardsScreen()
                                        Tab.Stats -> StatsScreen()
                                        Tab.Settings -> SettingsScreen()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
