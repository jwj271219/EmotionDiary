package com.example.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.EmotionGuide
import com.example.model.Satisfaction
import com.example.repository.DiaryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject


data class HomeUiState(
    val currentYearMonth: YearMonth = YearMonth.now(),
    val dateCell: List<DateCellUiState> = emptyList(),
    val recommendEmotionGuide: EmotionGuide = emotionGuideList.random(),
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

    private var loadCellIconJob: Job? = null

    //달력에 만족도 아이콘
    fun loadCellIcon() {
        loadCellIconJob?.cancel()

        val startDate = uiState.value.currentYearMonth.atDay(1).toString()
        val endDate = uiState.value.currentYearMonth.atEndOfMonth().toString()

        loadCellIconJob = viewModelScope.launch {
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

    fun updateCurrentYearMonth(yearMonth: YearMonth) {
        _uiState.update { currentState ->
            currentState.copy(currentYearMonth = yearMonth)
        }
        loadCellIcon()
    }

    fun updateRecommendEmotionGuide() {
        _uiState.update { currentState ->
            currentState.copy(recommendEmotionGuide = emotionGuideList.random())
        }
    }


    init {
        loadCellIcon()
    }
}