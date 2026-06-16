package com.example.diaryscroll

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.model.Diary
import com.example.model.Satisfaction
import com.example.model.SortOrder
import com.example.repository.DiaryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.model.DiaryCard


data class DiaryScrollUiState(
    val sortOrder: SortOrder = SortOrder.LATEST,
    val filteredSatisfaction: Satisfaction? = null,
    val searchQuery: String = "",
    val randomDiaries: List<Diary> = emptyList(),
    val isRandomLoading: Boolean = false,
)

data class DiaryPagingQuery(
    val sortOrder: SortOrder,
    val filteredSatisfaction: Satisfaction?,
    val searchQuery: String
)

@HiltViewModel
class DiaryScrollViewModel @Inject constructor(
    private val diaryRepository: DiaryRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(DiaryScrollUiState())
    val uiState: StateFlow<DiaryScrollUiState> = _uiState.asStateFlow()

    //일기 가져오기
    val diaries: Flow<PagingData<Diary>> =
        uiState
            //불필요한 flow생성 방지
            .map {
                DiaryPagingQuery(
                    sortOrder = it.sortOrder,
                    filteredSatisfaction = it.filteredSatisfaction,
                    searchQuery = it.searchQuery,
                )
            }
            //재입력 무시
            .distinctUntilChanged()
            .flatMapLatest {
                if (it.sortOrder == SortOrder.RANDOM){
                    flowOf(PagingData.empty())
                } else{
                    diaryRepository.getDiariesPaged(
                        sortOrder = it.sortOrder,
                        satisfaction = it.filteredSatisfaction,
                        searchQuery = it.searchQuery,
                    )
                }
            }
            .cachedIn(viewModelScope)

    //정렬 방식 변경
    fun updateSortOrder(sortOrder: SortOrder) {
        _uiState.update {
            it.copy(
                sortOrder = sortOrder,
                searchQuery = if (sortOrder == SortOrder.RANDOM) "" else it.searchQuery
            )
        }

        if (sortOrder == SortOrder.RANDOM) loadRandomDiaries()
    }


    //만족도 필터링
    fun updateFilteredSatisfaction(satisfaction: Satisfaction?) {
        _uiState.update { it.copy(filteredSatisfaction = satisfaction) }
        if (_uiState.value.sortOrder == SortOrder.RANDOM) loadRandomDiaries()
    }


    //검색어 입력
    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }


    //랜덤 일기 불러오기
    fun loadRandomDiaries() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isRandomLoading = true)
            }

            val randomDiaries = diaryRepository.getRandomDiaries(
                satisfaction = _uiState.value.filteredSatisfaction
            )

            _uiState.update {
                it.copy(
                    randomDiaries = randomDiaries,
                    isRandomLoading = false
                )
            }
        }
    }
}