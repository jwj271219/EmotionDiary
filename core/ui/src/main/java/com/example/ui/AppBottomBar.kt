package com.example.ui

import com.example.style.component.AppNavigationBarItem
import androidx.compose.runtime.Composable
import com.example.style.component.AppNavigationBar
import com.example.style.icon.AppIcons
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.style.theme.AppTheme
import com.example.style.theme.imageGrey
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.border
import androidx.compose.material3.FloatingActionButtonDefaults

@Composable
fun AppBottomBar(
    isHomeSelected: Boolean,
    isDiaryScrollSelected: Boolean,
    isSummarySelected: Boolean,
    isSettingSelected: Boolean,
    onNavigateHome: () -> Unit,
    onNavigateDiaryScroll: () -> Unit,
    onNavigateSummary: () -> Unit,
    onNavigateSetting: () -> Unit,
    onCheckTodayDiary: () -> Unit
){
    AppNavigationBar() {
        AppNavigationBarItem(
            selected = isHomeSelected,
            onClick = onNavigateHome,
            icon = {
                Icon(
                    modifier = Modifier.size(36.dp),
                    painter = painterResource(AppIcons.navigationHome),
                    contentDescription = null,
                    tint = imageGrey
                )
            }
        )
        AppNavigationBarItem(
            selected = isDiaryScrollSelected,
            onClick = onNavigateDiaryScroll,
            icon = {
                Icon(
                    modifier = Modifier.size(36.dp),
                    painter = painterResource(AppIcons.navigationDiaryScroll),
                    contentDescription = null,
                    tint = imageGrey
                )
            }
        )
        FloatingActionButton(
            onClick = onCheckTodayDiary,
            modifier = Modifier
                .size(48.dp)
                .border(2.dp, imageGrey, FloatingActionButtonDefaults.shape),
            containerColor = Color.White,
        ) {
            Icon(
                modifier = Modifier.size(36.dp),
                painter = painterResource(AppIcons.add),
                contentDescription = null,
                tint = imageGrey
            )
        }
        AppNavigationBarItem(
            selected = isSummarySelected,
            onClick = onNavigateSummary,
            icon = {
                Icon(
                    modifier = Modifier.size(36.dp),
                    painter = painterResource(AppIcons.navigationSummary),
                    contentDescription = null,
                    tint = imageGrey
                )
            }
        )
        AppNavigationBarItem(
            selected = isSettingSelected,
            onClick = onNavigateSetting,
            icon = {
                Icon(
                    modifier = Modifier.size(36.dp),
                    painter = painterResource(AppIcons.navigationSetting),
                    contentDescription = null,
                    tint = imageGrey
                )
            }
        )
    }
}

@Preview
@Composable
private fun AppBottomBarPreview(){
    AppTheme {
        AppBottomBar(
            isHomeSelected = true,
            isDiaryScrollSelected = false,
            isSummarySelected = false,
            isSettingSelected = false,
            onNavigateHome = {},
            onNavigateDiaryScroll = {},
            onNavigateSummary = {},
            onNavigateSetting = {},
            onCheckTodayDiary = {}
        )
    }
}