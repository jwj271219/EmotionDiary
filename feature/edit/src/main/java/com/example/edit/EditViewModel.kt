package com.example.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DiaryCard
import com.example.model.Emotion
import com.example.model.EmotionCategory
import com.example.model.Satisfaction
import com.example.repository.DiaryRepository
import com.example.repository.EmotionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditUiState(
    val selectDate: String = "",
    val satisfaction: Satisfaction = Satisfaction.NORMAL,
    val diaryCards: List<DiaryCard> = emptyList()
)

data class EmotionUiState(
    val currentCategory: EmotionCategory? = null,
    val allEmotions: List<EmotionItemUiState> = emptyList(),
    val filteredEmotions: List<EmotionItemUiState> = emptyList(),
    val searchQuery: String = "",
)

data class EmotionItemUiState(
    val emotion: Emotion,
    val isSelected: Boolean = false,
)

@HiltViewModel
class EditViewModel @Inject constructor(
    val diaryRepository: DiaryRepository,
    val emotionRepository: EmotionRepository,
): ViewModel() {
    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    private val _emotionUiState = MutableStateFlow(EmotionUiState())
    val emotionUiState = _emotionUiState.asStateFlow()


    //일기 불러오기
    fun loadDiary(date: String, selectedEmotion: String?) {
        viewModelScope.launch {
            val cards = if (selectedEmotion != null) {
                diaryRepository.createDiaryCard(selectedEmotion, date)
                diaryRepository.getDiaryCardsByDate(date)
            } else {
                diaryRepository.getDiaryCardsByDate(date)
            }
            val satisfaction = diaryRepository.getDiarySatisfactionByDate(date)

            _uiState.update { currentState ->
                currentState.copy(
                    selectDate = date,
                    satisfaction = satisfaction,
                    diaryCards = cards
                )
            }
        }
    }


    //감정 불러오기
    fun loadEmotions() {
        viewModelScope.launch {
            emotionRepository.getActiveEmotions().collect { emotions ->
                _emotionUiState.update { currentState ->
                    val items = emotions.map { EmotionItemUiState(emotion = it) }
                    currentState.copy(
                        allEmotions = items,
                        filteredEmotions = applyFilter(items, currentState.currentCategory, currentState.searchQuery)
                    )
                }
            }
        }
    }


    //일기 카드 UI상태 업데이트
    fun updateDiaryCard(cardId: Long, content: String) {
        _uiState.update { currentState ->
            val updatedCards = currentState.diaryCards.map { card ->
                if (card.diaryCardId == cardId) {
                    card.copy(content = content)
                } else {
                    card
                }
            }
            currentState.copy(diaryCards = updatedCards)
        }
    }


    //만족도 UI상태 업데이트
    fun updateSatisfaction(satisfaction: Satisfaction) {
        _uiState.update { currentState ->
            currentState.copy(satisfaction = satisfaction)
        }
    }


    //필터 적용
    private fun applyFilter(
        allEmotions: List<EmotionItemUiState>,
        category: EmotionCategory?,
        searchQuery: String
    ): List<EmotionItemUiState> {
        return allEmotions
            .filter { category == null || it.emotion.category == category }
            .filter { searchQuery.isEmpty() || it.emotion.emotionName.contains(searchQuery) }
    }


    //카테고리로 필터링
    fun filterByCategory(category: EmotionCategory?) {
        _emotionUiState.update { currentState ->
            val newCategory = if (currentState.currentCategory == category) null else category
            currentState.copy(
                currentCategory = newCategory,
                filteredEmotions = applyFilter(currentState.allEmotions, newCategory, currentState.searchQuery)
            )
        }
    }


    //검색어로 필터링
    fun updateSearchQuery(query: String) {
        _emotionUiState.update { currentState ->
            currentState.copy(
                searchQuery = query,
                filteredEmotions = applyFilter(currentState.allEmotions, currentState.currentCategory, query)
            )
        }
    }


    //감정 추가
    fun addEmotion(name: String, category: EmotionCategory, image: String?) {
        if (name.startsWith(" ")) return
        if (_emotionUiState.value.allEmotions.any { it.emotion.emotionName == name }) return

        viewModelScope.launch {
            emotionRepository.addEmotion(name, category, image)
        }
    }


    //일기 저장
    fun saveDiary(onComplete: () -> Unit) {
        val state = uiState.value
        viewModelScope.launch {
            diaryRepository.saveDiary(
                date = state.selectDate,
                satisfaction = state.satisfaction,
                diaryCards = state.diaryCards
            )
            onComplete()
        }
    }


    //일기 카드 생성
    fun createDiaryCard(emotionName: String, date: String) {
        viewModelScope.launch {
            val newCard = diaryRepository.createDiaryCard(emotionName, date)
            _uiState.update { currentState ->
                currentState.copy(
                    diaryCards = currentState.diaryCards + newCard
                )
            }
        }
    }


    //감정 비활성화
    fun deActiveEmotion(emotionId: Int) {
        viewModelScope.launch {
            emotionRepository.deActiveEmotion(emotionId)
        }
    }

    //일기 카드 삭제
    fun deleteDiaryCard(cardId: Long) {
        viewModelScope.launch {
            diaryRepository.deleteDiaryCard(cardId)
            _uiState.update { it.copy(diaryCards = it.diaryCards.filter { card -> card.diaryCardId != cardId }) }
        }
    }

    //감정 필터 초기화
    fun resetEmotionFilter(){
        _emotionUiState.update { currentState ->
            currentState.copy(
                currentCategory = null,
                searchQuery = "",
                filteredEmotions = currentState.allEmotions
            )
        }
    }

    init {
        loadEmotions()
    }
}