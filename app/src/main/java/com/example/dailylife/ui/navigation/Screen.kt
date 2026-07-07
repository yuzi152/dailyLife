package com.example.dailylife.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object Tasks : Screen("tasks")
    data object Calendar : Screen("calendar")
    data object Journal : Screen("journal")
    data object Plan : Screen("plan")
    data object TaskEdit : Screen("task_edit/{taskId}") {
        fun createRoute(taskId: Long = -1) = "task_edit/$taskId"
    }
    data object JournalEdit : Screen("journal_edit/{journalId}") {
        fun createRoute(journalId: Long = -1) = "journal_edit/$journalId"
    }
    data object PlanEdit : Screen("plan_edit/{planId}") {
        fun createRoute(planId: Long = -1) = "plan_edit/$planId"
    }
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

val bottomNavItems = listOf(
    BottomNavItem(
        label = "待办",
        route = Screen.Tasks.route,
        selectedIcon = Icons.Filled.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle,
    ),
    BottomNavItem(
        label = "日历",
        route = Screen.Calendar.route,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
    ),
    BottomNavItem(
        label = "日记",
        route = Screen.Journal.route,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
    ),
    BottomNavItem(
        label = "规划",
        route = Screen.Plan.route,
        selectedIcon = Icons.Filled.Schedule,
        unselectedIcon = Icons.Outlined.Schedule,
    ),
)
