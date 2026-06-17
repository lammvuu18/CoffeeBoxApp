package com.vju.coffeebox.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Management", Icons.Default.Home)
    object Stats : Screen("stats", "Statistical", Icons.Default.BarChart)
}