package com.example.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import com.example.style.component.AppTopAppBar
import com.example.style.theme.backgroundBlue
import com.example.ui.Calendar
import com.example.ui.SelectSatisfaction
import com.example.ui.toIcon
import java.time.LocalDate


@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToEdit: (String, Satisfaction) -> Unit,
){
    val homeUiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        homeUiState = homeUiState,
        onNavigateToEdit = onNavigateToEdit,
        onCreateDiary = viewModel::createDiary,
    )
}

@Composable
internal fun HomeScreen(
    homeUiState: HomeUiState,
    onNavigateToEdit: (String, Satisfaction) -> Unit,
    onCreateDiary: (String, Satisfaction, () -> Unit) -> Unit,
){
    var showSatisfactionDialog by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf("") }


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
                        onCreateDiary(
                            selectedDate,
                            satisfaction,
                        ) {
                            onNavigateToEdit(selectedDate, satisfaction)
                        }
                    },
                )
            }
        }
    }



    Column() {
        AppTopAppBar(
            title = {},
            isBackButton = false,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(backgroundBlue)
        ) {
            val satisfactionMap = remember(homeUiState.dateCell) {
                homeUiState.dateCell.associate {
                    LocalDate.parse(it.date) to it.satisfaction
                }
            }

            Calendar(
                currentYearMonth = homeUiState.currentYearMonth,
                onDateClick = { date ->
                    val satisfaction = satisfactionMap[date]

                    if (satisfaction != null) {
                        onNavigateToEdit(date.toString(), satisfaction)
                    } else {
                        selectedDate = date.toString()
                        showSatisfactionDialog = true
                    }
                },
                onMonthClick = {},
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
                }
            )
        }
    }
}





@Preview
@Composable
fun HomeScreenPreview(){
    HomeScreen(
        homeUiState = HomeUiState(),
        onNavigateToEdit = { _, _ -> },
        onCreateDiary = { _, _, _ -> },
    )
}