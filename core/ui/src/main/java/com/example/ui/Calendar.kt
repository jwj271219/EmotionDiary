package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.style.component.DateCell
import com.example.style.icon.AppIcons
import com.example.style.theme.AppTheme
import com.example.style.theme.backgroundBlue
import com.example.style.theme.bottomBarBlue
import com.example.style.theme.outLineGrey
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun Calendar(
    currentYearMonth: YearMonth,
    startDate: LocalDate? = null,
    endDate: LocalDate? = null,
    onDateClick: (LocalDate) -> Unit = {},
    onMonthClick: () -> Unit = {},
    dateCellContent: @Composable (LocalDate) -> Unit = {},
    onSwipeNext: () -> Unit,
    onSwipePrev: () -> Unit,
    periodShortcut: @Composable () -> Unit = {},
    content: @Composable () -> Unit = {},
){
    val startIndex = currentYearMonth.atDay(1).dayOfWeek.value%7
    val dateCount = currentYearMonth.lengthOfMonth()
    val todayDate = LocalDate.now()


    Column(
        modifier = Modifier.pointerInput(currentYearMonth) {
            var dragAmount = 0f
            detectHorizontalDragGestures(
                onDragStart = {
                    dragAmount = 0f
                },
                onHorizontalDrag = { _, drag ->
                    dragAmount += drag
                },
                onDragEnd = {
                    when {
                        dragAmount > 80f -> onSwipePrev()
                        dragAmount < -80f -> onSwipeNext()
                    }
                    dragAmount = 0f
                }
            )
        }
    ){
        Text(
            text = "${currentYearMonth.year}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 28.dp)
        )
        //달력
        Card(
            elevation = CardDefaults.cardElevation(1.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.width(326.dp)
        ) {
            Column(
                modifier = Modifier.padding(start = 12.dp, top = 4.dp, end = 12.dp, bottom = 12.dp)
            ) {

                //날짜 선택 창 버튼
                Row(){
                    Button(
                        onClick = onMonthClick,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    ) {
                        Text(
                            text = "${currentYearMonth.monthValue}월",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Icon(
                            painter = painterResource(AppIcons.arrowDown),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Row(modifier = Modifier.weight(1f)) {
                        periodShortcut()
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy((-1).dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-1).dp)) {
                        arrayOf("일", "월", "화", "수", "목", "금", "토")
                            .forEach {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(44.dp)
                                )
                            }
                    }

                    val totalCells = startIndex + dateCount
                    val rows = (totalCells + 6) / 7
                    var dateIndex = 1


                    //날짜 만들기
                    for (rowIndex in 0 until rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((-1).dp),
                            modifier = if (todayDate.dayOfMonth / 7 == rowIndex) Modifier.zIndex(1f) else Modifier,
                        ) {
                            for (columnIndex in 0..6) {
                                val cellIndex = rowIndex * 7 + columnIndex

                                //현재 달 날짜만 표시
                                if (cellIndex < startIndex || dateIndex > dateCount) {
                                    Spacer(modifier = Modifier.size(44.dp))
                                } else {
                                    val date = currentYearMonth.atDay(dateIndex)
                                    val isToday = date == todayDate
                                    val isStart = date == startDate
                                    val isEnd = date == endDate
                                    val isInRange = (startDate != null && endDate != null && date in startDate..endDate)
                                    val background = when{
                                        isStart || isEnd -> backgroundBlue
                                        isInRange -> backgroundBlue
                                        else -> Color.White
                                    }

                                    DateCell(
                                        date = dateIndex,
                                        onClick = {
                                            onDateClick(date)
                                        },
                                        containerColor = background,
                                        modifier = if (isToday) Modifier.zIndex(1f) else Modifier,
                                        border = if (isToday) {
                                            BorderStroke(2.dp, bottomBarBlue)
                                        } else BorderStroke(1.dp, outLineGrey),
                                        dateCellContent = {
                                            dateCellContent(date)
                                        },
                                    )
                                    dateIndex++
                                }
                            }
                        }
                    }
                }
                content()
            }
        }
    }
}

@Preview
@Composable
private fun CalendarPreview(){
    AppTheme{
        Calendar(
            currentYearMonth = YearMonth.now(),
            onDateClick = {},
            onMonthClick = {},
            onSwipeNext = {},
            onSwipePrev = {},
        )
    }
}