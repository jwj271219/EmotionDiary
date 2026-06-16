package com.example.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import kotlinx.coroutines.flow.update
import com.example.repository.DiaryRepository
import kotlinx.coroutines.launch
import com.example.model.Satisfaction
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject


data class HomeUiState(
    val currentYearMonth: YearMonth = YearMonth.now(),
    val dateCell: List<DateCellUiState> = emptyList(),
)

data class DateCellUiState(
    val date: String,  //"yyyy-MM-dd"
    val satisfaction: Satisfaction,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    val diaryRepository: DiaryRepository,
): ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    //달력에 만족도 아이콘
    fun loadCellIcon(currentYearMonth: YearMonth) {
        val startDate = currentYearMonth.atDay(1).toString()
        val endDate = currentYearMonth.atEndOfMonth().toString()

        viewModelScope.launch {
            diaryRepository.getDiaryByDateRange(startDate, endDate)
                .collect { list ->
                    val uiStates = list.map {
                        DateCellUiState(
                            date = it.date,
                            satisfaction = it.satisfaction,
                        )
                    }

                    _uiState.update { currentState ->
                        currentState.copy(dateCell = uiStates)
                    }
                }
        }
    }


    //일기 생성
    fun createDiary(
        date: String,
        satisfaction: Satisfaction,
        onCompleted: () -> Unit,
    ) {
        viewModelScope.launch {
            diaryRepository.createDiary(date, satisfaction)
            onCompleted()
        }
    }

    init {
        loadCellIcon(YearMonth.now())
    }
}