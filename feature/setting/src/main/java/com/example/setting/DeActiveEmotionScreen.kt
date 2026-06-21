package com.example.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.style.component.AppTopAppBar
import com.example.style.theme.outLineGrey
import com.example.ui.EmotionItem

@Composable
fun DeActiveEmotionScreen(
    viewModel: DeActiveEmotionViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DeActiveEmotionScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onActiveEmotion = viewModel::activeEmotion
    )
}

@Composable
internal fun DeActiveEmotionScreen(
    uiState: DeActiveEmotionUiState,
    onNavigateBack: () -> Unit,
    onActiveEmotion: (Int) -> Unit,
){
    var selectedEmotion by remember { mutableStateOf(0) }
    var showActiveEmotionDialog by remember {mutableStateOf(false)}

    if(showActiveEmotionDialog) {
        Dialog(onDismissRequest = { showActiveEmotionDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White,
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Text(text = "감정을 활성화하시겠습니까?", style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Button(
                            onClick = {
                                onActiveEmotion(selectedEmotion)
                                showActiveEmotionDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = outLineGrey,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(text = "확인", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { showActiveEmotionDialog = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = outLineGrey,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(text = "취소", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.background(Color.White)){
        AppTopAppBar(
            containerColor = Color.White,
            title = { Text(text = "비활성화 감정", style = MaterialTheme.typography.headlineMedium) },
            onClick = onNavigateBack,
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            //감정 버튼
            items(uiState.deActiveEmotionList) { item ->
                EmotionItem(
                    emotion = item,
                    onClick = {
                        selectedEmotion = item.emotionId
                        showActiveEmotionDialog = true
                    },
                )
            }
        }
    }
}