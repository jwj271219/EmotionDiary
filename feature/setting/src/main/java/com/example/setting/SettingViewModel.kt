package com.example.setting

import androidx.lifecycle.ViewModel
import com.example.repository.EmotionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingUiState(
    val isLogin: Boolean = false,
)

@HiltViewModel
class SettingViewModel @Inject constructor(
    emotionRepository: EmotionRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(SettingUiState())
    val uiState: StateFlow<SettingUiState> = _uiState.asStateFlow()
}