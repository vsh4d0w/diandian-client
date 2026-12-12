package com.diandian.bookkeeping.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME(
        route = "home",
        label = "账单",
        icon = Icons.AutoMirrored.Filled.MenuBook,
    ),
    CALENDAR(
        route = "calendar",
        label = "日历",
        icon = Icons.Filled.CalendarMonth,
    ),
    ASSET(
        route = "asset",
        label = "资产",
        icon = Icons.Filled.AccountBalanceWallet,
    ),
    STATISTICS(
        route = "statistics",
        label = "统计",
        icon = Icons.Filled.PieChart,
    ),
    SETTINGS(
        route = "settings",
        label = "设置",
        icon = Icons.Filled.Settings,
    ),
}
