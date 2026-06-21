package com.example.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Satisfaction
import com.example.style.component.AppButton
import com.example.style.component.AppTopAppBar
import com.example.style.theme.backgroundBlue
import com.example.ui.Calendar
import com.example.ui.SelectSatisfaction
import com.example.ui.YearMonthWheelPicker
import com.example.ui.toIcon
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToEdit: (String, String?) -> Unit,
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onNavigateToEdit = onNavigateToEdit,
        onCreateDiary = viewModel::createDiary,
        onUpdateCurrentYearMonth = viewModel::updateCurrentYearMonth,
        onUpdateRecommendEmotionGuide = viewModel::updateRecommendEmotionGuide,
    )
}

@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToEdit: (String, String?) -> Unit,
    onCreateDiary: (String, Satisfaction, () -> Unit) -> Unit,
    onUpdateCurrentYearMonth: (YearMonth) -> Unit,
    onUpdateRecommendEmotionGuide: () -> Unit,
){
    var showSatisfactionDialog by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf("") }
    var showWheelPicker by remember { mutableStateOf(false) }
    var selectedEmotion by remember { mutableStateOf<String?>(null) }


    if(showWheelPicker) {
        Dialog(onDismissRequest = { showWheelPicker = false },){
            YearMonthWheelPicker(
                currentYearMonth = uiState.currentYearMonth,
                onSelect = { year, month ->
                    showWheelPicker = false
                    onUpdateCurrentYearMonth(YearMonth.of(year, month))
                }
            )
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

                        val emotionName = selectedEmotion
                        val date  = selectedDate

                        onCreateDiary(
                            date,
                            satisfaction,
                        ) {
                            onNavigateToEdit(date, emotionName)
                            if(emotionName != null) {
                                onUpdateRecommendEmotionGuide()
                                selectedEmotion = null
                            }
                        }
                    },
                )
            }
        }
    }

    Column(modifier = Modifier.background(backgroundBlue)) {
        AppTopAppBar(
            title = {},
            isBackButton = false,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 24.dp)
        ) {
            val satisfactionMap = remember(uiState.dateCell) {
                uiState.dateCell.associate {
                    LocalDate.parse(it.date) to it.satisfaction
                }
            }

            Calendar(
                currentYearMonth = uiState.currentYearMonth,
                onDateClick = { date ->
                    if(LocalDate.now() >= date ){
                        val satisfaction = satisfactionMap[date]

                        if (satisfaction != null) {
                            onNavigateToEdit(date.toString(), null)
                        } else {
                            selectedDate = date.toString()
                            showSatisfactionDialog = true
                        }
                    }
                },
                onMonthClick = { showWheelPicker = true },
                dateCellContent = { date ->
                    satisfactionMap[date]?.let{ satisfaction ->
                        Icon(
                            painter = painterResource(
                                satisfaction.toIcon()
                            ),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    }
                },
                onSwipeNext = { onUpdateCurrentYearMonth(uiState.currentYearMonth.plusMonths(1)) },
                onSwipePrev = { onUpdateCurrentYearMonth(uiState.currentYearMonth.minusMonths(1)) },
            )
            Box(modifier = Modifier.weight(1f)){
                Card(
                    modifier = Modifier
                        .width(326.dp)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 88.dp),
                    elevation = CardDefaults.cardElevation(1.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Box(modifier = Modifier.padding(bottom = 8.dp)) {
                            Text(
                                text = uiState.recommendEmotionGuide.emotionName,
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                        Text(
                            text = uiState.recommendEmotionGuide.description,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = uiState.recommendEmotionGuide.question,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        AppButton(
                            modifier = Modifier.padding(top = 8.dp),
                            onClick = {
                                if (satisfactionMap[LocalDate.now()] == null) {
                                    selectedDate = LocalDate.now().toString()
                                    selectedEmotion = uiState.recommendEmotionGuide.emotionName
                                    showSatisfactionDialog = true
                                } else {
                                    onNavigateToEdit(
                                        LocalDate.now().toString(),
                                        uiState.recommendEmotionGuide.emotionName
                                    )
                                    onUpdateRecommendEmotionGuide()
                                }
                            },
                        ) {
                            Text(
                                text = "일기 쓰기",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}





@Preview
@Composable
private fun HomeScreenPreview(){
    HomeScreen(
        uiState = HomeUiState(),
        onNavigateToEdit = { _, _ -> },
        onCreateDiary = { _, _, _ -> },
        onUpdateCurrentYearMonth = {},
        onUpdateRecommendEmotionGuide = {},
    )
}