package com.example.emotiondiary

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.edit.EditScreen
import com.example.home.HomeScreen
import com.example.model.Satisfaction
import com.example.diaryscroll.DiaryScrollScreen
import androidx.compose.ui.Modifier
const val HOME_ROUTE = "home"
const val EDIT_ROUTE = "edit/{date}/{satisfaction}"
const val DIARY_SCROLL_ROUTE = "diaryScroll"
const val SUMMARY_ROUTE = "summary"
const val SETTING_ROUTE = "setting"


@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier
) {
    NavHost(
        navController = navController,
        startDestination = HOME_ROUTE,
        modifier = modifier
    ) {
        composable(HOME_ROUTE) {
            HomeScreen(
                onNavigateToEdit = { date, satisfaction ->
                    navController.navigate("edit/$date/${satisfaction}")
                }
            )
        }
        composable(
            route = EDIT_ROUTE,
            arguments = listOf(
                navArgument("date") { type = NavType.StringType },
                navArgument("satisfaction") { type = NavType.StringType },
            )
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.getString("date").orEmpty()
            val satisfaction = backStackEntry.arguments
                ?.getString("satisfaction")
                ?.let { Satisfaction.valueOf(it) }
                ?: Satisfaction.NORMAL

            EditScreen(
                date = date,
                satisfaction = satisfaction,
                onNavigateToHome = {
                    navController.navigate(route = HOME_ROUTE) {
                        popUpTo(HOME_ROUTE) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(route = DIARY_SCROLL_ROUTE) {
            DiaryScrollScreen()
        }
    }
}
