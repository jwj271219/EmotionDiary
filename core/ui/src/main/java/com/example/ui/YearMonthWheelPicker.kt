package com.example.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.style.component.AppButton
import com.example.style.component.WheelColumn
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun YearMonthWheelPicker(
    currentYearMonth: YearMonth,
    onSelect: (Int, Int) -> Unit,
) {
    val years = (2000..LocalDate.now().year).toList()
    val months = (1..12).toList()

    val yearState = rememberLazyListState(
        initialFirstVisibleItemIndex = years.indexOf(currentYearMonth.year)
    )
    val monthState = rememberLazyListState(
        initialFirstVisibleItemIndex = months.indexOf(currentYearMonth.monthValue)
    )

    val yearSnap = rememberSnapFlingBehavior(lazyListState = yearState)
    val monthSnap = rememberSnapFlingBehavior(lazyListState = monthState)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
        ),
        modifier = Modifier.width(216.dp),
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ){
            Box{
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF2F2F2))
                )
                Row(
                    modifier = Modifier.height(96.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    WheelColumn(
                        items = years.map { "${it}년" },
                        state = yearState,
                        flingBehavior = yearSnap,
                        modifier = Modifier.weight(1f)
                    )

                    WheelColumn(
                        items = months.map { "${it}월" },
                        state = monthState,
                        flingBehavior = monthSnap,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AppButton(
                onClick = {
                    onSelect(
                        years[yearState.firstVisibleItemIndex],
                        months[monthState.firstVisibleItemIndex]
                    )
                },
            ) {
                Text("선택하기")
            }
        }
    }
}