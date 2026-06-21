package com.example.emotiondiary

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.diaryscroll.DiaryScrollScreen
import com.example.edit.EditScreen
import com.example.home.HomeScreen
import com.example.setting.DeActiveEmotionScreen
import com.example.setting.SettingScreen
import com.example.summary.SummaryScreen

const val HOME_ROUTE = "home"
const val EDIT_ROUTE = "edit/{date}?emotionName={emotionName}"
const val DIARY_SCROLL_ROUTE = "diaryScroll"
const val SUMMARY_ROUTE = "summary"
const val SETTING_ROUTE = "setting"
const val DEACTIVE_EMOTION_ROUTE = "deActiveEmotion"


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
                onNavigateToEdit = { date, emotionName ->
                    val encodedEmotionName = Uri.encode(emotionName.orEmpty())

                    navController.navigate(
                        "edit/$date?emotionName=$encodedEmotionName"
                    )
                }
            )
        }
        composable(
            route = EDIT_ROUTE,
            arguments = listOf(
                navArgument("date") { type = NavType.StringType },
                navArgument("emotionName") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            )
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.getString("date").orEmpty()
            val selectedEmotion = backStackEntry.arguments
                ?.getString("emotionName")
                ?.takeIf { it.isNotEmpty() }

            EditScreen(
                date = date,
                selectedEmotion = selectedEmotion,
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
        composable(route = SUMMARY_ROUTE) {
            SummaryScreen()
        }
        composable(route = SETTING_ROUTE) {
            SettingScreen(
                onNavigateToDeActiveEmotion = {
                    navController.navigate(DEACTIVE_EMOTION_ROUTE)
                }
            )
        }
        composable(route = DEACTIVE_EMOTION_ROUTE) {
            DeActiveEmotionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
