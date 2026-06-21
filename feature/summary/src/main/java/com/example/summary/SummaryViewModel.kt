package com.example.summary

import androidx.lifecycle.ViewModel
import com.example.repository.SummaryCardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.model.SummaryCard
import com.example.repository.EmotionRepository

data class SummaryUiState(
    val selectedStartDate: LocalDate? = null,
    val selectedEndDate: LocalDate? = null,

    val tmpAnchorDate: LocalDate? = null,
    val tmpStartDate: LocalDate? = null,
    val tmpEndDate: LocalDate? = null,

    val currentYearMonth: YearMonth = YearMonth.now(),

    val isSummarizing: Boolean = false,
    val summaryCards: List<SummaryCard>  = emptyList(),
    val emotionImageMap: Map<String, String?> = emptyMap(),
    val errorMessage: String? = null,
)

@HiltViewModel
class SummaryViewModel @Inject constructor(
    val summaryCardRepository: SummaryCardRepository,
    val emotionRepository: EmotionRepository,
): ViewModel() {
    private val _uiState = MutableStateFlow(SummaryUiState())
    val uiState: StateFlow<SummaryUiState> = _uiState.asStateFlow()

    fun selectDate(date: LocalDate) {
        _uiState.update { state ->
            val anchorDate = state.tmpAnchorDate
            val endDate = state.tmpEndDate

            when {
                anchorDate == null -> {
                    state.copy(
                        tmpAnchorDate = date,
                        tmpStartDate = date,
                        tmpEndDate = null
                    )
                }

                endDate != null -> {
                    state.copy(
                        tmpAnchorDate = date,
                        tmpStartDate = date,
                        tmpEndDate = null
                    )
                }

                date in anchorDate.minusDays(30)..anchorDate.plusDays(30) -> {
                    if (date < anchorDate) {
                        state.copy(
                            tmpStartDate = date,
                            tmpEndDate = anchorDate
                        )
                    } else {
                        state.copy(
                            tmpStartDate = anchorDate,
                            tmpEndDate = date
                        )
                    }
                }
                else -> state
            }
        }
    }

    fun selectPeriodByOffset(days: Long) {
        _uiState.update { state ->
            val anchorDate = state.tmpAnchorDate ?: return@update state
            val endDate = anchorDate.plusDays(days)

            if (endDate < anchorDate) {
                state.copy(
                    tmpStartDate = endDate,
                    tmpEndDate = anchorDate
                )
            } else {
                state.copy(
                    tmpStartDate = anchorDate,
                    tmpEndDate = endDate
                )
            }
        }
    }

    fun applySelectedPeriod() {
        _uiState.update { state ->
            if (state.tmpStartDate == null || state.tmpEndDate == null) {
                state
            } else {
                state.copy(
                    selectedStartDate = state.tmpStartDate,
                    selectedEndDate = state.tmpEndDate
                )
            }
        }
    }

    fun updateCurrentYearMonth(yearMonth: YearMonth) {
        _uiState.update { currentState ->
            currentState.copy(currentYearMonth = yearMonth)
        }
    }

    fun createSummary() {
        val startDate = _uiState.value.selectedStartDate?.toString() ?: return
        val endDate = _uiState.value.selectedEndDate?.toString() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSummarizing = true) }

            try {
                val summaryCards = summaryCardRepository.createSummaryCards(startDate = startDate, endDate = endDate,)

                val emotionNames = summaryCards
                    .map { it.emotionName }
                    .distinct()

                val emotions = emotionRepository.getEmotionsByNames(emotionNames)

                val emotionImageMap = emotions.associate {
                    it.emotionName to it.image
                }

                _uiState.update {
                    it.copy(
                        isSummarizing = false,
                        summaryCards = summaryCards,
                        emotionImageMap = emotionImageMap,
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSummarizing = false,
                        errorMessage = e.message ?: "요약에 실패했어요",
                    )
                }
            }
        }
    }
}
