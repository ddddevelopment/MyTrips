package com.example.mytrips

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import androidx.navigation.toRoute
import com.example.mytrips.data.db.AppDatabase
import com.example.mytrips.data.repository.TripRepository
import com.example.mytrips.ui.navigation.Screen
import com.example.mytrips.ui.screens.*
import com.example.mytrips.ui.theme.MyTripsTheme
import com.example.mytrips.ui.viewmodel.TripViewModel
import com.example.mytrips.ui.viewmodel.TripViewModelFactory

class MainActivity : ComponentActivity() {
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { TripRepository(database.tripDao()) }
    private val viewModel: TripViewModel by viewModels { TripViewModelFactory(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyTripsTheme {
                MainScreen()
            }
        }
    }

    @Composable
    fun MainScreen() {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val items = listOf(
            NavigationItem("Список", Screen.TripList, Icons.AutoMirrored.Filled.List),
            NavigationItem("Статистика", Screen.Stats, Icons.Default.BarChart),
            NavigationItem("Настройки", Screen.Settings, Icons.Default.Settings)
        )

        Scaffold(
            bottomBar = {
                NavigationBar {
                    items.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = currentDestination?.hierarchy?.any { it.hasRoute(item.screen::class) } == true,
                            onClick = {
                                navController.navigate(item.screen) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.TripList,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable<Screen.TripList> {
                    TripListScreen(
                        viewModel = viewModel,
                        onAddTrip = { navController.navigate(Screen.TripDetail(0)) },
                        onTripClick = { id -> navController.navigate(Screen.TripDetail(id)) }
                    )
                }
                composable<Screen.Stats> {
                    StatsScreen(viewModel)
                }
                composable<Screen.Settings> {
                    SettingsScreen(viewModel)
                }
                composable<Screen.TripDetail> { backStackEntry ->
                    val detail: Screen.TripDetail = backStackEntry.toRoute()
                    TripDetailScreen(
                        tripId = detail.tripId,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

data class NavigationItem(val title: String, val screen: Any, val icon: ImageVector)
