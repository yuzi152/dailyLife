package com.example.dailylife.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dailylife.data.db.entity.JournalEntity
import com.example.dailylife.data.db.entity.TaskEntity
import com.example.dailylife.data.db.entity.TimePlanEntity
import com.example.dailylife.ui.calendar.CalendarScreen
import com.example.dailylife.ui.calendar.CalendarViewModel
import com.example.dailylife.ui.journal.JournalEditScreen
import com.example.dailylife.ui.journal.JournalListScreen
import com.example.dailylife.ui.journal.JournalViewModel
import com.example.dailylife.ui.plan.PlanEditScreen
import com.example.dailylife.ui.plan.PlanScreen
import com.example.dailylife.ui.plan.PlanViewModel
import com.example.dailylife.ui.task.TaskEditScreen
import com.example.dailylife.ui.task.TaskListScreen
import com.example.dailylife.ui.task.TaskViewModel

@Composable
fun MainNavGraph() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val bottomBarRoutes = listOf(
        Screen.Tasks.route,
        Screen.Calendar.route,
        Screen.Journal.route,
        Screen.Plan.route,
    )
    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.navigationBarsPadding(),
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(Screen.Tasks.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onSurface,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Tasks.route,
            modifier = Modifier
                .padding(innerPadding),
        ) {
            // ── Tasks ──────────────────────────────────────────
            composable(Screen.Tasks.route) {
                val vm: TaskViewModel = viewModel()
                val tasks by vm.tasks.collectAsStateWithLifecycle()
                TaskListScreen(
                    tasks = tasks,
                    onToggleComplete = { vm.toggleComplete(it) },
                    onDelete = { vm.deleteTask(it) },
                    onAddClick = { navController.navigate(Screen.TaskEdit.createRoute()) },
                    onTaskClick = { navController.navigate(Screen.TaskEdit.createRoute(it)) },
                )
            }
            composable(
                route = Screen.TaskEdit.route,
                arguments = listOf(navArgument("taskId") { type = NavType.LongType; defaultValue = -1L }),
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L
                val vm: TaskViewModel = viewModel()
                val existingTask by produceState<TaskEntity?>(null) {
                    value = if (taskId > 0) vm.getTask(taskId) else null
                }
                TaskEditScreen(
                    existingTask = existingTask,
                    onSave = { task, enableReminder -> vm.saveTask(task, enableReminder) },
                    onBack = { navController.popBackStack() },
                )
            }

            // ── Calendar ───────────────────────────────────────
            composable(Screen.Calendar.route) {
                val vm: CalendarViewModel = viewModel()
                CalendarScreen(
                    viewModel = vm,
                    onTaskClick = { navController.navigate(Screen.TaskEdit.createRoute(it)) },
                )
            }

            // ── Journal ────────────────────────────────────────
            composable(Screen.Journal.route) {
                val vm: JournalViewModel = viewModel()
                val journals by vm.journals.collectAsStateWithLifecycle()
                JournalListScreen(
                    journals = journals,
                    onAddClick = { navController.navigate(Screen.JournalEdit.createRoute()) },
                    onJournalClick = { navController.navigate(Screen.JournalEdit.createRoute(it)) },
                    onDelete = { vm.deleteJournal(it) },
                )
            }
            composable(
                route = Screen.JournalEdit.route,
                arguments = listOf(navArgument("journalId") { type = NavType.LongType; defaultValue = -1L }),
            ) { backStackEntry ->
                val journalId = backStackEntry.arguments?.getLong("journalId") ?: -1L
                val vm: JournalViewModel = viewModel()
                val existingJournal by produceState<JournalEntity?>(null) {
                    value = if (journalId > 0) vm.getJournal(journalId) else null
                }
                JournalEditScreen(
                    existingJournal = existingJournal,
                    onSave = { vm.saveJournal(it) },
                    onBack = { navController.popBackStack() },
                )
            }

            // ── Plan ───────────────────────────────────────────
            composable(Screen.Plan.route) {
                val vm: PlanViewModel = viewModel()
                PlanScreen(
                    viewModel = vm,
                    onAddClick = { navController.navigate(Screen.PlanEdit.createRoute()) },
                    onPlanClick = { navController.navigate(Screen.PlanEdit.createRoute(it)) },
                    onDelete = { vm.deletePlan(it) },
                )
            }
            composable(
                route = Screen.PlanEdit.route,
                arguments = listOf(navArgument("planId") { type = NavType.LongType; defaultValue = -1L }),
            ) { backStackEntry ->
                val planId = backStackEntry.arguments?.getLong("planId") ?: -1L
                val vm: PlanViewModel = viewModel()
                val copyPlan by vm.copyPlan.collectAsStateWithLifecycle()
                val loadedExisting by produceState<TimePlanEntity?>(null) {
                    value = if (planId > 0) vm.getPlan(planId) else null
                }
                val existingPlan = copyPlan ?: loadedExisting

                val quickCreateDate by vm.quickCreateDate.collectAsStateWithLifecycle()
                val quickCreateStartTime by vm.quickCreateStartTime.collectAsStateWithLifecycle()
                val quickCreateEndTime by vm.quickCreateEndTime.collectAsStateWithLifecycle()
                PlanEditScreen(
                    existingPlan = existingPlan,
                    onSave = { vm.savePlan(it) },
                    onBack = { navController.popBackStack() },
                    quickCreateDate = quickCreateDate,
                    quickCreateStartTime = quickCreateStartTime,
                    quickCreateEndTime = quickCreateEndTime,
                    onClearQuickCreate = { vm.clearQuickCreate() },
                    onClearCopyPlan = { vm.clearCopyPlan() },
                )
            }
        }
    }
}
