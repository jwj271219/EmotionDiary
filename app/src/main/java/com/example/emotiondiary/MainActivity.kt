package com.example.emotiondiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.style.theme.AppTheme
import com.example.ui.AppBottomBar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        AppNavGraph(
                            navController = navController,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )

                        if (currentRoute != EDIT_ROUTE && currentRoute != DEACTIVE_EMOTION_ROUTE) {
                            AppBottomBar(
                                isHomeSelected = currentRoute == HOME_ROUTE,
                                isDiaryScrollSelected = currentRoute == DIARY_SCROLL_ROUTE,
                                isSummarySelected = currentRoute == SUMMARY_ROUTE,
                                isSettingSelected = currentRoute == SETTING_ROUTE,
                                onNavigateHome = {
                                    navController.navigate(HOME_ROUTE) {
                                        popUpTo(HOME_ROUTE) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateDiaryScroll = {
                                    navController.navigate(DIARY_SCROLL_ROUTE) {
                                        popUpTo(HOME_ROUTE) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateSummary = {
                                    navController.navigate(SUMMARY_ROUTE) {
                                        popUpTo(HOME_ROUTE) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateSetting = {
                                    navController.navigate(SETTING_ROUTE) {
                                        popUpTo(HOME_ROUTE) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onCheckTodayDiary = {}
                            )
                        }
                    }
                }
            }
        }
    }
}
