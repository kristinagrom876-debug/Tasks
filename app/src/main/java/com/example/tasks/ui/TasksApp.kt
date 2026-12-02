package com.example.tasks.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private const val TASKS_ROUTE = "tasks"
private const val TASK_DETAILS_ROUTE = "taskDetails/{taskId}"
private const val TASK_EDIT_ROUTE = "taskEdit?taskId={taskId}"

@Composable
fun TasksApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = TASKS_ROUTE) {
        composable(TASKS_ROUTE) {
            TasksScreen(
                onTaskClick = { taskId ->
                    navController.navigate("taskDetails/$taskId")
                },
                onAddTaskClick = {
                    navController.navigate("taskEdit?taskId=0")
                }
            )
        }

        composable(
            route = TASK_DETAILS_ROUTE,
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) {
            TaskDetailsScreen(
                onEditTask = { taskId ->
                    navController.navigate("taskEdit?taskId=$taskId")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = TASK_EDIT_ROUTE,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) {
            TaskEditScreen(navigateBack = { navController.popBackStack() })
        }
    }
}
