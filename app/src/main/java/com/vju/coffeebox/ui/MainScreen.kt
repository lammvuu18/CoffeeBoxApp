package com.vju.coffeebox.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vju.coffeebox.data.BookingHistory
import com.vju.coffeebox.data.CoffeeBox

@Composable
fun MainScreen(
    // Các tham số này copy từ MainActivity sang để truyền vào CoffeeBoxScreen
    boxes: List<CoffeeBox>,
    history: List<BookingHistory>,
    onToggleStatus: (CoffeeBox) -> Unit,
    onAddBox: (String, String, String, Int, Double, Double?) -> Unit,
    onEditBox: (CoffeeBox) -> Unit,
    onDeleteBox: (CoffeeBox) -> Unit,
    onSaveHistory: (BookingHistory) -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val items = listOf(Screen.Home, Screen.Stats)

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                // Tránh việc nhấn 1 tab nhiều lần tạo ra nhiều màn hình chồng lên nhau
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
        // Đây là nơi các màn hình thực sự được tráo đổi
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Màn hình 1: Quản lý Box
            composable(Screen.Home.route) {
                CoffeeBoxScreen(
                    boxes = boxes,
                    onToggleStatus = onToggleStatus,
                    onAddBox = onAddBox,
                    onEditBox = onEditBox,
                    onDeleteBox = onDeleteBox,
                    onSaveHistory = onSaveHistory
                )
            }

            // Màn hình 2: Thống kê
            composable(Screen.Stats.route) {
                StatsScreen(history = history)
            }
        }
    }
}