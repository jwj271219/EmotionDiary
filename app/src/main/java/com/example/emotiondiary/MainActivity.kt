package com.example.emotiondiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.example.style.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue
import com.example.ui.AppBottomBar
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth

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

                        if (currentRoute != EDIT_ROUTE) {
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
                                onNavigateSummary = {},
                                onNavigateSetting = {},
                                onCheckTodayDiary = {}
                            )
                        }
                    }
                }
            }
        }
    }
}
