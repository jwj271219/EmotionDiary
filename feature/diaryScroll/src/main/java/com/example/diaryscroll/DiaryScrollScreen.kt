package com.example.diaryscroll

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.model.Diary
import com.example.model.Satisfaction
import com.example.model.SortOrder
import com.example.style.component.AppTopAppBar
import com.example.style.icon.AppIcons
import com.example.style.theme.backgroundBlue
import com.example.ui.CollapsibleBar
import com.example.ui.DiaryItem
import com.example.ui.toIcon
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.blur
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import com.example.style.theme.AppTheme

@Composable
fun DiaryScrollScreen(
    viewModel: DiaryScrollViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val diaries = viewModel.diaries.collectAsLazyPagingItems()

    DiaryScrollScreen(
        diaryScrollUiState = uiState,
        diaries = diaries,
        onUpdateSortOrder = viewModel::updateSortOrder,
        onUpdateFilteredSatisfaction = viewModel::updateFilteredSatisfaction,
        onUpdateSearchQuery = viewModel::updateSearchQuery,
    )
}

@Composable
internal fun DiaryScrollScreen(
    diaryScrollUiState: DiaryScrollUiState,
    diaries: LazyPagingItems<Diary>,
    onUpdateSortOrder: (SortOrder) -> Unit,
    onUpdateFilteredSatisfaction: (Satisfaction?) -> Unit,
    onUpdateSearchQuery: (String) -> Unit
){
    var isFolded by remember {mutableStateOf(false)}
    var showSatisfactionList by remember { mutableStateOf(false) }
    var showSortOrderList by remember {mutableStateOf(false)}
    var searchInput by remember { mutableStateOf(diaryScrollUiState.searchQuery) }

    Column(){
        AppTopAppBar(
            title = { Text(text = "일기장") },
            isBackButton = false
        )

        Box(
            modifier = Modifier.weight(1f)
        ) {
            key(
                diaryScrollUiState.sortOrder,
                diaryScrollUiState.filteredSatisfaction,
                diaryScrollUiState.searchQuery
            ) {
                val listState = rememberLazyListState()

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(backgroundBlue)
                ) {
                    items(
                        count = diaries.itemCount,
                        key = diaries.itemKey { diary -> diary.date }
                    ) { index ->
                        val diary = diaries[index]

                        if (diary != null) {
                            DiaryItem(
                                date = diary.date,
                                satisfaction = diary.satisfaction,
                                diaryCards = diary.diaryCard
                            )
                        }
                    }
                }
            }


            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 8.dp)
            ) {
                CollapsibleBar(
                    isFolded = isFolded,
                    onClick = {
                        isFolded = !isFolded
                        if (isFolded) {
                            showSatisfactionList = false
                            showSortOrderList = false
                        }
                    },

                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        //검색 필드
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp)
                                .border(1.dp, Color.Black),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BasicTextField(
                                value = searchInput,
                                onValueChange = { searchInput = it },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                shape = RectangleShape,
                                modifier = Modifier.size(24.dp),
                                onClick = {
                                    searchInput = ""
                                    onUpdateSearchQuery("")
                                }
                            ) {
                                Icon(
                                    painter = painterResource(AppIcons.delete),
                                    contentDescription = null
                                )
                            }
                            IconButton(
                                shape = RectangleShape,
                                modifier = Modifier.size(24.dp),
                                onClick = { onUpdateSearchQuery(searchInput.trim()) }
                            ){
                                Icon(
                                    painter = painterResource(AppIcons.search),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }


                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            //만족도 필터링
                            Box{
                                Box(
                                    modifier = Modifier
                                        .combinedClickable(
                                            onClick = {
                                                showSatisfactionList = true
                                            }
                                        )
                                        .size(44.dp)
                                ) {
                                    if (diaryScrollUiState.filteredSatisfaction == null) {
                                        Icon(
                                            modifier = Modifier.size(36.dp),
                                            painter = painterResource(AppIcons.satisfaction0),
                                            contentDescription = null,
                                            tint = Color.Unspecified
                                        )
                                    } else {
                                        Icon(
                                            modifier = Modifier.size(36.dp),
                                            painter = painterResource(diaryScrollUiState.filteredSatisfaction.toIcon()),
                                            contentDescription = null,
                                            tint = Color.Unspecified
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showSatisfactionList,
                                    onDismissRequest = { showSatisfactionList = false },
                                    containerColor = Color.White
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row {
                                            Box(
                                                modifier = Modifier
                                                    .combinedClickable(onClick = {
                                                        onUpdateFilteredSatisfaction(
                                                            null
                                                        )
                                                    })
                                                    .size(44.dp)
                                            ) {
                                                Icon(
                                                    modifier = Modifier.size(36.dp),
                                                    painter = painterResource(AppIcons.satisfaction0),
                                                    contentDescription = null,
                                                    tint = Color.Unspecified
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .combinedClickable(onClick = {
                                                        onUpdateFilteredSatisfaction(
                                                            Satisfaction.VERY_GOOD
                                                        )
                                                    })
                                                    .size(44.dp)
                                            ) {
                                                Icon(
                                                    modifier = Modifier.size(36.dp),
                                                    painter = painterResource(AppIcons.satisfaction5),
                                                    contentDescription = null,
                                                    tint = Color.Unspecified
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .combinedClickable(onClick = {
                                                        onUpdateFilteredSatisfaction(
                                                            Satisfaction.GOOD
                                                        )
                                                    })
                                                    .size(44.dp)
                                            ) {
                                                Icon(
                                                    modifier = Modifier.size(36.dp),
                                                    painter = painterResource(AppIcons.satisfaction4),
                                                    contentDescription = null,
                                                    tint = Color.Unspecified
                                                )
                                            }

                                        }
                                        Row {
                                            Box(
                                                modifier = Modifier
                                                    .combinedClickable(onClick = {
                                                        onUpdateFilteredSatisfaction(
                                                            Satisfaction.NORMAL
                                                        )
                                                    })
                                                    .size(44.dp)
                                            ){
                                                Icon(
                                                    modifier = Modifier.size(36.dp),
                                                    painter = painterResource(AppIcons.satisfaction3),
                                                    contentDescription = null,
                                                    tint = Color.Unspecified
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .combinedClickable(onClick = {
                                                        onUpdateFilteredSatisfaction(
                                                            Satisfaction.BAD
                                                        )
                                                    })
                                                    .size(44.dp)
                                            ){
                                                Icon(
                                                    modifier = Modifier.size(36.dp),
                                                    painter = painterResource(AppIcons.satisfaction2),
                                                    contentDescription = null,
                                                    tint = Color.Unspecified
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .combinedClickable(onClick = {
                                                        onUpdateFilteredSatisfaction(
                                                            Satisfaction.VERY_BAD
                                                        )
                                                    })
                                                    .size(44.dp)
                                            ){
                                                Icon(
                                                    modifier = Modifier.size(36.dp),
                                                    painter = painterResource(AppIcons.satisfaction1),
                                                    contentDescription = null,
                                                    tint = Color.Unspecified
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Box{
                                Box(
                                    modifier = Modifier
                                        .combinedClickable(
                                            onClick = {
                                                showSortOrderList = true
                                            }
                                        )
                                        .size(height = 44.dp, width = 64.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = diaryScrollUiState.sortOrder.value,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                DropdownMenu(
                                    expanded = showSortOrderList,
                                    onDismissRequest = { showSortOrderList = false },
                                    containerColor = Color.White
                                ) {
                                    SortOrder.entries
                                        .filter { it != diaryScrollUiState.sortOrder }
                                        .forEach {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = it.value,
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                },
                                                onClick = {
                                                    onUpdateSortOrder(it)
                                                    showSortOrderList = false
                                                }
                                            )
                                        }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

//@Preview
//@Composable
//private fun DiaryScrollScreenPreview(){
//    AppTheme {
//        DiaryScrollScreen(
//            diaryScrollUiState = DiaryScrollUiState(),
//            onUpdateSortOrder = {},
//            onUpdateFilteredSatisfaction = {},
//            onUpdateSearchQuery = {},
//        )
//    }
//}