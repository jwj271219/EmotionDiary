package com.example.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Emotion
import com.example.repository.EmotionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeActiveEmotionUiState(
    val deActiveEmotionList: List<Emotion> = emptyList(),
)

@HiltViewModel
class DeActiveEmotionViewModel @Inject constructor(
    val emotionRepository: EmotionRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(DeActiveEmotionUiState())
    val uiState: StateFlow<DeActiveEmotionUiState> = _uiState.asStateFlow()

    fun loadDeActiveEmotions() {
        viewModelScope.launch {
            emotionRepository.getDeActiveEmotions().collect { emotions ->
                _uiState.update { currentState ->
                    currentState.copy(
                        deActiveEmotionList = emotions
                    )
                }
            }
        }
    }

    fun activeEmotion(emotionId: Int) {
        viewModelScope.launch {
            emotionRepository.activeEmotion(emotionId)
        }
    }

    init{
        loadDeActiveEmotions()
    }
}