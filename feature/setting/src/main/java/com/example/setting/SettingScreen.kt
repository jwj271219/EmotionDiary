package com.example.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.style.component.AppTopAppBar
import com.example.style.component.SettingItem
import com.example.style.theme.backgroundBlue

@Composable
fun SettingScreen(
    viewModel: SettingViewModel = hiltViewModel(),
    onNavigateToDeActiveEmotion: () -> Unit,
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingScreen(
        uiState = uiState,
        onNavigateToDeActiveEmotion = onNavigateToDeActiveEmotion
    )
}

@Composable
internal fun SettingScreen(
    uiState: SettingUiState,
    onNavigateToDeActiveEmotion: () -> Unit,
){
    Column(modifier = Modifier.background(backgroundBlue)){
        AppTopAppBar(
            title = { Text(text = "설정", style = MaterialTheme.typography.headlineMedium) },
            isBackButton = false
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
        ) {
            SettingItem(
                title = "비활성화 감정",
                onClick = onNavigateToDeActiveEmotion
            )
        }
    }
}