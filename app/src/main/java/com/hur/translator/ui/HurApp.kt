package com.hur.translator.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Filled.Home),
    Translate("Translate", Icons.Filled.Edit),
    Conversation("Conversation", Icons.Filled.Person),
    History("History", Icons.Filled.DateRange),
    Settings("Settings", Icons.Filled.Settings)
}

@Composable
fun HurApp() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val open: (String) -> Unit = { route ->
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    Scaffold(bottomBar = {
        NavigationBar {
            Tab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = entry?.destination?.route == tab.name,
                    onClick = { open(tab.name) },
                    icon = { Icon(tab.icon, contentDescription = null) },
                    label = { Text(tab.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }) { padding ->
        NavHost(nav, startDestination = Tab.Home.name, Modifier.padding(padding)) {
            Tab.entries.forEach { tab ->
                composable(tab.name) {
                    when (tab) {
                        Tab.Home -> HomeScreen(open)
                        Tab.History -> HistoryScreen()
                        Tab.Translate -> TranslateScreen()
                        Tab.Conversation -> ConversationScreen()
                        else -> Placeholder(tab.label)
                    }
                }
            }
        }
    }
}

/** Temporary screen, replaced phase by phase. */
@Composable
private fun Placeholder(title: String) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text("This screen is not built yet.")
    }
}
