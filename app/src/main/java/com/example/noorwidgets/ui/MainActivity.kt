package com.example.noorwidgets.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.data.model.UserPreferences
import com.example.noorwidgets.ui.screens.HomeScreen
import com.example.noorwidgets.ui.screens.LocationScreen
import com.example.noorwidgets.ui.screens.SettingsScreen
import com.example.noorwidgets.ui.screens.ToolsScreen
import com.example.noorwidgets.ui.screens.WidgetStudioScreen
import com.example.noorwidgets.ui.theme.NoorWidgetsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as NoorWidgetsApplication

        setContent {
            NoorWidgetsTheme {
                NoorWidgetsApp(app = app)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoorWidgetsApp(app: NoorWidgetsApplication) {
    val prefs by app.container.preferencesRepository.userPreferencesFlow
        .collectAsStateWithLifecycle(initialValue = UserPreferences())

    val state = remember(prefs) {
        app.container.prayerRepository.computeWidgetState(prefs = prefs, showSunrise = true)
    }

    LaunchedEffect(Unit) {
        app.container.alarmScheduler.scheduleNextFromPreferences()
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        Triple("Today", Icons.Default.Schedule, 0),
        Triple("Studio", Icons.Default.Widgets, 1),
        Triple("Tools", Icons.Default.Explore, 2),
        Triple("Location", Icons.Default.LocationOn, 3),
        Triple("Settings", Icons.Default.Settings, 4)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NoorWidgets") }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> HomeScreen(
                app = app,
                state = state,
                modifier = Modifier.padding(innerPadding)
            )
            1 -> WidgetStudioScreen(
                app = app,
                state = state,
                modifier = Modifier.padding(innerPadding)
            )
            2 -> ToolsScreen(
                app = app,
                prefs = prefs,
                state = state,
                modifier = Modifier.padding(innerPadding)
            )
            3 -> LocationScreen(
                app = app,
                prefs = prefs,
                modifier = Modifier.padding(innerPadding)
            )
            4 -> SettingsScreen(
                app = app,
                prefs = prefs,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
