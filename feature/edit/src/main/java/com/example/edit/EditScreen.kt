package com.example.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.EmotionCategory
import com.example.model.Satisfaction
import com.example.style.component.AppButton
import com.example.style.component.AppTopAppBar
import com.example.style.icon.AppIcons
import com.example.style.theme.AppTheme
import com.example.style.theme.outLineGrey
import com.example.ui.DiaryCardItem
import com.example.ui.SelectSatisfaction
import com.example.ui.toIcon

private data class FilterItem(
    val text: String,
    val color: Color,
    val category: EmotionCategory?
)

@Composable
fun EditScreen(
    viewModel: EditViewModel = hiltViewModel(),
    date: String,
    selectedEmotion: String?,
    onNavigateToHome: () -> Unit
) {
    LaunchedEffect(date, selectedEmotion) {
        viewModel.loadDiary(date, selectedEmotion)
    }
    val editUiState by viewModel.uiState.collectAsStateWithLifecycle()
    val emotionUiState by viewModel.emotionUiState.collectAsStateWithLifecycle()


    EditScreen(
        editUiState = editUiState,
        emotionUiState = emotionUiState,
        onUpdateDiaryCard = viewModel::updateDiaryCard,
        onUpdateSatisfaction = viewModel::updateSatisfaction,
        onUpdateSearchQuery = viewModel::updateSearchQuery,
        onCreateDiaryCard = viewModel::createDiaryCard,
        onAddEmotion = viewModel::addEmotion,
        onFilter = viewModel::filterByCategory,
        onDeActiveEmotion = viewModel::deActiveEmotion,
        onDeleteDiaryCard = viewModel::deleteDiaryCard,
        onNavigateToHome = onNavigateToHome,
        onSaveDiary = viewModel::saveDiary,
        onResetEmotionFilter = viewModel::resetEmotionFilter,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditScreen(
    editUiState: EditUiState,
    emotionUiState: EmotionUiState,
    onUpdateDiaryCard: (Long, String) -> Unit,
    onUpdateSatisfaction: (Satisfaction) -> Unit,
    onUpdateSearchQuery: (String) -> Unit,
    onCreateDiaryCard: (String, String) -> Unit,
    onAddEmotion: (String, EmotionCategory, String?) -> Unit,
    onFilter: (EmotionCategory?) -> Unit,
    onDeActiveEmotion: (Int) -> Unit,
    onDeleteDiaryCard: (Long) -> Unit,
    onNavigateToHome: () -> Unit,
    onSaveDiary: (() -> Unit) -> Unit,
    onResetEmotionFilter: () -> Unit,
) {
    var showSatisfactionDialog by remember { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var showAddEmotionDialog by remember { mutableStateOf(false) }
    var showDeActiveEmotionDialog by remember { mutableStateOf(false) }
    var longClickedEmotion by remember { mutableIntStateOf(0) }
    var showDeleteCardDialog by remember { mutableStateOf(false) }
    var longClickedCard by remember { mutableLongStateOf(0L) }
    var isEmotionBarFolded by remember { mutableStateOf(true) }


    //일기 카드 삭제 확인 창
    if (showDeleteCardDialog) {
        Dialog(onDismissRequest = { showDeleteCardDialog = false }) {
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
                    Text(text = "카드를 삭제하시겠습니까?")
                    Row(
                        modifier = Modifier
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Button(
                            onClick = {
                                onDeleteDiaryCard(longClickedCard)
                                longClickedCard = 0L
                                showDeleteCardDialog = false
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
                            onClick = { showDeleteCardDialog = false },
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


    //감정 비활성화 확인 창
    if (showDeActiveEmotionDialog) {
        Dialog(onDismissRequest = { showDeActiveEmotionDialog = false }) {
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
                    Text(text = "감정을 비활성화하시겠습니까?", style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Button(
                            onClick = {
                                onDeActiveEmotion(longClickedEmotion)
                                showDeActiveEmotionDialog = false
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
                            onClick = { showDeActiveEmotionDialog = false },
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

    //만족도 선택 창
    if (showSatisfactionDialog) {
        Dialog(onDismissRequest = { showSatisfactionDialog = false }) {
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(bottom = 100.dp)
            ) {
                SelectSatisfaction(
                    onSelect = { satisfaction ->
                        showSatisfactionDialog = false
                        onUpdateSatisfaction(satisfaction)
                    },
                )
            }
        }
    }

    //감정 추가 창
    if(showAddEmotionDialog) {
        AddEmotionDialog(
            onDismiss = { showAddEmotionDialog = false },
            onAddEmotion = onAddEmotion
        )
    }

    //감정 선택 바텀시트
    if (showBottomSheet) {
        EmotionBottomSheet(
            uiState = emotionUiState,
            selectDate = editUiState.selectDate,
            onDismiss = { showBottomSheet = false },
            onUpdateSearchQuery = onUpdateSearchQuery,
            onCreateDiaryCard = onCreateDiaryCard,
            onFilter = onFilter,
            onShowAddEmotionDialog = {
                showAddEmotionDialog = true
            },
            onShowDeActiveEmotionDialog = { emotionId ->
                longClickedEmotion = emotionId
                showDeActiveEmotionDialog = true
            },
            isFolded = isEmotionBarFolded,
            onToggleFold = {isEmotionBarFolded = !isEmotionBarFolded},
            onResetEmotionState = {
                onResetEmotionFilter()
                isEmotionBarFolded = true
            },
            currentCategory = emotionUiState.currentCategory
        )
    }

    Column(modifier = Modifier.background(Color.White)){
        AppTopAppBar(
            containerColor = Color.White,
            title = { Text(text = editUiState.selectDate, style = MaterialTheme.typography.headlineMedium) },
            onClick = {
                onSaveDiary{ onNavigateToHome() }
            },
            actions = {
                IconButton(onClick = { showSatisfactionDialog = true }) {
                    Icon(
                        modifier = Modifier.width(40.dp),
                        painter = painterResource(editUiState.satisfaction.toIcon()),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f),
            verticalArrangement = Arrangement . spacedBy (8.dp),
        ) {
            itemsIndexed(editUiState.diaryCards) { index, item ->
                DiaryCardItem(
                    emotionName = item.emotionName,
                    onLongClick = {
                        longClickedCard = item.diaryCardId
                        showDeleteCardDialog = true
                    }
                ) {
                    TextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = item.content.orEmpty(),
                        onValueChange = { newText ->
                            onUpdateDiaryCard(item.diaryCardId, newText)
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            disabledContainerColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                AppButton(
                    onClick = { showBottomSheet = true },
                ) {
                    Icon(painterResource(AppIcons.add), contentDescription = null)
                    Text(text = "새 카드")
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                AppButton(
                    onClick = {
                        onSaveDiary{ onNavigateToHome() }

                    }
                ) {
                    Text(text = "저장하기")
                }
            }
        }
    }
}


@Preview
@Composable
private fun EditScreenPreView() {
    AppTheme{
        EditScreen(
            editUiState = EditUiState(),
            emotionUiState = EmotionUiState(),
            onUpdateDiaryCard = { _, _ -> },
            onUpdateSatisfaction = {},
            onUpdateSearchQuery = {},
            onCreateDiaryCard = { _, _ -> },
            onFilter = {},
            onDeActiveEmotion = {},
            onDeleteDiaryCard = {},
            onNavigateToHome = {},
            onSaveDiary = {},
            onResetEmotionFilter = {},
            onAddEmotion = {_, _, _ -> }
        )
    }
}