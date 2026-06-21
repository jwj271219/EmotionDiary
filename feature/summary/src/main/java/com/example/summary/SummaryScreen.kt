package com.example.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.style.component.AppButton
import com.example.style.component.AppTopAppBar
import com.example.style.icon.AppIcons
import com.example.style.theme.backgroundBlue
import com.example.style.theme.buttonBlue
import com.example.ui.Calendar
import com.example.ui.CollapsibleBar
import com.example.ui.YearMonthWheelPicker
import java.time.LocalDate
import java.time.YearMonth
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import com.example.ui.EmotionItem
import com.example.model.Emotion
import com.example.model.EmotionCategory
import com.example.ui.EmotionIconItem
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.FlowRow
import com.example.style.component.KeywordChip

@Composable
fun SummaryScreen(
    viewModel: SummaryViewModel = hiltViewModel(),
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SummaryScreen(
        uiState = uiState,
        onSelectDate = viewModel::selectDate,
        onApplySelectedPeriod = viewModel::applySelectedPeriod,
        onSelectPeriodByOffset = viewModel::selectPeriodByOffset,
        onUpdateCurrentYearMonth = viewModel::updateCurrentYearMonth,
        onCreateSummary = viewModel::createSummary
    )
}


@Composable
internal fun SummaryScreen(
    uiState: SummaryUiState,
    onSelectDate: (LocalDate) -> Unit,
    onApplySelectedPeriod: () -> Unit,
    onSelectPeriodByOffset: (Long) -> Unit,
    onUpdateCurrentYearMonth: (YearMonth) -> Unit,
    onCreateSummary: () -> Unit
){
    var isFolded by remember { mutableStateOf(false) }
    var showPeriodPicker by remember { mutableStateOf(false) }
    var showWheelPicker by remember { mutableStateOf(false) }

    val isPeriodShortcutEnabled = uiState.tmpStartDate != null
    val isApplyButtonEnabled = uiState.tmpStartDate != null && uiState.tmpEndDate != null
    val isSummaryButtonEnabled = uiState.selectedStartDate != null && uiState.selectedEndDate != null

    var selectedEmotionName by remember { mutableStateOf<String?>(null) }

    val grouped = uiState.summaryCards.groupBy { it.emotionName }

    val selectedKeywords = selectedEmotionName?.let { emotionName ->
        grouped[emotionName]
            .orEmpty()
            .flatMap { it.keywords }
            .distinct()
    }.orEmpty()


    if(showWheelPicker) {
        Dialog(onDismissRequest = { showWheelPicker = false }){
            YearMonthWheelPicker(
                currentYearMonth = uiState.currentYearMonth,
                onSelect = { year, month ->
                    showWheelPicker = false
                    onUpdateCurrentYearMonth(YearMonth.of(year, month))
                }
            )
        }
    }

    Column(modifier = Modifier.background(backgroundBlue)){
        AppTopAppBar(
            title = { Text(text = "일기 요약", style = MaterialTheme.typography.headlineMedium) },
            isBackButton = false
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if(uiState.summaryCards.isNotEmpty()){
                Column(){
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        contentAlignment = if (selectedKeywords.isEmpty()) {
                            Alignment.Center
                        } else {
                            Alignment.TopStart
                        }
                    ) {
                        if (selectedKeywords.isEmpty()) {
                            Text(
                                text = "버튼을 눌러 키워드를 확인하세요",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    selectedKeywords.forEach { keyword ->
                                        KeywordChip(keyword = keyword)
                                    }
                                }
                            }
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 12.dp)
                    ) {
                        items(grouped.entries.toList()) { entry ->
                            val emotionName = entry.key
                            val image = uiState.emotionImageMap[emotionName]

                            EmotionIconItem(
                                emotionName = emotionName,
                                image = image,
                                onClick = { selectedEmotionName = emotionName },
                                selected = false
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "최대 31일의 일기를 요약할 수 있습니다.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp)
            ){
                if(showPeriodPicker){
                    Calendar(
                        startDate = uiState.tmpStartDate,
                        endDate = uiState.tmpEndDate,
                        currentYearMonth = uiState.currentYearMonth,
                        onDateClick = { date ->
                            onSelectDate(date)
                        },
                        onMonthClick = {
                            showWheelPicker = false
                        },
                        onSwipeNext = { onUpdateCurrentYearMonth(uiState.currentYearMonth.plusMonths(1)) },
                        onSwipePrev = { onUpdateCurrentYearMonth(uiState.currentYearMonth.minusMonths(1)) },
                        periodShortcut = {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally)){
                                IconButton(
                                    onClick = { onUpdateCurrentYearMonth(uiState.currentYearMonth.minusMonths(1)) },
                                    shape = RectangleShape
                                ) {
                                    Icon(
                                        painter = painterResource(AppIcons.arrowLeft),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onUpdateCurrentYearMonth(uiState.currentYearMonth.plusMonths(1)) },
                                    shape = RectangleShape
                                ) {
                                    Icon(
                                        painter = painterResource(AppIcons.arrowLeft),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .rotate(180f)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally)) {
                                Button(
                                    enabled = isPeriodShortcutEnabled,
                                    onClick = {
                                        onSelectPeriodByOffset(-30)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = buttonBlue,
                                        contentColor = Color.Black
                                    ),
                                    contentPadding = PaddingValues(1.dp)
                                ) { Text(text = "-30일", style = MaterialTheme.typography.bodySmall) }
                                Button(
                                    enabled = isPeriodShortcutEnabled,
                                    onClick = {
                                        onSelectPeriodByOffset(30)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = buttonBlue,
                                        contentColor = Color.Black
                                    ),
                                    contentPadding = PaddingValues(1.dp)
                                ) { Text(text = "+30일", style = MaterialTheme.typography.bodySmall) }


                            }
                        }
                    ) {
                        AppButton(
                            enabled = isApplyButtonEnabled,
                            onClick = {
                                onApplySelectedPeriod()
                                showPeriodPicker = false
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ){
                            Text(
                                text = if (uiState.tmpStartDate != null && uiState.tmpEndDate != null) {
                                    "${uiState.tmpStartDate} ~ ${uiState.tmpEndDate}"
                                } else {
                                    "기간을 선택해주세요"
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            CollapsibleBar(
                isFolded = isFolded,
                onClick = {
                    isFolded = !isFolded
                    if(isFolded) {
                        showPeriodPicker = false
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 8.dp, start = 4.dp, end = 4.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize()){
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(1.dp, Color.Black, RoundedCornerShape(2.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.selectedStartDate != null && uiState.selectedEndDate != null) {
                                "${uiState.selectedStartDate} ~ ${uiState.selectedEndDate}"
                            } else {
                                "기간을 선택해주세요"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(
                        onClick = { showPeriodPicker = true },
                        shape = RectangleShape
                    ) {
                        Icon(
                            painter = painterResource(AppIcons.summaryCalendar),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Button(
                        enabled = isSummaryButtonEnabled,
                        onClick = onCreateSummary,
                        colors = ButtonDefaults.buttonColors(containerColor = buttonBlue, contentColor = Color.Black),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "요약하기",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}