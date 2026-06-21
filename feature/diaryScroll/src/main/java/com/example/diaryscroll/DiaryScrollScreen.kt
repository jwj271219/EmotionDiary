package com.example.diaryscroll

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.model.Diary
import com.example.model.Satisfaction
import com.example.model.SortOrder
import com.example.style.component.AppButton
import com.example.style.component.AppTopAppBar
import com.example.style.icon.AppIcons
import com.example.style.theme.backgroundBlue
import com.example.ui.CollapsibleBar
import com.example.ui.DiaryItem
import com.example.ui.toIcon

@Composable
fun DiaryScrollScreen(
    viewModel: DiaryScrollViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val diaries = viewModel.diaries.collectAsLazyPagingItems()

    DiaryScrollScreen(
        uiState = uiState,
        diaries = diaries,
        onUpdateSortOrder = viewModel::updateSortOrder,
        onUpdateFilteredSatisfaction = viewModel::updateFilteredSatisfaction,
        onUpdateSearchQuery = viewModel::updateSearchQuery,
        onLoadRandomDiaries = viewModel::loadRandomDiaries
    )
}

@Composable
internal fun DiaryScrollScreen(
    uiState: DiaryScrollUiState,
    diaries: LazyPagingItems<Diary>,
    onUpdateSortOrder: (SortOrder) -> Unit,
    onUpdateFilteredSatisfaction: (Satisfaction?) -> Unit,
    onUpdateSearchQuery: (String) -> Unit,
    onLoadRandomDiaries: () -> Unit
){
    var isFolded by remember {mutableStateOf(true)}
    var showSatisfactionList by remember { mutableStateOf(false) }
    var showSortOrderList by remember {mutableStateOf(false)}
    var searchInput by remember { mutableStateOf(uiState.searchQuery) }


    Column(modifier = Modifier.background(backgroundBlue)){
        AppTopAppBar(
            title = { Text(text = "일기장", style = MaterialTheme.typography.headlineMedium) },
            isBackButton = false
        )

        Box(
            modifier = Modifier.weight(1f)
        ) {
            if(uiState.sortOrder == SortOrder.RANDOM){
                key(uiState.randomRefreshKey){
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.randomDiaries,
                            key = { it.date }
                        ) { diary ->
                            DiaryItem(
                                date = diary.date,
                                satisfaction = diary.satisfaction,
                                diaryCards = diary.diaryCard
                            )
                        }
                        item {
                            AppButton(
                                onClick = onLoadRandomDiaries,
                                enabled = !uiState.isRandomLoading,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = if (uiState.isRandomLoading) {
                                        "불러오는 중..."
                                    } else {
                                        "새로 가져오기"
                                    }
                                )
                            }
                        }
                        item {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                            )
                        }
                    }
                }
            } else {
                key(
                    uiState.sortOrder,
                    uiState.filteredSatisfaction,
                    uiState.searchQuery
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            count = diaries.itemCount,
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
                        item {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                            )
                        }
                    }
                }
            }

            CollapsibleBar(
                isFolded = isFolded,
                onClick = {
                    isFolded = !isFolded
                    if (isFolded) {
                        showSatisfactionList = false
                        showSortOrderList = false
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 8.dp, start = 4.dp, end = 4.dp)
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
                            enabled = uiState.sortOrder != SortOrder.RANDOM,
                            value = searchInput,
                            onValueChange = { searchInput = it },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp)
                        )
                        if(searchInput.isNotEmpty()){
                            IconButton(
                                shape = RectangleShape,
                                modifier = Modifier.size(24.dp),
                                onClick = {
                                    searchInput = ""
                                    onUpdateSearchQuery("")
                                }
                            ) {
                                Icon(
                                    painter = painterResource(AppIcons.queryReset),
                                    contentDescription = null
                                )
                            }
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    .width(36.dp)
                            ) {
                                if (uiState.filteredSatisfaction == null) {
                                    Icon(
                                        modifier = Modifier.width(36.dp),
                                        painter = painterResource(AppIcons.satisfaction0),
                                        contentDescription = null,
                                        tint = Color.Unspecified
                                    )
                                } else {
                                    Icon(
                                        modifier = Modifier.width(36.dp),
                                        painter = painterResource(uiState.filteredSatisfaction.toIcon()),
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
                                                .width(44.dp)
                                        ) {
                                            Icon(
                                                modifier = Modifier.width(36.dp),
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
                                                .width(44.dp)
                                        ) {
                                            Icon(
                                                modifier = Modifier.width(36.dp),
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
                                                .width(44.dp)
                                        ) {
                                            Icon(
                                                modifier = Modifier.width(36.dp),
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
                                                .width(44.dp)
                                        ){
                                            Icon(
                                                modifier = Modifier.width(36.dp),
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
                                                .width(44.dp)
                                        ){
                                            Icon(
                                                modifier = Modifier.width(36.dp),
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
                                                .width(44.dp)
                                        ){
                                            Icon(
                                                modifier = Modifier.width(36.dp),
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
                                    .size(height = 36.dp, width = 64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.sortOrder.value,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            DropdownMenu(
                                expanded = showSortOrderList,
                                onDismissRequest = { showSortOrderList = false },
                                containerColor = Color.White
                            ) {
                                SortOrder.entries
                                    .filter { it != uiState.sortOrder }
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